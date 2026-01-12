# Locate Wand Shop Command ✨

## Overview

A custom command to easily find Mr. Ollivander's Wand Shop in your world! No more wandering through villages hoping to find one.

## Usage

```
/locatewandshop
```

**Permissions Required:** Operator level 2 (cheats enabled)

## Features

### 🔍 Smart Search
- Searches within **5000 blocks** of your current position
- Finds wand shops by detecting **Mr. Ollivander** (Wandmaker villagers)
- Shows the **closest** wand shop if multiple exist

### 📍 Detailed Information
When a wand shop is found, you'll see:
- ✅ **Exact coordinates** [X, Y, Z]
- ✅ **Distance** in blocks from your position
- ✅ **Clickable teleport button** - Just click to go there!

### Example Output

```
✨ Found Mr. Ollivander's Wand Shop! ✨
Location: [1234, 64, 5678]
Distance: 487 blocks
[Click to Teleport]
```

## How It Works

1. **Run the command**: `/locatewandshop`
2. **Wait for search**: The mod scans a 5000-block radius
3. **Get results**: See the nearest wand shop location
4. **Teleport**: Click the message to teleport instantly!

## If No Shop Found

If no wand shop is found within 5000 blocks, you'll see:
```
❌ No wand shops found within 5000 blocks.
Try exploring more villages or use: /locate structure minecraft:village_plains
```

### Alternative Methods:

1. **Generate new villages**:
   ```
   /locate structure minecraft:village_plains
   ```
   Then visit multiple villages until you find one with a wand shop.

2. **Explore naturally**: Wand shops generate in plains villages with a reasonable spawn rate.

3. **Create a new world**: Sometimes starting fresh ensures wand shops generate nearby.

## Technical Details

- **Search Method**: Finds Wandmaker profession villagers (Mr. Ollivander)
- **Search Radius**: 5,000 blocks (10,000 block diameter)
- **Performance**: Fast search using entity queries
- **Multiplayer Safe**: Works on dedicated servers with proper permissions

## Tips

- **Enable Cheats**: You need operator permissions (level 2) to use this command
- **Creative Mode**: Easiest way to quickly find and visit wand shops
- **Exploration Mode**: Use this to find shops, then walk/fly there for the adventure
- **Multiplayer**: Only ops can use this command to prevent abuse

## Related Commands

- `/mana` - Check your mana level
- `/spell` - Learn or check spells
- `/karma` - Check your karma status
- `/handbook` - Get the Wizard's Handbook

---

**Pro Tip:** After finding your first wand shop, you can:
1. Set your spawn nearby with a bed
2. Mark it on your map
3. Remember the coordinates for future visits

Happy wand shopping! 🪄

