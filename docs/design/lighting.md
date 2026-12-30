# Light engine

Status: agreed 30 December 2026. The core (`light` package), block light for Lumos and Nox, and light from spells are built.

## Today

Lumos lights up the dark from the wand tip on all three loaders, and every player sees it. A wand without Lumos is dark, also with LambDynamicLights installed.

## Goal

Light that comes from the wand tip and moves smoothly with you, on Fabric, NeoForge and Forge, with no other mod.

## What it does

| Feature | Detail |
|---|---|
| Follows the wand | Starts at the tip, in first and third person, and moves between ticks |
| Stops at walls | Spreads through open space, so it doesn't shine through stone |
| Feels alive | Fades in with Lumos, flickers slightly, fades out with Nox |
| Everyone sees it | Other players see your light |
| Works for spells | Stupefy flashes red and Avada Kedavra glows green as it flies |
| Film spells | Lumos Maxima throws a ball of light. Lumos Solem is a burst of sunlight |

## How it works

**Core.** A list of lights in `common`, each with a position, radius, strength, colour and fade. For each one that moved or changed it spreads light outwards through open blocks, about 14 blocks at most, and gives every block a brightness. This part has no drawing code, so it can be tested without the game window.

How the core behaves:

- Light stops at the same blocks and faces as torch light. Water and leaves dim it no more than air, as in vanilla.
- It cuts diagonally only through fully open blocks, so it never slips between two walls that touch at an edge. Slabs, stairs and other shaped blocks are reached through their faces.
- A wand tip inside a wall lights the near side only.
- A light updates at most every 50 ms. It searches the blocks again only when it enters a new block or a block near it changes.
- `update` runs on one thread and returns the chunk sections to redraw, including a section next to a changed block, because a face is lit by the block in front of it. `level` and `blockLevel` can be read from any thread. Everything else belongs to the `update` thread.
- For block light, use `blockLevel`. Sections are only reported when that whole number changes.
- The drawing code must call `blockChanged` for block changes and `chunkChanged` for chunks that load or unload. The core can't see either.
- `clear` returns the sections to redraw, for turning the light off in the settings.
- Starting a light again while it fades out carries on from its current strength.
- The clock given to `update` must never go back. Use `Util.getMillis()`.
- Known limit: in tight clutter a block can jump by a few levels when the light enters a new block, because the way around is measured between block centres.

**Who has Lumos on.** The server decides and sends the whole list of lit players to everyone when it changes, and to a player who joins (`LumosPacket`). The list is emptied when the server stops, not when a level unloads: NeoForge and Forge report a level unload on the client too, at every change of dimension.

**Drawing, step 1: block light.** `client/WandLight` owns one engine for the level the player is in, with one light for each lit player holding a wand. Once a frame it moves the lights, updates the engine and marks the changed chunk sections to redraw. The mixins are in `mixin/client`:

| What is lit | Hook |
|---|---|
| Blocks with smooth lighting on or off, liquids, block entities, particles | `LevelRenderer.getLightColor`. NeoForge and Forge's own block lighters ask it too |
| Custom block models with smooth lighting on, on Fabric | `AoCalculator.getLightmapCoordinates`, Fabric's renderer |
| Entities, the held wand, dropped items | `EntityRenderer.getPackedLightCoords` |

- The hooks raise the block light before it is packed, not the packed result. LambDynamicLights changes the result, and two mods that both replace it cannot both run.
- A leash is not lit, because it asks for block light another way.
- Sodium asks `getLightColor` too, so it needs no code of its own. See [With other mods](#with-other-mods).
- The light is the normal torch colour, strength 14 and radius 14. It fades in over 300 ms and out over 400 ms. It does not flicker yet; that goes with coloured light (#39).
- The light starts at the wand tip: in the camera's space in first person, at the hand in third person, and in front of the face when swimming or gliding.
- Redrawing chunk sections is the main cost.

**Light from spells.** `light/MovingLights` holds every light: Lumos, spell casts and spells in flight. At most 16 are drawn at once, the nearest to the camera first.

| Light | Strength and radius | How long |
|---|---|---|
| Flash at the wand tip, for a cast that works | 10 and 6 | 0.1 s, then fades |
| Stupefy and Expelliarmus bolt | 13 and 8 | Flies at 40 blocks a second, then fades |
| Avada Kedavra | 13 and 8 | While the curse flies |
| Lumos Maxima | 15 and 14 | While the ball is there, 15 s |
| Lumos Solem | 15 and 14 | 1 s, then fades for 0.5 s |

- Stupefy and Expelliarmus have no projectile, so the server sends `SpellLightPacket` with where the bolt went, to the caster and to players who have the caster's chunk. The same packet, without a point, makes the flash and the Lumos Solem burst.
- Avada Kedavra and Lumos Maxima need no packet, because the client already has the entity.
- A caster with Lumos lit gets no flash, and Nox makes none.
- Each light has its spell's colour, which is not drawn until step 2.

**Settings.** A button on the spell selector cycles Smooth, Fast and Off, saved in `config/harrypottermod-client.properties`. Smooth moves the light with the frame. Fast keeps it at block centres, so it redraws less. Off draws nothing.

**Drawing, step 2: coloured light.** A shader adds smooth, coloured light on top for each pixel, with no chunk redraws. It turns itself off when Sodium or an Iris shader pack replaces Minecraft's shaders, and step 1 keeps working.

## Choices

- **Our own code.** LambDynamicLights describes its method publicly, and step 1 uses the same known idea. Don't copy its code: its licence is a custom one. What is new here is that walls stop the light, and the colour in step 2.
- **Not Veil.** It already does coloured lights, but has no Forge version and needs extra mods to work with shader packs.
- **Only visual at first.** Monsters can still spawn in the light, because the server doesn't know about it.
- **No LambDynamicLights support.** It made every held wand glow, with or without Lumos (#37).

## Limits to hold

- 60 frames a second or better with 8 lights moving, measured on this Mac
- At most one update of the same light every 50 ms, and none when it hasn't moved
- Settings: off, fast, smooth

## Measured

Apple M4, `java -cp common/build/classes/java/main tools/light/Benchmark.java`. One `update` of 8 lights with radius 14:

| Case | Median | 95th percentile | Worst |
|---|---|---|---|
| Open space, none moving | under 0.001 ms | under 0.001 ms | under 0.001 ms |
| Open space, moving within a block | 0.26 ms | 0.27 ms | 1.4 ms |
| Open space, all changing block | 3.5 ms | 3.8 ms | 4.7 ms |
| Cave, none moving | under 0.001 ms | under 0.001 ms | 0.01 ms |
| Cave, moving within a block | 0.25 ms | 0.26 ms | 1.3 ms |
| Cave, all changing block | 3.2 ms | 3.4 ms | 4.8 ms |

A million `level` reads take 24 ms with 8 lights, about 24 ns each, and 0.7 ms with none. Numbers go up when the Mac is busy.

The benchmark uses made-up blocks, so it leaves out Minecraft's own block lookups. A one-off timing with real blocks on a Fabric test server, with all 8 changing block, took 6.2 ms median and 8.5 ms at the 95th percentile.

**In the game.** One run on Fabric on 30 December 2026, Apple M4 with 16 GB, a 3200 by 1790 window, without LambDynamicLights. A forest at midnight, render distance 12, vsync and frame limit off. Eight players walk in circles at 4.3 blocks a second in every case, so only the number of lights changes. Each case is 10 seconds after a 6 second warm up. Frame times in ms:

| Lights | Setting | Frames a second | Median | 95th | 99th | Slowest | One `update`, 95th and slowest | In `update` each second |
|---|---|---|---|---|---|---|---|---|
| 0, first | | 196 | 4.3 | 10.3 | 14.0 | 26.9 | | 0 |
| 0, last | | 186 | 4.1 | 11.4 | 17.2 | 28.0 | | 0 |
| 1 | Smooth | 185 | 4.4 | 11.0 | 15.9 | 24.4 | 1.9 and 3.1 | 24 ms |
| 8 | Smooth | 166 | 4.8 | 11.5 | 16.6 | 21.4 | 4.7 and 11.5 | 105 ms |
| 1 | Fast | 178 | 4.4 | 11.3 | 15.9 | 26.5 | 1.9 and 3.3 | 24 ms |
| 8 | Fast | 160 | 5.1 | 11.9 | 16.3 | 29.6 | 3.0 and 9.2 | 115 ms |

No frame took over 50 ms. `update` runs on the render thread, and lights switched on together update in the same frame. Fast redrew fewer sections than Smooth (362 against 556 a second with 8 lights) but was not faster in this run.

## With other mods

Checked in a real client on 30 December 2026 by a temporary script: first and third person, behind a wall, Nox, walking, a second player, smooth lighting off, and the Fast and Off settings.

| Loader | Mods | Result |
|---|---|---|
| Fabric | Sodium 0.8.15 | Works |
| Fabric, the finished jar | Sodium 0.8.15, Iris 1.8.14-beta.1, Complementary Reimagined 5.10.1 | Works |
| NeoForge 21.1.269 | Sodium 0.8.15 | Works |
| NeoForge 21.1.269 | Sodium 0.8.15, Iris 1.8.14-beta.1, Complementary Reimagined 5.10.1 | Works |

Frame rates from the finished Fabric jar, in the forest scene above but with 10 seconds for each case after a 3 second warm up:

| Mods | No light, first and last | 8 lights, Smooth | Median frame, none and 8 | 99th, 8 lights |
|---|---|---|---|---|
| None | 252 and 251 | 246 | 3.7 and 3.7 ms | 9.3 ms |
| Sodium | 261 and 293 | 271 | 3.4 and 3.3 ms | 9.3 ms |
| Sodium, Iris and the shader pack | 25 and 24 | 24 | 40.5 and 41.2 ms | 64.2 ms |

With no other mods, 8 lit players who each cast Stupefy twice a second and two Maxima balls gave 233 frames a second, against 253 and 255 without light. The slowest frame took 14 ms.

The shader pack is slow on this Mac with or without our light. The table in the section above came from a development run, so don't compare the two.

- LambDynamicLights 4.8.12 runs next to our light on Fabric and NeoForge. A torch in the hand glows, and a wand stays dark until Lumos.
- Sodium 0.8.15 needs NeoForge 21.1.262 or newer, and the project builds with 21.1.217. For a check, set `ORG_GRADLE_PROJECT_neo_version=21.1.269`.
- Iris crashes in `:fabric:runClient`, because Fabric's development name translator can't read one of its mixins. Use a Loom `ClientProductionRunTask`, which runs the finished jar.

## Order

1. Core with tests
2. Lumos and Nox on vanilla, with the state sent to other players (done)
3. Check with Sodium on Fabric and NeoForge, and measure with it (#36, done)
4. Light from spells, Lumos Maxima and Lumos Solem (#38, done)
5. Coloured light

## Risks

- **Chunk redraws can stutter** when running. Fall back to updating less often.
- **The video setting "Chunk Builder: Fully Blocking"** redraws near sections on the main thread, so a moving light will probably stutter with it. Not measured.
- **Optimisation mods change often.** Each needs a check before a release.
- Minecraft's own light code changed a lot after 1.21.1, so step 2 must be redone when the mod moves version.
