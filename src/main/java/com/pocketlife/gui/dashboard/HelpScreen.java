package com.pocketlife.gui.dashboard;

import com.pocketlife.gui.PocketElements;
import com.pocketlife.gui.PocketSounds;
import eu.pb4.sgui.api.elements.GuiElementBuilder;
import eu.pb4.sgui.api.gui.SimpleGui;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.item.Items;

/**
 * ❓ HELP SCREEN
 * 
 * Guide and tutorial for Pocket Life features
 */
public class HelpScreen extends SimpleGui {
    
    private final ServerPlayer player;
    private final PocketDashboard parentGui;
    private int currentPage = 0;
    private static final int TOTAL_PAGES = 3;
    
    public HelpScreen(ServerPlayer player, PocketDashboard parentGui) {
        super(MenuType.GENERIC_9x6, player, false);
        this.player = player;
        this.parentGui = parentGui;
        
        setupGui();
    }
    
    private void setupGui() {
        this.setTitle(Component.literal("§e§l❓ Help & Guide §8| §7Page " + (currentPage + 1) + "/" + TOTAL_PAGES));
        
        // Fill background
        for (int i = 0; i < 54; i++) {
            this.setSlot(i, PocketElements.darkFiller());
        }
        
        // Header
        this.setSlot(0, new GuiElementBuilder()
            .setItem(Items.ARROW)
            .setName(Component.literal("§7◀ Back"))
            .addLoreLine(Component.literal("§8Return to Dashboard"))
            .setCallback((index, type, action) -> {
                PocketSounds.playClick(player);
                parentGui.refresh();
                parentGui.open();
            })
        );
        
        // Page content
        switch (currentPage) {
            case 0 -> setupOverviewPage();
            case 1 -> setupModulesPage();
            case 2 -> setupTipsPage();
        }
        
        // Navigation
        setupNavigation();
    }
    
    private void setupOverviewPage() {
        // Title
        this.setSlot(4, new GuiElementBuilder()
            .setItem(Items.KNOWLEDGE_BOOK)
            .setName(Component.literal("§6§l💎 Welcome to Pocket Life!"))
            .addLoreLine(Component.literal("§7Your premium lifestyle expansion"))
        );
        
        // Overview content
        this.setSlot(20, new GuiElementBuilder()
            .setItem(Items.COMPASS)
            .setName(Component.literal("§e§lThe Dashboard"))
            .addLoreLine(Component.literal("§7Access with §e/pocket §7or §e/p"))
            .addLoreLine(Component.literal(""))
            .addLoreLine(Component.literal("§8Your central hub for all"))
            .addLoreLine(Component.literal("§8Pocket Life activities."))
        );
        
        this.setSlot(22, new GuiElementBuilder()
            .setItem(Items.DIAMOND_PICKAXE)
            .setName(Component.literal("§e§lTool System"))
            .addLoreLine(Component.literal("§7Slot tools into modules"))
            .addLoreLine(Component.literal(""))
            .addLoreLine(Component.literal("§8Tools consume durability"))
            .addLoreLine(Component.literal("§8while operations run."))
        );
        
        this.setSlot(24, new GuiElementBuilder()
            .setItem(Items.CHEST)
            .setName(Component.literal("§e§lOutput Collection"))
            .addLoreLine(Component.literal("§7Collect your rewards"))
            .addLoreLine(Component.literal(""))
            .addLoreLine(Component.literal("§8Resources accumulate in"))
            .addLoreLine(Component.literal("§8output buffers for you."))
        );
        
        this.setSlot(31, new GuiElementBuilder()
            .setItem(Items.GOLD_INGOT)
            .setName(Component.literal("§e§lEconomy"))
            .addLoreLine(Component.literal("§7Earn and spend coins"))
            .addLoreLine(Component.literal(""))
            .addLoreLine(Component.literal("§8Buy upgrades, unlock"))
            .addLoreLine(Component.literal("§8new modules and features."))
        );
    }
    
    private void setupModulesPage() {
        // Title
        this.setSlot(4, new GuiElementBuilder()
            .setItem(Items.BOOKSHELF)
            .setName(Component.literal("§6§lThe Five Modules"))
            .addLoreLine(Component.literal("§7Your departments of life"))
        );
        
        // Module descriptions
        this.setSlot(19, new GuiElementBuilder()
            .setItem(Items.DIAMOND_PICKAXE)
            .setName(Component.literal("§b§l⛏️ The Quarry"))
            .addLoreLine(Component.literal("§7Mining & Excavation"))
            .addLoreLine(Component.literal(""))
            .addLoreLine(Component.literal("§8• Excavator: Stone mining"))
            .addLoreLine(Component.literal("§8• Landscaper: Dirt/grass"))
            .addLoreLine(Component.literal("§8• Prospector: Nether ores"))
            .addLoreLine(Component.literal("§8• Spelunker: Cave diving"))
        );
        
        this.setSlot(21, new GuiElementBuilder()
            .setItem(Items.WHEAT)
            .setName(Component.literal("§a§l🌾 The Estate"))
            .addLoreLine(Component.literal("§7Agriculture & Nature"))
            .addLoreLine(Component.literal(""))
            .addLoreLine(Component.literal("§8• Cultivator: Crop farming"))
            .addLoreLine(Component.literal("§8• Logger: Tree felling"))
            .addLoreLine(Component.literal("§8• Shearer: Wool & more"))
            .addLoreLine(Component.literal("§8• Apiarist: Beekeeping"))
            .addLoreLine(Component.literal("§8• Kitchen: Food crafting"))
        );
        
        this.setSlot(23, new GuiElementBuilder()
            .setItem(Items.IRON_SWORD)
            .setName(Component.literal("§c§l⚔️ The Arena"))
            .addLoreLine(Component.literal("§7Combat & Defense"))
            .addLoreLine(Component.literal(""))
            .addLoreLine(Component.literal("§8• Slayer: Mob hunting"))
            .addLoreLine(Component.literal("§8• Defender: Protection"))
            .addLoreLine(Component.literal("§8• Marksman: Ranged combat"))
            .addLoreLine(Component.literal("§8• Angler: Fishing"))
            .addLoreLine(Component.literal("§8• Diver: Underwater"))
        );
        
        this.setSlot(25, new GuiElementBuilder()
            .setItem(Items.BREWING_STAND)
            .setName(Component.literal("§5§l⚗️ The Laboratory"))
            .addLoreLine(Component.literal("§7Science & Research"))
            .addLoreLine(Component.literal(""))
            .addLoreLine(Component.literal("§8• Alchemist: Potions"))
            .addLoreLine(Component.literal("§8• Scribe: Enchantments"))
            .addLoreLine(Component.literal("§8• Scavenger: Archaeology"))
        );
        
        this.setSlot(31, new GuiElementBuilder()
            .setItem(Items.COMPASS)
            .setName(Component.literal("§6§l🚀 The Terminal"))
            .addLoreLine(Component.literal("§7Jobs & Logistics"))
            .addLoreLine(Component.literal(""))
            .addLoreLine(Component.literal("§8• Courier: Deliveries"))
            .addLoreLine(Component.literal("§8• Jockey: Pig racing"))
        );
    }
    
    private void setupTipsPage() {
        // Title
        this.setSlot(4, new GuiElementBuilder()
            .setItem(Items.LIGHT)
            .setName(Component.literal("§6§l💡 Tips & Tricks"))
            .addLoreLine(Component.literal("§7Maximize your efficiency"))
        );
        
        // Tips
        this.setSlot(19, new GuiElementBuilder()
            .setItem(Items.GOLDEN_PICKAXE)
            .setName(Component.literal("§e§lGold Tools = Speed"))
            .addLoreLine(Component.literal("§7Gold tools work 3x faster"))
            .addLoreLine(Component.literal(""))
            .addLoreLine(Component.literal("§8Perfect for quick bursts"))
            .addLoreLine(Component.literal("§8but break fast!"))
        );
        
        this.setSlot(21, new GuiElementBuilder()
            .setItem(Items.NETHERITE_PICKAXE)
            .setName(Component.literal("§e§lNetherite = Reliable"))
            .addLoreLine(Component.literal("§72x speed with high durability"))
            .addLoreLine(Component.literal(""))
            .addLoreLine(Component.literal("§8Best for long-term"))
            .addLoreLine(Component.literal("§8operations."))
        );
        
        this.setSlot(23, new GuiElementBuilder()
            .setItem(Items.EXPERIENCE_BOTTLE)
            .setName(Component.literal("§e§lStore Your XP"))
            .addLoreLine(Component.literal("§7Deposit XP for safekeeping"))
            .addLoreLine(Component.literal(""))
            .addLoreLine(Component.literal("§8Never lose XP to"))
            .addLoreLine(Component.literal("§8unexpected deaths!"))
        );
        
        this.setSlot(25, new GuiElementBuilder()
            .setItem(Items.BELL)
            .setName(Component.literal("§e§lCheck Notifications"))
            .addLoreLine(Component.literal("§7Stay informed about events"))
            .addLoreLine(Component.literal(""))
            .addLoreLine(Component.literal("§8Tool breaks, job offers"))
            .addLoreLine(Component.literal("§8and more!"))
        );
        
        this.setSlot(31, new GuiElementBuilder()
            .setItem(Items.EMERALD)
            .setName(Component.literal("§e§lLevel Up Modules"))
            .addLoreLine(Component.literal("§7Higher levels = better output"))
            .addLoreLine(Component.literal(""))
            .addLoreLine(Component.literal("§8Invest coins to upgrade"))
            .addLoreLine(Component.literal("§8each module's efficiency."))
        );
    }
    
    private void setupNavigation() {
        // Previous page
        if (currentPage > 0) {
            this.setSlot(45, new GuiElementBuilder()
                .setItem(Items.ARROW)
                .setName(Component.literal("§e◀ Previous Page"))
                .setCallback((index, type, action) -> {
                    PocketSounds.playPageTurn(player);
                    currentPage--;
                    setupGui();
                })
            );
        }
        
        // Page indicator
        this.setSlot(49, new GuiElementBuilder()
            .setItem(Items.PAPER)
            .setName(Component.literal("§ePage " + (currentPage + 1) + " of " + TOTAL_PAGES))
            .setCount(currentPage + 1)
        );
        
        // Next page
        if (currentPage < TOTAL_PAGES - 1) {
            this.setSlot(53, new GuiElementBuilder()
                .setItem(Items.ARROW)
                .setName(Component.literal("§eNext Page ▶"))
                .setCallback((index, type, action) -> {
                    PocketSounds.playPageTurn(player);
                    currentPage++;
                    setupGui();
                })
            );
        }
    }
}
