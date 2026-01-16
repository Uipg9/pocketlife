package com.pocketlife.gui.dashboard;

import com.pocketlife.data.PlayerDataManager;
import com.pocketlife.data.PocketPlayerData;
import com.pocketlife.gui.PocketSounds;
import com.pocketlife.gui.PocketTheme;
import eu.pb4.sgui.api.elements.GuiElementBuilder;
import eu.pb4.sgui.api.gui.SimpleGui;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.item.Items;

/**
 * 📈 UPGRADE SCREEN
 * 
 * Allows players to spend coins to upgrade their module levels.
 * Higher levels = more resources per cycle!
 */
public class UpgradeScreen extends SimpleGui {
    
    private final ServerPlayer player;
    private final PocketPlayerData data;
    private final PocketDashboard parent;
    
    public UpgradeScreen(ServerPlayer player, PocketDashboard parent) {
        super(MenuType.GENERIC_9x3, player, false);
        this.player = player;
        this.data = PlayerDataManager.getData(player);
        this.parent = parent;
        
        setupGui();
        PocketSounds.playOpen(player);
    }
    
    private void setupGui() {
        this.setTitle(Component.literal("§6§l📈 UPGRADES §8| §7Spend coins to level up!"));
        
        // Fill background
        for (int i = 0; i < 27; i++) {
            this.setSlot(i, new GuiElementBuilder()
                .setItem(Items.BLACK_STAINED_GLASS_PANE)
                .setName(Component.literal(" "))
                .hideTooltip());
        }
        
        // Top row accent
        for (int i = 0; i < 9; i++) {
            this.setSlot(i, new GuiElementBuilder()
                .setItem(Items.GOLD_INGOT)
                .setName(Component.literal(" "))
                .hideTooltip());
        }
        
        // Show current balance
        this.setSlot(4, new GuiElementBuilder()
            .setItem(Items.GOLD_BLOCK)
            .setName(Component.literal("§6§l💰 Your Balance"))
            .addLoreLine(Component.literal(""))
            .addLoreLine(Component.literal("§7Coins: §a$" + String.format("%,d", data.getCoins())))
            .addLoreLine(Component.literal(""))
            .addLoreLine(Component.literal("§8Upgrade modules below!"))
        );
        
        // Module upgrade buttons
        this.setSlot(10, createUpgradeButton("Quarry", PocketTheme.ModuleTheme.QUARRY, 
            data.getQuarryLevel(), () -> {
                int cost = getUpgradeCost(data.getQuarryLevel());
                if (data.removeCoins(cost)) {
                    data.setQuarryLevel(data.getQuarryLevel() + 1);
                    return true;
                }
                return false;
            }));
        
        this.setSlot(11, createUpgradeButton("Estate", PocketTheme.ModuleTheme.ESTATE, 
            data.getEstateLevel(), () -> {
                int cost = getUpgradeCost(data.getEstateLevel());
                if (data.removeCoins(cost)) {
                    data.setEstateLevel(data.getEstateLevel() + 1);
                    return true;
                }
                return false;
            }));
        
        this.setSlot(12, createUpgradeButton("Arena", PocketTheme.ModuleTheme.ARENA, 
            data.getArenaLevel(), () -> {
                int cost = getUpgradeCost(data.getArenaLevel());
                if (data.removeCoins(cost)) {
                    data.setArenaLevel(data.getArenaLevel() + 1);
                    return true;
                }
                return false;
            }));
        
        this.setSlot(14, createUpgradeButton("Laboratory", PocketTheme.ModuleTheme.LABORATORY, 
            data.getLaboratoryLevel(), () -> {
                int cost = getUpgradeCost(data.getLaboratoryLevel());
                if (data.removeCoins(cost)) {
                    data.setLaboratoryLevel(data.getLaboratoryLevel() + 1);
                    return true;
                }
                return false;
            }));
        
        this.setSlot(16, createUpgradeButton("Terminal", PocketTheme.ModuleTheme.TERMINAL, 
            data.getTerminalLevel(), () -> {
                int cost = getUpgradeCost(data.getTerminalLevel());
                if (data.removeCoins(cost)) {
                    data.setTerminalLevel(data.getTerminalLevel() + 1);
                    return true;
                }
                return false;
            }));
        
        // Back button
        this.setSlot(22, new GuiElementBuilder()
            .setItem(Items.ARROW)
            .setName(Component.literal("§7◀ Back"))
            .addLoreLine(Component.literal("§8Return to Dashboard"))
            .setCallback((index, type, action) -> {
                PocketSounds.playClick(player);
                parent.open();
            })
        );
    }
    
    private GuiElementBuilder createUpgradeButton(String moduleName, PocketTheme.ModuleTheme theme, 
                                                   int currentLevel, java.util.function.BooleanSupplier upgrade) {
        int cost = getUpgradeCost(currentLevel);
        int maxLevel = 10;
        boolean canAfford = data.getCoins() >= cost;
        boolean atMax = currentLevel >= maxLevel;
        
        GuiElementBuilder builder = new GuiElementBuilder()
            .setItem(theme.icon)
            .setName(Component.literal(theme.color + "§l" + moduleName))
            .addLoreLine(Component.literal(""))
            .addLoreLine(Component.literal("§7Current Level: " + theme.color + "§l" + currentLevel + "§7/" + maxLevel))
            .addLoreLine(Component.literal(""));
        
        if (atMax) {
            builder.addLoreLine(Component.literal("§a§l✓ MAX LEVEL"));
            builder.glow();
        } else {
            builder.addLoreLine(Component.literal("§7Upgrade Cost: §e$" + String.format("%,d", cost)));
            builder.addLoreLine(Component.literal(""));
            builder.addLoreLine(Component.literal("§8Benefits:"));
            builder.addLoreLine(Component.literal("§8• +50% production speed"));
            builder.addLoreLine(Component.literal("§8• +Better loot tables"));
            builder.addLoreLine(Component.literal(""));
            
            if (canAfford) {
                builder.addLoreLine(Component.literal("§a§l⬆ Click to Upgrade!"));
            } else {
                builder.addLoreLine(Component.literal("§c✗ Not enough coins!"));
            }
        }
        
        builder.setCallback((index, type, action) -> {
            if (atMax) {
                PocketSounds.playError(player);
                player.sendSystemMessage(Component.literal("§c[Upgrade] §7" + moduleName + " is already at max level!"));
            } else if (upgrade.getAsBoolean()) {
                PocketSounds.playLevelUp(player);
                player.sendSystemMessage(Component.literal("§a[Upgrade] §7" + moduleName + " upgraded to level " + (currentLevel + 1) + "!"));
                setupGui(); // Refresh
            } else {
                PocketSounds.playError(player);
                player.sendSystemMessage(Component.literal("§c[Upgrade] §7Not enough coins! Need §e$" + cost));
            }
        });
        
        return builder;
    }
    
    /**
     * Calculate upgrade cost: 100 * level^2
     * Level 1->2: 100
     * Level 2->3: 400
     * Level 3->4: 900
     * Level 4->5: 1600
     * etc.
     */
    private int getUpgradeCost(int currentLevel) {
        return 100 * currentLevel * currentLevel;
    }
    
    @Override
    public void onClose() {
        PlayerDataManager.savePlayerData(player);
        super.onClose();
    }
}
