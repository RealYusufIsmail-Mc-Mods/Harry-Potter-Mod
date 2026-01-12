even# Wand Shop Village Generation - Implementation Summary

## Problem
The wand shop structure was not generating in villages. The error was:
```
java.lang.IllegalAccessError: Update to non-static final field net.minecraft.world.level.levelgen.structure.pools.StructureTemplatePool.rawTemplates attempted from a different method
```

This occurred because:
1. The `rawTemplates` field in `StructureTemplatePool` is marked as `final`
2. Java 16+ prevents modifying final fields even through reflection
3. The list returned was immutable, causing `UnsupportedOperationException`

## Solution

### 1. Updated Mixin Accessor (`StructureTemplatePoolAccessor.java`)
- Added `@Mutable` annotation to allow modification of final fields
- Exposed both getter and setter for `rawTemplates`
- Correctly mapped to `List<Pair<StructurePoolElement, Integer>>` (the actual type)

```java
@Mixin(StructureTemplatePool.class)
public interface StructureTemplatePoolAccessor {
    @Mutable
    @Accessor("rawTemplates")
    List<Pair<StructurePoolElement, Integer>> getRawTemplates();

    @Mutable
    @Accessor("rawTemplates")
    void setRawTemplates(List<Pair<StructurePoolElement, Integer>> templates);
}
```

### 2. Updated Village Addition Logic (`VillageAddition.java`)
- Uses the mixin accessor to safely modify the structure pool
- Creates a new mutable ArrayList from the existing templates
- Adds the wand shop structure with weight 5
- Sets the modified list back through the mixin accessor

```java
StructureTemplatePoolAccessor poolAccessor = (StructureTemplatePoolAccessor) pool;
List<Pair<StructurePoolElement, Integer>> rawTemplates = new ArrayList<>(poolAccessor.getRawTemplates());
rawTemplates.add(Pair.of(piece, weight));
poolAccessor.setRawTemplates(rawTemplates);
```

## How It Works

1. **Event Listener**: `VillageAddition` listens to `ServerAboutToStartEvent`
2. **Structure Pool Access**: Gets the village/plains/houses template pool from registry
3. **Structure Element Creation**: Creates a `SinglePoolElement` pointing to the wand shop NBT file
4. **Pool Modification**: Uses the mixin to safely modify the final field
5. **Weight System**: Weight of 5 gives a decent chance (roughly 1 in 20-30 village houses)

## File Structure

```
src/main/
├── java/.../events/
│   └── VillageAddition.java          # Event handler for adding structure to pools
├── java/.../mixin/
│   └── StructureTemplatePoolAccessor.java  # Mixin for accessing final fields
└── resources/
    ├── data/harrypottermod/
    │   ├── structure/village/plains/
    │   │   └── wand_shop.nbt         # NBT structure file (9x7x9 building)
    │   └── worldgen/template_pool/village/plains/
    │       └── wand_shop.json        # Template pool definition
    └── harrypottermod.mixins.json    # Mixin configuration
```

## Testing

To test if wand shops are generating:

1. **Create a new world** (structures only generate in newly generated chunks)
2. **Find villages**: Use `/locate structure minecraft:village_plains`
3. **Look for wand shops**: The structure is 9x7x9 with purple/dark prismarine theme
4. **Check logs**: Look for "Successfully added harrypottermod:village/plains/wand_shop to pool"

## Features of the Wand Shop

- **Size**: 9x7x9 blocks
- **Style**: Purple terracotta, dark prismarine, blackstone
- **Interior**: 
  - Enchanting table (center)
  - Lectern (for spell books)
  - Brewing stand (for potions)
  - Chests (for storage)
  - Glowstone lighting
  - Purple carpets and candles
  - Amethyst clusters (decoration)
  - Soul lanterns
- **NPC**: Mr. Ollivander (Wandmaker profession, level 5)
  - Sells basic wands for 5 emeralds
  - Custom purple name tag: "§5Mr. Ollivander §7(Wandmaker)"

## Known Limitations

1. **Generation Rarity**: With weight 5, wand shops are somewhat rare
2. **Plains Only**: Currently only configured for plains villages
3. **New Chunks Only**: Won't retroactively add to existing worlds

## Future Improvements

- Add to other village types (desert, savanna, taiga, snowy)
- Increase weight if too rare
- Add more wandmaker trades
- Add custom dialogue system for Ollivander

