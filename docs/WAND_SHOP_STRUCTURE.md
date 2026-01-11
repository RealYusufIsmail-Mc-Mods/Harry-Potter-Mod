# Wand Shop Structure Setup Guide

## Overview
The Wand Shop (Gregorovitch's Wand Emporium) is a custom village structure that spawns in the overworld. It contains a Wandmaker villager and enchanting table workstation.

## Structure Files Created

### 1. Java Classes
- `HarryPotterStructures.java` - Structure type registration
- `WandShopStructure.java` - Structure implementation using Jigsaw system

### 2. JSON Configuration Files
- `worldgen/structure/wand_shop.json` - Structure definition
- `worldgen/structure_set/wand_shops.json` - Placement configuration
- `worldgen/template_pool/wand_shop_pool.json` - Template pool
- `tags/worldgen/structure/village.json` - Village tag

## Structure Generation Settings

- **Spacing**: 32 chunks between structures
- **Separation**: 8 chunk minimum distance
- **Biomes**: All overworld biomes
- **Height**: Ground level (WORLD_SURFACE_WG)

## Creating the Structure Template

To create the actual building structure, you need to build it in-game and save it as an NBT file:

### Step 1: Build the Structure In-Game

1. **Recommended Size**: 9x9x7 blocks (length x width x height)
2. **Materials**: 
   - Dark Oak Planks (floor & walls)
   - Spruce Planks (roof)
   - Glass Panes (windows)
   - Oak Fence (counter)
   - Chests (wand storage display)
   - Enchanting Table (Wandmaker workstation - REQUIRED)
   - Bookshelves (decoration)
   - Lanterns (lighting)

### Step 2: Use Structure Blocks

1. Place a **Structure Block** (use command: `/give @s structure_block`)
2. Set mode to **SAVE**
3. Enter structure name: `harrypottermod:wand_shop/gregorovitch_shop`
4. Select the structure area
5. Enable "Show bounding box"
6. Click **SAVE**

### Step 3: Export the Structure

The structure will be saved to:
```
<minecraft>/saves/<world_name>/generated/structures/harrypottermod/wand_shop/gregorovitch_shop.nbt
```

Copy this file to:
```
src/main/resources/data/harrypottermod/structures/wand_shop/gregorovitch_shop.nbt
```

## Building Guidelines

### Ground Floor Layout
```
╔═══════════╗
║ C       C ║  C = Chest (display)
║           ║
║     E     ║  E = Enchanting Table (workstation)
║           ║
║ F F F F F ║  F = Oak Fence (counter)
║           ║
║    [D]    ║  [D] = Door entrance
╚═══════════╝
```

### Required Elements
1. **Enchanting Table** - Must be present for Wandmaker villager
2. **Villager Spawn Point** - Use a spawn egg or summon command placeholder
3. **Proper Lighting** - Lanterns or glowstone
4. **Storage Display** - Chests with wands or magical items
5. **Work Area** - Space around enchanting table

### Decorative Suggestions
- Purple carpet around enchanting table
- Item frames with wands on walls
- Bookshelves (enhances enchanting table authenticity)
- Cauldron with water (atmosphere)
- Brewing stand (magical aesthetics)
- Purple banners (magical theme)

## Structure Spawning

Once the NBT file is in place, the structure will:
- Generate in newly explored chunks
- Spawn every 32 chunks on average
- Adapt to terrain (beard_thin mode)
- Include a Wandmaker villager if properly configured

## Finding Wand Shops In-Game

Players can locate wand shops using:
```
/locate structure harrypottermod:wand_shop
```

## Villager Integration

The shop should automatically spawn with:
- 1 Wandmaker villager
- Enchanting table as POI workstation
- Proper pathfinding space

## Testing

To test structure generation:
1. Build the mod: `./gradlew build`
2. Run the game: `./gradlew runClient`
3. Create a new world
4. Use `/locate structure harrypottermod:wand_shop`
5. Teleport to coordinates
6. Verify structure generation

## Alternative: Simple Structure Generation

If you prefer a simpler approach without structure blocks, you can also:

1. Use vanilla village house as a template
2. Modify the template pool to reference vanilla structures
3. Add custom processor lists for block replacements

## Next Steps

1. ✅ Java structure code created
2. ✅ JSON configuration files created
3. ⏳ Build structure in-game and export NBT
4. ⏳ Place NBT file in resources folder
5. ⏳ Test structure generation
6. ⏳ Fine-tune spawning rates

## Notes

- Structure generation only works in newly generated chunks
- Existing worlds won't have the structure unless regenerated
- The structure uses Jigsaw system for better integration
- Terrain adaptation ensures natural placement

