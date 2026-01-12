# 🚀 QUICK START: Fix Wand Shop Generation

## Immediate Solution (Test Mr. Ollivander NOW)

**Spawn him manually in your current location:**
```
/summon minecraft:villager ~ ~ ~ {VillagerData:{profession:"harrypottermod:wandmaker",level:5,type:"minecraft:plains"},CustomName:'{"text":"§5Mr. Ollivander §7(Wandmaker)"}',CustomNameVisible:1b,PersistenceRequired:1b}
```

Right-click him to see the dialogue system working!

---

## Permanent Solution (Get Wand Shops in Villages)

### Step 1: Generate NBT File
```
/generatewandshopnbt
```

### Step 2: Copy File
The command tells you where the file is. Copy it to:
```
src/main/resources/data/harrypottermod/structure/village/plains/wand_shop.nbt
```

### Step 3: Rebuild
```bash
./gradlew build
```

### Step 4: Test in New World
Create a new world and find a plains village:
```
/locate structure minecraft:village_plains
```

Wand shops will now generate naturally!

---

## Commands Available

| Command | Description |
|---------|-------------|
| `/locatewandshop` | Find nearest wand shop (5000 block radius) |
| `/generatewandshopnbt` | Generate NBT structure file (one-time setup) |
| `/summon minecraft:villager ...` | Manually spawn Mr. Ollivander |

---

## Why Wand Shops Don't Generate

The wand shop is built **programmatically** (in Java code), but Minecraft's village system needs **NBT structure files**. The `/generatewandshopnbt` command creates this file for you.

**After adding the NBT file and rebuilding, wand shops will generate in ALL new plains villages automatically!**

---

## Current Status

✅ **Working Right Now:**
- Mr. Ollivander dialogue system
- Trading with Wandmaker villagers
- All spells and wands
- Commands to locate/spawn

❌ **Needs Setup:**
- Automatic wand shop generation in villages (requires NBT file)

---

**TL;DR:** Run `/generatewandshopnbt`, copy the file to resources, rebuild, create new world. Done! 🎉

