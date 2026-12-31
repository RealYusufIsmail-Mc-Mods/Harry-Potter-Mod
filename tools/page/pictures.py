#!/usr/bin/env python3
"""Draw the pictures for the mod's CurseForge page and README.

purpose: the banner, the spells, the wands, the pub and what comes next, all in the look of the logo.
inputs:  tools/page/shots (pictures from the game, without a shader pack), our textures and models, and wiki/fonts.
         Needs numpy and Pillow.
output:  docs/images/banner.png, spells.jpg, casting.jpg, wands.jpg, pub.jpg and next.jpg
example: uv run --no-project --with numpy --with pillow --with brotli python tools/page/pictures.py
"""

import json
import sys
from pathlib import Path

import numpy as np
from PIL import Image, ImageDraw, ImageFont

ROOT = Path(__file__).resolve().parents[2]
sys.path[:0] = [str(ROOT / "tools/logo"), str(ROOT / "tools/wands")]

import generate as logo  # noqa: E402
import preview  # noqa: E402

SHOTS = Path(__file__).resolve().parent / "shots"
OUT = ROOT / "docs/images"
TITLE = ROOT / "wiki/fonts/im-fell-english.woff2"
TEXT = ROOT / "wiki/fonts/alegreya-sans-700.woff2"
NAMES = json.loads((ROOT / "common/src/generated/resources/assets/harrypottermod/lang/en_us.json").read_text())
DATA = json.loads((ROOT / "wiki/data/mod.json").read_text())

WIDTH, CELL = 1600, 5
CREAM, GOLD, DIM, INK = (250, 236, 205), (240, 196, 110), (206, 190, 164), (18, 14, 18)
PARCHMENT = (226, 205, 160)
CASTING = {
    "lumos": "Lights your way",
    "wingardium_leviosa": "Lifts a creature into the air",
    "stupefy": "Stuns your enemy",
    "incendio": "Sets things on fire",
    "lumos_solem": "Burns the undead",
    "avada_kedavra": "The Killing Curse",
}
PUB = {
    "pub": ("Find the Leaky Cauldron", "In about half of all new villages"),
    "tom": ("Talk to Tom", "He opens the wall if you have no wand"),
    "wall": ("Tap the right brick", "The wall folds open onto Diagon Alley"),
}
NEXT = {
    "street": "A crooked street to explore",
    "ices": "Sixteen shops you can enter",
    "gringotts": "Gringotts Wizarding Bank",
}


def font(size, face=TEXT):
    return ImageFont.truetype(face, size)


def bricks(height, glow, strength=1.0):
    columns, rows = WIDTH // CELL, height // CELL
    wall = logo.wall(max(columns, rows), np.random.default_rng(7))[:rows, :columns]
    ys, xs = np.mgrid[0:rows, 0:columns] + 0.5
    far = np.hypot(xs - glow[0] / CELL, ys - glow[1] / CELL) / glow[2] * CELL
    lit = np.round(np.clip(1 - far, 0, 1) ** 1.4 * strength * 14) / 14
    shade = logo.NIGHT * 1.1 + lit[..., None] * (logo.GLOW - logo.NIGHT)
    pixels = np.clip(wall * shade, 0, 255).astype(np.uint8)
    return Image.fromarray(pixels, "RGB").resize((WIDTH, height), Image.Resampling.NEAREST).convert("RGBA")


def write(picture, at, words, size, colour, face=TEXT, anchor="ms"):
    layer = Image.new("RGBA", picture.size)
    ImageDraw.Draw(layer).text(at, words, font=font(size, face), fill=colour, anchor=anchor)
    drop = max(2, size // 24)
    picture.alpha_composite(logo.shadow_of(layer, (drop, drop), 230))
    picture.alpha_composite(layer)


def wand(name, size, scale, spin):
    model = json.loads((logo.ASSETS / f"models/item/{name}.json").read_text())
    faces = preview.quads(model, Image.open(logo.ASSETS / f"textures/item/{name}.png"))
    view = preview.turn("z", spin) @ preview.turn("y", 30) @ preview.move(-0.5, 0, -0.5)
    turned = preview.transformed(faces, view)
    corners = np.concatenate([face[0] for face in turned])[:, :2]
    low, high = corners.min(0), corners.max(0)
    stick = preview.smooth_render(turned, size, scale, tuple((low + high) / 2), background=None)
    pixels = np.asarray(stick, float) * (1.45, 1.45, 1.45, 1)
    centre = (high - low) / 2 * scale
    return Image.fromarray(np.clip(pixels, 0, 255).astype(np.uint8), "RGBA"), centre


def framed(name, size):
    shot = Image.open(SHOTS / f"{name}.jpg").convert("RGB")
    out = Image.new("RGBA", (size[0] + 8, size[1] + 8), (*GOLD, 255))
    out.paste((*INK, 255), (2, 2, size[0] + 6, size[1] + 6))
    out.paste(shot.resize(size, Image.Resampling.LANCZOS), (4, 4))
    return out


def save(picture, name):
    path = OUT / name
    options = {"optimize": True} if name.endswith(".png") else {"quality": 90, "subsampling": 0}
    picture.convert("RGB").save(path, **options)
    print(f"{path.relative_to(ROOT)}, {path.stat().st_size // 1024} KB")


def banner():
    tip = (1368, 142)
    out = bricks(640, (*tip, 1500))
    stick, reach = wand("phoenix_wand", (1600, 1600), 900, -47)
    place = (round(tip[0] - 800 - reach[0]), round(tip[1] - 800 + reach[1]))
    layer = Image.new("RGBA", out.size)
    layer.paste(stick, place)
    out.alpha_composite(logo.shadow_of(layer, (-16, 24), 130))
    out.alpha_composite(layer)
    shine = logo.star(128, (512, 512)).resize((760, 760), Image.Resampling.NEAREST)
    out.alpha_composite(shine.crop((max(0, 380 - tip[0]), 380 - tip[1], 380 + WIDTH - tip[0], 760)),
                        (tip[0] - 380, 0))
    write(out, (90, 262), "Harry Potter", 190, CREAM, TITLE, "ls")
    write(out, (90, 412), "Mod", 150, CREAM, TITLE, "ls")
    write(out, (94, 496), "20 spells, seven wands and a hidden Diagon Alley", 38, GOLD, anchor="ls")
    write(out, (94, 548), "Minecraft 1.21.1 for Fabric, NeoForge and Forge", 30, DIM, anchor="ls")
    save(out, "banner.png")


def row_of(shots, height, caption):
    out = bricks(height, (WIDTH / 2, 0, 1500), 0.55)
    width, tall = 496, 279
    for number, name in enumerate(shots):
        left = 24 + number % 3 * (width + 32)
        top = 24 + number // 3 * (tall + 110)
        out.alpha_composite(framed(name, (width, tall)), (left - 4, top - 4))
        caption(out, name, left + width // 2, top + tall)
    return out


def casting():
    def caption(out, name, middle, bottom):
        write(out, (middle, bottom + 48), NAMES[f"spell.harrypottermod.{name}"], 40, CREAM, TITLE)
        write(out, (middle, bottom + 82), CASTING[name], 25, GOLD)
    save(row_of(CASTING, 806, caption), "casting.jpg")


def pub():
    def caption(out, name, middle, bottom):
        write(out, (middle, bottom + 52), PUB[name][0], 40, CREAM, TITLE)
        write(out, (middle, bottom + 88), PUB[name][1], 25, GOLD)
    save(row_of(PUB, 424, caption), "pub.jpg")


def coming():
    def caption(out, name, middle, bottom):
        write(out, (middle, bottom + 52), NEXT[name], 40, CREAM, TITLE)
    save(row_of(NEXT, 390, caption), "next.jpg")


def spells():
    names = [spell["id"] for spell in DATA["spells"]]
    rows = (len(names) + 4) // 5
    out = bricks(24 + rows * 190, (WIDTH / 2, 380, 1500), 0.6)
    for number, name in enumerate(names):
        left, top = 24 + number % 5 * 312, 24 + number // 5 * 190
        card = Image.new("RGBA", (304, 166), (*PARCHMENT, 255))
        ImageDraw.Draw(card).rectangle((0, 0, 303, 165), outline=(122, 88, 48), width=4)
        out.alpha_composite(card, (left, top))
        mark = Image.open(logo.ASSETS / f"textures/gui/sprites/spell/{name}.png").convert("RGBA")
        times = 96 // mark.width
        mark = mark.resize((mark.width * times, mark.height * times), Image.Resampling.NEAREST)
        out.alpha_composite(mark, (left + 152 - mark.width // 2, top + 62 - mark.height // 2))
        ImageDraw.Draw(out).text((left + 152, top + 146), NAMES[f"spell.harrypottermod.{name}"],
                                 font=font(32, TITLE), fill=INK, anchor="ms")
    save(out, "spells.jpg")


def wands():
    order = sorted(DATA["wands"], key=lambda item: item["power"])
    out = bricks(570, (WIDTH / 2, 260, 1200), 0.9)
    step = (WIDTH - 60) / len(order)
    for number, item in enumerate(order):
        name = item["id"].split(":")[1]
        stick, _ = wand(name, (460, 460), 350, -14)
        layer = Image.new("RGBA", out.size)
        middle = round(30 + step * (number + 0.5))
        layer.paste(stick, (middle - 230, -12))
        out.alpha_composite(logo.shadow_of(layer, (-10, 12), 130))
        out.alpha_composite(layer)
        first, last = NAMES[f"item.harrypottermod.{name}"].removeprefix("The ").split(" ", 1)
        write(out, (middle, 470), first, 30, CREAM, TITLE)
        write(out, (middle, 504), last, 30, CREAM, TITLE)
        write(out, (middle, 542), f"Power {item['power']:g}x", 25, GOLD)
    save(out, "wands.jpg")


def main():
    OUT.mkdir(parents=True, exist_ok=True)
    for draw in (banner, spells, casting, wands, pub, coming):
        draw()


if __name__ == "__main__":
    main()
