package com.pocketlife.gui.dashboard;

import com.pocketlife.data.PlayerDataManager;
import com.pocketlife.data.PocketPlayerData;
import com.pocketlife.gui.PocketElements;
import com.pocketlife.gui.PocketSounds;
import com.pocketlife.gui.PocketTheme;
import eu.pb4.sgui.api.elements.GuiElementBuilder;
import eu.pb4.sgui.api.gui.SimpleGui;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.item.Items;

/**
 * ✨ XP TANK SCREEN
 * 
 * Deposit and withdraw experience points
 * Never lose XP to death again!
 */
public class XPTankScreen extends SimpleGui {
    
    private final ServerPlayer player;
    private final PocketPlayerData data;
    private final PocketDashboard parentGui;
    
    public XPTankScreen(ServerPlayer player, PocketDashboard parentGui) {
        super(MenuType.GENERIC_9x3, player, false);
        this.player = player;
        this.data = PlayerDataManager.getData(player);
        this.parentGui = parentGui;
        
        setupGui();
    }
    
    private void setupGui() {
        this.setTitle(Component.literal("§b§l✨ XP Tank"));
        
        // Fill background
        for (int i = 0; i < 27; i++) {
            this.setSlot(i, new GuiElementBuilder()
                .setItem(Items.LIGHT_BLUE_STAINED_GLASS_PANE)
                .setName(Component.literal(" "))
                .hideTooltip());
        }
        
        // Back button
        this.setSlot(0, new GuiElementBuilder()
            .setItem(Items.ARROW)
            .setName(Component.literal("§7◀ Back"))
            .addLoreLine(Component.literal("§8Return to Dashboard"))
            .setCallback((index, type, action) -> {
                PocketSounds.playClick(player);
                parentGui.refresh();
                parentGui.open();
            })
        );
        
        // XP Tank display
        int storedXp = data.getStoredXp();
        int playerXp = calculateTotalXp(player);
        int playerLevel = player.experienceLevel;
        
        this.setSlot(4, new GuiElementBuilder()
            .setItem(Items.EXPERIENCE_BOTTLE)
            .setName(Component.literal("§b§l✨ XP Tank Status"))
            .addLoreLine(Component.literal(""))
            .addLoreLine(Component.literal("§7Stored: §b" + String.format("%,d", storedXp) + " XP"))
            .addLoreLine(Component.literal("§7Your XP: §a" + String.format("%,d", playerXp) + " XP §8(Level " + playerLevel + ")"))
            .addLoreLine(Component.literal(""))
            .addLoreLine(Component.literal(PocketTheme.createProgressBar(
                Math.min(1.0, storedXp / 10000.0), 20, "§b", "§8")))
        );
        
        // Deposit buttons
        this.setSlot(10, createDepositButton("1 Level", 1));
        this.setSlot(11, createDepositButton("5 Levels", 5));
        this.setSlot(12, createDepositButton("All", -1));
        
        // Withdraw buttons
        this.setSlot(14, createWithdrawButton("100 XP", 100));
        this.setSlot(15, createWithdrawButton("1000 XP", 1000));
        this.setSlot(16, createWithdrawButton("All", -1));
    }
    
    private GuiElementBuilder createDepositButton(String label, int levels) {
        boolean isAll = levels == -1;
        int playerLevel = player.experienceLevel;
        boolean canDeposit = playerLevel > 0;
        
        return new GuiElementBuilder()
            .setItem(canDeposit ? Items.HOPPER : Items.GRAY_DYE)
            .setName(Component.literal((canDeposit ? "§a" : "§7") + "⬇ Deposit " + label))
            .addLoreLine(Component.literal(isAll 
                ? "§8Store all your XP"
                : "§8Store " + levels + " level(s) worth"))
            .addLoreLine(Component.literal(""))
            .addLoreLine(Component.literal(canDeposit ? "§eClick to deposit" : "§8No XP to deposit"))
            .setCallback((index, type, action) -> {
                if (!canDeposit) {
                    PocketSounds.playError(player);
                    return;
                }
                
                int xpToStore;
                if (isAll) {
                    xpToStore = calculateTotalXp(player);
                    player.giveExperiencePoints(-xpToStore);
                } else {
                    int targetLevel = Math.max(0, player.experienceLevel - levels);
                    xpToStore = calculateTotalXp(player) - xpForLevel(targetLevel);
                    player.giveExperienceLevels(-levels);
                }
                
                data.addStoredXp(xpToStore);
                PocketSounds.playSmallSuccess(player);
                player.sendSystemMessage(Component.literal("§b[XP Tank] §aDeposited " + String.format("%,d", xpToStore) + " XP!"));
                setupGui();
            });
    }
    
    private GuiElementBuilder createWithdrawButton(String label, int amount) {
        boolean isAll = amount == -1;
        int storedXp = data.getStoredXp();
        int actualAmount = isAll ? storedXp : Math.min(amount, storedXp);
        boolean canWithdraw = storedXp > 0;
        
        return new GuiElementBuilder()
            .setItem(canWithdraw ? Items.DROPPER : Items.GRAY_DYE)
            .setName(Component.literal((canWithdraw ? "§b" : "§7") + "⬆ Withdraw " + label))
            .addLoreLine(Component.literal(isAll 
                ? "§8Retrieve all stored XP"
                : "§8Retrieve " + actualAmount + " XP"))
            .addLoreLine(Component.literal(""))
            .addLoreLine(Component.literal(canWithdraw ? "§eClick to withdraw" : "§8No XP stored"))
            .setCallback((index, type, action) -> {
                if (!canWithdraw) {
                    PocketSounds.playError(player);
                    return;
                }
                
                player.giveExperiencePoints(actualAmount);
                data.setStoredXp(storedXp - actualAmount);
                PocketSounds.playSmallSuccess(player);
                player.sendSystemMessage(Component.literal("§b[XP Tank] §aWithdrew " + String.format("%,d", actualAmount) + " XP!"));
                setupGui();
            });
    }
    
    /**
     * Calculate total XP from player's level and progress
     */
    private int calculateTotalXp(ServerPlayer player) {
        return xpForLevel(player.experienceLevel) + 
               (int)(player.experienceProgress * player.getXpNeededForNextLevel());
    }
    
    /**
     * Calculate XP required to reach a given level
     */
    private int xpForLevel(int level) {
        if (level <= 16) {
            return level * level + 6 * level;
        } else if (level <= 31) {
            return (int)(2.5 * level * level - 40.5 * level + 360);
        } else {
            return (int)(4.5 * level * level - 162.5 * level + 2220);
        }
    }
    
    @Override
    public void onClose() {
        PlayerDataManager.savePlayerData(player);
        super.onClose();
    }
}
