package com.pocketlife.data;

/**
 * Configuration settings for Pocket Life
 */
public class PocketConfig {
    
    // UI Settings
    public boolean enableSoundEffects = true;
    public boolean enableChatAlerts = true;
    public boolean enableToastNotifications = true;
    public boolean enableAnimations = true;
    
    // Economy Settings (BALANCED)
    public int startingCoins = 0; // Start with nothing - earn your way!
    
    // Module Base Costs
    public int quarryBaseCost = 50;
    public int estateBaseCost = 50;
    public int arenaBaseCost = 50;
    public int laboratoryBaseCost = 100;
    public int terminalBaseCost = 75;
    
    // Tool Efficiency Multipliers
    public double woodenToolMultiplier = 0.5;
    public double stoneToolMultiplier = 0.75;
    public double ironToolMultiplier = 1.0;
    public double goldenToolMultiplier = 3.0;
    public double diamondToolMultiplier = 1.5;
    public double netheriteToolMultiplier = 2.0;
    
    // Tool Durability Usage
    public int baseDurabilityPerTick = 1;
    public int durabilityTickInterval = 100; // Every 5 seconds
    
    public PocketConfig() {
        // Default values are set above
    }
}
