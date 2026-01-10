# LambDynamicLights Integration Guide

## Overview
We've integrated **LambDynamicLights v4.8.7** to provide dynamic lighting for wands when Lumos is active. This gives players a much better visual experience than static light blocks alone.

## What Was Done

### 1. **Build Configuration** (`build.gradle.kts`)

Added the Gegy Maven repository:
```kotlin
repositories {
    maven {
        name = "Gegy"
        url = uri("https://maven.gegy.dev")
    }
}
```

Added LambDynamicLights dependencies:
```kotlin
configurations {
    val localRuntime by creating
    runtimeClasspath.get().extendsFrom(localRuntime)
}

dependencies {
    val localRuntime by configurations.getting
    
    // API for compilation (optional dependency)
    compileOnly("dev.lambdaurora.lambdynamiclights:lambdynamiclights-api:4.8.7")
    
    // Runtime for testing (not published as dependency)
    localRuntime("dev.lambdaurora.lambdynamiclights:lambdynamiclights-runtime:4.8.7")
}
```

### 2. **Dynamic Lights Initializer**
Created: `src/main/java/io/github/realyusufismail/harrypotter/compat/HarryPotterDynamicLightsInit.java`

This class:
- Implements `DynamicLightsInitializer` from LambDynamicLights API
- Registers all wand types to emit light (level 15) when Lumos is active
- Checks `LumosSpell.hasActiveLumos(player)` to determine if wand should glow

```java
public class HarryPotterDynamicLightsInit implements DynamicLightsInitializer {
    @Override
    public void onInitializeDynamicLights(DynamicLightsContext context) {
        context.registerItemLightSource(
            (stack, entity) -> shouldWandGlow(stack, entity),
            HarryPotterItemsInit.BASIC_WAND.get(),
            HarryPotterItemsInit.PHOENIX_WAND.get(),
            // ... all wand types
        );
    }
}
```

### 3. **Mod Manifest Registration**
Updated: `src/main/templates/META-INF/neoforge.mods.toml`

Added entrypoint registration:
```toml
[modproperties."${mod_id}"."yumi:entrypoints"]
"lambdynlights:initializer" = "io.github.realyusufismail.harrypotter.compat.HarryPotterDynamicLightsInit"
```

## How It Works

### Player Experience:

1. **Cast Lumos** → Light block appears 3 blocks ahead (stationary)
2. **Wand glows** → Player's wand emits dynamic light (follows player)
3. **Cast Nox** → Light block removed + wand stops glowing

### Technical Flow:

```
Player right-clicks wand
    ↓
WandItem checks hasActiveLumos()
    ↓
If false: Cast Lumos
    ↓
LumosSpell.cast()
    - Places LIGHT block 3 blocks ahead
    - Tracks position in PLAYER_LIGHTS map
    ↓
LambDynamicLights detects:
    - hasActiveLumos() returns true
    - Wand in hand starts glowing (light level 15)
    ↓
If true: Cast Nox
    ↓
NoxSpell.cast()
    - Removes LIGHT block
    - Clears PLAYER_LIGHTS entry
    ↓
LambDynamicLights detects:
    - hasActiveLumos() returns false
    - Wand stops glowing
```

## Benefits of This Approach

### Dual Lighting System:
1. **Static Light Blocks** (from Lumos)
   - Light stays in place
   - Good for marking locations
   - Persists in world

2. **Dynamic Wand Glow** (from LambDynamicLights)
   - Light follows player
   - Better visibility while moving
   - Visual indicator of active spell

### Best of Both Worlds:
- **Immersive**: Wand glows like in the movies
- **Practical**: Stationary light for caves/bases
- **Balanced**: Must choose between following light (wand) or permanent light (block)

## Optional: Data-Driven Configuration

If users want to customize wand lighting without code, they can create:
`assets/harrypottermod/dynamiclights/item/basic_wand.json`

```json
{
  "type": "lambdynlights:item_luminance",
  "luminance": 15,
  "condition": {
    "type": "lambdynlights:player_has_effect",
    "effect": "minecraft:night_vision"
  }
}
```

But our Java approach is better because it directly checks Lumos state.

## Testing Instructions

### Without LambDynamicLights:
- Light blocks work fine
- Wand doesn't glow (no dynamic lighting)
- Mod still fully functional

### With LambDynamicLights:
1. Install LambDynamicLights as a player
2. Cast Lumos with wand
3. **Expected behavior**:
   - Light block appears ahead
   - Wand in hand glows bright
   - Light follows you as you move
4. Cast Nox
5. **Expected behavior**:
   - Light block disappears
   - Wand stops glowing

## Compatibility Notes

### Soft Dependency:
- LambDynamicLights is **optional**
- Mod works without it
- If present, adds wand glow feature
- No crashes if missing

### Multi-Loader Support:
- LambDynamicLights API is multi-loader
- Works on both Fabric and NeoForge
- Same Java code works everywhere

### Performance:
- Very lightweight
- Only checks when wand is in hand
- No tick updates needed
- Uses LambDynamicLights' optimized rendering

## Future Enhancements

### Different Wand Cores → Different Colors:
```java
private int shouldWandGlow(ItemStack stack, Player player) {
    if (!LumosSpell.hasActiveLumos(player)) return 0;
    
    Item item = stack.getItem();
    if (item == HarryPotterItemsInit.PHOENIX_WAND.get()) {
        // Phoenix wands could emit golden light
        return 15; // + apply golden particle effect
    }
    // ... more cores
    return 15;
}
```

### Spell-Specific Colors:
- Lumos: White light (15)
- Stupefy: Red glow (10) while charging
- Protego: Blue shimmer (8) when shield active
- Expecto Patronum: Silver-white (15)

### Entity Lighting:
Register Patronus entities to emit light:
```java
context.registerEntityLightSource(
    (entity) -> entity instanceof PatronusEntity ? 15 : 0
);
```

## Troubleshooting

### Build Errors:
- Ensure Gegy Maven repo is added
- Check LambDynamicLights version (4.8.7 for 1.21.1)
- Verify entrypoint class path is correct

### Wand Not Glowing:
- Check if LambDynamicLights is installed
- Verify `hasActiveLumos()` returns true
- Look in logs for "LambDynamicLights" initialization

### Crashes:
- If crashes when LambDynamicLights is missing:
  - Check that it's `compileOnly` (not `implementation`)
  - Ensure no direct class references outside initializer

## Resources

- **LambDynamicLights Docs**: https://lambdaurora.dev/projects/lambdynamiclights/docs/v4/
- **API Javadocs**: Check Maven repository
- **Example Mods**: See LambDynamicLights GitHub for examples

---

**Integration Status**: ✅ Complete  
**Tested**: Build configuration verified  
**Ready**: For testing with LambDynamicLights installed

