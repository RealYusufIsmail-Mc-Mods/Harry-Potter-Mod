# Changelog

All notable changes to the Harry Potter Mod will be documented in this file.

The format is based on [Keep a Changelog](https://keepachangelog.com/en/1.0.0/),
and this project adheres to [Semantic Versioning](https://semver.org/spec/v2.0.0.html).

## [Unreleased]

### Added
- **Wand System** - 7 different wands with varying stats and durability
  - Basic Wand (50 uses, 5 mana cost)
  - Oak Wand (75 uses, 4 mana cost)
  - Elder Wand (200 uses, 2 mana cost)
  - Birch Wand (60 uses, 4 mana cost)
  - Spruce Wand (70 uses, 4 mana cost)
  - Phoenix Wand (150 uses, 3 mana cost)
  - Dragon Heartstring Wand (100 uses, 3 mana cost)

- **Spell System** - 5 implemented spells
  - Lumos - Creates light using night vision effect
  - Nox - Extinguishes Lumos light
  - Accio - Pulls items/entities toward you
  - Stupefy - Stuns enemies temporarily
  - Avada Kedavra - Unforgivable killing curse (creative only)

- **Spell Selector GUI** - Press 'R' to open spell selection menu
  - Grid layout showing all learned spells
  - Visual spell icons
  - Shows currently selected spell
  - Number indicators for quick selection

- **Mana System** - Complete resource management for spell casting
  - Max mana: 100 points per player
  - Regeneration rates based on activity:
    - Standing still: 0.15 mana/tick (fastest)
    - Walking: 0.1 mana/tick (normal)
    - Sprinting: 0.05 mana/tick (slowest)
  - Bonus regeneration when well-fed
  - `/mana` command to check/restore mana (admin only)

- **Karma System** - Tracks use of unforgivable curses
  - Permanently reduces max health when using Avada Kedavra
  - -0.5 hearts per curse cast
  - Warning messages in chat
  - `/karma` command to check karma status
  - Wand damage: Casting Avada Kedavra reduces wand durability by 50%

- **Mr. Ollivander (Wandmaker Villager)**
  - Custom purple name: "§5Mr. Ollivander §7(Wandmaker)"
  - Spawns in wand shops at level 5 (Master)
  - 5 tiers of trades:
    - Basic wands (5 emeralds)
    - Advanced wands (10-20 emeralds)
    - Spell books (15-30 emeralds)
    - Phoenix wand (50 emeralds + diamonds)
    - Elder wand (100 emeralds + nether star)
  - All trades unlocked from the start
  - Custom dialogue system on interaction

- **Dialogue System** - Interactive NPC conversations
  - First-time meeting: Full introduction about wandlore
  - 7 different random greetings for return visits
  - Lore-accurate Harry Potter dialogue
  - Triggers before opening trading interface

- **Wand Shop Structure** - Generates in plains villages
  - 9x7x9 block building
  - Purple/dark magical theme
  - Checkered purple terracotta and blackstone floor
  - Dark prismarine and purple concrete walls
  - Purple stained glass windows
  - Dark oak door entrance
  - Enchanting table centerpiece
  - Glowstone lighting
  - Bookshelves for decoration
  - Counter with dark oak fences
  - Mr. Ollivander spawns inside
  - Generation rate: ~1 in 25 village houses

- **Dynamic Lighting Integration**
  - LambDynamicLights support for Lumos spell
  - Wand glows when Lumos is active
  - Performance optimized (no light block spam)
  - Automatic cleanup on player disconnect

- **Spell Effects & Particles**
  - Lumos: Minimal golden sparkles (5 particles)
  - Avada Kedavra: Green projectile with trail particles
  - Stupefy: Red stunning effect
  - Custom sound effects for spell casting

- **Commands**
  - `/spell <learn|forget|check> <spell_name>` - Manage known spells
  - `/mana [amount]` - Check or restore mana (admin only)
  - `/karma` - Check karma status
  - `/handbook` - Get the Wizard's Handbook
  - `/locatewandshop` - Find nearest wand shop (5000 block radius)
  - `/generatewandshopnbt` - Generate structure NBT file (debug)

- **Wizard's Handbook** - In-game guide book
  - Information about wands
  - Spell descriptions
  - How to use the mod
  - Obtainable via `/handbook` command or creative menu

- **Creative Tab** - Custom "Harry Potter Mod" tab
  - All wands
  - All spell books
  - Wizard's Handbook
  - Organized for easy access

### Changed
- Lumos spell particles reduced from 124 to 5 for better performance
- Spell selector menu layout improved for better visibility
- Wand durability system rebalanced
- Mr. Ollivander renamed from "Grindelwald" for lore accuracy

### Fixed
- Lumos light cleanup on player disconnect (prevents memory leaks)
- Spell selector showing "No spell" fixed
- Avada Kedavra projectile rendering (no more crashes)
- Wand shop door properly generates (both top and bottom halves)
- Mr. Ollivander spawns at correct level (5 - Master)
- Village structure integration (proper NBT generation)
- Mana overlay rendering (black boxes removed)
- Sound volume increased for spell casting

### Technical
- Added mixin support for structure pool modification
- Implemented custom entity renderer for Avada Kedavra
- Created capability system for mana storage
- Player data persistence for karma tracking
- Event handlers for spell casting, villager interaction
- Structure template pool injection for village generation
- Custom villager profession with unique trades
- LambDynamicLights API integration

### Dependencies
- **Required**: LambDynamicLights 4.8.7+1.21.1
- NeoForge 21.1.217
- Minecraft 1.21.1

### Known Issues
- Wand shops only generate in NEW worlds/chunks (not retroactive)
- Avada Kedavra only obtainable in creative mode currently

---

## Version Template for Future Releases

When releasing a new version, copy this template and fill it in:

```markdown
## [Version Number] - YYYY-MM-DD

### Added
- New feature 1
- New feature 2

### Changed
- Modified feature 1
- Updated feature 2

### Fixed
- Bug fix 1
- Bug fix 2

### Removed
- Deprecated feature 1
```

---

## Guidelines for Updating This Changelog

1. **Keep it updated**: Add changes as you implement them
2. **Use present tense**: "Add feature" not "Added feature" (in Unreleased)
3. **Group by category**: Added, Changed, Deprecated, Removed, Fixed, Security
4. **Be specific**: Include version numbers, names, details
5. **Link issues**: Reference issue numbers if applicable
6. **Date releases**: Use YYYY-MM-DD format
7. **Move from Unreleased**: When releasing, move items to a new version section

## Release Checklist

Before releasing a new version:
- [ ] Update version number in `gradle.properties`
- [ ] Move all "Unreleased" changes to new version section
- [ ] Add release date
- [ ] Test all new features
- [ ] Update README.md if needed
- [ ] Create Git tag for release
- [ ] Upload to CurseForge with changelog
- [ ] Create GitHub release

---

**Happy Modding!** 🪄✨

