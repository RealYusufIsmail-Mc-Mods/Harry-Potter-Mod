# Roadmap

One row for each version. A new idea goes into a later version, not the one in progress. Bugs found while playing are fixed in the version in progress.

| Version | Status | Name | Scope |
|---|---|---|---|
| 0.0.5.1 | Current (2 February 2026) | Spells | 18 spells, spell books, mana, karma, duels, wizard stats, Mr. Ollivander, Diagon Alley |
| 0.0.6 | Next | Make it work | Fabric, NeoForge and Forge from one codebase. Fixes, listed below. The first GameTests, run on GitHub. |
| 0.1.0 | Planned | Wands and light | New 3D wands and textures, and our own light engine for Lumos, listed below. |
| 0.2.0 | Planned | Learn the magic | A survival path to every spell, and a wand that chooses you, listed below. |
| 0.3.0 | Planned | To be chosen | One of: houses, creatures, potion brewing, Floo Powder |

## 0.0.6: make it work

- [ ] Fabric, NeoForge and Forge (#9)
- [ ] The dedicated server starts (#7)
- [ ] The mana bar, known spells and selected spell on screen match the server, also after respawning
- [ ] Lumos and Avada Kedavra charge mana once. Today the wand and the spell both charge it.
- [ ] Clearing all spells works. Today it clears a copy.
- [ ] Dying doesn't give a second wand and handbook, or lose the selected spell (part of #9)
- [ ] Each spell has its own cooldown, and a failed cast costs nothing
- [ ] Wand power changes what spells do
- [ ] Spells cast, magic kills and duel results are recorded
- [ ] Spells can't hit through walls
- [ ] Village data no longer points at the removed wand shop
- [ ] GameTests run on every PR (`mod-setup --ci`)

## 0.1.0: wands and light

The research is in [lore.md](lore.md), and the designs are in [wands.md](wands.md) and [lighting.md](lighting.md).

- [ ] A model and texture generator, and one finished wand
- [ ] The other six wands, then books, potions and the handbook
- [ ] Lumos and Nox make real light that follows the wand and stops at walls
- [ ] Spells light up the world as they fly
- [ ] LambDynamicLights support removed
- [ ] The Elder Wand is no longer sold, Grindelwald no longer sells wands, and wand cores are real cores

## 0.2.0: learn the magic

- [ ] The wand chooses the player at Ollivander's. Wood, core and loyalty matter.

- [ ] Every spell book and mana potion can be obtained in survival. Today 13 of 16 books and all 3 potions can't.
- [ ] One trade table for wandmakers. Three classes add trades today, with different prices.
- [ ] Mr. Ollivander sells from every level, not only level 5
- [ ] Diagon Alley rebuilt from structure templates
- [ ] The mod description matches the mod. It promises Floo Powder and "practice rather than mana bars".
- [ ] Before the next release: licence, the source of the two sound files, and a fan project notice

## Ideas without a version

- Small structures such as Hogsmeade, then Hogwarts
- Quidditch
- Boss fights and dimensions
- A move to a newer Minecraft version
