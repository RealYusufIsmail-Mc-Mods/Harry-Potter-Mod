# Changelog
All notable changes to the Harry Potter Mod will be documented in this file.

The format is based on [Keep a Changelog](https://keepachangelog.com/en/1.0.0/),
and this project adheres to [Semantic Versioning](https://semver.org/spec/v2.0.0.html).

---
## [0.3.0] - Unreleased

### Changed
- The light from wands and spells now comes from a shared library inside the mod. It looks the same, and your light setting is kept and shared with our other mods
- Worlds from 0.2.0 and older are converted when you join them, keeping your mana, spells, karma and stats. A converted world loses them if you go back to an older version
- A server and its players need the same version. On Fabric, a player on 0.2.0 or older is now turned away with a message
- Commands that read player data with `/data` need new paths: it is now under `yusufcore` instead of `harrypottermod`

## [0.2.0] - 31/12/2026

### Added
- Nineteen advancements in a tab of their own, from your first spell to buying in every shop in Diagon Alley. Spells you already know count when you next join
- Diagon Alley has people. Fifteen shops have a shopkeeper behind the counter who sells their goods for emeralds, and restocks up to twice a day
- Witches and wizards in robes and pointed hats come out of the shops and through the arch, walk the street, look in the windows and go in again. They are only there while a player is
- Spells and weapons can't hurt or set alight anyone who works or shops in Diagon Alley

### Changed
- The Wizard's Handbook has tabs down the side, a list on the left and the one you pick on the right. Start here ticks off your next steps, Spells shows which you know, and Places lists every shop with what it sells and its price
- `/handbook <page>` now opens one entry, such as a spell or a shop, and the numbers are not the old ones
- Diagon Alley is rebuilt. It is now a long, crooked street of sixteen shops you can walk into, ten of them with rooms upstairs, with a square, a fountain, market stalls and Gringotts at the far end
- If you have visited the street before, the new one takes its place when the world starts. Mr. Ollivander keeps his trades, and dropped items and what was in chests move to the arch. Anything else built in the old street is removed
- Every shop has its name on a board over its window and a painted sign hanging below it, and Gringotts has its name over the door
- Gringotts and Knockturn Alley are still closed

## [0.1.0] - 31/12/2026

### Added
- Fabric and Forge versions, next to NeoForge
- All seven wands are carved 3D wands, each with its own wood and shape. Light and spells start at the tip of the wand you hold
- The Basic Oak Wand is now the Basic Wand, and The Sensi Wand is now the Master Wand
- Lumos makes real light that follows your wand and that other players see, with a setting for smooth, fast or off
- Stupefy, Expelliarmus, Avada Kedavra and your other casts light up the world around them
- Each spell's light has its own colour, strong in the dark and faint by day. With Sodium, Iris or a similar mod the light has no colour
- Two new spells: Lumos Maxima throws a ball of light, and Lumos Solem sets the undead near you on fire
- Each spell has its own mark, shown on its book and in the spell selector
- Every spell has its own effect, drawn for this mod. Bolts are beams of light, Protego is a dome around you, and everyone nearby sees them
- Learning a spell and drinking a mana potion show a swirl
- While you hold a wand, a small window shows your spell, its mana cost and the keys to use. Turn it off in the spell selector
- The Leaky Cauldron, a pub at the end of a street in about half of all new villages, with Tom the landlord behind the bar. He gives you hints
- One hidden Diagon Alley for the whole world. In the yard of any Leaky Cauldron, use a wand on the brick three up and two across from the bin, and the wall folds open. If you have no wand, Tom opens it for you
- Magic protects the street: nobody can break it, monsters stay out, and Mr. Ollivander can't be hurt
- `/karma get` shows an icon for good, neutral or evil

### Changed
- The mod is now open source, under the Apache License 2.0
- A new logo, drawn from the mod's own Phoenix Wand. The mod list in the game shows it too
- New sounds for Lumos, Nox, Lumos Maxima and Avada Kedavra, made for this mod
- New art for the spell books, mana potions and Wizard's Handbook. Each spell book now looks different, and they no longer have the enchantment glint, which hid the covers
- The spell selector is a parchment page with a mark beside each spell
- Wands no longer glow all the time when LambDynamicLights is installed. The mod has its own light now
- The Elder Wand is no longer for sale. If you own one, you keep it
- The Basic, Apprentice and Master Wands have real wand cores instead of woods
- The shops in Diagon Alley are named after shops from the books
- Wandmakers wear a long green coat and carry a tape measure. Before, they were bright pink because their clothes were missing
- Mr. Ollivander stays in his shop
- A new mana bar: one slim bar above your food with the number beside it. The pale part is what your spell will cost, and the number turns red when you can't afford it
- Diagon Alley no longer appears out in the plains. A street you already have stays where it is
- `/diagonalley` takes you to the hidden street, in old worlds too. The arch there takes you back to where you were
- Your selected spell and starter kit now survive death
- Mana, karma and spells are saved in a new format. Worlds from 0.0.5.1 are converted when you join. Back up your world first: going back to 0.0.5.1 afterwards loses that progress
- Wand power now works. It multiplies the damage, healing and duration of spells, from 50% for the Basic Wand to 300% for the Elder Wand
- Each spell has its own cooldown
- Spell effects follow the Particles setting in Video Settings. Minimal shows only the main shape
- Walls block spells, and Accio only pulls items you could reach
- The Wizard's Handbook opens as a book with chapters, a contents page and a page for each of the 20 spells. It no longer prints to chat, and `/handbook <page>` opens it at that page
- The handbook only describes what the mod does
- Spell names are shown in full, not as ids like `petrificus_totalus`
- Spell descriptions for Lumos, Reparo, Aparecium and Petrificus Totalus now match what the spells do

### Fixed
- Accio, Stupefy, Expelliarmus, Protego and Wingardium Leviosa make their sound
- The killing curse is a green bolt of light instead of a missing texture
- The spell list scrolls, so you can reach every spell you know
- Dedicated servers no longer crash while loading the mod
- Every world can have a Mr. Ollivander. Before, making a second world in one session could leave the street without him
- Duels end when someone dies or leaves, and count as a win and a loss
- `/wizardstats` counts the spells you cast and your magic kills, and shows the kills
- Kills by the fire of Incendio and the bleeding of Sectumsempra count as magic kills too
- Avada Kedavra no longer destroys armour stands and what they wear
- Avada Kedavra on someone holding a Totem of Undying no longer makes their items vanish
- The mana bar, selected spell and known spells on screen match the server, also after dying or changing dimension
- Spell particles only show when the spell works
- Lumos and Avada Kedavra cost their listed mana, not double
- A spell that fails no longer costs mana
- `/spell learn`, `/spell forget` and `/spell clear` now need operator rights
- `/spell clear` really clears your spells
- The wandmaker talks to every player, not only the first one to arrive
- The mod no longer breaks the village tag or replaces the plains village houses
- Villagers can become wandmakers: place an enchanting table near one without a job
- Petrificus Totalus no longer launches its target into the air
- Items lifted by Wingardium Leviosa come back down
- Expelliarmus takes the item in the main hand and leaves a raised shield alone. The item can't be picked up for 2 seconds

## [0.0.5.1] - 02/02/2026

### Fixed

#### 🐛 Spell Targeting Fixes
- **Incendio, Stupefy, Reducto** - Fixed spells not properly targeting entities
  - Spells now prioritize hitting entities over blocks
  - Previously, if an entity (like a sheep) was in front of a block, the spell would hit the block instead
  - Now correctly damages/affects entities when aiming at them

- **Avada Kedavra** - Fixed the killing curse not reliably killing all entity types
  - Changed from `kill()` to proper magic damage that bypasses armor and resistances
  - Now reliably kills any living entity on impact

---
## [0.0.5] - 02/02/2026

### Added

#### 🪄 New Spells (12 Total!)
- **Expelliarmus** (The Disarming Charm)
  - Forces target to drop their held item
  - Applies knockback to the target
  - 15 mana cost, 3 second cooldown

- **Protego** (The Shield Charm)
  - Creates a magical shield around the caster
  - Grants Resistance II, Fire Resistance, and Absorption II for 5 seconds
  - Beautiful dome particle effect
  - 20 mana cost, 6 second cooldown

- **Wingardium Leviosa** (The Levitation Charm)
  - Levitates targeted entities into the air
  - Includes Slow Falling to prevent fall damage
  - "It's LeviOsa, not LevioSA!" - Hermione Granger
  - 12 mana cost, 4 second cooldown

- **Petrificus Totalus** (The Full Body-Bind Curse)
  - Completely immobilizes the target for 8 seconds
  - Applies maximum slowness, mining fatigue, and weakness
  - 18 mana cost, 5 second cooldown

- **Aguamenti** (The Water-Making Spell)
  - Creates water at target location and extinguishes fires
  - 8 mana cost, 2 second cooldown

- **Incendio** (The Fire-Making Spell)
  - Creates fire and sets entities ablaze
  - 12 mana cost, 3 second cooldown

- **Reparo** (The Mending Charm)
  - Repairs damaged items (restores 100 durability)
  - Repairs cracked blocks (stone bricks, deepslate, nether bricks)
  - 15 mana cost, 4 second cooldown

- **Obliviate** (The Memory Charm)
  - Confuses and disorients the target
  - Makes mobs forget about the player
  - 20 mana cost, 6 second cooldown

- **Reducto** (The Reductor Curse)
  - Blasts objects apart with explosive force
  - Can break blocks (respects protection rules)
  - 25 mana cost, 4 second cooldown

- **Sectumsempra** (The Slashing Curse)
  - Snape's signature dark curse
  - Deals heavy damage plus bleeding (Wither effect)
  - Penalizes karma (dark magic)
  - 30 mana cost, 5 second cooldown

- **Episkey** (The Minor Healing Spell)
  - Heals 4 hearts with brief Regeneration effect
  - First healing spell in the mod!
  - 20 mana cost, 6 second cooldown

- **Alohomora** (The Unlocking Charm)
  - Opens iron doors, trapdoors, and fence gates
  - 5 mana cost, 1 second cooldown

#### 📚 New Spell Books
- 12 new spell books for all new spells (each with unique colored glow effect)

#### ⚔️ Wizard Dueling System
- `/duel <player>` - Challenge another player
- `/duel accept` - Accept a duel challenge
- `/duel decline` - Decline a challenge
- `/duel forfeit` - Surrender the current duel
- Win/loss tracking with stats

#### 📊 Wizard Stats System
- Track spells cast, duels won/lost, magic kills
- Earn wizard titles: Apprentice → Novice → Journeyman → Skilled → Expert → Master → Legendary
- Spell mastery tracking (use a spell 50+ times to master it)
- `/wizardstats` command to view your statistics

#### 💧 Mana GUI
- Visual mana bar displayed above the hotbar (survival mode only)
- Blue droplet icons showing current mana level (10 droplets = 100 mana)
- Full, half, and empty droplet states
- Automatically hides in creative/spectator mode

### Changed
- **SpellRegistry reorganized** with 17 total spells in categories:
  - Utility/Charm (8): Lumos, Nox, Accio, Wingardium Leviosa, Alohomora, Reparo, Aguamenti, Aparecium
  - Combat/Jinx (5): Stupefy, Expelliarmus, Petrificus Totalus, Incendio, Obliviate
  - Defensive (1): Protego
  - Healing (1): Episkey
  - Dark Curses (2): Reducto, Sectumsempra
  - Unforgivable (1): Avada Kedavra

### Fixed
- **Fixed critical memory leak with Lumos spell** - Replaced `DynamicLightBehavior` system with proper Item Light Source API
  - Previously, casting Lumos would cause LambDynamicLights spatial lookup to grow infinitely
  - Now uses the correct item-based lighting system which handles movement automatically
  - Wands now emit torch-level light (14) when held

- **Fixed player data not persisting on death/respawn**
  - Mana, karma, spell knowledge, and wizard stats now properly persist
  - Mana restores to full on respawn
  - Lumos automatically deactivates on death

- **Fixed spell books not appearing in creative tab**
  - All 17 spell books now properly appear in the Harry Potter creative tab
  - Organized by category: Utility, Combat, Defensive, Healing, Dark Curses, Unforgivable

### Technical Details
- New WizardStatsCapability and WizardStatsHelper for player progression tracking
- DuelCommand with full challenge/accept/forfeit flow
- Removed problematic WandLightingHandler and WandLumosDynamicLight classes
- Switched to LambDynamicLights' ItemLightSourceManager event-based registration
- All language translations added for new content

---
## [0.0.4] - 14/01/2026

### Added
- **Diagon Alley Natural Worldgen** ✅ Proper Mini-City!
  - **80-block long, 50-block WIDE mini-city** - proper magical shopping district with ample space between buildings
  - **Generates AT GROUND LEVEL** with stone foundations (NO MORE FLOATING IN SKY!)
  - **Terrain adaptation: "bury"** - properly integrates with terrain, foundations go underground
  - **Improved spacing** - Buildings are spread out properly with ~25 blocks of open street between sides
  - **All shops have functional doors** - Dark oak, oak, spruce, warped, birch, iron, and jungle doors
  - **8 unique buildings** with different themes and heights:
    - **Ollivander's Wand Shop** (3 stories) - Dark prismarine, Mr. Ollivander NPC, enchanting table, windows
    - **Flourish & Blotts** - Oak wood bookshop filled with bookshelves
    - **Apothecary** - Spruce wood potion shop with brewing stands and cauldrons
    - **Magical Emporium** - Purple concrete shop with amethyst decorations
    - **Wizard Supplies** - Birch wood general shop with barrels and chests
    - **Cauldron Shop** - Stone brick shop with multiple cauldron types (water, lava)
    - **Madam Malkin's Robes** - White/cyan concrete shop with colored wool displays
    - **Eeylops Owl Emporium** - Acacia wood pet shop with hay bales and iron bar cages
  - **Proper ground-level generation** with stone foundations (no more floating!)
  - **12-block wide alley** for intimate medieval feel
  - Cobblestone street with stone brick and mossy cobblestone accents
  - Oak fence lampposts with lanterns every 10 blocks
  - Stone brick entrance archway
  - Generates in plains and sunflower plains biomes
  - Spacing: 48 chunks, Separation: 16 chunks
- **`/diagonalley` Command** - Teleport directly to naturally generated Diagon Alley mini-city
  - Searches for nearest Diagon Alley structure within 1600 blocks
  - Automatically teleports you there
  - Shows helpful message if not found (reminds you to create NEW world)
  - Available to all players (permission level 0)

### Important Testing Note
**⚠️ YOU MUST CREATE A NEW WORLD TO SEE DIAGON ALLEY!**
- Structures only generate in newly-explored chunks
- Old worlds will NOT have Diagon Alley retroactively added
- Explore plains biomes in your new world to find it
- Or use `/diagonalley locate` (requires OP) to find the nearest one

### Changed
- **`/diagonalley` command** - Now teleports directly to naturally generated mini-city (removed test platform subcommands)
- **Ollivander spawn protection** - Prevents multiple Ollivanders from spawning (checks 50-block radius)
- **Balanced Wandmaker trades** - Wands now cost appropriate emeralds:
  - Basic Wand: 16 emeralds (was 5)
  - Phoenix Wand: 32 emeralds (was 12)
  - Unicorn Wand: 28 emeralds (was 10)
  - Dragon Wand: 40 emeralds (was 15)
  - Master Wand: 50 emeralds (was 25)
  - Rare enchanted books: 64 emeralds (was 20)
- Limited trade restocks (1-3 per wand type instead of 8)
- Updated `/diagonalley` command with subcommands: `teleport` and `locate`
- Removed old broken wand shop structure system
- Structure generation now uses proper Minecraft worldgen system

### Fixed
- **Multiple Ollivanders spawning** - Now checks for existing Ollivander within 100 blocks before spawning
- **Overpowered wand trades** - Balanced to reflect magical rarity (16-50 emeralds)
- **Cramped building spacing** - Buildings now properly spaced with ~25 blocks of open street between left/right sides
- **Narrow street width** - Increased from 12 to **50 blocks** for proper WIDE city street (no longer narrow/cramped)
- **Missing shop doors** - All 8 shops now have functional doors matching their theme
- **Structure generating in mountains/valleys** - Now checks for flat terrain (±8 blocks max variation)
- **Underground generation** - Structure only generates at Y 60-90 on relatively flat ground

### Known Limitations
- **Mr. Ollivander uses default villager texture** - Minecraft doesn't support custom villager skins without resource packs
  - He has a custom name: "§5Mr. Ollivander §7(Wandmaker)" with purple color
  - Uses Wandmaker profession (enchanting table workstation)
  - Has balanced trades for all wand types

### Removed
- Old wand shop structure files (WandShopStructure, WandShopPiece)
- GenerateWandShopNBTCommand (no longer needed)
- Old wand_shop.json biome tag
- **`/locate wandshop` command** (replaced with `/diagonalley locate`)
- **Test platform generation** at (10000, 100, 10000) - `/diagonalley` now finds real structures only

### Technical Details
- Structure Type: `harrypottermod:diagon_alley`
- Structure Piece: `harrypottermod:diagon_alley_piece`
- Generation Step: `surface_structures`
- Biome Tag: `harrypottermod:has_structure/diagon_alley`
- Spacing: 48 chunks, Separation: 16 chunks
- Salt: 165842396

---
## [0.0.3] - 2026-01-12

### Added
- **Performance Monitoring**: Added light source count tracking and memory leak safeguards
- **World Unload Cleanup**: Automatic cleanup of all light sources when world unloads
- **Stale Light Cleanup**: Automatic detection and removal of invalid light sources
- **PlayerCleanupHandler**: New event handler for proper cleanup on player login/logout and world unload
- Automatic mana regeneration tick counter cleanup on player disconnect
- **Lumos State Persistence**: Lumos spell state is now saved to player data (NBT)
  - When you leave the game with Lumos active, it will automatically restore when you rejoin
  - State syncs on login with message: "§e✦ Lumos Restored ✦ §7(from previous session)"
  - Saves to ManaCapability for proper persistence across sessions
- **`/diagonalley` Command**: Teleport to Diagon Alley with Ollivander's Wand Shop
  - Creates a magical platform at coordinates (10000, 100, 10000)
  - Automatically builds Ollivander's shop with purple/blackstone theme
  - Spawns Mr. Ollivander NPC (Wandmaker) inside the shop
  - Platform features checkerboard purple concrete and blackstone pattern
  - Shop includes glowstone lighting and welcoming message

### Changed
- **PERFORMANCE: Optimized Lumos light system** - Uses ConcurrentHashMap for thread safety
- **PERFORMANCE: Optimized wand checking** - Uses lazy-initialized Set for O(1) lookup instead of multiple == checks
- **PERFORMANCE: Optimized mana regeneration** - Runs every 5 ticks instead of every tick (80% CPU reduction)
  - Adjusted mana rates to compensate: 0.5 base, 0.25 standing bonus, 0.5 regen potion bonus
  - Still provides same effective rates: 2 mana/sec normal, 3 mana/sec standing, 1 mana/sec sprinting
- **Thread Safety**: Changed ACTIVE_LUMOS Set to use ConcurrentHashMap.newKeySet() for thread-safe operations
- **Lumos Light Level**: Reduced from 15 to 14 (torch brightness) for more balanced lighting

### Removed
- **Village wand shop integration** (was broken/not working properly)
  - Removed corrupted wand_shop.nbt file
  - Removed VillageAddition event handler
  - Removed StructureTemplatePoolAccessor mixin
  - Removed worldgen structure/template_pool/structure_set files
  - **Replaced with `/diagonalley` command for immediate functionality**
  - **Change of Plans**: Natural worldgen Diagon Alley structure will be properly implemented in **v0.0.4+**
    - Will include multiple buildings (Ollivander's, Flourish & Blotts, Apothecary, etc.)
    - Will use proper jigsaw structure system
    - Will naturally generate in plains biomes like a village
    - Current `/diagonalley` command provides immediate access until then

### Fixed
- **CRITICAL: Fixed class loading order crash on game startup**
  - Error: `NullPointerException: Trying to access unbound value: ResourceKey[minecraft:item / harrypottermod:basic_wand]`
  - Root cause: Wand items were being accessed during LambDynamicLights initialization, before items were registered
  - Solution: Implemented truly lazy initialization - wand cache is only initialized when first accessed in `isHoldingWand()`, not during `initialize()`
  - Added error handling with fallback to empty set if initialization fails
  - This ensures items are fully registered before any access attempts
- **CRITICAL: Fixed Lumos spell memory leak** that caused infinite dynamic light sources to spawn
  - The bug caused LambDynamicLights spatial lookup to continuously resize (1024 → 2048 → 4096 → ... → 8388608)
  - This led to severe lag, freezing, and crashes when casting Lumos while moving, flying, or standing
  - Root cause #1: Bounding box was being recreated every tick even when player hadn't moved blocks
  - Root cause #2: ACTIVE_LUMOS Set was never cleared when players logged out or worlds unloaded
  - Root cause #3: **`hasChanged()` was reporting position changes, causing LambDynamicLights to recreate spatial lookup entries**
  - **This caused persistent memory leak when leaving and rejoining worlds, or even just moving around**
  - Solution: 
    - Only update bounding box when player actually moves to different block
    - **Modified `hasChanged()` to ONLY report luminance changes, not position changes** - this is the KEY fix
    - Position tracking is handled by `lightAtPos()` calculations instead
    - Clear ACTIVE_LUMOS Set on player **login** (PlayerLoggedInEvent) - ensures clean slate
    - Clear ACTIVE_LUMOS Set on player **logout** (PlayerLoggedOutEvent)
    - Clear all Lumos states on world unload (LevelEvent.Unload)
    - Clear all client light sources on world unload
    - Added **circuit breaker** that detects multiple light sources for single player and immediately clears all lights
    - Added PlayerCleanupHandler for proper resource cleanup on login/logout/world unload
    - Added debug logging for light source addition/removal to help diagnose future issues
- Fixed village structure pool modification to work with Java 21 final fields
- Fixed mixin accessor to properly use @Mutable annotation
- Resolved structure generation crashes

### Performance Improvements Summary
- **Lumos lighting**: Prevented memory leak, added max light source limit (100), automatic cleanup
- **Mana regeneration**: 80% CPU reduction by running every 5 ticks instead of every tick
- **Wand detection**: O(1) lookup using lazy-initialized cached Set instead of 7 equality checks
- **Thread safety**: Using ConcurrentHashMap for multi-threaded environments
- **Memory management**: Automatic cleanup on world unload, player logout, and stale light detection

---

## [0.0.2] - 2026-01-11

### Added
- Mr. Ollivander NPC (Wandmaker) who sells wands
- Custom villager profession: Wandmaker
- Wand shop location command: `/locate wandshop` (deprecated in v0.0.3)
- Attempted village structure integration (removed in v0.0.3 - see `/diagonalley` command instead)

### Notes
- Village generation was attempted but not functioning properly
- Replaced with `/diagonalley` command in v0.0.3
- Proper natural worldgen planned for v0.0.4+

---

## Version History

<!-- Template for future releases:

## [X.X.X] - YYYY-MM-DD

### Added
- New features

### Changed
- Changes to existing features

### Deprecated
- Features that will be removed in future versions

### Removed
- Features that were removed

### Fixed
- Bug fixes

### Security
- Security patches

-->

