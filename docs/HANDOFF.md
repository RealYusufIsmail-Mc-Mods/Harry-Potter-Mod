# Handoff log

The moving state of the mod. Keep it under 12,000 bytes. The `handoff` skill says how to update it.

## Now (31 December 2026)

- #11 is merged: the mod runs on Fabric, NeoForge and Forge from one codebase, with the same GameTests on each.
- 0.0.6 is skipped. The next release is 0.1.0 and it includes everything done for 0.0.6.
- Everything left to do is a GitHub issue, in the milestones Wiki, 0.1.0, 0.2.0 and 0.3.0. `docs/design/roadmap.md` gives the order. Close an issue as soon as its work is done.
- All the bugs (#12 to #22, #55) are fixed in code, with a GameTest for each. The user hasn't played any of it.
- The repo is public (#27), and the player wiki is online (#29, `docs/wiki.md`).
- The user has seen the Phoenix Wand (#31), the new art and Lumos (#35) in game and likes them.
- Lumos, Nox and spells make real, coloured light with our own engine (`docs/design/lighting.md`).

## Next

1. 0.1.0: wands in 3D on the wiki (#30). It doesn't block the release.
2. The final checks (#23), then the release (#41).
3. Straight after 0.1.0: Diagon Alley rebuilt to look like the films (#47). The user finds the street depressing.

The user said yes to CurseForge for 0.1.0 on 30 December, without playing it first. A later version needs a new yes.

Waiting for the user: after the release, pasting `docs/curseforge.md` into its page (#24).

## Decisions

| Date | Decision | Why |
|---|---|---|
| 30 Dec 2026 | Apache License 2.0 for everything in the repo, and the repo goes public only after that (#24, #27) | The user asked for it |
| 30 Dec 2026 | Leaky Cauldron pubs in villages lead to one hidden Diagon Alley (#66, #67), in 0.1.0 | The user left the choice to us, and said yes to 0.1.0. It is how the books do it, and players on a server meet there |
| 30 Dec 2026 | Skip 0.0.6 and make one full release at 0.1.0 | The user asked for it |
| 30 Dec 2026 | Wand power multiplies damage, healing and duration. Other spells don't change | It is the number players already see. The Basic Wand is now weaker than before (50%) |
| 30 Dec 2026 | PRs merge into `1.21.1` without the user's approval, and `main` only changes at a release | The user asked for it, like Ben 10 |
| 30 Dec 2026 | Fabric, NeoForge and Forge from one codebase, still on 1.21.1 | The user asked for it, like Ben 10. Replaces the NeoForge only decision of 28 December |
| 30 Dec 2026 | Player data is stored by our own mixin, not by each loader | One implementation and one set of tests. Data from 0.0.5.1 is still read |
| 30 Dec 2026 | Wands and light come before the survival path | The user asked for them now and said to keep going |
| 30 Dec 2026 | Build our own light engine | The user asked for it. LambDynamicLights has no Forge version and Lumos never controlled it |
| 28 Dec 2026 | Use the shared `mod-kit` plugin | One setup for every mod |
| 28 Dec 2026 | Don't use `realyusufismail-core` | Ben 10 is on another Minecraft version, and there is little Java to share |

## Needs a client check

These need real players, ears or a real server, so an agent can't do them (#23).

- A finished jar on a real server, on each loader. That means accepting the Minecraft EULA. The GameTests only run the development setup.
- Two real players: a duel ended by a death and by leaving, and each seeing the other's Lumos and spell light, also after joining late.
- How wand power feels in play: the Basic Wand halves spells and the Elder Wand triples them.
- The spell sounds, which nobody has heard since they were fixed (#62).

## Done (newest first)

### 31 December 2026: a new mana bar, and a real 0.0.5.1 world (#81, #82, #23)

- The mana bar is one slim bar above the food, as wide as the food row, with the number at its end. `ManaBar` works out its size and place. `tools/items` draws it, so every texture is now our own.
- A world made with 0.0.5.1 opened in a client on each loader and kept its mana, karma, spells, duels, items, position, old street and Mr. Ollivander. NeoForge logs that it skips the old attachments; the data is converted anyway.
- In the same runs: all 20 spells, learning from a book, the spell selector, F1, Lumos after quitting and reopening, the Nether, and dying.

### 31 December 2026: one hidden Diagon Alley (#67)

- `alley/` holds its dimension, the way in and back, and the protection. `ArchBricksBlock` is the wall in the pub yard, and Tom opens it for a player without a wand. `docs/design/leaky-cauldron.md` explains the arch.
- The street has its own world border (`AlleyBorder`), because the Overworld's would kill people there.
- Wandmakers had no clothes texture and were bright pink. `tools/items/wandmaker.py` draws it.
- An independent review is closed. Left as it is: a broken arch brick can't be put back, sneaking with a wand opens the spell selector and not the wall, and a restored Mr. Ollivander has new trades.
- Checked: 152 GameTests on each loader, `build`, `runData`, the generator tests, the wiki links, and pictures on each loader: the wall, walking both ways, the street, Tom's walk, and making and opening a world without a warning.
- Not checked: two real players, other mods that change villagers or dimensions, and taking the mod out of a world.

### 30 December 2026: the Leaky Cauldron in villages (#66)

- `VillagePubs` adds the pub to the street ends of all five kinds of village, and `JigsawPlacerMixin` keeps it to one. `docs/design/leaky-cauldron.md` has the numbers and the building.
- Tom comes back a minute after he is lost. The time is saved at once, so a crash can't forget him.
- An independent review is closed.
- Checked: 115 GameTests on each loader, `build`, `runData`, the generator tests, the wiki links, and pictures in new worlds: all five kinds on Fabric, a taiga one on NeoForge and Forge.

### 30 December 2026: the other six wands (#32)

- `tools/wands` now makes all seven. `wand_data.py` has fields for curves, twisted stems, thorns, swellings, chips and thread (`docs/wands.md`).
- `WandTip` has the tip of each wand, so light and spells start there. A generator test compares its numbers with the models.
- Two names changed to match the wood: Basic Wand and Master Wand. The ids are the same.
- Left as it is: while the arm swings in third person, a spell starts at the resting tip.
- Checked: 103 GameTests on each loader, `build`, `runData`, the generator tests, the wiki links, and pictures on each loader.

### 30 December 2026: our own spell effects (#71)

- `SpellEffectPacket` replaces two packets. The server sends one for each cast that works, and `client/effect/SpellEffects` draws the look. `docs/items.md` lists the particles.
- An independent review is closed. Left as it is: bubbles behind the killing curse under water, casting hides the swirls of a potion with the same effect, and others see a Protego dome until its normal end.
- Checked: 103 GameTests on each loader, `build`, `runData`, and pictures on each loader and with Sodium. 85 frames a second with 8 players casting. The new tests made the NeoForge test server hang while stopping (a Minecraft bug); `keepSpawnLoaded` stops that, 10 clean runs.
- Not checked: two real clients.

### 30 December 2026: a real handbook and a wand window (#69, #70)

- The handbook opens as a book. `HandbookPages` builds the pages from the running code (trades, recipes, mana, karma), and `HandbookScreen` lays them out. `/handbook <page>` opens it through `OpenHandbookPacket`.
- A window in the top left shows the spell, its cost and the player's own keys. A button in the spell selector turns it off.
- Checked: 95 GameTests on each loader, `build`, `runData`, the generator tests, the wiki links, and pictures and clicks in a real client on each loader.

### 30 December 2026: new textures (#33)

- `tools/items` draws the spell books, potions, handbook, spell marks, selector and karma icons (`docs/items.md`). Each spell's mark is on its book and in the selector.
- The books lost the enchantment glint, because it turned every cover purple in game.
- Checked: 89 GameTests on each loader, `build`, `runData`, the generator tests, the wiki links, and pictures from a real client on each loader: books in the hand, in frames and on the ground, clicking a spell, the number keys and the Wand light button.

### 30 December 2026: lore mistakes (#40)

- Nobody sells the Elder Wand, and wandmakers from older worlds drop that offer when you click them. Every wand has a real core. The Diagon Alley shops have names from the books; the names are only in the code and the wiki, because the shops have no signs.
- Not seen in game.

### 30 December 2026: coloured light (#39)

- `client/WandTint` multiplies the picture by each light's colour in its own shader pass, with no chunk redraws. Every spell that makes a light has a colour in `LightStyle.colourOf`. It is off with Sodium, Iris and similar mods, and plain light stays.
- An independent review is closed. Left as it is: water, glass and most particles aren't coloured.
- Checked: 83 GameTests on each loader, `build`, and pictures from a real client on each loader, also with Sodium and Iris on Fabric and NeoForge. 90 frames a second with 8 lights, against 160 to 170 without.
- Not checked: other graphics cards than this Mac's, the Nether and the End.

### 30 December 2026: light from spells, Lumos Maxima and Solem (#38, #62)

- `light/MovingLights` holds every light and draws the 16 nearest. Stupefy and Expelliarmus send `SpellLightPacket`, because they have no projectile. Avada Kedavra and the Maxima ball are followed as entities.
- Two film spells, each with a book you can craft. Solem leaves players and tamed horses alone.
- Also fixed: seven silent sounds (Minecraft events were named as files), the missing killing curse texture, and a spell list that ran off the screen (#62).
- An independent review is closed. Left as it is: with more than 16 lights the furthest can pop on and off, and lights that aren't drawn still use about 200 KB each.
- Checked: 76 GameTests on each loader, `build`, `runData`, the wiki links, and pictures from a real client on each loader. 233 frames a second with 8 players casting, against 253 without light.

### 30 December 2026: Lumos and Nox make real light (#35)

- The server keeps the list of lit players and sends all of it in `LumosPacket`, on every change and to anyone who joins. The client draws the light through mixins in `LevelRenderer` and `EntityRenderer`.
- Holding right click no longer switches Lumos on and off. The spell selector has a Wand light button: Smooth, Fast or Off.
- An independent review is closed. Left as it is: the packet holds at most 1,024 lit players, and only the 16 nearest are drawn.
- Checked in a real client on each loader. Fabric also went through the Nether, a death and rejoining. Not checked: two real players.
