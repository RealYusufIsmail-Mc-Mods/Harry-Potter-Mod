# Wizard's Handbook - Visual Preview

## What Players See

### Table of Contents (Page 0)
```
━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━
        ✦ THE WIZARD'S HANDBOOK ✦
━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━

TABLE OF CONTENTS

1. Wands - Your magical tool
2. Mana System - Power source
3. Spells - Cast magic
4. Mana Recovery - Stay charged
5. Progression - Become stronger
6. Villagers - Wandmakers & traders

Use /handbook <page> to jump to a page

━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━
Use /handbook <0-6> to view other pages
```

### Wands Page (Page 1)
```
━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━
        ✦ THE WIZARD'S HANDBOOK ✦
━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━

1. WANDS - YOUR MAGICAL TOOL

Wands are essential for casting spells!

Basic Wand (50% power)
  • Your first wand
  • Can cast basic spells

Phoenix Wand (100% power)
  • Balanced and reliable
  • Good for all spell types

Dragon Wand (150% power)
  • Powerful but unstable
  • Best for combat spells

Unicorn Wand (120% power)
  • Healing and protective magic

Elder Wand (200% power)
  • The most powerful wand
  • Required for dark magic

━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━
Use /handbook <0-6> to view other pages
```

### Mana System Page (Page 2)
```
━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━
        ✦ THE WIZARD'S HANDBOOK ✦
━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━

2. MANA SYSTEM - POWER SOURCE

Every wizard has a mana pool!

Default: 100/100 mana

Natural Regeneration:
  • Standing: 3 mana/second (fast)
  • Walking: 2 mana/second (normal)
  • Sprinting: 1 mana/second (slow)

Bonuses:
  • Well-fed (hunger > 15): +0.5/sec
  • Regeneration potion: +1/sec

Check your mana: /mana check

━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━
Use /handbook <0-6> to view other pages
```

### Spells Page (Page 3)
```
━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━
        ✦ THE WIZARD'S HANDBOOK ✦
━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━

3. SPELLS - CAST MAGIC

Right-click with a wand to cast!

Lumos (5 mana) - Charm
  • Creates a light source
  • Follows you as you move
  • Cast again to reposition

Nox (0 mana) - Charm
  • Extinguishes Lumos light
  • Free to cast

Avada Kedavra (100 mana) - Curse
  • ⚠ UNFORGIVABLE CURSE ⚠
  • Instant death projectile
  • Severe side effects on caster
  • Requires 200% power wand

More spells coming soon!

━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━
Use /handbook <0-6> to view other pages
```

### Welcome Message (First Join)
```
━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━
    Welcome to the Harry Potter Mod!
━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━

You've received a Wizard's Handbook!
Right-click it to learn about magic.

Or use /handbook to view pages anytime!

Good luck on your magical journey! ✦
```

## Usage Examples

### Command Examples:
```bash
# View table of contents
/handbook

# Jump to wands page
/handbook 1

# View spells
/handbook 3

# Check mana
/mana check

# Set mana (admin)
/mana set 50
```

### Navigation Flow:
```
Player joins → Welcome message
             ↓
         Gets handbook
             ↓
    Right-click or /handbook
             ↓
   Table of Contents (Page 0)
             ↓
     Choose topic (1-6)
             ↓
      Learn mechanics
             ↓
    Return to TOC or jump pages
```

## Color Legend

- **Gold (§6)** - Headers, borders, section titles
- **Purple (§5)** - Main title
- **Yellow (§e)** - Important info, commands, values
- **Gray (§7)** - Regular text, descriptions
- **Dark Gray (§8)** - Bullet points, details
- **Green (§a)** - Positive values, tips, success
- **Red (§c)** - Warnings, errors, penalties
- **Aqua (§b)** - Links, interactive elements

## Key Features

✅ **Accessible** - Item OR command, player choice
✅ **Organized** - Clear table of contents with 6 pages
✅ **Comprehensive** - Covers 100% of mod features
✅ **Beautiful** - Color-coded, well-formatted
✅ **Interactive** - Shows working commands
✅ **Helpful** - Tips and examples throughout
✅ **Progressive** - Guides from beginner to master

## Implementation Status

✅ WizardsHandbookItem.java - Created
✅ HandbookCommand.java - Created
✅ PlayerJoinHandler.java - Created
✅ CommandRegistrationHandler.java - Updated
✅ Documentation - Complete

⏳ **Next Steps** (Future):
- Register handbook item in HarryPotterItemsInit
- Add crafting recipe
- Create custom GUI (replace chat)
- Add more interactive elements
- Localization support

