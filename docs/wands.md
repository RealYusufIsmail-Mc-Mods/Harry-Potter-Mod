# The 3D wands

A Python generator writes the wand models and textures. Change the generator, not the files it writes. The design is in [design/wands.md](design/wands.md).

```bash
python3 tools/wands/generate.py
python3 -m unittest discover -s tools/wands
```

You need Python 3.9 or newer, numpy and Pillow.

## Files it owns

| File | What it is |
|---|---|
| `common/src/main/resources/assets/harrypottermod/models/item/<id>.json` | The 3D model and how it is held |
| `common/src/main/resources/assets/harrypottermod/textures/item/<id>.png` | The 64x64 texture |
| `wiki/icons/<id>.png` | The wiki's icon |
| `build/wands/preview.png` | A sheet of how it looks in the hand, in a frame, on the ground and in a slot. Not in git |

A wand made here must not also be in `HarryPotterItemModelProvider`, or two files claim one path.

The preview is drawn with vanilla's lighting, but check a change in game too. The first version had dark patches that only the real client showed.

## A wand's data

Each wand is a dictionary in `tools/wands/wand_data.py`, listed in `WANDS`. Lengths are in model units, 16 to a block.

| Field | Means |
|---|---|
| `id` | The item id |
| `seed` | Fixes the grain, so each run gives the same files |
| `rings` | Cross sections from pommel to tip: position, width, x offset, z offset and carving. The last position is the length |
| `grip_centre` | The position that sits in the hand |
| `shaft`, `tip` | Where the knife-cut shaft and the rounded tip begin |
| `twist` | Optional. A spiral carved into the grip: where it starts and ends, how far it leans off centre, turns for each unit and how dark the groove is |
| `wood` | Colours from darkest (0) to lightest (1) |
| `grain` | Grain lines, how far they wander and how dark they are, colour drift, pores, scratches and knots |

The offsets bend the wand. The carving is `GROOVE` (a dark cut with a light lip), `CREST` (a worn high edge) or `PLAIN`. The generator adds sections between rings where the width changes, so the taper doesn't step.

Item models can only turn a box on one axis, so each section is four boxes making an octagon. They turn 22.5 degrees, never 45: Minecraft lights a face by its nearest axis, and at 45 degrees that is a tie, so sections go light or dark at random.
