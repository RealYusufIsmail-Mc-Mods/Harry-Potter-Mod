# LambDynamicLights Integration - POSTPONED

## Status: ⏸️ POSTPONED TO PHASE 2

### Why Postponed?

The LambDynamicLights API has changed significantly between versions, and the correct method signatures are unclear without access to the actual API jar files. The HTML documentation doesn't clearly show the exact overloads available for dynamic (function-based) light sources.

### What We Tried:

1. **Attempted**: `context.registerItemLightSource()` - Method doesn't exist
2. **Attempted**: `context.itemLightSourceManager().onRegisterEvent().register()` - RegisterContext doesn't have the right overloads
3. **Attempted**: `manager.registerItemLightSource()` - Method doesn't exist in deprecated API either

### The Problem:

The documentation shows:
```java
context.register(Items.ALLIUM, 5); // Static light level
```

But we need:
```java
context.register(Items.WAND, (stack, entity) -> dynamicLevel); // Dynamic function
```

And the correct overload isn't documented or isn't available in this version.

### Current Solution:

**Phase 1 works perfectly WITHOUT LambDynamicLights:**
- ✅ Lumos creates LIGHT blocks (real light)
- ✅ Nox removes LIGHT blocks  
- ✅ Light stays in place (good for caves/bases)
- ✅ Wand power system works (50% to 300%)
- ✅ All spell mechanics functional

### Phase 2 Plan:

When implementing Phase 2, we can either:

1. **Wait for better documentation** - Check LambDynamicLights GitHub for examples with dynamic functions
2. **Use JSON files** - Create `assets/harrypottermod/dynamiclights/item/basic_wand.json` with static light level
3. **Add as optional feature** - Make it work with fixed light level (wand always glows level 10)
4. **Use alternative** - Implement our own simple dynamic lighting (just for Lumos effect)

### Alternative: JSON-Based Approach

If we want wands to glow (with fixed brightness), we can create JSON files:

`assets/harrypottermod/dynamiclights/item/basic_wand.json`:
```json
{
  "type": "lambdynlights:item_luminance",
  "luminance": 10
}
```

This would make wands glow at level 10 always (not just when Lumos is active). Not ideal, but better than nothing.

### Files to Clean Up:

1. Remove `HarryPotterDynamicLightsInit.java` (broken)
2. Remove LambDynamicLights from `build.gradle.kts`
3. Remove entrypoint from `neoforge.mods.toml`

### Conclusion:

**Phase 1 is complete and functional without LambDynamicLights.** The mod works great! Dynamic wand lighting can be added in Phase 2 once we have:
- Access to the actual API jar to inspect methods
- Better documentation with dynamic function examples
- Or we implement our own simple solution

---

**Decision**: Ship Phase 1 without LambDynamicLights. Players get real light blocks (which is the main feature), and we can add wand glow as a Phase 2 enhancement.

