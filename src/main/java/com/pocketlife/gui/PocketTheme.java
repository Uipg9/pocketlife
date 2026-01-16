package com.pocketlife.gui;

import net.minecraft.world.item.Items;

/**
 * Theme definitions for Pocket Life GUIs
 * Each module has a distinct visual theme
 */
public class PocketTheme {
    
    // ═══════════════════════════════════════════════════════════
    // COLOR PALETTE (Minecraft formatting codes)
    // ═══════════════════════════════════════════════════════════
    
    // Base Colors
    public static final String DARK_SLATE = "§8";
    public static final String LIGHT_GRAY = "§7";
    public static final String WHITE = "§f";
    
    // Accent Colors by Module
    public static final String QUARRY_COLOR = "§b";      // Aqua (Diamond blue)
    public static final String ESTATE_COLOR = "§a";      // Green (Emerald)
    public static final String ARENA_COLOR = "§c";       // Red (Combat)
    public static final String LABORATORY_COLOR = "§5";  // Purple (Ender)
    public static final String TERMINAL_COLOR = "§6";    // Gold (Copper)
    
    // Status Colors
    public static final String SUCCESS = "§a";
    public static final String WARNING = "§e";
    public static final String ERROR = "§c";
    public static final String INFO = "§b";
    public static final String MUTED = "§7";
    
    // Special Formatting
    public static final String BOLD = "§l";
    public static final String ITALIC = "§o";
    public static final String UNDERLINE = "§n";
    public static final String STRIKETHROUGH = "§m";
    public static final String RESET = "§r";
    
    // ═══════════════════════════════════════════════════════════
    // UI SYMBOLS
    // ═══════════════════════════════════════════════════════════
    
    // Module Icons (for text)
    public static final String ICON_QUARRY = "⛏️";
    public static final String ICON_ESTATE = "🌾";
    public static final String ICON_ARENA = "⚔️";
    public static final String ICON_LABORATORY = "⚗️";
    public static final String ICON_TERMINAL = "🚀";
    
    // Status Icons
    public static final String ICON_COIN = "💰";
    public static final String ICON_XP = "✨";
    public static final String ICON_NOTIFICATION = "🔔";
    public static final String ICON_SETTINGS = "⚙️";
    public static final String ICON_HOME = "🏠";
    public static final String ICON_BACK = "◀";
    public static final String ICON_FORWARD = "▶";
    public static final String ICON_CHECK = "✓";
    public static final String ICON_CROSS = "✗";
    public static final String ICON_WARNING = "⚠️";
    public static final String ICON_STAR = "⭐";
    public static final String ICON_HEART = "❤";
    public static final String ICON_LIGHTNING = "⚡";
    
    // Progress Bar Characters
    public static final String PROGRESS_FULL = "█";
    public static final String PROGRESS_EMPTY = "░";
    public static final String PROGRESS_HALF = "▓";
    
    // Decorative
    public static final String DIVIDER = "━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━";
    public static final String DIVIDER_SHORT = "━━━━━━━━━━";
    
    // ═══════════════════════════════════════════════════════════
    // THEME PRESETS
    // ═══════════════════════════════════════════════════════════
    
    public enum ModuleTheme {
        DASHBOARD("§6", Items.GOLD_INGOT, "Pocket Dashboard", "Your command center"),
        QUARRY("§b", Items.DIAMOND_PICKAXE, "The Quarry", "Mining & Excavation"),
        ESTATE("§a", Items.WHEAT, "The Estate", "Agriculture & Nature"),
        ARENA("§c", Items.IRON_SWORD, "The Arena", "Combat & Defense"),
        LABORATORY("§5", Items.BREWING_STAND, "The Laboratory", "Science & Research"),
        TERMINAL("§6", Items.COMPASS, "The Terminal", "Jobs & Logistics");
        
        public final String color;
        public final net.minecraft.world.item.Item icon;
        public final String title;
        public final String subtitle;
        
        ModuleTheme(String color, net.minecraft.world.item.Item icon, String title, String subtitle) {
            this.color = color;
            this.icon = icon;
            this.title = title;
            this.subtitle = subtitle;
        }
        
        public String getFormattedTitle() {
            return color + BOLD + title;
        }
        
        public String getFormattedSubtitle() {
            return MUTED + subtitle;
        }
    }
    
    // ═══════════════════════════════════════════════════════════
    // HELPER METHODS
    // ═══════════════════════════════════════════════════════════
    
    /**
     * Create a progress bar string
     */
    public static String createProgressBar(double progress, int length, String filledColor, String emptyColor) {
        int filled = (int) (progress * length);
        int empty = length - filled;
        
        StringBuilder bar = new StringBuilder();
        bar.append(filledColor);
        for (int i = 0; i < filled; i++) {
            bar.append(PROGRESS_FULL);
        }
        bar.append(emptyColor);
        for (int i = 0; i < empty; i++) {
            bar.append(PROGRESS_EMPTY);
        }
        
        return bar.toString();
    }
    
    /**
     * Create a gradient progress bar (green -> yellow -> red)
     */
    public static String createGradientProgressBar(double progress, int length) {
        int filled = (int) (progress * length);
        int empty = length - filled;
        
        StringBuilder bar = new StringBuilder();
        
        for (int i = 0; i < filled; i++) {
            double pos = (double) i / length;
            if (pos < 0.5) {
                bar.append("§c"); // Red
            } else if (pos < 0.75) {
                bar.append("§e"); // Yellow
            } else {
                bar.append("§a"); // Green
            }
            bar.append(PROGRESS_FULL);
        }
        
        bar.append("§8");
        for (int i = 0; i < empty; i++) {
            bar.append(PROGRESS_EMPTY);
        }
        
        return bar.toString();
    }
    
    /**
     * Format a number with commas
     */
    public static String formatNumber(long number) {
        return String.format("%,d", number);
    }
    
    /**
     * Format coins display
     */
    public static String formatCoins(int coins) {
        return ICON_COIN + " " + SUCCESS + "$" + formatNumber(coins);
    }
    
    /**
     * Format XP display
     */
    public static String formatXP(int xp) {
        return ICON_XP + " " + INFO + formatNumber(xp) + " XP";
    }
    
    /**
     * Create a durability bar for tools
     */
    public static String createDurabilityBar(int current, int max) {
        double percent = (double) current / max;
        String color;
        
        if (percent > 0.5) {
            color = "§a";
        } else if (percent > 0.25) {
            color = "§e";
        } else {
            color = "§c";
        }
        
        return color + current + "§7/" + max;
    }
    
    /**
     * Create a status indicator
     */
    public static String createStatusIndicator(boolean active) {
        return active ? SUCCESS + "● ACTIVE" : MUTED + "○ INACTIVE";
    }
}
