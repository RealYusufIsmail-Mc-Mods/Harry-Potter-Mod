#!/usr/bin/env python3
"""Draw the mod's logo: our Phoenix Wand lighting up a brick wall.

purpose: the logo is made only from our own art and an open font. Edit this, not the image.
inputs:  the Phoenix Wand's model and texture, and wiki/fonts. Needs numpy and Pillow.
output:  common/src/main/resources/logo.png, wiki/logo.png, and two without a title:
         wiki/icon.png and docs/images/curseforge-logo.png
example: python3 tools/logo/generate.py
"""

import json
import sys
from pathlib import Path

import numpy as np
from PIL import Image, ImageDraw, ImageFont

ROOT = Path(__file__).resolve().parents[2]
sys.path.insert(0, str(ROOT / "tools/wands"))

import preview  # noqa: E402

ASSETS = ROOT / "common/src/main/resources/assets/harrypottermod"
FONT = ROOT / "wiki/fonts/im-fell-english.woff2"
LOGO = ROOT / "common/src/main/resources/logo.png"
SMALL = ROOT / "wiki/logo.png"
ICON = ROOT / "wiki/icon.png"
CURSEFORGE = ROOT / "docs/images/curseforge-logo.png"

SIZE = 1024
BRICK_WIDTH, BRICK_HEIGHT = 16, 8
MORTAR = (58, 50, 50)
BRICKS = [(122, 62, 50), (134, 72, 56), (110, 56, 48), (142, 82, 62)]
NIGHT = np.array([0.13, 0.15, 0.24])
GLOW = np.array([1.35, 1.12, 0.78])
CREAM = (250, 236, 205)


def wall(grid, rng):
    out = np.zeros((grid, grid, 3))
    out[:] = MORTAR
    for row in range(grid // BRICK_HEIGHT + 1):
        shift = BRICK_WIDTH // 2 if row % 2 else 0
        for column in range(-1, grid // BRICK_WIDTH + 1):
            colour = np.array(BRICKS[rng.integers(len(BRICKS))], float)
            x0, y0 = column * BRICK_WIDTH + shift, row * BRICK_HEIGHT
            for y in range(y0, min(y0 + BRICK_HEIGHT - 1, grid)):
                for x in range(max(x0, 0), min(x0 + BRICK_WIDTH - 1, grid)):
                    edge = 1.16 if y == y0 else 0.84 if y == y0 + BRICK_HEIGHT - 2 else 1
                    out[y, x] = colour * edge * rng.uniform(0.92, 1.08)
    return out


def light(grid, tip):
    ys, xs = np.mgrid[0:grid, 0:grid] + 0.5
    far = np.hypot(xs / grid - tip[0] / SIZE, ys / grid - tip[1] / SIZE)
    strength = np.clip(1 - far / 1.02, 0, 1) ** 1.5
    steps = np.round(strength * 14) / 14
    return NIGHT + steps[..., None] * (GLOW - NIGHT)


def background(grid, tip):
    lit = np.clip(wall(grid, np.random.default_rng(7)) * light(grid, tip), 0, 255).astype(np.uint8)
    return Image.fromarray(lit, "RGB").resize((SIZE, SIZE), Image.Resampling.NEAREST).convert("RGBA")


def wand(tip_at, scale):
    model = json.loads((ASSETS / "models/item/phoenix_wand.json").read_text())
    faces = preview.quads(model, Image.open(ASSETS / "textures/item/phoenix_wand.png"))
    view = preview.turn("z", -47) @ preview.turn("y", 30) @ preview.move(-0.5, 0, -0.5)
    turned = preview.transformed(faces, view)
    corners = np.concatenate([face[0] for face in turned])
    tip = corners[np.argmax(corners[:, 0] + corners[:, 1])]
    centre = (tip[0] - (tip_at[0] - SIZE / 2) / scale, tip[1] - (SIZE / 2 - tip_at[1]) / scale)
    return preview.smooth_render(turned, (SIZE, SIZE), scale, centre, background=None)


def star(grid, tip):
    ys, xs = np.mgrid[0:grid, 0:grid]
    dx, dy = np.abs(xs - tip[0] * grid // SIZE), np.abs(ys - tip[1] * grid // SIZE)
    rays = np.maximum(1 - (dx + dy * 7) / 15, 1 - (dy + dx * 7) / 15)
    short = 1 - (np.maximum(dx, dy) + np.abs(dx - dy) * 6) / 8
    core = 1.6 - np.hypot(dx, dy) / 3.4
    strength = np.clip(np.maximum.reduce([rays, short, core]), 0, 1)
    strength = np.ceil(strength * 5) / 5
    out = np.zeros((grid, grid, 4), np.uint8)
    out[..., 0], out[..., 1] = 255, 246
    out[..., 2] = 200 + 55 * (strength == 1)
    out[..., 3] = 255 * strength
    return Image.fromarray(out, "RGBA").resize((SIZE, SIZE), Image.Resampling.NEAREST)


def shadow_of(picture, offset, strength):
    dark = Image.new("RGBA", picture.size)
    dark.paste((10, 8, 14, strength), mask=picture.getchannel("A").point(lambda a: 255 if a > 127 else 0))
    out = Image.new("RGBA", picture.size)
    out.paste(dark, offset)
    return out


def title():
    out = Image.new("RGBA", (SIZE, SIZE))
    draw = ImageDraw.Draw(out)
    draw.text((SIZE / 2, 832), "Harry Potter", font=ImageFont.truetype(FONT, 172), fill=CREAM, anchor="ms")
    draw.text((SIZE - 62, 968), "Mod", font=ImageFont.truetype(FONT, 136), fill=CREAM, anchor="rs")
    return out


def scene(grid, tip, scale, shine=1.0):
    out = background(grid, tip)
    stick = wand(tip, scale)
    pixels = np.asarray(stick, float) * (shine, shine, shine, 1)
    stick = Image.fromarray(np.clip(pixels, 0, 255).astype(np.uint8), "RGBA")
    for layer in (shadow_of(stick, (-20, 30), 130), stick, star(grid, tip)):
        out.alpha_composite(layer)
    return out


def main():
    CURSEFORGE.parent.mkdir(parents=True, exist_ok=True)
    small = scene(64, (776, 248), 1060, shine=1.5).convert("RGB")
    small.resize((400, 400), Image.Resampling.LANCZOS).save(CURSEFORGE, optimize=True)

    out = scene(128, (800, 152), 830)
    words = title()
    out.crop((440, 0, SIZE, SIZE - 440)).convert("RGB").resize((96, 96), Image.Resampling.LANCZOS).save(ICON)
    for layer in (shadow_of(words, (6, 8), 210), words):
        out.alpha_composite(layer)
    out = out.convert("RGB")
    out.save(LOGO, optimize=True)
    out.resize((256, 256), Image.Resampling.LANCZOS).save(SMALL, optimize=True)
    print(f"{LOGO.relative_to(ROOT)}, {SMALL.relative_to(ROOT)}, {ICON.relative_to(ROOT)}, {CURSEFORGE.relative_to(ROOT)}")


if __name__ == "__main__":
    main()
