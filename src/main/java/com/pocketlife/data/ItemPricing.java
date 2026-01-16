package com.pocketlife.data;

import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;

import java.util.HashMap;
import java.util.Map;

/**
 * 💰 ITEM PRICING SYSTEM
 * 
 * Defines sell prices for all items that can be produced by Pocket Life modules.
 * Prices are tiered by rarity/difficulty to obtain.
 */
public class ItemPricing {
    
    private static final Map<Item, Integer> PRICES = new HashMap<>();
    
    // Price Tiers
    public static final int COMMON = 1;      // Basic materials
    public static final int UNCOMMON = 3;    // Slightly harder to get
    public static final int RARE = 8;        // Rare drops
    public static final int EPIC = 20;       // Very rare
    public static final int LEGENDARY = 50;  // Extremely rare
    public static final int MYTHIC = 100;    // Unique items
    
    static {
        // === QUARRY MODULE ITEMS ===
        
        // Excavator (basic ores)
        PRICES.put(Items.COBBLESTONE, COMMON);
        PRICES.put(Items.STONE, COMMON);
        PRICES.put(Items.GRANITE, COMMON);
        PRICES.put(Items.DIORITE, COMMON);
        PRICES.put(Items.ANDESITE, COMMON);
        PRICES.put(Items.DEEPSLATE, COMMON + 1);
        PRICES.put(Items.COAL, UNCOMMON);
        PRICES.put(Items.RAW_IRON, UNCOMMON + 1);
        PRICES.put(Items.RAW_COPPER, UNCOMMON);
        PRICES.put(Items.RAW_GOLD, RARE);
        PRICES.put(Items.IRON_INGOT, RARE);
        PRICES.put(Items.GOLD_INGOT, RARE + 2);
        PRICES.put(Items.DIAMOND, EPIC);
        PRICES.put(Items.EMERALD, EPIC);
        
        // Prospector (nether resources)
        PRICES.put(Items.NETHERRACK, COMMON);
        PRICES.put(Items.BASALT, COMMON + 1);
        PRICES.put(Items.BLACKSTONE, UNCOMMON);
        PRICES.put(Items.QUARTZ, UNCOMMON + 1);
        PRICES.put(Items.GLOWSTONE_DUST, UNCOMMON);
        PRICES.put(Items.NETHER_GOLD_ORE, RARE);
        PRICES.put(Items.ANCIENT_DEBRIS, LEGENDARY);
        PRICES.put(Items.NETHERITE_SCRAP, MYTHIC);
        
        // Spelunker (cave loot)
        PRICES.put(Items.LAPIS_LAZULI, UNCOMMON + 1);
        PRICES.put(Items.REDSTONE, UNCOMMON);
        PRICES.put(Items.AMETHYST_SHARD, RARE);
        PRICES.put(Items.GLOW_BERRIES, UNCOMMON);
        PRICES.put(Items.POINTED_DRIPSTONE, UNCOMMON);
        PRICES.put(Items.MOSS_BLOCK, UNCOMMON);
        
        // Landscaper (surface materials)
        PRICES.put(Items.DIRT, COMMON);
        PRICES.put(Items.GRASS_BLOCK, COMMON + 1);
        PRICES.put(Items.SAND, COMMON);
        PRICES.put(Items.GRAVEL, COMMON);
        PRICES.put(Items.CLAY_BALL, UNCOMMON);
        PRICES.put(Items.FLINT, UNCOMMON);
        
        // === ESTATE MODULE ITEMS ===
        
        // Cultivator (crops)
        PRICES.put(Items.WHEAT, COMMON);
        PRICES.put(Items.CARROT, COMMON);
        PRICES.put(Items.POTATO, COMMON);
        PRICES.put(Items.BEETROOT, COMMON + 1);
        PRICES.put(Items.MELON_SLICE, COMMON);
        PRICES.put(Items.PUMPKIN, UNCOMMON);
        PRICES.put(Items.SUGAR_CANE, COMMON);
        PRICES.put(Items.COCOA_BEANS, UNCOMMON);
        PRICES.put(Items.SWEET_BERRIES, UNCOMMON);
        PRICES.put(Items.NETHER_WART, UNCOMMON + 1);
        PRICES.put(Items.CHORUS_FRUIT, RARE);
        PRICES.put(Items.GOLDEN_CARROT, RARE + 2);
        
        // Rancher (animal products)
        PRICES.put(Items.LEATHER, UNCOMMON);
        PRICES.put(Items.BEEF, UNCOMMON);
        PRICES.put(Items.PORKCHOP, UNCOMMON);
        PRICES.put(Items.CHICKEN, COMMON + 1);
        PRICES.put(Items.MUTTON, UNCOMMON);
        PRICES.put(Items.RABBIT, UNCOMMON);
        PRICES.put(Items.RABBIT_HIDE, COMMON);
        PRICES.put(Items.RABBIT_FOOT, EPIC);
        PRICES.put(Items.EGG, COMMON);
        PRICES.put(Items.FEATHER, COMMON);
        PRICES.put(Items.WHITE_WOOL, COMMON);
        
        // Forester (wood and plants)
        PRICES.put(Items.OAK_LOG, COMMON);
        PRICES.put(Items.SPRUCE_LOG, COMMON);
        PRICES.put(Items.BIRCH_LOG, COMMON);
        PRICES.put(Items.JUNGLE_LOG, COMMON + 1);
        PRICES.put(Items.ACACIA_LOG, COMMON);
        PRICES.put(Items.DARK_OAK_LOG, COMMON + 1);
        PRICES.put(Items.MANGROVE_LOG, UNCOMMON);
        PRICES.put(Items.CHERRY_LOG, UNCOMMON);
        PRICES.put(Items.CRIMSON_STEM, UNCOMMON);
        PRICES.put(Items.WARPED_STEM, UNCOMMON);
        PRICES.put(Items.APPLE, COMMON);
        PRICES.put(Items.STICK, COMMON);
        PRICES.put(Items.OAK_SAPLING, COMMON);
        
        // Beekeeper
        PRICES.put(Items.HONEYCOMB, UNCOMMON + 1);
        PRICES.put(Items.HONEY_BOTTLE, RARE);
        
        // === ARENA MODULE ITEMS ===
        
        // Combat loot
        PRICES.put(Items.BONE, COMMON);
        PRICES.put(Items.ROTTEN_FLESH, COMMON);
        PRICES.put(Items.STRING, COMMON);
        PRICES.put(Items.SPIDER_EYE, UNCOMMON);
        PRICES.put(Items.GUNPOWDER, UNCOMMON);
        PRICES.put(Items.ARROW, COMMON);
        PRICES.put(Items.ENDER_PEARL, RARE);
        PRICES.put(Items.BLAZE_ROD, RARE + 2);
        PRICES.put(Items.GHAST_TEAR, EPIC);
        PRICES.put(Items.SLIME_BALL, UNCOMMON);
        PRICES.put(Items.MAGMA_CREAM, RARE);
        PRICES.put(Items.PHANTOM_MEMBRANE, RARE);
        PRICES.put(Items.SHULKER_SHELL, LEGENDARY);
        PRICES.put(Items.WITHER_SKELETON_SKULL, LEGENDARY + 20);
        PRICES.put(Items.NETHER_STAR, MYTHIC * 2);
        PRICES.put(Items.DRAGON_BREATH, LEGENDARY);
        PRICES.put(Items.ELYTRA, MYTHIC * 5);
        PRICES.put(Items.TOTEM_OF_UNDYING, LEGENDARY + 30);
        PRICES.put(Items.TRIDENT, LEGENDARY + 20);
        
        // === LABORATORY MODULE ITEMS ===
        
        // Potions (represented as bottles)
        PRICES.put(Items.GLASS_BOTTLE, COMMON);
        PRICES.put(Items.EXPERIENCE_BOTTLE, RARE);
        PRICES.put(Items.DRAGON_BREATH, LEGENDARY);
        
        // Enchanting
        PRICES.put(Items.BOOK, COMMON);
        PRICES.put(Items.ENCHANTED_BOOK, EPIC);
        
        // Research
        PRICES.put(Items.PAPER, COMMON);
        PRICES.put(Items.WRITABLE_BOOK, UNCOMMON);
        PRICES.put(Items.NAME_TAG, RARE);
        PRICES.put(Items.MAP, UNCOMMON);
        
        // Transmutation
        PRICES.put(Items.GOLD_NUGGET, COMMON);
        PRICES.put(Items.IRON_NUGGET, COMMON);
        
        // === TERMINAL MODULE ITEMS (Bonus Items) ===
        PRICES.put(Items.BREAD, COMMON);
        PRICES.put(Items.COOKED_BEEF, UNCOMMON);
        PRICES.put(Items.COOKED_PORKCHOP, UNCOMMON);
        PRICES.put(Items.GOLDEN_APPLE, EPIC + 5);
        PRICES.put(Items.ENCHANTED_GOLDEN_APPLE, MYTHIC * 3);
        
        // Generic valuable items
        PRICES.put(Items.DIAMOND_BLOCK, EPIC * 9);
        PRICES.put(Items.EMERALD_BLOCK, EPIC * 9);
        PRICES.put(Items.GOLD_BLOCK, RARE * 9);
        PRICES.put(Items.IRON_BLOCK, RARE * 9);
        PRICES.put(Items.NETHERITE_INGOT, MYTHIC + 50);
        PRICES.put(Items.NETHERITE_BLOCK, (MYTHIC + 50) * 9);
    }
    
    /**
     * Get the sell price for an item
     * @return Price in coins (0 if item has no defined price)
     */
    public static int getPrice(Item item) {
        return PRICES.getOrDefault(item, 0);
    }
    
    /**
     * Get total value of a quantity of items
     */
    public static int getTotalValue(Item item, int count) {
        return getPrice(item) * count;
    }
    
    /**
     * Get total value of an item map (like a buffer)
     */
    public static int getTotalValue(Map<Item, Integer> items) {
        int total = 0;
        for (Map.Entry<Item, Integer> entry : items.entrySet()) {
            total += getTotalValue(entry.getKey(), entry.getValue());
        }
        return total;
    }
    
    /**
     * Check if an item can be sold
     */
    public static boolean isSellable(Item item) {
        return PRICES.containsKey(item);
    }
    
    /**
     * Get rarity tier name for an item
     */
    public static String getRarityName(Item item) {
        int price = getPrice(item);
        if (price >= MYTHIC) return "§5Mythic";
        if (price >= LEGENDARY) return "§6Legendary";
        if (price >= EPIC) return "§dEpic";
        if (price >= RARE) return "§bRare";
        if (price >= UNCOMMON) return "§aUncommon";
        if (price >= COMMON) return "§7Common";
        return "§8Unsellable";
    }
    
    /**
     * Get all items with prices
     */
    public static Map<Item, Integer> getAllPrices() {
        return new HashMap<>(PRICES);
    }
}
