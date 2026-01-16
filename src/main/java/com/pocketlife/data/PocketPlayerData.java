package com.pocketlife.data;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.core.registries.BuiltInRegistries;

import java.util.HashMap;
import java.util.Map;
import java.util.Set;
import java.util.HashSet;
import java.util.Random;

/**
 * 🎮 POCKET PLAYER DATA - Enhanced Edition
 * 
 * FEATURES:
 * - Per-Tab Tools, Active States, and Buffers
 * - Tool Durability System (tools wear out over time)
 * - Progressive Upgrade Scaling with meaningful bonuses
 * - Economy System with wallet and lifetime earnings
 * - Combo System for running multiple operations
 * - Lucky Events and Critical Hits
 * 
 * Compatible with Minecraft 1.21.11 NBT API (Optional-based getters)
 */
public class PocketPlayerData {
    
    // === ECONOMY ===
    private int coins = 0;  // Start with nothing - earn your way!
    private int storedXp = 0;
    private long lifetimeEarnings = 0;      // Total coins ever earned
    private long lifetimeItemsCollected = 0; // Total items ever collected
    private long lifetimeSellValue = 0;      // Total value of items sold
    
    // === MODULE LEVELS (now 1-20 with milestone bonuses) ===
    private int quarryLevel = 1;
    private int estateLevel = 1;
    private int arenaLevel = 1;
    private int laboratoryLevel = 1;
    private int terminalLevel = 1;
    
    // === TOOL DURABILITY ===
    // Durability per tab: "module_tab" -> remaining durability
    // Durability now based on tool tier (wood=100, stone=250, iron=500, diamond=1000, netherite=2000)
    private Map<String, Integer> tabToolDurability = new HashMap<>();
    public static final int MAX_DURABILITY = 1000; // Diamond tier base
    public static final int DURABILITY_PER_TICK = 2; // Durability lost per production tick
    
    // === COMBO SYSTEM ===
    private int activeCombo = 0;            // Number of active operations
    private long comboStartTime = 0;        // When combo started
    private int highestCombo = 0;           // Personal best
    
    // === LUCKY EVENTS ===
    private int luckyStreak = 0;            // Consecutive lucky procs
    private int criticalHits = 0;           // Total crits this session
    private long lastLuckyEventTime = 0;    // Cooldown tracking
    private Random random = new Random();
    
    // === SETTINGS ===
    private boolean soundEnabled = true;
    private boolean chatAlertsEnabled = true;
    private boolean toastEnabled = true;
    private boolean actionBarEnabled = true; // For less intrusive notifications
    private boolean autoCollectEnabled = false; // Auto-collect when buffer full
    private boolean durabilityWarningsEnabled = true; // Warn when tool low
    
    // ============================================
    // 🆕 PER-TAB SYSTEM - Each tab is independent!
    // ============================================
    
    // Tool slots per tab: "module_tab" -> ItemStack info (stored as id+count)
    private Map<String, String> tabToolIds = new HashMap<>();
    private Map<String, Integer> tabToolCounts = new HashMap<>();
    
    // Active state per tab: "module_tab" -> boolean
    private Map<String, Boolean> tabActiveStates = new HashMap<>();
    
    // Output buffer per tab: "module_tab" -> Map<Item, count>
    private Map<String, Map<Item, Integer>> tabBuffers = new HashMap<>();
    
    // Currently viewed tabs (for UI persistence)
    private String quarryTab = "excavator";
    private String estateTab = "cultivator";
    private String arenaTab = "slayer";
    private String laboratoryTab = "alchemist";
    private String terminalTab = "courier";
    
    // === STATISTICS ===
    private long totalBlocksMined = 0;
    private long totalCropsHarvested = 0;
    private long totalMobsSlain = 0;
    private long totalPotionsBrewed = 0;
    private long totalDeliveries = 0;
    
    // === NOTIFICATIONS ===
    private int unreadNotifications = 0;
    
    // ===============================
    // TAB KEY SYSTEM
    // ===============================
    
    public static String getTabKey(String module, String tab) {
        return module + "_" + tab;
    }
    
    // All valid tab keys
    public static final String[] QUARRY_TABS = {"excavator", "landscaper", "prospector", "spelunker"};
    public static final String[] ESTATE_TABS = {"cultivator", "rancher", "forester", "beekeeper"};
    public static final String[] ARENA_TABS = {"slayer", "hunter", "gladiator", "warden"};
    public static final String[] LABORATORY_TABS = {"alchemist", "enchanter", "researcher", "transmuter"};
    public static final String[] TERMINAL_TABS = {"courier", "merchant", "contractor", "broker"};
    
    // ===============================
    // ECONOMY
    // ===============================
    
    public int getCoins() { return coins; }
    public void setCoins(int coins) { this.coins = Math.max(0, coins); }
    public void addCoins(int amount) { 
        this.coins += amount; 
        if (amount > 0) {
            this.lifetimeEarnings += amount;
        }
    }
    public boolean removeCoins(int amount) {
        if (coins >= amount) {
            coins -= amount;
            return true;
        }
        return false;
    }
    
    // Lifetime tracking
    public long getLifetimeEarnings() { return lifetimeEarnings; }
    public long getLifetimeItemsCollected() { return lifetimeItemsCollected; }
    public void addItemsCollected(int count) { this.lifetimeItemsCollected += count; }
    public long getLifetimeSellValue() { return lifetimeSellValue; }
    public void addSellValue(int value) { this.lifetimeSellValue += value; }
    
    public int getStoredXp() { return storedXp; }
    public void setStoredXp(int xp) { this.storedXp = Math.max(0, xp); }
    public void addStoredXp(int amount) { this.storedXp += amount; }
    
    // ===============================
    // MODULE LEVELS (1-20 with scaling)
    // ===============================
    
    public static final int MAX_LEVEL = 20;
    
    public int getQuarryLevel() { return quarryLevel; }
    public void setQuarryLevel(int level) { this.quarryLevel = Math.max(1, Math.min(MAX_LEVEL, level)); }
    
    public int getEstateLevel() { return estateLevel; }
    public void setEstateLevel(int level) { this.estateLevel = Math.max(1, Math.min(MAX_LEVEL, level)); }
    
    public int getArenaLevel() { return arenaLevel; }
    public void setArenaLevel(int level) { this.arenaLevel = Math.max(1, Math.min(MAX_LEVEL, level)); }
    
    public int getLaboratoryLevel() { return laboratoryLevel; }
    public void setLaboratoryLevel(int level) { this.laboratoryLevel = Math.max(1, Math.min(MAX_LEVEL, level)); }
    
    public int getTerminalLevel() { return terminalLevel; }
    public void setTerminalLevel(int level) { this.terminalLevel = Math.max(1, Math.min(MAX_LEVEL, level)); }
    
    public int getModuleLevel(String module) {
        return switch (module) {
            case "quarry" -> quarryLevel;
            case "estate" -> estateLevel;
            case "arena" -> arenaLevel;
            case "laboratory" -> laboratoryLevel;
            case "terminal" -> terminalLevel;
            default -> 1;
        };
    }
    
    public void setModuleLevel(String module, int level) {
        switch (module) {
            case "quarry" -> setQuarryLevel(level);
            case "estate" -> setEstateLevel(level);
            case "arena" -> setArenaLevel(level);
            case "laboratory" -> setLaboratoryLevel(level);
            case "terminal" -> setTerminalLevel(level);
        }
    }
    
    // ===============================
    // UPGRADE COST SCALING
    // ===============================
    
    /**
     * Calculate upgrade cost with STEEP progressive scaling
     * Designed to require HOURS of play to max out
     * 
     * Level 2: 500 coins
     * Level 5: ~6,000 coins  
     * Level 10: ~100,000 coins
     * Level 15: ~1,500,000 coins
     * Level 20: ~25,000,000 coins
     */
    public static int getUpgradeCost(int currentLevel) {
        if (currentLevel >= MAX_LEVEL) return Integer.MAX_VALUE;
        
        // Base cost is 500, multiplier is 2.0 (doubles each level!)
        int base = 500;
        double multiplier = Math.pow(2.0, currentLevel - 1);
        int cost = (int) (base * multiplier);
        
        // No discounts - upgrades are MEANT to be expensive!
        return cost;
    }
    
    /**
     * Get speed bonus percentage for a level
     * NERFED: +2% per level (was +10%), small milestone bonuses
     */
    public static int getSpeedBonus(int level) {
        int bonus = (level - 1) * 2; // Much slower scaling
        // Small milestone bonuses
        if (level >= 5) bonus += 5;
        if (level >= 10) bonus += 5;
        if (level >= 15) bonus += 5;
        if (level >= 20) bonus += 10;
        return bonus; // Max: 38 + 25 = 63% at level 20 (was 315%!)
    }
    
    /**
     * Get luck bonus percentage for a level
     * NERFED: +1% per level (was +5%)
     */
    public static int getLuckBonus(int level) {
        int bonus = (level - 1) * 1; // Much slower
        if (level >= 10) bonus += 5;
        if (level >= 20) bonus += 10;
        return bonus; // Max: 19 + 15 = 34% at level 20 (was 135%!)
    }
    
    /**
     * Get capacity bonus for buffer size
     * NERFED: Base 64, +16 per level
     */
    public static int getCapacityBonus(int level) {
        return 64 + ((level - 1) * 16); // Max: 64 + 304 = 368 at level 20 (was 1050!)
    }
    
    /**
     * Get efficiency bonus (less durability usage)
     * -3% durability cost per level
     */
    public static int getEfficiencyBonus(int level) {
        return (level - 1) * 3;
    }
    
    // ===============================
    // SETTINGS
    // ===============================
    
    public boolean isSoundEnabled() { return soundEnabled; }
    public void setSoundEnabled(boolean enabled) { this.soundEnabled = enabled; }
    
    public boolean isChatAlertsEnabled() { return chatAlertsEnabled; }
    public void setChatAlertsEnabled(boolean enabled) { this.chatAlertsEnabled = enabled; }
    
    public boolean isToastEnabled() { return toastEnabled; }
    public void setToastEnabled(boolean enabled) { this.toastEnabled = enabled; }
    
    public boolean isActionBarEnabled() { return actionBarEnabled; }
    public void setActionBarEnabled(boolean enabled) { this.actionBarEnabled = enabled; }
    
    public boolean isAutoCollectEnabled() { return autoCollectEnabled; }
    public void setAutoCollectEnabled(boolean enabled) { this.autoCollectEnabled = enabled; }
    
    public boolean isDurabilityWarningsEnabled() { return durabilityWarningsEnabled; }
    public void setDurabilityWarningsEnabled(boolean enabled) { this.durabilityWarningsEnabled = enabled; }
    
    // ===============================
    // 🆕 TOOL DURABILITY SYSTEM
    // ===============================
    
    /**
     * Get durability for a tab's tool (0-1000)
     */
    public int getTabToolDurability(String module, String tab) {
        String key = getTabKey(module, tab);
        return tabToolDurability.getOrDefault(key, MAX_DURABILITY);
    }
    
    /**
     * Set durability for a tab's tool
     */
    public void setTabToolDurability(String module, String tab, int durability) {
        String key = getTabKey(module, tab);
        tabToolDurability.put(key, Math.max(0, Math.min(MAX_DURABILITY, durability)));
    }
    
    /**
     * Reduce durability by amount, returns true if tool breaks
     */
    public boolean damageTabTool(String module, String tab, int amount) {
        String key = getTabKey(module, tab);
        int current = tabToolDurability.getOrDefault(key, MAX_DURABILITY);
        
        // Apply efficiency bonus to reduce damage
        int level = getModuleLevel(module);
        int efficiency = getEfficiencyBonus(level);
        int actualDamage = Math.max(1, amount - (amount * efficiency / 100));
        
        int newDurability = current - actualDamage;
        
        if (newDurability <= 0) {
            tabToolDurability.put(key, 0);
            // Tool broke - stop operation and remove tool
            setTabActive(module, tab, false);
            return true; // Tool broke
        }
        
        tabToolDurability.put(key, newDurability);
        return false;
    }
    
    /**
     * Get max durability for a tab based on tool tier
     */
    public int getTabToolMaxDurability(String module, String tab) {
        int tier = getTabToolTier(module, tab);
        return tier >= 0 ? ToolTier.getBaseDurability(tier) : MAX_DURABILITY;
    }
    
    /**
     * Get durability as percentage (0-100) based on tool's actual max
     */
    public int getTabToolDurabilityPercent(String module, String tab) {
        int maxDur = getTabToolMaxDurability(module, tab);
        if (maxDur <= 0) maxDur = 100; // Prevent division by zero
        int percent = (getTabToolDurability(module, tab) * 100) / maxDur;
        return Math.max(0, Math.min(100, percent)); // Clamp to 0-100
    }
    
    /**
     * Check if tool is low on durability (<20%)
     */
    public boolean isTabToolLowDurability(String module, String tab) {
        return getTabToolDurabilityPercent(module, tab) < 20;
    }
    
    /**
     * Reset durability when inserting a new tool - uses tool tier!
     */
    public void resetTabToolDurability(String module, String tab) {
        String key = getTabKey(module, tab);
        int maxDur = getTabToolMaxDurability(module, tab);
        tabToolDurability.put(key, maxDur);
    }
    
    // ===============================
    // 🆕 COMBO SYSTEM
    // ===============================
    
    /**
     * Update combo count based on active operations
     */
    public void updateCombo() {
        int totalActive = 0;
        for (String module : new String[]{"quarry", "estate", "arena", "laboratory", "terminal"}) {
            totalActive += countActiveTabsForModule(module);
        }
        
        if (totalActive > 0 && activeCombo == 0) {
            comboStartTime = System.currentTimeMillis();
        }
        
        activeCombo = totalActive;
        if (activeCombo > highestCombo) {
            highestCombo = activeCombo;
        }
    }
    
    public int getActiveCombo() { return activeCombo; }
    public int getHighestCombo() { return highestCombo; }
    
    /**
     * Get combo multiplier (1.0 = no bonus, 1.5 = 50% bonus, etc.)
     */
    public double getComboMultiplier() {
        if (activeCombo <= 1) return 1.0;
        // +10% per additional active operation (caps at 100% bonus)
        return 1.0 + Math.min(1.0, (activeCombo - 1) * 0.1);
    }
    
    /**
     * Get how long combo has been active in seconds
     */
    public long getComboDuration() {
        if (activeCombo == 0) return 0;
        return (System.currentTimeMillis() - comboStartTime) / 1000;
    }
    
    // ===============================
    // 🆕 LUCKY EVENTS SYSTEM
    // ===============================
    
    /**
     * Roll for a lucky event based on luck bonus
     * @return true if lucky event triggered
     */
    public boolean rollLucky(int level) {
        int luckBonus = getLuckBonus(level);
        // Base 5% chance + luck bonus
        int chance = 5 + luckBonus;
        if (random.nextInt(100) < chance) {
            luckyStreak++;
            lastLuckyEventTime = System.currentTimeMillis();
            return true;
        }
        luckyStreak = 0;
        return false;
    }
    
    /**
     * Roll for critical harvest (double output)
     */
    public boolean rollCritical(int level) {
        int luckBonus = getLuckBonus(level);
        // Base 3% + half luck bonus
        int chance = 3 + (luckBonus / 2);
        if (random.nextInt(100) < chance) {
            criticalHits++;
            return true;
        }
        return false;
    }
    
    public int getLuckyStreak() { return luckyStreak; }
    public int getCriticalHits() { return criticalHits; }
    public void resetCriticalHits() { criticalHits = 0; }
    
    // ===============================
    // 🆕 PER-TAB TOOL SYSTEM
    // ===============================
    
    /**
     * Get the tool for a specific tab
     */
    public ItemStack getTabTool(String module, String tab) {
        String key = getTabKey(module, tab);
        String id = tabToolIds.get(key);
        Integer count = tabToolCounts.get(key);
        
        if (id == null || id.isEmpty() || count == null || count <= 0) {
            return ItemStack.EMPTY;
        }
        return reconstructItemStack(id, count);
    }
    
    /**
     * Get just the Item for a specific tab (for tier checking)
     */
    public Item getTabToolItem(String module, String tab) {
        ItemStack stack = getTabTool(module, tab);
        return stack.isEmpty() ? null : stack.getItem();
    }
    
    /**
     * Get the tool tier for a specific tab
     */
    public int getTabToolTier(String module, String tab) {
        Item item = getTabToolItem(module, tab);
        return item == null ? -1 : ToolTier.getTier(item);
    }
    
    /**
     * Set the tool for a specific tab
     */
    public void setTabTool(String module, String tab, ItemStack tool) {
        String key = getTabKey(module, tab);
        if (tool == null || tool.isEmpty()) {
            tabToolIds.remove(key);
            tabToolCounts.remove(key);
        } else {
            tabToolIds.put(key, BuiltInRegistries.ITEM.getKey(tool.getItem()).toString());
            tabToolCounts.put(key, tool.getCount());
        }
    }
    
    /**
     * Check if a tab has a tool
     */
    public boolean hasTabTool(String module, String tab) {
        return !getTabTool(module, tab).isEmpty();
    }
    
    // ===============================
    // 🆕 PER-TAB ACTIVE STATES
    // ===============================
    
    /**
     * Check if a specific tab is active
     */
    public boolean isTabActive(String module, String tab) {
        String key = getTabKey(module, tab);
        return tabActiveStates.getOrDefault(key, false);
    }
    
    /**
     * Set the active state for a specific tab
     */
    public void setTabActive(String module, String tab, boolean active) {
        String key = getTabKey(module, tab);
        tabActiveStates.put(key, active);
    }
    
    /**
     * Toggle active state for a tab
     */
    public boolean toggleTabActive(String module, String tab) {
        boolean newState = !isTabActive(module, tab);
        setTabActive(module, tab, newState);
        return newState;
    }
    
    /**
     * Get all active tabs for a module
     */
    public Set<String> getActiveTabsForModule(String module) {
        Set<String> active = new HashSet<>();
        String[] tabs = getTabsForModule(module);
        for (String tab : tabs) {
            if (isTabActive(module, tab) && hasTabTool(module, tab)) {
                active.add(tab);
            }
        }
        return active;
    }
    
    /**
     * Count how many tabs are active for a module
     */
    public int countActiveTabsForModule(String module) {
        return getActiveTabsForModule(module).size();
    }
    
    /**
     * Check if any tab in a module is active
     */
    public boolean isModuleActive(String module) {
        return countActiveTabsForModule(module) > 0;
    }
    
    public String[] getTabsForModule(String module) {
        return switch (module) {
            case "quarry" -> QUARRY_TABS;
            case "estate" -> ESTATE_TABS;
            case "arena" -> ARENA_TABS;
            case "laboratory" -> LABORATORY_TABS;
            case "terminal" -> TERMINAL_TABS;
            default -> new String[0];
        };
    }
    
    // ===============================
    // 🆕 PER-TAB OUTPUT BUFFERS
    // ===============================
    
    /**
     * Get the output buffer for a specific tab
     */
    public Map<Item, Integer> getTabBuffer(String module, String tab) {
        String key = getTabKey(module, tab);
        return new HashMap<>(tabBuffers.getOrDefault(key, new HashMap<>()));
    }
    
    /**
     * Add items to a tab's buffer
     */
    public void addToTabBuffer(String module, String tab, Item item, int count) {
        String key = getTabKey(module, tab);
        tabBuffers.computeIfAbsent(key, k -> new HashMap<>());
        tabBuffers.get(key).merge(item, count, Integer::sum);
    }
    
    /**
     * Get total item count in a tab's buffer
     */
    public int getTabBufferTotal(String module, String tab) {
        String key = getTabKey(module, tab);
        Map<Item, Integer> buffer = tabBuffers.get(key);
        if (buffer == null) return 0;
        return buffer.values().stream().mapToInt(Integer::intValue).sum();
    }
    
    /**
     * Clear a tab's buffer
     */
    public void clearTabBuffer(String module, String tab) {
        String key = getTabKey(module, tab);
        tabBuffers.remove(key);
    }
    
    /**
     * Get total items across ALL tabs for a module
     */
    public int getModuleBufferTotal(String module) {
        int total = 0;
        for (String tab : getTabsForModule(module)) {
            total += getTabBufferTotal(module, tab);
        }
        return total;
    }
    
    /**
     * Get combined buffer for entire module (all tabs)
     */
    public Map<Item, Integer> getModuleBuffer(String module) {
        Map<Item, Integer> combined = new HashMap<>();
        for (String tab : getTabsForModule(module)) {
            Map<Item, Integer> tabBuffer = getTabBuffer(module, tab);
            for (Map.Entry<Item, Integer> entry : tabBuffer.entrySet()) {
                combined.merge(entry.getKey(), entry.getValue(), Integer::sum);
            }
        }
        return combined;
    }
    
    // ===============================
    // SELECTED TABS (UI State)
    // ===============================
    
    public String getQuarryTab() { return quarryTab; }
    public void setQuarryTab(String tab) { this.quarryTab = tab; }
    
    public String getEstateTab() { return estateTab; }
    public void setEstateTab(String tab) { this.estateTab = tab; }
    
    public String getArenaTab() { return arenaTab; }
    public void setArenaTab(String tab) { this.arenaTab = tab; }
    
    public String getLaboratoryTab() { return laboratoryTab; }
    public void setLaboratoryTab(String tab) { this.laboratoryTab = tab; }
    
    public String getTerminalTab() { return terminalTab; }
    public void setTerminalTab(String tab) { this.terminalTab = tab; }
    
    // ===============================
    // STATISTICS
    // ===============================
    
    public long getTotalBlocksMined() { return totalBlocksMined; }
    public void addBlocksMined(int count) { this.totalBlocksMined += count; }
    
    public long getTotalCropsHarvested() { return totalCropsHarvested; }
    public void addCropsHarvested(int count) { this.totalCropsHarvested += count; }
    
    public long getTotalMobsSlain() { return totalMobsSlain; }
    public void addMobsSlain(int count) { this.totalMobsSlain += count; }
    
    public long getTotalPotionsBrewed() { return totalPotionsBrewed; }
    public void addPotionsBrewed(int count) { this.totalPotionsBrewed += count; }
    
    public long getTotalDeliveries() { return totalDeliveries; }
    public void addDeliveries(int count) { this.totalDeliveries += count; }
    
    // Notifications
    public int getUnreadNotifications() { return unreadNotifications; }
    public void addNotification() { this.unreadNotifications++; }
    public void clearNotifications() { this.unreadNotifications = 0; }
    
    // ===============================
    // LEGACY COMPATIBILITY
    // (For old code that uses per-module getters)
    // ===============================
    
    public ItemStack getQuarryTool() { return getTabTool("quarry", quarryTab); }
    public void setQuarryTool(ItemStack tool) { setTabTool("quarry", quarryTab, tool); }
    public boolean isQuarryActive() { return isTabActive("quarry", quarryTab); }
    public void setQuarryActive(boolean active) { setTabActive("quarry", quarryTab, active); }
    
    public ItemStack getEstateTool() { return getTabTool("estate", estateTab); }
    public void setEstateTool(ItemStack tool) { setTabTool("estate", estateTab, tool); }
    public boolean isEstateActive() { return isTabActive("estate", estateTab); }
    public void setEstateActive(boolean active) { setTabActive("estate", estateTab, active); }
    
    public ItemStack getArenaTool() { return getTabTool("arena", arenaTab); }
    public void setArenaTool(ItemStack tool) { setTabTool("arena", arenaTab, tool); }
    public boolean isArenaActive() { return isTabActive("arena", arenaTab); }
    public void setArenaActive(boolean active) { setTabActive("arena", arenaTab, active); }
    
    public ItemStack getLaboratoryTool() { return getTabTool("laboratory", laboratoryTab); }
    public void setLaboratoryTool(ItemStack tool) { setTabTool("laboratory", laboratoryTab, tool); }
    public boolean isLaboratoryActive() { return isTabActive("laboratory", laboratoryTab); }
    public void setLaboratoryActive(boolean active) { setTabActive("laboratory", laboratoryTab, active); }
    
    public ItemStack getTerminalTool() { return getTabTool("terminal", terminalTab); }
    public void setTerminalTool(ItemStack tool) { setTabTool("terminal", terminalTab, tool); }
    public boolean isTerminalActive() { return isTabActive("terminal", terminalTab); }
    public void setTerminalActive(boolean active) { setTabActive("terminal", terminalTab, active); }
    
    // Legacy buffer access
    public Map<Item, Integer> getQuarryBuffer() { return getTabBuffer("quarry", quarryTab); }
    public void clearQuarryBuffer() { clearTabBuffer("quarry", quarryTab); }
    public int getQuarryBufferTotal() { return getTabBufferTotal("quarry", quarryTab); }
    
    public Map<Item, Integer> getEstateBuffer() { return getTabBuffer("estate", estateTab); }
    public void clearEstateBuffer() { clearTabBuffer("estate", estateTab); }
    
    public Map<Item, Integer> getArenaBuffer() { return getTabBuffer("arena", arenaTab); }
    public void clearArenaBuffer() { clearTabBuffer("arena", arenaTab); }
    
    public Map<Item, Integer> getLaboratoryBuffer() { return getTabBuffer("laboratory", laboratoryTab); }
    public void clearLaboratoryBuffer() { clearTabBuffer("laboratory", laboratoryTab); }
    
    public Map<Item, Integer> getTerminalBuffer() { return getTabBuffer("terminal", terminalTab); }
    public void clearTerminalBuffer() { clearTabBuffer("terminal", terminalTab); }
    
    // Legacy buffer add methods
    public void addToQuarryBuffer(Item item, int count) { addToTabBuffer("quarry", quarryTab, item, count); }
    public void addToEstateBuffer(Item item, int count) { addToTabBuffer("estate", estateTab, item, count); }
    public void addToArenaBuffer(Item item, int count) { addToTabBuffer("arena", arenaTab, item, count); }
    public void addToLaboratoryBuffer(Item item, int count) { addToTabBuffer("laboratory", laboratoryTab, item, count); }
    public void addToTerminalBuffer(Item item, int count) { addToTabBuffer("terminal", terminalTab, item, count); }
    
    // ===============================
    // HELPER METHODS
    // ===============================
    
    private static ItemStack reconstructItemStack(String id, int count) {
        if (id == null || id.isEmpty() || count <= 0) {
            return ItemStack.EMPTY;
        }
        for (Item item : BuiltInRegistries.ITEM) {
            String itemId = BuiltInRegistries.ITEM.getKey(item).toString();
            if (itemId.equals(id)) {
                return new ItemStack(item, count);
            }
        }
        return ItemStack.EMPTY;
    }
    
    private static String getItemId(Item item) {
        return BuiltInRegistries.ITEM.getKey(item).toString();
    }
    
    // ===============================
    // NBT SERIALIZATION (1.21.11 Compatible)
    // ===============================
    
    public CompoundTag toNBT() {
        CompoundTag nbt = new CompoundTag();
        
        // Economy
        nbt.putInt("coins", coins);
        nbt.putInt("storedXp", storedXp);
        nbt.putLong("lifetimeEarnings", lifetimeEarnings);
        nbt.putLong("lifetimeItemsCollected", lifetimeItemsCollected);
        nbt.putLong("lifetimeSellValue", lifetimeSellValue);
        
        // Levels
        nbt.putInt("quarryLevel", quarryLevel);
        nbt.putInt("estateLevel", estateLevel);
        nbt.putInt("arenaLevel", arenaLevel);
        nbt.putInt("laboratoryLevel", laboratoryLevel);
        nbt.putInt("terminalLevel", terminalLevel);
        
        // Combo
        nbt.putInt("highestCombo", highestCombo);
        
        // Settings
        nbt.putBoolean("soundEnabled", soundEnabled);
        nbt.putBoolean("chatAlertsEnabled", chatAlertsEnabled);
        nbt.putBoolean("toastEnabled", toastEnabled);
        nbt.putBoolean("actionBarEnabled", actionBarEnabled);
        nbt.putBoolean("autoCollectEnabled", autoCollectEnabled);
        nbt.putBoolean("durabilityWarningsEnabled", durabilityWarningsEnabled);
        
        // Selected Tabs
        nbt.putString("quarryTab", quarryTab);
        nbt.putString("estateTab", estateTab);
        nbt.putString("arenaTab", arenaTab);
        nbt.putString("laboratoryTab", laboratoryTab);
        nbt.putString("terminalTab", terminalTab);
        
        // Statistics
        nbt.putLong("totalBlocksMined", totalBlocksMined);
        nbt.putLong("totalCropsHarvested", totalCropsHarvested);
        nbt.putLong("totalMobsSlain", totalMobsSlain);
        nbt.putLong("totalPotionsBrewed", totalPotionsBrewed);
        nbt.putLong("totalDeliveries", totalDeliveries);
        nbt.putInt("unreadNotifications", unreadNotifications);
        
        // Per-Tab Tools
        CompoundTag toolsTag = new CompoundTag();
        for (Map.Entry<String, String> entry : tabToolIds.entrySet()) {
            String key = entry.getKey();
            CompoundTag toolTag = new CompoundTag();
            toolTag.putString("id", entry.getValue());
            toolTag.putInt("count", tabToolCounts.getOrDefault(key, 1));
            toolsTag.put(key, toolTag);
        }
        nbt.put("tabTools", toolsTag);
        
        // Per-Tab Durability
        CompoundTag durabilityTag = new CompoundTag();
        for (Map.Entry<String, Integer> entry : tabToolDurability.entrySet()) {
            durabilityTag.putInt(entry.getKey(), entry.getValue());
        }
        nbt.put("tabDurability", durabilityTag);
        
        // Per-Tab Active States
        CompoundTag activeTag = new CompoundTag();
        for (Map.Entry<String, Boolean> entry : tabActiveStates.entrySet()) {
            activeTag.putBoolean(entry.getKey(), entry.getValue());
        }
        nbt.put("tabActive", activeTag);
        
        // Per-Tab Buffers
        CompoundTag buffersTag = new CompoundTag();
        for (Map.Entry<String, Map<Item, Integer>> entry : tabBuffers.entrySet()) {
            CompoundTag bufferTag = new CompoundTag();
            for (Map.Entry<Item, Integer> itemEntry : entry.getValue().entrySet()) {
                bufferTag.putInt(getItemId(itemEntry.getKey()), itemEntry.getValue());
            }
            buffersTag.put(entry.getKey(), bufferTag);
        }
        nbt.put("tabBuffers", buffersTag);
        
        return nbt;
    }
    
    public static PocketPlayerData fromNBT(CompoundTag nbt) {
        PocketPlayerData data = new PocketPlayerData();
        
        // Economy - default to 0 coins for new players!
        data.coins = nbt.getInt("coins").orElse(0);
        data.storedXp = nbt.getInt("storedXp").orElse(0);
        data.lifetimeEarnings = nbt.getLong("lifetimeEarnings").orElse(0L);
        data.lifetimeItemsCollected = nbt.getLong("lifetimeItemsCollected").orElse(0L);
        data.lifetimeSellValue = nbt.getLong("lifetimeSellValue").orElse(0L);
        
        // Levels (clamped to 1-20)
        data.quarryLevel = Math.max(1, Math.min(MAX_LEVEL, nbt.getInt("quarryLevel").orElse(1)));
        data.estateLevel = Math.max(1, Math.min(MAX_LEVEL, nbt.getInt("estateLevel").orElse(1)));
        data.arenaLevel = Math.max(1, Math.min(MAX_LEVEL, nbt.getInt("arenaLevel").orElse(1)));
        data.laboratoryLevel = Math.max(1, Math.min(MAX_LEVEL, nbt.getInt("laboratoryLevel").orElse(1)));
        data.terminalLevel = Math.max(1, Math.min(MAX_LEVEL, nbt.getInt("terminalLevel").orElse(1)));
        
        // Combo
        data.highestCombo = nbt.getInt("highestCombo").orElse(0);
        
        // Settings
        data.soundEnabled = nbt.getBoolean("soundEnabled").orElse(true);
        data.chatAlertsEnabled = nbt.getBoolean("chatAlertsEnabled").orElse(true);
        data.toastEnabled = nbt.getBoolean("toastEnabled").orElse(true);
        data.actionBarEnabled = nbt.getBoolean("actionBarEnabled").orElse(true);
        data.autoCollectEnabled = nbt.getBoolean("autoCollectEnabled").orElse(false);
        data.durabilityWarningsEnabled = nbt.getBoolean("durabilityWarningsEnabled").orElse(true);
        
        // Selected Tabs
        data.quarryTab = nbt.getString("quarryTab").orElse("excavator");
        data.estateTab = nbt.getString("estateTab").orElse("cultivator");
        data.arenaTab = nbt.getString("arenaTab").orElse("slayer");
        data.laboratoryTab = nbt.getString("laboratoryTab").orElse("alchemist");
        data.terminalTab = nbt.getString("terminalTab").orElse("courier");
        
        // Statistics
        data.totalBlocksMined = nbt.getLong("totalBlocksMined").orElse(0L);
        data.totalCropsHarvested = nbt.getLong("totalCropsHarvested").orElse(0L);
        data.totalMobsSlain = nbt.getLong("totalMobsSlain").orElse(0L);
        data.totalPotionsBrewed = nbt.getLong("totalPotionsBrewed").orElse(0L);
        data.totalDeliveries = nbt.getLong("totalDeliveries").orElse(0L);
        data.unreadNotifications = nbt.getInt("unreadNotifications").orElse(0);
        
        // Per-Tab Tools
        nbt.getCompound("tabTools").ifPresent(toolsTag -> {
            for (String module : new String[]{"quarry", "estate", "arena", "laboratory", "terminal"}) {
                String[] tabs = data.getTabsForModule(module);
                for (String tab : tabs) {
                    String key = getTabKey(module, tab);
                    toolsTag.getCompound(key).ifPresent(toolTag -> {
                        String id = toolTag.getString("id").orElse("");
                        int count = toolTag.getInt("count").orElse(1);
                        if (!id.isEmpty()) {
                            data.tabToolIds.put(key, id);
                            data.tabToolCounts.put(key, count);
                        }
                    });
                }
            }
        });
        
        // Per-Tab Durability
        nbt.getCompound("tabDurability").ifPresent(durabilityTag -> {
            for (String module : new String[]{"quarry", "estate", "arena", "laboratory", "terminal"}) {
                String[] tabs = data.getTabsForModule(module);
                for (String tab : tabs) {
                    String key = getTabKey(module, tab);
                    int durability = durabilityTag.getInt(key).orElse(MAX_DURABILITY);
                    data.tabToolDurability.put(key, durability);
                }
            }
        });
        
        // Per-Tab Active States
        nbt.getCompound("tabActive").ifPresent(activeTag -> {
            for (String module : new String[]{"quarry", "estate", "arena", "laboratory", "terminal"}) {
                String[] tabs = data.getTabsForModule(module);
                for (String tab : tabs) {
                    String key = getTabKey(module, tab);
                    boolean active = activeTag.getBoolean(key).orElse(false);
                    if (active) {
                        data.tabActiveStates.put(key, true);
                    }
                }
            }
        });
        
        // Per-Tab Buffers
        nbt.getCompound("tabBuffers").ifPresent(buffersTag -> {
            for (String module : new String[]{"quarry", "estate", "arena", "laboratory", "terminal"}) {
                String[] tabs = data.getTabsForModule(module);
                for (String tab : tabs) {
                    String key = getTabKey(module, tab);
                    buffersTag.getCompound(key).ifPresent(bufferTag -> {
                        Map<Item, Integer> buffer = new HashMap<>();
                        for (Item item : BuiltInRegistries.ITEM) {
                            String itemId = BuiltInRegistries.ITEM.getKey(item).toString();
                            if (bufferTag.contains(itemId)) {
                                int count = bufferTag.getInt(itemId).orElse(0);
                                if (count > 0) {
                                    buffer.put(item, count);
                                }
                            }
                        }
                        if (!buffer.isEmpty()) {
                            data.tabBuffers.put(key, buffer);
                        }
                    });
                }
            }
        });
        
        return data;
    }
}
