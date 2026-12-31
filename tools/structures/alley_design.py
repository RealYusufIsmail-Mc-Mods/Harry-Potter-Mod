"""A picture of a design for Diagon Alley (#47). The street runs from the arch (z 0) to Gringotts.

    uv run --no-project --python 3.12 --with numpy --with pillow python tools/structures/alley_design.py build/alley
"""

import math
import sys
import zlib
from pathlib import Path

import numpy as np
from PIL import Image, ImageDraw, ImageFont

import blocks
import preview

LENGTH = 74
WOODS = ("oak", "spruce", "birch", "dark_oak", "mangrove", "cherry", "warped", "crimson", "acacia", "jungle")
COLOURS = ("white", "orange", "magenta", "light_blue", "yellow", "lime", "pink", "gray", "light_gray", "cyan", "purple",
           "blue", "brown", "green", "red", "black")
STONE = {"quartz": "quartz_block_top", "smooth_quartz": "quartz_block_bottom", "cut_copper": "cut_copper",
         "deepslate_tile": "deepslate_tiles", "deepslate_brick": "deepslate_bricks", "brick": "bricks",
         "stone_brick": "stone_bricks", "nether_brick": "nether_bricks", "red_nether_brick": "red_nether_bricks",
         "prismarine_brick": "prismarine_bricks", "dark_prismarine": "dark_prismarine", "mud_brick": "mud_bricks",
         "polished_diorite": "polished_diorite", "cobblestone": "cobblestone", "andesite": "andesite",
         "oxidized_cut_copper": "oxidized_cut_copper", "exposed_cut_copper": "exposed_cut_copper",
         "weathered_cut_copper": "weathered_cut_copper", "blackstone": "blackstone", "stone": "stone",
         "polished_blackstone": "polished_blackstone", "tuff_brick": "tuff_bricks", "purpur": "purpur_block"}
FULL = {"quartz_block": "quartz_block_side", "smooth_quartz": "quartz_block_bottom", "quartz_bricks": "quartz_bricks",
        "quartz_pillar": ("quartz_pillar", "quartz_pillar_top"), "chiseled_quartz_block": "chiseled_quartz_block",
        "calcite": "calcite", "polished_diorite": "polished_diorite", "gold_block": "gold_block",
        "bookshelf": ("bookshelf", "oak_planks"), "copper_block": "copper_block", "cut_copper": "cut_copper",
        "deepslate_tiles": "deepslate_tiles", "nether_bricks": "nether_bricks", "prismarine_bricks": "prismarine_bricks",
        "oxidized_cut_copper": "oxidized_cut_copper", "exposed_cut_copper": "exposed_cut_copper",
        "weathered_cut_copper": "weathered_cut_copper", "blackstone": "blackstone", "tuff_bricks": "tuff_bricks",
        "polished_blackstone": "polished_blackstone", "stone": "stone", "polished_andesite": "polished_andesite",
        "barrel": ("barrel_side", "barrel_top"), "hay_block": ("hay_block_side", "hay_block_top"),
        "shroomlight": "shroomlight", "flowering_azalea_leaves": "flowering_azalea_leaves",
        "azalea_leaves": "azalea_leaves", "pumpkin": ("pumpkin_side", "pumpkin_top"), "packed_mud": "packed_mud",
        "melon": ("melon_side", "melon_top"), "amethyst_block": "amethyst_block", "sponge": "sponge",
        "emerald_block": "emerald_block", "purpur_block": "purpur_block",
        "purpur_pillar": ("purpur_pillar", "purpur_pillar_top"),
        "ochre_froglight": ("ochre_froglight_side", "ochre_froglight_top"), "bamboo_mosaic": "bamboo_mosaic", "mushroom_stem": "mushroom_stem", "snow_block": "snow"}
for wood in WOODS:
    STONE[wood] = f"{wood}_planks"
    FULL[f"{wood}_planks"] = f"{wood}_planks"
    log = "stem" if wood in ("warped", "crimson") else "log"
    FULL[f"stripped_{wood}_{log}"] = (f"stripped_{wood}_{log}", f"stripped_{wood}_{log}_top")
for colour in COLOURS:
    for kind in ("wool", "concrete", "terracotta"):
        FULL[f"{colour}_{kind}"] = f"{colour}_{kind}"
    FULL[f"{colour}_glazed_terracotta"] = f"{colour}_glazed_terracotta"

LIKE = {"_stairs": "brick_stairs", "_slab": "dark_oak_slab", "_wall": "brick_wall", "_fence": "dark_oak_fence",
        "_trapdoor": "spruce_trapdoor", "_door": "dark_oak_door", "_pane": "glass_pane"}
for ending, like in LIKE.items():
    stems = [f"{c}_stained_glass" for c in COLOURS] if ending == "_pane" else WOODS if ending in ("_fence", "_door") \
        else (*WOODS, "iron", "copper") if ending == "_trapdoor" else STONE
    for stem in stems:
        blocks.TABLE.setdefault(stem + ending, blocks.TABLE[like])
blocks.TABLE.setdefault("iron_bars", blocks.TABLE["glass_pane"])
for name in FULL:
    blocks.TABLE.setdefault(name, {"properties": {}, "default": {}})
for colour in COLOURS:
    blocks.TABLE.setdefault(f"{colour}_carpet", {"properties": {}, "default": {}})
blocks.TABLE["shop_sign"] = {"properties": {"facing": list(blocks.STEPS), "shop": [str(n) for n in range(40)]},
                             "default": {"facing": "east", "shop": "0"}}
blocks.TABLE["hanging_board"] = blocks.TABLE["shop_sign"]
blocks.FULL |= set(FULL) - {"flowering_azalea_leaves", "azalea_leaves"}

SIGNS = []
PEOPLE = []
old_parts, old_light = preview.parts, blocks.light


def light(block):
    return 15 if block.name in ("shroomlight", "ochre_froglight") else old_light(block)


blocks.light = light


def parts(block):
    name = block.name
    if name in ("shop_sign", "hanging_board"):
        side = block.get("facing")
        n = block.get("shop")
        if name == "shop_sign":
            return []
        along = side in ("north", "south")
        box = (1, 1, 7, 15, 12, 9) if along else (7, 1, 1, 9, 12, 15)
        chain = [(3, 12, 7.5, 4, 16, 8.5), (12, 12, 7.5, 13, 16, 8.5)] if along else \
            [(7.5, 12, 3, 8.5, 16, 4), (7.5, 12, 12, 8.5, 16, 13)]
        return [(box, preview.sides(f"board_{n}", "dark_oak_planks"))] + [(c, preview.sides("chain")) for c in chain]
    if name == "fascia":
        faces = ["dark_oak_planks"] * 6
        faces[1 if block.get("facing") == "east" else 0] = f"fascia_{block.get('shop')}_{block.get('tile')}"
        return [((0, 0, 0, 16, 16, 16), tuple(faces))]
    if name in FULL:
        entry = FULL[name]
        side, top = entry if isinstance(entry, tuple) else (entry, entry)
        return [((0, 0, 0, 16, 16, 16), preview.sides(side, top))]
    if name == "iron_bars":
        return [(box, preview.sides("iron_bars")) for box in blocks.boxes(block)]
    return old_parts(block)


def material(name):
    for ending in ("_stairs", "_slab", "_wall", "_fence"):
        if name.endswith(ending) and name[:-len(ending)] in STONE:
            return STONE[name[:-len(ending)]]
    return old_material(name)


old_material, preview.material, preview.parts = preview.material, material, parts


def chance(*where):
    return zlib.crc32(repr(where).encode()) % 100


def centre(z):
    """The middle of the crooked street."""
    return round(2.6 * math.sin(z / LENGTH * math.tau * 0.9 + 0.4) - 1.0)


class Town:
    def __init__(self):
        self.blocks = {}

    def put(self, x, y, z, state):
        self.blocks[x, y, z] = blocks.state(state)


class Front:
    """Puts blocks relative to one shop: u along the street, y up, d into the building. d below 0 is over the street."""

    def __init__(self, town, side, face, z, width):
        self.town, self.side, self.face, self.z, self.width = town, side, face, z, width
        out, into = ("east", "west") if side == "west" else ("west", "east")
        self.names = {"OUT": out, "IN": into, "LOW": "north", "HIGH": "south"}

    def put(self, u, y, d, state):
        for word, name in self.names.items():
            state = state.replace(word, name)
        self.town.put(self.face - d if self.side == "west" else self.face + d, y, self.z + u, state)

    def box(self, us, ys, ds, state):
        for u in us:
            for y in ys:
                for d in ds:
                    self.put(u, y, d, state(u, y, d) if callable(state) else state)


def shop(town, side, z, width, style, number):
    face = centre(z + width // 2) + (-5 if side == "west" else 5)
    front = Front(town, side, face, z, width)
    s = style
    last, depth = width - 1, 8
    us = range(width)
    wood, trim = s["wood"], s["trim"]
    frame = f"stripped_{wood}_{'stem' if wood in ('warped', 'crimson') else 'log'}"

    front.box(us, [0], range(-1, depth), "stone_bricks")
    front.box(us, range(1, 5), range(0, depth), lambda u, y, d: s["front"] if d == 0 or u in (0, last) or d == depth - 1
              else "air")
    front.box(range(1, last), [0], range(1, depth - 1), "spruce_planks")
    front.box(range(1, last), range(1, 4), [depth - 2], s.get("shelf", "bookshelf"))
    for u in range(2, last - 1, 3):
        front.put(u, 4, 3, "ochre_froglight")
        front.put(u, 4, 1, "ochre_froglight")

    door = s.get("door", last - 2)
    for u in us:
        pillar = u in (0, last)
        if pillar:
            front.box([u], range(1, 4), [0], s["pillar"])
            front.put(u, 4, 0, s["pillar"])
        elif u == door:
            front.put(u, 1, 0, f"{wood}_door[facing=IN,half=lower]")
            front.put(u, 2, 0, f"{wood}_door[facing=IN,half=upper]")
            front.put(u, 3, 0, "yellow_stained_glass_pane")
        elif u in (door - 1, door + 1):
            front.box([u], range(1, 4), [0], s["front"])
    window = [u for u in range(1, last) if abs(u - door) > 1]
    for u in window:
        front.put(u, 1, 0, "air")
        front.put(u, 2, 0, "air")
        front.put(u, 3, 0, "air")
        front.put(u, 1, 0, s["goods"][(u + number) % len(s["goods"])])
        front.put(u, 1, -1, f"{trim}_stairs[facing=IN,half=top]")
        front.put(u, 2, -1, "glass_pane")
        front.put(u, 3, -1, "glass_pane")
        front.put(u, 4, -1, f"{trim}_stairs[facing=IN]")
        if chance(number, u) < 45:
            front.put(u, 2, 0, s["goods"][(u * 2 + number) % len(s["goods"])])
    for u in (window[0], window[-1]):
        front.put(u, 2, -1, f"{trim}_fence")
        front.put(u, 3, -1, f"{trim}_fence")

    front.box(us, [5], range(0, depth), f"{wood}_planks")
    SIGNS.append((s["name"], s["sign"], width))
    for u in us:
        tile = width - 1 - u if side == "west" else u
        x = face + 1 if side == "west" else face - 1
        town.blocks[x, 5, z + u] = blocks.State("fascia", (("facing", front.names["OUT"]), ("shop", len(SIGNS) - 1),
                                                            ("tile", tile)))
    if s.get("awning"):
        for u in us:
            colour = s["awning"][u % len(s["awning"])]
            front.put(u, 4, -1, f"{colour}_wool")
            front.put(u, 4, -2, f"{colour}_carpet")

    y, jut, shift = 6, s.get("jut", 1), 0
    for floor in range(s["floors"]):
        out = -min(jut + (floor if s.get("lean") else 0), 2) if jut else 0
        shift = s.get("shift", 0) if floor == s["floors"] - 1 else 0
        wall = s["walls"][floor % len(s["walls"])]
        for u in us:
            uu = u + shift
            post = u in (0, last) or (width > 7 and u == width // 2)
            for h in range(3):
                for d in range(out, depth):
                    edge = d == out or d == depth - 1 or u in (0, last)
                    front.put(uu, y + h, d, "air" if not edge else frame if post and d == out else wall)
            front.put(uu, y + 3, out, s.get("beam", f"{trim}_planks"))
            for d in range(out + 1, depth):
                front.put(uu, y + 3, d, f"{wood}_planks")
            if floor and out < -min(jut + (floor - 1 if s.get("lean") else 0), 2):
                front.put(uu, y - 1, out, f"{trim}_stairs[facing=IN,half=top]")
        panes = [u for u in range(1, last) if u != width // 2] if width > 7 else list(range(2, last - 1))
        if width > 7:
            panes = [u for u in panes if u not in (1, last - 1) or width > 8]
        for u in panes:
            for h in (0, 1):
                front.put(u + shift, y + h + (0 if floor else 0), out, s.get("glass", "yellow_stained_glass_pane"))
            front.put(u + shift, y + 2, out, f"{trim}_planks")
            front.put(u + shift, y + 1, out + 1, "ochre_froglight" if chance(number, floor, u) < 62 else "air")
        ends = (panes[0] - 1, panes[-1] + 1)
        if s.get("shutters") and width <= 7:
            for u in ends:
                for h in (0, 1):
                    front.put(u + shift, y + h, out - 1, f"{s['shutters']}_trapdoor[facing=OUT,open=true]")
        if s.get("flowers") and floor % 2 == 0:
            for u in panes:
                front.put(u + shift, y - 1, out - 1, f"{trim}_trapdoor[facing=OUT,half=top]")
                front.put(u + shift, y, out - 1, "flowering_azalea_leaves" if chance(u, y, number) < 60 else "azalea_leaves")
        y += 4
    roof(front, s, y, out, depth, width, shift, number)
    board(front, s, number, door)
    clutter(front, s, number, door, window)


def roof(front, s, y, out, depth, width, shift, number):
    tile, block = s["roof"], STONE[s["roof"]]
    block = {"brick": "bricks", "nether_brick": "nether_bricks"}.get(tile, block)
    wall = s["walls"][-1]
    kind = s.get("top", "gable")
    if kind == "gable":
        rise = 0
        low, high = -1, width
        while low <= high:
            for d in range(out - 1, depth + 1):
                if low == high:
                    front.box([low + shift], [y + rise - 1, y + rise], [d], block)
                    front.put(low + shift, y + rise + 1, d, f"{tile}_slab")
                else:
                    for u, facing in ((low, "HIGH"), (high, "LOW")):
                        front.put(u + shift, y + rise, d, f"{tile}_stairs[facing={facing}]")
                        front.put(u + shift, y + rise - 1, d, block if rise else f"{tile}_stairs[facing={facing},half=top]")
                        if rise and s.get("steep", True):
                            front.put(u + shift, y + rise, d, block)
                            front.put(u + shift, y + rise + 1, d, f"{tile}_stairs[facing={facing}]")
            for u in range(low + 1, high):
                for h in (0, 1):
                    front.put(u + shift, y + rise + h, out, wall)
            step = 2 if s.get("steep", True) and rise else 1
            rise, low, high = rise + step, low + 1, high - 1
        mid = (width - 1) / 2
        for u in {math.floor(mid), math.ceil(mid)}:
            front.put(u + shift, y + 1, out, "yellow_stained_glass_pane")
            front.put(u + shift, y + 2, out, "yellow_stained_glass_pane")
            front.put(u + shift, y + 1, out + 1, "ochre_froglight")
    else:
        for i in range(5):
            for u in range(-1 if i == 0 else 0, width + (1 if i == 0 else 0)):
                front.put(u + shift, y + i, out - 1 + i, f"{tile}_stairs[facing=IN]")
                for d in range(out + i, depth):
                    front.put(u + shift, y + i, d, block)
        for u in (width // 2 - 1, width // 2 + 1):
            front.put(u + shift, y + 1, out, s["walls"][-1])
            front.put(u + shift, y + 2, out, s["walls"][-1])
        front.put(width // 2 + shift, y + 1, out, "yellow_stained_glass_pane")
        front.put(width // 2 + shift, y + 2, out, "yellow_stained_glass_pane")
        front.put(width // 2 + shift, y + 1, out + 1, "ochre_froglight")
        for u, facing in ((width // 2 - 1, "HIGH"), (width // 2 + 1, "LOW")):
            for d in range(out - 1, out + 3):
                front.put(u + shift, y + 3, d, f"{tile}_stairs[facing={facing}]")
        for d in range(out - 1, out + 3):
            front.put(width // 2 + shift, y + 3, d, block)
            front.put(width // 2 + shift, y + 4, d, f"{tile}_slab")
    u = 1 if number % 2 else width - 2
    top = y + (9 if kind == "gable" else 8) + number % 3
    for h in range(y + 2, top):
        front.put(u + shift, h, 4, "bricks" if chance(h, number) < 85 else "mud_bricks")
        if number % 3 == 0:
            front.put(u + shift, h, 5, "bricks")
    front.put(u + shift, top, 4, "brick_wall")
    front.put(u + shift, top + 1, 4, "brick_wall")


def board(front, s, number, door):
    index = len(SIGNS) - 1
    u = 0 if door > front.width // 2 else front.width - 1
    front.put(u, 5, -2, f"{s['trim']}_fence")
    front.put(u, 4, -2, f"hanging_board[facing=LOW,shop={index}]")
    other = front.width - 1 - u
    front.put(other, 5, -2, f"{s['trim']}_fence")
    front.put(other, 4, -2, "lantern[hanging=true]")
    front.shop_index = index
    front.town.names = getattr(front.town, "names", [])
    front.town.names.append((front.side, front.face, front.z, front.width, index))


def clutter(front, s, number, door, window):
    for i, thing in enumerate(s.get("outside", ())):
        u = window[i % len(window)] if i < len(window) else door + 1
        for h, block in enumerate(thing):
            front.put(u, 1 + h, -2, block)


def paving(town):
    for z in range(-6, LENGTH + 24):
        c = centre(min(max(z, 0), LENGTH))
        for x in range(c - 13, c + 14):
            roll = chance(x, z, "paving")
            block = "cobblestone" if roll < 46 else "stone_bricks" if roll < 62 else "andesite" if roll < 78 \
                else "mossy_cobblestone" if roll < 86 else "cracked_stone_bricks" if roll < 92 else "gravel"
            if abs(x - c) == 0 and roll > 20:
                block = "polished_andesite"
            town.blocks.setdefault((x, 0, z), blocks.state(block))


def gringotts(town, z):
    """White, three storeys, each pushed over a little further than the one below."""
    mid = centre(LENGTH)
    half = 9

    def put(x, y, zz, state):
        town.put(mid + x, y, z + zz, state)

    for step in range(3):
        for x in range(-half - 1 + step, half + 2 - step):
            for zz in range(-6 + step, 0):
                put(x, 1 + step, zz, "smooth_quartz" if zz > -6 + step else "quartz_stairs[facing=south]")
    for storey, (base, height, lean) in enumerate(((4, 8, 0), (13, 6, 1), (20, 5, 2))):
        inset = storey * 2
        low, high = -half + inset + lean, half - inset + lean
        for x in range(low, high + 1):
            for y in range(base, base + height):
                for zz in range(inset // 2, 14):
                    edge = x in (low, high) or zz in (inset // 2, 13)
                    if edge:
                        put(x, y, zz, "calcite" if zz == inset // 2 else "quartz_block")
            for zz in range(inset // 2 - 2, 14):
                put(x, base + height, zz, "chiseled_quartz_block" if zz == inset // 2 - 2 and x % 2 else "smooth_quartz")
            put(x, base + height + 1, inset // 2 - 2, "quartz_slab")
        columns = [x for x in range(low, high + 1, 3)]
        columns = sorted(set(columns) | {high})
        for i, x in enumerate(columns):
            for y in range(base, base + height):
                bend = round((y - base) / height * 0.9) if storey == 0 else 0
                put(x + bend, y, inset // 2 - 2, "quartz_pillar")
            put(x, base, inset // 2 - 2, "chiseled_quartz_block")
        for a, b in zip(columns, columns[1:]):
            for x in range(a + 1, b):
                if storey == 0 and abs(x) <= 1:
                    continue
                for y in range(base + 2, base + height - 1):
                    put(x, y, inset // 2, "brown_stained_glass_pane")
                    put(x, y, inset // 2 + 1, "ochre_froglight" if y == base + 3 else "air")
    for x in range(-1, 2):
        for y in range(4, 9):
            put(x, y, 0, "exposed_cut_copper" if x else "cut_copper")
            put(x, y, -1, "air")
            put(x, y, -2, "air")
    for x in (-2, 2):
        for y in range(4, 11):
            put(x, y, -2, "quartz_pillar")
    for x in range(-3, 4):
        put(x, 10, -2, "gold_block" if abs(x) < 3 else "chiseled_quartz_block")
        put(x, 11, -3, "quartz_slab")
    for rise in range(5):
        for x in range(-half + 6 + rise, half - 6 - rise + 5):
            for zz in range(1, 13):
                put(x, 26 + rise, zz, "oxidized_cut_copper" if zz > 1 else "quartz_block")
    for y in range(27, 34):
        put(2, y, 6, "gold_block" if y > 31 else "quartz_pillar")
    SIGNS.append(("Gringotts", ((238, 234, 224), (150, 104, 30)), 7))
    for x in (-half, half):
        put(x, 4, -4, "quartz_pillar")
        put(x, 5, -4, "lantern")
    for x in (-4, 4):
        put(x, 4, -4, "quartz_block")
        put(x, 5, -4, "lantern")


STYLES = {
    "Ollivanders": dict(floors=2, wood="dark_oak", trim="dark_oak", front="dark_oak_planks", pillar="stripped_dark_oak_log", 
                        walls=["brown_terracotta", "black_terracotta"], roof="deepslate_tile", goods=["dark_oak_planks", "red_terracotta", "brown_terracotta"],
                        glass="brown_stained_glass_pane", lean=True, sign=((20, 14, 12), (232, 188, 84)), beam="dark_oak_planks"),
    "Flourish & Blotts": dict(floors=3, wood="spruce", trim="warped", front="warped_planks", pillar="warped_planks", 
                              walls=["white_terracotta", "mushroom_stem"], roof="brick", goods=["bookshelf"], flowers=True, shutters="warped", outside=[["bookshelf", "bookshelf"], ["barrel"]],
                              sign=((18, 70, 66), (250, 232, 180))),
    "Eeylops Owls": dict(floors=2, wood="spruce", trim="spruce", front="spruce_planks", pillar="stripped_spruce_log", 
                         walls=["orange_terracotta", "yellow_terracotta"], roof="deepslate_tile", goods=["hay_block", "iron_bars"], top="mansard", outside=[["barrel", "iron_bars"], ["iron_bars", "iron_bars"]],
                         sign=((92, 58, 30), (255, 240, 205)), shelf="hay_block"),
    "Fortescue's Ices": dict(floors=2, wood="cherry", trim="cherry", front="cherry_planks", pillar="cherry_planks",
                             walls=["white_terracotta", "pink_terracotta"], roof="oxidized_cut_copper", goods=["pink_wool", "white_wool", "lime_wool", "yellow_wool"], awning=["pink", "white"], flowers=True, shutters="cherry",
                             sign=((240, 150, 176), (255, 255, 255))),
    "Potage's Cauldrons": dict(floors=3, wood="oak", trim="spruce", front="bricks", pillar="stone_bricks", 
                               walls=["mushroom_stem", "white_terracotta"], roof="deepslate_tile", goods=["cauldron", "copper_block"], outside=[["cauldron", "cauldron", "cauldron"], ["cauldron", "cauldron"], ["cauldron"]], shutters="spruce", lean=True,
                               sign=((60, 60, 66), (255, 176, 84)), shelf="copper_block"),
    "Madam Malkin's": dict(floors=2, wood="dark_oak", trim="crimson", front="purpur_block", pillar="purpur_pillar",
                           walls=["magenta_terracotta", "white_terracotta"], roof="nether_brick", goods=["purple_wool", "black_wool", "blue_wool", "red_wool"], awning=["purple", "magenta"], top="mansard",
                           sign=((74, 30, 96), (250, 214, 255)), shelf="black_wool"),
    "Quality Quidditch": dict(floors=3, wood="oak", trim="mangrove", front="mangrove_planks", pillar="stripped_mangrove_log",
                              walls=["yellow_terracotta", "white_terracotta"], roof="brick", goods=["hay_block", "red_wool", "yellow_wool"], awning=["red", "yellow"], shutters="mangrove",
                              sign=((140, 22, 26), (255, 214, 96))),
    "Apothecary": dict(floors=2, wood="spruce", trim="dark_oak", front="green_terracotta", pillar="stripped_dark_oak_log",
                       walls=["lime_terracotta", "green_terracotta"], roof="deepslate_tile", goods=["melon", "pumpkin", "amethyst_block", "sponge"], glass="lime_stained_glass_pane", outside=[["barrel"], ["barrel", "barrel"]], lean=True,
                       sign=((24, 66, 34), (214, 246, 180)), shelf="barrel"),
    "Magical Menagerie": dict(floors=2, wood="jungle", trim="oak", front="oak_planks", pillar="stripped_oak_log",
                              walls=["light_blue_terracotta", "white_terracotta"], roof="weathered_cut_copper", goods=["iron_bars", "hay_block"], flowers=True, outside=[["iron_bars", "iron_bars"]],
                              sign=((24, 52, 110), (255, 236, 170))),
    "Gambol & Japes": dict(floors=3, wood="acacia", trim="acacia", front="orange_terracotta", pillar="stripped_acacia_log",
                           walls=["orange_terracotta", "yellow_terracotta"], roof="nether_brick", goods=["lime_wool", "magenta_wool", "orange_wool"], awning=["orange", "purple"], top="mansard",
                           sign=((236, 110, 20), (255, 255, 255))),
    "Obscurus Books": dict(floors=3, wood="dark_oak", trim="dark_oak", front="spruce_planks", pillar="stripped_dark_oak_log",
                           walls=["light_gray_terracotta", "mushroom_stem"], roof="deepslate_tile", goods=["bookshelf"], shutters="dark_oak", flowers=True, lean=True,
                           sign=((26, 32, 74), (230, 230, 250))),
    "The Daily Prophet": dict(floors=2, wood="birch", trim="spruce", front="bricks", pillar="stone_bricks",
                              walls=["mushroom_stem", "bricks"], roof="brick", goods=["white_wool", "light_gray_wool"], outside=[["barrel"]],
                              sign=((240, 236, 220), (20, 20, 20))),
}
WEST = [("Fortescue's Ices", 8), ("Flourish & Blotts", 9), ("Potage's Cauldrons", 7), ("Madam Malkin's", 9), ("Eeylops Owls", 7),
        ("Ollivanders", 7), ("Quality Quidditch", 9), ("The Daily Prophet", 8)]
EAST = [("The Daily Prophet", 7), ("Eeylops Owls", 9), ("Quality Quidditch", 7), ("Apothecary", 7), ("Gambol & Japes", 9), ("Magical Menagerie", 8),
        ("Obscurus Books", 7), ("Madam Malkin's", 9)]
EXTRA = {("west", 7): dict(name="Slug & Jiggers", sign=((22, 60, 40), (226, 240, 180)), goods=["melon", "amethyst_block", "sponge"]), ("east", 0): dict(name="Owl Post", sign=((110, 24, 24), (255, 226, 160))), ("east", 1): dict(name="Wiseacre's", sign=((30, 44, 84), (250, 220, 140)), goods=["amethyst_block", "copper_block", "gold_block"], outside=[["barrel"]], shelf="barrel"),
         ("east", 2): dict(name="Scribbulus", sign=((40, 60, 40), (250, 236, 190)), awning=None, goods=["white_wool", "bookshelf", "black_wool"]), ("east", 7): dict(name="Twilfitt's")}


def build():
    town = Town()
    paving(town)
    for side, row in (("west", WEST), ("east", EAST)):
        z = 1 if side == "west" else 0
        for i, (name, width) in enumerate(row):
            style = {**STYLES[name], "name": name, **EXTRA.get((side, i), {})}
            shop(town, side, z, width, style, i * 2 + (side == "east"))
            z += width + (1 if i in (2, 5) else 0)
        print(side, "ends at", z)
    gringotts(town, LENGTH + 3)
    for z in (12, 27, 43, 58):
        c = centre(z)
        for x in (c - 4, c + 4):
            if (x, 1, z) not in town.blocks or town.blocks[x, 1, z].name == "air":
                town.put(x, 1, z, "stone_brick_wall")
                for y in (2, 3):
                    town.put(x, y, z, "dark_oak_fence")
                town.put(x, 4, z, "lantern")
                break
    blocks.connect(town.blocks)
    return town


def crowd(textures):
    def skin(kind, job):
        out = Image.new("RGBA", (64, 64))
        for name in ("villager", f"type/{kind}", f"profession/{job}"):
            raw = textures.jar.read(f"assets/minecraft/textures/entity/villager/{name}.png")
            out.alpha_composite(Image.open(preview.io.BytesIO(raw)).convert("RGBA"))
        return out

    jobs = [("snow", "cleric"), ("plains", "librarian"), ("taiga", "cartographer"), ("swamp", "cleric"),
            ("savanna", "librarian"), ("snow", "shepherd")]
    skins = [skin(*job) for job in jobs]
    for i, (z, across, yaw) in enumerate(((13, 2, 150), (14.3, 1.2, -40), (22, -2, 90), (33, 2, 120), (36, -1.5, 200),
                                          (37, -2.6, -60), (46, 2, 170), (52, -1, 0), (60, 1.6, 160), (66, -1.4, 20),
                                          (67, -0.2, 100))):
        PEOPLE.append((skins[i % len(skins)], (centre(z) + 0.5 + across, 1, z), yaw))


class Scene(preview.Scene):
    def __init__(self, town):
        self.town = town
        keys = np.array(list(town.blocks))
        self.low, self.high = keys.min(0) - 2, keys.max(0) + 3
        self.textures = preview.Textures()
        self.textures.sign_board = lambda: None
        for i, (text, colours, width) in enumerate(SIGNS):
            self.textures.names[f"board_{i}"] = len(self.textures.images)
            self.textures.images.append(self.board(text, *colours))
            for tile, image in enumerate(self.fascia(text, *colours, width)):
                self.textures.names[f"fascia_{i}_{tile}"] = len(self.textures.images)
                self.textures.images.append(image)
        crowd(self.textures)
        self.volume = self.fill()

    @staticmethod
    def fascia(text, back, ink, width):
        image = Image.new("RGBA", (16 * width, 16), (*back, 255))
        draw = ImageDraw.Draw(image)
        dark = tuple(int(c * 0.6) for c in back)
        draw.rectangle((0, 0, 16 * width - 1, 15), outline=(*dark, 255))
        draw.line((1, 14, 16 * width - 2, 14), fill=(*ink, 255))
        draw.line((1, 1, 16 * width - 2, 1), fill=(*ink, 255))
        draw.fontmode = "1"
        size = 12
        while ImageFont.load_default(size).getlength(text) > 16 * width - 6:
            size -= 1
        draw.text((8 * width, 8), text, fill=(*ink, 255), font=ImageFont.load_default(size), anchor="mm")
        whole = np.asarray(image.resize((64 * width, 64), Image.Resampling.NEAREST), float)
        return [whole[:, 64 * i:64 * i + 64] for i in range(width)]

    @staticmethod
    def board(text, back, ink):
        image = Image.new("RGBA", (64, 64), (*back, 255))
        draw = ImageDraw.Draw(image)
        draw.rectangle((1, 17, 62, 58), outline=ink)
        words = text.split(" ")
        lines = [" ".join(words[:-1]), words[-1]] if len(words) > 1 else words
        for i, line in enumerate(lines):
            size = 17
            while ImageFont.load_default(size).getlength(line) > 56:
                size -= 1
            font = ImageFont.load_default(size)
            draw.text((32, 38 + (i - (len(lines) - 1) / 2) * 17), line, fill=(*ink, 255), font=font, anchor="mm")
        return np.asarray(image, float)

    def fill(self):
        shape = self.high - self.low
        states, table, numbers = np.zeros(shape, int), [[]], {}
        solid, glow = np.zeros(shape, bool), np.zeros(shape)
        for pos, block in self.town.blocks.items():
            i = tuple(np.array(pos) - self.low)
            if block.name == "air":
                continue
            if block not in numbers:
                numbers[block] = len(table)
                table.append(preview.parts(block))
            states[i] = numbers[block]
            solid[i] = blocks.opaque(block)
            glow[i] = blocks.light(block)
        block_light = glow.copy()
        for _ in range(14):
            spread = block_light.copy()
            for axis in range(3):
                for step in (1, -1):
                    spread = np.maximum(spread, np.roll(block_light, step, axis) - 1)
            block_light = np.where(solid & (glow == 0), 0, spread)
        open_ = np.ones(shape, bool)
        above = np.zeros((shape[0], shape[2]), bool)
        for y in range(shape[1] - 1, -1, -1):
            open_[:, y] = ~above
            above |= solid[:, y]
        sky = np.where(open_, 15.0, 0)
        for _ in range(14):
            spread = sky.copy()
            for axis in range(3):
                for step in (1, -1):
                    spread = np.maximum(spread, np.roll(sky, step, axis) - 1)
            sky = np.where(solid, 0, spread)
        part = np.zeros(shape, bool)
        for pos, block in self.town.blocks.items():
            part[tuple(np.array(pos) - self.low)] = blocks.opaque(block) and block.name not in blocks.FULL
        for level in (sky, block_light):
            spread = level.copy()
            for axis in range(3):
                for step in (1, -1):
                    spread = np.maximum(spread, np.roll(level, step, axis))
            level[part] = spread[part]
        near = np.zeros(shape)
        for axis in range(3):
            for step in (1, -1):
                near += np.roll(solid, step, axis)
        self.table = table
        return states, sky / 15, block_light / 15, 1 - near * 0.045

    def render(self, eye, rays, evening=False):
        states, sky, lamp, corner = self.volume
        day = 0.42 if evening else 0.94
        outside = day * (0.25 + 0.75 * sky ** 1.6)
        brightness = np.clip(np.maximum(outside, 0.12 + 0.92 * lamp ** 1.3) * corner, 0, 1.1)
        warmth = np.maximum(0, lamp - outside)
        shape = np.array(states.shape)
        table = self.table
        most = max(len(entry) for entry in table)
        box = np.zeros((len(table), most, 6))
        box[:, :, 3:] = -1
        face = np.zeros((len(table), most, 6), int)
        for i, entry in enumerate(table):
            for k, (bounds, textures) in enumerate(entry):
                box[i, k] = np.array(bounds) / 16
                face[i, k] = [self.textures.number(name) for name in textures]
        atlas = np.stack(self.textures.images)
        self.textures.names["flame"] = self.textures.names.get("flame", -1)
        out = np.zeros((len(eye), 3))
        for at in range(0, len(eye), 120000):
            out[at:at + 120000] = self.cast(eye[at:at + 120000], rays[at:at + 120000], states, box, face, atlas,
                                            brightness, warmth, shape, evening)
        return out

    def cast(self, eye, rays, states, box, face, atlas, brightness, warmth, shape, evening):
        count = len(eye)
        direction = rays / np.linalg.norm(rays, axis=1, keepdims=True)
        direction = np.where(np.abs(direction) < 1e-9, 1e-9, direction)
        start = eye - self.low
        a, b = (0 - start) / direction, (shape - start) / direction
        near, far = np.maximum(np.minimum(a, b).max(axis=1), 0), np.maximum(a, b).min(axis=1)
        cell = np.clip(np.floor(start + direction * (near + 1e-6)[:, None]).astype(int), 0, shape - 1)
        step, delta = np.sign(direction).astype(int), np.abs(1 / direction)
        upcoming = (cell + (step > 0) - start) / direction
        colour, through, depth = np.zeros((count, 3)), np.ones(count), np.full(count, np.inf)
        live = np.flatnonzero(far > near)
        while len(live):
            here = cell[live]
            full = live[states[here[:, 0], here[:, 1], here[:, 2]] > 0]
            if len(full):
                self.hit(full, cell[full], states, box, face, atlas, start, direction, brightness, warmth, colour,
                         through, depth)
            live = live[through[live] > 0.02]
            axis = upcoming[live].argmin(axis=1)
            cell[live, axis] += step[live, axis]
            upcoming[live, axis] += delta[live, axis]
            live = live[(cell[live, axis] >= 0) & (cell[live, axis] < shape[axis])]
        for skin, (x, y, z), yaw in PEOPLE:
            distance, seen = preview.tom.cast(skin, eye, direction, np.array((x, y, z)), yaw)
            front = np.flatnonzero(distance < depth)
            spot = tuple(np.floor(np.array((x, y + 1, z)) - self.low).astype(int))
            colour[front] = seen[front] * brightness[spot]
            through[front], depth[front] = 0, distance[front]
        height = np.clip(direction[:, 1] * 1.6 + 0.1, 0, 1)[:, None]
        low, high = ((244, 176, 120), (60, 70, 128)) if evening else ((206, 222, 240), (112, 158, 220))
        background = np.array(low) * (1 - height) + np.array(high) * height
        fog = np.clip((depth - 45) / 160, 0, 0.35)[:, None] * np.isfinite(depth)[:, None]
        colour = colour * (1 - fog) + background * fog * (1 - through[:, None])
        return np.clip(colour + background * through[:, None], 0, 255)


def shoot(scene, folder, name, eye, target, fov, size=(1280, 720), scale=1.0, **options):
    width, height = int(size[0] * scale), int(size[1] * scale)
    eyes, rays, _ = preview.perspective(eye, target, fov, width, height)
    image = Image.fromarray(scene.render(eyes, rays, **options).reshape(height, width, 3).astype(np.uint8))
    image.save(folder / f"{name}.png")


def main():
    folder = Path(sys.argv[1])
    scale = float(sys.argv[2]) if len(sys.argv) > 2 else 1.0
    wanted = sys.argv[3].split(",") if len(sys.argv) > 3 else None
    folder.mkdir(parents=True, exist_ok=True)
    town = build()
    scene = Scene(town)
    views = {
        "street": ((centre(0) + 0.9, 3.1, -4.5), (centre(30) + 0.5, 7.6, 40), 66, {}),
        "evening": ((centre(24) + 0.5, 2.7, 24), (centre(58) + 0.5, 7, 62), 70, {"evening": True}),
        "gringotts": ((centre(50) + 0.2, 2.7, 53.5), (centre(LENGTH) + 1, 12, 78), 78, {}),
        "ollivanders": ((centre(45) + 3.4, 2.7, 39.6), (centre(45) - 5.5, 6.2, 46.6), 72, {}),
        "above": ((-26, 34, -14), (1, 6, 34), 58, {}),
    }
    for name, (eye, target, fov, options) in views.items():
        if wanted is None or name in wanted:
            shoot(scene, folder, name, eye, target, fov, scale=scale, **options)


if __name__ == "__main__":
    main()
