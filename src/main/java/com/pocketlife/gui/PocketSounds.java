package com.pocketlife.gui;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.level.Level;

/**
 * Sound effects manager for Pocket Life GUIs
 * Uses 1.21.11 compatible sound playing methods
 */
public class PocketSounds {
    
    /**
     * Play a menu open sound (alias for playMenuOpen)
     */
    public static void playOpen(ServerPlayer player) {
        playMenuOpen(player);
    }
    
    /**
     * Play a menu close sound (alias for playMenuClose)
     */
    public static void playClose(ServerPlayer player) {
        playMenuClose(player);
    }
    
    /**
     * Play a coin sound (alias for playPurchase)
     */
    public static void playCoin(ServerPlayer player) {
        playPurchase(player);
    }
    
    /**
     * Play a page turn sound
     */
    public static void playPageTurn(ServerPlayer player) {
        Level level = player.level();
        level.playSound(null, player.getX(), player.getY(), player.getZ(),
            SoundEvents.BOOK_PAGE_TURN,
            SoundSource.MASTER, 0.5f, 1.0f);
    }
    
    /**
     * Play a click sound (button press)
     */
    public static void playClick(ServerPlayer player) {
        Level level = player.level();
        level.playSound(null, player.getX(), player.getY(), player.getZ(),
            SoundEvents.UI_BUTTON_CLICK.value(),
            SoundSource.MASTER, 0.5f, 1.0f);
    }
    
    /**
     * Play a success sound (action completed)
     */
    public static void playSuccess(ServerPlayer player) {
        Level level = player.level();
        level.playSound(null, player.getX(), player.getY(), player.getZ(),
            SoundEvents.PLAYER_LEVELUP,
            SoundSource.MASTER, 0.5f, 1.5f);
    }
    
    /**
     * Play a small success sound (item collected, etc.)
     */
    public static void playSmallSuccess(ServerPlayer player) {
        Level level = player.level();
        level.playSound(null, player.getX(), player.getY(), player.getZ(),
            SoundEvents.EXPERIENCE_ORB_PICKUP,
            SoundSource.MASTER, 0.5f, 1.2f);
    }
    
    /**
     * Play an error sound (action failed)
     */
    public static void playError(ServerPlayer player) {
        Level level = player.level();
        level.playSound(null, player.getX(), player.getY(), player.getZ(),
            SoundEvents.VILLAGER_NO,
            SoundSource.MASTER, 0.5f, 1.0f);
    }
    
    /**
     * Play a warning sound
     */
    public static void playWarning(ServerPlayer player) {
        Level level = player.level();
        level.playSound(null, player.getX(), player.getY(), player.getZ(),
            SoundEvents.NOTE_BLOCK_BASS.value(),
            SoundSource.MASTER, 0.5f, 0.8f);
    }
    
    /**
     * Play a notification sound
     */
    public static void playNotification(ServerPlayer player) {
        Level level = player.level();
        level.playSound(null, player.getX(), player.getY(), player.getZ(),
            SoundEvents.NOTE_BLOCK_CHIME.value(),
            SoundSource.MASTER, 0.5f, 1.2f);
    }
    
    /**
     * Play a tool break sound
     */
    public static void playToolBreak(ServerPlayer player) {
        Level level = player.level();
        level.playSound(null, player.getX(), player.getY(), player.getZ(),
            SoundEvents.ITEM_BREAK,
            SoundSource.MASTER, 0.7f, 1.0f);
    }
    
    /**
     * Play a purchase/coin sound
     */
    public static void playPurchase(ServerPlayer player) {
        Level level = player.level();
        level.playSound(null, player.getX(), player.getY(), player.getZ(),
            SoundEvents.AMETHYST_BLOCK_CHIME,
            SoundSource.MASTER, 0.6f, 1.3f);
    }
    
    /**
     * Play a level up sound
     */
    public static void playLevelUp(ServerPlayer player) {
        Level level = player.level();
        level.playSound(null, player.getX(), player.getY(), player.getZ(),
            SoundEvents.PLAYER_LEVELUP,
            SoundSource.MASTER, 0.7f, 1.2f);
    }
    
    /**
     * Play an unlock sound
     */
    public static void playUnlock(ServerPlayer player) {
        Level level = player.level();
        level.playSound(null, player.getX(), player.getY(), player.getZ(),
            SoundEvents.CHEST_OPEN,
            SoundSource.MASTER, 0.6f, 1.0f);
    }
    
    /**
     * Play a menu open sound
     */
    public static void playMenuOpen(ServerPlayer player) {
        Level level = player.level();
        level.playSound(null, player.getX(), player.getY(), player.getZ(),
            SoundEvents.BOOK_PAGE_TURN,
            SoundSource.MASTER, 0.5f, 1.0f);
    }
    
    /**
     * Play a menu close sound
     */
    public static void playMenuClose(ServerPlayer player) {
        Level level = player.level();
        level.playSound(null, player.getX(), player.getY(), player.getZ(),
            SoundEvents.BOOK_PAGE_TURN,
            SoundSource.MASTER, 0.4f, 0.8f);
    }
    
    /**
     * Play a tick/progress sound
     */
    public static void playTick(ServerPlayer player) {
        Level level = player.level();
        level.playSound(null, player.getX(), player.getY(), player.getZ(),
            SoundEvents.LEVER_CLICK,
            SoundSource.MASTER, 0.3f, 1.5f);
    }
    
    /**
     * Play a mining/dig sound
     */
    public static void playMine(ServerPlayer player) {
        Level level = player.level();
        level.playSound(null, player.getX(), player.getY(), player.getZ(),
            SoundEvents.STONE_BREAK,
            SoundSource.MASTER, 0.5f, 1.0f);
    }
    
    /**
     * Play a harvest sound
     */
    public static void playHarvest(ServerPlayer player) {
        Level level = player.level();
        level.playSound(null, player.getX(), player.getY(), player.getZ(),
            SoundEvents.CROP_BREAK,
            SoundSource.MASTER, 0.5f, 1.0f);
    }
    
    /**
     * Play a combat/attack sound
     */
    public static void playCombat(ServerPlayer player) {
        Level level = player.level();
        level.playSound(null, player.getX(), player.getY(), player.getZ(),
            SoundEvents.PLAYER_ATTACK_SWEEP,
            SoundSource.MASTER, 0.5f, 1.0f);
    }
    
    /**
     * Play a brewing/alchemy sound
     */
    public static void playBrew(ServerPlayer player) {
        Level level = player.level();
        level.playSound(null, player.getX(), player.getY(), player.getZ(),
            SoundEvents.BREWING_STAND_BREW,
            SoundSource.MASTER, 0.5f, 1.0f);
    }
    
    /**
     * Play a delivery/package sound
     */
    public static void playDelivery(ServerPlayer player) {
        Level level = player.level();
        level.playSound(null, player.getX(), player.getY(), player.getZ(),
            SoundEvents.BUNDLE_DROP_CONTENTS,
            SoundSource.MASTER, 0.6f, 1.0f);
    }
}
