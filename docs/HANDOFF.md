# Handoff log

The moving state of the mod. Keep it under 12,000 bytes. The `handoff` skill says how to update it.

## Now (30 December 2026)

- #11 is merged: the mod runs on Fabric, NeoForge and Forge from one codebase, and 12 GameTests pass on each. #7 and #9 stay open until the client check (#23).
- Everything left to do is a GitHub issue, #12 to #50, in the milestones 0.0.6, Wiki, 0.1.0, 0.2.0 and 0.3.0. `docs/design/roadmap.md` gives the order.
- All the 0.0.6 bugs (#12 to #22, #55) are fixed in code, with a GameTest for each. None of it has been seen in game.
- The player wiki is built from the mod's files (#28, `docs/wiki.md`). It isn't online.
- The Phoenix Wand is the first 3D wand (#31, `docs/wands.md`). The user has to see it before the other six (#32) start.
- Lumos, Nox and spells make real, coloured light with our own engine (#35, #39, `docs/design/lighting.md`). #35 stays open until the user has tried it.

## Next

1. Before a release, the user has to play it (#23) and answer #24 and #27.
2. The wiki goes online (#29) after #27 is answered.
3. 0.1.0. Lore mistakes in wands and shops (#40), then new textures (#33). The other wands (#32) wait for the user's answer on #31.

Waiting for the user: licence and sound sources (#24), public or private repo (#27), whether they like the Phoenix Wand (#31), and Lumos in play (#35).

## Decisions

| Date | Decision | Why |
|---|---|---|
| 30 Dec 2026 | Wand power multiplies damage, healing and duration. Other spells don't change | It is the number players already see. The Basic Wand is now weaker than before (50%) |
| 30 Dec 2026 | PRs merge into `1.21.1` without the user's approval, and `main` only changes at a release | The user asked for it, like Ben 10 |
| 30 Dec 2026 | Fabric, NeoForge and Forge from one codebase, still on 1.21.1 | The user asked for it, like Ben 10. Replaces the NeoForge only decision of 28 December |
| 30 Dec 2026 | Player data is stored by our own mixin, not by each loader | One implementation and one set of tests. Data from 0.0.5.1 is still read |
| 30 Dec 2026 | Wands and light come before the survival path | The user asked for them now and said to keep going |
| 30 Dec 2026 | Build our own light engine | The user asked for it. LambDynamicLights has no Forge version and Lumos never controlled it |
| 28 Dec 2026 | Use the shared `mod-kit` plugin | One setup for every mod |
| 28 Dec 2026 | Don't use `realyusufismail-core` | Ben 10 is on another Minecraft version, and there is little Java to share |

## Needs a client check

- `/handbook 0` to `6`, spell book tooltips and the cast message read well. `/diagonalley` puts you on the street.
- A villager next to an enchanting table becomes a wandmaker and sells wands.
- Everything, on each loader. Nobody has played the mod since work restarted.
- The mana bar follows casting, regeneration, potions and `/mana`, and is right after joining, dying and using a portal. Particles only show for a cast that works.
- The mana bar and F1, the spell selector, learning a book, the Avada Kedavra projectile, and changing dimension.
- Diagon Alley in a new world: the street is complete, with one Mr. Ollivander, and flying towards it doesn't stutter.
- A duel between two players, ended by a death and by leaving.
- How wand power feels in play: the Basic Wand halves spells and the Elder Wand triples them.
- A shipped jar on a real server, on each loader. The GameTests only run the development setup.
- A world from 0.0.5.1 still has its mana, spells and karma.
- Lumos and spell light between two real players: each sees the other's, also after joining late, and Nox fades Lumos for both.
- The spell sounds, which nobody has heard since they were fixed (#62).

## Done (newest first)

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

### 30 December 2026: other light and performance mods (#36, #37)

- Lumos works with Sodium, and with Iris and a shader pack, on Fabric and NeoForge. No code had to change. What was tried and the frame rates are in `docs/design/lighting.md`.
- LambDynamicLights support is gone, so a wand is dark until Lumos. `html/` still holds a saved page of that mod's documentation: ask the user before deleting it.
- One `@NonNull` in `DiagonAlleyStructure` only compiled because that mod's API brought it along, so it went too.
- Checked: real clients on Fabric and NeoForge with each mod, `build`, `runData`, 68 GameTests on each loader and the wiki links. Iris ran with our finished Fabric jar; NeoForge ran from the project.

### 30 December 2026: Lumos and Nox make real light (#35)

- The server keeps the list of lit players and sends all of it in `LumosPacket`, on every change and to anyone who joins. The client draws the light through mixins in `LevelRenderer` and `EntityRenderer`.
- Holding right click no longer switches Lumos on and off. The spell selector has a Wand light button: Smooth, Fast or Off.
- An independent review is closed. Left as it is: the packet holds at most 1,024 lit players, and only the 16 nearest are drawn.
- Checked: 68 GameTests on each loader, `build`, `runData`, the wiki links, and pictures from a real client on each loader. Fabric also went through the Nether, a death and rejoining. With 8 lights it ran at 160 frames a second or more on this Mac.
- Not checked: two real players.

### 30 December 2026: the light core (#34)

- The `light` package works out light that spreads through open space and stops at walls. How it behaves and the measured times are in `docs/design/lighting.md`.
- An independent review is closed. Checked with 56 GameTests on each loader and 28,800 random updates against a second implementation.

### 30 December 2026: the first 3D wand (#31)

- `tools/wands` writes the Phoenix Wand's model, texture and wiki icon, and a preview sheet. The generator owns those files, so the wand is no longer in `HarryPotterItemModelProvider`.
- Model boxes turn 22.5 degrees, never 45. At 45 degrees Minecraft picks each section's light at random, which left dark patches that only the real client showed.
- Checked: screenshots from a real client on each loader, taken by a temporary script: both hands, third person, item frame, dropped and hotbar. The generator gives the same files twice.
- `:forge:runClient` couldn't open on a Mac, because `-XstartOnFirstThread` was missing. It's in `forge/build.gradle` now.
- With the Mac's display asleep, the NeoForge client stops at "Failed to locate a primary monitor". Set `earlyWindowControl = false` in `neoforge/run/config/fml.toml`, or wake the display.

### 30 December 2026: player wiki, and the bugs it found (#28, #55)

- The data run also writes `wiki/data/mod.json`: spells, wands, items, trades, commands, mana, karma and titles, read from the running code. `tools/wiki` turns it into 29 pages. GitHub fails a PR when that file is out of date or a link is broken.
- Reading every spell for the wiki found bugs: villagers could never become wandmakers, `/diagonalley` landed at height 2, Petrificus Totalus launched its target, lifted items never fell, Expelliarmus emptied the wrong hand, and the handbook described things that don't exist.
- Left as it is: walking gives as much mana as standing (#56). Mr. Ollivander only sells two level 5 trades (#46). Avada Kedavra kills Creative players and wears the main hand item even when the wand is in the other hand (#48).
- Checked: 43 GameTests on each loader, `build`, `runData`, the link check, and pages at phone and desktop size in a browser. Not seen in game.

### 30 December 2026: upload command (#25)

- `publishCurseForge` uploads the three jars, `curseForgeDryRun` only shows them, and `release.yml` makes a GitHub release from a tag. CurseForgeGradle stays on 1.1.28, because newer versions need Java 25.
- Checked: the dry run, and the errors for no token and an unreleased changelog. Not checked: a real upload, and the workflow on GitHub.

### 30 December 2026: Diagon Alley (#22)

- Every placement is limited to the area the call is given, and the paving depends on the position. The entrance arch moved two blocks in, because it stood outside the structure's box.
- The test builds the street chunk by chunk and in one go, and compares them. Before, it placed 2.6 million blocks outside its area.
- Checked: 31 GameTests on each loader and `build`. Not seen in a world.

### 30 December 2026: duels and stats (#18)

- Dying in any way or leaving loses a duel. Two mixins do it (`ServerPlayer.die`, `PlayerList.remove`), so there is no event for each loader. A server that stops gives nobody a loss.
- A kill by the spell's hit counts as a magic kill, and so does later burning or bleeding (`SpellAfterEffects`). The last caster gets it.
- An independent review of this and #22 is closed: dead players can't start a duel, armour stands survive Avada Kedavra, and a flying Ender Dragon counts.
- Left as it is: a server crash could count as one player leaving a duel, and a street half built by 0.0.5.1 could get a second arch or Mr. Ollivander.
- Checked: 36 GameTests on each loader and `build`. Not checked with two real players.

### 30 December 2026: the screen matches the server (#12)

- `WizardSync` compares mana, the selected spell and known spells with what was last sent, every tick, and sends only what changed. A new player object or dimension sends everything again.
- An independent review is closed: a click without enough mana no longer uses the item in the other hand, going to a dimension and back sends everything again, and each loader's tick event has a test.
- `SpellCastPacket` plays the particles, so a failed cast shows none.
- Checked: 25 GameTests on each loader and `build`. Not checked on a real client.

### 30 December 2026: three loaders, casting and quick fixes (#11 to #21)

- One codebase for Fabric, NeoForge and Forge, with player data in a shared mixin. Mana is charged once and only when a cast works, each spell has its own cooldown, walls block spells, and wand power works.
- Every fix has a GameTest that failed on Fabric before it. An independent review of the port is closed. A real 0.0.5.1 world is not checked.
- Lore research covers the books, films and first two HBO episodes. The mod **is** published: CurseForge project 1426384, about 5,500 downloads.

### 28 December 2026: Claude setup (#6)

- Added `CLAUDE.md`, this log, the roadmap, the release steps, the `spell-content` skill and the `mod-kit` plugin.
