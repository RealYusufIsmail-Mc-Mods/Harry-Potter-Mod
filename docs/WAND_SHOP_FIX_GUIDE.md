# Wand Shop Generation Fix - Complete Guide

## 🔴 Problem Identified

Wand shops are **NOT generating in villages** because:
1. The wand shop is built **programmatically** (via `WandShopPiece.java`)
2. There's **NO NBT structure file** for Minecraft to load
3. The structure is **NOT injected** into village generation pools

## ✅ Solution Implemented

I've added TWO methods to find/generate wand shops:

### Method 1: Generate NBT Structure File (ONE-TIME SETUP)

**Step 1: Use the command to generate the structure**
```
/generatewandshopnbt
```

This will:
- Build a wand shop near you
- Save it as an NBT file
- Tell you where the file is saved

**Step 2: Copy the NBT file**
The command will output something like:
```
✓ Structure saved to: /path/to/world/generated/data/harrypottermod/structure/village/plains/wand_shop.nbt
Copy this file to: src/main/resources/data/harrypottermod/structure/village/plains/wand_shop.nbt
```

Copy the file to your mod's resources folder.

**Step 3: Rebuild and restart**
After copying the NBT file:
```bash
./gradlew build
```

Then restart Minecraft. **New villages** will now have wand shops!

### Method 2: Locate Existing Wand Shops

If Mr. Ollivander was manually placed somewhere:
```
/locatewandshop
```

This searches 5000 blocks for any Wandmaker villagers.

## 📁 Files Created/Modified

### New Files:
1. **`VillageAddition.java`** - Injects wand shop into village pools
2. **`StructureTemplatePoolAccessor.java`** - Mixin to access private fields
3. **`GenerateWandShopNBTCommand.java`** - Command to generate NBT
4. **`harrypottermod.mixins.json`** - Mixin configuration

### Modified Files:
1. **`neoforge.mods.toml`** - Added mixin config reference
2. **`CommandRegistrationHandler.java`** - Registered new commands

## 🎮 How to Use (Full Workflow)

### For Development/Testing:

1. **Start the game**
2. **Create a test world**
3. **Run the command:**
   ```
   /generatewandshopnbt
   ```
4. **Copy the generated NBT file** to `src/main/resources/data/harrypottermod/structure/village/plains/wand_shop.nbt`
5. **Stop the game**
6. **Rebuild the mod:**
   ```bash
   ./gradlew build
   ```
7. **Create a NEW world**
8. **Find a plains village:**
   ```
   /locate structure minecraft:village_plains
   ```
9. **Wand shops should now generate!**

### For Players:

Players using your mod will see wand shops generate naturally in plains villages (about 1 in 25 houses).

## 🔍 Troubleshooting

### "No wand shops found"
- Wand shops only generate in **NEW chunks/villages**
- Old worlds won't have them unless you explore new areas
- Use `/generatewandshopnbt` and follow the setup steps

### "Structure file not found"
- You need to generate the NBT file first
- Make sure it's in the correct location: `src/main/resources/data/harrypottermod/structure/village/plains/wand_shop.nbt`
- Rebuild the mod after adding the file

### "Mixin errors"
- Make sure `harrypottermod.mixins.json` is in `src/main/resources/`
- Check that `neoforge.mods.toml` has the mixins config
- Clean and rebuild: `./gradlew clean build`

## 🎯 Alternative: Manual Placement

If you just want to test Mr. Ollivander's dialogue:

1. **Spawn a villager:**
   ```
   /summon minecraft:villager ~ ~ ~ {VillagerData:{profession:"harrypottermod:wandmaker",level:1,type:"minecraft:plains"}}
   ```

2. **Set custom name** (optional):
   ```
   /data merge entity @e[type=villager,limit=1,sort=nearest] {CustomName:'{"text":"Mr. Ollivander","color":"dark_purple"}',CustomNameVisible:1b}
   ```

3. **Right-click to see dialogue!**

## 📊 Generation Stats

- **Weight**: 2 (compared to regular houses)
- **Rarity**: ~1 in 25 village houses
- **Size**: 7x7 blocks (small shop)
- **Contains**: Mr. Ollivander (Wandmaker villager) + Enchanting Table

## 🚀 Quick Fix for Your Current Situation

Since you're in a village with no wand shop:

**Option A: Find/Create a new village**
```
/locate structure minecraft:village_plains
```
Keep teleporting to new villages until setup is complete.

**Option B: Spawn Mr. Ollivander manually**
```
/summon minecraft:villager ~ ~ ~ {VillagerData:{profession:"harrypottermod:wandmaker",level:5,type:"minecraft:plains"},CustomName:'{"text":"§5Mr. Ollivander §7(Wandmaker)"}',CustomNameVisible:1b,Invulnerable:1b,PersistenceRequired:1b}
```

Then right-click him to test the dialogue and trading!

## ✨ Summary

The core issue is that **programmatic structures need NBT files** to integrate with Minecraft's village generation. The `/generatewandshopnbt` command creates this file for you. Once you have the NBT file in your resources and rebuild, wand shops will generate naturally in all new plains villages.

---

**Next Steps:**
1. Run `/generatewandshopnbt` in-game
2. Copy the NBT file to resources
3. Rebuild the mod
4. Create new world and test!

