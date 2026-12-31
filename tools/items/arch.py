"""The arch bricks: the warm haze behind an open cell, the folded brick models and the block state file.

Models face north, as seen from the north, so a viewer's left is high x. The cell names must match
ArchBricksBlock.Cell.
"""

import numpy as np
from PIL import Image

MOD = "harrypottermod"
SIZE = 16
HAZE_FRAMES = 8
HAZE_FRAMETIME = 4
HAZE_COLOURS = ((222, 178, 116), (238, 202, 142), (252, 230, 182))
# waves across, down and over the whole loop, their strength and where they start. Whole numbers, so it tiles
HAZE_WAVES = ((1, 1, 1, 1.0, 0.0), (-1, 2, -1, 0.8, 1.9), (2, 1, 1, 0.7, 4.1), (3, -2, -1, 0.5, 2.6),
              (2, 3, 1, 0.4, 5.3))
CELLS = {"bottom_left": "left", "bottom_middle": "middle", "bottom_right": "right", "middle_left": "left",
         "centre": "middle", "middle_right": "right", "top_left": "top_left", "top_middle": "top_middle",
         "top_right": "top_right", "key_left": None, "key_right": None}
TURNS = {"north": 0, "east": 90, "south": 180, "west": 270}
OPEN = 3
BRICKS = "minecraft:block/bricks"


def haze():
    """The frames under each other, as the game reads an animated texture."""
    y, x, frame = np.meshgrid(np.arange(SIZE), np.arange(SIZE), np.arange(HAZE_FRAMES), indexing="ij")
    value = sum(strength * np.sin(2 * np.pi * (across * x / SIZE + down * y / SIZE + over * frame / HAZE_FRAMES)
                                  + start) for across, down, over, strength, start in HAZE_WAVES)
    value = (value - value.min()) / (value.max() - value.min())
    value = np.round(value * 9) / 9
    stops = np.linspace(0, 1, len(HAZE_COLOURS))
    channels = [np.interp(value, stops, [colour[i] for colour in HAZE_COLOURS]) for i in range(3)]
    pixels = np.stack([*channels, np.full(value.shape, 255.0)], axis=-1).round().astype(np.uint8)
    return Image.fromarray(np.concatenate([pixels[:, :, i] for i in range(HAZE_FRAMES)]))


def animation():
    return {"animation": {"frametime": HAZE_FRAMETIME, "interpolate": True}}


def bricks(shape, folded):
    """What is left of the brick at one stage, as rectangles (x0, y0, x1, y1) seen from the front."""
    size = {1: 11, 2: 6, 3: 2}[folded]
    if shape == "left":
        return [(SIZE - size, 0, SIZE, SIZE)]
    if shape == "right":
        return [(0, 0, size, SIZE)]
    if shape == "middle":
        return [(0, SIZE - size, SIZE, SIZE)] if folded < OPEN else []
    if shape == "top_middle":
        return [(0, SIZE - size, SIZE, SIZE)]
    if folded < OPEN:
        corner = {1: 13, 2: 9}[folded]
        left = [(SIZE - corner, SIZE - corner, SIZE, SIZE)]
    else:
        left = [(0, SIZE - size, SIZE, SIZE), (SIZE - size, 0, SIZE, SIZE - size),
                (SIZE - size - 3, SIZE - size - 3, SIZE - size, SIZE - size)]
    if shape == "top_left":
        return left
    return [(SIZE - x1, y0, SIZE - x0, y1) for x0, y0, x1, y1 in left]


def brick_box(x0, y0, x1, y1):
    edges = {"down": y0 == 0, "up": y1 == SIZE, "west": x0 == 0, "east": x1 == SIZE, "north": True, "south": True}
    faces = {side: {"texture": "#bricks", **({"cullface": side} if edge else {})} for side, edge in edges.items()}
    return {"from": [x0, y0, 0], "to": [x1, y1, SIZE], "faces": faces}


def haze_box():
    face = {"texture": "#haze", "uv": [0, 0, SIZE, SIZE]}
    return {"from": [0, 0, 15.8], "to": [SIZE, SIZE, 15.9], "shade": False,
            "faces": {"north": face, "south": face}}


def model(shape, folded):
    return {"ambientocclusion": False,
            "textures": {"bricks": BRICKS, "haze": f"{MOD}:block/arch_haze", "particle": BRICKS},
            "elements": [haze_box(), *(brick_box(*box) for box in bricks(shape, folded))]}


def models():
    """The models by their path under models/block/."""
    shapes = sorted({shape for shape in CELLS.values() if shape})
    return {f"arch_bricks/{shape}_{folded}": model(shape, folded) for shape in shapes
            for folded in range(1, OPEN + 1)}


def variant(cell, facing, folded):
    if CELLS[cell] is None or folded == 0:
        return {"model": BRICKS}
    turn = TURNS[facing]
    return {"model": f"{MOD}:block/arch_bricks/{CELLS[cell]}_{folded}",
            **({"y": turn, "uvlock": True} if turn else {})}


def block_states():
    return {"variants": {f"cell={cell},facing={facing},folded={folded}": variant(cell, facing, folded)
                         for cell in CELLS for facing in TURNS for folded in range(OPEN + 1)}}
