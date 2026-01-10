# Copilot Instructions for Harry Potter Mod

## Code Style Preferences

- NO javadoc comments (`/** */`) unless explicitly requested
- NO explanatory comments in code - keep it clean
- Use simple, direct code without over-documentation
- The developer has been making Minecraft mods for years and doesn't need verbose explanations

## NeoForge Version

- Using NeoForge 21.1.217 for Minecraft 1.21.1
- Java 21 toolchain
- Parchment mappings

## Project Structure

```
src/main/java/io/github/realyusufismail/harrypotter/
├── HarryPotterMod.java              # Main mod class
├── spells/                           # Spell system
│   ├── Spell.java                   # Abstract base class
│   ├── SpellType.java               # Spell categories enum
│   ├── SpellRegistry.java           # Spell registration
│   └── impl/                        # Specific spell implementations
├── items/                           # Custom items
│   ├── WandItem.java               # Wand implementation
│   └── SpellBookItem.java          # Spell learning items
├── capabilities/                    # Player data attachments
│   ├── ManaCapability.java         # Mana system
│   └── SpellKnowledgeCapability.java # Spell knowledge tracking
├── core/init/                      # Registration classes
│   ├── HarryPotterItemsInit.java
│   ├── HarryPotterBlocksInit.java
│   ├── HarryPotterAttachments.java
│   └── HarryPotterCreativeTabsInit.java
├── events/                         # Event handlers
│   └── PlayerEventHandler.java
├── datagen/                        # Data generation
│   ├── DataGenerators.java
│   ├── HarryPotterLanguageProvider.java
│   ├── HarryPotterItemModelProvider.java
│   └── HarryPotterRecipeProvider.java
└── util/                          # Helper classes
    └── PlayerDataHelper.java
```

## Development Phases

### Phase 1 (CURRENT - COMPLETE)
- ✅ Basic wand item
- ✅ Spell system (Lumos, Accio, Stupefy)
- ✅ Mana capability system
- ✅ Spell learning mechanic with spell books
- ✅ Data generation setup

### Phase 2 (NEXT)
- Spell selector GUI
- More spells (10-15 total)
- Potion brewing extensions
- 5-10 magical mobs
- House system

### Phase 3
- Small structures (Hogsmeade)
- Hogwarts castle generation
- Diagon Alley

### Phase 4
- Quidditch system
- Boss fights
- Dimensions
- Advanced mechanics

## Key Design Principles

1. **Progression-based**: Players start with Lumos, learn spells via spell books
2. **Mana system**: Regenerates over time, consumed when casting
3. **Cooldowns**: Per-spell cooldowns prevent spam
4. **Modular spells**: Easy to add new spells by extending `Spell` class
5. **Data attachments**: Use NeoForge's attachment system for player data

## Running the Mod

**IMPORTANT: If you get "zsh: permission denied: ./gradlew", always run:**
```bash
chmod +x gradlew
```

- `./gradlew runClient` - Run the game client
- `./gradlew runServer` - Run dedicated server
- `./gradlew runData` - Generate resources (recipes, models, lang files)
- `./gradlew build` - Build the mod JAR

## Adding New Spells

1. Create class in `spells/impl/` extending `Spell`
2. Implement `cast()` and `playEffects()` methods
3. Register in `SpellRegistry.java`
4. Add translations to `HarryPotterLanguageProvider.java`
5. Create spell book item in `HarryPotterItemsInit.java`

## Common Patterns

### DeferredRegister Usage
```java
public static final DeferredItem<Item> MY_ITEM = ITEMS.register("my_item",
    () -> new MyItem(new Item.Properties()));
```

### Player Data Access
```java
IManaCapability mana = PlayerDataHelper.getMana(player);
SpellKnowledgeCapability knowledge = PlayerDataHelper.getSpellKnowledge(player);
```

### Spell Casting
```java
Spell spell = SpellRegistry.getSpell("lumos").orElse(null);
if (spell != null) {
    spell.cast(player, level, hitResult);
}
```

## Notes

- Keep spell effects client-side when possible for performance
- Raycast distance: 50 blocks
- Default mana: 100, regenerates 1 per 10 ticks after 3-second cooldown
- Starter spell: Lumos (always known on first join)
- Wand durability: 100 uses

