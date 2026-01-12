# Lumos Memory Leak - Complete Fix Documentation

## The Problem
The Lumos spell was causing a catastrophic memory leak that would crash the game within seconds of casting the spell. The LambDynamicLights spatial lookup would continuously resize: 1024 → 2048 → 4096 → 8192 → 16384 → 32768 → 65536 → 131072 → 262144 → 524288 → 1048576 → 2097152 → 4194304 → 8388608 entries, consuming all available memory.

## Root Causes (3 Issues)

### Root Cause #1: Bounding Box Recreation Every Tick
**Problem**: The bounding box was being recreated every single tick, even when the player stayed in the same block position.

**Fix**: Only recreate the bounding box when the player actually moves to a different block:
```java
private void updateBoundingBox() {
    BlockPos playerPos = player.blockPosition();
    // Only update if player has moved to a different block position
    if (!playerPos.equals(lastPlayerPos)) {
        lastPlayerPos = playerPos;
        boundingBox = createBoundingBox(playerPos);
        positionChanged = true;
    }
}
```

### Root Cause #2: Stale ACTIVE_LUMOS Set
**Problem**: The static `ACTIVE_LUMOS` Set was never cleared when players logged out or worlds unloaded, causing Lumos to remain "active" across sessions.

**Fix**: Added comprehensive cleanup via `PlayerCleanupHandler`:
- Clear on player login (ensures clean slate)
- Clear on player logout
- Clear all states on world unload (both server and client)

### Root Cause #3: hasChanged() Reporting Position Changes ⭐ **KEY FIX**
**Problem**: The `hasChanged()` method was reporting both luminance AND position changes. Every time the player moved (even slightly), it would return `true`, causing LambDynamicLights to think this was a NEW light source and create a new entry in the spatial lookup.

**This was the PRIMARY cause of the memory leak.**

**Fix**: Modified `hasChanged()` to ONLY report luminance changes:
```java
@Override
public boolean hasChanged() {
    // Only report change if luminance actually changed
    // Do NOT report position changes to avoid triggering spatial lookup resize
    boolean luminanceChanged = (currentLuminance != lastLuminance);
    if (luminanceChanged) {
        lastLuminance = currentLuminance;
    }

    // Always reset position changed flag without reporting it
    if (positionChanged) {
        positionChanged = false;
    }

    // ONLY report luminance changes (turning light on/off)
    // Position updates will be handled by lightAtPos() calculations
    return luminanceChanged;
}
```

## Additional Safeguards

### Circuit Breaker
Added detection for runaway light creation:
```java
// CIRCUIT BREAKER: Detect runaway light creation
if (playerLights.size() > 1) {
    HarryPotterMod.LOGGER.error("CIRCUIT BREAKER: Multiple light sources detected for single player ({}). Clearing all lights to prevent memory leak!", playerLights.size());
    cleanupAllLights();
    return; // Skip this tick to let things stabilize
}
```

### Debug Logging
Added logging to help diagnose future issues:
- Log when light sources are added
- Log when light sources are removed
- Log circuit breaker activation
- Log cleanup operations

## Performance Improvements

In addition to fixing the memory leak, we also optimized:

1. **Mana Regeneration**: Runs every 5 ticks instead of every tick (80% CPU reduction)
2. **Wand Detection**: Uses lazy-initialized Set for O(1) lookup instead of 7 equality checks
3. **Thread Safety**: Using ConcurrentHashMap for multi-threaded environments
4. **Memory Management**: Automatic cleanup on world unload, player logout, and stale light detection

## Testing

To verify the fix:
1. Cast Lumos spell
2. Move around (walk, fly, sprint)
3. Check logs - should NOT see repeated "Resizing spatial lookup" messages
4. Leave world and rejoin
5. Cast Lumos again - should work without memory leak

## Files Changed

- `WandLumosDynamicLight.java` - Fixed hasChanged() and bounding box logic
- `WandLightingHandler.java` - Added circuit breaker, lazy initialization, debug logging
- `LumosSpell.java` - Added clearAllLumos() method, thread-safe Set
- `PlayerCleanupHandler.java` - NEW file for comprehensive cleanup
- `ManaRegenHandler.java` - Optimized to run every 5 ticks

## Lessons Learned

1. **hasChanged() contract is critical**: Returning `true` from `hasChanged()` tells LambDynamicLights that the light source is NEW and needs to be re-indexed. Only return `true` when the light actually changes state (on/off), not when it moves.

2. **Static state needs cleanup**: Any static state (like ACTIVE_LUMOS) must be cleared on player logout and world unload.

3. **Circuit breakers save lives**: Adding detection for runaway resource creation can prevent catastrophic failures.

4. **Lazy initialization prevents class loading order issues**: Don't access registry items in static initializers or initialization methods.

