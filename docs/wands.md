# The 3D wands

A Python generator writes the wand models and textures. Change the generator, not the files it writes. The design is in [design/wands.md](design/wands.md).

```bash
python3 tools/wands/generate.py
python3 tools/wands/generate.py elder_wand --no-sheets
python3 -m unittest discover -s tools/wands
```

You need Python 3.9 or newer, numpy and Pillow. A full run takes a few minutes, mostly to draw the sheets. Name one or more wands to make only those, and add `--no-sheets` to skip the sheets.

## Files it owns

| File | What it is |
|---|---|
| `common/src/main/resources/assets/harrypottermod/models/item/<id>.json` | The 3D model and how it is held |
| `common/src/main/resources/assets/harrypottermod/textures/item/<id>.png` | The 64x64 texture |
| `wiki/icons/<id>.png` | The wiki's icon |
| `build/wands/<id>.png` | A sheet of how one wand looks in the hand, in a frame, on the ground and in a slot. Not in git |
| `build/wands/preview.png` | All the wands side by side, their grips, and their shapes 32 pixels tall in black. Not in git |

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
| `curve` | Optional. A bow on top of the offsets: how far, in `x` and `z`, the middle stands out from the two ends |
| `stems` | Optional. Two stems wound round each other: where they start and end, how far off centre, thickness as a part of the ring width, turns for each unit, how dark the crease between them is, and how much the thickness varies (`uneven`) |
| `nodes` | Optional, with `stems`. Leaf scars: position, which stem (0 or 1), length and how far each stands out |
| `thorns` | Optional. Thorn stubs: position, which way it points (`+x`, `-x`, `+z` or `-z`), how far and how thick |
| `swells` | Optional. Swellings that grow out of one side, with a dark crack around each: position, angle around the wand (0 to 1), length and how far it stands out |
| `chips` | Optional. Wood missing from one side: position, angle around, length, width of the pale mark and depth of the cut |
| `thread` | Optional. Thread wound round the grip: where, the gap between turns, its colours, and optionally a loose end (position, side as 1 or -1, length) |
| `knife` | Optional. How strong the knife cuts along the shaft are, 1 by default and 0 for smooth wood |
| `slot` | Optional. Multipliers for the thickness and length in an inventory slot, for a wand that is too faint or too wide there |
| `wood` | Colours from darkest (0) to lightest (1) |
| `moss` | Optional. A second set of colours that shows in patches, and `amount`, how much of the wand it covers |
| `grain` | Grain lines, how far they wander and how dark they are, colour drift, pores, scratches and knots |

`rings(...)` in the data file is a short way to write rows that have no offset or carving.

The offsets bend the wand. The carving is `GROOVE` (a dark cut with a light lip), `CREST` (a worn high edge) or `PLAIN`. The generator adds sections between rings where the width changes, so the taper doesn't step.

Item models can only turn a box on one axis, so each section is four boxes making an octagon. They turn 22.5 degrees, never 45: Minecraft lights a face by its nearest axis, and at 45 degrees that is a tie, so sections go light or dark at random.

Thorns and the loose thread end are only as big as their boxes, so they can point four ways at most. A test keeps each wand under twice the boxes of the Phoenix Wand, and another checks that no two silhouettes are alike.

## Where the light and spells start

`light/WandTip.java` holds the tip of each wand for first person, third person and crouching. The left arm is the mirror. A wand with no entry uses the Phoenix Wand's numbers. A generator test works out each tip from the model's display transforms, so after changing a shape or a hold, run the tests and copy the numbers from the failure.

The tip is where the wand rests. While the arm swings during a cast, the wand moves and the effect doesn't.
