package com.pocketlife;

import com.pocketlife.commands.PocketCommand;
import com.pocketlife.data.PlayerDataManager;
import com.pocketlife.data.PocketConfig;
import com.pocketlife.systems.ModuleTickManager;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * 💎 Pocket Life - Premium Vanilla+ Lifestyle Expansion
 * 
 * A comprehensive lifestyle mod with beautiful custom UI,
 * smooth animations, and immersive themed interfaces.
 * 
 * Modules:
 * - ⛏️ The Quarry (Mining)
 * - 🌾 The Estate (Agriculture)
 * - ⚔️ The Arena (Combat)
 * - ⚗️ The Laboratory (Science)
 * - 🚀 The Terminal (Jobs/Logistics)
 */
public class PocketLife implements ModInitializer {
    public static final String MOD_ID = "pocketlife";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);
    
    // Config instance
    public static PocketConfig CONFIG;
    
    // Auto-save tick counter
    private static int tickCounter = 0;
    private static final int SAVE_INTERVAL = 20 * 60 * 5; // 5 minutes
    
    @Override
    public void onInitialize() {
        LOGGER.info("╔══════════════════════════════════════╗");
        LOGGER.info("║     💎 Pocket Life v1.0.0            ║");
        LOGGER.info("║     Premium Lifestyle Expansion      ║");
        LOGGER.info("╚══════════════════════════════════════╝");
        
        // Initialize config
        CONFIG = new PocketConfig();
        
        // Register commands
        registerCommands();
        
        // Register events
        registerEvents();
        
        LOGGER.info("[Pocket Life] Initialization complete!");
    }
    
    private void registerCommands() {
        CommandRegistrationCallback.EVENT.register((dispatcher, access, environment) -> {
            // Main /pocket command
            PocketCommand.register(dispatcher);
            
            LOGGER.info("[Pocket Life] Commands registered: /pocket, /p");
        });
    }
    
    private void registerEvents() {
        // Player join - load data
        ServerPlayConnectionEvents.JOIN.register((handler, sender, server) -> {
            PlayerDataManager.loadPlayerData(handler.getPlayer());
            LOGGER.debug("[Pocket Life] Loaded data for {}", handler.getPlayer().getName().getString());
        });
        
        // Player disconnect - save data
        ServerPlayConnectionEvents.DISCONNECT.register((handler, server) -> {
            PlayerDataManager.savePlayerData(handler.getPlayer());
            LOGGER.debug("[Pocket Life] Saved data for {}", handler.getPlayer().getName().getString());
        });
        
        // Server tick - process modules and auto-save
        ServerTickEvents.END_SERVER_TICK.register(server -> {
            tickCounter++;
            
            // Process all module automation for each player EVERY TICK
            server.getPlayerList().getPlayers().forEach(player -> {
                ModuleTickManager.onPlayerTick(player);
            });
            
            if (tickCounter >= SAVE_INTERVAL) {
                tickCounter = 0;
                // Auto-save all player data
                server.getPlayerList().getPlayers().forEach(player -> {
                    PlayerDataManager.savePlayerData(player);
                });
                LOGGER.debug("[Pocket Life] Auto-saved all player data");
            }
        });
    }
}
