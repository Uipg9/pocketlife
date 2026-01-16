package com.pocketlife.gui.modules;

import com.pocketlife.data.PlayerDataManager;
import com.pocketlife.data.PocketPlayerData;
import com.pocketlife.data.ToolTier;
import com.pocketlife.gui.PocketSounds;
import com.pocketlife.gui.PocketTheme;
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
 * ⛏️ THE QUARRY - Mining Hub (Redesigned!)
 * 
 * FEATURES:
 * - Each TAB has its own tool slot (run multiple simultaneously!)
 * - Tab-specific tool requirements:
 *   • Excavator (Ores): Pickaxe
 *   • Landscaper (Dirt/Sand): Shovel  
 *   • Prospector (Nether): Pickaxe
 *   • Spelunker (Caves): Pickaxe
 * - Per-tab active states and output buffers
 * - Clear visual feedback for active/inactive status
 */
public class QuarryScreen extends SimpleGui {
    
    private static final String MODULE = "quarry";
    
    private final ServerPlayer player;
    private final PocketPlayerData data;
    private String selectedTab;
    
    // Tab definitions with their required tools
    private static final String TAB_EXCAVATOR = "excavator";   // Pickaxe - Ores
    private static final String TAB_LANDSCAPER = "landscaper"; // Shovel - Dirt/Sand
    private static final String TAB_PROSPECTOR = "prospector"; // Pickaxe - Nether
    private static final String TAB_SPELUNKER = "spelunker";   // Pickaxe - Caves
    
    public QuarryScreen(ServerPlayer player) {
        super(MenuType.GENERIC_9x6, player, false);
        this.player = player;
        this.data = PlayerDataManager.getData(player);
        this.selectedTab = data.getQuarryTab();
        
        setupGui();
        PocketSounds.playOpen(player);
    }
    
    private void setupGui() {
        String tabName = getTabDisplayName(selectedTab);
        boolean tabActive = data.isTabActive(MODULE, selectedTab);
        
        this.setTitle(Component.literal("§b§l⛏ THE QUARRY §8| §7" + tabName + 
            (tabActive ? " §a● ACTIVE" : "")));
        
        fillBackground();
        setupHeader();
        setupTabs();
        setupContent();
        setupFooter();
    }
    
    private void fillBackground() {
        // Dark stone theme
        for (int i = 0; i < 54; i++) {
            this.setSlot(i, new GuiElementBuilder()
                .setItem(Items.GRAY_STAINED_GLASS_PANE)
                .setName(Component.literal(" "))
                .hideTooltip());
        }
        
        // Cyan accent for top row (matches Quarry theme)
        for (int i = 0; i < 9; i++) {
            this.setSlot(i, new GuiElementBuilder()
                .setItem(Items.CYAN_STAINED_GLASS_PANE)
                .setName(Component.literal(" "))
                .hideTooltip());
        }
    }
    
    private void setupHeader() {
        // Home button
        this.setSlot(0, new GuiElementBuilder()
            .setItem(Items.COMPASS)
            .setName(Component.literal("§6§l🏠 Home"))
            .addLoreLine(Component.literal("§7Return to Dashboard"))
            .setCallback((index, type, action) -> {
                PocketSounds.playClick(player);
                new PocketDashboard(player).open();
            })
        );
        
        // Count active tabs in this module
        int activeTabs = data.countActiveTabsForModule(MODULE);
        int totalBuffer = data.getModuleBufferTotal(MODULE);
        
        // Module info
        this.setSlot(4, new GuiElementBuilder()
            .setItem(Items.DIAMOND_PICKAXE)
            .setName(Component.literal("§b§l⛏ The Quarry"))
            .addLoreLine(Component.literal("§7Mining & Excavation Hub"))
            .addLoreLine(Component.literal(""))
            .addLoreLine(Component.literal("§7Level: §b" + data.getQuarryLevel()))
            .addLoreLine(Component.literal("§7Active Operations: " + (activeTabs > 0 ? "§a" + activeTabs : "§7None")))
            .addLoreLine(Component.literal("§7Total Output: §e" + totalBuffer + " items"))
        );
        
        // Stats
        this.setSlot(6, new GuiElementBuilder()
            .setItem(Items.PAPER)
            .setName(Component.literal("§d§l📊 Statistics"))
            .addLoreLine(Component.literal("§7Blocks Mined: §f" + String.format("%,d", data.getTotalBlocksMined())))
            .addLoreLine(Component.literal("§7Module Level: §f" + data.getQuarryLevel()))
            .addLoreLine(Component.literal(""))
            .addLoreLine(Component.literal("§8Efficiency: " + (100 + (data.getQuarryLevel() - 1) * 10) + "%"))
        );
        
        // Tool slot for CURRENT TAB
        this.setSlot(7, createToolSlot());
        
        // Start/Stop button for CURRENT TAB
        this.setSlot(8, createActionButton());
    }
    
    private void setupTabs() {
        // Each tab shows its own status!
        
        // Excavator Tab (Pickaxe - Ores)
        this.setSlot(9, createTabButton(TAB_EXCAVATOR, Items.IRON_PICKAXE, 
            "Excavator", "Mine Ores & Stone", "§7Tool: §fPickaxe"));
        
        // Landscaper Tab (Shovel - Dirt/Sand)
        this.setSlot(18, createTabButton(TAB_LANDSCAPER, Items.IRON_SHOVEL,
            "Landscaper", "Gather Dirt & Sand", "§7Tool: §fShovel"));
        
        // Prospector Tab (Pickaxe - Nether)
        this.setSlot(27, createTabButton(TAB_PROSPECTOR, Items.GOLDEN_PICKAXE,
            "Prospector", "Nether Mining", "§7Tool: §fPickaxe"));
        
        // Spelunker Tab (Pickaxe - Caves)
        this.setSlot(36, createTabButton(TAB_SPELUNKER, Items.TORCH,
            "Spelunker", "Cave Resources", "§7Tool: §fPickaxe"));
    }
    
    private void setupContent() {
        // Content area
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
        
        // Show current tab's output buffer contents
        setupOutputPreview();
        
        // Show tab-specific info
        setupTabInfo();
    }
    
    private void setupOutputPreview() {
        // Show actual items in this tab's buffer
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
                .addLoreLine(Component.literal(""))
                .addLoreLine(Component.literal("§aReady to collect!"))
            );
            slotIndex++;
        }
        
        // If buffer is empty, show placeholder
        if (buffer.isEmpty()) {
            this.setSlot(22, new GuiElementBuilder()
                .setItem(Items.BARRIER)
                .setName(Component.literal("§7No Items Yet"))
                .addLoreLine(Component.literal("§8Start mining to generate items"))
                .addLoreLine(Component.literal("§8or wait for active operations"))
            );
        }
    }
    
    private void setupTabInfo() {
        boolean isActive = data.isTabActive(MODULE, selectedTab);
        boolean hasTool = data.hasTabTool(MODULE, selectedTab);
        
        // Status display
        this.setSlot(13, new GuiElementBuilder()
            .setItem(isActive ? Items.LIME_CONCRETE : (hasTool ? Items.YELLOW_CONCRETE : Items.RED_CONCRETE))
            .setName(Component.literal(isActive ? "§a§l● RUNNING" : (hasTool ? "§e§l○ READY" : "§c§l✕ NO TOOL")))
            .addLoreLine(Component.literal(""))
            .addLoreLine(Component.literal(isActive 
                ? "§7This operation is actively generating resources!"
                : (hasTool ? "§7Click START to begin operation" : "§7Insert a tool to enable this operation")))
        );
        
        // Tool requirement info
        String reqTool = getRequiredToolName(selectedTab);
        this.setSlot(40, new GuiElementBuilder()
            .setItem(getRequiredToolItem(selectedTab))
            .setName(Component.literal("§e§lRequired Tool"))
            .addLoreLine(Component.literal("§7This operation requires: §f" + reqTool))
            .addLoreLine(Component.literal(""))
            .addLoreLine(Component.literal("§8Hold the tool and click the tool slot above"))
        );
    }
    
    private void setupFooter() {
        // Bottom row accent
        for (int i = 45; i < 54; i++) {
            this.setSlot(i, new GuiElementBuilder()
                .setItem(Items.CYAN_STAINED_GLASS_PANE)
                .setName(Component.literal(" "))
                .hideTooltip());
        }
        
        // Back button
        this.setSlot(45, new GuiElementBuilder()
            .setItem(Items.ARROW)
            .setName(Component.literal("§7◀ Back"))
            .addLoreLine(Component.literal("§8Return to Dashboard"))
            .setCallback((index, type, action) -> {
                PocketSounds.playClick(player);
                new PocketDashboard(player).open();
            })
        );
        
        // Output display for CURRENT TAB
        int tabItems = data.getTabBufferTotal(MODULE, selectedTab);
        
        this.setSlot(49, new GuiElementBuilder()
            .setItem(tabItems > 0 ? Items.CHEST : Items.BARREL)
            .setName(Component.literal(tabItems > 0 
                ? "§e§l📦 " + getTabDisplayName(selectedTab) + " Output"
                : "§7📦 " + getTabDisplayName(selectedTab) + " Output"))
            .addLoreLine(Component.literal("§7Items ready: §e" + tabItems))
            .addLoreLine(Component.literal(""))
            .addLoreLine(Component.literal(tabItems > 0 ? "§aClick COLLECT to gather" : "§8Empty"))
            .setCount(Math.min(64, Math.max(1, tabItems)))
        );
        
        // Collect button for CURRENT TAB
        this.setSlot(53, new GuiElementBuilder()
            .setItem(tabItems > 0 ? Items.HOPPER : Items.GRAY_DYE)
            .setName(Component.literal(tabItems > 0 
                ? "§a§l⬇ Collect " + getTabDisplayName(selectedTab)
                : "§7⬇ Collect"))
            .addLoreLine(Component.literal(tabItems > 0
                ? "§7Transfer " + tabItems + " items to inventory"
                : "§8No items to collect"))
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
        
        // Get tier info
        int tabIndex = ToolTier.getTabIndex(MODULE, tabId);
        int requiredTier = ToolTier.getRequiredTierForTab(tabIndex);
        int toolTier = hasTool ? data.getTabToolTier(MODULE, tabId) : -1;
        boolean tierMet = toolTier >= requiredTier;
        
        GuiElementBuilder builder = new GuiElementBuilder()
            .setItem(icon)
            .setName(Component.literal((selected ? "§b§l" : (active ? "§a" : "§7")) + name 
                + (active ? " §a●" : "")))
            .addLoreLine(Component.literal("§8" + description))
            .addLoreLine(Component.literal(toolReq))
            .addLoreLine(Component.literal("§7Min Tier: " + ToolTier.getTierName(requiredTier)));
        
        // Status info
        builder.addLoreLine(Component.literal(""));
        if (active && tierMet) {
            // Show durability
            int durPercent = data.getTabToolDurabilityPercent(MODULE, tabId);
            String durBar = createDurabilityBar(durPercent);
            builder.addLoreLine(Component.literal("§a✓ RUNNING"));
            builder.addLoreLine(Component.literal("§7Durability: " + durBar));
            builder.glow();
        } else if (hasTool && !tierMet) {
            builder.addLoreLine(Component.literal("§c✕ Tool tier too low!"));
            builder.addLoreLine(Component.literal("§8Need " + ToolTier.getTierName(requiredTier) + "+"));
        } else if (hasTool) {
            int durPercent = data.getTabToolDurabilityPercent(MODULE, tabId);
            builder.addLoreLine(Component.literal("§e○ Ready"));
            builder.addLoreLine(Component.literal("§7Dur: " + durPercent + "%"));
        } else {
            builder.addLoreLine(Component.literal("§c✕ Needs tool"));
        }
        
        if (bufferCount > 0) {
            builder.addLoreLine(Component.literal("§7Output: §e" + bufferCount + " items"));
        }
        
        if (!selected) {
            builder.addLoreLine(Component.literal(""));
            builder.addLoreLine(Component.literal("§eClick to view"));
        }
        
        builder.setCallback((index, type, action) -> {
            if (!selected) {
                PocketSounds.playClick(player);
                selectedTab = tabId;
                data.setQuarryTab(tabId);
                setupGui();
            }
        });
        
        return builder;
    }
    
    private GuiElementBuilder createToolSlot() {
        ItemStack tool = data.getTabTool(MODULE, selectedTab);
        String reqToolName = getRequiredToolName(selectedTab);
        int tabIndex = ToolTier.getTabIndex(MODULE, selectedTab);
        int requiredTier = ToolTier.getRequiredTierForTab(tabIndex);
        
        if (tool.isEmpty()) {
            return new GuiElementBuilder()
                .setItem(Items.LIGHT_GRAY_STAINED_GLASS_PANE)
                .setName(Component.literal("§7🔧 Tool Slot"))
                .addLoreLine(Component.literal("§8Insert: §f" + reqToolName))
                .addLoreLine(Component.literal(""))
                .addLoreLine(Component.literal("§7Required Tier: " + ToolTier.getTierName(requiredTier) + "§7+"))
                .addLoreLine(Component.literal(""))
                .addLoreLine(Component.literal("§eHold tool + click to insert"))
                .setCallback((index, type, action) -> {
                    tryInsertTool();
                });
        } else {
            // Show durability info!
            int durability = data.getTabToolDurability(MODULE, selectedTab);
            int maxDur = data.getTabToolMaxDurability(MODULE, selectedTab);
            int durPercent = data.getTabToolDurabilityPercent(MODULE, selectedTab);
            int toolTier = ToolTier.getTier(tool.getItem());
            
            // Create durability bar
            String durBar = createDurabilityBar(durPercent);
            String durColor = durPercent > 50 ? "§a" : (durPercent > 20 ? "§e" : "§c");
            
            // Check if tool meets tier requirement
            boolean tierMet = toolTier >= requiredTier;
            
            GuiElementBuilder builder = new GuiElementBuilder()
                .setItem(tool.getItem())
                .setName(Component.literal("§f" + formatItemName(tool.getItem())))
                .addLoreLine(Component.literal("§7Tier: " + ToolTier.getTierName(toolTier)))
                .addLoreLine(Component.literal(""));
            
            if (!tierMet) {
                builder.addLoreLine(Component.literal("§c⚠ TIER TOO LOW!"));
                builder.addLoreLine(Component.literal("§7Needs: " + ToolTier.getTierName(requiredTier) + "§7+"));
                builder.addLoreLine(Component.literal("§8This tab won't produce with this tool"));
            } else {
                builder.addLoreLine(Component.literal("§7Durability: " + durBar + " " + durColor + durPercent + "%"));
                builder.addLoreLine(Component.literal("§8(" + durability + "/" + maxDur + ")"));
                
                if (durPercent <= 20) {
                    builder.addLoreLine(Component.literal(""));
                    builder.addLoreLine(Component.literal("§c⚠ LOW DURABILITY!"));
                }
            }
            
            builder.addLoreLine(Component.literal(""))
                .addLoreLine(Component.literal("§eClick to remove"))
                .setCallback((index, type, action) -> {
                    // Remove tool and give back to player
                    player.getInventory().add(tool);
                    data.setTabTool(MODULE, selectedTab, null);
                    data.setTabActive(MODULE, selectedTab, false);
                    PocketSounds.playClick(player);
                    player.sendSystemMessage(Component.literal("§b[Quarry] §7Tool removed from " + getTabDisplayName(selectedTab)));
                    setupGui();
                });
            
            return builder;
        }
    }
    
    private String createDurabilityBar(int percent) {
        // Clamp percent to 0-100 range to prevent negative counts
        int clampedPercent = Math.max(0, Math.min(100, percent));
        int filled = clampedPercent / 10;
        int empty = 10 - filled;
        String color = clampedPercent > 50 ? "§a" : (clampedPercent > 20 ? "§e" : "§c");
        return color + "█".repeat(filled) + "§8" + "░".repeat(empty);
    }
    
    private void tryInsertTool() {
        // Check cursor first
        ItemStack carried = player.containerMenu.getCarried();
        if (!carried.isEmpty() && isValidTool(carried.getItem(), selectedTab)) {
            data.setTabTool(MODULE, selectedTab, carried.copy());
            player.containerMenu.setCarried(ItemStack.EMPTY);
            PocketSounds.playSuccess(player);
            player.sendSystemMessage(Component.literal("§b[Quarry] §aTool inserted into " + getTabDisplayName(selectedTab) + "!"));
            setupGui();
            return;
        }
        
        // Check main hand
        ItemStack mainHand = player.getMainHandItem();
        if (!mainHand.isEmpty() && isValidTool(mainHand.getItem(), selectedTab)) {
            data.setTabTool(MODULE, selectedTab, mainHand.copy());
            player.setItemInHand(InteractionHand.MAIN_HAND, ItemStack.EMPTY);
            PocketSounds.playSuccess(player);
            player.sendSystemMessage(Component.literal("§b[Quarry] §aTool inserted into " + getTabDisplayName(selectedTab) + "!"));
            setupGui();
            return;
        }
        
        // Wrong or no tool
        PocketSounds.playError(player);
        String reqTool = getRequiredToolName(selectedTab);
        player.sendSystemMessage(Component.literal("§b[Quarry] §cHold a §f" + reqTool + " §cand click!"));
    }
    
    private GuiElementBuilder createActionButton() {
        boolean active = data.isTabActive(MODULE, selectedTab);
        boolean hasTool = data.hasTabTool(MODULE, selectedTab);
        
        if (!hasTool) {
            return new GuiElementBuilder()
                .setItem(Items.GRAY_DYE)
                .setName(Component.literal("§7§l▶ START"))
                .addLoreLine(Component.literal("§cRequires a tool!"))
                .addLoreLine(Component.literal("§8Insert a " + getRequiredToolName(selectedTab)));
        }
        
        return new GuiElementBuilder()
            .setItem(active ? Items.RED_CONCRETE : Items.LIME_CONCRETE)
            .setName(Component.literal(active ? "§c§l■ STOP" : "§a§l▶ START"))
            .addLoreLine(Component.literal(active
                ? "§7Click to stop " + getTabDisplayName(selectedTab)
                : "§7Click to start " + getTabDisplayName(selectedTab)))
            .setCallback((index, type, action) -> {
                boolean newState = data.toggleTabActive(MODULE, selectedTab);
                if (newState) {
                    PocketSounds.playSuccess(player);
                    player.sendSystemMessage(Component.literal("§b[Quarry] §a" + getTabDisplayName(selectedTab) + " started!"));
                } else {
                    PocketSounds.playClick(player);
                    player.sendSystemMessage(Component.literal("§b[Quarry] §7" + getTabDisplayName(selectedTab) + " stopped."));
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
        player.sendSystemMessage(Component.literal("§b[Quarry] §aCollected " + totalCollected + " items from " + getTabDisplayName(selectedTab) + "!"));
        setupGui();
    }
    
    // ===============================
    // TOOL VALIDATION PER TAB
    // ===============================
    
    private boolean isValidTool(Item item, String tab) {
        return switch (tab) {
            case TAB_EXCAVATOR, TAB_PROSPECTOR, TAB_SPELUNKER -> isPickaxe(item);
            case TAB_LANDSCAPER -> isShovel(item);
            default -> false;
        };
    }
    
    private boolean isPickaxe(Item item) {
        return item == Items.WOODEN_PICKAXE || item == Items.STONE_PICKAXE ||
               item == Items.IRON_PICKAXE || item == Items.GOLDEN_PICKAXE ||
               item == Items.DIAMOND_PICKAXE || item == Items.NETHERITE_PICKAXE;
    }
    
    private boolean isShovel(Item item) {
        return item == Items.WOODEN_SHOVEL || item == Items.STONE_SHOVEL ||
               item == Items.IRON_SHOVEL || item == Items.GOLDEN_SHOVEL ||
               item == Items.DIAMOND_SHOVEL || item == Items.NETHERITE_SHOVEL;
    }
    
    private String getRequiredToolName(String tab) {
        return switch (tab) {
            case TAB_EXCAVATOR, TAB_PROSPECTOR, TAB_SPELUNKER -> "Pickaxe";
            case TAB_LANDSCAPER -> "Shovel";
            default -> "Tool";
        };
    }
    
    private Item getRequiredToolItem(String tab) {
        return switch (tab) {
            case TAB_EXCAVATOR, TAB_PROSPECTOR, TAB_SPELUNKER -> Items.IRON_PICKAXE;
            case TAB_LANDSCAPER -> Items.IRON_SHOVEL;
            default -> Items.STICK;
        };
    }
    
    private String getTabDisplayName(String tabId) {
        return switch (tabId) {
            case TAB_EXCAVATOR -> "Excavator";
            case TAB_LANDSCAPER -> "Landscaper";
            case TAB_PROSPECTOR -> "Prospector";
            case TAB_SPELUNKER -> "Spelunker";
            default -> "Mining";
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
