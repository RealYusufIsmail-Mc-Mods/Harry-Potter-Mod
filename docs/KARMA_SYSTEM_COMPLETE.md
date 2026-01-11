# Karma System & Avada Kedavra Implementation - COMPLETE! ✅

## Overview
Implemented a **permanent consequence karma system** where using unforgivable curses like Avada Kedavra **permanently reduces the caster's max health**. Each use removes **half a heart (1 HP) that can NEVER be recovered**.

---

## Karma System

### How It Works

**Karma Range**: -100 (Pure Evil) to +100 (Pure Good)
- Starting karma: 0 (Neutral)
- Dark Wizard: karma ≤ -30
- Light Wizard: karma ≥ +30

### Permanent Consequences

When you use an **unforgivable curse** (like Avada Kedavra):

1. **Immediate Effects:**
   - Karma -25 (severe penalty)
   - Unforgivable counter +1
   - Max health -1 HP (half a heart)

2. **Permanent Health Loss:**
   - Normal max health: 20 HP (10 hearts)
   - After 1 use: 19 HP (9.5 hearts)
   - After 2 uses: 18 HP (9 hearts)
   - After 3 uses: 17 HP (8.5 hearts)
   - **Minimum: 2 HP (1 heart)** - you always keep at least 1 heart

3. **Cannot Be Undone:**
   - No potions can restore it
   - No healing spells can fix it
   - No commands can reverse it (except admin /karma commands)
   - Death doesn't reset it
   - **Your soul is permanently damaged**

---

## Avada Kedavra Spell

### Spell Details
- **Name**: Avada Kedavra ("The Killing Curse")
- **Type**: UNFORGIVABLE
- **Mana Cost**: 50 (very high)
- **Cooldown**: 200 ticks (10 seconds)
- **Effect**: Instantly kills any living target

### How To Cast

1. Have a wand equipped
2. Have at least 50 mana
3. Select "avada_kedavra" spell
4. Aim at a living entity
5. Right-click to cast

### What Happens When You Cast It

**To the Target:**
- ☠️ Instantly killed (death)
- Soul particles and dark smoke effects
- Ominous wither death sound

**To YOU (the caster):**
- 💔 **Permanently lose half a heart** (can NEVER be recovered)
- Karma -25 (pushes you toward dark wizard status)
- Marked as having used an unforgivable curse
- Warning messages about permanent consequences

### Warning Messages

When cast, you see:
```
⚠ AVADA KEDAVRA! ⚠
Your soul is torn! Max health permanently reduced to X hearts.
Unforgivable curses used: X
```

---

## Commands

### `/karma` - Check Your Karma Status

Shows:
- Current karma level
- Alignment (Dark/Light/Neutral)
- Number of unforgivable curses used
- Current max health
- Total health penalty

**Example Output:**
```
━━━━━━━━ Karma Status ━━━━━━━━
Karma: -25 (Dark Wizard)
Unforgivable Curses Used: 1
Max Health: 9.5 ❤
Health Penalty: -1 HP
━━━━━━━━━━━━━━━━━━━━━━━━━━
```

### Admin Commands (Require OP Level 2)

```
/karma get <player>      - Check another player's karma
/karma set <player> <amount>  - Set karma (-100 to 100)
/karma add <player> <amount>  - Add/subtract karma
```

---

## Files Created

### Capability System (3 files)
1. **`IKarmaCapability.java`** - Interface for karma system
2. **`KarmaCapability.java`** - Implementation with NBT serialization
3. **`KarmaHelper.java`** - Helper methods for karma management

### Spell Implementation (1 file)
4. **`AvadaKedavraSpell.java`** - The Killing Curse spell

### Commands (1 file)
5. **`KarmaCommand.java`** - Karma management commands

### Modifications
- `HarryPotterAttachments.java` - Registered karma capability
- `SpellType.java` - Added UNFORGIVABLE type
- `SpellRegistry.java` - Registered Avada Kedavra
- `HarryPotterLanguageProvider.java` - Added translations
- `CommandRegistrationHandler.java` - Registered karma command
- `PlayerEventHandler.java` - Apply health penalty on login

---

## How The System Prevents Abuse

### 1. **Permanent Consequences**
- Health loss cannot be undone
- Forces players to think before casting
- Creates real risk/reward

### 2. **High Costs**
- 50 mana (half your mana pool)
- 10-second cooldown
- Severe karma penalty

### 3. **Visible Consequences**
- Your max health bar shrinks
- Everyone can see you have fewer hearts
- Karma command shows your dark path

### 4. **Persistent Across Sessions**
- Penalty applies on every login
- Stored in player data (NBT)
- Survives death and respawn

---

## Technical Implementation

### Health Penalty Application

```java
// Each unforgivable use = -1 HP (half heart)
float newMaxHealth = 20.0f - penaltyCount;

// Minimum 1 heart (2 HP)
newMaxHealth = Math.max(2.0f, newMaxHealth);

// Apply to player attribute
player.getAttribute(Attributes.MAX_HEALTH).setBaseValue(newMaxHealth);
```

### Karma Tracking

```java
// Stored in player data attachment
- karma: int (-100 to 100)
- unforgivableCount: int (0 to 18 max before 1 heart)
```

### Persistence

- Serialized to NBT automatically
- Applied on login via `PlayerEventHandler`
- Synced across client/server

---

## Future Enforgivable Curses (To Implement)

### 1. **Crucio** (Cruciatus Curse)
- Causes extreme pain
- Damages target over time
- Penalty: -1 HP per use

### 2. **Imperio** (Imperius Curse)
- Mind control
- Makes entity follow you
- Penalty: -1 HP per use

---

## Balancing

### Why Half A Heart Per Use?

- **10 hearts = 10 uses** before reaching 1 heart minimum
- Forces strategy - can't spam unforgivable curses
- Still allows dark wizard playstyle
- Visible consequence (you see fewer hearts)

### Could Use More Balanced By:

1. **Increasing penalty** - 1 full heart per use (only 9 uses max)
2. **Adding cooldown** - Can only use once per day
3. **Requiring dark items** - Need special wand or ingredient
4. **World consequences** - Villages hostile to dark wizards

---

## Testing The System

### Test Scenario 1: First Use
```
1. /give @s harrypottermod:elder_wand
2. /spell learn avada_kedavra
3. Summon a mob: /summon pig
4. Cast Avada Kedavra on the pig
5. Check health: Should have 9.5 hearts
6. /karma - Should show -25 karma, 1 curse used
```

### Test Scenario 2: Multiple Uses
```
1. Cast Avada Kedavra 5 times on different mobs
2. Health should be reduced to 7.5 hearts (15 HP)
3. /karma - Should show very negative karma
4. Relog and verify health penalty persists
```

### Test Scenario 3: Minimum Health
```
1. /karma set @s -100 (set to max dark)
2. Use Avada Kedavra 18 times
3. Health should stop at 1 heart (2 HP minimum)
4. Cannot lose more health from curses
```

---

## Build Status

✅ **BUILD SUCCESSFUL** - Everything compiles correctly!

---

## Summary

You now have a **fully functional karma system** with:

- ✅ Permanent health penalties for dark magic
- ✅ Avada Kedavra (Killing Curse) implemented
- ✅ Cannot be undone or recovered
- ✅ Persists across sessions and death
- ✅ Karma tracking and commands
- ✅ Visual feedback (fewer hearts)
- ✅ Warning messages
- ✅ Dark/Light wizard alignment system

**Using Avada Kedavra will permanently damage your character - use it wisely!** ⚠️☠️

The system creates meaningful consequences for using dark magic, making players think twice before going down the dark path. It's not just cosmetic - your character is permanently weakened, just like in the Harry Potter lore where using unforgivable curses damages the soul! 🧙‍♂️💀

