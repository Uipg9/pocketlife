package com.pocketlife.gui;

import eu.pb4.sgui.api.elements.GuiElementBuilder;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;

import java.util.ArrayList;
import java.util.List;

/**
 * Factory methods for creating consistent GUI elements
 * Provides a unified visual style across all Pocket Life GUIs
 */
public class PocketElements {
    
    // ═══════════════════════════════════════════════════════════
    // BACKGROUND FILLERS
    // ═══════════════════════════════════════════════════════════
    
    /**
     * Create a dark background filler (dark gray glass)
     */
    public static GuiElementBuilder darkFiller() {
        return new GuiElementBuilder()
            .setItem(Items.GRAY_STAINED_GLASS_PANE)
            .setName(Component.literal(" "))
            .hideTooltip();
    }
    
    /**
     * Create a light background filler
     */
    public static GuiElementBuilder lightFiller() {
        return new GuiElementBuilder()
            .setItem(Items.LIGHT_GRAY_STAINED_GLASS_PANE)
            .setName(Component.literal(" "))
            .hideTooltip();
    }
    
    /**
     * Create a themed background filler
     */
    public static GuiElementBuilder themedFiller(PocketTheme.ModuleTheme theme) {
        Item pane = switch (theme) {
            case QUARRY -> Items.CYAN_STAINED_GLASS_PANE;
            case ESTATE -> Items.LIME_STAINED_GLASS_PANE;
            case ARENA -> Items.RED_STAINED_GLASS_PANE;
            case LABORATORY -> Items.PURPLE_STAINED_GLASS_PANE;
            case TERMINAL -> Items.ORANGE_STAINED_GLASS_PANE;
            default -> Items.YELLOW_STAINED_GLASS_PANE;
        };
        
        return new GuiElementBuilder()
            .setItem(pane)
            .setName(Component.literal(" "))
            .hideTooltip();
    }
    
    // ═══════════════════════════════════════════════════════════
    // NAVIGATION BUTTONS
    // ═══════════════════════════════════════════════════════════
    
    /**
     * Create a home button (returns to dashboard)
     */
    public static GuiElementBuilder homeButton() {
        return new GuiElementBuilder()
            .setItem(Items.COMPASS)
            .setName(Component.literal("§6§l🏠 Home"))
            .addLoreLine(Component.literal("§7Return to the Dashboard"))
            .glow();
    }
    
    /**
     * Create a back button
     */
    public static GuiElementBuilder backButton(String destination) {
        return new GuiElementBuilder()
            .setItem(Items.ARROW)
            .setName(Component.literal("§7◀ Back"))
            .addLoreLine(Component.literal("§8Return to " + destination));
    }
    
    /**
     * Create a close button
     */
    public static GuiElementBuilder closeButton() {
        return new GuiElementBuilder()
            .setItem(Items.BARRIER)
            .setName(Component.literal("§c✗ Close"))
            .addLoreLine(Component.literal("§7Close this menu"));
    }
    
    /**
     * Create a previous page button
     */
    public static GuiElementBuilder previousPageButton(int currentPage, int totalPages) {
        boolean canGo = currentPage > 0;
        
        return new GuiElementBuilder()
            .setItem(canGo ? Items.ARROW : Items.GRAY_DYE)
            .setName(Component.literal(canGo ? "§e◀ Previous Page" : "§7◀ Previous Page"))
            .addLoreLine(Component.literal(canGo 
                ? "§7Go to page " + currentPage
                : "§8You're on the first page"));
    }
    
    /**
     * Create a next page button
     */
    public static GuiElementBuilder nextPageButton(int currentPage, int totalPages) {
        boolean canGo = currentPage < totalPages - 1;
        
        return new GuiElementBuilder()
            .setItem(canGo ? Items.ARROW : Items.GRAY_DYE)
            .setName(Component.literal(canGo ? "§eNext Page ▶" : "§7Next Page ▶"))
            .addLoreLine(Component.literal(canGo 
                ? "§7Go to page " + (currentPage + 2)
                : "§8You're on the last page"));
    }
    
    /**
     * Create a page indicator
     */
    public static GuiElementBuilder pageIndicator(int currentPage, int totalPages) {
        return new GuiElementBuilder()
            .setItem(Items.PAPER)
            .setName(Component.literal("§ePage " + (currentPage + 1) + " of " + totalPages))
            .setCount(Math.min(64, currentPage + 1));
    }
    
    // ═══════════════════════════════════════════════════════════
    // STATUS DISPLAYS
    // ═══════════════════════════════════════════════════════════
    
    /**
     * Create a wallet display element
     */
    public static GuiElementBuilder walletDisplay(int coins) {
        return new GuiElementBuilder()
            .setItem(Items.GOLD_INGOT)
            .setName(Component.literal("§6§l💰 Wallet"))
            .addLoreLine(Component.literal("§7Balance: §a$" + String.format("%,d", coins)))
            .addLoreLine(Component.literal(""))
            .addLoreLine(Component.literal("§8Click to manage funds"));
    }
    
    /**
     * Create an XP tank display element
     */
    public static GuiElementBuilder xpDisplay(int xp, int playerLevel) {
        return new GuiElementBuilder()
            .setItem(Items.EXPERIENCE_BOTTLE)
            .setName(Component.literal("§b§l✨ XP Tank"))
            .addLoreLine(Component.literal("§7Stored: §b" + String.format("%,d", xp) + " XP"))
            .addLoreLine(Component.literal("§7Your Level: §a" + playerLevel))
            .addLoreLine(Component.literal(""))
            .addLoreLine(Component.literal("§8Click to deposit/withdraw"));
    }
    
    /**
     * Create a notification bell
     */
    public static GuiElementBuilder notificationBell(int unread) {
        GuiElementBuilder builder = new GuiElementBuilder()
            .setItem(unread > 0 ? Items.BELL : Items.IRON_NUGGET)
            .setName(Component.literal(unread > 0 
                ? "§c§l🔔 Notifications (" + unread + ")"
                : "§7🔔 Notifications"));
        
        if (unread > 0) {
            builder.addLoreLine(Component.literal("§eYou have " + unread + " unread notifications!"));
            builder.glow();
        } else {
            builder.addLoreLine(Component.literal("§7No new notifications"));
        }
        
        return builder;
    }
    
    /**
     * Create a settings button
     */
    public static GuiElementBuilder settingsButton() {
        return new GuiElementBuilder()
            .setItem(Items.COMPARATOR)
            .setName(Component.literal("§e§l⚙️ Settings"))
            .addLoreLine(Component.literal("§7Configure your preferences"))
            .addLoreLine(Component.literal(""))
            .addLoreLine(Component.literal("§8• Sound Effects"))
            .addLoreLine(Component.literal("§8• Chat Alerts"))
            .addLoreLine(Component.literal("§8• Notifications"));
    }
    
    // ═══════════════════════════════════════════════════════════
    // MODULE HERO ICONS
    // ═══════════════════════════════════════════════════════════
    
    /**
     * Create a module hero icon for the dashboard
     */
    public static GuiElementBuilder moduleHeroIcon(PocketTheme.ModuleTheme theme, int level, boolean active) {
        GuiElementBuilder builder = new GuiElementBuilder()
            .setItem(theme.icon)
            .setName(Component.literal(theme.getFormattedTitle()))
            .addLoreLine(Component.literal(theme.getFormattedSubtitle()))
            .addLoreLine(Component.literal(""))
            .addLoreLine(Component.literal("§7Level: " + theme.color + level))
            .addLoreLine(Component.literal("§7Status: " + (active ? "§a● Active" : "§7○ Inactive")))
            .addLoreLine(Component.literal(""))
            .addLoreLine(Component.literal("§eClick to open!"));
        
        if (active) {
            builder.glow();
        }
        
        return builder;
    }
    
    // ═══════════════════════════════════════════════════════════
    // TAB BUTTONS
    // ═══════════════════════════════════════════════════════════
    
    /**
     * Create a tab button
     */
    public static GuiElementBuilder tabButton(Item icon, String name, String description, boolean selected) {
        GuiElementBuilder builder = new GuiElementBuilder()
            .setItem(icon)
            .setName(Component.literal((selected ? "§e§l" : "§7") + name))
            .addLoreLine(Component.literal("§8" + description));
        
        if (selected) {
            builder.addLoreLine(Component.literal(""));
            builder.addLoreLine(Component.literal("§a✓ Selected"));
            builder.glow();
        } else {
            builder.addLoreLine(Component.literal(""));
            builder.addLoreLine(Component.literal("§7Click to select"));
        }
        
        return builder;
    }
    
    // ═══════════════════════════════════════════════════════════
    // TOOL SLOTS
    // ═══════════════════════════════════════════════════════════
    
    /**
     * Create an empty tool slot
     */
    public static GuiElementBuilder emptyToolSlot(String toolType) {
        return new GuiElementBuilder()
            .setItem(Items.LIGHT_GRAY_STAINED_GLASS_PANE)
            .setName(Component.literal("§7Empty " + toolType + " Slot"))
            .addLoreLine(Component.literal("§8Place a " + toolType.toLowerCase() + " here"))
            .addLoreLine(Component.literal("§8to enable this module."))
            .addLoreLine(Component.literal(""))
            .addLoreLine(Component.literal("§eClick with a tool to insert"));
    }
    
    /**
     * Create a filled tool slot
     */
    public static GuiElementBuilder filledToolSlot(Item tool, int durability, int maxDurability) {
        double durabilityPercent = (double) durability / maxDurability;
        String durabilityBar = PocketTheme.createGradientProgressBar(durabilityPercent, 10);
        
        String durabilityColor;
        if (durabilityPercent > 0.5) durabilityColor = "§a";
        else if (durabilityPercent > 0.25) durabilityColor = "§e";
        else durabilityColor = "§c";
        
        return new GuiElementBuilder()
            .setItem(tool)
            .setName(Component.literal("§f" + formatItemName(tool)))
            .addLoreLine(Component.literal("§7Durability: " + durabilityColor + durability + "§7/" + maxDurability))
            .addLoreLine(Component.literal(durabilityBar))
            .addLoreLine(Component.literal(""))
            .addLoreLine(Component.literal("§eClick to remove"));
    }
    
    // ═══════════════════════════════════════════════════════════
    // TOGGLE BUTTONS
    // ═══════════════════════════════════════════════════════════
    
    /**
     * Create a toggle button
     */
    public static GuiElementBuilder toggleButton(String label, boolean enabled) {
        return new GuiElementBuilder()
            .setItem(enabled ? Items.LIME_DYE : Items.GRAY_DYE)
            .setName(Component.literal((enabled ? "§a" : "§7") + label))
            .addLoreLine(Component.literal(enabled ? "§a✓ Enabled" : "§7○ Disabled"))
            .addLoreLine(Component.literal(""))
            .addLoreLine(Component.literal("§eClick to toggle"));
    }
    
    /**
     * Create an action button (start/stop)
     */
    public static GuiElementBuilder actionButton(boolean active) {
        return new GuiElementBuilder()
            .setItem(active ? Items.RED_CONCRETE : Items.LIME_CONCRETE)
            .setName(Component.literal(active ? "§c§l■ STOP" : "§a§l▶ START"))
            .addLoreLine(Component.literal(active 
                ? "§7Click to stop this operation"
                : "§7Click to start this operation"));
    }
    
    // ═══════════════════════════════════════════════════════════
    // OUTPUT & COLLECT BUTTONS
    // ═══════════════════════════════════════════════════════════
    
    /**
     * Create an output collection button
     */
    public static GuiElementBuilder collectOutputButton(int itemCount) {
        GuiElementBuilder builder = new GuiElementBuilder()
            .setItem(itemCount > 0 ? Items.CHEST : Items.BARREL)
            .setName(Component.literal(itemCount > 0 
                ? "§e§l📦 Collect Output"
                : "§7📦 Output Empty"));
        
        if (itemCount > 0) {
            builder.addLoreLine(Component.literal("§7Items ready: §e" + itemCount));
            builder.addLoreLine(Component.literal(""));
            builder.addLoreLine(Component.literal("§aClick to collect all!"));
            builder.setCount(Math.min(64, itemCount));
            builder.glow();
        } else {
            builder.addLoreLine(Component.literal("§8No items to collect"));
        }
        
        return builder;
    }
    
    // ═══════════════════════════════════════════════════════════
    // INFO PANELS
    // ═══════════════════════════════════════════════════════════
    
    /**
     * Create an info panel element
     */
    public static GuiElementBuilder infoPanel(String title, List<String> lines) {
        GuiElementBuilder builder = new GuiElementBuilder()
            .setItem(Items.BOOK)
            .setName(Component.literal("§e§l" + title));
        
        for (String line : lines) {
            builder.addLoreLine(Component.literal(line));
        }
        
        return builder;
    }
    
    /**
     * Create a stats panel
     */
    public static GuiElementBuilder statsPanel(String moduleName, long stat1, String stat1Name, 
                                               long stat2, String stat2Name) {
        return new GuiElementBuilder()
            .setItem(Items.PAPER)
            .setName(Component.literal("§d§l📊 Statistics"))
            .addLoreLine(Component.literal("§7" + stat1Name + ": §f" + String.format("%,d", stat1)))
            .addLoreLine(Component.literal("§7" + stat2Name + ": §f" + String.format("%,d", stat2)));
    }
    
    // ═══════════════════════════════════════════════════════════
    // HELPER METHODS
    // ═══════════════════════════════════════════════════════════
    
    private static String formatItemName(Item item) {
        // Convert item ID to readable name
        String name = item.toString();
        // Remove "item." prefix if present
        if (name.startsWith("item.")) {
            name = name.substring(5);
        }
        // Remove namespace
        if (name.contains(":")) {
            name = name.substring(name.indexOf(":") + 1);
        }
        // Convert underscores to spaces and capitalize
        name = name.replace("_", " ");
        StringBuilder formatted = new StringBuilder();
        for (String word : name.split(" ")) {
            if (!word.isEmpty()) {
                formatted.append(Character.toUpperCase(word.charAt(0)))
                         .append(word.substring(1).toLowerCase())
                         .append(" ");
            }
        }
        return formatted.toString().trim();
    }
}
