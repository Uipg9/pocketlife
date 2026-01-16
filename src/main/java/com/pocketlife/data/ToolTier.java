package com.pocketlife.data;

import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;

/**
 * 🔧 TOOL TIER SYSTEM
 * 
 * Determines which tabs can be used based on tool material.
 * Higher tier tools unlock more advanced operations.
 * 
 * TIER 0 (WOOD): Only basic tabs (first tab of each module)
 * TIER 1 (STONE): Basic + second tab
 * TIER 2 (IRON): Basic + second + third tab
 * TIER 3 (DIAMOND): All tabs unlocked
 * TIER 4 (NETHERITE): All tabs + efficiency bonus
 */
public class ToolTier {
    
    public static final int TIER_WOOD = 0;
    public static final int TIER_STONE = 1;
    public static final int TIER_IRON = 2;
    public static final int TIER_DIAMOND = 3;
    public static final int TIER_NETHERITE = 4;
    
    /**
     * Get the tier of a tool item
     */
    public static int getTier(Item item) {
        if (item == null) return -1;
        
        String id = item.toString().toLowerCase();
        
        // Netherite tools
        if (id.contains("netherite")) return TIER_NETHERITE;
        
        // Diamond tools
        if (id.contains("diamond")) return TIER_DIAMOND;
        
        // Iron tools
        if (id.contains("iron")) return TIER_IRON;
        
        // Stone tools
        if (id.contains("stone")) return TIER_STONE;
        
        // Gold tools (same as iron for speed, but less durable)
        if (id.contains("gold") || id.contains("golden")) return TIER_IRON;
        
        // Wood tools
        if (id.contains("wood")) return TIER_WOOD;
        
        // Default for other items (like brewing stand, etc.)
        return TIER_WOOD;
    }
    
    /**
     * Get the tier name for display
     */
    public static String getTierName(int tier) {
        return switch (tier) {
            case TIER_WOOD -> "§8Wood";
            case TIER_STONE -> "§7Stone";
            case TIER_IRON -> "§fIron";
            case TIER_DIAMOND -> "§bDiamond";
            case TIER_NETHERITE -> "§5Netherite";
            default -> "§4None";
        };
    }
    
    /**
     * Get the tier color
     */
    public static String getTierColor(int tier) {
        return switch (tier) {
            case TIER_WOOD -> "§8";
            case TIER_STONE -> "§7";
            case TIER_IRON -> "§f";
            case TIER_DIAMOND -> "§b";
            case TIER_NETHERITE -> "§5";
            default -> "§4";
        };
    }
    
    /**
     * Get required tier for a tab index (0-3)
     * Tab 0 (first) = Wood tier (anyone can use)
     * Tab 1 (second) = Stone tier
     * Tab 2 (third) = Iron tier
     * Tab 3 (fourth) = Diamond tier
     */
    public static int getRequiredTierForTab(int tabIndex) {
        return switch (tabIndex) {
            case 0 -> TIER_WOOD;
            case 1 -> TIER_STONE;
            case 2 -> TIER_IRON;
            case 3 -> TIER_DIAMOND;
            default -> TIER_WOOD;
        };
    }
    
    /**
     * Get required tier for a specific tab name
     */
    public static int getRequiredTierForTab(String module, String tab) {
        int tabIndex = getTabIndex(module, tab);
        return getRequiredTierForTab(tabIndex);
    }
    
    /**
     * Get tab index within its module
     */
    public static int getTabIndex(String module, String tab) {
        String[] tabs = getTabsForModule(module);
        for (int i = 0; i < tabs.length; i++) {
            if (tabs[i].equals(tab)) return i;
        }
        return 0;
    }
    
    /**
     * Get tabs for a module
     */
    public static String[] getTabsForModule(String module) {
        return switch (module) {
            case "quarry" -> PocketPlayerData.QUARRY_TABS;
            case "estate" -> PocketPlayerData.ESTATE_TABS;
            case "arena" -> PocketPlayerData.ARENA_TABS;
            case "laboratory" -> PocketPlayerData.LABORATORY_TABS;
            case "terminal" -> PocketPlayerData.TERMINAL_TABS;
            default -> new String[]{};
        };
    }
    
    /**
     * Check if a tool meets the tier requirement for a tab
     */
    public static boolean canUseTool(Item tool, String module, String tab) {
        int toolTier = getTier(tool);
        int requiredTier = getRequiredTierForTab(module, tab);
        return toolTier >= requiredTier;
    }
    
    /**
     * Get efficiency bonus from tool tier
     * Higher tier = less durability damage
     */
    public static double getEfficiencyMultiplier(int tier) {
        return switch (tier) {
            case TIER_WOOD -> 1.0;      // No bonus
            case TIER_STONE -> 0.9;     // 10% less damage
            case TIER_IRON -> 0.75;     // 25% less damage
            case TIER_DIAMOND -> 0.5;   // 50% less damage
            case TIER_NETHERITE -> 0.25; // 75% less damage
            default -> 1.0;
        };
    }
    
    /**
     * Get base durability for tool tier
     */
    public static int getBaseDurability(int tier) {
        return switch (tier) {
            case TIER_WOOD -> 100;      // Breaks fast
            case TIER_STONE -> 250;     // Still fragile
            case TIER_IRON -> 500;      // Decent
            case TIER_DIAMOND -> 1000;  // Strong
            case TIER_NETHERITE -> 2000; // Very durable
            default -> 100;
        };
    }
    
    /**
     * Get production speed multiplier for tool tier
     */
    public static double getSpeedMultiplier(int tier) {
        return switch (tier) {
            case TIER_WOOD -> 0.5;      // Half speed
            case TIER_STONE -> 0.75;    // 75% speed
            case TIER_IRON -> 1.0;      // Normal speed
            case TIER_DIAMOND -> 1.25;  // 25% faster
            case TIER_NETHERITE -> 1.5; // 50% faster
            default -> 0.5;
        };
    }
}
