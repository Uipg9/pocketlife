package com.pocketlife.gui.modules;

import com.pocketlife.data.PlayerDataManager;
import com.pocketlife.data.PocketPlayerData;
import com.pocketlife.gui.PocketSounds;
import com.pocketlife.gui.dashboard.PocketDashboard;
import eu.pb4.sgui.api.elements.GuiElementBuilder;
import eu.pb4.sgui.api.gui.SimpleGui;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.InteractionHand;

import java.util.Map;

/**
 * ⚔️ THE ARENA - Combat Hub (Redesigned!)
 * 
 * FEATURES:
 * - Each TAB has its own tool slot (run multiple simultaneously!)
 * - Tab-specific tool requirements:
 *   • Slayer (Monsters): Sword
 *   • Hunter (Passive): Bow
 *   • Gladiator (PvP): Sword
 *   • Warden (Bosses): Sword
 */
public class ArenaScreen extends SimpleGui {
    
    private static final String MODULE = "arena";
    
    private final ServerPlayer player;
    private final PocketPlayerData data;
    private String selectedTab;
    
    private static final String TAB_SLAYER = "slayer";       // Sword - Monsters
    private static final String TAB_HUNTER = "hunter";       // Bow - Passive mobs
    private static final String TAB_GLADIATOR = "gladiator"; // Sword - PvP style
    private static final String TAB_WARDEN = "warden";       // Sword - Bosses
    
    public ArenaScreen(ServerPlayer player) {
        super(MenuType.GENERIC_9x6, player, false);
        this.player = player;
        this.data = PlayerDataManager.getData(player);
        this.selectedTab = data.getArenaTab();
        
        setupGui();
        PocketSounds.playOpen(player);
    }
    
    private void setupGui() {
        String tabName = getTabDisplayName(selectedTab);
        boolean tabActive = data.isTabActive(MODULE, selectedTab);
        
        this.setTitle(Component.literal("§c§l⚔ THE ARENA §8| §7" + tabName + 
            (tabActive ? " §a● ACTIVE" : "")));
        
        fillBackground();
        setupHeader();
        setupTabs();
        setupContent();
        setupFooter();
    }
    
    private void fillBackground() {
        for (int i = 0; i < 54; i++) {
            this.setSlot(i, new GuiElementBuilder()
                .setItem(Items.GRAY_STAINED_GLASS_PANE)
                .setName(Component.literal(" "))
                .hideTooltip());
        }
        
        // Red accent for top row
        for (int i = 0; i < 9; i++) {
            this.setSlot(i, new GuiElementBuilder()
                .setItem(Items.RED_STAINED_GLASS_PANE)
                .setName(Component.literal(" "))
                .hideTooltip());
        }
    }
    
    private void setupHeader() {
        this.setSlot(0, new GuiElementBuilder()
            .setItem(Items.COMPASS)
            .setName(Component.literal("§6§l🏠 Home"))
            .addLoreLine(Component.literal("§7Return to Dashboard"))
            .setCallback((index, type, action) -> {
                PocketSounds.playClick(player);
                new PocketDashboard(player).open();
            })
        );
        
        int activeTabs = data.countActiveTabsForModule(MODULE);
        int totalBuffer = data.getModuleBufferTotal(MODULE);
        
        this.setSlot(4, new GuiElementBuilder()
            .setItem(Items.DIAMOND_SWORD)
            .setName(Component.literal("§c§l⚔ The Arena"))
            .addLoreLine(Component.literal("§7Combat & Slaying Hub"))
            .addLoreLine(Component.literal(""))
            .addLoreLine(Component.literal("§7Level: §c" + data.getArenaLevel()))
            .addLoreLine(Component.literal("§7Active Operations: " + (activeTabs > 0 ? "§a" + activeTabs : "§7None")))
            .addLoreLine(Component.literal("§7Total Loot: §e" + totalBuffer + " items"))
        );
        
        this.setSlot(6, new GuiElementBuilder()
            .setItem(Items.PAPER)
            .setName(Component.literal("§d§l📊 Statistics"))
            .addLoreLine(Component.literal("§7Mobs Slain: §f" + String.format("%,d", data.getTotalMobsSlain())))
            .addLoreLine(Component.literal("§7Module Level: §f" + data.getArenaLevel()))
        );
        
        this.setSlot(7, createToolSlot());
        this.setSlot(8, createActionButton());
    }
    
    private void setupTabs() {
        this.setSlot(9, createTabButton(TAB_SLAYER, Items.ZOMBIE_HEAD, 
            "Slayer", "Hunt Hostile Mobs", "§7Tool: §fSword"));
        
        this.setSlot(18, createTabButton(TAB_HUNTER, Items.BOW,
            "Hunter", "Hunt Passive Mobs", "§7Tool: §fBow"));
        
        this.setSlot(27, createTabButton(TAB_GLADIATOR, Items.IRON_CHESTPLATE,
            "Gladiator", "Arena Combat", "§7Tool: §fSword"));
        
        this.setSlot(36, createTabButton(TAB_WARDEN, Items.WITHER_SKELETON_SKULL,
            "Warden", "Boss Hunting", "§7Tool: §fSword"));
    }
    
    private void setupContent() {
        int[] contentSlots = {
            10, 11, 12, 13, 14, 15, 16,
            19, 20, 21, 22, 23, 24, 25,
            28, 29, 30, 31, 32, 33, 34,
            37, 38, 39, 40, 41, 42, 43
        };
        
        for (int slot : contentSlots) {
            this.setSlot(slot, new GuiElementBuilder()
                .setItem(Items.BLACK_STAINED_GLASS_PANE)
                .setName(Component.literal(" "))
                .hideTooltip());
        }
        
        setupOutputPreview();
        setupTabInfo();
    }
    
    private void setupOutputPreview() {
        Map<Item, Integer> buffer = data.getTabBuffer(MODULE, selectedTab);
        
        int[] previewSlots = {20, 21, 22, 23, 24, 29, 30, 31, 32, 33};
        int slotIndex = 0;
        
        for (Map.Entry<Item, Integer> entry : buffer.entrySet()) {
            if (slotIndex >= previewSlots.length) break;
            
            Item item = entry.getKey();
            int count = entry.getValue();
            
            this.setSlot(previewSlots[slotIndex], new GuiElementBuilder()
                .setItem(item)
                .setCount(Math.min(64, count))
                .setName(Component.literal("§f" + formatItemName(item)))
                .addLoreLine(Component.literal("§7Amount: §e" + count))
                .addLoreLine(Component.literal("§aReady to collect!"))
            );
            slotIndex++;
        }
        
        if (buffer.isEmpty()) {
            this.setSlot(22, new GuiElementBuilder()
                .setItem(Items.BARRIER)
                .setName(Component.literal("§7No Loot Yet"))
                .addLoreLine(Component.literal("§8Start fighting to collect loot"))
            );
        }
    }
    
    private void setupTabInfo() {
        boolean isActive = data.isTabActive(MODULE, selectedTab);
        boolean hasTool = data.hasTabTool(MODULE, selectedTab);
        
        this.setSlot(13, new GuiElementBuilder()
            .setItem(isActive ? Items.LIME_CONCRETE : (hasTool ? Items.YELLOW_CONCRETE : Items.RED_CONCRETE))
            .setName(Component.literal(isActive ? "§a§l● FIGHTING" : (hasTool ? "§e§l○ READY" : "§c§l✕ NO WEAPON")))
            .addLoreLine(Component.literal(""))
            .addLoreLine(Component.literal(isActive 
                ? "§7Actively slaying enemies!"
                : (hasTool ? "§7Click START to begin combat" : "§7Insert a weapon to fight")))
        );
        
        String reqTool = getRequiredToolName(selectedTab);
        this.setSlot(40, new GuiElementBuilder()
            .setItem(getRequiredToolItem(selectedTab))
            .setName(Component.literal("§e§lRequired Weapon"))
            .addLoreLine(Component.literal("§7This operation requires: §f" + reqTool))
        );
    }
    
    private void setupFooter() {
        for (int i = 45; i < 54; i++) {
            this.setSlot(i, new GuiElementBuilder()
                .setItem(Items.RED_STAINED_GLASS_PANE)
                .setName(Component.literal(" "))
                .hideTooltip());
        }
        
        this.setSlot(45, new GuiElementBuilder()
            .setItem(Items.ARROW)
            .setName(Component.literal("§7◀ Back"))
            .setCallback((index, type, action) -> {
                PocketSounds.playClick(player);
                new PocketDashboard(player).open();
            })
        );
        
        int tabItems = data.getTabBufferTotal(MODULE, selectedTab);
        
        this.setSlot(49, new GuiElementBuilder()
            .setItem(tabItems > 0 ? Items.CHEST : Items.BARREL)
            .setName(Component.literal(tabItems > 0 
                ? "§e§l📦 " + getTabDisplayName(selectedTab) + " Loot"
                : "§7📦 " + getTabDisplayName(selectedTab) + " Loot"))
            .addLoreLine(Component.literal("§7Loot ready: §e" + tabItems))
            .setCount(Math.min(64, Math.max(1, tabItems)))
        );
        
        this.setSlot(53, new GuiElementBuilder()
            .setItem(tabItems > 0 ? Items.HOPPER : Items.GRAY_DYE)
            .setName(Component.literal(tabItems > 0 
                ? "§a§l⬇ Collect Loot"
                : "§7⬇ Collect"))
            .addLoreLine(Component.literal(tabItems > 0
                ? "§7Transfer " + tabItems + " items to inventory"
                : "§8No loot to collect"))
            .setCallback((index, type, action) -> {
                if (tabItems > 0) {
                    collectOutput();
                } else {
                    PocketSounds.playError(player);
                }
            })
        );
    }
    
    private GuiElementBuilder createTabButton(String tabId, Item icon, String name, String description, String toolReq) {
        boolean selected = selectedTab.equals(tabId);
        boolean active = data.isTabActive(MODULE, tabId);
        boolean hasTool = data.hasTabTool(MODULE, tabId);
        int bufferCount = data.getTabBufferTotal(MODULE, tabId);
        
        GuiElementBuilder builder = new GuiElementBuilder()
            .setItem(icon)
            .setName(Component.literal((selected ? "§c§l" : (active ? "§a" : "§7")) + name 
                + (active ? " §a●" : "")))
            .addLoreLine(Component.literal("§8" + description))
            .addLoreLine(Component.literal(toolReq));
        
        builder.addLoreLine(Component.literal(""));
        if (active) {
            builder.addLoreLine(Component.literal("§a✓ FIGHTING"));
            builder.glow();
        } else if (hasTool) {
            builder.addLoreLine(Component.literal("§e○ Ready"));
        } else {
            builder.addLoreLine(Component.literal("§c✕ Needs weapon"));
        }
        
        if (bufferCount > 0) {
            builder.addLoreLine(Component.literal("§7Loot: §e" + bufferCount + " items"));
        }
        
        if (!selected) {
            builder.addLoreLine(Component.literal(""));
            builder.addLoreLine(Component.literal("§eClick to view"));
        }
        
        builder.setCallback((index, type, action) -> {
            if (!selected) {
                PocketSounds.playClick(player);
                selectedTab = tabId;
                data.setArenaTab(tabId);
                setupGui();
            }
        });
        
        return builder;
    }
    
    private GuiElementBuilder createToolSlot() {
        ItemStack tool = data.getTabTool(MODULE, selectedTab);
        String reqToolName = getRequiredToolName(selectedTab);
        
        if (tool.isEmpty()) {
            return new GuiElementBuilder()
                .setItem(Items.LIGHT_GRAY_STAINED_GLASS_PANE)
                .setName(Component.literal("§7⚔ Weapon Slot"))
                .addLoreLine(Component.literal("§8Insert: §f" + reqToolName))
                .addLoreLine(Component.literal(""))
                .addLoreLine(Component.literal("§eHold weapon + click to insert"))
                .setCallback((index, type, action) -> {
                    tryInsertTool();
                });
        } else {
            return new GuiElementBuilder()
                .setItem(tool.getItem())
                .setName(Component.literal("§f" + formatItemName(tool.getItem())))
                .addLoreLine(Component.literal("§7Equipped for: §c" + getTabDisplayName(selectedTab)))
                .addLoreLine(Component.literal(""))
                .addLoreLine(Component.literal("§eClick to remove"))
                .setCallback((index, type, action) -> {
                    player.getInventory().add(tool);
                    data.setTabTool(MODULE, selectedTab, null);
                    data.setTabActive(MODULE, selectedTab, false);
                    PocketSounds.playClick(player);
                    player.sendSystemMessage(Component.literal("§c[Arena] §7Weapon removed from " + getTabDisplayName(selectedTab)));
                    setupGui();
                });
        }
    }
    
    private void tryInsertTool() {
        ItemStack carried = player.containerMenu.getCarried();
        if (!carried.isEmpty() && isValidTool(carried.getItem(), selectedTab)) {
            data.setTabTool(MODULE, selectedTab, carried.copy());
            player.containerMenu.setCarried(ItemStack.EMPTY);
            PocketSounds.playSuccess(player);
            player.sendSystemMessage(Component.literal("§c[Arena] §aWeapon equipped for " + getTabDisplayName(selectedTab) + "!"));
            setupGui();
            return;
        }
        
        ItemStack mainHand = player.getMainHandItem();
        if (!mainHand.isEmpty() && isValidTool(mainHand.getItem(), selectedTab)) {
            data.setTabTool(MODULE, selectedTab, mainHand.copy());
            player.setItemInHand(InteractionHand.MAIN_HAND, ItemStack.EMPTY);
            PocketSounds.playSuccess(player);
            player.sendSystemMessage(Component.literal("§c[Arena] §aWeapon equipped for " + getTabDisplayName(selectedTab) + "!"));
            setupGui();
            return;
        }
        
        PocketSounds.playError(player);
        String reqTool = getRequiredToolName(selectedTab);
        player.sendSystemMessage(Component.literal("§c[Arena] §cHold a §f" + reqTool + " §cand click!"));
    }
    
    private GuiElementBuilder createActionButton() {
        boolean active = data.isTabActive(MODULE, selectedTab);
        boolean hasTool = data.hasTabTool(MODULE, selectedTab);
        
        if (!hasTool) {
            return new GuiElementBuilder()
                .setItem(Items.GRAY_DYE)
                .setName(Component.literal("§7§l▶ FIGHT"))
                .addLoreLine(Component.literal("§cRequires a weapon!"));
        }
        
        return new GuiElementBuilder()
            .setItem(active ? Items.RED_CONCRETE : Items.LIME_CONCRETE)
            .setName(Component.literal(active ? "§c§l■ STOP" : "§a§l▶ FIGHT"))
            .addLoreLine(Component.literal(active
                ? "§7Click to stop fighting"
                : "§7Click to start fighting"))
            .setCallback((index, type, action) -> {
                boolean newState = data.toggleTabActive(MODULE, selectedTab);
                if (newState) {
                    PocketSounds.playSuccess(player);
                    player.sendSystemMessage(Component.literal("§c[Arena] §a" + getTabDisplayName(selectedTab) + " combat started!"));
                } else {
                    PocketSounds.playClick(player);
                    player.sendSystemMessage(Component.literal("§c[Arena] §7" + getTabDisplayName(selectedTab) + " combat stopped."));
                }
                setupGui();
            });
    }
    
    private void collectOutput() {
        Map<Item, Integer> buffer = data.getTabBuffer(MODULE, selectedTab);
        
        if (buffer.isEmpty()) {
            PocketSounds.playError(player);
            return;
        }
        
        int totalCollected = 0;
        for (Map.Entry<Item, Integer> entry : buffer.entrySet()) {
            Item item = entry.getKey();
            int count = entry.getValue();
            
            while (count > 0) {
                int stackSize = Math.min(count, item.getDefaultMaxStackSize());
                player.getInventory().add(new ItemStack(item, stackSize));
                count -= stackSize;
                totalCollected += stackSize;
            }
        }
        
        data.clearTabBuffer(MODULE, selectedTab);
        PocketSounds.playSmallSuccess(player);
        player.sendSystemMessage(Component.literal("§c[Arena] §aCollected " + totalCollected + " loot items!"));
        setupGui();
    }
    
    private boolean isValidTool(Item item, String tab) {
        return switch (tab) {
            case TAB_SLAYER, TAB_GLADIATOR, TAB_WARDEN -> isSword(item);
            case TAB_HUNTER -> isBow(item);
            default -> false;
        };
    }
    
    private boolean isSword(Item item) {
        return item == Items.WOODEN_SWORD || item == Items.STONE_SWORD ||
               item == Items.IRON_SWORD || item == Items.GOLDEN_SWORD ||
               item == Items.DIAMOND_SWORD || item == Items.NETHERITE_SWORD;
    }
    
    private boolean isBow(Item item) {
        return item == Items.BOW || item == Items.CROSSBOW;
    }
    
    private String getRequiredToolName(String tab) {
        return switch (tab) {
            case TAB_SLAYER, TAB_GLADIATOR, TAB_WARDEN -> "Sword";
            case TAB_HUNTER -> "Bow/Crossbow";
            default -> "Weapon";
        };
    }
    
    private Item getRequiredToolItem(String tab) {
        return switch (tab) {
            case TAB_SLAYER, TAB_GLADIATOR, TAB_WARDEN -> Items.IRON_SWORD;
            case TAB_HUNTER -> Items.BOW;
            default -> Items.STICK;
        };
    }
    
    private String getTabDisplayName(String tabId) {
        return switch (tabId) {
            case TAB_SLAYER -> "Slayer";
            case TAB_HUNTER -> "Hunter";
            case TAB_GLADIATOR -> "Gladiator";
            case TAB_WARDEN -> "Warden";
            default -> "Combat";
        };
    }
    
    private String formatItemName(Item item) {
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
    
    @Override
    public void onClose() {
        PlayerDataManager.savePlayerData(player);
        super.onClose();
    }
}
