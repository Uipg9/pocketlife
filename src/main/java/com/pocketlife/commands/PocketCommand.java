package com.pocketlife.commands;

import com.mojang.brigadier.CommandDispatcher;
import com.pocketlife.gui.dashboard.PocketDashboard;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;

/**
 * Main command handler for Pocket Life
 * 
 * Commands:
 * - /pocket or /p - Opens the main dashboard
 * - /pocket help - Shows help information
 * - /pocket stats - Shows player statistics
 */
public class PocketCommand {
    
    public static void register(CommandDispatcher<CommandSourceStack> dispatcher) {
        // Main /pocket command
        dispatcher.register(Commands.literal("pocket")
            .executes(context -> openDashboard(context.getSource()))
            .then(Commands.literal("help")
                .executes(context -> showHelp(context.getSource()))
            )
            .then(Commands.literal("stats")
                .executes(context -> showStats(context.getSource()))
            )
        );
        
        // Alias /p
        dispatcher.register(Commands.literal("p")
            .executes(context -> openDashboard(context.getSource()))
            .then(Commands.literal("help")
                .executes(context -> showHelp(context.getSource()))
            )
            .then(Commands.literal("stats")
                .executes(context -> showStats(context.getSource()))
            )
        );
    }
    
    private static int openDashboard(CommandSourceStack source) {
        try {
            ServerPlayer player = source.getPlayerOrException();
            new PocketDashboard(player).open();
            return 1;
        } catch (Exception e) {
            source.sendFailure(Component.literal("§c[Pocket Life] This command can only be used by players!"));
            return 0;
        }
    }
    
    private static int showHelp(CommandSourceStack source) {
        try {
            ServerPlayer player = source.getPlayerOrException();
            
            player.sendSystemMessage(Component.literal(""));
            player.sendSystemMessage(Component.literal("§6§l━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━"));
            player.sendSystemMessage(Component.literal("§6§l       💎 POCKET LIFE - HELP §6§l"));
            player.sendSystemMessage(Component.literal("§6§l━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━"));
            player.sendSystemMessage(Component.literal(""));
            player.sendSystemMessage(Component.literal("§e/pocket §7or §e/p §8- §fOpen the Pocket Dashboard"));
            player.sendSystemMessage(Component.literal("§e/pocket help §8- §fShow this help message"));
            player.sendSystemMessage(Component.literal("§e/pocket stats §8- §fView your statistics"));
            player.sendSystemMessage(Component.literal(""));
            player.sendSystemMessage(Component.literal("§d§lMODULES:"));
            player.sendSystemMessage(Component.literal("§7⛏️ §bThe Quarry §8- §7Mining & Excavation"));
            player.sendSystemMessage(Component.literal("§7🌾 §aThe Estate §8- §7Agriculture & Nature"));
            player.sendSystemMessage(Component.literal("§7⚔️ §cThe Arena §8- §7Combat & Defense"));
            player.sendSystemMessage(Component.literal("§7⚗️ §5The Laboratory §8- §7Science & Research"));
            player.sendSystemMessage(Component.literal("§7🚀 §6The Terminal §8- §7Jobs & Logistics"));
            player.sendSystemMessage(Component.literal(""));
            player.sendSystemMessage(Component.literal("§6§l━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━"));
            
            return 1;
        } catch (Exception e) {
            source.sendFailure(Component.literal("§c[Pocket Life] This command can only be used by players!"));
            return 0;
        }
    }
    
    private static int showStats(CommandSourceStack source) {
        try {
            ServerPlayer player = source.getPlayerOrException();
            
            // Import player data
            var data = com.pocketlife.data.PlayerDataManager.getData(player);
            
            player.sendSystemMessage(Component.literal(""));
            player.sendSystemMessage(Component.literal("§6§l━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━"));
            player.sendSystemMessage(Component.literal("§6§l      📊 YOUR STATISTICS §6§l"));
            player.sendSystemMessage(Component.literal("§6§l━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━"));
            player.sendSystemMessage(Component.literal(""));
            player.sendSystemMessage(Component.literal("§e💰 Wallet: §a$" + String.format("%,d", data.getCoins())));
            player.sendSystemMessage(Component.literal("§e✨ XP Stored: §b" + String.format("%,d", data.getStoredXp())));
            player.sendSystemMessage(Component.literal(""));
            player.sendSystemMessage(Component.literal("§d§lMODULE LEVELS:"));
            player.sendSystemMessage(Component.literal("§7⛏️ Quarry: §fLvl " + data.getQuarryLevel()));
            player.sendSystemMessage(Component.literal("§7🌾 Estate: §fLvl " + data.getEstateLevel()));
            player.sendSystemMessage(Component.literal("§7⚔️ Arena: §fLvl " + data.getArenaLevel()));
            player.sendSystemMessage(Component.literal("§7⚗️ Laboratory: §fLvl " + data.getLaboratoryLevel()));
            player.sendSystemMessage(Component.literal("§7🚀 Terminal: §fLvl " + data.getTerminalLevel()));
            player.sendSystemMessage(Component.literal(""));
            player.sendSystemMessage(Component.literal("§6§l━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━"));
            
            return 1;
        } catch (Exception e) {
            source.sendFailure(Component.literal("§c[Pocket Life] This command can only be used by players!"));
            return 0;
        }
    }
}
