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
 * 🌾 THE ESTATE - Farming Hub (Redesigned!)
 * 
 * FEATURES:
 * - Each TAB has its own tool slot (run multiple simultaneously!)
 * - Tab-specific tool requirements:
 *   • Cultivator (Crops): Hoe
 *   • Rancher (Animals): Sword
 *   • Forester (Wood): Axe
 *   • Beekeeper (Bees): Shears
 */
public class EstateScreen extends SimpleGui {
    
    private static final String MODULE = "estate";
    
    private final ServerPlayer player;
    private final PocketPlayerData data;
    private String selectedTab;
    
    // Tab definitions with their required tools
    private static final String TAB_CULTIVATOR = "cultivator"; // Hoe - Crops
    private static final String TAB_RANCHER = "rancher";       // Sword - Animals
    private static final String TAB_FORESTER = "forester";     // Axe - Wood
    private static final String TAB_BEEKEEPER = "beekeeper";   // Shears - Bees
    
    public EstateScreen(ServerPlayer player) {
        super(MenuType.GENERIC_9x6, player, false);
        this.player = player;
        this.data = PlayerDataManager.getData(player);
        this.selectedTab = data.getEstateTab();
        
        setupGui();
        PocketSounds.playOpen(player);
    }
    
    private void setupGui() {
        String tabName = getTabDisplayName(selectedTab);
        boolean tabActive = data.isTabActive(MODULE, selectedTab);
        
        this.setTitle(Component.literal("§a§l🌾 THE ESTATE §8| §7" + tabName + 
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
        
        // Green accent for top row
        for (int i = 0; i < 9; i++) {
            this.setSlot(i, new GuiElementBuilder()
                .setItem(Items.LIME_STAINED_GLASS_PANE)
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
        
        int activeTabs = data.countActiveTabsForModule(MODULE);
        int totalBuffer = data.getModuleBufferTotal(MODULE);
        
        // Module info
        this.setSlot(4, new GuiElementBuilder()
            .setItem(Items.DIAMOND_HOE)
            .setName(Component.literal("§a§l🌾 The Estate"))
            .addLoreLine(Component.literal("§7Farming & Agriculture Hub"))
            .addLoreLine(Component.literal(""))
            .addLoreLine(Component.literal("§7Level: §a" + data.getEstateLevel()))
            .addLoreLine(Component.literal("§7Active Operations: " + (activeTabs > 0 ? "§a" + activeTabs : "§7None")))
            .addLoreLine(Component.literal("§7Total Output: §e" + totalBuffer + " items"))
        );
        
        // Stats
        this.setSlot(6, new GuiElementBuilder()
            .setItem(Items.PAPER)
            .setName(Component.literal("§d§l📊 Statistics"))
            .addLoreLine(Component.literal("§7Crops Harvested: §f" + String.format("%,d", data.getTotalCropsHarvested())))
            .addLoreLine(Component.literal("§7Module Level: §f" + data.getEstateLevel()))
        );
        
        // Tool slot for CURRENT TAB
        this.setSlot(7, createToolSlot());
        
        // Start/Stop button for CURRENT TAB
        this.setSlot(8, createActionButton());
    }
    
    private void setupTabs() {
        // Cultivator Tab (Hoe - Crops)
        this.setSlot(9, createTabButton(TAB_CULTIVATOR, Items.IRON_HOE, 
            "Cultivator", "Grow Crops & Plants", "§7Tool: §fHoe"));
        
        // Rancher Tab (Sword - Animals)
        this.setSlot(18, createTabButton(TAB_RANCHER, Items.IRON_SWORD,
            "Rancher", "Raise & Butcher Animals", "§7Tool: §fSword"));
        
        // Forester Tab (Axe - Wood)
        this.setSlot(27, createTabButton(TAB_FORESTER, Items.IRON_AXE,
            "Forester", "Chop Trees & Wood", "§7Tool: §fAxe"));
        
        // Beekeeper Tab (Shears - Bees)
        this.setSlot(36, createTabButton(TAB_BEEKEEPER, Items.SHEARS,
            "Beekeeper", "Harvest Honey & Wax", "§7Tool: §fShears"));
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
                .addLoreLine(Component.literal(""))
                .addLoreLine(Component.literal("§aReady to collect!"))
            );
            slotIndex++;
        }
        
        if (buffer.isEmpty()) {
            this.setSlot(22, new GuiElementBuilder()
                .setItem(Items.BARRIER)
                .setName(Component.literal("§7No Items Yet"))
                .addLoreLine(Component.literal("§8Start farming to generate items"))
            );
        }
    }
    
    private void setupTabInfo() {
        boolean isActive = data.isTabActive(MODULE, selectedTab);
        boolean hasTool = data.hasTabTool(MODULE, selectedTab);
        
        this.setSlot(13, new GuiElementBuilder()
            .setItem(isActive ? Items.LIME_CONCRETE : (hasTool ? Items.YELLOW_CONCRETE : Items.RED_CONCRETE))
            .setName(Component.literal(isActive ? "§a§l● RUNNING" : (hasTool ? "§e§l○ READY" : "§c§l✕ NO TOOL")))
            .addLoreLine(Component.literal(""))
            .addLoreLine(Component.literal(isActive 
                ? "§7This operation is actively generating resources!"
                : (hasTool ? "§7Click START to begin operation" : "§7Insert a tool to enable this operation")))
        );
        
        String reqTool = getRequiredToolName(selectedTab);
        this.setSlot(40, new GuiElementBuilder()
            .setItem(getRequiredToolItem(selectedTab))
            .setName(Component.literal("§e§lRequired Tool"))
            .addLoreLine(Component.literal("§7This operation requires: §f" + reqTool))
        );
    }
    
    private void setupFooter() {
        for (int i = 45; i < 54; i++) {
            this.setSlot(i, new GuiElementBuilder()
                .setItem(Items.LIME_STAINED_GLASS_PANE)
                .setName(Component.literal(" "))
                .hideTooltip());
        }
        
        // Back button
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
                ? "§e§l📦 " + getTabDisplayName(selectedTab) + " Output"
                : "§7📦 " + getTabDisplayName(selectedTab) + " Output"))
            .addLoreLine(Component.literal("§7Items ready: §e" + tabItems))
            .setCount(Math.min(64, Math.max(1, tabItems)))
        );
        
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
        
        GuiElementBuilder builder = new GuiElementBuilder()
            .setItem(icon)
            .setName(Component.literal((selected ? "§a§l" : (active ? "§a" : "§7")) + name 
                + (active ? " §a●" : "")))
            .addLoreLine(Component.literal("§8" + description))
            .addLoreLine(Component.literal(toolReq));
        
        builder.addLoreLine(Component.literal(""));
        if (active) {
            builder.addLoreLine(Component.literal("§a✓ RUNNING"));
            builder.glow();
        } else if (hasTool) {
            builder.addLoreLine(Component.literal("§e○ Ready (tool inserted)"));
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
                data.setEstateTab(tabId);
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
                .setName(Component.literal("§7🔧 Tool Slot"))
                .addLoreLine(Component.literal("§8Insert: §f" + reqToolName))
                .addLoreLine(Component.literal(""))
                .addLoreLine(Component.literal("§eHold tool + click to insert"))
                .setCallback((index, type, action) -> {
                    tryInsertTool();
                });
        } else {
            return new GuiElementBuilder()
                .setItem(tool.getItem())
                .setName(Component.literal("§f" + formatItemName(tool.getItem())))
                .addLoreLine(Component.literal("§7Inserted in: §a" + getTabDisplayName(selectedTab)))
                .addLoreLine(Component.literal(""))
                .addLoreLine(Component.literal("§eClick to remove"))
                .setCallback((index, type, action) -> {
                    player.getInventory().add(tool);
                    data.setTabTool(MODULE, selectedTab, null);
                    data.setTabActive(MODULE, selectedTab, false);
                    PocketSounds.playClick(player);
                    player.sendSystemMessage(Component.literal("§a[Estate] §7Tool removed from " + getTabDisplayName(selectedTab)));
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
            player.sendSystemMessage(Component.literal("§a[Estate] §aTool inserted into " + getTabDisplayName(selectedTab) + "!"));
            setupGui();
            return;
        }
        
        ItemStack mainHand = player.getMainHandItem();
        if (!mainHand.isEmpty() && isValidTool(mainHand.getItem(), selectedTab)) {
            data.setTabTool(MODULE, selectedTab, mainHand.copy());
            player.setItemInHand(InteractionHand.MAIN_HAND, ItemStack.EMPTY);
            PocketSounds.playSuccess(player);
            player.sendSystemMessage(Component.literal("§a[Estate] §aTool inserted into " + getTabDisplayName(selectedTab) + "!"));
            setupGui();
            return;
        }
        
        PocketSounds.playError(player);
        String reqTool = getRequiredToolName(selectedTab);
        player.sendSystemMessage(Component.literal("§a[Estate] §cHold a §f" + reqTool + " §cand click!"));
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
                    player.sendSystemMessage(Component.literal("§a[Estate] §a" + getTabDisplayName(selectedTab) + " started!"));
                } else {
                    PocketSounds.playClick(player);
                    player.sendSystemMessage(Component.literal("§a[Estate] §7" + getTabDisplayName(selectedTab) + " stopped."));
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
        player.sendSystemMessage(Component.literal("§a[Estate] §aCollected " + totalCollected + " items from " + getTabDisplayName(selectedTab) + "!"));
        setupGui();
    }
    
    // ===============================
    // TOOL VALIDATION PER TAB
    // ===============================
    
    private boolean isValidTool(Item item, String tab) {
        return switch (tab) {
            case TAB_CULTIVATOR -> isHoe(item);
            case TAB_RANCHER -> isSword(item);
            case TAB_FORESTER -> isAxe(item);
            case TAB_BEEKEEPER -> item == Items.SHEARS;
            default -> false;
        };
    }
    
    private boolean isHoe(Item item) {
        return item == Items.WOODEN_HOE || item == Items.STONE_HOE ||
               item == Items.IRON_HOE || item == Items.GOLDEN_HOE ||
               item == Items.DIAMOND_HOE || item == Items.NETHERITE_HOE;
    }
    
    private boolean isSword(Item item) {
        return item == Items.WOODEN_SWORD || item == Items.STONE_SWORD ||
               item == Items.IRON_SWORD || item == Items.GOLDEN_SWORD ||
               item == Items.DIAMOND_SWORD || item == Items.NETHERITE_SWORD;
    }
    
    private boolean isAxe(Item item) {
        return item == Items.WOODEN_AXE || item == Items.STONE_AXE ||
               item == Items.IRON_AXE || item == Items.GOLDEN_AXE ||
               item == Items.DIAMOND_AXE || item == Items.NETHERITE_AXE;
    }
    
    private String getRequiredToolName(String tab) {
        return switch (tab) {
            case TAB_CULTIVATOR -> "Hoe";
            case TAB_RANCHER -> "Sword";
            case TAB_FORESTER -> "Axe";
            case TAB_BEEKEEPER -> "Shears";
            default -> "Tool";
        };
    }
    
    private Item getRequiredToolItem(String tab) {
        return switch (tab) {
            case TAB_CULTIVATOR -> Items.IRON_HOE;
            case TAB_RANCHER -> Items.IRON_SWORD;
            case TAB_FORESTER -> Items.IRON_AXE;
            case TAB_BEEKEEPER -> Items.SHEARS;
            default -> Items.STICK;
        };
    }
    
    private String getTabDisplayName(String tabId) {
        return switch (tabId) {
            case TAB_CULTIVATOR -> "Cultivator";
            case TAB_RANCHER -> "Rancher";
            case TAB_FORESTER -> "Forester";
            case TAB_BEEKEEPER -> "Beekeeper";
            default -> "Farming";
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
