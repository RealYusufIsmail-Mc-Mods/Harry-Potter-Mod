---
name: spell-content
description: Add or change a spell in the Harry Potter mod, with its spell book, text, recipe or trade, and test. Use for "add Crucio", "make Stupefy stronger", or any change under spells/.
---

# Spells

Use it together with the shared `mod-kit:mod-content` skill. Paths are under `common/src/main/java/io/github/realyusufismail/harrypotter/`, except the data providers, which are in `neoforge`.

## Add a spell

1. **Class.** `spells/impl/<Name>Spell.java` extends `Spell` and calls `super("<id>", manaCost, cooldownTicks, SpellType.X)`. Copy the closest one: `StupefySpell` for a target, `ProtegoSpell` for the caster, `ReparoSpell` for a block or item, `AvadaKedavraSpell` for a projectile.
   - `cast` runs on the server. Return `false` when nothing happened.
   - When it works, call `SpellBroadcast.cast` once. For an aimed spell, pass where it ended and what it hit.
   - Check line of sight with `player.hasLineOfSight(target)`. The existing spells don't, which is a known bug.
   - Before breaking or placing a block, check `level.mayInteract(player, pos)`.
   - Dark spells change karma through `KarmaHelper`.
2. **Register it** in `spells/SpellRegistry.java`, in the matching group.
   - Unless `castLight()` is `NONE`, give it its own colour in `light/SpellLights.colourOf`. A GameTest fails without one.
3. **Look.** Add the spell to `spells/SpellLook.java` and give it a case in `client/effect/SpellEffects.java`. A GameTest fails without a `SpellLook`. Use our own particles, never `ParticleTypes`. See `docs/items.md`.
4. **Book.** Add `SPELL_BOOK_<NAME>` in `core/init/HarryPotterItemsInit.java` with its glow colour, then add it to `core/init/HarryPotterCreativeTabsInit.java`.
5. **Art.** In `tools/items/item_data.py`, add a mark to `MARKS`, its colour to `INKS` and a book to `BOOKS`. Run `python3 tools/items/generate.py`, look at `build/items/preview.png`, then run its tests. See `docs/items.md`.
6. **Data.** Add the book to `HarryPotterItemModelProvider`. In `HarryPotterLanguageProvider`, add the book's name, `spell.harrypottermod.<id>`, `.desc` and `.cast`, and a short `handbook.harrypottermod.about.<id>` for the handbook. It must fit three lines, and a GameTest fails without it.
7. **Make it obtainable** with a recipe, a trade or loot. 13 books were once creative only because this step was missed. `mod-audit` lists any that still are.
8. Run `mod-gradle :neoforge:runData` and read the diff.
9. **Test** what it does to a target, what happens with no target, and the mana it costs. Put the check in `gametest/GameTestChecks` and call it from the test class of all three loaders.

## Change a spell

Mana cost and cooldown are in the constructor, and damage and range are in the spell class. The handbook reads mana and cooldown from the spell. If a number is written in a `handbook.harrypottermod.about.<id>` or `.desc` line, change that too.

## Needs a client check

Particles, sounds and the spell selector can't be tested without the game. List the spell and what to look for.
