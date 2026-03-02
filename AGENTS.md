# AGENTS.md — Harry Potter Mod

> AI agent / contributor reference for the **Harry Potter Mod** (NeoForge 1.21.1).
> Read this before touching any code.

---

## Table of Contents

1. [Project Overview](#project-overview)
2. [Tech Stack](#tech-stack)
3. [Repository Layout](#repository-layout)
4. [Architecture Overview](#architecture-overview)
5. [Core Systems](#core-systems)
   - [Spell System](#spell-system)
   - [Mana System](#mana-system)
   - [Karma System](#karma-system)
   - [Spell Knowledge & Learning](#spell-knowledge--learning)
   - [Wand Items](#wand-items)
   - [Wizard Stats & Dueling](#wizard-stats--dueling)
   - [World Generation — Diagon Alley](#world-generation--diagon-alley)
   - [Villagers & Trades](#villagers--trades)
   - [Dynamic Lighting (LambDynamicLights)](#dynamic-lighting-lambdynamiclights)
   - [Network Packets](#network-packets)
   - [Commands](#commands)
   - [Client GUI](#client-gui)
6. [Data & Resources](#data--resources)
7. [Development Phases](#development-phases)
8. [Adding New Content — Step-by-Step](#adding-new-content--step-by-step)
   - [New Spell](#new-spell)
   - [New Wand Tier](#new-wand-tier)
9. [Code Style Rules](#code-style-rules)
10. [Build & Run](#build--run)
11. [Key Constants & Values](#key-constants--values)
12. [Common Pitfalls](#common-pitfalls)

---

## Project Overview

**Harry Potter Mod** brings a lore-accurate magic system to Minecraft 1.21.1.
The core loop:

1. Player joins → receives a **Basic Wand** and starts with **Lumos** known.
2. Player finds or buys **Spell Books** → right-clicks to learn spells.
3. Player casts spells by right-clicking their wand (mana consumed, cooldown applied).
4. Player progresses through wand tiers (Oak → Phoenix → Dragon/Unicorn → Elder).
5. Unforgivable curses permanently reduce max HP and lower **Karma**.

**Mod ID:** `harrypottermod`
**Version:** `0.0.5.1`
**Authors:** RealYusufIsmail

---

## Tech Stack

| Component | Value |
|-----------|-------|
| Minecraft | 1.21.1 |
| Mod Loader | **NeoForge** 21.1.217 |
| Java | 21 |
| Mappings | Parchment 2024.11.17 |
| Build Tool | Gradle (Kotlin DSL) |
| Optional dep | LambDynamicLights 4.8.7+1.21.1 |

---

## Repository Layout

```
harrypottermod/
├── build.gradle.kts                 # Gradle build config
├── gradle.properties                # Mod metadata & versions
├── settings.gradle.kts
├── CHANGELOG.md
├── TEXTURES_NEEDED.txt              # Artist task-list
│
├── src/
│   ├── main/
│   │   ├── java/io/github/realyusufismail/harrypotter/
│   │   │   ├── HarryPotterMod.java          # @Mod entry point
│   │   │   │
│   │   │   ├── spells/                       # Spell framework
│   │   │   │   ├── Spell.java               # Abstract base
│   │   │   │   ├── SpellType.java           # Category enum
│   │   │   │   ├── SpellRegistry.java       # Central registry
│   │   │   │   └── impl/                    # 19 concrete spells
│   │   │   │
│   │   │   ├── items/
│   │   │   │   ├── WandItem.java
│   │   │   │   ├── SpellBookItem.java
│   │   │   │   ├── ManaPotionItem.java
│   │   │   │   └── WizardsHandbookItem.java
│   │   │   │
│   │   │   ├── capabilities/                # Player data attachments
│   │   │   │   ├── IManaCapability.java
│   │   │   │   ├── ManaCapability.java
│   │   │   │   ├── ManaHelper.java
│   │   │   │   ├── IKarmaCapability.java
│   │   │   │   ├── KarmaCapability.java
│   │   │   │   ├── KarmaHelper.java
│   │   │   │   ├── SpellKnowledge.java
│   │   │   │   ├── SpellKnowledgeCapability.java
│   │   │   │   ├── SpellKnowledgeHelper.java
│   │   │   │   ├── SelectedSpellCapability.java
│   │   │   │   ├── SelectedSpellHelper.java
│   │   │   │   ├── WizardStatsCapability.java
│   │   │   │   └── WizardStatsHelper.java
│   │   │   │
│   │   │   ├── core/init/                   # DeferredRegister wrappers
│   │   │   │   ├── HarryPotterItemsInit.java
│   │   │   │   ├── HarryPotterBlocksInit.java
│   │   │   │   ├── HarryPotterAttachments.java
│   │   │   │   ├── HarryPotterCreativeTabsInit.java
│   │   │   │   ├── HarryPotterEntities.java
│   │   │   │   ├── HarryPotterSounds.java
│   │   │   │   ├── HarryPotterStructures.java
│   │   │   │   ├── HarryPotterStructurePieces.java
│   │   │   │   ├── HarryPotterTrades.java
│   │   │   │   └── HarryPotterVillagers.java
│   │   │   │
│   │   │   ├── events/                      # NeoForge event listeners
│   │   │   │   ├── CommandRegistrationHandler.java
│   │   │   │   ├── ManaRegenHandler.java
│   │   │   │   ├── PlayerCleanupHandler.java
│   │   │   │   ├── PlayerEventHandler.java
│   │   │   │   ├── PlayerJoinHandler.java
│   │   │   │   ├── VillagerInteractionHandler.java
│   │   │   │   └── WandmakerTradesHandler.java
│   │   │   │
│   │   │   ├── commands/                    # Slash commands
│   │   │   │   ├── DiagonAlleyCommand.java
│   │   │   │   ├── DuelCommand.java
│   │   │   │   ├── HandbookCommand.java
│   │   │   │   ├── KarmaCommand.java
│   │   │   │   ├── ManaCommand.java
│   │   │   │   ├── SpellCommand.java
│   │   │   │   └── WizardStatsCommand.java
│   │   │   │
│   │   │   ├── network/
│   │   │   │   ├── PacketHandler.java
│   │   │   │   ├── SelectSpellPacket.java
│   │   │   │   └── SyncSpellKnowledgePacket.java
│   │   │   │
│   │   │   ├── client/
│   │   │   │   ├── EntityRendererRegistry.java
│   │   │   │   ├── gui/ManaHudOverlay.java
│   │   │   │   └── renderer/AvadaKedavraRenderer.java
│   │   │   │
│   │   │   ├── gui/
│   │   │   │   └── SpellSelectorScreen.java
│   │   │   │
│   │   │   ├── entities/
│   │   │   │   └── AvadaKedavraEntity.java
│   │   │   │
│   │   │   ├── blocks/
│   │   │   │   └── ManaCrystalBlock.java
│   │   │   │
│   │   │   ├── worldgen/
│   │   │   │   ├── WandShopStructureBuilder.java
│   │   │   │   └── structures/DiagonAlleyStructure.java
│   │   │   │
│   │   │   ├── villager/
│   │   │   │   └── GrindelwaldTrades.java
│   │   │   │
│   │   │   ├── dialogue/
│   │   │   │   └── DialogueManager.java
│   │   │   │
│   │   │   ├── compat/
│   │   │   │   ├── HarryPotterDynamicLightsInit.java
│   │   │   │   └── WandItemLightSource.java
│   │   │   │
│   │   │   ├── datagen/
│   │   │   │   ├── DataGenerators.java
│   │   │   │   ├── HarryPotterItemModelProvider.java
│   │   │   │   ├── HarryPotterLanguageProvider.java
│   │   │   │   └── HarryPotterRecipeProvider.java
│   │   │   │
│   │   │   └── util/
│   │   │       └── PlayerDataHelper.java
│   │   │
│   │   └── resources/
│   │       ├── assets/harrypottermod/
│   │       │   ├── sounds.json
│   │       │   ├── sounds/          # avad.ogg, lumous.ogg
│   │       │   └── textures/        # item + gui textures
│   │       └── data/harrypottermod/
│   │           └── worldgen/        # Diagon Alley structure JSON
│   │
│   └── generated/resources/         # Output of `./gradlew runData`
│       └── assets/harrypottermod/
│           ├── lang/en_us.json
│           └── models/item/         # Auto-generated item models
```

---

## Architecture Overview

```
Player right-clicks wand
        │
        ▼
  WandItem.use()
        │
        ├── Shift+RMB ──► SpellSelectorScreen (client GUI)
        │                        │
        │               SelectSpellPacket ──► server updates SelectedSpellCapability
        │
        └── RMB ──► check SpellKnowledgeCapability (knows spell?)
                        │
                    check ManaCapability (enough mana?)
                        │
                    check cooldown map
                        │
                    Spell.cast(player, level, hitResult)
                        │
                    apply effects / update WizardStatsCapability
                        │
                    WandItem takes 1 durability damage
```

All **player data** lives in NeoForge `IAttachmentType` attachments, stored per-entity in NBT.
All **spell logic** lives in `spells/impl/`, extending `Spell`.

---

## Core Systems

### Spell System

**Package:** `spells/`

| File | Role |
|------|------|
| `Spell.java` | Abstract base. Subclasses implement `cast()` and `playEffects()`. |
| `SpellType.java` | Enum: `CHARM`, `JINX`, `CURSE`, `TRANSFIGURATION`, `DEFENSIVE`, `HEALING`, `ADVANCED`, `UNFORGIVABLE` |
| `SpellRegistry.java` | Static `Map<String, Spell>` populated at class-init time. |

**All 19 registered spells:**

| Spell | Type | Mana | Cooldown (ticks) |
|-------|------|------|-----------------|
| Lumos | CHARM | 5 | varies |
| Nox | CHARM | 0 | — |
| Accio | CHARM | 10 | — |
| Wingardium Leviosa | CHARM | 12 | 80 |
| Alohomora | CHARM | 5 | 20 |
| Reparo | CHARM | 15 | 80 |
| Aguamenti | CHARM | 8 | 40 |
| Aparecium | CHARM | varies | — |
| Stupefy | JINX | varies | — |
| Expelliarmus | JINX | 15 | 60 |
| Petrificus Totalus | CURSE | 18 | 100 |
| Incendio | JINX | 12 | 60 |
| Obliviate | JINX | 20 | 120 |
| Protego | DEFENSIVE | 20 | 120 |
| Episkey | HEALING | 20 | 120 |
| Reducto | CURSE | 25 | 80 |
| Sectumsempra | CURSE | 30 | 100 |
| Avada Kedavra | UNFORGIVABLE | high | high |

> Exact values are in each spell's constructor — treat the table above as approximate.

**Extending the system:**
Extend `Spell`, implement `cast()` returning `true` on success and `playEffects()` for client-side particles/sound, then register in `SpellRegistry`.

---

### Mana System

**Package:** `capabilities/`

- `IManaCapability` — interface (getMana, setMana, maxMana, addMana, consumeMana, hasMana, regenerate, regenRate).
- `ManaCapability` — concrete NeoForge attachment implementation backed by NBT.
- `ManaHelper` — static helper: `getMana(player)`, `consumeMana(player, amount)`, `addMana(player, amount)`.
- `ManaRegenHandler` — runs every **5 ticks** (`TickEvent.Player`). Rates:
  - Standing: ~3 mana/sec
  - Moving: ~2 mana/sec
  - Sprinting: ~1 mana/sec
- Creative-mode players have unlimited mana (`ManaHelper.consumeMana` always returns `true`).
- Default max mana: **100**.
- Persists across sessions and death (full restore on respawn).

**HUD:** `ManaHudOverlay` renders 10 blue-droplet icons above the hotbar (survival only).
Icons: `mana_full.png`, `mana_half.png`, `mana_empty.png`.

**Mana Potions:**

| Item | Restore |
|------|---------|
| Minor Mana Potion | 25 |
| Mana Potion | 50 |
| Greater Mana Potion | 100 |

---

### Karma System

**Package:** `capabilities/`

- `IKarmaCapability` — range **-100 to +100**.
- Dark-magic spells (Sectumsempra, Avada Kedavra) call `KarmaHelper.addKarma(player, negative)`.
- `getUnforgivableCount()` — incremented each time an unforgivable is cast.
- Each unforgivable use permanently reduces max HP by 1 (half a heart).
- `isDarkWizard()` — karma very negative; `isLightWizard()` — karma very positive.
- Commands: `/karma get`, `/karma set <value>` (op-level).

---

### Spell Knowledge & Learning

**Package:** `capabilities/`

- `SpellKnowledge` — data object: set of known spell IDs + per-spell use counter.
- `SpellKnowledgeCapability` — NeoForge attachment wrapping `SpellKnowledge`.
- `SpellKnowledgeHelper` — static accessors.

**Learning flow:**
1. Player right-clicks a `SpellBookItem`.
2. `SpellBookItem.use()` calls `SpellKnowledgeHelper.learnSpell(player, spellId)`.
3. `SyncSpellKnowledgePacket` sent to client so the GUI updates.

**Spell mastery:** Use a spell 50+ times → marked as mastered (affects `WizardStatsCapability` title).

**Starter spell:** Lumos — granted automatically on first join via `PlayerJoinHandler`.

---

### Wand Items

**Package:** `items/`
**Registration:** `HarryPotterItemsInit`

| Item | Power Multiplier | Durability | Core |
|------|-----------------|------------|------|
| Basic Wand | 0.5× | 100 | Oak |
| Apprentice Wand | 1.5× | 250 | Vine |
| Phoenix Wand | 1.5× | 300 | Phoenix Feather |
| Unicorn Wand | 1.3× | 500 | Unicorn Hair |
| Dragon Wand | 2.0× | 200 | Dragon Heartstring |
| Master Wand | 2.0× | 500 | Elder |
| Elder Wand | 3.0× | 1000 | Thestral Tail Hair |

**WandItem.use() flow:**
- **Shift+RMB** → open `SpellSelectorScreen` (client-side only).
- **RMB** → cast selected spell: check knowledge → check mana → check cooldown → `spell.cast()` → damage wand by 1.
- Tooltip shows core type, power %, current durability, and currently selected spell.

**Lumos toggle:** If selected spell is `lumos` and Lumos is already active, RMB turns it off instead of casting.

**Light source:** Wands emit light level **14** (torch) via LambDynamicLights when held (`WandItemLightSource`).

---

### Wizard Stats & Dueling

**Package:** `capabilities/`, `commands/`

- `WizardStatsCapability` — tracks: spells cast, duels won/lost, magic kills, per-spell use counts.
- Wizard titles (based on total spells cast): Apprentice → Novice → Journeyman → Skilled → Expert → Master → Legendary.
- `/wizardstats` — view stats in chat.

**Dueling (`DuelCommand`):**
- `/duel <player>` — challenge a player.
- `/duel accept` — accept incoming challenge.
- `/duel decline` — decline.
- `/duel forfeit` — surrender active duel.
- Win/loss tracked in `WizardStatsCapability`.

---

### World Generation — Diagon Alley

**Package:** `worldgen/`

- `DiagonAlleyStructure` — NeoForge structure type, generates at Y 60–90 on flat terrain (±8 blocks variation).
- Biome: plains and sunflower plains.
- Spacing: **48 chunks**, separation **16 chunks**, salt `165842396`.
- 8 buildings in an 80×50-block mini-city with 12-block wide alley:
  - Ollivander's Wand Shop (3 stories, dark prismarine)
  - Flourish & Blotts (bookshop)
  - Apothecary (potion shop)
  - Magical Emporium (purple concrete)
  - Wizard Supplies (birch)
  - Cauldron Shop (stone brick)
  - Madam Malkin's Robes (white/cyan)
  - Eeylops Owl Emporium (acacia)
- Cobblestone street with lantern lampposts every 10 blocks.
- `/diagonalley` command — teleports to nearest Diagon Alley within 1600 blocks.

> **You must create a new world** to see Diagon Alley — structures only generate in newly explored chunks.

---

### Villagers & Trades

**Package:** `core/init/`, `villager/`, `events/`

- Custom POI: `wandmaker` (workstation: enchanting table).
- Mr. Ollivander NPC — Wandmaker profession, spawns inside Ollivander's shop (max 1 per 50-block radius).
- Wand trade prices (emeralds): Basic 16, Phoenix 32, Unicorn 28, Dragon 40, Master 50.
- `HarryPotterTrades` — trade definitions.
- `WandmakerTradesHandler` — event-driven trade registration.
- `VillagerInteractionHandler` — custom dialogue trigger.
- `DialogueManager` — manages NPC conversation state.

---

### Dynamic Lighting (LambDynamicLights)

**Package:** `compat/`

- Dependency is **optional** (`compileOnly` / `localRuntime`).
- `HarryPotterDynamicLightsInit` — registers wand items as light sources on mod load.
- `WandItemLightSource` — emits light level 14 when any wand is held.
- All wands are checked lazily (initialized on first `isHoldingWand()` call, not at class load) to avoid class-loading-order crashes.

**Critical:** Do not access wand item registry objects during static initialization of the compat class — items must be fully registered first.

---

### Network Packets

**Package:** `network/`

| Packet | Direction | Purpose |
|--------|-----------|---------|
| `SelectSpellPacket` | Client → Server | Update player's selected spell |
| `SyncSpellKnowledgePacket` | Server → Client | Sync learned spells after book use |

`PacketHandler` registers both via NeoForge's `RegisterPayloadHandlersEvent`.

---

### Commands

All commands registered in `CommandRegistrationHandler` via `RegisterCommandsEvent`.

| Command | Permission | Description |
|---------|-----------|-------------|
| `/mana get` | 0 | View your mana |
| `/mana set <amount>` | 2 | Set mana (op) |
| `/karma get` | 0 | View your karma |
| `/karma set <value>` | 2 | Set karma (op) |
| `/spell list` | 0 | List known spells |
| `/spell learn <id>` | 2 | Force-learn a spell (op) |
| `/wizardstats` | 0 | View progression stats |
| `/duel <player>` | 0 | Challenge to duel |
| `/duel accept/decline/forfeit` | 0 | Manage duel |
| `/diagonalley` | 0 | Teleport to Diagon Alley |
| `/handbook` | 0 | Open the Wizard's Handbook |

---

### Client GUI

**Package:** `gui/`, `client/gui/`

- `SpellSelectorScreen` — full-screen spell picker opened by Shift+RMB on wand.
  - Shows only spells the player knows.
  - Clicking a spell sends `SelectSpellPacket` to server.
- `ManaHudOverlay` — renders 10 mana droplets above hotbar.
  - Only visible in survival/adventure mode.
  - Each droplet = 10 mana (full/half/empty states).

---

## Data & Resources

- **Lang:** `src/generated/resources/assets/harrypottermod/lang/en_us.json` — auto-generated.
- **Item models:** `src/generated/resources/assets/harrypottermod/models/item/` — auto-generated.
- **Recipes:** `src/generated/resources/data/harrypottermod/recipe/` — auto-generated (currently: basic_wand, spell_book_accio, spell_book_stupefy).
- **Sounds:** `src/main/resources/assets/harrypottermod/sounds.json` + `sounds/avad.ogg`, `sounds/lumous.ogg`.
- **Textures:** `src/main/resources/assets/harrypottermod/textures/item/` — wands, spell book, potions, handbook. Missing textures listed in `TEXTURES_NEEDED.txt`.
- **Worldgen JSON:** `src/main/resources/data/harrypottermod/worldgen/structure/diagon_alley.json`.

Run `./gradlew runData` to regenerate all `src/generated/` files after changing data providers.

---

## Development Phases

| Phase | Status | Contents |
|-------|--------|---------|
| 1 | ✅ Complete | Basic wand, spell system, mana, spell books, data gen |
| 2 | ✅ Complete | Spell selector GUI, 17+ spells, mana HUD, duel system, wizard stats, Diagon Alley worldgen |
| 3 | Planned | Hogsmeade, Hogwarts castle worldgen |
| 4 | Planned | Quidditch, boss fights, dimensions, advanced mechanics |

---

## Adding New Content — Step-by-Step

### New Spell

1. **Create** `src/main/java/.../spells/impl/MySpell.java` extending `Spell`.
   - Constructor: pass `name`, `manaCost`, `cooldownTicks`, `SpellType` to `super()`.
   - `cast()`: runs on **server side** only. Return `true` on success.
   - `playEffects()`: runs on **client side** only.

2. **Register** in `SpellRegistry.java`:
   ```java
   public static final Spell MY_SPELL = register(new MySpell());
   ```

3. **Add a Spell Book** in `HarryPotterItemsInit.java`:
   ```java
   public static final DeferredItem<Item> SPELL_BOOK_MY_SPELL = ITEMS.register("spell_book_my_spell",
       () -> new SpellBookItem(new Item.Properties().stacksTo(1), "my_spell", 0xRRGGBB));
   ```

4. **Add translations** in `HarryPotterLanguageProvider.java`:
   ```java
   add("spell.harrypottermod.my_spell", "My Spell");
   add("spell.harrypottermod.my_spell.desc", "Does something magical.");
   add("item.harrypottermod.spell_book_my_spell", "My Spell Book");
   ```

5. **Run data gen:** `./gradlew runData` to generate item model and lang file entries.

6. _(Optional)_ Add recipe in `HarryPotterRecipeProvider.java`.

---

### New Wand Tier

1. **Add item** in `HarryPotterItemsInit.java`:
   ```java
   public static final DeferredItem<Item> MY_WAND = ITEMS.register("my_wand",
       () -> new WandItem(new Item.Properties(), powerMultiplier, durability, "Core Name"));
   ```

2. **Add texture:** `src/main/resources/assets/harrypottermod/textures/item/my_wand.png`.

3. **Run data gen** to generate model and lang entries.

4. _(Optional)_ Add to Wandmaker trades in `HarryPotterTrades`.

5. _(Optional)_ Register as a LambDynamicLights source in `HarryPotterDynamicLightsInit` / `WandItemLightSource`.

---

## Code Style Rules

These rules come directly from `.github/COPILOT_INSTRUCTIONS.md` and must be followed:

- **No Javadoc** (`/** */`) unless explicitly requested.
- **No explanatory comments** in code — keep it clean.
- Use **simple, direct code** without over-documentation.
- Follow existing patterns — use `DeferredRegister` for all registrations.
- Access player capabilities only through `*Helper` classes (`ManaHelper`, `KarmaHelper`, `SpellKnowledgeHelper`), never directly.
- Spell `cast()` logic runs **server-side**; `playEffects()` runs **client-side**. Never mix them.
- Keep spell effects client-side where possible for performance.

---

## Build & Run

```bash
# Make gradlew executable (Linux/Mac)
chmod +x gradlew

# Run game client (development)
./gradlew runClient

# Run dedicated server
./gradlew runServer

# Generate data (lang, models, recipes)
./gradlew runData

# Build distributable JAR
./gradlew build
```

Output JAR: `build/libs/harrypottermod-<version>.jar`

---

## Key Constants & Values

| Constant | Value | Location |
|----------|-------|----------|
| Mod ID | `harrypottermod` | `HarryPotterMod.MODID` |
| Default max mana | 100 | `ManaCapability` |
| Mana regen interval | every 5 ticks | `ManaRegenHandler` |
| Raycast distance | 50 blocks | `WandItem` |
| Wand light level | 14 (torch) | `WandItemLightSource` |
| Karma range | -100 to +100 | `IKarmaCapability` |
| Spell mastery threshold | 50 uses | `WizardStatsCapability` |
| Diagon Alley spacing | 48 chunks | worldgen JSON |
| Diagon Alley separation | 16 chunks | worldgen JSON |

---

## Common Pitfalls

1. **Class-loading order crash** — never access `HarryPotterItemsInit.*` static fields inside a `static {}` block or constructor of a compat class. Use lazy initialization (see `WandItemLightSource`).

2. **Lumos memory leak** — `hasChanged()` in the light source must ONLY report luminance changes, not position changes. LambDynamicLights handles position tracking internally. Do NOT recreate a light source every tick.

3. **Spell targeting** — do entity raycasting inside the spell's `cast()` method (using AABB + `level.getEntitiesOfClass()`). The `HitResult` passed from `WandItem` only hits blocks. Spells that need entity targets must do their own entity check.

4. **Avada Kedavra kills** — use proper magic damage that bypasses armor/resistances, not `entity.kill()`, which can be cancelled by other mods.

5. **Structure generation** — Diagon Alley only appears in **newly generated chunks**. Always test in a fresh world.

6. **Data generation** — always run `./gradlew runData` after changing any `DataProvider` class. Commit the generated files in `src/generated/`.

7. **Creative mode mana** — `ManaHelper.consumeMana()` always returns `true` for creative players. Don't special-case this in individual spells.

8. **Player data persistence** — all capabilities persist automatically via `HarryPotterAttachments` (copy-on-death is configured per attachment). Do not manually copy NBT on respawn unless adding a new attachment.
