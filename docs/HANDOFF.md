# Handoff log

The moving state of the mod. Keep it under 12,000 bytes. The `handoff` skill says how to update it.

## Now (31 December 2026)

- 0.1.0 is out: uploaded to CurseForge for Fabric, NeoForge and Forge, tagged `v1.21.1-0.1.0`, with a GitHub release. CurseForge approves new files itself, which can take a while.
- Everything left to do is a GitHub issue, in the milestones Wiki, 0.2.0 and 0.3.0. `docs/design/roadmap.md` gives the order. Close an issue as soon as its work is done.
- The repo is public (#27), and the player wiki is online (#29, `docs/wiki.md`).
- The user hasn't played 0.1.0. They have seen pictures of the Phoenix Wand, the new art, Lumos and the mana bar.

## Next

1. 0.2.0 is Diagon Alley. The street (#47) and the shop signs (#86) are done. Of our own witches and wizards (#87), the shopkeepers and shoppers are built and Mr. Ollivander is next, then the order in `docs/design/roadmap.md`. The selector's hover box (#95) fits in anywhere.
2. Wands in 3D on the wiki (#30).

Publishing a later version to CurseForge needs a new yes from the user.

Waiting for the user: pasting the text in `docs/curseforge.md` into the CurseForge page, and the checks under "Needs a client check".

## Decisions

| Date | Decision | Why |
|---|---|---|
| 31 Dec 2026 | 0.2.0 is Diagon Alley with Gringotts, vaults, money, our own people and Knockturn Alley. The survival path moves to 0.3.0, and owls, brooms and creatures are 0.4.0 | The user asked for it |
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

### 31 December 2026: shopkeepers and shoppers (#87, part A)

- One entity, `entities/Wizard`: a shopkeeper (saved, fixed UUID for its shop) or a shopper (never saved). `alley/Shopkeepers` and `alley/AlleyCrowd` run them; `villager/ShopTrades` holds every price, in emeralds until #88.
- A missing keeper is only made again once both ends of its counter have their entities loaded. Keep that rule.
- `tools/items/wizard.py` draws the 12 looks for `client/model/WizardModel`; change both together. Run `tools/items` with the newest Pillow and restore the textures that only differ in compression.
- A test that loads the street wider than usual must let it go with `letTheStreetGo`.
- Not seen in a client.

### 31 December 2026: a new Diagon Alley (#47)

- `tools/structures/alley.py` holds the street as data and writes ten templates and `data/harrypottermod/alley/street.json`. `AlleyLayout` reads that file, so Java holds no positions. Run `generate.py` after a change, and never edit what it writes.
- A 0.1.0 street is replaced when the server starts. For the next new design, raise `DiagonAlley.BUILD_VERSION`. Each player keeps the version they last stood in, so someone who logged out in an old street goes to the arch.
- Mr. Ollivander is moved, never made again. He has no job block now, so `DiagonAlley.tick` restocks him with the game's own limits.
- Nothing in the lowest layer may be able to fall: gravel in the road fell out in the game while every test passed. `diagonAlleyStaysAsBuilt` now lets time pass.
- The bank and Knockturn Alley are shut until #89 and #91.
- `tools/structures/signs.py` draws the name boards and hanging signs and writes their models. A new shop needs an entry there, in `ShopName` and in `alley.py` (#86).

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
