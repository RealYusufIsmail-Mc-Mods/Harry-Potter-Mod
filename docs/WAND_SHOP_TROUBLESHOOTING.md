# Wand Shop Not Generating - Troubleshooting Guide

## 🔍 Quick Checks

### 1. Check if the NBT file exists:
```bash
ls -la src/main/resources/data/harrypottermod/structure/village/plains/wand_shop.nbt
```
**Expected:** File should exist and be ~3KB

### 2. Check the logs when starting a world:
Look for this line in the server logs:
```
[Server thread/INFO] [harrypottermod]: Added wand shop to village generation pools
```
or
```
[Server thread/INFO] [harrypottermod]: Successfully added harrypottermod:village/plains/wand_shop to pool minecraft:village/plains/houses with weight 2
```

### 3. Are you testing in a NEW world?
**CRITICAL:** Wand shops ONLY generate in newly created worlds or newly explored chunks!
- Old worlds/chunks already have village generation locked
- You MUST create a brand new world after building the mod

## 🎯 Step-by-Step Testing

### Step 1: Verify Build
```bash
./gradlew clean build
```
Wait for "BUILD SUCCESSFUL"

### Step 2: Start the Game
Launch Minecraft with the mod

### Step 3: Create NEW World
**IMPORTANT:** Create a completely new world (not an existing one)
- World type: Default
- Seed: Leave blank or use a test seed

### Step 4: Find Villages
Use this command to find multiple villages:
```
/locate structure minecraft:village_plains
```

Test at least 3-5 villages because:
- Weight = 2 means ~1 in 25-30 houses
- Small villages might not have one
- RNG can be unlucky

### Step 5: Check Each Village
Look for a building with:
- Purple/dark colored blocks
- Purple stained glass windows
- Different from standard village buildings
- Dark oak door at front

## 🐛 Common Issues & Solutions

### Issue 1: "No wand shops in any village"

**Causes:**
- Testing in an old world
- Build didn't complete successfully
- Logs don't show the "Added wand shop" message

**Solution:**
1. Delete the world
2. Clean build: `./gradlew clean build`
3. Create BRAND NEW world
4. Check logs for success message
5. Test 5+ villages

### Issue 2: "Game crashes on world load"

**Cause:** Reflection code failing

**Solution:**
Check crash log for:
- `IllegalAccessError`
- `UnsupportedOperationException`
- Structure-related errors

If you see these, the VillageAddition.java may need adjustment.

### Issue 3: "Logs say 'Pool list is immutable'"

**This is OK!** The code has a fallback for this. Check if the next log says:
```
Successfully added harrypottermod:village/plains/wand_shop via reflection
```

If yes, it's working. If no, there's a reflection error.

### Issue 4: "Can't find the NBT file"

**Error:** `FileNotFoundException` or structure not loading

**Fix:**
1. Verify file location:
   ```
   src/main/resources/data/harrypottermod/structure/village/plains/wand_shop.nbt
   ```
2. Check file isn't corrupted:
   ```bash
   file src/main/resources/data/harrypottermod/structure/village/plains/wand_shop.nbt
   ```
   Should say: "gzip compressed data"
3. Regenerate if needed:
   ```
   /generatewandshopnbt
   ```

## 🧪 Testing Commands

### Test 1: Check if structure is registered
In-game, try:
```
/locate structure harrypottermod:wand_shop
```
**Expected:** Either finds one or says "Could not find that structure nearby"

### Test 2: Manually place structure (debug)
This won't work normally, but the command existing means the structure is registered.

### Test 3: Spawn Mr. Ollivander manually
To test trading while debugging structure generation:
```
/summon minecraft:villager ~ ~ ~ {VillagerData:{profession:"harrypottermod:wandmaker",level:5,type:"minecraft:plains"},CustomName:'{"text":"§5Mr. Ollivander §7(Wandmaker)"}',CustomNameVisible:1b,PersistenceRequired:1b}
```

## 📊 Generation Statistics

- **Weight:** 2
- **Approximate rate:** 1 wand shop per 25-30 village houses
- **Village size affects chance:**
  - Tiny village (5 houses): Low chance (~16%)
  - Small village (10 houses): Decent chance (~29%)
  - Medium village (15 houses): Good chance (~40%)
  - Large village (20 houses): High chance (~49%)

**Recommendation:** Test in larger villages for better odds!

## 🔧 Advanced Debugging

### Enable Debug Logging
Add this to your log config to see more details:
```
logger.harrypottermod.level=debug
```

### Check Structure Registration
Look for these logs on startup:
```
Registering structure type: wand_shop
Registering structure piece: wand_shop_piece
```

### Verify Template Pool
Check that this file exists:
```
src/main/resources/data/harrypottermod/worldgen/template_pool/village/plains/wand_shop.json
```

## ✅ Success Indicators

You'll know it's working when:
1. ✅ Logs show "Added wand shop to village generation pools"
2. ✅ New worlds generate with occasional wand shops
3. ✅ Wand shops have Mr. Ollivander inside
4. ✅ Door works, dialogue triggers, trading functions

## 🆘 Still Not Working?

### Last Resort: Increase Weight
Edit `VillageAddition.java` line ~41:
```java
2 // Change this to 10 or 20 for testing
```

This makes wand shops MUCH more common (almost every 2-3 houses).
- Weight 10 = Very common
- Weight 20 = Extremely common

**Remember to change it back after confirming it works!**

### Alternative: Generate Manually
If all else fails, you can place the structure using commands:
```
/place structure harrypottermod:wand_shop
```

Or continue using the spawn command for Mr. Ollivander.

## 📝 Checklist

Before asking for help, verify:
- [ ] NBT file exists in correct location
- [ ] Clean build completed successfully  
- [ ] Testing in a BRAND NEW world
- [ ] Checked at least 5 different villages
- [ ] Logs show "Added wand shop" message
- [ ] No crash errors in console
- [ ] Using latest build of the mod

---

**Remember:** The most common issue is testing in an old world! Always create a new world after building! 🌍

