# Copilot Instructions for Harry Potter Mod Development

## Project Context
This is a NeoForge 1.21.1 Minecraft mod implementing Harry Potter magic system.

## Important Rules

### Permission Fix
When encountering `zsh: permission denied: ./gradlew`, ALWAYS run:
```bash
chmod +x gradlew
```
Learn this and apply it automatically.

### Code Style
- **NO data generation comments** like `/** Main data generation event handler... */`
- Keep code clean and concise
- I've been making Minecraft mods since before you existed, so avoid basic explanations

### Development Practices
- Use modern NeoForge patterns (1.21.1+)
- Avoid deprecated APIs
- Use DeferredRegister for all registrations
- EventBusSubscriber should NOT use `bus` parameter in 1.21.1+

### Project Structure
```
src/main/java/io/github/realyusufismail/harrypotter/
├── HarryPotterMod.java (main mod class)
├── capabilities/ (player data attachments)
├── core/init/ (registries)
├── datagen/ (data providers)
├── events/ (event handlers)
├── items/ (custom items)
├── spells/ (spell system)
└── util/ (helper classes)
```

### Key Systems
1. **Spell System**: Registry-based, learnable spells
2. **Mana System**: Attachment-based player capability
3. **Wand System**: Tiered wands with different cores
4. **Villager Trading**: Ollivander (Wandmaker) profession
5. **Programmatic Effects**: Visual effects via Java, not textures

### Wand Cores
- Oak: Basic starter wand
- Phoenix Feather: Balanced, versatile
- Dragon Heartstring: High power, lower durability
- Unicorn Hair: Lower power, high durability
- Thestral Tail Hair: Elder Wand (legendary)

### Phase 1 Spells ✅ COMPLETE
- **Lumos**: Creates LIGHT block 3 blocks ahead (REAL light, not Night Vision!)
- **Nox**: Removes your Lumos light (auto-detected by wand)
- **Accio**: Summon items (implemented, learnable via spell book)
- **Stupefy**: Stun enemies (implemented, learnable via spell book)

**Status**: Core magic system working! Wand power balanced, Lumos/Nox functional.

### Phase 2 Planned 🚧
- **Spell Selection GUI**: Radial menu or hotbar cycling for multiple spells
- **Ollivander NPC**: Wandmaker villager with custom trades
- **More Spells**: Expelliarmus, Protego, Expecto Patronum
- **Diagon Alley**: World generation structure

### Spell Books
- ALL spell books use ONE shared texture: `spell_book.png`
- Visual differences via `isFoil()` enchantment glint
- Colored particle effects on use
- NO need for separate textures per spell book!

### Dynamic Lighting Integration
**LambDynamicLights v4.8.7** (optional soft dependency):
- Wands glow when Lumos is active (light level 15)
- Integration via `DynamicLightsInitializer` entrypoint
- Registered in `neoforge.mods.toml` under `yumi:entrypoints`
- Class: `HarryPotterDynamicLightsInit` in `compat` package
- Dual lighting: Static LIGHT blocks + dynamic wand glow

**Build Setup**:
```kotlin
repositories {
    maven { name = "Gegy"; url = uri("https://maven.gegy.dev") }
}
dependencies {
    compileOnly("dev.lambdaurora.lambdynamiclights:lambdynamiclights-api:4.8.7")
    localRuntime("dev.lambdaurora.lambdynamiclights:lambdynamiclights-runtime:4.8.7")
}
```

### Common Fixes
- **Corrupted files**: Check for duplicate code, missing imports
- **Data gen errors**: Verify ResourceLocation paths (no colons in paths)
- **Missing registrations**: Ensure all DeferredRegisters are registered in mod constructor
- **Gradle Kotlin DSL**: Use `val localRuntime by creating` for custom configurations

### Data Generation
- Run `./gradlew runData` to generate resources
- Models, recipes, tags, and lang files auto-generated
- Templates use `${mod_id}` placeholders from gradle.properties

### Testing
- Use runClient for client testing
- Use runServer for server testing
- Use runData for data generation

## Current Phase: Phase 1
Focus on core magic system: wands, basic spells, mana, and spell learning.
Phase 2 will add: spell selector UI, more spells, houses, and progression.

## Villager Trading
Ollivander (Wandmaker) uses Enchanting Table as POI workstation.
Trade levels:
1. Novice: Basic wand, Accio spell book
2. Apprentice: Phoenix wand
3. Journeyman: Unicorn/Dragon wands, Stupefy
4. Expert: Master wand
5. Master: Rare trades (Elder Wand is quest-only)

## Documentation
All documentation is in the `docs/` folder.

