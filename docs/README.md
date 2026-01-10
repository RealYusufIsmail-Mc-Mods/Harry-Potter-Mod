# Documentation Index

## Setup & Configuration
- **[Copilot Instructions](COPILOT_INSTRUCTIONS.md)** - Instructions for GitHub Copilot when working on this mod
- **[Spell Book Texture Setup](SPELL_BOOK_TEXTURE_SETUP.md)** - How spell book textures work (shared texture system)

## Development Guides
- **[Programmatic Effects](PROGRAMMATIC_EFFECTS.md)** - How to add visual effects via Java instead of textures
- **[Texture Guide](TEXTURE_GUIDE.md)** - All required texture files and specifications

## Quick Reference

### Spell Books
All spell books share ONE texture: `spell_book.png`
- Visual differences come from enchantment glint and particle effects
- Colors defined in Java code, not textures

### Wands
Each wand has its own texture:
- `basic_wand.png`, `phoenix_wand.png`, `dragon_wand.png`, etc.
- Different cores (Phoenix, Dragon, Unicorn, Elder)

### Villagers
- **Wandmaker (Ollivander)** - Uses Enchanting Table as workstation
- Sells wands and spell books at different trade levels

### Phase 1 Features
- ✅ Wand system with different cores
- ✅ Lumos/Nox toggle (adaptive lighting)
- ✅ Spell learning system
- ✅ Mana system
- ✅ Villager trading (Ollivander)
- ✅ Basic spells (Lumos, Nox, Accio, Stupefy)

### Phase 2 (Planned)
- Spell selector UI
- More spells
- House system
- Progression system
- Quests

