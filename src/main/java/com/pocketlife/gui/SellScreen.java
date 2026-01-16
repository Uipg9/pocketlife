package com.pocketlife.gui;

import com.pocketlife.data.ItemPricing;
import com.pocketlife.data.PlayerDataManager;
import com.pocketlife.data.PocketPlayerData;
import com.pocketlife.gui.dashboard.PocketDashboard;
import eu.pb4.sgui.api.elements.GuiElementBuilder;
import eu.pb4.sgui.api.gui.SimpleGui;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * 💰 SELL MENU SCREEN
 * 
 * A comprehensive shop interface for:
 * - Selling items from player inventory
 * - Selling items from module buffers
 * - Quick sell all from inventory
 * - Bulk selling with preview
 */
public class SellScreen {
    
    private static final String[] MODULES = {"quarry", "estate", "arena", "laboratory", "terminal"};
    private static final String[] MODULE_NAMES = {"⛏ Quarry", "🌾 Estate", "⚔ Arena", "🧪 Lab", "📦 Terminal"};
    private static final Item[] MODULE_ICONS = {
        Items.IRON_PICKAXE, Items.WHEAT, Items.IRON_SWORD, 
        Items.BREWING_STAND, Items.EMERALD
    };
    
    public static void open(ServerPlayer player) {
        PocketPlayerData data = PlayerDataManager.getData(player);
        
        SimpleGui gui = new SimpleGui(MenuType.GENERIC_9x6, player, false);
        gui.setTitle(Component.literal("💰 Sell Shop - Balance: $" + data.getCoins()));
        
        // === ROW 0: Header ===
        gui.setSlot(4, new GuiElementBuilder(Items.GOLD_INGOT)
            .setName(Component.literal("💰 Sell Shop").withStyle(ChatFormatting.GOLD, ChatFormatting.BOLD))
            .addLoreLine(Component.literal("━━━━━━━━━━━━━━━━━━━━━").withStyle(ChatFormatting.DARK_GRAY))
            .addLoreLine(Component.literal("Balance: $" + data.getCoins()).withStyle(ChatFormatting.GREEN))
            .addLoreLine(Component.literal("Lifetime Earnings: $" + data.getLifetimeEarnings()).withStyle(ChatFormatting.GRAY))
            .addLoreLine(Component.literal("Lifetime Sold: $" + data.getLifetimeSellValue()).withStyle(ChatFormatting.GRAY))
            .addLoreLine(Component.literal("━━━━━━━━━━━━━━━━━━━━━").withStyle(ChatFormatting.DARK_GRAY))
            .build());
        
        // Wallet display (slot 8)
        gui.setSlot(8, new GuiElementBuilder(Items.EMERALD)
            .setName(Component.literal("💎 Wallet").withStyle(ChatFormatting.GREEN, ChatFormatting.BOLD))
            .addLoreLine(Component.literal("Current: $" + data.getCoins()).withStyle(ChatFormatting.GOLD))
            .build());
        
        // === ROW 1: Module Buffers ===
        gui.setSlot(9, new GuiElementBuilder(Items.CHEST)
            .setName(Component.literal("📦 Sell from Module Buffers").withStyle(ChatFormatting.AQUA, ChatFormatting.BOLD))
            .addLoreLine(Component.literal("Click a module below to sell its items").withStyle(ChatFormatting.GRAY))
            .build());
        
        // Module buffer buttons
        int totalAllBuffers = 0;
        int totalAllValue = 0;
        
        for (int i = 0; i < MODULES.length; i++) {
            String module = MODULES[i];
            Map<Item, Integer> buffer = data.getModuleBuffer(module);
            int itemCount = buffer.values().stream().mapToInt(Integer::intValue).sum();
            int value = ItemPricing.getTotalValue(buffer);
            
            totalAllBuffers += itemCount;
            totalAllValue += value;
            
            final int moduleIdx = i;
            gui.setSlot(11 + i, new GuiElementBuilder(MODULE_ICONS[i])
                .setName(Component.literal(MODULE_NAMES[i]).withStyle(ChatFormatting.WHITE))
                .addLoreLine(Component.literal("Items: " + itemCount).withStyle(ChatFormatting.GRAY))
                .addLoreLine(Component.literal("Value: $" + value).withStyle(ChatFormatting.GOLD))
                .addLoreLine(Component.empty())
                .addLoreLine(itemCount > 0 
                    ? Component.literal("Click to sell all!").withStyle(ChatFormatting.GREEN)
                    : Component.literal("No items to sell").withStyle(ChatFormatting.RED))
                .setCallback((slot, type, action) -> {
                    if (itemCount > 0) {
                        sellModuleBuffer(player, data, module, MODULE_NAMES[moduleIdx]);
                        open(player); // Refresh
                    }
                })
                .build());
        }
        
        // === ROW 2: Sell All Buffers Button ===
        int finalTotalValue = totalAllValue;
        int finalTotalItems = totalAllBuffers;
        
        gui.setSlot(22, new GuiElementBuilder(totalAllBuffers > 0 ? Items.GOLD_BLOCK : Items.BARRIER)
            .setName(Component.literal("💎 SELL ALL BUFFERS").withStyle(ChatFormatting.GOLD, ChatFormatting.BOLD))
            .addLoreLine(Component.literal("━━━━━━━━━━━━━━━━━━━━━").withStyle(ChatFormatting.DARK_GRAY))
            .addLoreLine(Component.literal("Total Items: " + totalAllBuffers).withStyle(ChatFormatting.WHITE))
            .addLoreLine(Component.literal("Total Value: $" + totalAllValue).withStyle(ChatFormatting.GREEN))
            .addLoreLine(Component.literal("━━━━━━━━━━━━━━━━━━━━━").withStyle(ChatFormatting.DARK_GRAY))
            .addLoreLine(totalAllBuffers > 0 
                ? Component.literal("Click to sell everything!").withStyle(ChatFormatting.YELLOW)
                : Component.literal("No items in any buffer").withStyle(ChatFormatting.RED))
            .glow()
            .setCallback((slot, type, action) -> {
                if (finalTotalItems > 0) {
                    sellAllBuffers(player, data);
                    open(player); // Refresh
                }
            })
            .build());
        
        // === ROW 3: Inventory Selling Section ===
        gui.setSlot(27, new GuiElementBuilder(Items.BUNDLE)
            .setName(Component.literal("🎒 Sell from Inventory").withStyle(ChatFormatting.LIGHT_PURPLE, ChatFormatting.BOLD))
            .addLoreLine(Component.literal("Sell sellable items from your inventory").withStyle(ChatFormatting.GRAY))
            .build());
        
        // Calculate inventory sellable value
        int invValue = 0;
        int invCount = 0;
        for (int i = 0; i < player.getInventory().getContainerSize(); i++) {
            ItemStack stack = player.getInventory().getItem(i);
            if (!stack.isEmpty() && ItemPricing.isSellable(stack.getItem())) {
                invValue += ItemPricing.getTotalValue(stack.getItem(), stack.getCount());
                invCount += stack.getCount();
            }
        }
        
        int finalInvValue = invValue;
        int finalInvCount = invCount;
        
        gui.setSlot(31, new GuiElementBuilder(invCount > 0 ? Items.HOPPER : Items.BARRIER)
            .setName(Component.literal("🎒 SELL ALL INVENTORY").withStyle(ChatFormatting.LIGHT_PURPLE, ChatFormatting.BOLD))
            .addLoreLine(Component.literal("━━━━━━━━━━━━━━━━━━━━━").withStyle(ChatFormatting.DARK_GRAY))
            .addLoreLine(Component.literal("Sellable Items: " + invCount).withStyle(ChatFormatting.WHITE))
            .addLoreLine(Component.literal("Total Value: $" + invValue).withStyle(ChatFormatting.GREEN))
            .addLoreLine(Component.literal("━━━━━━━━━━━━━━━━━━━━━").withStyle(ChatFormatting.DARK_GRAY))
            .addLoreLine(invCount > 0 
                ? Component.literal("⚠ This will sell items from your inventory!").withStyle(ChatFormatting.RED)
                : Component.literal("No sellable items in inventory").withStyle(ChatFormatting.GRAY))
            .addLoreLine(invCount > 0 
                ? Component.literal("Click to sell!").withStyle(ChatFormatting.YELLOW)
                : Component.empty())
            .setCallback((slot, type, action) -> {
                if (finalInvCount > 0) {
                    sellInventory(player, data);
                    open(player); // Refresh
                }
            })
            .build());
        
        // === ROW 4: Price Guide Preview ===
        gui.setSlot(36, new GuiElementBuilder(Items.BOOK)
            .setName(Component.literal("📖 Price Guide").withStyle(ChatFormatting.YELLOW, ChatFormatting.BOLD))
            .addLoreLine(Component.literal("Item prices by rarity:").withStyle(ChatFormatting.GRAY))
            .addLoreLine(Component.literal("§7Common: $" + ItemPricing.COMMON + "-$2"))
            .addLoreLine(Component.literal("§aUncommon: $" + ItemPricing.UNCOMMON + "-$7"))
            .addLoreLine(Component.literal("§bRare: $" + ItemPricing.RARE + "-$19"))
            .addLoreLine(Component.literal("§dEpic: $" + ItemPricing.EPIC + "-$49"))
            .addLoreLine(Component.literal("§6Legendary: $" + ItemPricing.LEGENDARY + "-$99"))
            .addLoreLine(Component.literal("§5Mythic: $" + ItemPricing.MYTHIC + "+"))
            .build());
        
        // Sample prices
        addSamplePrice(gui, 38, Items.COAL, "Common");
        addSamplePrice(gui, 39, Items.IRON_INGOT, "Rare");
        addSamplePrice(gui, 40, Items.DIAMOND, "Epic");
        addSamplePrice(gui, 41, Items.NETHERITE_INGOT, "Legendary");
        addSamplePrice(gui, 42, Items.NETHER_STAR, "Mythic");
        
        // === ROW 5: Navigation ===
        gui.setSlot(45, new GuiElementBuilder(Items.ARROW)
            .setName(Component.literal("← Back to Dashboard").withStyle(ChatFormatting.YELLOW))
            .setCallback((slot, type, action) -> new PocketDashboard(player).open())
            .build());
        
        // Quick Stats
        gui.setSlot(49, new GuiElementBuilder(Items.PAPER)
            .setName(Component.literal("📊 Quick Stats").withStyle(ChatFormatting.AQUA))
            .addLoreLine(Component.literal("Items Collected: " + data.getLifetimeItemsCollected()).withStyle(ChatFormatting.GRAY))
            .addLoreLine(Component.literal("Items Sold: $" + data.getLifetimeSellValue()).withStyle(ChatFormatting.GRAY))
            .build());
        
        // MEGA SELL (everything)
        int megaValue = finalTotalValue + finalInvValue;
        int megaCount = finalTotalItems + finalInvCount;
        
        gui.setSlot(53, new GuiElementBuilder(megaCount > 0 ? Items.DIAMOND_BLOCK : Items.BARRIER)
            .setName(Component.literal("⭐ MEGA SELL").withStyle(ChatFormatting.AQUA, ChatFormatting.BOLD))
            .addLoreLine(Component.literal("Sell EVERYTHING at once!").withStyle(ChatFormatting.WHITE))
            .addLoreLine(Component.literal("━━━━━━━━━━━━━━━━━━━━━").withStyle(ChatFormatting.DARK_GRAY))
            .addLoreLine(Component.literal("Total: " + megaCount + " items").withStyle(ChatFormatting.GRAY))
            .addLoreLine(Component.literal("Value: $" + megaValue).withStyle(ChatFormatting.GREEN))
            .addLoreLine(Component.literal("━━━━━━━━━━━━━━━━━━━━━").withStyle(ChatFormatting.DARK_GRAY))
            .addLoreLine(megaCount > 0 
                ? Component.literal("Click for MEGA SELL!").withStyle(ChatFormatting.YELLOW)
                : Component.literal("Nothing to sell").withStyle(ChatFormatting.RED))
            .glow()
            .setCallback((slot, type, action) -> {
                if (megaCount > 0) {
                    sellAllBuffers(player, data);
                    sellInventory(player, data);
                    open(player); // Refresh
                }
            })
            .build());
        
        // Fill empty slots
        for (int i = 0; i < 54; i++) {
            if (gui.getSlot(i) == null) {
                gui.setSlot(i, new GuiElementBuilder(Items.GRAY_STAINED_GLASS_PANE)
                    .setName(Component.empty())
                    .hideTooltip()
                    .build());
            }
        }
        
        gui.open();
    }
    
    private static void addSamplePrice(SimpleGui gui, int slot, Item item, String rarity) {
        int price = ItemPricing.getPrice(item);
        gui.setSlot(slot, new GuiElementBuilder(item)
            .setName(Component.literal(item.getName(ItemStack.EMPTY).getString()).withStyle(ChatFormatting.WHITE))
            .addLoreLine(Component.literal(ItemPricing.getRarityName(item)))
            .addLoreLine(Component.literal("Price: $" + price + " each").withStyle(ChatFormatting.GOLD))
            .build());
    }
    
    private static void sellModuleBuffer(ServerPlayer player, PocketPlayerData data, 
                                         String module, String moduleName) {
        Map<Item, Integer> buffer = data.getModuleBuffer(module);
        int value = ItemPricing.getTotalValue(buffer);
        int count = buffer.values().stream().mapToInt(Integer::intValue).sum();
        
        if (count > 0 && value > 0) {
            // Add coins
            data.addCoins(value);
            data.addSellValue(value);
            
            // Clear all tab buffers for this module
            for (String tab : data.getTabsForModule(module)) {
                data.clearTabBuffer(module, tab);
            }
            
            // Save
            PlayerDataManager.savePlayerData(player);
            
            // Notify
            player.sendSystemMessage(Component.literal("§a[Sell] §7Sold §f" + count + " items §7from " + moduleName + " for §6$" + value + "§7!"));
        }
    }
    
    private static void sellAllBuffers(ServerPlayer player, PocketPlayerData data) {
        int totalValue = 0;
        int totalCount = 0;
        
        for (String module : MODULES) {
            Map<Item, Integer> buffer = data.getModuleBuffer(module);
            totalValue += ItemPricing.getTotalValue(buffer);
            totalCount += buffer.values().stream().mapToInt(Integer::intValue).sum();
            
            // Clear all tab buffers for this module
            for (String tab : data.getTabsForModule(module)) {
                data.clearTabBuffer(module, tab);
            }
        }
        
        if (totalCount > 0) {
            data.addCoins(totalValue);
            data.addSellValue(totalValue);
            PlayerDataManager.savePlayerData(player);
            
            player.sendSystemMessage(Component.literal("§a[Sell] §7Sold §f" + totalCount + " items §7from all buffers for §6$" + totalValue + "§7!"));
        }
    }
    
    private static void sellInventory(ServerPlayer player, PocketPlayerData data) {
        int totalValue = 0;
        int totalCount = 0;
        
        for (int i = 0; i < player.getInventory().getContainerSize(); i++) {
            ItemStack stack = player.getInventory().getItem(i);
            if (!stack.isEmpty() && ItemPricing.isSellable(stack.getItem())) {
                int value = ItemPricing.getTotalValue(stack.getItem(), stack.getCount());
                totalValue += value;
                totalCount += stack.getCount();
                player.getInventory().setItem(i, ItemStack.EMPTY);
            }
        }
        
        if (totalCount > 0) {
            data.addCoins(totalValue);
            data.addSellValue(totalValue);
            PlayerDataManager.savePlayerData(player);
            
            player.sendSystemMessage(Component.literal("§a[Sell] §7Sold §f" + totalCount + " inventory items §7for §6$" + totalValue + "§7!"));
        }
    }
}
