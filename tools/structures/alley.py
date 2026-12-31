"""Diagon Alley as data, in world coordinates. The street runs south (+z) from the arch to Gringotts.

Each shop is drawn in its own frame: u runs south along the street, y is the world height and d goes into the
building. d below 0 is over the street.
"""

import json
import math
import zlib

import blocks
import nbt

FEET = 65
GROUND = FEET - 1
BOARD = 69
UPSTAIRS = 70
ARCH = (0, FEET, -25)
ARRIVAL = (0, FEET, -23)
ENTRANCES = ((-3, FEET, -21), (3, FEET, -21))
LANE = range(-19, 92, 5)
NAMESPACE = "harrypottermod"
SQUARE = range(27, 48)
SQUARE_MIDDLE = 37
BANK = "GRINGOTTS"
BANK_INK = ((240, 236, 224), (92, 58, 8))


def shop(name, side, z, width, depth, offset, colour, **look):
    return dict(name=name, side=side, z=z, width=width, depth=depth, offset=offset, colour=colour, **look)


SHOPS = [
    shop("Potage's Cauldrons", "west", -17, 11, 12, 0, "oak", front="bricks", pillar="stone_bricks",
         walls=("mushroom_stem", "white_terracotta"), trim="spruce", roof=("gable", "deepslate_tile"), floors=2,
         floor="stone_bricks", stairs=True, shutters="spruce", door="right",
         goods=("copper_block", "cut_copper"), ink=((60, 60, 66), (255, 176, 84)),
         jut=(-1, -2), crooked=True, room="workshop"),
    shop("Eeylops Owls", "west", -6, 9, 11, 2, "spruce", front="spruce_planks", pillar="stripped_spruce_log",
         walls=("orange_terracotta", "yellow_terracotta"), trim="spruce", roof=("mansard", "brick"), floors=1,
         floor="coarse_dirt", door="mid", goods=("hay_block",), ink=((92, 58, 30), (255, 240, 205)),
         jut=(-2,), knee=2),
    shop("Flourish & Blotts", "west", 3, 13, 13, 4, "warped", front="warped_planks", pillar="stripped_warped_stem", inner="spruce",
         walls=("white_terracotta", "mushroom_stem"), trim="warped", roof=("side", "oxidized_cut_copper"), floors=2,
         floor="spruce_planks", stairs=True, flowers=True, shutters="warped", door="mid",
         goods=("bookshelf",), ink=((18, 70, 66), (250, 232, 180)),
         jut=(-1, -1), knee=1, pitch=2, rug="red", room="study"),
    shop("Madam Malkin's", "west", 16, 11, 12, 1, "crimson", front="purpur_block", pillar="purpur_pillar",
         walls=("magenta_terracotta", "white_terracotta"), trim="crimson", roof=("gable", "nether_brick"), floors=1,
         floor="dark_oak_planks", stairs=True, awning=("purple", "magenta"), door="left",
         goods=("purple_wool", "black_wool", "blue_wool", "red_wool"), ink=((74, 30, 96), (250, 214, 255)),
         jut=(-2,), knee=0, rug="purple", room="sewing"),
    shop("Ollivanders", "west", 48, 9, 13, -3, "dark_oak", front="dark_oak_planks", pillar="stripped_dark_oak_log",
         walls=("brown_terracotta", "black_terracotta"), trim="dark_oak", roof=("gable", "deepslate_tile"), floors=2,
         floor="dark_oak_planks", stairs=True, door="right", glass="brown_stained_glass_pane",
         goods=("red_wool",), ink=((20, 14, 12), (232, 188, 84)),
         jut=(-1, -2), knee=2, crooked=True, room="workshop"),
    shop("Quality Quidditch", "west", 57, 13, 12, -1, "mangrove", front="mangrove_planks", inner="spruce",
         pillar="stripped_mangrove_log", walls=("yellow_terracotta", "white_terracotta"), trim="mangrove",
         roof=("side", "brick"), floors=2, floor="spruce_planks", stairs=True, awning=("red", "yellow"),
         shutters="mangrove", door="mid", goods=("hay_block", "red_wool", "yellow_wool"),
         ink=((140, 22, 26), (255, 214, 96)),
         jut=(-1, -2), knee=0, rug="red", room="store"),
    shop("Slug & Jiggers", "west", 70, 11, 11, 0, "jungle", front="mossy_stone_bricks", pillar="stripped_jungle_log",
         walls=("green_terracotta", "lime_terracotta"), trim="dark_oak", roof=("gable", "mud_brick"), floors=1,
         floor="stone_bricks", door="left", glass="lime_stained_glass_pane",
         goods=("melon", "moss_block", "nether_wart_block"), ink=((22, 60, 40), (226, 240, 180)),
         jut=(-1,), knee=3),
    shop("Scribbulus", "west", 81, 10, 12, -1, "birch", front="birch_planks", pillar="stripped_birch_log",
         walls=("light_gray_terracotta", "white_terracotta"), trim="spruce", roof=("mansard", "deepslate_tile"),
         floors=2, floor="oak_planks", shutters="birch", door="mid", goods=("white_wool", "bookshelf"),
         ink=((40, 60, 40), (250, 236, 190)),
         jut=(-1, -1), crooked=True, rug="green"),
    shop("Owl Post", "east", -17, 9, 11, 0, "mangrove", front="bricks", pillar="stripped_mangrove_log",
         walls=("white_terracotta", "red_terracotta"), trim="dark_oak", roof=("mansard", "nether_brick"), floors=2,
         floor="spruce_planks", stairs=True, flowers=True, door="mid", goods=("hay_block", "spruce_planks"),
         ink=((110, 24, 24), (255, 226, 160)),
         jut=(-1, -1), knee=2, rug="red", room="bedroom"),
    shop("Apothecary", "east", -8, 11, 12, -1, "spruce", front="green_terracotta", pillar="stripped_dark_oak_log",
         walls=("lime_terracotta", "green_terracotta"), trim="dark_oak", roof=("gable", "weathered_cut_copper"),
         floors=1, floor="spruce_planks", door="right", glass="lime_stained_glass_pane",
         goods=("melon", "pumpkin", "moss_block"), ink=((24, 66, 34), (214, 246, 180)),
         jut=(-2,), knee=3, crooked=True, rug="green"),
    shop("Gambol & Japes", "east", 3, 13, 12, 2, "acacia", front="orange_terracotta", pillar="stripped_acacia_log", inner="oak",
         walls=("orange_terracotta", "yellow_terracotta"), trim="acacia", roof=("side", "nether_brick"), floors=2,
         floor="oak_planks", stairs=True, awning=("orange", "purple"), door="mid",
         goods=("lime_wool", "magenta_wool", "orange_wool", "pumpkin"), ink=((236, 110, 20), (255, 255, 255)),
         jut=(-2, -3), knee=0, pitch=2, rug="lime", room="store"),
    shop("Twilfitt's", "east", 16, 11, 11, -1, "dark_oak", front="polished_diorite", pillar="quartz_pillar",
         walls=("cyan_terracotta", "white_terracotta"), trim="warped", roof=("gable", "dark_prismarine"), floors=2,
         floor="dark_oak_planks", awning=("cyan", "white"), door="right",
         goods=("cyan_wool", "black_wool", "white_wool"), ink=((20, 60, 70), (220, 250, 255)),
         jut=(-1, -2), knee=0, rug="cyan"),
    shop("Fortescue's Ices", "east", 31, 13, 12, 4, "cherry", front="cherry_planks", pillar="stripped_cherry_log", inner="birch",
         walls=("pink_terracotta", "white_terracotta"), trim="cherry", roof=("side", "oxidized_cut_copper"), floors=2,
         floor="birch_planks", stairs=True, awning=("pink", "white"), flowers=True, shutters="cherry", door="mid",
         goods=("pink_wool", "white_wool", "lime_wool", "yellow_wool"), ink=((204, 92, 128), (255, 255, 255)),
         jut=(-1, -1), knee=0, rug="pink", room="bedroom"),
    shop("Wiseacre's", "east", 48, 13, 11, 0, "dark_oak", front="deepslate_bricks", pillar="stripped_dark_oak_log",
         walls=("blue_terracotta", "light_blue_terracotta"), trim="dark_oak", roof=("mansard", "oxidized_cut_copper"),
         floors=2, floor="dark_oak_planks", shutters="dark_oak", door="left",
         goods=("amethyst_block", "copper_block"), ink=((30, 44, 84), (250, 220, 140)),
         jut=(-1, -2), knee=1, crooked=True, rug="blue"),
    shop("Magical Menagerie", "east", 61, 13, 13, 1, "jungle", front="oak_planks", pillar="stripped_oak_log",
         walls=("light_blue_terracotta", "white_terracotta"), trim="oak", roof=("side", "weathered_cut_copper"),
         floors=1, floor="spruce_planks", stairs=True, flowers=True, door="mid", goods=("hay_block", "moss_block"),
         ink=((24, 52, 110), (255, 236, 170)),
         jut=(-1,), knee=2, pitch=2, rug="green", room="store"),
    shop("Obscurus Books", "east", 74, 12, 12, 2, "spruce", front="spruce_planks", pillar="stripped_dark_oak_log",
         walls=("light_gray_terracotta", "mushroom_stem"), trim="dark_oak", roof=("gable", "deepslate_tile"),
         floors=2, floor="dark_oak_planks", stairs=True, shutters="dark_oak", flowers=True, door="left",
         goods=("bookshelf",), ink=((26, 32, 74), (230, 230, 250)),
         jut=(-1, -1), knee=0, rug="blue", room="study"),
]
FILLER = dict(side="east", z=86, width=5, offset=0, front="stone_bricks", pillar="stripped_spruce_log", colour="spruce",
              walls=("white_terracotta", "brown_terracotta"), trim="spruce", roof=("mansard", "brick"), floors=2)


def slug(name):
    """How the board and sign blocks know a shop."""
    return name.lower().replace("'", "").replace("&", "and").replace(" ", "_")


def chance(*where):
    """0 to 99, always the same for one place."""
    return zlib.crc32(repr(where).encode()) % 100


def pick(items, *where):
    return items[chance(*where) % len(items)]


class Town:
    def __init__(self):
        self.blocks = {}
        self.nbt = {}
        self.shops = []

    def put(self, x, y, z, state, data=None):
        self.blocks[x, y, z] = blocks.state(state)
        self.nbt.pop((x, y, z), None)
        if data:
            self.nbt[x, y, z] = data

    def box(self, xs, ys, zs, state):
        xs, ys, zs = (axis if isinstance(axis, (range, tuple, list)) else (axis,) for axis in (xs, ys, zs))
        for x in xs:
            for y in ys:
                for z in zs:
                    self.put(x, y, z, state(x, y, z) if callable(state) else state)


class Front:
    def __init__(self, town, side, face, z, width):
        self.town, self.side, self.face, self.z, self.width = town, side, face, z, width
        self.out, into = ("east", "west") if side == "west" else ("west", "east")
        self.names = {"OUT": self.out, "IN": into, "LOW": "north", "HIGH": "south"}

    def pos(self, u, y, d):
        return (self.face - d if self.side == "west" else self.face + d), y, self.z + u

    def put(self, u, y, d, state, data=None):
        for word, name in self.names.items():
            state = state.replace(word, name)
        self.town.put(*self.pos(u, y, d), state, data)

    def box(self, us, ys, ds, state):
        us, ys, ds = (axis if isinstance(axis, (range, tuple, list)) else (axis,) for axis in (us, ys, ds))
        for u in us:
            for y in ys:
                for d in ds:
                    self.put(u, y, d, state(u, y, d) if callable(state) else state)

    def bounds(self, u0, u1, y0, y1, d0, d1):
        a, b = self.pos(u0, y0, d0), self.pos(u1, y1, d1)
        return {"min": [min(p) for p in zip(a, b)], "max": [max(p) for p in zip(a, b)]}


def log(wood):
    return f"stripped_{wood}_{'stem' if wood in ('warped', 'crimson') else 'log'}"


def lantern(front, u, y, d):
    front.put(u, y, d, "lantern[hanging=true]")


def jetty(s):
    """How far the first floor, and so the name board, stands out over the street."""
    return s.get("jut", (-1, -1))[0]


def upper_floor(front, s, level, depth):
    """One floor above the shop. Returns how far it leans out."""
    w, y = front.width, UPSTAIRS + 4 * level
    out = s.get("jut", (-1, -1))[level]
    below = s.get("jut", (-1, -1))[level - 1] if level else out
    wall, frame = s["walls"][level % len(s["walls"])], log(s["colour"])
    posts = {0, w - 1, w // 2} if w > 6 else {0, w - 1}
    for u in range(w):
        for d in range(out, depth):
            edge = d in (out, depth - 1) or u in (0, w - 1)
            front.box(u, range(y, y + 3), d, (frame if u in posts and d == out else wall) if edge else "air")
        front.put(u, y + 3, out, f"{log(s['trim'])}[axis=z]")
        front.box(u, y + 3, range(out + 1, depth), f"{s.get('inner', s['colour'])}_planks")
        for d in range(out, below):
            front.put(u, y - 1, d, f"{s['trim']}_stairs[facing=IN,half=top]")
    panes = [u for u in range(2, w - 2) if u != w // 2 and (w < 11 or abs(u - w // 2) > 1)]
    for u in panes:
        front.box(u, (y, y + 1), out, s.get("glass", "yellow_stained_glass_pane"))
        front.put(u, y + 2, out, f"{s['trim']}_slab[type=top]")
        if s.get("flowers") and level == 0 and out == -1:
            front.put(u, y - 1, out - 1, f"{s['trim']}_trapdoor[facing=OUT,half=top]")
            flower = pick(("poppy", "red_tulip", "dandelion", "azure_bluet", "pink_tulip", "cornflower"), u, front.z)
            front.put(u, y, out - 1, f"potted_{flower}")
    if level or not s.get("stairs"):
        for u in panes:
            if chance(u, level, front.z) < s.get("lit", 60):
                front.put(u, y, out + 1, "ochre_froglight")
    if s.get("shutters"):
        for u in (panes[0] - 1, panes[-1] + 1):
            if u not in posts:
                front.box(u, (y, y + 1), out - 1, f"{s['shutters']}_trapdoor[facing=OUT,open=true,half=bottom]")
    return out


def roof(front, s, y, out, depth):
    kind, tile = s["roof"]
    w, wall = front.width, s["walls"][-1]
    solid = {"brick": "bricks", "nether_brick": "nether_bricks", "deepslate_tile": "deepslate_tiles",
             "mud_brick": "mud_bricks"}.get(tile, tile)
    stair = lambda facing: f"{tile}_stairs[facing={facing}]"
    front_window = s.get("glass", "yellow_stained_glass_pane")
    ds = range(out - 1, depth)
    top = y
    if kind == "gable":
        steep = s.get("pitch", 2 if w <= 11 else 1) == 2
        low, high, level = 0, w - 1, y
        while low <= high:
            rise = 1 if steep and low != high else 0
            if low == high:
                front.box(low, level, ds, solid)
                front.box(low, level + 1, ds, f"{tile}_slab")
            else:
                for u, facing in ((low, "HIGH"), (high, "LOW")):
                    if rise:
                        front.box(u, level, ds, solid)
                    front.box(u, level + rise, ds, stair(facing))
            for u in range(low + 1, high):
                front.box(u, range(level, level + 1 + steep), (out, depth - 1), wall)
                front.box(u, range(level, level + 1 + steep), range(out + 1, depth - 1), "air")
            top = level + rise + 1
            level, low, high = level + 1 + steep, low + 1, high - 1
        for u in {(w - 1) // 2, w // 2}:
            front.box(u, (y + 1, y + 2), out, front_window)
            front.put(u, y + 3, out - 1, f"{s['trim']}_slab[type=top]")
            front.put(u, y, out + 1, "ochre_froglight")
    elif kind == "side":
        near, far, level = out - 1, depth - 1, y
        steep = s.get("pitch") == 2
        while near < far:
            if steep and near < out + 3:
                front.box(range(w), level, (near, far), solid)
                front.box((0, w - 1), level, range(near + 1, far), wall)
                level += 1
            front.box(range(w), level, near, stair("IN"))
            front.box(range(w), level, far, stair("OUT"))
            front.box((0, w - 1), level, range(near + 1, far), wall)
            near, far, level = near + 1, far - 1, level + 1
        if near == far:
            front.box(range(w), level, near, solid)
        front.box(range(w), level + 1 if near == far else level, near if near == far else far, f"{tile}_slab")
        top = level
        mid = w // 2
        for u in (mid - 2, mid - 1, mid, mid + 1, mid + 2):
            front.box(u, range(y, y + 3), 0, wall if abs(u - mid) == 2 else front_window)
            front.box(u, y + 3, range(out - 1, 3 + (s.get("pitch") == 2)), solid)
            front.put(u, y + 4, out - 1, f"{tile}_stairs[facing=IN]")
        for u in (mid - 2, mid + 2):
            front.box(u, range(y, y + 3), 1, wall)
        front.put(mid, y, 2, "ochre_froglight")
    else:
        for i in range(5):
            front.box(range(w), y + i, out - 1 + i, stair("IN"))
            front.box((0, w - 1), y + i, range(out + i, depth), solid)
            front.box(range(1, w - 1), y + i, depth - 1, wall)
        front.box(range(w), y + 4, range(out + 4, depth), solid)
        front.box(range(w), y + 5, range(out + 4, depth), f"{tile}_slab")
        top = y + 5
        for mid in ({w // 2} if w < 9 else {2, w - 3}):
            front.box((mid - 1, mid + 1), range(y, y + 3), out, wall)
            front.box(mid, (y, y + 1), out, front_window)
            front.put(mid, y + 2, out, wall)
            front.box((mid - 1, mid, mid + 1), y + 3, range(out - 1, out + 4), f"{tile}_slab")
            front.put(mid, y, out + 1, "ochre_froglight")
    return top


def chimney(front, u, d, y, top, smokes, crooked):
    """A stack of bricks, which may wander sideways on its way up."""
    step = -1 if u > 1 else 1
    for h in range(y, top + 3):
        jog = crooked and h in (top - 2, top + 1)
        for at in (u, u + step) if jog else (u,):
            front.put(at, h, d, "mud_bricks" if chance(h, at, front.z) < 20 else "bricks")
        if jog:
            u, step = u + step, -step
    if smokes:
        front.put(u, top + 3, d, "campfire", {"id": "minecraft:campfire"})
    else:
        front.put(u, top + 3, d, "brick_wall")


def knee_wall(front, s, y, out, depth):
    """A few rows of timber framing under the roof, so that no two houses end level."""
    w, rows = front.width, range(y, y + s.get("knee", 0))
    for h in rows:
        for u in range(w):
            for d in range(out, depth):
                edge = d in (out, depth - 1) or u in (0, w - 1)
                post = d == out and u in (0, w - 1, w // 2) or d == out and h == rows[-1]
                floor = f"{s.get('inner', s['colour'])}_planks" if h == rows[-1] else "air"
                front.put(u, h, d, (log(s["colour"]) if post else s["walls"][-1]) if edge else floor)
    return y + len(rows)


def building(front, s, depth, number):
    """Everything above the ground floor."""
    w = front.width
    inner = s.get("inner", s["colour"])
    front.box(range(w), BOARD, range(0, depth), f"{inner}_planks")
    for d in range(2, depth - 1, 3):
        front.box(range(1, w - 1), BOARD, d, f"{log(inner)}[axis=z]")
    front.box(range(w), BOARD, range(jetty(s), 0), f"{s['colour']}_planks")
    out = -1
    for level in range(s["floors"]):
        out = upper_floor(front, s, level, depth)
    base = knee_wall(front, s, UPSTAIRS + 4 * s["floors"], out, depth)
    top = roof(front, s, base, out, depth)
    chimney(front, 1 if number % 2 else w - 2, depth - 2, base, top + number % 3 - 1, number % 3 == 0,
            s.get("crooked"))


def closed_house(front, s, depth, number, windows=True):
    """A front with nothing to walk into, for the gaps between shops."""
    w = front.width
    front.box(range(w), GROUND, range(depth), "stone_bricks")
    for u in range(w):
        for d in range(depth):
            edge = d in (0, depth - 1) or u in (0, w - 1)
            front.box(u, range(FEET, BOARD), d, s["front"] if edge else "air")
        front.put(u, FEET, -1, "stone_brick_stairs[facing=IN]" if u in (0, w - 1) else "air")
    front.box((0, w - 1), range(FEET, BOARD), 0, f"{log(s['colour'])}[axis=y]")
    if windows:
        for u in range(2, w - 2):
            if u != w // 2:
                front.box(u, (FEET + 1, FEET + 2), 0, "yellow_stained_glass_pane")
                front.put(u, FEET, 1, "ochre_froglight")
                front.put(u, FEET + 3, -1, f"{s['trim']}_slab[type=top]")
    building(front, s, depth, number)


class Room:
    """The inside of a shop: u from 1 to right, d from 1 to back. The counter runs along row counter."""

    def __init__(self, front, s, depth, door):
        self.front, self.s, self.door = front, s, door
        self.right, self.back = front.width - 2, depth - 2
        self.counter, self.keeper = depth - 4, depth - 3
        self.sides = range(2, self.counter - 1)

    def put(self, u, y, d, state, data=None):
        self.front.put(u, y, d, state, data)

    def walls(self, state, us=None, ys=range(FEET, BOARD), ds=None):
        """Something along both side walls."""
        for u in us or (1, self.right):
            for d in ds or self.sides:
                for y in ys:
                    self.put(u, y, d, state(u, y, d) if callable(state) else state)

    def backdrop(self, state):
        if not self.s.get("stairs"):
            self.front.box(range(1, self.right + 1), range(FEET, BOARD), self.back, state)

    def middle(self):
        """Columns where a table fits without blocking the way from the door."""
        if self.front.width < 11:
            return []
        return [u for u in (3, self.right - 2) if abs(u - self.door) > 1]

    def table(self, u, d, top):
        self.put(u, FEET, d, f"{self.s['colour']}_fence")
        self.put(u, FEET + 1, d, top)

    def on_counter(self, u, state):
        self.put(u, FEET + 1, self.counter, state)


def cauldrons(room):
    room.walls(lambda u, y, d: "cauldron" if y in (FEET, FEET + 2) else "spruce_slab[type=top]",
               ys=range(FEET, FEET + 3))
    for u in room.middle():
        room.put(u, FEET, 3, "cauldron")
        room.put(u, FEET, 4, "cauldron")
    room.backdrop(lambda u, y, d: "copper_block" if (u + y) % 2 else "cut_copper")
    room.on_counter(2, "potted_red_mushroom")
    room.on_counter(4, "candle[candles=3,lit=true]")


def cages(room):
    """Empty cages and perches. The owls come later."""
    for u in (1, room.right):
        for d in range(1, room.counter - 1):
            if d % 3 == 0:
                room.put(u, FEET, d, "stripped_spruce_log")
                room.put(u, FEET + 1, d, "spruce_fence")
                room.put(u, FEET + 2, d, "potted_dead_bush")
            elif d > 1 or abs(u - room.door) > 1:
                room.put(u, FEET, d, "hay_block")
                room.put(u, FEET + 1, d, "iron_bars")
                room.put(u, FEET + 2, d, "iron_bars" if d % 2 else "spruce_trapdoor[half=bottom]")
                room.put(u, FEET + 3, d, "spruce_trapdoor[half=top]" if d % 2 else "iron_bars")
    for u, d in ((2, 2), (room.right - 1, 4), (room.right - 2, 2), (3, 5)):
        if u != room.door:
            room.put(u, FEET, d, "birch_button[face=floor,facing=%s]" % ("IN" if d % 2 else "LOW"))
    for u, d in ((2, 3), (room.right - 1, 2)):
        if abs(u - room.door) > 0:
            room.put(u, FEET + 3, d, "chain")
            room.put(u, FEET + 2, d, "iron_bars")
    room.backdrop(lambda u, y, d: "iron_bars" if y in (FEET + 1, FEET + 2) else
                  "hay_block" if y == FEET else "spruce_fence")
    room.on_counter(2, "potted_fern")
    room.on_counter(3, "birch_button[face=floor,facing=IN]")


def books(room):
    room.walls("bookshelf")
    for u in (1, room.right):
        inward = "HIGH" if u == 1 else "LOW"
        room.front.box(u + (1 if u == 1 else -1), range(FEET, BOARD), room.sides[-1], f"ladder[facing={inward}]")
    for u in room.middle():
        room.put(u, FEET, 3, "bookshelf")
        room.put(u, FEET, 4, "bookshelf")
        room.put(u, FEET + 1, 3, "candle[candles=2,lit=true]")
    room.backdrop("bookshelf")
    room.on_counter(2, "bookshelf")
    room.on_counter(4, "candle[candles=3,lit=true]")


def robes(room):
    colours = ("purple", "black", "blue", "red", "green", "magenta")
    room.walls(lambda u, y, d: "dark_oak_slab[type=top]" if y == FEET + 3 else "stripped_dark_oak_log" if d % 3 == 0
               else f"{colours[(d + u) % len(colours)]}_wool")
    for u, colour in zip((3, room.right - 2), ("red", "blue")):
        if abs(u - room.door) > 1:
            room.put(u, FEET, 3, "dark_oak_fence")
            room.put(u, FEET + 1, 3, f"{colour}_wool")
            room.put(u, FEET + 2, 3, "dark_oak_pressure_plate")
    room.front.box(range(2, room.right), FEET, (2,) if room.door < 2 else (), "purple_carpet")
    room.backdrop(lambda u, y, d: "light_blue_stained_glass" if u == room.right // 2 and y < FEET + 3
                  else f"{colours[u % len(colours)]}_wool")
    room.on_counter(2, "potted_allium")
    room.on_counter(4, "purple_carpet")


def wand_boxes(u, y, d):
    """Flat boxes piled on each other, never two alike, with a dark upright now and then."""
    if d % 4 == 0:
        return "stripped_dark_oak_log"
    wood = pick(("mud_brick", "deepslate_tile", "spruce", "dark_oak", "polished_blackstone_brick", "nether_brick",
                 "dark_oak", "mud_brick"), u, y, d, "box")
    return f"{wood}_slab[type={'double' if chance(u, y, d, 'tall') < 12 else 'bottom'}]"


def wands(room):
    room.walls(wand_boxes, ds=range(1, room.counter))
    room.front.box(2, range(FEET, BOARD), 4, "ladder[facing=HIGH]")
    for u, d in ((1, 1), (room.right, room.counter - 1), (1, room.counter - 1)):
        room.put(u, BOARD - 1, d, "cobweb")
    room.on_counter(2, "candle[candles=2,lit=true]")
    room.on_counter(3, "dark_oak_slab")
    room.on_counter(4, "end_rod[facing=HIGH]")
    room.put(2, FEET, 1, "dark_oak_stairs[facing=LOW]")


def brooms(room):
    for u in (1, room.right):
        for d in room.sides:
            room.put(u, FEET, d, "hay_block" if d % 2 else "spruce_planks")
            if d % 2:
                room.put(u, FEET + 1, d, "spruce_fence")
                room.put(u, FEET + 2, d, "spruce_fence")
            else:
                room.put(u, FEET + 1, d, "red_wool" if d % 4 else "yellow_wool")
    for u in room.middle():
        room.put(u, FEET, 3, "dark_oak_slab")
        room.put(u, FEET, 4, "red_wool")
        room.put(u, FEET + 1, 4, "end_rod[facing=up]")
    room.backdrop("red_wool")
    room.on_counter(2, "end_rod[facing=HIGH]")
    room.on_counter(3, "end_rod[facing=HIGH]")


def jars(room, fills):
    def shelf(u, y, d):
        if y == FEET:
            return pick(fills, u, d)
        if y == FEET + 2:
            return "spruce_slab[type=top]"
        return pick(("candle[candles=3,lit=true]", "potted_brown_mushroom", "potted_red_mushroom", "potted_fern",
                     "potted_warped_fungus", "potted_crimson_fungus"), u, y, d)

    room.walls(shelf, ys=range(FEET, FEET + 4))
    room.backdrop(lambda u, y, d: pick(fills, u, d) if y == FEET else
                  "spruce_planks" if y == FEET + 2 else
                  pick(("lime_stained_glass", "purple_stained_glass", "brown_stained_glass", "orange_stained_glass"),
                       u, y))


def herbs(room):
    jars(room, ("moss_block", "melon", "pumpkin", "brown_mushroom_block", "dried_kelp_block"))
    for u in room.middle():
        room.put(u, FEET, 3, "moss_block")
        room.put(u, FEET + 1, 3, "potted_azalea_bush")
    room.on_counter(2, "potted_brown_mushroom")


def ingredients(room):
    jars(room, ("nether_wart_block", "warped_wart_block", "bone_block", "brown_mushroom_block", "honeycomb_block"))
    for u in room.middle():
        room.put(u, FEET, 3, "nether_wart_block")
        room.put(u, FEET, 4, "bone_block")
    room.on_counter(2, "potted_wither_rose")


def post(room):
    """Pigeonholes and perches."""
    room.walls(lambda u, y, d: "spruce_planks" if (d + y) % 2 else
               f"spruce_trapdoor[facing={'HIGH' if u == 1 else 'LOW'},open=true]")
    room.backdrop("spruce_planks")
    for u in (2, 3, 5):
        room.on_counter(u, "white_carpet")
    room.on_counter(4, "potted_dandelion")


def instruments(room):
    room.walls(lambda u, y, d: "dark_oak_planks" if y % 2 else
               pick(("potted_cactus", "candle[candles=1,lit=true]", "end_rod[facing=up]"), u, y, d),
               ys=range(FEET, FEET + 4))
    for u in room.middle() or [3]:
        room.put(u, FEET, 3, "dark_oak_fence")
        room.put(u, FEET + 1, 3, "light_blue_glazed_terracotta")
    room.backdrop(lambda u, y, d: pick(("bookshelf", "dark_oak_planks", "blue_wool", "amethyst_block"), u, y))
    room.on_counter(2, "end_rod[facing=HIGH]")
    room.on_counter(4, "potted_blue_orchid")


def stationery(room):
    room.walls(lambda u, y, d: "bookshelf" if y == FEET else
               "white_wool" if y == FEET + 1 and d % 2 else
               "birch_slab[type=top]" if y == FEET + 2 else "black_candle[candles=2,lit=true]"
               if y == FEET + 3 else "birch_planks", ys=range(FEET, FEET + 4))
    for u in room.middle() or [2]:
        room.table(u, 4, "white_carpet")
    room.backdrop(lambda u, y, d: "bookshelf" if y % 2 else "white_wool")
    room.on_counter(2, "white_carpet")
    room.on_counter(3, "black_candle[candles=3,lit=true]")


def jokes(room):
    colours = ("lime", "magenta", "orange", "yellow", "light_blue", "purple")
    room.walls(lambda u, y, d: "acacia_slab[type=top]" if y in (FEET + 1, FEET + 3) else
               pick((f"{pick(colours, d, y)}_wool", "pumpkin", f"{pick(colours, y, d)}_glazed_terracotta"), u, y, d),
               ys=range(FEET, FEET + 4))
    for u in room.middle():
        room.put(u, FEET, 3, "jack_o_lantern[facing=OUT]")
        room.put(u, FEET, 4, "melon")
        room.put(u, FEET + 1, 4, "cake")
    room.front.box(range(2, room.right), FEET, room.counter - 1,
                   lambda u, y, d: f"{colours[u % len(colours)]}_carpet")
    room.on_counter(2, "cake")
    room.on_counter(5, "potted_allium")


def gowns(room):
    for u, colour in ((1, "cyan"), (room.right, "white")):
        for d in room.sides:
            if d % 2:
                room.put(u, FEET, d, "dark_oak_fence")
                room.put(u, FEET + 1, d, f"{colour if d % 4 == 1 else 'black'}_wool")
                room.put(u, FEET + 2, d, "dark_oak_pressure_plate")
            else:
                room.front.box(u, range(FEET, FEET + 3), d, "light_blue_stained_glass")
    room.front.box((room.right // 2, room.right // 2 + 1), FEET, range(2, room.counter - 1), "cyan_carpet")
    room.backdrop(lambda u, y, d: "quartz_pillar" if u % 3 == 0 else
                  ("cyan_wool", "white_wool", "black_wool")[u % 3])
    room.on_counter(2, "potted_lily_of_the_valley")
    room.on_counter(4, "white_candle[candles=3,lit=true]")


def ices(room):
    room.front.box(range(2, room.right - 2), FEET, room.counter,
                   lambda u, y, d: ("pink_wool", "white_wool", "brown_wool", "lime_wool", "yellow_wool")[u % 5])
    for u in (2, room.right - 1):
        for d in (2, 4):
            if abs(u - room.door) > 1:
                room.table(u, d, "white_carpet")
                room.put(u - 1, FEET, d, "cherry_stairs[facing=LOW]")
                room.put(u + 1, FEET, d, "cherry_stairs[facing=HIGH]")
    room.backdrop("pink_wool")
    room.on_counter(3, "cake")
    room.on_counter(6, "cake")


def pets(room):
    for u in (1, room.right):
        for d in room.sides:
            if d % 3 == 0:
                room.put(u, FEET, d, "sea_lantern")
                room.put(u, FEET + 1, d, "light_blue_stained_glass")
                room.put(u, FEET + 2, d, "spruce_slab")
            else:
                room.put(u, FEET, d, "hay_block")
                room.put(u, FEET + 1, d, "iron_bars")
                room.put(u, FEET + 2, d, "spruce_slab[type=top]")
                room.put(u, FEET + 3, d, "potted_fern")
    for u in room.middle():
        room.put(u, FEET, 3, "hay_block")
        room.put(u, FEET, 4, "iron_bars")
    room.on_counter(2, "potted_oxeye_daisy")


FITTINGS = {
    "Potage's Cauldrons": cauldrons, "Eeylops Owls": cages, "Flourish & Blotts": books, "Madam Malkin's": robes,
    "Ollivanders": wands, "Quality Quidditch": brooms, "Slug & Jiggers": ingredients, "Scribbulus": stationery,
    "Owl Post": post, "Apothecary": herbs, "Gambol & Japes": jokes, "Twilfitt's": gowns, "Fortescue's Ices": ices,
    "Wiseacre's": instruments, "Magical Menagerie": pets, "Obscurus Books": books,
}


def shop_front(front, s, door):
    w, wood, trim = front.width, s["colour"], s["trim"]
    for u in range(w):
        if u in (0, w - 1):
            front.box(u, range(FEET, BOARD), 0, s["pillar"])
        elif u == door:
            front.put(u, FEET, 0, f"{wood}_door[facing=IN,half=lower]")
            front.put(u, FEET + 1, 0, f"{wood}_door[facing=IN,half=upper]")
            front.put(u, FEET + 2, 0, "yellow_stained_glass_pane")
            front.put(u, FEET + 3, 0, s["front"])
            front.put(u, FEET + 3, -1, f"{trim}_slab[type=top]")
        elif u in (door - 1, door + 1):
            front.box(u, range(FEET, BOARD), 0, s["front"])
        else:
            goods = s["goods"][u % len(s["goods"])]
            front.put(u, FEET, 0, goods)
            front.box(u, (FEET + 1, FEET + 2), 0, "air")
            front.put(u, FEET + 3, 0, s["front"])
            front.put(u, FEET, -1, f"{trim}_stairs[facing=IN,half=top]")
            front.box(u, (FEET + 1, FEET + 2), -1, "glass_pane")
            front.put(u, FEET + 3, -1, f"{trim}_stairs[facing=IN]")
    window = [u for u in range(1, w - 1) if abs(u - door) > 1]
    for u in window:
        if u - 1 not in window or u + 1 not in window:
            front.box(u, (FEET + 1, FEET + 2), -1, f"{trim}_fence")
    small = {"Ollivanders": "end_rod[facing=LOW]", "Potage's Cauldrons": "cauldron", "Eeylops Owls": "iron_bars",
             "Fortescue's Ices": "cake", "Flourish & Blotts": "candle[candles=2,lit=true]"}
    for u in window[::2]:
        front.put(u, FEET + 1, 0, small.get(s["name"]) or pick(
            ("potted_red_tulip", "candle[candles=3,lit=true]", "lantern", "potted_fern"), s["name"], u))
    if s.get("awning"):
        for u in range(1, w - 1):
            front.box(u, FEET + 3, range(jetty(s), 0), f"{s['awning'][u // 2 % 2]}_wool")


def stairs(room):
    front, wood = room.front, room.s["colour"]

    def below(u, y, d):
        if room.s["name"] == "Ollivanders":
            return wand_boxes(u + 1, y, 1)
        return "bookshelf" if y == FEET + 1 else f"{wood}_planks"

    for i in range(5):
        u = 2 + i
        front.put(u, FEET + i, room.back, f"{wood}_stairs[facing=HIGH]")
        front.box(u, range(FEET, FEET + i), room.back, below)
        if i < 4:
            front.put(u, BOARD, room.back, "air")


class Loft:
    """Furniture upstairs. Side 1 is the north wall, side right the south one."""

    def __init__(self, room):
        self.front, self.wood, self.right = room.front, room.s["colour"], room.right
        self.back = range(6, room.keeper)

    def put(self, u, up, d, state, data=None):
        self.front.put(u, UPSTAIRS + up, d, state, data)

    def chair(self, u, d, back):
        self.put(u, 0, d, f"{self.wood}_stairs[facing={back}]")

    def table(self, u, d, top="candle[candles=2,lit=true]"):
        self.put(u, 0, d, f"{self.wood}_fence")
        self.put(u, 1, d, f"{self.wood}_slab" if top is None else top)

    def bed(self, u, d):
        for part, at in (("foot", d), ("head", d + 1)):
            self.put(u, 0, at, f"red_bed[facing=IN,part={part}]", {"id": "minecraft:bed"})

    def stack(self, u, ds, *states):
        for d in ds:
            for up, state in enumerate(states):
                self.put(u, up, d, state)

    def trunk(self, u, d):
        self.put(u, 0, d, "stripped_dark_oak_log[axis=z]")
        self.put(u, 1, d, "spruce_trapdoor[half=bottom]")

    def wardrobe(self, u, d):
        self.stack(u, (d, d + 1), "dark_oak_planks", "dark_oak_planks", "dark_oak_slab")
        inner = u + 1 if u == 1 else u - 1
        facing = "HIGH" if u == 1 else "LOW"
        self.stack(inner, (d, d + 1), *(f"dark_oak_trapdoor[facing={facing},open=true]",) * 2)

    def desk(self, u, d):
        inward = 1 if u == 1 else -1
        self.put(u, 0, d, f"{self.wood}_stairs[facing=OUT,half=top]")
        self.put(u, 0, d + 1, f"{self.wood}_stairs[facing=OUT,half=top]")
        self.put(u, 1, d, "candle[candles=3,lit=true]")
        self.put(u, 1, d + 1, "white_carpet")
        self.chair(u + inward, d + 1, "HIGH" if inward > 0 else "LOW")

    def mannequin(self, u, d, colour):
        self.put(u, 0, d, "dark_oak_fence")
        self.put(u, 1, d, f"{colour}_wool")
        self.put(u, 2, d, "dark_oak_pressure_plate")


def bedroom(loft):
    loft.bed(1, 1)
    loft.table(1, 3)
    loft.trunk(1, 4)
    loft.wardrobe(loft.right, 1)
    loft.chair(3, 4, "LOW")
    loft.table(4, 4, "potted_poppy")
    loft.stack(loft.right, (5,), "spruce_planks", "potted_fern")
    loft.bed(loft.right, 6)
    loft.table(1, 7, "lantern")
    loft.stack(1, loft.back[2:], "dark_oak_planks", "dark_oak_slab")


def study(loft):
    loft.stack(loft.right, range(1, 5), "bookshelf", "bookshelf", "bookshelf")
    loft.desk(1, 1)
    loft.chair(1, 4, "LOW")
    loft.table(1, 5, "potted_fern")
    loft.table(3, 5, "light_blue_glazed_terracotta")
    loft.stack(loft.right, (5,), "bookshelf", "candle[candles=2,lit=true]")
    loft.stack(1, loft.back, "bookshelf", "bookshelf", "bookshelf")
    loft.table(3, 7, "white_carpet")
    loft.chair(3, 6, "north")
    loft.stack(loft.right, loft.back[1:], "bookshelf", "potted_fern")


def workshop(loft):
    bench = "stripped_spruce_log[axis=z]"
    loft.stack(1, (1,), bench, "end_rod[facing=HIGH]")
    loft.stack(1, (2,), bench, "candle[candles=3,lit=true]")
    loft.stack(1, (3,), bench, "lightning_rod")
    loft.chair(2, 2, "LOW")
    loft.stack(loft.right, (1, 2), "stripped_dark_oak_log[axis=x]", "stripped_mangrove_log[axis=x]")
    loft.stack(loft.right, (3, 4, 5), "spruce_slab[type=top]", "spruce_slab[type=top]")
    loft.stack(1, (5,), "smooth_stone", "potted_dead_bush")
    loft.stack(1, loft.back, "stripped_oak_log[axis=x]", "stripped_birch_log[axis=x]")
    loft.stack(loft.right, loft.back, "stripped_spruce_log[axis=z]", "candle[candles=2,lit=true]")
    loft.stack(3, (7,), "smooth_stone", "end_rod[facing=LOW]")


def sewing(loft):
    loft.mannequin(1, 1, "purple")
    loft.mannequin(loft.right, 1, "blue")
    loft.stack(3, (3, 4), "spruce_planks", "magenta_carpet")
    for d, colour in ((3, "red"), (4, "green"), (5, "yellow")):
        loft.stack(loft.right, (d,), f"{colour}_wool", f"{colour}_carpet")
    loft.stack(1, (3,), "spruce_slab", )
    loft.table(1, 4, "end_rod[facing=up]")
    loft.chair(1, 5, "LOW")
    for d, colour in zip(loft.back, ("light_blue", "purple", "white", "black")):
        loft.stack(1, (d,), f"{colour}_wool", f"{colour}_carpet")
    loft.mannequin(loft.right, 6, "red")
    loft.stack(3, (7,), "spruce_planks", "white_carpet")


def store(loft):
    loft.stack(1, (1, 2), "spruce_planks", "spruce_planks")
    loft.stack(1, (3,), "spruce_planks", "potted_dead_bush")
    loft.stack(1, (4,), "hay_block")
    loft.trunk(1, 5)
    loft.stack(loft.right, (1, 2), "stripped_spruce_log[axis=x]", "stripped_spruce_log[axis=x]")
    loft.stack(loft.right, (3,), "stripped_oak_log[axis=x]")
    loft.stack(loft.right, (4, 5), "spruce_slab[type=top]", "candle[candles=1,lit=true]")
    loft.stack(3, (5,), "stripped_jungle_log[axis=y]", "spruce_trapdoor[half=bottom]")
    loft.stack(1, loft.back, "spruce_planks", "stripped_oak_log[axis=x]")
    loft.stack(loft.right, loft.back, "hay_block")
    loft.stack(3, (7,), "spruce_planks", "potted_red_mushroom")


ROOMS = {"bedroom": bedroom, "study": study, "workshop": workshop, "sewing": sewing, "store": store}


def upstairs(room):
    front, wood = room.front, room.s["colour"]
    right, keeper = room.right, room.keeper
    front.box(range(1, 6), UPSTAIRS, keeper, f"{wood}_fence")
    front.put(1, UPSTAIRS, room.back, f"{wood}_fence")
    front.box((0, front.width - 1), range(UPSTAIRS, UPSTAIRS + 3), tuple(range(2, room.back, 3)),
              f"{log(room.s['colour'])}[axis=y]")
    ROOMS[room.s["room"]](Loft(room))
    rug = room.s.get("rug", "brown")
    for u in range(3, min(6, right - 1)):
        for d in range(2, 5):
            if front.pos(u, UPSTAIRS, d) not in front.town.blocks or \
                    front.town.blocks[front.pos(u, UPSTAIRS, d)].name == "air":
                front.put(u, UPSTAIRS, d, f"{rug}_carpet")
    mid = front.width // 2
    lantern(front, mid, UPSTAIRS + 2, 2)
    lantern(front, mid, UPSTAIRS + 2, keeper - 1)


def build_shop(town, s, number):
    front = Front(town, s["side"], (-7 if s["side"] == "west" else 7) + s["offset"], s["z"], s["width"])
    w, depth = s["width"], s["depth"]
    door = {"left": 2, "mid": w // 2, "right": w - 3}[s["door"]]
    front.box(range(w), GROUND, range(depth), s["floor"])
    for u in range(w):
        for d in range(depth):
            edge = d == depth - 1 or u in (0, w - 1)
            front.box(u, range(FEET, BOARD), d,
                      (s["pillar"] if u in (0, w - 1) and d in (depth // 2, depth - 1) else s["front"])
                      if edge else "air")
    building(front, s, depth, number)
    shop_front(front, s, door)

    room = Room(front, s, depth, door)
    front.box(range(1, room.right - 1), FEET, room.counter, f"{s['colour']}_stairs[facing=OUT,half=top]")
    if s.get("rug"):
        front.box(door, FEET, range(1, room.counter), f"{s['rug']}_carpet")
        front.box(range(2, room.right - 2), FEET, room.counter - 1, f"{s['rug']}_carpet")
    FITTINGS[s["name"]](room)
    for d in (2, room.keeper):
        lantern(front, w // 2, BOARD - 1, d)
    if w >= 11:
        for u in (2, w - 3):
            lantern(front, u, BOARD - 1, depth // 2)
    if s.get("stairs"):
        stairs(room)
        upstairs(room)

    sign_u = 0 if door > w // 2 else w - 1
    other = w - 1 - sign_u
    front.put(sign_u, BOARD - 1, jetty(s), f"shop_sign[facing=OUT,shop={slug(s['name'])}]")
    lantern(front, other, BOARD - 1, -1)
    if number % 3 == 0:
        front.put(other, FEET, -1, "stone_brick_wall")
        front.box(other, (FEET + 1, FEET + 2), -1, "dark_oak_fence")
        front.put(other, FEET + 3, -1, "lantern")

    order = range(w - 1, -1, -1) if s["side"] == "west" else range(w)
    for part, u in enumerate(order):
        front.put(u, BOARD, jetty(s), f"shop_board[facing=OUT,part={part},shop={slug(s['name'])}]")
    keeper = (1 + room.right - 2) // 2 + 1
    info = {
        "name": s["name"],
        "bounds": front.bounds(0, w - 1, GROUND, BOARD + 4 * s["floors"], 0, depth - 1),
        "door": list(front.pos(door, FEET, 0)),
        "counter": {"cell": list(front.pos(keeper, FEET, room.keeper)), "facing": front.out},
        "board": {"cells": [list(front.pos(u, BOARD, jetty(s))) for u in order], "facing": front.out},
        "sign": list(front.pos(sign_u, BOARD - 1, jetty(s))),
        "upstairs": front.bounds(1, room.right, UPSTAIRS, UPSTAIRS + 2, 0, room.back) if s.get("stairs") else None,
    }
    town.shops.append(info)
    if s["name"] == "Ollivanders":
        ends = front.pos(1, FEET, room.keeper), front.pos(room.right, FEET + 1, room.keeper)
        town.ollivander = {"cell": info["counter"]["cell"], "facing": front.out,
                           "box": {"min": [min(p) for p in zip(*ends)], "max": [max(p) for p in zip(*ends)]}}


def square_half(z):
    """How far the square reaches to each side. 6 is the street."""
    return min(10, max(6, 16 - abs(z - SQUARE_MIDDLE)))


def faces(z):
    """The x of the two fronts beside one row of the street."""
    if z in SQUARE:
        half = square_half(z) + 1
        return -half, half
    west, east = -7, 7
    for s in (*SHOPS, FILLER):
        if s["z"] <= z < s["z"] + s["width"]:
            if s["side"] == "west":
                west += s["offset"]
            else:
                east += s["offset"]
    return west, east


def worn_line(z):
    """The middle of the street, smoothed, so that the worn stones wander with the bends."""
    middle = sum(sum(faces(max(-17, min(90, row)))) / 2 for row in range(z - 4, z + 5)) / 9
    return round(middle + 1.3 * math.sin(z / 5))


def paving(town):
    for z in range(-25, 98):
        west, east = faces(z) if -18 < z < 91 else (-6, 6) if z < 0 else (-14, 14)
        worn = worn_line(z)
        for x in range(west, east + 1):
            roll = chance(x, z, "paving")
            block = ("cobblestone" if roll < 46 else "andesite" if roll < 62 else "stone" if roll < 70
                     else "mossy_cobblestone" if roll < 82 else "cracked_stone_bricks" if roll < 89
                     else "stone_bricks" if roll < 94 else "tuff")
            if -20 < z < 92 and x - worn in (0, 1) and roll < 68:
                block = "stone" if roll < 30 else "andesite" if roll < 52 else "tuff"
            if x in (west + 1, east - 1) and roll < 55:
                block = "mossy_cobblestone" if roll < 30 else "tuff"
            if z in SQUARE and round(math.hypot(x, z - SQUARE_MIDDLE)) == 5:
                block = "bricks"
            town.put(x, GROUND, z, block)


def lamp_post(town, x, z):
    town.put(x, FEET, z, "stone_brick_wall")
    town.box(x, (FEET + 1, FEET + 2), z, "dark_oak_fence")
    town.put(x, FEET + 3, z, "lantern")


def brick(x, y, z):
    roll = chance(x, y, z, "brick")
    return "mud_bricks" if roll < (30 if y <= FEET + 1 else 8) else "granite" if roll > 95 else "bricks"


def yard(town):
    """The little yard behind the Leaky Cauldron."""
    for x in (-6, 6):
        town.box(x, range(FEET, 73), range(-26, -17), brick)
        town.box(x, 73, range(-26, -17), "brick_stairs[facing=%s]" % ("east" if x > 0 else "west"))
    town.box((-7, 7), range(FEET, 73), -18, brick)
    town.box(range(-5, 6), range(FEET, 73), (-26, -25), brick)
    town.box(range(-5, 6), 73, -25, "brick_stairs[facing=north]")
    town.box(range(-5, 6), range(FEET, 73), range(-24, -17), "air")
    town.box(range(-1, 2), range(FEET, FEET + 3), -25, "air")
    for x in (-6, 6):
        for z in (-24, -21, -18):
            town.box(x, range(FEET, 73), z, "stripped_spruce_log")
        for z in (-23, -22, -20, -19):
            town.put(x, 69, z, "stripped_dark_oak_log[axis=z]")
            town.put(x, 70, z, "yellow_stained_glass_pane")
            town.put(x, 71, z, "yellow_stained_glass_pane")
            town.put(x + (1 if x > 0 else -1), 70, z, "ochre_froglight")
            town.put(x + (1 if x > 0 else -1), 71, z, "bricks")
    for x in (-3, 3):
        town.box(x, range(FEET, FEET + 5), -25, "stone_bricks")
        town.put(x, FEET + 3, -24, "stone_brick_slab")
        town.put(x, FEET + 2, -24, "lantern[hanging=true]")
    for x, y, z in [(x, y, z) for x in (-5, 5) for y in range(FEET + 2, 73) for z in range(-24, -18)]:
        if chance(x, y, z, "ivy") < (y - FEET) * 6 and (y == 72 or (x, y + 1, z) in town.blocks
                                                          and town.blocks[x, y + 1, z].name != "air"):
            town.put(x, y, z, "oak_leaves[persistent=true]")
    for x, z, state in ((-5, -24, "hay_block"), (-5, -23, "stripped_spruce_log[axis=x]"), (-5, -20, "spruce_planks"),
                        (5, -24, "stripped_spruce_log[axis=x]"), (5, -19, "hay_block"), (5, -20, "spruce_planks")):
        town.put(x, FEET, z, state)
    town.put(-5, FEET + 1, -24, "lantern")
    town.put(5, FEET + 1, -20, "potted_fern")
    town.put(5, FEET + 1, -24, "potted_red_tulip")
    for x in (-5, 5):
        lamp_post(town, x, -18)


def fountain(town):
    z0 = SQUARE_MIDDLE
    inner = {(x, z) for x in range(-2, 3) for z in range(-2, 3) if abs(x) + abs(z) < 4}
    ring = {(x + dx, z + dz) for x, z in inner for dx, dz in ((1, 0), (-1, 0), (0, 1), (0, -1))} - inner
    for x, z in inner:
        town.put(x, FEET, z0 + z, "water")
    for x, z in ring:
        town.put(x, FEET, z0 + z, "stone_bricks")
    town.box(0, range(FEET, FEET + 4), z0, "quartz_pillar")
    town.put(0, FEET + 4, z0, "chiseled_stone_bricks")
    for dx, dz in ((1, 0), (-1, 0), (0, 1), (0, -1)):
        town.put(dx, FEET + 4, z0 + dz, "stone_brick_slab")
        town.put(dx, FEET + 3, z0 + dz, "lantern[hanging=true]")
    town.put(0, FEET + 5, z0, "sea_lantern")
    town.put(0, FEET + 6, z0, "stone_brick_slab")


def stall(town, x, z, colours, goods):
    for dx in (-1, 1):
        for dz in (-1, 1):
            town.box(x + dx, (FEET, FEET + 1), z + dz, "spruce_fence")
    for dx in range(-1, 2):
        for dz in range(-1, 2):
            town.put(x + dx, FEET + 2, z + dz, f"{colours[(dz + 1) % 2]}_wool")
    town.put(x, FEET + 3, z, f"{colours[1]}_carpet")
    counter = x + (1 if x < 0 else -1)
    town.put(counter, FEET, z, "spruce_stairs[facing=%s,half=top]" % ("west" if x < 0 else "east"))
    town.put(counter, FEET + 1, z, goods[0])
    town.put(x - (1 if x < 0 else -1), FEET, z, goods[1])


def square_walls(town):
    """The corners of the square, which make it round."""
    for z in SQUARE:
        half = square_half(z)
        for side in (-1, 1):
            if half == 10 and (side > 0 or 31 <= z <= 43):
                continue
            x = side * (half + 1)
            post = z % 3 == 0
            for y in range(GROUND, 79):
                block = ("stone_bricks" if y < FEET + 2 else "stripped_spruce_log" if y in (FEET + 4, 73) or post
                         else "white_terracotta" if y > 73 else "brown_terracotta" if y > FEET + 4 else "bricks")
                town.box((x, x + side), y, z, block)
            if not post:
                for y in (70, 71, 75, 76):
                    town.put(x, y, z, "yellow_stained_glass_pane")
                    town.put(x + side, y, z, "ochre_froglight" if y in (70, 75) else "black_terracotta")
            town.box((x, x + side), 79, z, "deepslate_tiles")
            if z in (SQUARE[0], SQUARE[-1]):
                town.box(tuple(range(x + 2 * side, 13 * side, side)), range(GROUND, 79), z, brick)
            town.box(x, 80, z, "deepslate_tile_slab")
            if z in (29, 45):
                town.put(x - side, 69, z, "stone_brick_slab")
                town.put(x - side, 68, z, "lantern[hanging=true]")


def knockturn(town):
    """The house on the west of the square, with the way to Knockturn Alley through it."""
    front = Front(town, "west", -11, 31, 13)
    style = dict(front="deepslate_bricks", colour="dark_oak", walls=("gray_terracotta", "black_terracotta"), lit=25, jut=(-1, -2),
                 trim="dark_oak", roof=("side", "deepslate_tile"), floors=2, shutters="dark_oak", lean=True,
                 glass="brown_stained_glass_pane")
    closed_house(front, style, 4, 1)
    front.box((3, 4, 8, 9), range(FEET, BOARD), 0, "deepslate_bricks")
    front.box((4, 8), range(FEET, FEET + 4), -1, "polished_blackstone_brick_wall")
    front.box(range(5, 8), range(FEET, FEET + 4), 0, "air")
    front.box(range(5, 8), range(FEET, FEET + 4), 1, "dark_oak_planks")
    front.box(range(4, 9), FEET + 4, -1, "polished_blackstone_brick_slab[type=top]")
    front.put(5, FEET + 3, 0, "polished_blackstone_brick_stairs[facing=LOW,half=top]")
    front.put(7, FEET + 3, 0, "polished_blackstone_brick_stairs[facing=HIGH,half=top]")
    lantern(front, 6, FEET + 3, 0)
    front.box((3, 9), FEET + 3, -1, "soul_lantern")
    front.box((3, 9), FEET + 2, -1, "dark_oak_slab[type=top]")
    town.knockturn = {**front.bounds(5, 7, FEET, FEET + 3, 1, 1), "facing": front.out}


def square(town):
    square_walls(town)
    knockturn(town)
    fountain(town)
    stall(town, -7, 32, ("red", "white"), ("pumpkin", "melon"))
    stall(town, -7, 42, ("blue", "white"), ("potted_poppy", "hay_block"))
    stall(town, 7, 45, ("green", "yellow"), ("cake", "bookshelf"))
    for z in (33, 41):
        town.put(8, FEET, z, "cherry_fence")
        town.put(8, FEET + 1, z, "white_carpet")
        town.put(8, FEET, z - 1, "cherry_stairs[facing=north]")
        town.put(8, FEET, z + 1, "cherry_stairs[facing=south]")
    for x, z in ((-5, 37), (5, 30)):
        lamp_post(town, x, z)


def beams(town):
    """Old timbers from house to house, with a lamp on a chain below some of them."""
    for z, y, lamp in ((-9, 73, True), (8, 75, False), (23, 72, True), (55, 74, True), (67, 76, False),
                       (78, 73, True)):
        middle = sum(faces(z)) // 2
        ends = []
        for step in (-1, 1):
            x = middle
            while abs(x - middle) < 14 and town.blocks.get((x + step, y, z), blocks.AIR).name == "air":
                x += step
            ends.append(x)
        if ends[1] - ends[0] < 20:
            town.box(range(ends[0], ends[1] + 1), y, z, "stripped_dark_oak_log[axis=x]")
            if lamp:
                town.put(middle + 1, y - 1, z, "chain")
                town.put(middle + 1, y - 2, z, "lantern[hanging=true]")


def gringotts(town):
    """White, three storeys, each pushed over a little further than the one below."""
    front_z, hall_end, floor = 97, 121, FEET + 2
    wide = range(-13, 14)
    columns = (-12, -8, -3, 3, 8, 12)
    for x in (-14, 14):
        town.box(x, range(GROUND, 76), range(91, 97), lambda x, y, z: "calcite" if y % 4 else "smooth_quartz")
        town.box(x, 76, range(91, 97), "smooth_quartz_slab")
        for y in (FEET + 4, FEET + 8):
            town.put(x - (1 if x > 0 else -1), y, 92, "smooth_quartz_slab")
            town.put(x - (1 if x > 0 else -1), y - 1, 92, "lantern[hanging=true]")
    for step in range(3):
        town.box(wide, range(FEET, FEET + step), 92 + step, "smooth_quartz")
        town.box(wide, FEET + step, 92 + step, "smooth_quartz_stairs[facing=south]")
    town.box(wide, range(FEET, floor + 1), 95, "smooth_quartz")
    town.box(wide, floor, range(96, 123),
             lambda x, y, z: "polished_andesite" if (x % 4 == 0 or z % 4 == 2) else "smooth_quartz")

    town.box(range(-12, 13), range(floor + 1, 80), range(98, hall_end + 1), "air")
    town.box((-13, 13), range(GROUND, 80), range(front_z, 123), "smooth_quartz")
    town.box(wide, range(GROUND, 80), 122, "smooth_quartz")
    town.box(wide, range(floor + 1, 80), front_z, lambda x, y, z: "calcite" if y % 4 else "smooth_quartz")
    town.box(wide, 80, range(front_z, 123), "smooth_quartz")
    for x in (-9, -3, 3, 9):
        for z in range(101, hall_end, 6):
            town.put(x, 80, z, "ochre_froglight")
    for x in (-8, 0, 8):
        for z in range(101, hall_end, 6):
            town.put(x, floor, z, "ochre_froglight")
    for x in (-13, 13):
        for z in range(101, hall_end, 6):
            town.put(x, floor + 4, z, "ochre_froglight")
    for x in (-12, 12):
        for z in range(102, hall_end, 6):
            town.box(x, range(floor + 1, 80), z, "quartz_pillar")

    for x in (-1, 0, 1):
        for y, half in ((floor + 1, "lower"), (floor + 2, "upper")):
            town.put(x, y, front_z, f"iron_door[facing=south,half={half},hinge=left]")
        town.box(x, range(floor + 3, floor + 6), front_z, "cut_copper" if x == 0 else "exposed_cut_copper")
    town.box((-2, 2), range(floor + 1, floor + 6), 96, "quartz_pillar")
    town.box(range(-2, 3), floor + 6, 96, "gold_block")
    town.box(range(-1, 2), floor + 7, 96, "quartz_slab")
    for x in (-10, -6, -5, 5, 6, 10):
        town.box(x, range(floor + 2, floor + 8), front_z, "brown_stained_glass_pane")

    for x in columns:
        town.put(x, floor + 1, 94, "chiseled_quartz_block")
        town.box(x, range(floor + 2, 77), 94, "quartz_pillar")
        town.put(x, 77, 94, "chiseled_quartz_block")
    for x in (-5, 5):
        town.put(x, floor + 1, 95, "quartz_bricks")
        town.put(x, floor + 2, 95, "lantern")
    town.box(wide, 78, range(94, 97), "quartz_bricks")
    town.box(wide, 79, range(94, 97), "smooth_quartz")
    town.box(wide, 80, 94, lambda x, y, z: "gold_block" if x % 4 == 0 else "chiseled_quartz_block")
    town.box(wide, 80, range(95, 97), "smooth_quartz")
    town.box(wide, 81, 93, "quartz_slab[type=top]")
    town.box(wide, 80, 93, "quartz_stairs[facing=south,half=top]")
    town.box(range(-4, 5), range(77, 80), 93, "smooth_quartz")
    for x in (-5, 5):
        town.box(x, range(77, 80), 93, "gold_block")
    for x in (-4, 4):
        town.put(x, 76, 93, "lantern[hanging=true]")
    for x in (-5, 0, 5):
        town.put(x, 77, 95, "lantern[hanging=true]")
    panel = [[x, y, 93] for y in (79, 78, 77) for x in range(4, -5, -1)]
    for i, (x, y, z) in enumerate(panel):
        row, part = divmod(i, 9)
        town.put(x, y, z, f"shop_board[facing=north,part={part},shop={blocks.BANK_ROWS[row]}]")
    town.bank_panel = {"cells": panel, "facing": "north"}

    for half, low, high, lean, z in ((11, 81, 85, 1, 96), (8, 87, 89, 3, 97)):
        left, right = -half + lean, half + lean
        for x in range(left, right + 1):
            for y in range(low, high + 1):
                town.put(x, y, z, "calcite")
                town.put(x, y, z + 14, "quartz_block")
            town.box(x, high + 1, range(z - 2, z + 15), "smooth_quartz")
            town.put(x, high + 1, z - 2, "gold_block" if x % 4 == 0 else "chiseled_quartz_block")
            town.put(x, high + 2, z - 2, "quartz_slab")
        town.box((left, right), range(low, high + 1), range(z, z + 15), "quartz_block")
        for i, x in enumerate(range(left, right + 1)):
            if x in (left, right) or i % 3 == 0:
                town.box(x, range(low, high + 1), z - 1, "quartz_pillar")
            elif i % 3 == 1 or half == 11:
                town.box(x, range(low + 1, high), z, "brown_stained_glass_pane")
                if i % 3 == 1:
                    town.put(x, low, z + 1, "ochre_froglight")
    for i in range(6):
        x0, x1, y = -6 + i + 3, 6 - i + 3, 91 + i // 2
        if i % 2 == 0:
            town.box(range(x0, x1 + 1), y, range(97, 108), "oxidized_cut_copper")
        else:
            town.box(range(x0, x1 + 1), y, range(97, 108), "oxidized_cut_copper_slab")
    town.box(3, range(94, 97), 97, "quartz_pillar")
    town.put(3, 97, 97, "gold_block")
    town.put(3, 98, 97, "lightning_rod")
    town.bank_hall = {"min": [-12, floor + 1, 98], "max": [12, 79, hall_end]}


def build():
    town = Town()
    paving(town)
    for number, s in enumerate(SHOPS):
        build_shop(town, s, number)
    closed_house(Front(town, "east", 7 + FILLER["offset"], FILLER["z"], FILLER["width"]), FILLER, 8, 1)
    yard(town)
    square(town)
    gringotts(town)
    beams(town)
    for z in (-6, 17, 60, 83):
        west, east = faces(z)
        for x in (west + 2,) if z % 2 == 0 else (east - 2,):
            lamp_post(town, x, z)
    blocks.connect(town.blocks)
    town.lane = lane(town)
    for info, s in zip(town.shops, SHOPS):
        info["window"] = window_spot(town, s, info)
    return town


def free(town, x, z):
    """Room for a person on the street."""
    return (town.blocks.get((x, GROUND, z), blocks.AIR).name in blocks.FULL
            and all(town.blocks.get((x, y, z), blocks.AIR).name == "air" for y in (FEET, FEET + 1)))


def lane(town):
    """The way along the street that people walk, a point every few blocks near the worn stones."""
    points = []
    for z in LANE:
        west, east = faces(z) if -18 < z < 91 else (-6, 6)
        open_here = [x for x in range(west + 1, east)
                     if all(free(town, x + dx, z) for dx in (-1, 0, 1))]
        points.append([min(open_here, key=lambda x: (abs(x - worn_line(z)), -x)), FEET, z])
    return points


def window_spot(town, s, info):
    """Where to stand to look in a shop window."""
    front = Front(town, s["side"], (-7 if s["side"] == "west" else 7) + s["offset"], s["z"], s["width"])
    door = info["door"][2] - s["z"]
    panes = [u for u in range(1, s["width"] - 1) if abs(u - door) > 1]
    for u in sorted(panes, key=lambda u: (abs(u - panes[len(panes) // 2]), u)):
        x, y, z = front.pos(u, FEET, -2)
        if free(town, x, z):
            return [x, y, z]
    raise ValueError(f"no room in front of a window of {s['name']}")


def slices(grid, length=16):
    """Boxes along the street, each as low and as narrow as what is in it, so there is little air to store."""
    solid = [pos for pos, block in grid.items() if block.name != "air"]
    first, last = min(z for _, _, z in solid), max(z for _, _, z in solid)
    for z0 in range(first, last + 1, length):
        part = [pos for pos in solid if z0 <= pos[2] < z0 + length]
        low = [min(axis) for axis in zip(*part)]
        high = [max(axis) for axis in zip(*part)]
        low[1], low[2], high[2] = GROUND, z0, min(z0 + length - 1, last)
        yield tuple(low), tuple(b - a + 1 for a, b in zip(low, high))


def template(town, origin, size):
    palette, numbers, out = [], {}, []
    x0, y0, z0 = origin
    for y in range(size[1]):
        for z in range(size[2]):
            for x in range(size[0]):
                world = (x0 + x, y0 + y, z0 + z)
                state = town.blocks.get(world, blocks.AIR)
                if state not in numbers:
                    numbers[state] = len(palette)
                    namespace = blocks.MOD if state.name in blocks.MOD_BLOCKS else "minecraft"
                    entry = {"Name": f"{namespace}:{state.name}"}
                    if state.properties:
                        entry["Properties"] = dict(state.properties)
                    palette.append(entry)
                block = {"pos": [x, y, z], "state": numbers[state]}
                if world in town.nbt:
                    block["nbt"] = town.nbt[world]
                out.append(block)
    return {"DataVersion": 3955, "size": list(size), "palette": palette, "blocks": out, "entities": []}


def files(town=None):
    """The templates by number and the text of street.json."""
    town = town or build()
    templates, listed = [], []
    lows, highs = [], []
    for number, (origin, size) in enumerate(slices(town.blocks)):
        templates.append(nbt.dumps(template(town, origin, size)))
        listed.append({"id": f"{NAMESPACE}:alley/street_{number}", "pos": list(origin)})
        lows.append(origin)
        highs.append([o + s - 1 for o, s in zip(origin, size)])
    data = {
        "templates": listed,
        "bounds": {"min": [min(axis) for axis in zip(*lows)], "max": [max(axis) for axis in zip(*highs)]},
        "arch": {"cell": list(ARCH), "facing": "south"},
        "arrival": list(ARRIVAL),
        "entrances": [list(spot) for spot in ENTRANCES],
        "lane": town.lane,
        "ollivander": town.ollivander,
        "bank_hall": town.bank_hall,
        "bank_panel": town.bank_panel,
        "knockturn": town.knockturn,
        "shops": town.shops,
    }
    return templates, json.dumps(data, separators=(",", ":")) + "\n"
