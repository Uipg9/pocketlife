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

import java.util.Map;

/**
 * 📦 THE TERMINAL - Commerce Hub (Redesigned!)
 * 
 * SPECIAL: Terminal is mostly PASSIVE - generates coins without tools!
 * 
 * Tabs:
 *   • Courier: Passive coin generation (no tool needed)
 *   • Merchant: Trading bonuses (Emerald optional)
 *   • Contractor: Build contracts (no tool needed)
 *   • Broker: Investment returns (Emerald optional)
 */
public class TerminalScreen extends SimpleGui {
    
    private static final String MODULE = "terminal";
    
    private final ServerPlayer player;
    private final PocketPlayerData data;
    private String selectedTab;
    
    private static final String TAB_COURIER = "courier";       // Passive - no tool
    private static final String TAB_MERCHANT = "merchant";     // Emerald optional
    private static final String TAB_CONTRACTOR = "contractor"; // Passive - no tool
    private static final String TAB_BROKER = "broker";         // Emerald optional
    
    public TerminalScreen(ServerPlayer player) {
        super(MenuType.GENERIC_9x6, player, false);
        this.player = player;
        this.data = PlayerDataManager.getData(player);
        this.selectedTab = data.getTerminalTab();
        
        setupGui();
        PocketSounds.playOpen(player);
    }
    
    private void setupGui() {
        String tabName = getTabDisplayName(selectedTab);
        boolean tabActive = data.isTabActive(MODULE, selectedTab);
        
        this.setTitle(Component.literal("§6§l📦 THE TERMINAL §8| §7" + tabName + 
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
        
        // Orange accent for top row
        for (int i = 0; i < 9; i++) {
            this.setSlot(i, new GuiElementBuilder()
                .setItem(Items.ORANGE_STAINED_GLASS_PANE)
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
            .setItem(Items.ENDER_CHEST)
            .setName(Component.literal("§6§l📦 The Terminal"))
            .addLoreLine(Component.literal("§7Commerce & Delivery Hub"))
            .addLoreLine(Component.literal(""))
            .addLoreLine(Component.literal("§7Level: §6" + data.getTerminalLevel()))
            .addLoreLine(Component.literal("§7Active Jobs: " + (activeTabs > 0 ? "§a" + activeTabs : "§7None")))
            .addLoreLine(Component.literal("§7Bonus Items: §e" + totalBuffer))
            .addLoreLine(Component.literal(""))
            .addLoreLine(Component.literal("§e§l💰 Coins: §f" + String.format("%,d", data.getCoins())))
        );
        
        this.setSlot(6, new GuiElementBuilder()
            .setItem(Items.PAPER)
            .setName(Component.literal("§d§l📊 Statistics"))
            .addLoreLine(Component.literal("§7Deliveries: §f" + String.format("%,d", data.getTotalDeliveries())))
            .addLoreLine(Component.literal("§7Module Level: §f" + data.getTerminalLevel()))
        );
        
        // Terminal doesn't require tools for most tabs
        this.setSlot(7, createOptionalBoostSlot());
        this.setSlot(8, createActionButton());
    }
    
    private void setupTabs() {
        this.setSlot(9, createTabButton(TAB_COURIER, Items.CHEST_MINECART, 
            "Courier", "Deliver Packages", "§a§lNo tool required!"));
        
        this.setSlot(18, createTabButton(TAB_MERCHANT, Items.EMERALD,
            "Merchant", "Trade Goods", "§7Boost: §fEmerald (optional)"));
        
        this.setSlot(27, createTabButton(TAB_CONTRACTOR, Items.BRICKS,
            "Contractor", "Build Contracts", "§a§lNo tool required!"));
        
        this.setSlot(36, createTabButton(TAB_BROKER, Items.GOLD_INGOT,
            "Broker", "Investments", "§7Boost: §fEmerald (optional)"));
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
                .setItem(Items.MINECART)
                .setName(Component.literal("§7No Bonus Items Yet"))
                .addLoreLine(Component.literal("§8Start jobs to earn coins + bonus items"))
            );
        }
    }
    
    private void setupTabInfo() {
        boolean isActive = data.isTabActive(MODULE, selectedTab);
        
        // Terminal tabs are always "ready" - no tool required
        this.setSlot(13, new GuiElementBuilder()
            .setItem(isActive ? Items.LIME_CONCRETE : Items.YELLOW_CONCRETE)
            .setName(Component.literal(isActive ? "§a§l● WORKING" : "§e§l○ READY"))
            .addLoreLine(Component.literal(""))
            .addLoreLine(Component.literal(isActive 
                ? "§7Earning coins and bonus items!"
                : "§7Click START to begin earning!"))
            .addLoreLine(Component.literal(""))
            .addLoreLine(Component.literal("§e💰 " + getTabEarningInfo(selectedTab)))
        );
        
        // Coin earning info
        int level = data.getTerminalLevel();
        int baseCoins = 3 + level;
        
        this.setSlot(40, new GuiElementBuilder()
            .setItem(Items.GOLD_INGOT)
            .setName(Component.literal("§e§lEarning Rate"))
            .addLoreLine(Component.literal("§7Base: §e" + baseCoins + " coins §7per cycle"))
            .addLoreLine(Component.literal("§7Level Bonus: §a+" + (level * 2) + " coins"))
            .addLoreLine(Component.literal(""))
            .addLoreLine(Component.literal("§8Plus bonus items occasionally!"))
        );
    }
    
    private void setupFooter() {
        for (int i = 45; i < 54; i++) {
            this.setSlot(i, new GuiElementBuilder()
                .setItem(Items.ORANGE_STAINED_GLASS_PANE)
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
        
        // Show coins prominently
        this.setSlot(47, new GuiElementBuilder()
            .setItem(Items.SUNFLOWER)
            .setName(Component.literal("§e§l💰 Your Coins"))
            .addLoreLine(Component.literal("§fBalance: §e" + String.format("%,d", data.getCoins()) + " coins"))
            .addLoreLine(Component.literal(""))
            .addLoreLine(Component.literal("§8Use coins to upgrade modules!"))
        );
        
        int tabItems = data.getTabBufferTotal(MODULE, selectedTab);
        
        this.setSlot(49, new GuiElementBuilder()
            .setItem(tabItems > 0 ? Items.CHEST : Items.BARREL)
            .setName(Component.literal(tabItems > 0 
                ? "§e§l📦 Bonus Items"
                : "§7📦 Bonus Items"))
            .addLoreLine(Component.literal("§7Items ready: §e" + tabItems))
            .setCount(Math.min(64, Math.max(1, tabItems)))
        );
        
        this.setSlot(53, new GuiElementBuilder()
            .setItem(tabItems > 0 ? Items.HOPPER : Items.GRAY_DYE)
            .setName(Component.literal(tabItems > 0 
                ? "§a§l⬇ Collect Bonus"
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
        int bufferCount = data.getTabBufferTotal(MODULE, tabId);
        
        GuiElementBuilder builder = new GuiElementBuilder()
            .setItem(icon)
            .setName(Component.literal((selected ? "§6§l" : (active ? "§a" : "§7")) + name 
                + (active ? " §a●" : "")))
            .addLoreLine(Component.literal("§8" + description))
            .addLoreLine(Component.literal(toolReq));
        
        builder.addLoreLine(Component.literal(""));
        if (active) {
            builder.addLoreLine(Component.literal("§a✓ EARNING COINS"));
            builder.glow();
        } else {
            builder.addLoreLine(Component.literal("§e○ Ready to start"));
        }
        
        if (bufferCount > 0) {
            builder.addLoreLine(Component.literal("§7Bonus: §e" + bufferCount + " items"));
        }
        
        if (!selected) {
            builder.addLoreLine(Component.literal(""));
            builder.addLoreLine(Component.literal("§eClick to view"));
        }
        
        builder.setCallback((index, type, action) -> {
            if (!selected) {
                PocketSounds.playClick(player);
                selectedTab = tabId;
                data.setTerminalTab(tabId);
                setupGui();
            }
        });
        
        return builder;
    }
    
    private GuiElementBuilder createOptionalBoostSlot() {
        ItemStack tool = data.getTabTool(MODULE, selectedTab);
        boolean needsBoost = selectedTab.equals(TAB_MERCHANT) || selectedTab.equals(TAB_BROKER);
        
        if (!needsBoost) {
            return new GuiElementBuilder()
                .setItem(Items.LIME_STAINED_GLASS_PANE)
                .setName(Component.literal("§a§lNo Boost Needed"))
                .addLoreLine(Component.literal("§7This job works automatically!"))
                .addLoreLine(Component.literal("§8Just click START to earn coins"));
        }
        
        if (tool.isEmpty()) {
            return new GuiElementBuilder()
                .setItem(Items.LIGHT_GRAY_STAINED_GLASS_PANE)
                .setName(Component.literal("§7💎 Optional Boost"))
                .addLoreLine(Component.literal("§8Insert Emerald for +50% coins!"))
                .addLoreLine(Component.literal(""))
                .addLoreLine(Component.literal("§7This is optional - job works without"))
                .addLoreLine(Component.literal("§eHold Emerald + click to boost"))
                .setCallback((index, type, action) -> {
                    tryInsertBoost();
                });
        } else {
            return new GuiElementBuilder()
                .setItem(Items.EMERALD)
                .setName(Component.literal("§a§l💎 BOOSTED"))
                .addLoreLine(Component.literal("§a+50% coin bonus active!"))
                .addLoreLine(Component.literal(""))
                .addLoreLine(Component.literal("§eClick to remove boost"))
                .glow()
                .setCallback((index, type, action) -> {
                    player.getInventory().add(tool);
                    data.setTabTool(MODULE, selectedTab, null);
                    PocketSounds.playClick(player);
                    player.sendSystemMessage(Component.literal("§6[Terminal] §7Boost removed"));
                    setupGui();
                });
        }
    }
    
    private void tryInsertBoost() {
        ItemStack carried = player.containerMenu.getCarried();
        if (!carried.isEmpty() && carried.getItem() == Items.EMERALD) {
            data.setTabTool(MODULE, selectedTab, carried.copy());
            player.containerMenu.setCarried(ItemStack.EMPTY);
            PocketSounds.playSuccess(player);
            player.sendSystemMessage(Component.literal("§6[Terminal] §a+50% coin boost activated!"));
            setupGui();
            return;
        }
        
        ItemStack mainHand = player.getMainHandItem();
        if (!mainHand.isEmpty() && mainHand.getItem() == Items.EMERALD) {
            data.setTabTool(MODULE, selectedTab, mainHand.copy());
            player.setItemInHand(net.minecraft.world.InteractionHand.MAIN_HAND, ItemStack.EMPTY);
            PocketSounds.playSuccess(player);
            player.sendSystemMessage(Component.literal("§6[Terminal] §a+50% coin boost activated!"));
            setupGui();
            return;
        }
        
        PocketSounds.playError(player);
        player.sendSystemMessage(Component.literal("§6[Terminal] §7Hold an §aEmerald §7to boost earnings!"));
    }
    
    private GuiElementBuilder createActionButton() {
        boolean active = data.isTabActive(MODULE, selectedTab);
        
        // Terminal always works - no tool required!
        return new GuiElementBuilder()
            .setItem(active ? Items.RED_CONCRETE : Items.LIME_CONCRETE)
            .setName(Component.literal(active ? "§c§l■ STOP" : "§a§l▶ START"))
            .addLoreLine(Component.literal(active
                ? "§7Click to stop earning"
                : "§7Click to start earning coins!"))
            .setCallback((index, type, action) -> {
                boolean newState = data.toggleTabActive(MODULE, selectedTab);
                if (newState) {
                    PocketSounds.playSuccess(player);
                    player.sendSystemMessage(Component.literal("§6[Terminal] §a" + getTabDisplayName(selectedTab) + " job started! Earning coins..."));
                } else {
                    PocketSounds.playClick(player);
                    player.sendSystemMessage(Component.literal("§6[Terminal] §7" + getTabDisplayName(selectedTab) + " job stopped."));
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
        player.sendSystemMessage(Component.literal("§6[Terminal] §aCollected " + totalCollected + " bonus items!"));
        setupGui();
    }
    
    private String getTabDisplayName(String tabId) {
        return switch (tabId) {
            case TAB_COURIER -> "Courier";
            case TAB_MERCHANT -> "Merchant";
            case TAB_CONTRACTOR -> "Contractor";
            case TAB_BROKER -> "Broker";
            default -> "Commerce";
        };
    }
    
    private String getTabEarningInfo(String tabId) {
        int level = data.getTerminalLevel();
        int base = 3 + level;
        return switch (tabId) {
            case TAB_COURIER -> base + " coins per delivery";
            case TAB_MERCHANT -> base + " coins per trade (boostable)";
            case TAB_CONTRACTOR -> (base + 2) + " coins per contract";
            case TAB_BROKER -> (base + 3) + " coins per investment (boostable)";
            default -> base + " coins";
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
