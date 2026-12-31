# Handoff log

The moving state of the mod. Keep it under 12,000 bytes. The `handoff` skill says how to update it.

## Now (31 December 2026)

- 0.2.0 is out: uploaded to CurseForge for Fabric, NeoForge and Forge, and tagged `v1.21.1-0.2.0`. CurseForge approves new files itself, which can take a while.
- The mod runs on the shared core (`yusufcore`) for light, registration, packets, player data and cooldowns (#110, #111, #112). Each jar carries it. `core_commit` in `gradle.properties` pins it until it is on Maven Central, so run `tools/core/get.sh` once in a new checkout.
- Worlds from 0.2.0 and older are converted when a player joins. Going back to 0.2.0 afterwards loses their magic progress.
- Everything left to do is a GitHub issue, in the milestones Wiki, 0.3.0, 0.4.0 and 0.5.0. `docs/design/roadmap.md` gives the order. Close an issue as soon as its work is done.
- The repo is public (#27), and the player wiki is online (#29, `docs/wiki.md`).
- The user hasn't played 0.1.0 or 0.2.0. They have seen pictures of the Phoenix Wand, the new art, Lumos and the mana bar.

## Next

1. Finish the checks left on #109: join a server with the finished jars on each loader, try a 0.2.0 client on NeoForge and Forge, and look at the Forge crash with `--quickPlaySingleplayer`. Then 0.3.0, in the order in `docs/design/roadmap.md`, starting with Mr. Ollivander becoming one of our own people (#87). The selector's hover box (#95) fits in anywhere.
2. Wands in 3D on the wiki (#30).

Publishing a later version to CurseForge needs a new yes from the user.

Waiting for the user: the checks under "Needs a client check".

## Decisions

| Date | Decision | Why |
|---|---|---|
| 31 Dec 2026 | Release what is finished as 0.2.0, then pause until the shared core is ready. Money, Gringotts, the vaults and Knockturn Alley move to 0.3.0, and later versions move up one | The user asked for it. The core takes this mod over once its current version is out |
| 31 Dec 2026 | 0.2.0 is Diagon Alley with Gringotts, vaults, money, our own people and Knockturn Alley. The survival path moves to 0.3.0, and owls, brooms and creatures are 0.4.0 | The user asked for it |
| 30 Dec 2026 | Apache License 2.0 for everything in the repo, and the repo goes public only after that (#24, #27) | The user asked for it |
| 30 Dec 2026 | Leaky Cauldron pubs in villages lead to one hidden Diagon Alley (#66, #67), in 0.1.0 | The user left the choice to us, and said yes to 0.1.0. It is how the books do it, and players on a server meet there |
| 30 Dec 2026 | Skip 0.0.6 and make one full release at 0.1.0 | The user asked for it |
| 30 Dec 2026 | Wand power multiplies damage, healing and duration. Other spells don't change | It is the number players already see. The Basic Wand is now weaker than before (50%) |
| 30 Dec 2026 | PRs merge into `1.21.1` without the user's approval, and `main` only changes at a release | The user asked for it, like Ben 10 |
| 30 Dec 2026 | Fabric, NeoForge and Forge from one codebase, still on 1.21.1 | The user asked for it, like Ben 10. Replaces the NeoForge only decision of 28 December |
| 31 Dec 2026 | Player data is stored and synced by the core (#109). Old saves are converted once, and data that can't be converted stays in the player file | One copy of the code for every mod. Data from 0.0.5.1 to 0.2.0 is still read |
| 30 Dec 2026 | Wands and light come before the survival path | The user asked for them now and said to keep going |
| 30 Dec 2026 | Build our own light engine | The user asked for it. LambDynamicLights has no Forge version and Lumos never controlled it |
| 28 Dec 2026 | Use the shared `mod-kit` plugin | One setup for every mod |
| 28 Dec 2026 | Don't use `realyusufismail-core` | Ben 10 is on another Minecraft version, and there is little Java to share |

## Needs a client check

The rest need real players, ears or a real server, so an agent can't do them (#23).

- A finished jar on a real server, on each loader. That means accepting the Minecraft EULA. The GameTests only run the development setup.
- Two real players: a duel ended by a death and by leaving, and each seeing the other's Lumos and spell light, also after joining late.
- How wand power feels in play: the Basic Wand halves spells and the Elder Wand triples them.
- The spell sounds, which nobody has heard since they were fixed (#62).

## Done (newest first)

### 31 December 2026: registration, packets and cooldowns on the core (#109, part 3)

- The mod has no platform layer of its own left. Registry ids and their order are unchanged.
- A 0.2.0 client is turned away: on NeoForge and Forge because channels it needs are gone, on Fabric by `FabricEvents`.

### 31 December 2026: player data on the core (#109)

- The values are in `capabilities/WizardDataTypes`, and `OldSaves` converts the 0.2.0 and NeoForge-only layouts. Going back to 0.2.0 after that loses the data.
- `gametest/OldSaveFixtures` was written by the real 0.2.0 code. Don't regenerate it from current code.

### 31 December 2026: build setup and light on the core (#109, part 1)

- `tools/core/get.sh` builds the core at `core_commit`; run it before Gradle. CI does it in `.github/actions/core`, cached by commit.
- Every jar carries the core. On Forge the `jarJar` task makes the released jar, and `-slim` is the one without the core.
- The light engine, its mixins and shaders are deleted. `client/WandLight` and `light/SpellLights` use the core's `ClientLights`.
- Checked: 171 GameTests on each loader, and a muted client on each loader.

### 31 December 2026: the handbook with tabs (#101)

- The `handbook` package holds the content, so a server and the GameTests can load it. `HandbookScreen` and `HandbookEntryView` in `gui` draw it. Every block of text must fit three lines, and a new spell needs `handbook.harrypottermod.about.<id>`.
- Seen on all three loaders in a 0.1.0 world, and on Fabric at GUI scales 2 to 4 and 320x240. Not heard: the narrator.

### 31 December 2026: advancements (#100)

- 19 under `harrypottermod:wizard/`, from `datagen/HarryPotterAdvancementProvider`. `WizardAdvancement` lists the ids in the order to try them.
- Three triggers (`spell_cast`, `spells_known`, `moment`), fired through `advancements/WizardProgress`. A new way to sell must be known by `Shopkeepers.shopSelling`, Mr. Ollivander's too.
- A new shop or wand joins by running `runData`. `five_shops` counts the shops granted on `every_shop`, so nothing is saved with the player.
- Fake players earn none, so advancement tests use `makeMockServerPlayerInLevel`. On Fabric the join event runs before the inventory listener.

### 31 December 2026: shopkeepers and shoppers (#87, part A)

- `entities/Wizard` is a shopkeeper (saved, fixed UUID for its shop) or a shopper (never saved). `alley/Shopkeepers` and `alley/AlleyCrowd` (18 shoppers) run them.
- Goods and prices live in `villager/ShopTrades`. A keeper saves only uses, keyed by item, so a new price reaches old worlds. A test stops any good, or thing made from goods, paying for itself with a fully discounted villager.
- A missing keeper is only made once both ends of its counter have their entities loaded.
- `tools/items/wizard.py` draws the looks for `client/model/WizardModel`; change both together. Run `tools/items` with the newest Pillow and restore textures that only differ in compression.
- A test that loads the street wider must let it go with `letTheStreetGo`.
- Seen in a client on each loader on a 0.1.0 world: 15 keepers, 17 or 18 shoppers, and Mr. Ollivander, also after reopening.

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

- `tools/wands` makes all seven (`docs/wands.md`). `WandTip` has each tip, and a generator test compares it with the models.
- Left as it is: while the arm swings in third person, a spell starts at the resting tip.

### 30 December 2026: our own spell effects (#71)

- `SpellEffectPacket` replaces two packets. The server sends one for each cast that works, and `client/effect/SpellEffects` draws the look. `docs/items.md` lists the particles.
- An independent review is closed. Left as it is: bubbles behind the killing curse under water, casting hides the swirls of a potion with the same effect, and others see a Protego dome until its normal end.
- Checked: 103 GameTests on each loader, `build`, `runData`, and pictures on each loader and with Sodium. 85 frames a second with 8 players casting. The new tests made the NeoForge test server hang while stopping (a Minecraft bug); `keepSpawnLoaded` stops that, 10 clean runs.
- Not checked: two real clients.

### 30 December 2026: handbook, wand window, textures, lore and coloured light (#69, #70, #33, #40, #39)

- The handbook was rebuilt in #101, above. `tools/items` draws the flat textures (`docs/items.md`).
- Nobody sells the Elder Wand. The lore changes were not seen in game.
- `client/WandTint` colours the light in its own shader pass, off with Sodium and Iris. Left as it is: water, glass and most particles aren't coloured. Not checked: other graphics cards, the Nether and the End.
