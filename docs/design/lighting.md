# Light engine

Status: agreed 30 December 2026, not built.

## Today

Lumos makes no light. It relies on another mod, LambDynamicLights, and the wands are registered there as always lit: any held wand glows at level 14 whether or not Lumos is on. That mod has no Forge version.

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

**Core.** A list of lights in `common`, each with a position, radius, strength, colour and fade. Every frame it works out where they are. For each one it spreads light outwards through open blocks, about 14 blocks at most, and gives every block a brightness. This part has no drawing code, so it can be tested without the game window.

**Drawing, step 1: block light.** When Minecraft draws a block it asks `LevelRenderer.getLightColor` how bright it is. We answer with our light when it is brighter, do the same for entities and the held item, and redraw the chunk sections the light touches.

- Sodium, a widely used performance mod, asks the same method. This was checked in its 1.21.1 source, but not yet in game.
- The light is the normal torch colour. Sodium also rounds it to 15 steps.
- Redrawing chunk sections is the main cost.

**Drawing, step 2: coloured light.** A shader adds smooth, coloured light on top for each pixel, with no chunk redraws. It turns itself off when Sodium or an Iris shader pack replaces Minecraft's shaders, and step 1 keeps working.

## Choices

- **Our own code.** LambDynamicLights describes its method publicly, and step 1 uses the same known idea. Don't copy its code: its licence is a custom one. What is new here is that walls stop the light, and the colour in step 2.
- **Not Veil.** It already does coloured lights, but has no Forge version and needs extra mods to work with shader packs.
- **Only visual at first.** Monsters can still spawn in the light, because the server doesn't know about it.
- **LambDynamicLights support is removed** once step 1 works, so wands stop glowing all the time.

## Limits to hold

- 60 frames a second or better with 8 lights moving, measured on this Mac
- At most one update of the same light every 50 ms, and none when it hasn't moved
- Settings: off, fast, smooth

## Order

1. Core with tests
2. Lumos and Nox on vanilla, with the state sent to other players
3. Check with Sodium on Fabric and NeoForge, and measure
4. Light from spells, Lumos Maxima
5. Coloured light

## Risks

- **Chunk redraws can stutter** when running. Fall back to updating less often.
- **Optimisation mods change often.** Each needs a check before a release.
- Minecraft's own light code changed a lot after 1.21.1, so step 2 must be redone when the mod moves version.
