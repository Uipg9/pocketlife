package com.pocketlife.gui.dashboard;

import com.pocketlife.data.PlayerDataManager;
import com.pocketlife.data.PocketPlayerData;
import com.pocketlife.gui.PocketElements;
import com.pocketlife.gui.PocketSounds;
import com.pocketlife.gui.PocketTheme;
import com.pocketlife.gui.SellScreen;
import com.pocketlife.gui.modules.QuarryScreen;
import com.pocketlife.gui.modules.EstateScreen;
import com.pocketlife.gui.modules.ArenaScreen;
import com.pocketlife.gui.modules.LaboratoryScreen;
import com.pocketlife.gui.modules.TerminalScreen;
import com.pocketlife.gui.dashboard.UpgradeScreen;
import eu.pb4.sgui.api.elements.GuiElementBuilder;
import eu.pb4.sgui.api.gui.SimpleGui;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.item.Items;

/**
 * 💎 POCKET DASHBOARD - Enhanced Edition
 * 
 * The main hub of Pocket Life. A beautiful, immersive command center
 * that provides access to all modules with real-time status updates.
 * 
 * NEW FEATURES:
 * - Active operation counter with combo display
 * - Sell Shop quick access
 * - Total buffer value display
 * - Stats overview
 * 
 * Layout (9x6 = 54 slots):
 * ┌─────────────────────────────────────────────────────────┐
 * │  0   1   2   3   4   5   6   7   8  │ ← Header Row     │
 * │  9  10  11  12  13  14  15  16  17  │ ← Status Bar     │
 * │ 18  19  20  21  22  23  24  25  26  │ ← Spacer         │
 * │ 27  28  29  30  31  32  33  34  35  │ ← Module Icons   │
 * │ 36  37  38  39  40  41  42  43  44  │ ← Spacer         │
 * │ 45  46  47  48  49  50  51  52  53  │ ← Footer         │
 * └─────────────────────────────────────────────────────────┘
 */
public class PocketDashboard extends SimpleGui {
    
    private final ServerPlayer player;
    private final PocketPlayerData data;
    
    // Slot positions
    private static final int SLOT_PLAYER_HEAD = 4;  // Center top
    private static final int SLOT_WALLET = 1;
    private static final int SLOT_XP_TANK = 7;
    private static final int SLOT_SELL_SHOP = 3;    // NEW: Sell shop access
    private static final int SLOT_STATS = 5;        // NEW: Stats display
    
    // Module hero icon positions (centered row)
    private static final int SLOT_QUARRY = 20;
    private static final int SLOT_ESTATE = 21;
    private static final int SLOT_ARENA = 22;
    private static final int SLOT_LABORATORY = 23;
    private static final int SLOT_TERMINAL = 24;
    
    // Footer positions
    private static final int SLOT_NOTIFICATIONS = 45;
    private static final int SLOT_COLLECT_ALL = 47;  // NEW: Collect all button
    private static final int SLOT_HELP = 49;
    private static final int SLOT_SELL_QUICK = 51;   // NEW: Quick sell
    private static final int SLOT_SETTINGS = 53;
    
    public PocketDashboard(ServerPlayer player) {
        super(MenuType.GENERIC_9x6, player, false);
        this.player = player;
        this.data = PlayerDataManager.getData(player);
        
        setupGui();
        PocketSounds.playOpen(player);
    }
    
    private void setupGui() {
        // Set title with gradient effect
        this.setTitle(Component.literal("§6§l💎 POCKET LIFE §8§l| §7Dashboard"));
        
        // Fill background
        fillBackground();
        
        // Setup header (player info, wallet, XP)
        setupHeader();
        
        // Setup module icons
        setupModuleIcons();
        
        // Setup footer (notifications, help, settings)
        setupFooter();
    }
    
    private void fillBackground() {
        // Fill with dark slate theme
        for (int i = 0; i < 54; i++) {
            this.setSlot(i, PocketElements.darkFiller());
        }
        
        // Add accent border on top and bottom rows
        for (int i = 0; i < 9; i++) {
            this.setSlot(i, new GuiElementBuilder()
                .setItem(Items.ORANGE_STAINED_GLASS_PANE)
                .setName(Component.literal(" "))
                .hideTooltip());
        }
        for (int i = 45; i < 54; i++) {
            this.setSlot(i, new GuiElementBuilder()
                .setItem(Items.ORANGE_STAINED_GLASS_PANE)
                .setName(Component.literal(" "))
                .hideTooltip());
        }
    }
    
    private void setupHeader() {
        // Player Head (center) - Use simple skull for compatibility
        this.setSlot(SLOT_PLAYER_HEAD, new GuiElementBuilder()
            .setItem(Items.PLAYER_HEAD)
            .setName(Component.literal("§f§l" + player.getName().getString()))
            .addLoreLine(Component.literal("§7Welcome to Pocket Life!"))
            .addLoreLine(Component.literal(""))
            .addLoreLine(Component.literal("§8Your personal lifestyle hub"))
        );
        
        // Wallet (left side)
        this.setSlot(SLOT_WALLET, new GuiElementBuilder()
            .setItem(Items.GOLD_INGOT)
            .setName(Component.literal("§6§l💰 Wallet"))
            .addLoreLine(Component.literal(""))
            .addLoreLine(Component.literal("§7Balance: §a$" + String.format("%,d", data.getCoins())))
            .addLoreLine(Component.literal("§7Lifetime: §6$" + String.format("%,d", data.getLifetimeEarnings())))
            .addLoreLine(Component.literal(""))
            .addLoreLine(Component.literal("§eClick to open Upgrades!"))
            .setCallback((index, type, action) -> {
                PocketSounds.playCoin(player);
                new UpgradeScreen(player, this).open();
            })
        );
        
        // Sell Shop (new - slot 3)
        this.setSlot(SLOT_SELL_SHOP, new GuiElementBuilder()
            .setItem(Items.EMERALD)
            .setName(Component.literal("§a§l💎 Sell Shop"))
            .addLoreLine(Component.literal(""))
            .addLoreLine(Component.literal("§7Sell items for coins!"))
            .addLoreLine(Component.literal(""))
            .addLoreLine(Component.literal("§8• Sell from buffers"))
            .addLoreLine(Component.literal("§8• Sell from inventory"))
            .addLoreLine(Component.literal("§8• View price guide"))
            .addLoreLine(Component.literal(""))
            .addLoreLine(Component.literal("§eClick to open!"))
            .setCallback((index, type, action) -> {
                PocketSounds.playCoin(player);
                SellScreen.open(player);
            })
        );
        
        // Stats display (new - slot 5)
        data.updateCombo(); // Update combo count
        int activeOps = data.getActiveCombo();
        double comboMult = data.getComboMultiplier();
        
        this.setSlot(SLOT_STATS, new GuiElementBuilder()
            .setItem(activeOps > 0 ? Items.CLOCK : Items.PAPER)
            .setName(Component.literal("§e§l📊 Status"))
            .addLoreLine(Component.literal(""))
            .addLoreLine(Component.literal("§7Active Operations: " + (activeOps > 0 ? "§a" : "§c") + activeOps))
            .addLoreLine(Component.literal("§7Combo Bonus: §6" + String.format("%.0f", (comboMult - 1) * 100) + "%"))
            .addLoreLine(Component.literal("§7Highest Combo: §b" + data.getHighestCombo()))
            .addLoreLine(Component.literal(""))
            .addLoreLine(Component.literal("§7Items Collected: §f" + String.format("%,d", data.getLifetimeItemsCollected())))
            .addLoreLine(Component.literal("§7Sold Value: §6$" + String.format("%,d", data.getLifetimeSellValue())))
        );
        
        // XP Tank (right side)
        int playerLevel = player.experienceLevel;
        this.setSlot(SLOT_XP_TANK, new GuiElementBuilder()
            .setItem(Items.EXPERIENCE_BOTTLE)
            .setName(Component.literal("§b§l✨ XP Tank"))
            .addLoreLine(Component.literal(""))
            .addLoreLine(Component.literal("§7Stored: §b" + String.format("%,d", data.getStoredXp()) + " XP"))
            .addLoreLine(Component.literal("§7Your Level: §a" + playerLevel))
            .addLoreLine(Component.literal(""))
            .addLoreLine(Component.literal("§eClick to deposit/withdraw"))
            .setCallback((index, type, action) -> {
                PocketSounds.playSmallSuccess(player);
                new XPTankScreen(player, this).open();
            })
        );
    }
    
    private void setupModuleIcons() {
        // Row of descriptive text above modules
        this.setSlot(13, new GuiElementBuilder()
            .setItem(Items.PAPER)
            .setName(Component.literal("§e§lChoose a Module"))
            .addLoreLine(Component.literal("§7Click any icon below to open that department"))
            .addLoreLine(Component.literal(""))
            .addLoreLine(Component.literal("§8Each module has unique tools and features"))
        );
        
        // ⛏️ THE QUARRY - Mining Hub
        this.setSlot(SLOT_QUARRY, createModuleIcon(
            PocketTheme.ModuleTheme.QUARRY,
            data.getQuarryLevel(),
            data.isQuarryActive(),
            "Manage mining, excavation",
            "and ore processing",
            () -> new QuarryScreen(player).open()
        ));
        
        // 🌾 THE ESTATE - Agriculture Hub
        this.setSlot(SLOT_ESTATE, createModuleIcon(
            PocketTheme.ModuleTheme.ESTATE,
            data.getEstateLevel(),
            data.isEstateActive(),
            "Manage crops, forestry",
            "and animal husbandry",
            () -> new EstateScreen(player).open()
        ));
        
        // ⚔️ THE ARENA - Combat Hub
        this.setSlot(SLOT_ARENA, createModuleIcon(
            PocketTheme.ModuleTheme.ARENA,
            data.getArenaLevel(),
            data.isArenaActive(),
            "Manage combat, defense",
            "and monster hunting",
            () -> new ArenaScreen(player).open()
        ));
        
        // ⚗️ THE LABORATORY - Science Hub
        this.setSlot(SLOT_LABORATORY, createModuleIcon(
            PocketTheme.ModuleTheme.LABORATORY,
            data.getLaboratoryLevel(),
            data.isLaboratoryActive(),
            "Manage potions, enchants",
            "and research",
            () -> new LaboratoryScreen(player).open()
        ));
        
        // 🚀 THE TERMINAL - Jobs Hub
        this.setSlot(SLOT_TERMINAL, createModuleIcon(
            PocketTheme.ModuleTheme.TERMINAL,
            data.getTerminalLevel(),
            data.isTerminalActive(),
            "Manage deliveries, jobs",
            "and logistics",
            () -> new TerminalScreen(player).open()
        ));
        
        // Add decorative spacers around modules
        int[] spacerSlots = {19, 25, 28, 29, 30, 31, 32, 33, 34, 35};
        for (int slot : spacerSlots) {
            this.setSlot(slot, new GuiElementBuilder()
                .setItem(Items.BLACK_STAINED_GLASS_PANE)
                .setName(Component.literal(" "))
                .hideTooltip());
        }
    }
    
    private GuiElementBuilder createModuleIcon(PocketTheme.ModuleTheme theme, int level, 
                                                boolean active, String desc1, String desc2,
                                                Runnable onClick) {
        GuiElementBuilder builder = new GuiElementBuilder()
            .setItem(theme.icon)
            .setName(Component.literal(theme.getFormattedTitle()))
            .addLoreLine(Component.literal(theme.getFormattedSubtitle()))
            .addLoreLine(Component.literal(""))
            .addLoreLine(Component.literal("§8" + desc1))
            .addLoreLine(Component.literal("§8" + desc2))
            .addLoreLine(Component.literal(""))
            .addLoreLine(Component.literal("§7Level: " + theme.color + "§l" + level))
            .addLoreLine(Component.literal("§7Status: " + (active 
                ? "§a§l● ACTIVE" 
                : "§7○ Inactive")))
            .addLoreLine(Component.literal(""))
            .addLoreLine(Component.literal("§e§lClick to open!"))
            .setCallback((index, type, action) -> {
                PocketSounds.playClick(player);
                onClick.run();
            });
        
        if (active) {
            builder.glow();
        }
        
        return builder;
    }
    
    private void setupFooter() {
        // 🔔 Notifications (bottom-left)
        int unread = data.getUnreadNotifications();
        this.setSlot(SLOT_NOTIFICATIONS, new GuiElementBuilder()
            .setItem(unread > 0 ? Items.BELL : Items.IRON_INGOT)
            .setName(Component.literal(unread > 0 
                ? "§c§l🔔 Notifications §7(" + unread + ")"
                : "§7🔔 Notifications"))
            .addLoreLine(Component.literal(unread > 0
                ? "§eYou have " + unread + " unread!"
                : "§8No new notifications"))
            .addLoreLine(Component.literal(""))
            .addLoreLine(Component.literal("§7Click to view"))
            .setCallback((index, type, action) -> {
                PocketSounds.playNotification(player);
                data.clearNotifications();
                player.sendSystemMessage(Component.literal("§a[Notifications] §7All caught up!"));
                refresh();
            })
        );
        
        // 📦 COLLECT ALL (new - slot 47)
        int totalBuffered = getTotalBufferedItems();
        this.setSlot(SLOT_COLLECT_ALL, new GuiElementBuilder()
            .setItem(totalBuffered > 0 ? Items.CHEST : Items.BARRIER)
            .setName(Component.literal("§6§l📦 Collect All"))
            .addLoreLine(Component.literal(""))
            .addLoreLine(Component.literal("§7Total Items: §f" + totalBuffered))
            .addLoreLine(Component.literal(""))
            .addLoreLine(totalBuffered > 0 
                ? Component.literal("§eClick to collect everything!")
                : Component.literal("§8No items to collect"))
            .setCallback((index, type, action) -> {
                if (totalBuffered > 0) {
                    collectAllBuffers();
                    PocketSounds.playSmallSuccess(player);
                    refresh();
                }
            })
        );
        
        // ❓ Help (bottom-center)
        this.setSlot(SLOT_HELP, new GuiElementBuilder()
            .setItem(Items.BOOK)
            .setName(Component.literal("§e§l❓ Help & Guide"))
            .addLoreLine(Component.literal("§7Learn how to use Pocket Life"))
            .addLoreLine(Component.literal(""))
            .addLoreLine(Component.literal("§8• Module tutorials"))
            .addLoreLine(Component.literal("§8• Tool guide"))
            .addLoreLine(Component.literal("§8• Tips & tricks"))
            .addLoreLine(Component.literal(""))
            .addLoreLine(Component.literal("§eClick to open guide"))
            .setCallback((index, type, action) -> {
                PocketSounds.playPageTurn(player);
                new HelpScreen(player, this).open();
            })
        );
        
        // 💰 Quick Sell (new - slot 51)
        this.setSlot(SLOT_SELL_QUICK, new GuiElementBuilder()
            .setItem(Items.GOLD_NUGGET)
            .setName(Component.literal("§6§l💰 Quick Sell"))
            .addLoreLine(Component.literal(""))
            .addLoreLine(Component.literal("§7Sell all buffered items"))
            .addLoreLine(Component.literal("§7for coins instantly!"))
            .addLoreLine(Component.literal(""))
            .addLoreLine(Component.literal("§eClick for Sell Shop"))
            .setCallback((index, type, action) -> {
                PocketSounds.playCoin(player);
                SellScreen.open(player);
            })
        );
        
        // ⚙️ Settings (bottom-right)
        this.setSlot(SLOT_SETTINGS, new GuiElementBuilder()
            .setItem(Items.COMPARATOR)
            .setName(Component.literal("§e§l⚙️ Settings"))
            .addLoreLine(Component.literal("§7Configure your preferences"))
            .addLoreLine(Component.literal(""))
            .addLoreLine(Component.literal("§8• " + (data.isSoundEnabled() ? "§a✓" : "§c✗") + " §8Sound Effects"))
            .addLoreLine(Component.literal("§8• " + (data.isChatAlertsEnabled() ? "§a✓" : "§c✗") + " §8Chat Alerts"))
            .addLoreLine(Component.literal("§8• " + (data.isToastEnabled() ? "§a✓" : "§c✗") + " §8Toast Notifications"))
            .addLoreLine(Component.literal(""))
            .addLoreLine(Component.literal("§eClick to configure"))
            .setCallback((index, type, action) -> {
                PocketSounds.playClick(player);
                new SettingsScreen(player, this).open();
            })
        );
    }
    
    /**
     * Get total items across all module buffers
     */
    private int getTotalBufferedItems() {
        int total = 0;
        total += data.getModuleBufferTotal("quarry");
        total += data.getModuleBufferTotal("estate");
        total += data.getModuleBufferTotal("arena");
        total += data.getModuleBufferTotal("laboratory");
        total += data.getModuleBufferTotal("terminal");
        return total;
    }
    
    /**
     * Collect all items from all module buffers
     */
    private void collectAllBuffers() {
        String[] modules = {"quarry", "estate", "arena", "laboratory", "terminal"};
        int totalCollected = 0;
        
        for (String module : modules) {
            for (String tab : data.getTabsForModule(module)) {
                var buffer = data.getTabBuffer(module, tab);
                for (var entry : buffer.entrySet()) {
                    net.minecraft.world.item.ItemStack stack = new net.minecraft.world.item.ItemStack(
                        entry.getKey(), entry.getValue());
                    player.getInventory().add(stack);
                    if (!stack.isEmpty()) {
                        player.drop(stack, false);
                    }
                    totalCollected += entry.getValue();
                }
                data.clearTabBuffer(module, tab);
            }
        }
        
        data.addItemsCollected(totalCollected);
        PlayerDataManager.savePlayerData(player);
        
        if (totalCollected > 0) {
            player.sendSystemMessage(Component.literal("§a[Collect] §7Collected §f" + totalCollected + " items §7from all modules!"));
        }
    }
    
    /**
     * Refresh the GUI to update dynamic content
     */
    public void refresh() {
        setupGui();
    }
    
    @Override
    public void onClose() {
        PocketSounds.playClose(player);
        PlayerDataManager.savePlayerData(player);
        super.onClose();
    }
}
