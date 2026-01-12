# Diagon Alley Implementation

## Current Status (v0.0.3)

### ✅ Completed: `/diagonalley` Command
A working teleport command that creates Diagon Alley on-demand:

**Usage**: `/diagonalley`
- Teleports player to fixed coordinates (10000, 100, 10000)
- Creates a 15x15 magical platform with checkerboard pattern (purple concrete + blackstone)
- Builds Ollivander's Wand Shop (7x7x5 building)
- Spawns Mr. Ollivander NPC (Wandmaker profession, level 5)
- Shop features: Dark prismarine walls, glowstone lighting, purple carpet floor

**Benefits**:
- Easy to find (just run the command)
- Always available
- Platform persists across sessions
- Safe location far from spawn

---

## 🔮 Future: Natural World Generation (v0.0.4+)

To make Diagon Alley naturally generate like a village, we need:

### 1. Structure Files (NBT)
Create multiple building NBT files:
- `ollivander_wand_shop.nbt` - Wand shop
- `flourish_blotts.nbt` - Book shop
- `apothecary.nbt` - Potions shop  
- `gringotts_entrance.nbt` - Bank entrance
- `diagon_alley_street.nbt` - Cobblestone street sections
- `lamppost.nbt` - Street lights with signs

### 2. Structure JSON Configuration
```json
{
  "type": "minecraft:jigsaw",
  "start_pool": "harrypottermod:diagon_alley/streets",
  "size": 7,
  "max_distance_from_center": 80,
  "biomes": "#minecraft:is_overworld",
  "step": "surface_structures",
  "spawn_overrides": {},
  "terrain_adaptation": "beard_thin",
  "start_height": {
    "absolute": 0
  },
  "project_start_to_heightmap": "WORLD_SURFACE_WG",
  "use_expansion_hack": false
}
```

### 3. Template Pools
Create jigsaw template pools:
- `diagon_alley/streets` - Main street pool
- `diagon_alley/shops` - Shop building pool
- `diagon_alley/decorations` - Signs, lampposts, etc.

### 4. Structure Set
Configure spawn rules:
```json
{
  "structures": [
    {
      "structure": "harrypottermod:diagon_alley",
      "weight": 1
    }
  ],
  "placement": {
    "type": "minecraft:random_spread",
    "spacing": 32,
    "separation": 8,
    "salt": 165745296
  }
}
```

### 5. Biome Tags
Add to plains biomes:
```json
{
  "replace": false,
  "values": [
    "harrypottermod:diagon_alley"
  ]
}
```

### 6. Register Structure Type
```java
public static final DeferredHolder<StructureType<?>, StructureType<DiagonAlleyStructure>> DIAGON_ALLEY_TYPE =
    STRUCTURE_TYPES.register("diagon_alley", 
        () -> explicitStructureTypeTyping(DiagonAlleyStructure.CODEC));
```

---

## Why Command First?

1. **Immediate Functionality**: Players can visit Diagon Alley TODAY
2. **Testing**: Easy to test NPC trades, shop design, etc.
3. **Complexity**: Natural generation requires:
   - Creating 5-10 NBT structure files
   - Complex jigsaw system setup
   - Biome integration
   - Testing worldgen doesn't break other structures
   - Performance testing (structure generation can lag)

4. **Iteration**: Can improve the shop design with command, then export to NBT

---

## Next Steps

### Immediate (Current Session)
- [x] `/diagonalley` command working
- [x] Ollivander NPC spawns
- [x] Basic shop building
- [ ] Test in-game
- [ ] Verify Lumos memory leak is fixed

### Short-term (v0.0.4)
- [ ] Improve shop interior (add shelves, wands on display)
- [ ] Add more shops to Diagon Alley platform
- [ ] Add decorative signs
- [ ] Add Street lighting
- [ ] Export final design to NBT files

### Long-term (v0.1.0+)
- [ ] Implement natural world generation
- [ ] Add Gringotts Bank
- [ ] Add more shops (Flourish & Blotts, etc.)
- [ ] Add custom villager types for each shop
- [ ] Knockturn Alley (dark shops area)

---

## For Now

Use `/diagonalley` to visit the shop!  The platform and shop will be there whenever you return. You can continue to improve the design using the command, and later we can export it to a naturally-generating structure.

