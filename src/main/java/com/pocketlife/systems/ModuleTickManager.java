package com.pocketlife.systems;

import com.pocketlife.data.PlayerDataManager;
import com.pocketlife.data.PocketPlayerData;
import com.pocketlife.data.ToolTier;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.game.ClientboundSetActionBarTextPacket;

import java.util.HashMap;
import java.util.Map;
import java.util.Random;
import java.util.Set;

/**
 * 🔧 MODULE TICK MANAGER - Per-Tab Processing (BALANCED)
 * 
 * BALANCE CHANGES:
 * - Production every 20 seconds (was 5)
 * - Tool tiers affect speed and what tabs can be used
 * - Coin generation DRASTICALLY reduced
 * - Stone tools = slow + only basic tabs
 * - Diamond+ = faster + all tabs
 */
public class ModuleTickManager {
    
    private static final Random RANDOM = new Random();
    
    // Tick intervals (in server ticks, 20 ticks = 1 second)
    private static final int PRODUCTION_INTERVAL = 20 * 20; // Every 20 seconds (was 5)
    private static final int SUMMARY_INTERVAL = 20 * 60; // Summary every 60 seconds
    
    // Durability damage per production tick
    private static final int DURABILITY_DAMAGE = 2; // Increased wear
    
    // Durability warning thresholds
    private static final int DURABILITY_WARNING_LOW = 200;  // 20%
    private static final int DURABILITY_WARNING_CRITICAL = 50;  // 5%
    
    private static int tickCounter = 0;
    
    // Track production for summary messages
    private static Map<String, Map<Item, Integer>> sessionProduction = new HashMap<>();
    
    /**
     * Called every server tick for each online player
     */
    public static void onPlayerTick(ServerPlayer player) {
        tickCounter++;
        
        // Only process at intervals
        if (tickCounter % PRODUCTION_INTERVAL != 0) {
            return;
        }
        
        PocketPlayerData data = PlayerDataManager.getData(player);
        
        // Update combo system (counts active operations internally)
        data.updateCombo();
        
        // Process each module's active tabs independently
        processModule(player, data, "quarry", PocketPlayerData.QUARRY_TABS);
        processModule(player, data, "estate", PocketPlayerData.ESTATE_TABS);
        processModule(player, data, "arena", PocketPlayerData.ARENA_TABS);
        processModule(player, data, "laboratory", PocketPlayerData.LABORATORY_TABS);
        processModule(player, data, "terminal", PocketPlayerData.TERMINAL_TABS);
        
        // Save periodically
        if (tickCounter % (PRODUCTION_INTERVAL * 4) == 0) {
            PlayerDataManager.savePlayerData(player);
        }
        
        // Show summary notification occasionally
        if (tickCounter % SUMMARY_INTERVAL == 0) {
            showProductionSummary(player, data);
        }
    }
    
    /**
     * Count total active operations for combo system
     */
    private static int countActiveOperations(PocketPlayerData data) {
        int count = 0;
        
        for (String tab : PocketPlayerData.QUARRY_TABS) {
            if (data.isTabActive("quarry", tab) && data.hasTabTool("quarry", tab)) count++;
        }
        for (String tab : PocketPlayerData.ESTATE_TABS) {
            if (data.isTabActive("estate", tab) && data.hasTabTool("estate", tab)) count++;
        }
        for (String tab : PocketPlayerData.ARENA_TABS) {
            if (data.isTabActive("arena", tab) && data.hasTabTool("arena", tab)) count++;
        }
        for (String tab : PocketPlayerData.LABORATORY_TABS) {
            if (data.isTabActive("laboratory", tab) && data.hasTabTool("laboratory", tab)) count++;
        }
        // Terminal doesn't need tools
        for (String tab : PocketPlayerData.TERMINAL_TABS) {
            if (data.isTabActive("terminal", tab)) count++;
        }
        
        return count;
    }
    
    /**
     * Process all active tabs for a module
     */
    private static void processModule(ServerPlayer player, PocketPlayerData data, String module, String[] tabs) {
        for (String tab : tabs) {
            // Check if this specific tab is active
            // Terminal doesn't require tools, other modules do
            boolean canProcess = data.isTabActive(module, tab);
            
            if (canProcess) {
                // Non-terminal modules require tools
                if (!module.equals("terminal") && !data.hasTabTool(module, tab)) {
                    continue; // Skip - needs tool
                }
                
                // Check durability for non-terminal modules
                if (!module.equals("terminal")) {
                    int durability = data.getTabToolDurability(module, tab);
                    if (durability <= 0) {
                        // Tool is broken!
                        if (data.isDurabilityWarningsEnabled()) {
                            sendActionBar(player, "§c⚠ Tool broken for " + formatTabName(tab) + "! Repair or replace it.");
                        }
                        continue; // Skip processing
                    }
                }
                
                processTab(player, data, module, tab);
            }
        }
    }
    
    /**
     * Process a single tab - generate resources with all bonus systems
     * NOW WITH TOOL TIER BALANCING
     */
    private static void processTab(ServerPlayer player, PocketPlayerData data, String module, String tab) {
        int level = data.getModuleLevel(module);
        
        // ===== GET TOOL TIER (affects everything!) =====
        int toolTier = ToolTier.TIER_WOOD;
        if (!module.equals("terminal")) {
            Item tool = data.getTabToolItem(module, tab);
            if (tool != null) {
                toolTier = ToolTier.getTier(tool);
            }
            
            // Check if tool tier is high enough for this tab
            int requiredTier = ToolTier.getRequiredTierForTab(module, tab);
            if (toolTier < requiredTier) {
                // Tool not good enough! Show warning and skip
                if (data.isDurabilityWarningsEnabled()) {
                    sendActionBar(player, "§c⚠ " + formatTabName(tab) + " requires " + 
                        ToolTier.getTierName(requiredTier) + "§c+ tools!");
                }
                return; // Don't process
            }
        }
        
        // ===== BASE PRODUCTION (reduced) =====
        int baseAmount = 1 + RANDOM.nextInt(2); // Removed level bonus from base
        
        // ===== TOOL TIER AFFECTS SPEED =====
        double toolSpeedMultiplier = ToolTier.getSpeedMultiplier(toolTier);
        
        // ===== APPLY LEVEL BONUSES (nerfed) =====
        double speedBonus = PocketPlayerData.getSpeedBonus(level) / 100.0; // Convert to decimal
        
        // Efficiency bonus: reduces durability damage
        double efficiencyBonus = PocketPlayerData.getEfficiencyBonus(level) / 100.0;
        
        // ===== APPLY COMBO MULTIPLIER (only kicks in at 3+ tabs) =====
        double comboMultiplier = data.getActiveCombo() >= 3 ? data.getComboMultiplier() : 1.0;
        
        // ===== LUCKY & CRITICAL ROLLS =====
        boolean isLucky = data.rollLucky(level);
        boolean isCritical = data.rollCritical(level);
        
        // Calculate final amount with ALL multipliers
        double totalMultiplier = toolSpeedMultiplier * (1.0 + speedBonus) * comboMultiplier;
        if (isLucky) totalMultiplier *= 1.25;  // Reduced from 1.5
        if (isCritical) totalMultiplier *= 1.5; // Reduced from 2.0
        
        int finalAmount = Math.max(1, (int) Math.round(baseAmount * totalMultiplier));
        
        // Get loot for this specific tab
        Item[] loot = getLoot(module, tab, level);
        
        if (loot.length > 0) {
            // Pick random item from loot table
            Item item = loot[RANDOM.nextInt(loot.length)];
            
            // Critical can upgrade item tier!
            if (isCritical && level >= 5) {
                Item upgradedItem = getUpgradedItem(item, level);
                if (upgradedItem != null) {
                    item = upgradedItem;
                }
            }
            
            // Add to THIS TAB's buffer
            data.addToTabBuffer(module, tab, item, finalAmount);
            data.addItemsCollected(finalAmount);
            
            // ===== DAMAGE TOOL (non-terminal) =====
            if (!module.equals("terminal")) {
                // Efficiency reduces durability damage
                int actualDamage = Math.max(1, (int) Math.round(DURABILITY_DAMAGE * (1.0 - efficiencyBonus)));
                data.damageTabTool(module, tab, actualDamage);
                
                // Check for durability warnings
                int newDurability = data.getTabToolDurability(module, tab);
                if (data.isDurabilityWarningsEnabled()) {
                    if (newDurability == DURABILITY_WARNING_CRITICAL) {
                        player.sendSystemMessage(Component.literal("§c⚠ [WARNING] §7" + formatTabName(tab) + " tool at §c5% durability§7! Repair soon!"));
                    } else if (newDurability == DURABILITY_WARNING_LOW) {
                        player.sendSystemMessage(Component.literal("§e⚠ [Caution] §7" + formatTabName(tab) + " tool at §e20% durability§7."));
                    } else if (newDurability <= 0) {
                        player.sendSystemMessage(Component.literal("§4✖ [BROKEN] §7" + formatTabName(tab) + " tool has broken! Replace or repair it."));
                    }
                }
            }
            
            // Track statistics
            switch (module) {
                case "quarry" -> data.addBlocksMined(finalAmount);
                case "estate" -> data.addCropsHarvested(finalAmount);
                case "arena" -> {
                    data.addMobsSlain(1);
                    // NERFED: Tiny coin bonus, only at higher levels
                    if (level >= 5 && RANDOM.nextInt(10) == 0) { // 10% chance
                        int coinBonus = 1 + (level / 5); // 1-4 coins max
                        data.addCoins(coinBonus);
                    }
                }
                case "laboratory" -> data.addPotionsBrewed(finalAmount);
                case "terminal" -> {
                    // NERFED: Much slower coin generation
                    // Only generates coins every ~5 ticks (1 in 5 chance)
                    if (RANDOM.nextInt(5) == 0) {
                        int coinReward = 1 + (level / 4); // 1-5 coins max
                        data.addCoins(coinReward);
                    }
                    data.addDeliveries(1);
                }
            }
            
            // Track for session summary
            String sessionKey = player.getUUID().toString();
            sessionProduction.computeIfAbsent(sessionKey, k -> new HashMap<>());
            sessionProduction.get(sessionKey).merge(item, finalAmount, Integer::sum);
            
            // Show action bar notification (less intrusive than chat!)
            if (data.isActionBarEnabled()) {
                String bonusText = "";
                if (isCritical) {
                    bonusText = " §6§lCRIT!";
                } else if (isLucky) {
                    bonusText = " §a✦";
                }
                
                String comboText = "";
                if (data.getActiveCombo() >= 3) {
                    comboText = " §d[x" + String.format("%.1f", comboMultiplier) + "]";
                }
                
                String tabName = formatTabName(tab);
                String moduleName = formatModuleName(module);
                sendActionBar(player, "§a+" + finalAmount + " " + formatItemName(item) + bonusText + comboText + " §7(" + moduleName + " - " + tabName + ")");
            }
        }
    }
    
    /**
     * Get upgraded item for critical hits
     */
    private static Item getUpgradedItem(Item original, int level) {
        // Upgrade common items to rarer versions on critical hits
        return switch (original.toString()) {
            case "cobblestone" -> Items.COAL;
            case "coal" -> Items.IRON_INGOT;
            case "item.minecraft.raw_iron", "item.minecraft.iron_ore" -> Items.IRON_INGOT;
            case "item.minecraft.raw_copper" -> Items.COPPER_INGOT;
            case "item.minecraft.raw_gold" -> Items.GOLD_INGOT;
            case "item.minecraft.iron_ingot" -> level >= 7 ? Items.DIAMOND : Items.GOLD_INGOT;
            case "item.minecraft.gold_ingot" -> level >= 7 ? Items.DIAMOND : null;
            case "item.minecraft.diamond" -> level >= 10 ? Items.EMERALD : null;
            case "item.minecraft.wheat" -> Items.BREAD;
            case "item.minecraft.rotten_flesh" -> Items.BONE;
            case "item.minecraft.bone" -> Items.ENDER_PEARL;
            case "item.minecraft.glass_bottle" -> Items.EXPERIENCE_BOTTLE;
            case "item.minecraft.paper" -> Items.BOOK;
            case "item.minecraft.emerald" -> level >= 10 ? Items.DIAMOND : null;
            default -> null;
        };
    }
    
    /**
     * Show a summary of production to the player
     */
    private static void showProductionSummary(ServerPlayer player, PocketPlayerData data) {
        if (!data.isChatAlertsEnabled()) return;
        
        // Count active operations
        int activeCount = countActiveOperations(data);
        StringBuilder summary = new StringBuilder();
        
        for (String module : new String[]{"quarry", "estate", "arena", "laboratory", "terminal"}) {
            Set<String> activeTabs = data.getActiveTabsForModule(module);
            if (!activeTabs.isEmpty()) {
                int bufferTotal = data.getModuleBufferTotal(module);
                if (bufferTotal > 0) {
                    summary.append("§7").append(formatModuleName(module)).append(": §f").append(bufferTotal).append(" §7| ");
                }
            }
        }
        
        if (activeCount > 0) {
            // Build combo info
            String comboInfo = "";
            if (data.getActiveCombo() >= 2) {
                comboInfo = " §d[Combo: " + data.getActiveCombo() + "x " + 
                           String.format("%.0f%%", (data.getComboMultiplier() - 1.0) * 100) + " bonus]";
            }
            
            // Build streak info
            String streakInfo = "";
            if (data.getLuckyStreak() >= 3) {
                streakInfo = " §a[Lucky Streak: " + data.getLuckyStreak() + "!]";
            }
            
            player.sendSystemMessage(Component.literal(
                "§6§l[Pocket Life] §e" + activeCount + " operations" + comboInfo + streakInfo + " §8| " + summary.toString()
            ));
        }
    }
    
    /**
     * Send action bar text (appears above hotbar)
     */
    private static void sendActionBar(ServerPlayer player, String message) {
        player.connection.send(new ClientboundSetActionBarTextPacket(Component.literal(message)));
    }
    
    // ===============================
    // LOOT TABLES - By Module + Tab
    // ===============================
    
    private static Item[] getLoot(String module, String tab, int level) {
        return switch (module) {
            case "quarry" -> getQuarryLoot(tab, level);
            case "estate" -> getEstateLoot(tab, level);
            case "arena" -> getArenaLoot(tab, level);
            case "laboratory" -> getLaboratoryLoot(tab, level);
            case "terminal" -> getTerminalLoot(tab, level);
            default -> new Item[]{Items.COBBLESTONE};
        };
    }
    
    private static Item[] getQuarryLoot(String tab, int level) {
        return switch (tab) {
            case "excavator" -> level >= 5 
                ? new Item[]{Items.COBBLESTONE, Items.COAL, Items.IRON_INGOT, Items.GOLD_INGOT, Items.DIAMOND}
                : level >= 3
                    ? new Item[]{Items.COBBLESTONE, Items.COAL, Items.RAW_IRON, Items.RAW_COPPER}
                    : new Item[]{Items.COBBLESTONE, Items.COAL, Items.GRAVEL};
            
            case "landscaper" -> level >= 3
                ? new Item[]{Items.DIRT, Items.SAND, Items.GRAVEL, Items.CLAY_BALL, Items.RED_SAND}
                : new Item[]{Items.DIRT, Items.SAND, Items.GRAVEL};
            
            case "prospector" -> level >= 5
                ? new Item[]{Items.NETHERRACK, Items.QUARTZ, Items.GOLD_NUGGET, Items.ANCIENT_DEBRIS}
                : level >= 3
                    ? new Item[]{Items.NETHERRACK, Items.QUARTZ, Items.GOLD_NUGGET, Items.GLOWSTONE_DUST}
                    : new Item[]{Items.NETHERRACK, Items.QUARTZ};
            
            case "spelunker" -> level >= 3
                ? new Item[]{Items.AMETHYST_SHARD, Items.GLOW_BERRIES, Items.POINTED_DRIPSTONE, Items.MOSS_BLOCK}
                : new Item[]{Items.COBBLESTONE, Items.COAL, Items.BONE};
            
            default -> new Item[]{Items.COBBLESTONE};
        };
    }
    
    private static Item[] getEstateLoot(String tab, int level) {
        return switch (tab) {
            case "cultivator" -> level >= 5
                ? new Item[]{Items.WHEAT, Items.CARROT, Items.POTATO, Items.BEETROOT, Items.MELON_SLICE, Items.PUMPKIN}
                : level >= 3
                    ? new Item[]{Items.WHEAT, Items.CARROT, Items.POTATO, Items.BEETROOT}
                    : new Item[]{Items.WHEAT, Items.CARROT, Items.POTATO};
            
            case "rancher" -> level >= 5
                ? new Item[]{Items.BEEF, Items.PORKCHOP, Items.CHICKEN, Items.MUTTON, Items.LEATHER, Items.FEATHER, Items.EGG}
                : level >= 3
                    ? new Item[]{Items.BEEF, Items.PORKCHOP, Items.CHICKEN, Items.LEATHER}
                    : new Item[]{Items.BEEF, Items.CHICKEN, Items.LEATHER};
            
            case "forester" -> level >= 3
                ? new Item[]{Items.OAK_LOG, Items.BIRCH_LOG, Items.SPRUCE_LOG, Items.DARK_OAK_LOG, Items.APPLE}
                : new Item[]{Items.OAK_LOG, Items.STICK, Items.APPLE};
            
            case "beekeeper" -> level >= 3
                ? new Item[]{Items.HONEYCOMB, Items.HONEY_BOTTLE}
                : new Item[]{Items.HONEYCOMB};
            
            default -> new Item[]{Items.WHEAT};
        };
    }
    
    private static Item[] getArenaLoot(String tab, int level) {
        return switch (tab) {
            case "slayer" -> level >= 5
                ? new Item[]{Items.ROTTEN_FLESH, Items.BONE, Items.SPIDER_EYE, Items.GUNPOWDER, Items.ENDER_PEARL, Items.BLAZE_ROD}
                : level >= 3
                    ? new Item[]{Items.ROTTEN_FLESH, Items.BONE, Items.SPIDER_EYE, Items.GUNPOWDER, Items.SLIME_BALL}
                    : new Item[]{Items.ROTTEN_FLESH, Items.BONE, Items.SPIDER_EYE};
            
            case "hunter" -> level >= 3
                ? new Item[]{Items.LEATHER, Items.RABBIT_HIDE, Items.RABBIT_FOOT, Items.FEATHER, Items.INK_SAC}
                : new Item[]{Items.LEATHER, Items.FEATHER, Items.STRING};
            
            case "gladiator" -> level >= 5
                ? new Item[]{Items.IRON_NUGGET, Items.GOLD_NUGGET, Items.IRON_INGOT, Items.CHAINMAIL_CHESTPLATE}
                : new Item[]{Items.IRON_NUGGET, Items.GOLD_NUGGET, Items.ARROW};
            
            case "warden" -> level >= 5
                ? new Item[]{Items.WITHER_SKELETON_SKULL, Items.NETHER_STAR, Items.BLAZE_ROD, Items.GHAST_TEAR}
                : level >= 3
                    ? new Item[]{Items.BLAZE_ROD, Items.GHAST_TEAR, Items.MAGMA_CREAM}
                    : new Item[]{Items.BLAZE_POWDER, Items.MAGMA_CREAM};
            
            default -> new Item[]{Items.ROTTEN_FLESH};
        };
    }
    
    private static Item[] getLaboratoryLoot(String tab, int level) {
        return switch (tab) {
            case "alchemist" -> level >= 5
                ? new Item[]{Items.GLASS_BOTTLE, Items.NETHER_WART, Items.BLAZE_POWDER, Items.GLOWSTONE_DUST, Items.REDSTONE, Items.FERMENTED_SPIDER_EYE}
                : level >= 3
                    ? new Item[]{Items.GLASS_BOTTLE, Items.NETHER_WART, Items.REDSTONE, Items.GLOWSTONE_DUST}
                    : new Item[]{Items.GLASS_BOTTLE, Items.NETHER_WART, Items.REDSTONE};
            
            case "enchanter" -> level >= 5
                ? new Item[]{Items.LAPIS_LAZULI, Items.BOOK, Items.ENCHANTED_BOOK, Items.EXPERIENCE_BOTTLE}
                : level >= 3
                    ? new Item[]{Items.LAPIS_LAZULI, Items.BOOK, Items.EXPERIENCE_BOTTLE}
                    : new Item[]{Items.LAPIS_LAZULI, Items.BOOK};
            
            case "researcher" -> level >= 3
                ? new Item[]{Items.PAPER, Items.BOOK, Items.WRITABLE_BOOK, Items.MAP}
                : new Item[]{Items.PAPER, Items.INK_SAC};
            
            case "transmuter" -> level >= 5
                ? new Item[]{Items.GOLD_INGOT, Items.IRON_INGOT, Items.DIAMOND, Items.EMERALD}
                : level >= 3
                    ? new Item[]{Items.GOLD_NUGGET, Items.IRON_NUGGET, Items.COAL}
                    : new Item[]{Items.COAL, Items.CHARCOAL};
            
            default -> new Item[]{Items.GLASS_BOTTLE};
        };
    }
    
    private static Item[] getTerminalLoot(String tab, int level) {
        return switch (tab) {
            case "courier" -> new Item[]{Items.PAPER, Items.BOOK, Items.EMERALD};
            case "merchant" -> level >= 3
                ? new Item[]{Items.EMERALD, Items.GOLD_INGOT, Items.IRON_INGOT, Items.DIAMOND}
                : new Item[]{Items.EMERALD, Items.GOLD_NUGGET, Items.IRON_NUGGET};
            case "contractor" -> new Item[]{Items.BRICK, Items.STONE_BRICKS, Items.GLASS};
            case "broker" -> level >= 5
                ? new Item[]{Items.EMERALD, Items.DIAMOND, Items.GOLD_INGOT}
                : new Item[]{Items.EMERALD, Items.GOLD_INGOT};
            default -> new Item[]{Items.EMERALD};
        };
    }
    
    // ===============================
    // FORMATTING HELPERS
    // ===============================
    
    private static String formatItemName(Item item) {
        String name = item.toString();
        if (name.contains(":")) {
            name = name.substring(name.indexOf(":") + 1);
        }
        name = name.replace("_", " ");
        StringBuilder formatted = new StringBuilder();
        for (String word : name.split(" ")) {
            if (!word.isEmpty()) {
                formatted.append(Character.toUpperCase(word.charAt(0)))
                         .append(word.substring(1).toLowerCase())
                         .append(" ");
            }
        }
        return formatted.toString().trim();
    }
    
    private static String formatModuleName(String module) {
        return switch (module) {
            case "quarry" -> "⛏ Quarry";
            case "estate" -> "🌾 Estate";
            case "arena" -> "⚔ Arena";
            case "laboratory" -> "⚗ Lab";
            case "terminal" -> "📦 Terminal";
            default -> module;
        };
    }
    
    private static String formatTabName(String tab) {
        return switch (tab) {
            case "excavator" -> "Ores";
            case "landscaper" -> "Dirt";
            case "prospector" -> "Nether";
            case "spelunker" -> "Caves";
            case "cultivator" -> "Crops";
            case "rancher" -> "Animals";
            case "forester" -> "Wood";
            case "beekeeper" -> "Bees";
            case "slayer" -> "Monsters";
            case "hunter" -> "Passive";
            case "gladiator" -> "PvP";
            case "warden" -> "Bosses";
            case "alchemist" -> "Potions";
            case "enchanter" -> "Enchants";
            case "researcher" -> "Research";
            case "transmuter" -> "Transmute";
            case "courier" -> "Delivery";
            case "merchant" -> "Trading";
            case "contractor" -> "Contracts";
            case "broker" -> "Broker";
            default -> tab;
        };
    }
}
