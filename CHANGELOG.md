# Changelog
All notable changes to the Harry Potter Mod will be documented in this file.

The format is based on [Keep a Changelog](https://keepachangelog.com/en/1.0.0/),
and this project adheres to [Semantic Versioning](https://semver.org/spec/v2.0.0.html).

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

