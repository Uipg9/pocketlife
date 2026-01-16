# 🎒 Pocket Life

> **A premium Minecraft 1.21.11 Fabric mod with exceptional UI/UX and balanced progression**

Pocket Life provides a sleek, all-in-one dashboard for managing your virtual empire through beautiful themed interfaces with a challenging, balanced economy.

---

## ✨ Features

### 🏠 Central Dashboard
- **Player Head Display** - Your identity at a glance
- **Live Wallet Counter** - Real-time coin display with formatting
- **XP Tank** - Visual XP storage with deposit/withdraw
- **Module Navigation** - Quick access to all 5 production modules
- **Combo System** - Bonus rewards for running multiple operations
- **Lucky Events** - Random bonus drops with visual feedback
- **Notifications** - Toast-style alerts for important events

### 📦 The Five Modules

| Module | Theme | Description |
|--------|-------|-------------|
| ⛏️ **Quarry** | Stone/Copper | Mining operations (Excavator, Landscaper, Prospector, Spelunker) |
| 🌾 **Estate** | Oak Wood/Green | Agriculture (Cultivator, Forester, Shepherd, Apiarist, Baker) |
| ⚔️ **Arena** | Crimson/Nether | Combat (Slayer, Defender, Marksman, Angler, Diver) |
| ⚗️ **Laboratory** | End Stone/Purple | Science (Alchemist, Scribe, Scavenger) |
| 🚀 **Terminal** | Copper/Steampunk | Jobs (Courier, Jockey) |

---

## ⚖️ Balance System

Pocket Life features a **challenging progression system** designed for long-term engagement:

### 🔧 Tool Tier Requirements
Each operation tab requires a minimum tool tier:

| Tab | Required Tier | Example Tools |
|-----|---------------|---------------|
| Tab 1 | 🪵 Wood | Wooden Pickaxe, Wooden Hoe |
| Tab 2 | 🪨 Stone | Stone Pickaxe, Stone Hoe |
| Tab 3 | 🔶 Iron | Iron Pickaxe, Iron Hoe |
| Tab 4 | 💎 Diamond | Diamond Pickaxe, Diamond Hoe |
| Tab 5 | 💠 Netherite | Netherite Pickaxe, Netherite Hoe |

### ⏱️ Production Rates
- **Base Interval**: 20 seconds per production tick
- **Speed Upgrades**: +2% speed per level (max ~63% at level 20)
- **Tool Tier Bonus**: Higher tiers = faster production

### 💰 Economy
- **Starting Coins**: 0 (earn everything!)
- **Upgrade Costs**: Exponential scaling (500 base, 2x per level)
- **Sell Prices**: Balanced per-item values

#### Upgrade Cost Examples:
| Level | Cost |
|-------|------|
| 2 | 500 |
| 5 | 8,000 |
| 10 | 256,000 |
| 15 | 8,192,000 |
| 20 | 262,144,000 |

### 🔋 Durability System
- **Visible Durability Bars**: See tool condition at a glance
- **Tier-Based Durability**:
  - 🪵 Wood: 100 uses
  - 🪨 Stone: 250 uses
  - 🔶 Iron: 500 uses
  - 💎 Diamond: 1,000 uses
  - 💠 Netherite: 2,000 uses
- **Low Durability Warnings**: Yellow at 50%, Red at 20%

### 🎯 Combo System
- **Requires 3+ Active Tabs** to activate
- **Bonus**: +2% coins per active tab
- **Maximum Bonus**: ~30% at 15 active operations

---

## 🎮 Commands

| Command | Alias | Description |
|---------|-------|-------------|
| `/pocket` | `/p` | Opens the main Pocket Dashboard |
| `/pocket help` | `/p help` | Shows help information |
| `/pocket stats` | `/p stats` | Displays your statistics |

---

## 🛠️ Installation

### Requirements
- Minecraft **1.21.11**
- Fabric Loader **0.18.4+**
- Fabric API **0.141.1+1.21.11**
- SGUI **1.12.0+1.21.11**

### Steps
1. Install [Fabric Loader](https://fabricmc.net/use/)
2. Download the latest release from [Releases](https://github.com/YOUR_USERNAME/pocketlife/releases)
3. Place the `.jar` file in your `mods` folder
4. Launch Minecraft with Fabric profile

---

## 🎨 Premium Design Philosophy

Pocket Life was built with **"No Boring Grey Boxes"** as the core design principle:

- **Themed Backgrounds** - Each module has unique colored glass pane patterns
- **Smooth Progress Bars** - Unicode block characters for visual feedback
- **Durability Bars** - Visual tool condition indicators
- **Animated Elements** - Glowing items, status indicators
- **Sound Effects** - Satisfying audio feedback for all interactions
- **Consistent Iconography** - Emoji + Minecraft items for intuitive navigation

---

## 📁 Project Structure

```
pocketlife/
├── src/main/java/com/pocketlife/
│   ├── PocketLife.java           # Main mod initializer
│   ├── commands/
│   │   └── PocketCommand.java    # Command registration
│   ├── data/
│   │   ├── PocketConfig.java     # Configuration settings
│   │   ├── PocketPlayerData.java # Player data model
│   │   ├── PlayerDataManager.java# Data persistence
│   │   └── ToolTier.java         # Tool tier system
│   └── gui/
│       ├── PocketTheme.java      # Colors & styling
│       ├── PocketSounds.java     # Audio feedback
│       ├── PocketElements.java   # Reusable components
│       ├── ModuleTickManager.java# Production system
│       ├── dashboard/
│       │   ├── PocketDashboard.java
│       │   ├── SettingsScreen.java
│       │   ├── HelpScreen.java
│       │   ├── SellScreen.java
│       │   └── XPTankScreen.java
│       └── modules/
│           ├── QuarryScreen.java
│           ├── EstateScreen.java
│           ├── ArenaScreen.java
│           ├── LaboratoryScreen.java
│           └── TerminalScreen.java
└── src/main/resources/
    └── fabric.mod.json
```

---

## 🔧 Configuration

Configuration options can be found in-game through the Settings screen:

- **Sound Effects** - Toggle UI sounds on/off
- **Chat Alerts** - Enable/disable chat notifications
- **Toast Notifications** - Show/hide toast popups

---

## 📊 Data Persistence

Player data is automatically saved using Minecraft's NBT system:
- Saves on player disconnect
- Saves on server shutdown
- Auto-saves every 5 minutes
- Data persists across sessions

---

## 🎵 Sound Design

Pocket Life includes carefully selected sound effects:

- **UI Clicks** - Lever clicks for navigation
- **Success** - Experience orb sounds
- **Errors** - Villager "no" sounds
- **Harvesting** - Crop/block break sounds
- **Combat** - Attack/hit sounds
- **Brewing** - Brewing stand bubbles
- **Deliveries** - Item pickup sounds

---

## 📜 License

MIT License - Feel free to use and modify!

---

## 🤝 Contributing

Contributions are welcome! Please submit issues and pull requests.

---

Made with ❤️ for Minecraft 1.21.11
