# Light

Lumos and spell light look as they did in 0.2.0. The engine that draws them was written here and now lives in the shared core: how it works, its limits, the measurements and how it behaves with Sodium and Iris are in [the core's docs/light.md](https://github.com/RealYusufIsmail-Mc-Mods/RealYusufIsmail-Core/blob/main/docs/light.md). This page is what this mod lights with it.

It is drawn on each client only, so monsters can still spawn in the light.

## What this mod lights

| Light | Strength and radius | Fades in and out | How long |
|---|---|---|---|
| Lumos, at the wand tip | 14 and 14, flickering | 300 and 400 ms | While lit and a wand is in hand |
| Flash at the wand tip, for a cast that works | 10 and 6 | 0 and 150 ms | 0.1 s |
| Stupefy and Expelliarmus bolt | 13 and 8 | 0 and 200 ms | Flies at 40 blocks a second |
| Avada Kedavra | 13 and 8 | 0 and 200 ms | While the curse flies |
| Lumos Maxima | 15 and 14 | 200 and 600 ms | While the ball is there |
| Lumos Solem | 15 and 14 | 100 and 500 ms | 1 s |

The numbers and each spell's colour are in `common/.../light/SpellLights`. `client/WandLight` adds the lights, and `light/WandTip` says where a wand ends in first and third person. When swimming or gliding the light is just in front of the face.

- **Who has Lumos on.** The server decides, and sends the whole list of lit players (`LumosPacket`) to everyone when it changes and to a player who joins. Each client empties it when it leaves the world, not at a change of dimension.
- **Spells with no projectile.** The server sends `SpellEffectPacket` with where the bolt went, and the client draws the light, the flash and the effect from it. Avada Kedavra and Lumos Maxima need none, because the client has the entity.
- A caster with Lumos lit gets no flash, and Nox makes none.

## Setting

The spell selector's button cycles Smooth, Fast and Off. The core keeps it, one setting for all our mods, in `config/yusufcore-client.properties`. A `wandLight` setting from 0.2.0 or before is brought over once.
