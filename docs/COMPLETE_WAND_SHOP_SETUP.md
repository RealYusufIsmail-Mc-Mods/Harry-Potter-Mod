# Complete Wand Shop Generation Guide (With Mr. Ollivander Inside)

## 🎯 Goal
Get wand shops to generate in villages with **Mr. Ollivander already inside**.

## ✅ Step-by-Step Instructions

### Step 1: Start the Game
The game now works without crashes! Start Minecraft with your mod.

### Step 2: Create a Test World
Create any world (can be creative mode for easier testing).

### Step 3: Generate the Wand Shop Structure

Run this command:
```
/generatewandshopnbt
```

**What happens:**
- A wand shop builds 10 blocks away from you
- Mr. Ollivander spawns inside automatically
- The structure (building + villager) is saved as an NBT file

You'll see messages like:
```
✓ Wand shop built at [coordinates]
✓ Structure captured with entities (Mr. Ollivander)
✓ Structure saved to: /path/to/world/generated/data/...
```

### Step 4: Find the NBT File

The command tells you where the file is saved. It will be something like:
```
/Users/yusufismail/local-github/harrypottermod/run/generated/data/harrypottermod/structure/village/plains/wand_shop.nbt
```

**Navigate to that folder** and you'll see `wand_shop.nbt`

### Step 5: Copy the NBT File to Your Mod

Copy `wand_shop.nbt` to:
```
src/main/resources/data/harrypottermod/structure/village/plains/wand_shop.nbt
```

**Create the folders if they don't exist:**
```bash
mkdir -p src/main/resources/data/harrypottermod/structure/village/plains
cp run/generated/data/harrypottermod/structure/village/plains/wand_shop.nbt src/main/resources/data/harrypottermod/structure/village/plains/
```

### Step 6: Uncomment Village Generation Code

Open: `src/main/java/io/github/realyusufismail/harrypotter/events/VillageAddition.java`

**Remove the comment markers** (`/*` at the start and `*/` at the end):

**Before:**
```java
@SubscribeEvent
public static void addNewVillageBuilding(ServerAboutToStartEvent event) {
    HarryPotterMod.LOGGER.info("Wand shop village generation is disabled - NBT file required");
    
    /* UNCOMMENT AFTER ADDING NBT FILE:
    Registry<StructureTemplatePool> templatePoolRegistry = ...
    ...
    */
}
```

**After:**
```java
@SubscribeEvent
public static void addNewVillageBuilding(ServerAboutToStartEvent event) {
    Registry<StructureTemplatePool> templatePoolRegistry = 
            event.getServer().registryAccess().registryOrThrow(Registries.TEMPLATE_POOL);
    Registry<StructureProcessorList> processorListRegistry = 
            event.getServer().registryAccess().registryOrThrow(Registries.PROCESSOR_LIST);
    
    // Add to plains village houses
    addBuildingToPool(
            templatePoolRegistry,
            processorListRegistry,
            ResourceLocation.withDefaultNamespace("village/plains/houses"),
            "harrypottermod:village/plains/wand_shop",
            2
    );
    
    HarryPotterMod.LOGGER.info("Added wand shop to village generation pools");
}
```

Also **uncomment the `addBuildingToPool` method** below it (remove `/*` and `*/`).

### Step 7: Rebuild the Mod

```bash
./gradlew clean build
```

### Step 8: Test in a NEW World

**Important:** You MUST create a **brand new world** for this to work. Old worlds won't have wand shops.

1. **Create a new world**
2. **Find a plains village:**
   ```
   /locate structure minecraft:village_plains
   ```
3. **Teleport there:**
   ```
   /tp @s [coordinates from locate command]
   ```
4. **Look around the village** - you should find a wand shop!

## 🏪 What the Wand Shop Looks Like

- **Size:** 7x7 blocks
- **Contains:** 
  - Enchanting table (workstation)
  - Bookshelves
  - **Mr. Ollivander (Wandmaker villager)** with purple name tag
- **Spawn rate:** About 1 in 25-30 village houses

## ✅ How to Verify It Works

### Check the Logs
When starting the server, you should see:
```
[Server thread/INFO] [harrypottermod]: Added wand shop to village generation pools
```

### In-Game Test
1. Create new world
2. Find plains village
3. Look for a small shop building
4. Mr. Ollivander should be inside with custom name: **"§5Mr. Ollivander §7(Wandmaker)"**
5. Right-click him to see dialogue!

## 🐛 Troubleshooting

### "Structure file not found" error
- Make sure `wand_shop.nbt` is in the correct location
- Path should be: `src/main/resources/data/harrypottermod/structure/village/plains/wand_shop.nbt`
- Rebuild after adding the file

### No wand shops generating
- Did you create a **new world**? Old worlds won't have them
- Check logs for "Added wand shop to village generation pools"
- Make sure you uncommented the code in `VillageAddition.java`

### Mr. Ollivander not inside
- Delete the old NBT file and regenerate it
- Make sure the villager spawned when you ran `/generatewandshopnbt`
- The structure template should have captured the entity

### Still crashing
- If you uncommented the code but forgot the NBT file, it will crash
- Solution: Either add the NBT file OR re-comment the code

## 📊 Expected Results

After following all steps:

✅ Game starts without crashes
✅ New plains villages have wand shops (1 in ~25 houses)
✅ Each wand shop has Mr. Ollivander inside
✅ Mr. Ollivander has custom dialogue
✅ Mr. Ollivander sells all wands and spells
✅ Fully automatic - no manual spawning needed!

## 🎮 Quick Test Command

If you want to verify before doing all the setup:

```
/summon minecraft:villager ~ ~ ~ {VillagerData:{profession:"harrypottermod:wandmaker",level:5,type:"minecraft:plains"},CustomName:'{"text":"§5Mr. Ollivander §7(Wandmaker)"}',CustomNameVisible:1b,PersistenceRequired:1b}
```

This spawns him manually so you can test dialogue and trading immediately!

---

**Remember:** The NBT file captures **everything** - blocks AND entities. So Mr. Ollivander will be included automatically when wand shops generate!

