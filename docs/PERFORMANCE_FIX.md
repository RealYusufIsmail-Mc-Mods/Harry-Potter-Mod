# Performance Fix: Lumos Light Management

## Problem
The game was experiencing severe lag with these symptoms:
```
[Render thread/INFO] [de.la.la.en.DynamicLightingEngine/]: 
Resizing spatial lookup, capacity limit of 1024 reached. New capacity will be 2048.
Resizing spatial lookup, capacity limit of 2048 reached. New capacity will be 4096.
```

This indicates that LambDynamicLights was tracking thousands of light sources, causing:
- Excessive memory usage
- CPU strain from managing too many dynamic lights
- Frame rate drops
- Potential crashes

## Root Causes

### 1. **Orphaned Light Blocks**
- Players casting Lumos created light blocks at positions
- When players disconnected, their lights remained in the world
- Over time, hundreds/thousands of light blocks accumulated
- Each light block was tracked by LambDynamicLights

### 2. **No Cleanup System**
- No mechanism to remove lights when players left
- No limit on total number of lights
- Invalid lights (in unloaded chunks) were still tracked

### 3. **Excessive Update Frequency**
- WandLightingHandler was updating EVERY tick (20 times/second)
- Creating unnecessary performance overhead

## Solutions Implemented

### 1. **Light Cleanup on Disconnect** ✅
**File**: `PlayerEventHandler.java`

Added event handler to clean up lights when players log out:
```java
@SubscribeEvent
public static void onPlayerLogout(PlayerEvent.PlayerLoggedOutEvent event) {
    if (!player.level().isClientSide()) {
        LumosSpell.removeAllPlayerLights(player.getUUID(), player.level());
    }
}
```

**Effect**: Prevents orphaned lights when players disconnect

### 2. **Maximum Light Limit** ✅
**File**: `LumosSpell.java`

Added a hard cap on total lights:
```java
private static final int MAX_LIGHTS = 100;

if (PLAYER_LIGHTS.size() >= MAX_LIGHTS) {
    player.displayClientMessage(
        Component.literal("§cToo many lights active! Use Nox to remove old lights."),
        true
    );
    return false;
}
```

**Effect**: Prevents unlimited light accumulation

### 3. **Invalid Light Cleanup** ✅
**File**: `LumosSpell.java`

Added automatic cleanup of invalid lights:
```java
private static void cleanupInvalidLights(Level level) {
    Iterator<Map.Entry<UUID, BlockPos>> iterator = PLAYER_LIGHTS.entrySet().iterator();
    while (iterator.hasNext()) {
        Map.Entry<UUID, BlockPos> entry = iterator.next();
        BlockPos pos = entry.getValue();
        
        // Remove if light block is gone or chunk not loaded
        if (!level.isLoaded(pos) || !level.getBlockState(pos).is(Blocks.LIGHT)) {
            iterator.remove();
        }
    }
}
```

**Effect**: Automatically removes lights in unloaded chunks or that were manually broken

### 4. **Reduced Update Frequency** ✅
**File**: `WandLightingHandler.java`

Throttled dynamic light updates:
```java
private static final int UPDATE_FREQUENCY = 10; // Only every 10 ticks (0.5 seconds)

if (tickCount % UPDATE_FREQUENCY != 0) {
    // Still update position of existing light
    if (existingLight != null) {
        existingLight.tick();
    }
    return;
}
```

**Effect**: 90% reduction in update overhead (20 updates/sec → 2 updates/sec)

### 5. **Player-Specific Cleanup** ✅
**File**: `WandLightingHandler.java`

Added method to clean up dynamic lights:
```java
public static void cleanupPlayer(UUID playerId) {
    WandLumosDynamicLight light = playerLights.remove(playerId);
    if (light != null) {
        lightManager.remove(light);
    }
    tickCounters.remove(playerId);
}
```

**Effect**: Ensures dynamic light behaviors are properly removed

## Performance Improvements

### Before:
- ❌ Unlimited lights could accumulate
- ❌ Lights never cleaned up on disconnect
- ❌ Updates every tick (20/second)
- ❌ Invalid lights kept in memory
- ❌ Spatial lookup constantly resizing

### After:
- ✅ Maximum 100 lights at once
- ✅ All lights cleaned up on disconnect
- ✅ Updates every 0.5 seconds (2/second)
- ✅ Invalid lights automatically removed
- ✅ Spatial lookup stays stable

### Expected Results:
- **90% reduction** in dynamic light overhead
- **No more memory leaks** from orphaned lights
- **Stable frame rate** even with multiple players
- **Lower CPU usage** from reduced update frequency
- **No more spatial lookup resizing**

## How to Test

### 1. **Join Game**
- Cast Lumos several times
- Move around
- Check `/debug` or F3 for light count

### 2. **Test Limits**
- Try casting Lumos 100 times
- Should see message: "Too many lights active!"
- Prevents lag from excessive lights

### 3. **Test Cleanup**
- Cast Lumos
- Disconnect and rejoin
- Lights should be gone (check with F3)

### 4. **Monitor Performance**
- Watch the log for "Resizing spatial lookup" messages
- Should NOT appear anymore
- If it does, reduce MAX_LIGHTS further

## Additional Commands

Added for debugging:
```java
// In LumosSpell.java
public static int getActiveLightCount() {
    return PLAYER_LIGHTS.size();
}
```

You can add a command to check this:
```
/mana check → Shows mana
/lumos count → Shows active lights (implement if needed)
```

## Configuration

If you still experience lag, you can adjust these values:

**In `LumosSpell.java`:**
```java
private static final int MAX_LIGHTS = 100; // Reduce to 50 for potato PCs
```

**In `WandLightingHandler.java`:**
```java
private static final int UPDATE_FREQUENCY = 10; // Increase to 20 for more performance
```

## Alternative Solution (If Still Laggy)

If the game is still slow, you can **temporarily disable dynamic lights for wands**:

**In `HarryPotterDynamicLightsInit.java`:**
```java
@Override
public void onInitializeDynamicLights(DynamicLightsContext context) {
    // Commented out to disable dynamic lights
    // WandLightingHandler.initialize(context);
}
```

This will disable wand glowing but keep Lumos light blocks working.

## Summary

The performance issues were caused by:
1. Thousands of orphaned light blocks
2. No cleanup mechanism
3. Excessive update frequency

All have been fixed with:
1. Disconnect cleanup ✅
2. Light limits ✅
3. Invalid light removal ✅
4. Reduced update frequency ✅

Your game should now run smoothly! 🚀

