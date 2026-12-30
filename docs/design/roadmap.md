# Roadmap

One row for each version. A new idea goes into a later version, not the one in progress. Bugs found while playing are fixed in the version in progress.

| Version | Status | Name | Scope |
|---|---|---|---|
| 0.0.5.1 | Current (2 February 2026) | Spells | 18 spells, spell books, mana, karma, duels, wizard stats, Mr. Ollivander, Diagon Alley |
| 0.0.6 | In progress | Make it work | Fabric, NeoForge and Forge from one codebase. Fixes, listed below. The first GameTests, run on GitHub. |
| 0.1.0 | Planned | Wands and light | New 3D wands and textures, and our own light engine for Lumos, listed below. |
| 0.2.0 | Planned | Learn the magic | A survival path to every spell, and a wand that chooses you, listed below. |
| 0.3.0 | Planned | To be chosen | One of: houses, creatures, potion brewing, Floo Powder |

Every item is a GitHub issue, grouped by milestone. The issue holds the details, so this page only gives the order.

## 0.0.6: make it work

- [x] Fabric, NeoForge and Forge from one codebase (#9), and the dedicated server starts (#7). Both wait for the client check.
- [x] The selected spell and starter kit survive death (#9)
- [x] GameTests run on every PR (#9)
- [x] Quick fixes: village data (#20), `/spell` permissions (#15), clearing spells (#14), wandmaker dialogue (#21)
- [x] Casting: mana charged once (#13), a cooldown for each spell (#16), walls (#19), wand power (#17)
- [x] Mana, known spells and selected spell on screen match the server (#12)
- [x] Duels can be won, and stats are recorded (#18)
- [x] Diagon Alley generates once (#22)
- [x] One command uploads all three jars, and a tag makes a GitHub release (#25)
- [x] Villagers become wandmakers, and other bugs found while writing the wiki (#55)
- [ ] Before release: client check (#23), licence, sounds and fan notice (#24), public or private repo (#27)
- [ ] Release (#26)

## Wiki

Not tied to a version of the mod.

- [x] Build it (#28)
- [ ] Put it online (#29), and show the wands in 3D (#30)

## 0.1.0: wands and light

The research is in [lore.md](lore.md), and the designs are in [wands.md](wands.md) and [lighting.md](lighting.md).

- [ ] The generator and one finished wand (#31), then the other six (#32), then books, potions and the screen (#33)
- [x] The light core (#34)
- [x] Lumos and Nox make real light (#35). Waits for the client check.
- [x] Sodium and Iris (#36), and LambDynamicLights removed (#37)
- [x] Light from spells, Lumos Maxima and Lumos Solem (#38). Waits for the client check.
- [x] Coloured light (#39). Waits for the client check.
- [ ] Lore mistakes in wands and shops (#40)
- [ ] Release (#41)

## 0.2.0: learn the magic

- [ ] The wand chooses you (#42), wood and core matter (#43), loyalty and the Elder Wand (#44)
- [ ] Every spell book and potion in survival (#45), and one trade list (#46)
- [ ] Mana while walking (#56)
- [ ] Diagon Alley rebuilt from templates (#47)
- [ ] Spells act as they do in the books (#48)
- [ ] Lore notes updated after the HBO season ends on 7 February 2027 (#49)

## 0.3.0

- [ ] Choose the theme (#50)

## Ideas without a version

- Small structures such as Hogsmeade, then Hogwarts
- Quidditch
- Boss fights and dimensions
- A move to a newer Minecraft version
