# Handoff log

The moving state of the mod. Keep it under 12,000 bytes. The `handoff` skill says how to update it.

## Now (30 December 2026)

- #11 is merged: the mod runs on Fabric, NeoForge and Forge from one codebase, with the same GameTests on each.
- 0.0.6 is skipped. The next release is 0.1.0 and it includes everything done for 0.0.6.
- Everything left to do is a GitHub issue, in the milestones Wiki, 0.1.0, 0.2.0 and 0.3.0. `docs/design/roadmap.md` gives the order. Close an issue as soon as its work is done.
- All the bugs (#12 to #22, #55) are fixed in code, with a GameTest for each. The user hasn't played any of it.
- The repo is public (#27), and the player wiki is online (#29, `docs/wiki.md`).
- The user has seen the Phoenix Wand (#31), the new art and Lumos (#35) in game and likes them.
- Lumos, Nox and spells make real, coloured light with our own engine (`docs/design/lighting.md`).

## Next

1. 0.1.0: the Leaky Cauldron (#66), the hidden Diagon Alley (#67) and wands in 3D on the wiki (#30).
2. Before the release (#41), the user has to play it (#23).

Waiting for the user: at the release, a yes for CurseForge, and pasting `docs/curseforge.md` into its page (#24).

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

- Spell book tooltips and the cast message read well. `/diagonalley` puts you on the street.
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

### 30 December 2026: other light and performance mods (#36, #37)

- Lumos works with Sodium, and with Iris and a shader pack, on Fabric and NeoForge. No code had to change. What was tried and the frame rates are in `docs/design/lighting.md`.
- LambDynamicLights support is gone, so a wand is dark until Lumos.
- Checked in real clients on Fabric and NeoForge with each mod.

### 30 December 2026: Lumos and Nox make real light (#35)

- The server keeps the list of lit players and sends all of it in `LumosPacket`, on every change and to anyone who joins. The client draws the light through mixins in `LevelRenderer` and `EntityRenderer`.
- Holding right click no longer switches Lumos on and off. The spell selector has a Wand light button: Smooth, Fast or Off.
- An independent review is closed. Left as it is: the packet holds at most 1,024 lit players, and only the 16 nearest are drawn.
- Checked in a real client on each loader. Fabric also went through the Nether, a death and rejoining. Not checked: two real players.

### 30 December 2026: the first 3D wand (#31)

- `tools/wands` writes the Phoenix Wand's model, texture and wiki icon, and a preview sheet. The generator owns those files, so the wand is no longer in `HarryPotterItemModelProvider`.
- Model boxes turn 22.5 degrees, never 45. At 45 degrees Minecraft picks each section's light at random, which left dark patches that only the real client showed.
- Checked: screenshots from a real client on each loader, taken by a temporary script: both hands, third person, item frame, dropped and hotbar. The generator gives the same files twice.
- If the NeoForge client can't find a monitor, set `earlyWindowControl = false` in `neoforge/run/config/fml.toml`.

### 30 December 2026: player wiki, and the bugs it found (#28, #55)

- The data run also writes `wiki/data/mod.json`: spells, wands, items, trades, commands, mana, karma and titles, read from the running code. `tools/wiki` turns it into 29 pages. GitHub fails a PR when that file is out of date or a link is broken.
- Reading every spell for the wiki found bugs, all fixed and listed in the changelog.
- Left as it is: walking gives as much mana as standing (#56). Mr. Ollivander only sells two level 5 trades (#46). Avada Kedavra kills Creative players and wears the main hand item even when the wand is in the other hand (#48).

### 30 December 2026: Diagon Alley (#22)

- Every placement is limited to the area the call is given, and a test compares the street built chunk by chunk with one built in one go.

### 30 December 2026: duels and stats (#18)

- Dying in any way or leaving loses a duel. Two mixins do it (`ServerPlayer.die`, `PlayerList.remove`), so there is no event for each loader. A server that stops gives nobody a loss.
- A kill by the spell's hit counts as a magic kill, and so does later burning or bleeding (`SpellAfterEffects`). The last caster gets it.

### 30 December 2026: the screen matches the server (#12)

- `WizardSync` compares mana, the selected spell and known spells with what was last sent, every tick, and sends only what changed. A new player object or dimension sends everything again.

### 30 December 2026: three loaders, casting and quick fixes (#11 to #21)

- One codebase for Fabric, NeoForge and Forge, with player data in a shared mixin. Mana is charged once and only when a cast works, each spell has its own cooldown, walls block spells, and wand power works.
- Every fix has a GameTest that failed on Fabric before it. A real 0.0.5.1 world is not checked.
- The mod **is** published: CurseForge project 1426384, about 5,500 downloads.

### 28 December 2026: Claude setup (#6)

- Added `CLAUDE.md`, this log, the roadmap, the release steps, the `spell-content` skill and the `mod-kit` plugin.
