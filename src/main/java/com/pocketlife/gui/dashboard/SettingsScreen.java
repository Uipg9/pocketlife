package com.pocketlife.gui.dashboard;

import com.pocketlife.data.PlayerDataManager;
import com.pocketlife.data.PocketPlayerData;
import com.pocketlife.gui.PocketElements;
import com.pocketlife.gui.PocketSounds;
import eu.pb4.sgui.api.elements.GuiElementBuilder;
import eu.pb4.sgui.api.gui.SimpleGui;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.item.Items;

/**
 * ⚙️ SETTINGS SCREEN
 * 
 * Configure Pocket Life preferences:
 * - Sound Effects
 * - Chat Alerts  
 * - Toast Notifications
 */
public class SettingsScreen extends SimpleGui {
    
    private final ServerPlayer player;
    private final PocketPlayerData data;
    private final PocketDashboard parentGui;
    
    public SettingsScreen(ServerPlayer player, PocketDashboard parentGui) {
        super(MenuType.GENERIC_9x3, player, false);
        this.player = player;
        this.data = PlayerDataManager.getData(player);
        this.parentGui = parentGui;
        
        setupGui();
    }
    
    private void setupGui() {
        this.setTitle(Component.literal("§e§l⚙️ Settings"));
        
        // Fill background
        for (int i = 0; i < 27; i++) {
            this.setSlot(i, PocketElements.darkFiller());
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
        
        // Title
        this.setSlot(4, new GuiElementBuilder()
            .setItem(Items.COMPARATOR)
            .setName(Component.literal("§e§lPreferences"))
            .addLoreLine(Component.literal("§7Customize your experience"))
        );
        
        // Sound Effects Toggle
        this.setSlot(11, createToggle(
            "🔊 Sound Effects",
            "Play UI sounds",
            data.isSoundEnabled(),
            () -> {
                data.setSoundEnabled(!data.isSoundEnabled());
                if (data.isSoundEnabled()) {
                    PocketSounds.playClick(player);
                }
                refresh();
            }
        ));
        
        // Chat Alerts Toggle
        this.setSlot(13, createToggle(
            "💬 Chat Alerts",
            "Show messages in chat",
            data.isChatAlertsEnabled(),
            () -> {
                data.setChatAlertsEnabled(!data.isChatAlertsEnabled());
                PocketSounds.playClick(player);
                refresh();
            }
        ));
        
        // Toast Notifications Toggle
        this.setSlot(15, createToggle(
            "🔔 Toast Notifications",
            "Show popup notifications",
            data.isToastEnabled(),
            () -> {
                data.setToastEnabled(!data.isToastEnabled());
                PocketSounds.playClick(player);
                refresh();
            }
        ));
    }
    
    private GuiElementBuilder createToggle(String name, String description, boolean enabled, Runnable onClick) {
        return new GuiElementBuilder()
            .setItem(enabled ? Items.LIME_DYE : Items.GRAY_DYE)
            .setName(Component.literal((enabled ? "§a" : "§7") + name))
            .addLoreLine(Component.literal("§8" + description))
            .addLoreLine(Component.literal(""))
            .addLoreLine(Component.literal(enabled ? "§a✓ Enabled" : "§7○ Disabled"))
            .addLoreLine(Component.literal(""))
            .addLoreLine(Component.literal("§eClick to toggle"))
            .setCallback((index, type, action) -> onClick.run());
    }
    
    private void refresh() {
        setupGui();
    }
    
    @Override
    public void onClose() {
        PlayerDataManager.savePlayerData(player);
        super.onClose();
    }
}
