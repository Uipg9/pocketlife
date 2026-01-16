package com.pocketlife.data;

import com.pocketlife.PocketLife;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerPlayer;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/**
 * Manages player data loading, saving, and caching
 * Uses in-memory storage with NBT serialization hooks
 * 
 * Note: In 1.21.11, player.getPersistentData() is available but we use
 * a custom storage approach for more control and compatibility.
 */
public class PlayerDataManager {
    private static final String MOD_DATA_KEY = "pocketlife";
    
    // In-memory cache for quick access
    private static final Map<UUID, PocketPlayerData> dataCache = new HashMap<>();
    
    // NBT storage per player (persists across sessions)
    private static final Map<UUID, CompoundTag> savedData = new HashMap<>();
    
    /**
     * Get player data (from cache or create new)
     */
    public static PocketPlayerData getData(ServerPlayer player) {
        UUID uuid = player.getUUID();
        
        // Check cache first
        if (dataCache.containsKey(uuid)) {
            return dataCache.get(uuid);
        }
        
        // Load from saved data or create new
        PocketPlayerData data = loadFromStorage(uuid);
        dataCache.put(uuid, data);
        return data;
    }
    
    /**
     * Load player data when they join
     */
    public static void loadPlayerData(ServerPlayer player) {
        UUID uuid = player.getUUID();
        PocketPlayerData data = loadFromStorage(uuid);
        dataCache.put(uuid, data);
        PocketLife.LOGGER.debug("Loaded Pocket Life data for {}", player.getName().getString());
    }
    
    /**
     * Save player data (called on disconnect or periodically)
     */
    public static void savePlayerData(ServerPlayer player) {
        UUID uuid = player.getUUID();
        PocketPlayerData data = dataCache.get(uuid);
        
        if (data != null) {
            saveToStorage(uuid, data);
            PocketLife.LOGGER.debug("Saved Pocket Life data for {}", player.getName().getString());
        }
    }
    
    /**
     * Clear cached data for a player (on disconnect)
     */
    public static void clearCache(ServerPlayer player) {
        // Save before clearing
        savePlayerData(player);
        dataCache.remove(player.getUUID());
    }
    
    /**
     * Load data from storage
     */
    private static PocketPlayerData loadFromStorage(UUID uuid) {
        if (savedData.containsKey(uuid)) {
            CompoundTag nbt = savedData.get(uuid);
            return PocketPlayerData.fromNBT(nbt);
        }
        
        // Return new data with defaults
        PocketPlayerData newData = new PocketPlayerData();
        newData.setCoins(PocketLife.CONFIG.startingCoins);
        return newData;
    }
    
    /**
     * Save data to storage
     */
    private static void saveToStorage(UUID uuid, PocketPlayerData data) {
        savedData.put(uuid, data.toNBT());
    }
    
    /**
     * Force save all cached player data
     */
    public static void saveAll() {
        for (Map.Entry<UUID, PocketPlayerData> entry : dataCache.entrySet()) {
            saveToStorage(entry.getKey(), entry.getValue());
        }
        PocketLife.LOGGER.info("Saved all Pocket Life player data ({} players)", dataCache.size());
    }
    
    /**
     * Clear all data (for testing/reset)
     */
    public static void clearAll() {
        dataCache.clear();
        savedData.clear();
    }
}
