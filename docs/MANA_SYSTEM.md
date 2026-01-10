# Mana System Implementation

## Overview
A complete mana system has been added to the Harry Potter Mod. Players now have mana that regenerates over time and is consumed when casting spells. Multiple ways to recover mana provide strategic depth and balance.

## Mana Recovery Methods

### 1. 🌟 Natural Regeneration (Passive)
**The main way to recover mana** - regenerates automatically every tick.

#### Dynamic Regen Rates:
- **Standing Still**: 0.15 mana/tick (3/second) - ⚡ FASTEST
  - Encourages meditation/resting between spell battles
  - 20 seconds to fully recharge from empty

- **Walking/Moving**: 0.1 mana/tick (2/second) - ⚙️ NORMAL
  - Default rate for general gameplay
  - 50 seconds to fully recharge from empty

- **Sprinting/Fighting**: 0.05 mana/tick (1/second) - 🐌 SLOWEST
  - Penalty for intense activity
  - 100 seconds to fully recharge from empty

#### Bonuses & Penalties:
- **Regeneration Potion Effect**: +0.1 mana/tick bonus
- **Well-Fed (Hunger > 15)**: +0.05 mana/tick bonus
- **Stacked Bonuses**: Standing + Well-Fed + Regen Potion = 0.3 mana/tick (6/second!)

### 2. 🧪 Mana Potions (Instant Restoration)
Consumable items that instantly restore mana.

#### Three Tiers:
- **Minor Mana Potion**: +25 mana (Uncommon)
  - Quick emergency restore
  - Stackable to 16

- **Mana Potion**: +50 mana (Rare)
  - Standard mana restore
  - Stackable to 16

- **Greater Mana Potion**: +100 mana / Full Restore (Epic)
  - Complete refill
  - Stackable to 16

#### Advantages:
- ✅ Instant - no waiting
- ✅ Works while moving/fighting
- ✅ Stackable for long adventures

#### Disadvantages:
- ❌ Consumable - need to craft/find more
- ❌ Inventory space required
- ❌ Can't use if mana already full

### 3. 💎 Mana Crystal Block (Permanent Structure)
A magical crystal block that restores mana when right-clicked.

#### Features:
- **Restores**: 10 mana per use
- **Charges**: 5 uses before depleting
- **Recharge Time**: 1 charge every 30 seconds (600 ticks)
- **Visual**: Glows brighter with more charges
- **Particles**: Sparkles when fully charged

#### Strategic Uses:
- ✅ Place in your base for unlimited mana
- ✅ No consumables needed
- ✅ Can be shared with other players
- ✅ Beautiful decoration that glows

#### Limitations:
- ❌ Can't be moved once placed
- ❌ Limited charges (need to wait for recharge)
- ❌ Only works at the crystal location

### 4. 🍖 Food & Status Effects (Indirect Boost)
Other game mechanics that boost mana regeneration.

#### Food System:
- **High Hunger (>15)**: +0.05 mana/tick bonus
- **Encourages**: Eating regularly
- **Synergy**: Works with other bonuses

#### Potion Effects:
- **Regeneration Potion**: +0.1 mana/tick bonus
- **Duration**: Based on potion tier
- **Synergy**: Stack with standing still bonus

## Strategic Depth

### Combat Scenarios:
```
📍 Quick Fight: Use mana potions mid-combat
📍 Boss Battle: Place mana crystal nearby for sustained combat
📍 Exploration: Rely on natural regen while walking
📍 Dungeon: Combine potions + crystal + food for maximum uptime
```

### Progression System:
```
Early Game → Natural regen + food
Mid Game → Craft mana potions
Late Game → Build mana crystal networks
End Game → Stack all bonuses for 6+ mana/second
```

### Playstyle Options:
- **Aggressive Caster**: Carry lots of potions, use powerful spells
- **Efficient Mage**: Stand still between casts, use low-cost spells
- **Base Builder**: Create mana crystal rooms, never run out at home
- **Balanced**: Mix of all methods based on situation

## Components

### 1. Core Capability System
- **`IManaCapability`** - Interface defining mana operations
- **`ManaCapability`** - Implementation with NBT serialization
  - Default: 100 max mana
  - Regeneration: 0.1 mana/tick (2 mana/second)
  - Persists across sessions via NBT

### 2. Data Attachments
- **`HarryPotterAttachments`** - Registers mana data attachment
  - Uses NeoForge's attachment system (replacement for capabilities)
  - Automatically serializes to NBT
  - Attached to all players

### 3. Helper Class
- **`ManaHelper`** - Convenient static methods for mana operations
  - `getMana(player)` - Get current mana
  - `setMana(player, amount)` - Set mana
  - `consumeMana(player, amount)` - Use mana for spells
  - `hasMana(player, amount)` - Check if enough mana
  - `addMana(player, amount)` - Restore mana
  - `getManaPercentage(player)` - Get mana as 0.0-1.0 for UI
  - `regenerateMana(player)` - Called every tick for regen

### 4. Event Handlers
- **`ManaRegenHandler`** - Automatically regenerates mana every tick
  - Runs server-side only
  - Regenerates 0.1 mana/tick (2/second)

### 5. Commands
- **`ManaCommand`** - Admin commands for testing
  - `/mana check` - Check your current mana
  - `/mana set <amount>` - Set mana (admin only)
  - `/mana add <amount>` - Add mana (admin only)

### 6. Spell Integration
- **`LumosSpell`** - Updated to use mana system
  - Costs 5 mana to cast
  - Shows error message if not enough mana
  - Consumes mana on successful cast

## How It Works

### Mana Flow
```
1. Player spawns → 100/100 mana (full)
2. Every tick → Regenerates 0.1 mana
3. Cast spell → Checks if enough mana
4. Spell succeeds → Consumes mana cost
5. Mana < max → Continues regenerating
```

### Usage in Spells
```java
// In any Spell.cast() method:
if (!ManaHelper.hasMana(player, getManaCost())) {
    player.displayClientMessage(
        Component.literal("§cNot enough mana!"),
        true
    );
    return false;
}

ManaHelper.consumeMana(player, getManaCost());
// Cast spell...
```

## Configuration

### Mana Stats (Modifiable)
- **Max Mana**: 100 (can be increased via progression)
- **Regen Rate**: 0.1/tick = 2/second = 120/minute
- **Starting Mana**: 100 (full)

### Spell Costs
- **Lumos**: 5 mana (25% for full light)
- **Avada Kedavra**: 100 mana (full bar - very expensive!)
- Other spells can define their own costs

## Future Enhancements

### Planned Features
1. **Mana Bar UI** - Visual overlay showing mana
2. **More Mana Items** - Additional restoration methods:
   - Enchanted Chocolate Frogs (+5 mana, common)
   - Felix Felicis (temporary double regen rate)
   - Mana-infused foods (restore hunger + mana)
3. **Skill Tree** - Increase max mana through progression
4. **Wand Efficiency** - Better wands reduce mana cost
5. **Spell Mastery** - Reduce cost as you use spells more
6. **Mana Multiplier** - Artifacts that boost max mana
7. **Mana Drain** - Negative status effects from dark magic
8. **Mana Channeling** - Hold spell to continuously drain mana for stronger effect
9. **Meditation System** - Special sitting action for 2x regen rate
10. **Ley Lines** - Specific world locations with boosted regen

### Crafting Recipes (TODO)
```
Mana Potion (Minor):
- 1 Glowstone Dust
- 1 Glass Bottle
- 1 Lapis Lazuli

Mana Potion (Standard):
- 1 Minor Mana Potion
- 1 Ender Pearl
- 1 Blaze Powder

Mana Potion (Greater):
- 1 Standard Mana Potion
- 1 Nether Star
- 1 Dragon's Breath

Mana Crystal Block:
- 4 Amethyst Shards
- 4 Glowstone Dust
- 1 Diamond
```

### Testing
Use these commands to test:
```
/mana check               # See current mana
/mana set 50              # Set to 50 mana
/mana add 25              # Add 25 mana
```

Cast Lumos repeatedly to see mana consumption and regeneration!

## Technical Notes
- Mana data is attached to players using NeoForge's attachment system
- Data persists across sessions via NBT serialization
- Regeneration happens server-side to prevent desync
- All operations are thread-safe
- Mana is clamped between 0 and maxMana automatically

