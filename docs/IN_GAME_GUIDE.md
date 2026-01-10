# In-Game Guide System

## Overview
A comprehensive in-game guide system to help players learn and master the Harry Potter Mod without leaving the game.

## Features

### 📖 **Wizard's Handbook Item**
A physical item players can carry and reference anytime.

**Features:**
- Right-click to view guide
- Beautiful formatted pages
- Covers all mod mechanics
- Given to new players automatically

**Item Properties:**
- Rarity: Uncommon (green)
- Stack size: 1
- Obtainable: Given on first join, or craftable

### 💬 **`/handbook` Command**
Quick access to guide pages without needing the item.

**Usage:**
```
/handbook          - Table of contents
/handbook 1        - Wands page
/handbook 2        - Mana system page
/handbook 3        - Spells page
/handbook 4        - Mana recovery page
/handbook 5        - Progression page
/handbook 6        - Villagers page
```

**Features:**
- Works from anywhere
- No item needed
- Color-coded sections
- Easy navigation

## Guide Contents

### **Page 0: Table of Contents**
Overview of all available pages with quick navigation.

### **Page 1: Wands - Your Magical Tool**
Covers all wand types:
- Basic Wand (50% power) - Starter wand
- Phoenix Wand (100% power) - Balanced
- Dragon Wand (150% power) - Combat-focused
- Unicorn Wand (120% power) - Healing
- Elder Wand (200% power) - Most powerful

### **Page 2: Mana System - Power Source**
Explains mana mechanics:
- Default 100/100 mana
- Natural regeneration rates
  - Standing: 3 mana/second
  - Walking: 2 mana/second
  - Sprinting: 1 mana/second
- Bonuses from food and potions
- How to check mana (`/mana check`)

### **Page 3: Spells - Cast Magic**
Lists available spells:
- **Lumos** (5 mana) - Creates light
- **Nox** (0 mana) - Extinguishes light
- **Avada Kedavra** (100 mana) - Unforgivable curse
  - Warning about side effects
  - Power requirements

### **Page 4: Mana Recovery - Stay Charged**
Methods to recover mana:
- Natural regeneration (passive)
- Mana Potions (3 tiers)
  - Minor: +25 mana
  - Standard: +50 mana
  - Greater: +100 mana (full)
- Mana Crystal Block
  - 10 mana per use
  - 5 charges
  - Recharges over time

### **Page 5: Progression - Become Stronger**
Progression path from beginner to master:
- **Early Game**: Basic wand, learn simple spells
- **Mid Game**: Better wands, mana potions
- **Late Game**: Dragon/Elder wands, advanced spells
- **End Game**: Mastery of all systems

### **Page 6: Villagers - Wandmakers & Traders**
Wandmaker villager profession:
- Job site: Wand Crafting Table
- Trades by level:
  - Novice: Basic Wands, Spell Books
  - Apprentice: Minor Mana Potions
  - Journeyman: Phoenix Wands
  - Expert: Dragon/Unicorn Wands
  - Master: Elder Wand, Rare Items

## Implementation Details

### Files Created:
1. **`WizardsHandbookItem.java`** - Physical handbook item
2. **`HandbookCommand.java`** - `/handbook` command
3. **`PlayerJoinHandler.java`** - Gives handbook on first join
4. **`CommandRegistrationHandler.java`** - Updated to register handbook command

### Visual Design:
```
§6§l━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━
§5§l        ✦ THE WIZARD'S HANDBOOK ✦
§6§l━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━

§e§lPAGE TITLE
§7Description text...

§6Section Header:
  §8• Bullet point 1
  §8• Bullet point 2

§7Tip: Helpful advice!

§6§l━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━
```

### Color Coding:
- **§6 Gold** - Headers and borders
- **§5 Purple** - Title
- **§e Yellow** - Section titles, important values
- **§7 Gray** - Regular text
- **§8 Dark Gray** - Bullet points, details
- **§a Green** - Positive values, tips
- **§c Red** - Warnings, negative values
- **§b Aqua** - Links, interactive elements

## Player Experience

### First Join:
1. Player joins server
2. Welcome message appears
3. Handbook item added to inventory
4. Tooltip tells them to right-click or use `/handbook`

### Learning Flow:
```
Start → Table of Contents → Choose Topic → Learn Mechanics → Return to TOC
                                ↓
                         Use /handbook <page> for quick access
```

### Accessibility:
- **Item-based**: Carry handbook, view anytime
- **Command-based**: No item needed, instant access
- **Searchable**: Jump directly to relevant page
- **Comprehensive**: Covers 100% of mod features

## Future Enhancements

### Planned Features:
1. **Custom GUI** - Replace chat with actual book interface
2. **Search Function** - `/handbook search <term>`
3. **Update Notifications** - Alert when new content added
4. **Achievement Integration** - Mark pages as "read"
5. **Interactive Links** - Click to execute commands
6. **Localization** - Multi-language support
7. **Pictures/Diagrams** - Visual guides for complex mechanics
8. **Recipe Integration** - Show crafting recipes in handbook
9. **Video Links** - QR codes to tutorial videos
10. **Community Tips** - Player-submitted advice

### Advanced Features:
- **Dynamic Content** - Update based on player progress
- **Personalized Hints** - Context-aware suggestions
- **Quest Integration** - Guided tutorials
- **Achievement Checklist** - Track completion
- **Bookmark System** - Save favorite pages

## Benefits

### For New Players:
✅ Learn at their own pace
✅ No need to leave game
✅ Always accessible
✅ Clear, organized information

### For Experienced Players:
✅ Quick reference tool
✅ Refresh on mechanics
✅ Share with friends
✅ Check exact values/numbers

### For Server Admins:
✅ Reduce support questions
✅ Standardized information
✅ Easy to update
✅ Professional presentation

## Testing Commands

```bash
# View table of contents
/handbook

# View wands page
/handbook 1

# View spells page
/handbook 3

# Check current mana
/mana check

# Test full guide flow
/handbook 0  # Start
/handbook 1  # Learn about wands
/handbook 2  # Learn about mana
/handbook 3  # Learn spells
/handbook 4  # Learn recovery
```

## Notes

- Handbook uses chat messages (simple implementation)
- Future versions will have custom GUI
- All content is color-coded and formatted
- Navigation is intuitive and fast
- Content is kept concise but comprehensive
- Updates are easy (just edit text)

The guide system ensures players can **fully understand and enjoy** the mod without external documentation!

