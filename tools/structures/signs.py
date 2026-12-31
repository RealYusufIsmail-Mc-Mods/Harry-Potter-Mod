#!/usr/bin/env python3
"""Write the name boards and hanging signs of Diagon Alley: textures, block models and block state files.

purpose: the shops and their colours are data in alley.py, the lettering and pictures are data here.
inputs:  none. Needs numpy and Pillow.
output:  textures/block, models/block and blockstates for shop_board and shop_sign in common, and two sheets
         in build/structures
example: python3 tools/structures/signs.py
"""

import io
import json
from functools import lru_cache
from pathlib import Path

from PIL import Image, ImageChops, ImageDraw

import alley
import blocks

ROOT = Path(__file__).resolve().parents[2]
MOD = blocks.MOD
ASSETS = ROOT / "common/src/main/resources/assets" / MOD
SHEETS = ROOT / "build/structures"
OWNED = ("textures/block/shop_board", "textures/block/shop_sign", "models/block/shop_board",
         "models/block/shop_sign")
TURNS = {"north": 0, "east": 90, "south": 180, "west": 270}
IRON = (62, 62, 70)
TOP = 3
WOOD = "minecraft:block/dark_oak_planks"
OUT = 10
SIGN_BOARD = ((7, 0, -OUT), (9, 16 - TOP, 16 - OUT))
CHAINS = [((7, 16 - TOP, z), (9, 15, z + 2)) for z in (2 - OUT, 12 - OUT)]
ARM = ((7, 15, -OUT), (9, 16, 16))

FONT = {letter: rows.split() for letter, rows in {
    "A": ".####. ##..## ##..## ##..## ###### ###### ##..## ##..## ##..## ##..##",
    "B": "#####. ##..## ##..## ##..## #####. #####. ##..## ##..## ##..## #####.",
    "C": ".####. ##..## ##.... ##.... ##.... ##.... ##.... ##.... ##..## .####.",
    "D": "####.. ##.##. ##..## ##..## ##..## ##..## ##..## ##..## ##.##. ####..",
    "E": "###### ##.... ##.... ##.... #####. #####. ##.... ##.... ##.... ######",
    "F": "###### ##.... ##.... ##.... #####. #####. ##.... ##.... ##.... ##....",
    "G": ".####. ##..## ##.... ##.... ##.... ##.### ##..## ##..## ##..## .####.",
    "H": "##..## ##..## ##..## ##..## ###### ###### ##..## ##..## ##..## ##..##",
    "I": "#### .##. .##. .##. .##. .##. .##. .##. .##. ####",
    "J": "..#### ....## ....## ....## ....## ....## ....## ##..## ##..## .####.",
    "K": "##..## ##..## ##.##. ##.##. ####.. ####.. ##.##. ##.##. ##..## ##..##",
    "L": "##.... ##.... ##.... ##.... ##.... ##.... ##.... ##.... ##.... ######",
    "M": "##....## ###..### ######## ##.##.## ##.##.## ##....## ##....## ##....## ##....## ##....##",
    "N": "##..## ##..## ###.## ###.## ###### ##.### ##.### ##..## ##..## ##..##",
    "O": ".####. ##..## ##..## ##..## ##..## ##..## ##..## ##..## ##..## .####.",
    "P": "#####. ##..## ##..## ##..## #####. ##.... ##.... ##.... ##.... ##....",
    "Q": ".####. ##..## ##..## ##..## ##..## ##..## ##..## ##.### ##.##. .##.##",
    "R": "#####. ##..## ##..## ##..## #####. ####.. ##.##. ##.##. ##..## ##..##",
    "S": ".####. ##..## ##.... ##.... .###.. ..###. ....## ....## ##..## .####.",
    "T": "###### ###### ..##.. ..##.. ..##.. ..##.. ..##.. ..##.. ..##.. ..##..",
    "U": "##..## ##..## ##..## ##..## ##..## ##..## ##..## ##..## ##..## .####.",
    "V": "##..## ##..## ##..## ##..## ##..## ##..## ##..## .####. .####. ..##..",
    "W": "##....## ##....## ##....## ##....## ##....## ##.##.## ##.##.## ######## ###..### ##....##",
    "Y": "##..## ##..## ##..## .####. .####. ..##.. ..##.. ..##.. ..##.. ..##..",
    "'": "## ## .# #. .. .. .. .. .. ..",
    "&": ".###.. ##.##. ##.##. ##.##. .###.. .##... ####.# ##.### ##..#. .###.#",
    " ": "... ... ... ... ... ... ... ... ... ...",
}.items()}

PICTURES = {name: rows.split() for name, rows in {
    "potages_cauldrons": """
        ....+...+.....  ......+.......  ...+....+.....  .############.  ..##########..  .############.
        .##++########.  .##+#########.  .############.  ..##########..  ..##......##..""",
    "eeylops_owls": """
        ..##......##..  ..##########..  .############.  .#...####...#.  .#.#.####.#.#.  .#...#++#...#.
        .#####++#####.  .##+#+##+#+##.  ..##+#++#+##..  ...########...  ....##..##....""",
    "flourish_and_blotts": """
        ..............  .#####..#####.  #.....##.....#  #.+++.##.+++.#  #.....##.....#  #.+++.##.+++.#
        #.....##.....#  #.+++.##.+++.#  #.....##.....#  .#####..#####.  ......##......""",
    "madam_malkins": """
        ....##..##....  ...###..###...  ..####++####..  .#####++#####.  ##.###++###.##  ##.###++###.##
        ...###++###...  ...###++###...  ..####++####..  ..####++####..  .#####++#####.""",
    "ollivanders": """
        ..........+...  .......+..#..+  ........+###+.  .........###..  ........##++..  .......##.+...
        ......##......  .....##.......  ....##........  ..+##.........  .+++..........""",
    "quality_quidditch": """
        ............##  ...........##.  ..........##..  .........##...  ........##....  .......##.....
        ....++##......  ...####+......  .######.......  ######........  .###..........""",
    "slug_and_jiggers": """
        ..............  .+...+........  .#...#........  ..#.#.........  ..###.........  .##+#.........
        .####...####..  .####..######.  ..###########.  ..############  .+++++++++++++""",
    "scribbulus": """
        ..........###.  ........####+.  .......###+#..  ......##+##...  .....##+##....  .....#+##.....
        ....#+#.......  ....#.........  .####.#.......  ##++##........  ######........""",
    "owl_post": """
        ..............  ##############  ##..........##  #.#........#.#  #..#......#..#  #...##..##...#
        #..#..++..#..#  #.#...++...#.#  ##..........##  ##############  ..............""",
    "apothecary": """
        .....####.....  .....#..#.....  ......##......  .....#..#.....  ....#....#....  ...#......#...
        ..#++++++++#..  ..#+++.++++#..  ..#++++++.+#..  ...#++++++#...  ....######....""",
    "gambol_and_japes": """
        ++....++....++  ++....++....++  ##....##....##  ###..####..###  .###.####.###.  ..##########..
        ..##########..  ...########...  ...++++++++...  ...########...  ..............""",
    "twilfitts": """
        ..............  ....######....  ....######....  ....######....  ....######....  ....######....
        ....++++++....  ....######....  .############.  ##############  ..............""",
    "fortescues_ices": """
        .....####.....  ....#+####....  ...#+######...  ...########...  ..##########..  ..#+#+#+#+#+..
        ...++++++++...  ....+#++#+....  .....++++.....  .....+##+.....  ......++......""",
    "wiseacres": """
        ..##########..  ..##########..  ...#......#...  ...#++++++#...  ....#++++#....  ......##......
        ....#....#....  ...#..++..#...  ...#++++++#...  ..##########..  ..##########..""",
    "magical_menagerie": """
        ..#...#.......  ..##.##.......  ..#####.....#.  ..#.#.#......#  ..##+##......#  ...###.......#
        ..#####.....#.  .#######...#..  .########.##..  .#########....  .##.##.##.....""",
    "obscurus_books": """
        ..........##..  .........##...  ........###...  .........##...  ..........##..  ..##########..
        .#+########+..  .#+##++++##...  .#+########...  .#+........#..  ..##########..""",
}.items()}


def shops():
    """Every shop by its block state value: the name, the colours, the blocks wide and the wood behind the board."""
    return {alley.slug(s["name"]): (s["name"], s["ink"], s["width"], f"{s['colour']}_planks") for s in alley.SHOPS}


def mix(a, b, t):
    return tuple(round(x + (y - x) * t) for x, y in zip(a, b))


def luminance(colour):
    linear = [c / 255 / 12.92 if c <= 10 else ((c / 255 + 0.055) / 1.055) ** 2.4 for c in colour]
    return 0.2126 * linear[0] + 0.7152 * linear[1] + 0.0722 * linear[2]


def contrast(a, b):
    low, high = sorted((luminance(a), luminance(b)))
    return (high + 0.05) / (low + 0.05)


def lettering(words):
    """The words as a mask, one pixel between letters."""
    glyphs = [FONT[letter] for letter in words.upper()]
    image = Image.new("1", (sum(len(g[0]) + 1 for g in glyphs) - 1, len(glyphs[0])))
    x = 0
    for glyph in glyphs:
        for y, row in enumerate(glyph):
            for i, pixel in enumerate(row):
                if pixel == "#":
                    image.putpixel((x + i, y), 1)
        x += len(glyph[0]) + 1
    return image


def board(words, colours, width, height=1, scale=1):
    back, ink = colours
    w, h = 16 * width, 16 * height
    image = Image.new("RGB", (w, h), back)
    draw = ImageDraw.Draw(image)
    draw.rectangle((0, 0, w - 1, h - 1), outline=mix(back, (0, 0, 0), 0.4))
    for y in (1, h - 2):
        draw.line((2, y, w - 3, y), fill=ink)
    mask = lettering(words)
    mask = mask.resize((mask.width * scale, mask.height * scale), Image.Resampling.NEAREST)
    x, y = (w - mask.width) // 2, (h - mask.height) // 2
    if luminance(ink) > luminance(back):
        image.paste(mix(back, (0, 0, 0), 0.55), (x + scale, y + scale), mask)
    image.paste(ink, (x, y), mask)
    return image


def panel():
    return board(alley.BANK, alley.BANK_INK, 9, 3, 2)


def boards():
    """The whole picture of each board, by its block state value."""
    out = {slug: board(name, colours, width) for slug, (name, colours, width, _) in shops().items()}
    whole = panel()
    out.update({row: whole.crop((0, 16 * i, whole.width, 16 * i + 16)) for i, row in enumerate(blocks.BANK_ROWS)})
    return out


def sign(slug):
    """Chains are cut from the iron rows at the top. The board below them is what both sides show."""
    back, ink = shops()[slug][1]
    colours = {"#": ink, "+": mix(back, ink, 0.55), ".": back}
    image = Image.new("RGB", (16, 16), IRON)
    ImageDraw.Draw(image).rectangle((0, TOP, 15, 15), fill=back, outline=ink)
    for y, row in enumerate(PICTURES[slug]):
        for x, pixel in enumerate(row):
            image.putpixel((x + 1, y + TOP + 1), colours[pixel])
    return image


def side_texture(slug):
    return "quartz_block_bottom" if slug in blocks.BANK_ROWS else shops()[slug][3]


def board_model(slug, part, width):
    faces = {face: {"texture": "#side", "cullface": face} for face in ("down", "up", "south", "west", "east")}
    faces["north"] = {"uv": [round(16 * part / width, 6), 0, round(16 * (part + 1) / width, 6), 16],
                      "texture": "#front", "cullface": "north"}
    return {"parent": "minecraft:block/block",
            "textures": {"front": f"{MOD}:block/shop_board/{slug}",
                         "side": f"minecraft:block/{side_texture(slug)}", "particle": "#side"},
            "elements": [{"from": [0, 0, 0], "to": [16, 16, 16], "faces": faces}]}


def iron(low, high):
    """A chain or the arm, cut from the iron rows of the sign's texture."""
    x, y, z = (b - a for a, b in zip(low, high))
    sizes = {"down": (x, z), "up": (x, z), "north": (x, y), "south": (x, y), "west": (z, y), "east": (z, y)}
    faces = {face: {"uv": [0, 0, min(u, 16), min(v, TOP)], "texture": "#sign"} for face, (u, v) in sizes.items()}
    return {"from": list(low), "to": list(high), "faces": faces}


def sign_model(slug):
    picture = {"uv": [0, TOP, 16, 16], "texture": "#sign"}
    end = {"uv": [0, 0, 2, 16 - TOP], "texture": "#wood"}
    edge = {"uv": [0, 0, 2, 16], "texture": "#wood"}
    faces = {"west": picture, "east": picture, "north": end, "south": end, "up": edge, "down": edge}
    elements = [{"from": list(SIGN_BOARD[0]), "to": list(SIGN_BOARD[1]), "faces": faces}]
    elements += [iron(low, high) for low, high in (*CHAINS, ARM)]
    return {"parent": "minecraft:block/block",
            "textures": {"sign": f"{MOD}:block/shop_sign/{slug}", "wood": WOOD, "particle": "#wood"},
            "elements": elements}


def sign_parts(slug, facing, ahead=0):
    """The sign for the preview, turned as its block state turns it. ahead=1 is what reaches into the next cell."""
    along = facing in ("north", "south")
    forward = facing in ("south", "east")
    wood, metal = "dark_oak_planks", "shop_sign:iron"
    out = []
    for box in (SIGN_BOARD, *CHAINS, ARM):
        (x0, y0, z0), (x1, y1, z1) = box
        if forward:
            z0, z1 = 16 - z1, 16 - z0
        offset = ahead * (16 if forward else -16)
        low, high = max(z0 - offset, 0), min(z1 - offset, 16)
        if low >= high:
            continue
        faces = [metal] * 6
        if box == SIGN_BOARD:
            faces = [wood] * 6
            rising = f"shop_sign:{slug}:{(offset - z0) % 16}"
            falling = f"shop_sign:{slug}:{(z1 - offset - 16) % 16}"
            faces[0 if along else 4], faces[1 if along else 5] = (rising, falling) if along else (falling, rising)
        bounds = (x0, y0, low, x1, y1, high) if along else (low, y0, x0, high, y1, x1)
        out.append((bounds, tuple(faces)))
    return out


@lru_cache(maxsize=None)
def drawn_boards():
    return boards()


def tile(name):
    """One block's texture, as the preview names it."""
    kind, slug, *part = name.split(":")
    if slug == "iron":
        return Image.new("RGBA", (16, 16), (*IRON, 255))
    if kind == "shop_sign":
        return ImageChops.offset(sign(slug), -int(part[0]), 0).convert("RGBA")
    i = int(part[0])
    return drawn_boards()[slug].crop((16 * i, 0, 16 * i + 16, 16)).convert("RGBA")


def png(image):
    out = io.BytesIO()
    image.save(out, "PNG")
    return out.getvalue()


def json_bytes(content):
    return (json.dumps(content, indent=2) + "\n").encode()


def files():
    """Every file this tool owns, as bytes by its path under the assets."""
    out, states = {}, {}
    for slug, image in boards().items():
        width = image.width // 16
        out[f"textures/block/shop_board/{slug}.png"] = png(image)
        for part in range(width):
            out[f"models/block/shop_board/{slug}_{part}.json"] = json_bytes(board_model(slug, part, width))
        for facing, turn in TURNS.items():
            for part in range(blocks.BOARD_PARTS):
                states[f"facing={facing},part={part},shop={slug}"] = {
                    "model": f"{MOD}:block/shop_board/{slug}_{min(part, width - 1)}", "y": turn}
    out["blockstates/shop_board.json"] = json_bytes({"variants": states})
    states = {}
    for slug in blocks.SHOP_SIGNS:
        out[f"textures/block/shop_sign/{slug}.png"] = png(sign(slug))
        out[f"models/block/shop_sign/{slug}.json"] = json_bytes(sign_model(slug))
        for facing, turn in TURNS.items():
            states[f"facing={facing},shop={slug}"] = {"model": f"{MOD}:block/shop_sign/{slug}", "y": turn}
    out["blockstates/shop_sign.json"] = json_bytes({"variants": states})
    return out


def sheet(images, scale, columns):
    width = max(image.width for image in images.values()) * scale + 16
    height = max(image.height for image in images.values()) * scale + 28
    rows = -(-len(images) // columns)
    out = Image.new("RGB", (width * columns, height * rows), (40, 40, 44))
    draw = ImageDraw.Draw(out)
    for i, (name, image) in enumerate(images.items()):
        x, y = i % columns * width + 8, i // columns * height + 4
        draw.text((x, y), name, fill=(230, 230, 230))
        out.paste(image.resize((image.width * scale, image.height * scale), Image.Resampling.NEAREST), (x, y + 16))
    return out


def sheets(folder):
    folder.mkdir(parents=True, exist_ok=True)
    named = {slug: image for slug, image in boards().items() if slug not in blocks.BANK_ROWS}
    sheet({**named, "gringotts": panel()}, 4, 2).save(folder / "boards.png")
    sheet({slug: sign(slug) for slug in blocks.SHOP_SIGNS}, 10, 4).save(folder / "signs.png")


def main():
    written = files()
    for folder in OWNED:
        for old in (ASSETS / folder).glob("*"):
            old.unlink()
    for path, content in written.items():
        target = ASSETS / path
        target.parent.mkdir(parents=True, exist_ok=True)
        target.write_bytes(content)
    sheets(SHEETS)
    print(f"{len(written)} files, sheets in {SHEETS}")


if __name__ == "__main__":
    main()
