# Roadmap

One row for each version. A new idea goes into a later version, not the one in progress. Bugs found while playing are fixed in the version in progress.

| Version | Status | Name | Scope |
|---|---|---|---|
| 0.0.5.1 | Current (2 February 2026) | Spells | 18 spells, spell books, mana, karma, duels, wizard stats, Mr. Ollivander, Diagon Alley |
| 0.0.6 | Next | Make it work | Fixes only, listed below. The first GameTests, run on GitHub. |
| 0.1.0 | Planned | Learn the magic | A survival path to every spell, listed below. |
| 0.2.0 | Planned | To be chosen | One of: houses, creatures, potion brewing, Floo Powder |

## 0.0.6: make it work

- [ ] The dedicated server starts (#7)
- [ ] The mana bar matches the server
- [ ] Dying doesn't give a second wand and handbook, or lose the selected spell
- [ ] Each spell has its own cooldown, and a failed cast costs nothing
- [ ] Wand power changes what spells do
- [ ] Spells cast, magic kills and duel results are recorded
- [ ] Spells can't hit through walls
- [ ] Village data no longer points at the removed wand shop
- [ ] GameTests run on every PR (`mod-setup --ci`)

## 0.1.0: learn the magic

- [ ] Every spell book and mana potion can be obtained in survival. Today 13 of 16 books and all 3 potions can't.
- [ ] One trade table for wandmakers. Three classes add trades today, with different prices.
- [ ] Mr. Ollivander sells from every level, not only level 5
- [ ] Diagon Alley rebuilt from structure templates
- [ ] The mod description matches the mod. It promises Floo Powder and "practice rather than mana bars".
- [ ] Before a first public release: licence, the source of the two sound files, and a fan project notice

## Ideas without a version

- Small structures such as Hogsmeade, then Hogwarts
- Quidditch
- Boss fights and dimensions
- A move to a newer Minecraft version, or Fabric support
