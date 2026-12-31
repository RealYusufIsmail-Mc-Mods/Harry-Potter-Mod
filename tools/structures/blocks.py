"""Block states, how they join up, what stops a player, and what lets light through.

block_states.json holds the properties of the blocks the pub uses, taken from the data report of Minecraft 1.21.1.
The mod's own blocks are in MOD_BLOCKS and have to match their Java classes.
"""

import json
from pathlib import Path
from typing import NamedTuple

STATES = Path(__file__).resolve().parent / "block_states.json"
MOD = "harrypottermod"
ARCH_CELLS = ["bottom_left", "bottom_middle", "bottom_right", "middle_left", "centre", "middle_right", "top_left",
              "top_middle", "top_right", "key_left", "key_right"]
MOD_BLOCKS = {"arch_bricks": {"properties": {"cell": ARCH_CELLS, "facing": ["north", "south", "west", "east"],
                                             "folded": ["0", "1", "2", "3"]},
                              "default": {"cell": "bottom_middle", "facing": "north", "folded": "0"}}}
TABLE = json.loads(STATES.read_text(encoding="utf-8")) if STATES.exists() else {}
TABLE.update(MOD_BLOCKS)
STEPS = {"north": (0, 0, -1), "south": (0, 0, 1), "west": (-1, 0, 0), "east": (1, 0, 0)}
OPPOSITE = {"north": "south", "south": "north", "west": "east", "east": "west"}
LEFT = {"north": "west", "west": "south", "south": "east", "east": "north"}
JOB_SITES = {"barrel", "blast_furnace", "brewing_stand", "cartography_table", "cauldron", "composter",
             "fletching_table", "grindstone", "lectern", "loom", "smithing_table", "smoker", "stonecutter"}


class State(NamedTuple):
    name: str
    properties: tuple = ()

    def get(self, key, default=None):
        return dict(self.properties).get(key, default)

    def with_(self, **changes):
        return State(self.name, tuple(sorted({**dict(self.properties), **changes}.items())))


AIR = State("air")


def state(text):
    """"oak_stairs[facing=east]" with every other property at its default. An unknown block or value is an error."""
    name, _, rest = text.partition("[")
    if name not in TABLE:
        raise KeyError(f"{name} is not in {STATES.name}")
    entry = TABLE[name]
    properties = dict(entry["default"])
    for part in filter(None, rest.rstrip("]").split(",")):
        key, value = part.split("=")
        if value not in entry["properties"].get(key, ()):
            raise ValueError(f"{name} has no {key}={value}")
        properties[key] = value
    return State(name, tuple(sorted(properties.items())))


def is_stairs(block):
    return block.name.endswith("_stairs")


def is_slab(block):
    return block.name.endswith("_slab")


def is_pane(block):
    return block.name.endswith("_pane") or block.name == "iron_bars"


def is_wall(block):
    return block.name.endswith("_wall")


def is_fence(block):
    return block.name.endswith("_fence")


def is_trapdoor(block):
    return block.name.endswith("_trapdoor")


def is_door(block):
    return block.name.endswith("_door")


FULL = {"andesite", "arch_bricks", "bricks", "coarse_dirt", "cobblestone", "cracked_stone_bricks", "dark_oak_log",
        "dark_oak_planks", "deepslate_bricks", "deepslate_tiles", "diorite", "dirt", "gravel",
        "mossy_cobblestone", "mud_bricks", "mushroom_stem", "smooth_stone", "spruce_planks", "stone_bricks",
        "stripped_dark_oak_log", "stripped_spruce_log"}


def sturdy(block, side):
    """Whether that face of a block is a whole square, which panes, fences and walls join."""
    if block.name in FULL:
        return True
    if is_slab(block):
        return block.get("type") == "double"
    if is_stairs(block):
        return block.get("facing") == side and block.get("shape") == "straight"
    return False


def at(grid, pos, side):
    return grid.get(tuple(a + b for a, b in zip(pos, STEPS[side])), AIR)


def stair_shape(grid, pos, block):
    facing, half = block.get("facing"), block.get("half")

    def across(other):
        return other.get("facing") not in (facing, OPPOSITE[facing])

    def free(side):
        other = at(grid, pos, side)
        return not is_stairs(other) or other.get("facing") != facing or other.get("half") != half

    ahead = at(grid, pos, facing)
    if is_stairs(ahead) and ahead.get("half") == half and across(ahead) and free(OPPOSITE[ahead.get("facing")]):
        return "outer_left" if ahead.get("facing") == LEFT[facing] else "outer_right"
    behind = at(grid, pos, OPPOSITE[facing])
    if is_stairs(behind) and behind.get("half") == half and across(behind) and free(behind.get("facing")):
        return "inner_left" if behind.get("facing") == LEFT[facing] else "inner_right"
    return "straight"


def joins(block, other, side):
    back = OPPOSITE[side]
    if is_pane(block):
        return is_pane(other) or is_wall(other) or sturdy(other, back)
    if is_fence(block):
        return is_fence(other) or sturdy(other, back)
    return is_wall(other) or is_pane(other) or sturdy(other, back)


def connected(grid, pos, block):
    """The state the game would give this block next to these neighbours."""
    if is_stairs(block):
        return block.with_(shape=stair_shape(grid, pos, block))
    if is_pane(block) or is_fence(block):
        return block.with_(**{side: str(joins(block, at(grid, pos, side), side)).lower() for side in STEPS})
    if is_wall(block):
        sides = {side: joins(block, at(grid, pos, side), side) for side in STEPS}
        above = grid.get((pos[0], pos[1] + 1, pos[2]), AIR)
        straight = {side for side, joined in sides.items() if joined} in ({"north", "south"}, {"east", "west"})
        height = "tall" if above.name in FULL else "low"
        return block.with_(up=str(not straight).lower(),
                           **{side: height if joined else "none" for side, joined in sides.items()})
    return block


def connect(grid):
    """Stairs first, because what they join depends on their shape."""
    for wanted in (is_stairs, lambda block: not is_stairs(block)):
        for pos, block in list(grid.items()):
            if wanted(block):
                grid[pos] = connected(grid, pos, block)


FULL_BOX = (0, 0, 0, 16, 16, 16)


def side_box(side, width, y0, y1, thick=16):
    """A strip from the middle of the block out to one side."""
    low, high = 8 - width / 2, 8 + width / 2
    return {"north": (low, y0, 0, high, y1, 8), "south": (low, y0, 8, high, y1, 16),
            "west": (0, y0, low, 8, y1, high), "east": (8, y0, low, 16, y1, high)}[side]


def face_slab(side, thick):
    """A thin panel against one side of the block."""
    return {"north": (0, 0, 0, 16, 16, thick), "south": (0, 0, 16 - thick, 16, 16, 16),
            "west": (0, 0, 0, thick, 16, 16), "east": (16 - thick, 0, 0, 16, 16, 16)}[side]


def stair_boxes(block):
    facing, shape, top = block.get("facing"), block.get("shape"), block.get("half") == "top"
    y0, y1 = (0, 8) if top else (8, 16)
    base = (0, 8, 0, 16, 16, 16) if top else (0, 0, 0, 16, 8, 16)
    xz = {"north": (0, 0, 16, 8), "south": (0, 8, 16, 16), "west": (0, 0, 8, 16), "east": (8, 0, 16, 16)}

    def quarter(a, b):
        return (max(xz[a][0], xz[b][0]), y0, max(xz[a][1], xz[b][1]), min(xz[a][2], xz[b][2]), y1,
                min(xz[a][3], xz[b][3]))

    def half(side):
        x0, z0, x1, z1 = xz[side]
        return (x0, y0, z0, x1, y1, z1)

    turn = LEFT[facing] if shape.endswith("left") else OPPOSITE[LEFT[facing]]
    if shape == "straight":
        return [base, half(facing)]
    if shape.startswith("outer"):
        return [base, quarter(facing, turn)]
    return [base, half(facing), quarter(OPPOSITE[facing], turn)]


def boxes(block):
    """What a player bumps into, in sixteenths of a block. Doors are open: a player opens them."""
    name = block.name
    if name == "air" or is_door(block) or name.endswith(("_pressure_plate", "_hanging_sign")):
        return []
    if name == "jigsaw":
        raise ValueError("replace the jigsaw by its final state first")
    if is_stairs(block):
        return stair_boxes(block)
    if is_slab(block):
        return [{"bottom": (0, 0, 0, 16, 8, 16), "top": (0, 8, 0, 16, 16, 16), "double": FULL_BOX}[block.get("type")]]
    if is_fence(block) or is_wall(block):
        width = 4 if is_fence(block) else 6
        post = (6, 0, 6, 10, 24, 10) if is_fence(block) else (4, 0, 4, 12, 24, 12)
        return [post] + [side_box(side, width, 0, 24) for side in STEPS if block.get(side) not in ("false", "none")]
    if is_pane(block):
        return [(7, 0, 7, 9, 16, 9)] + [side_box(side, 2, 0, 16) for side in STEPS if block.get(side) == "true"]
    if is_trapdoor(block):
        if block.get("open") == "true":
            return [face_slab(OPPOSITE[block.get("facing")], 3)]
        return [(0, 13, 0, 16, 16, 16) if block.get("half") == "top" else (0, 0, 0, 16, 3, 16)]
    if name.endswith("_carpet"):
        return [(0, 0, 0, 16, 1, 16)]
    if name.endswith("_bed"):
        return [(0, 0, 0, 16, 9, 16)]
    if name == "candle":
        return [(5, 0, 5, 11, 6, 11)]
    if name == "lantern":
        return [(5, 1, 5, 11, 10, 11) if block.get("hanging") == "true" else (5, 0, 5, 11, 9, 11)]
    if name == "flower_pot":
        return [(5, 0, 5, 11, 6, 11)]
    return [FULL_BOX]


def light(block):
    """The block light a block gives."""
    if block.name in ("campfire", "lantern"):
        return 15 if block.get("lit", "true") == "true" else 0
    if block.name == "candle" and block.get("lit") == "true":
        return 3 * int(block.get("candles"))
    return 0


def opaque(block):
    """Stops light. Stairs, slabs and other part blocks count as solid, so the result is never too bright."""
    return (block.name in FULL or is_stairs(block) or is_slab(block)
            or block.name in ("composter", "cauldron"))


def light_map(grid, size):
    levels = {}
    front = {pos: light(block) for pos, block in grid.items() if light(block)}
    while front:
        levels.update(front)
        spread = {}
        for (x, y, z), level in front.items():
            for dx, dy, dz in ((1, 0, 0), (-1, 0, 0), (0, 1, 0), (0, -1, 0), (0, 0, 1), (0, 0, -1)):
                pos = (x + dx, y + dy, z + dz)
                if not all(-1 <= value <= limit for value, limit in zip(pos, size)):
                    continue
                if level - 1 > levels.get(pos, 0) and not opaque(grid.get(pos, AIR)):
                    spread[pos] = max(spread.get(pos, 0), level - 1)
        front = spread
    return levels
