"""The Leaky Cauldron as data. x runs across the front, y up, z from the street to the back of the yard."""

import zlib

import blocks
from nbt import Byte, Float

SIZE = (13, 12, 18)
DATA_VERSION = 3955
ENTRANCE = (8, 1, 0)
TOM = (3, 2, 6)
TOM_YAW = -90.0
YARD_WALL_Z = 16
YARD_WALL = [(x, y, YARD_WALL_Z) for x in range(1, 12) for y in range(2, 6)]
YARD_WALL_CENTRE = (6, 2, YARD_WALL_Z)
# the wall faces north. Its left is high x, seen from the yard
ARCH = {(x, y, YARD_WALL_Z): f"{row}_{side}" for x, side in ((7, "left"), (6, "middle"), (5, "right"))
        for y, row in ((2, "bottom"), (3, "middle"), (4, "top"))}
ARCH[6, 3, YARD_WALL_Z] = "centre"
# three up and two across from the bin
KEY = (4, 5, YARD_WALL_Z)
BIN = (2, 2, 15)


def chance(x, y, z, salt=""):
    """0 to 99, always the same for one place."""
    return zlib.crc32(f"{x},{y},{z}{salt}".encode()) % 100


def span(low, high):
    return range(low, high + 1)


class Plan:
    def __init__(self):
        self.blocks = {}
        self.block_nbt = {}

    def put(self, x, y, z, state):
        if not all(0 <= value < size for value, size in zip((x, y, z), SIZE)):
            raise ValueError(f"{(x, y, z)} is outside the template")
        self.blocks[x, y, z] = blocks.state(state)

    def box(self, xs, ys, zs, state):
        xs, ys, zs = (axis if isinstance(axis, (range, tuple)) else (axis,) for axis in (xs, ys, zs))
        for x in xs:
            for y in ys:
                for z in zs:
                    self.put(x, y, z, state(x, y, z) if callable(state) else state)

    def air(self, xs, ys, zs):
        for x in xs:
            for y in ys:
                for z in zs:
                    if (x, y, z) not in self.blocks:
                        self.put(x, y, z, "air")


def old_brick(x, y, z):
    roll = chance(x, y, z, "brick")
    damp = 32 if y <= 2 else 14
    return "mud_bricks" if roll < damp else "bricks"


def stone_floor(x, y, z):
    roll = chance(x, y, z, "floor")
    if roll < 18:
        return "cracked_stone_bricks"
    if roll < 30:
        return "cobblestone"
    return "andesite" if roll < 40 else "stone_bricks"


def plaster(x, y, z):
    roll = chance(x, y, z, "plaster")
    return "diorite" if roll < 10 else "mushroom_stem"


def slate(x, y, z):
    return "deepslate_bricks" if chance(x, y, z, "slate") < 12 else "deepslate_tiles"


def slate_stair(facing, half="bottom"):
    def pick(x, y, z):
        kind = "deepslate_brick" if chance(x, y, z, "slate") < 12 else "deepslate_tile"
        return f"{kind}_stairs[facing={facing},half={half}]"
    return pick


def yard_floor(x, y, z):
    roll = chance(x, y, z, "yard")
    if roll < 14:
        return "mossy_cobblestone"
    if roll < 22:
        return "coarse_dirt"
    return "gravel" if roll < 32 else "andesite" if roll < 40 else "cobblestone"


def ground(plan):
    plan.box(span(1, 11), 0, span(0, 16), "dirt")
    for x in span(1, 11):
        for z in span(0, 16):
            if x in (1, 11) or z in (0, 1, 10, 16):
                plan.put(x, 0, z, "cobblestone")
    plan.box(span(1, 11), 1, span(1, 10), "bricks")
    plan.box(span(2, 10), 1, span(2, 9), stone_floor)
    plan.box(span(2, 3), 1, span(4, 9), "spruce_planks")
    plan.put(6, 1, 10, "stone_bricks")


def ground_walls(plan):
    plan.box(1, span(2, 4), span(2, 9), old_brick)
    plan.box(11, span(2, 4), span(2, 9), old_brick)
    plan.box(span(2, 10), span(2, 4), 10, old_brick)
    for x, z in ((1, 1), (11, 1), (1, 10), (11, 10)):
        plan.box(x, span(2, 4), z, "dark_oak_log")
    for y in (2, 3):
        plan.put(6, y, 10, f"spruce_door[facing=north,hinge=left,half={'lower' if y == 2 else 'upper'}]")
    plan.put(6, 4, 10, "stripped_dark_oak_log[axis=x]")
    for x in (5, 7):
        plan.box(x, span(2, 4), 10, "stripped_dark_oak_log")
    for x in (3, 9):
        plan.put(x, 3, 10, "glass_pane")
    plan.put(1, 3, 6, "glass_pane")
    for z in (2, 8):
        plan.put(11, 3, z, "glass_pane")


def shop_front(plan):
    plan.box(span(2, 10), span(2, 4), 1, "dark_oak_planks")
    for x in (7, 10):
        plan.box(x, span(2, 4), 1, old_brick)
    for x in (2, 6, 9):
        plan.box(x, span(2, 4), 1, "stripped_spruce_log")
    plan.put(10, 3, 1, "brown_stained_glass_pane")
    for y in (2, 3):
        plan.put(8, y, 1, f"dark_oak_door[facing=south,hinge=right,half={'lower' if y == 2 else 'upper'}]")
    plan.put(8, 4, 1, "brown_stained_glass_pane")
    plan.box(span(3, 5), span(2, 3), 1, "air")
    plan.box(span(3, 5), span(2, 3), 0, "brown_stained_glass_pane")
    for x in (2, 6):
        plan.box(x, span(2, 3), 0, "stripped_spruce_log")
    plan.box(span(2, 6), 1, 0, "bricks")
    plan.box(span(2, 6), 4, 0, "dark_oak_stairs[facing=south]")
    for x in (1, 11):
        plan.put(x, 4, 0, "dark_oak_stairs[facing=south,half=top]")
    plan.put(*ENTRANCE, "jigsaw[orientation=north_up]")
    plan.block_nbt[ENTRANCE] = {
        "id": "minecraft:jigsaw",
        "name": "minecraft:street",
        "target": "minecraft:street",
        "pool": "minecraft:empty",
        "final_state": "minecraft:stone_brick_stairs[facing=south,half=bottom,shape=straight,waterlogged=false]",
        "joint": "aligned",
    }


def sign(plan):
    plan.put(7, 4, 0, "lantern[hanging=true]")
    plan.put(8, 4, 0, "cauldron")
    plan.put(9, 4, 0, "spruce_hanging_sign[rotation=8]")
    plan.block_nbt[9, 4, 0] = {
        "id": "minecraft:hanging_sign",
        "is_waxed": Byte(1),
        "front_text": sign_text("The Leaky", "Cauldron"),
        "back_text": sign_text("The Leaky", "Cauldron"),
    }


def sign_text(first, second):
    return {
        "has_glowing_text": Byte(0),
        "color": "black",
        "messages": ['""', f'"{first}"', f'"{second}"', '""'],
    }


def first_floor(plan):
    plan.box(span(1, 11), 5, span(1, 10), "spruce_planks")
    for z in (3, 7, 10):
        plan.box(span(2, 10), 5, z, "stripped_dark_oak_log[axis=x]")
    plan.box(span(1, 11), 5, 0, "stripped_dark_oak_log[axis=x]")


def upper_walls(plan):
    plan.box(span(1, 11), span(6, 7), 0, plaster)
    plan.box(span(2, 10), span(6, 7), 10, plaster)
    plan.box(1, span(6, 7), span(1, 9), plaster)
    plan.box(11, span(6, 7), span(1, 9), plaster)
    for x in (1, 5, 11):
        plan.box(x, span(6, 7), 0, "dark_oak_log")
    for z in (4, 7, 10):
        for x in (1, 11):
            plan.box(x, span(6, 7), z, "dark_oak_log")
    for x in (4, 8):
        plan.box(x, span(6, 7), 10, "stripped_dark_oak_log")
    plan.box(3, span(6, 7), 0, "glass_pane")
    for x in (7, 9):
        plan.box(x, span(6, 7), 0, "glass_pane")
    plan.put(8, 6, 0, "stripped_dark_oak_log")
    plan.put(8, 7, 0, "stripped_dark_oak_log")
    for x in (1, 11):
        for z in (2, 8):
            plan.put(x, 7, z, "glass_pane")
    plan.box(span(5, 6), 7, 10, "glass_pane")


def roof(plan):
    """A tall gable that faces the street on one side, a low roof that runs across on the other."""
    for z in span(0, 10):
        edge = z in (0, 10)
        for x, y in ((6, 9), (7, 10)):
            plan.put(x, y, z, slate_stair("east")(x, y, z))
        for x, y in ((9, 10), (10, 9), (11, 8), (12, 7)):
            plan.put(x, y, z, slate_stair("west")(x, y, z))
        plan.put(5, 8, z, slate_stair("east")(5, 8, z) if edge else slate(5, 8, z))
        plan.put(8, 11, z, "deepslate_tile_slab")
    for z in (0, 10):
        plan.box(span(6, 10), 8, z, "stripped_dark_oak_log[axis=x]")
        plan.box(span(7, 9), 9, z, plaster)
        plan.put(8, 10, z, "dark_oak_log")
        plan.put(8, 9, z, "glass_pane")
    for x in span(0, 4):
        plan.put(x, 8, 0, slate_stair("south")(x, 8, 0))
        plan.put(x, 8, 10, slate_stair("north")(x, 8, 10))
    for x in span(0, 5):
        plan.box(x, 9, (1, 2, 8, 9), "deepslate_tile_slab")
        plan.put(x, 9, 3, slate_stair("south")(x, 9, 3))
        plan.put(x, 9, 7, slate_stair("north")(x, 9, 7))
        plan.box(x, 10, span(4, 6), "deepslate_tile_slab")
    plan.box(1, 8, span(1, 9), plaster)
    plan.box(1, 9, span(4, 6), plaster)


def chimney(plan):
    plan.box(12, span(0, 3), span(4, 6), old_brick)
    plan.put(12, 4, 4, "brick_stairs[facing=south]")
    plan.put(12, 4, 6, "brick_stairs[facing=north]")
    plan.box(12, span(4, 8), 5, old_brick)
    plan.put(12, 9, 5, "bricks")
    plan.put(12, 9, 6, "brick_stairs[facing=north,half=top]")
    plan.put(12, 10, 5, "brick_stairs[facing=north]")
    plan.put(12, 10, 6, "bricks")
    plan.put(12, 11, 6, "campfire[facing=north,lit=true]")

def fireplace(plan):
    plan.box(11, span(2, 4), span(3, 8), lambda x, y, z: "glass_pane" if (y, z) == (3, 8) else old_brick(x, y, z))
    for z in (4, 7):
        plan.box(10, span(2, 3), z, old_brick)
    plan.box(10, 4, span(4, 7), "bricks")
    plan.box(9, 1, span(4, 7), "smooth_stone")
    for z in (5, 6):
        plan.put(10, 2, z, "campfire[facing=west,lit=true]")
    plan.put(10, 3, 5, "cauldron")
    plan.box(9, 4, span(4, 7), "brick_stairs[facing=east,half=top]")
    plan.box(10, span(6, 8), 5, "bricks")


def bar(plan):
    plan.box(2, 2, span(4, 9), "stripped_spruce_log[axis=x]")
    for z in (4, 5, 8, 9):
        plan.put(2, 3, z, "stripped_spruce_log[axis=x]")
    plan.put(2, 3, 6, "flower_pot")
    plan.put(2, 3, 7, "candle[candles=3,lit=true]")
    plan.box(2, 4, span(4, 9), "spruce_trapdoor[facing=east,half=bottom,open=true]")
    plan.box(4, 2, span(4, 8), "dark_oak_stairs[facing=west,half=top]")
    plan.put(2, 2, 3, "stripped_spruce_log")
    plan.put(3, 2, 3, "dark_oak_stairs[facing=south,half=top]")
    plan.put(4, 2, 3, "stripped_dark_oak_log")
    plan.box(4, span(3, 4), 3, "dark_oak_fence")
    plan.put(2, 3, 3, "candle[candles=2,lit=true]")
    plan.put(4, 3, 5, "candle[candles=1,lit=true]")
    plan.put(4, 3, 8, "flower_pot")
    plan.put(4, 4, 6, "lantern[hanging=true]")


def chair(plan, x, y, z, back):
    plan.put(x, y, z, f"spruce_stairs[facing={back}]")


def round_table(plan, x, y, z):
    plan.put(x, y, z, "dark_oak_fence")
    plan.put(x, y + 1, z, "dark_oak_pressure_plate")


def candle_table(plan, x, y, z, candles):
    plan.put(x, y, z, "spruce_slab[type=top]")
    plan.put(x, y + 1, z, f"candle[candles={candles},lit=true]")


def furniture(plan):
    candle_table(plan, 4, 2, 1, 3)
    chair(plan, 3, 2, 1, "west")
    chair(plan, 5, 2, 1, "east")
    round_table(plan, 10, 2, 2)
    chair(plan, 9, 2, 2, "west")
    candle_table(plan, 7, 2, 5, 2)
    chair(plan, 7, 2, 4, "north")
    chair(plan, 7, 2, 6, "south")
    candle_table(plan, 9, 2, 8, 3)
    chair(plan, 8, 2, 8, "west")
    chair(plan, 10, 2, 8, "east")
    chair(plan, 10, 2, 3, "north")


def stairs(plan):
    for step in range(4):
        x, y = 7 + step, 2 + step
        plan.put(x, y, 9, "spruce_stairs[facing=east]")
        if step:
            plan.box(x, span(2, y - 1), 9, "dark_oak_planks")
    plan.box(span(7, 9), 5, 9, "air")


def upstairs(plan):
    plan.box(span(6, 9), 6, 8, "spruce_fence")
    plan.put(6, 6, 9, "spruce_fence")
    for z in (2, 6):
        plan.put(2, 6, z, "red_bed[facing=west,part=head]")
        plan.put(3, 6, z, "red_bed[facing=west,part=foot]")
        plan.block_nbt[2, 6, z] = {"id": "minecraft:bed"}
        plan.block_nbt[3, 6, z] = {"id": "minecraft:bed"}
    plan.box(span(2, 3), span(6, 7), 4, "spruce_planks")
    plan.box(4, span(6, 7), 4, "stripped_dark_oak_log")
    candle_table(plan, 2, 6, 3, 1)
    candle_table(plan, 2, 6, 7, 2)
    candle_table(plan, 9, 6, 2, 1)
    chair(plan, 9, 6, 3, "south")
    chair(plan, 8, 6, 2, "west")
    plan.box(span(2, 3), span(6, 7), 9, "stripped_spruce_log")
    plan.box(span(2, 3), span(6, 7), 8, "spruce_trapdoor[facing=north,half=bottom,open=true]")
    plan.box(span(5, 7), 6, span(3, 6), "brown_carpet")
    plan.box(span(6, 10), 8, 4, "dark_oak_slab[type=top]")
    plan.box(span(6, 10), 8, 7, "dark_oak_slab[type=top]")
    plan.box(span(2, 4), 8, 7, "dark_oak_slab[type=top]")
    plan.put(4, 9, 5, "lantern[hanging=true]")
    plan.put(8, 10, 5, "lantern[hanging=true]")


def yard(plan):
    plan.box(span(2, 10), 1, span(11, 15), yard_floor)
    for x in (1, 11):
        plan.box(x, 1, span(11, 15), "bricks")
        for z in span(11, 15):
            plan.box(x, span(2, 3), z, old_brick)
            if chance(x, 4, z, "top") < 60:
                plan.put(x, 4, z, "brick_wall" if chance(x, 4, z, "cap") < 45 else old_brick(x, 4, z))
    plan.box(span(1, 11), 1, YARD_WALL_Z, "bricks")
    for x, y, z in YARD_WALL:
        plan.put(x, y, z, "bricks")
    for pos, cell in {**ARCH, KEY: "key_right"}.items():
        plan.put(*pos, f"arch_bricks[cell={cell},facing=north]")
    for x, z in ((1, 12), (11, 14)):
        plan.put(x, 4, z, "bricks")
        plan.put(x, 5, z, "lantern")
    plan.put(*BIN, "composter")
    plan.box(span(5, 7), 4, 11, "dark_oak_slab")
    plan.put(5, 3, 11, "lantern[hanging=true]")


def clear_space(plan):
    """Air, so that the game removes any ground inside. Places that are left out keep what was there."""
    plan.air(span(1, 11), span(1, 4), (0,))
    plan.air(span(2, 10), span(2, 4), span(1, 9))
    plan.air(span(2, 10), span(6, 7), span(1, 9))
    plan.air(span(2, 4), (8,), span(1, 9))
    plan.air(span(2, 5), (9,), span(4, 6))
    plan.air(span(6, 10), (8,), span(1, 9))
    plan.air(span(7, 9), (9,), span(1, 9))
    plan.air((8,), (10,), span(1, 9))
    plan.air(span(2, 10), span(2, 7), span(11, 15))


def build():
    plan = Plan()
    for part in (ground, ground_walls, shop_front, sign, first_floor, upper_walls, roof, chimney, fireplace, bar,
                 furniture, stairs, upstairs, yard, clear_space):
        part(plan)
    blocks.connect(plan.blocks)
    return plan


def entities():
    x, y, z = TOM
    return [{
        "pos": [x + 0.5, float(y), z + 0.5],
        "blockPos": [x, y, z],
        "nbt": {"id": "harrypottermod:tom", "Rotation": [Float(TOM_YAW), Float(0.0)], "PersistenceRequired": Byte(1)},
    }]


def template():
    plan = build()
    palette, numbers, out = [], {}, []
    for pos in sorted(plan.blocks, key=lambda p: (p[1], p[2], p[0])):
        state = plan.blocks[pos]
        if state not in numbers:
            numbers[state] = len(palette)
            namespace = blocks.MOD if state.name in blocks.MOD_BLOCKS else "minecraft"
            entry = {"Name": f"{namespace}:{state.name}"}
            if state.properties:
                entry["Properties"] = dict(state.properties)
            palette.append(entry)
        block = {"pos": list(pos), "state": numbers[state]}
        if pos in plan.block_nbt:
            block["nbt"] = plan.block_nbt[pos]
        out.append(block)
    return {"DataVersion": DATA_VERSION, "size": list(SIZE), "palette": palette, "blocks": out, "entities": entities()}
