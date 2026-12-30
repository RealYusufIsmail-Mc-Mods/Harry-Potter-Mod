#!/usr/bin/env python3
"""Write the flat item textures, spell marks, selector slots and karma icons, and a preview sheet.

purpose: the art is data in item_data.py. Edit that or draw.py, not the files this writes.
inputs:  none. Needs numpy and Pillow.
output:  textures in common, and build/items/preview.png
example: python3 tools/items/generate.py
"""

import io
import json
import sys
from pathlib import Path

HERE = Path(__file__).resolve().parent
ROOT = HERE.parents[1]
sys.path.insert(0, str(HERE.parent / "wands"))

import draw
import item_data as data
import preview_items

MOD = "harrypottermod"
TEXTURES = ROOT / "common/src/main/resources/assets" / MOD / "textures"
PREVIEW = ROOT / "build/items"

# border and size of each nine-slice sprite, as parchment() and slot() draw them
NINE_SLICE = {"panel": (64, 64, 10), **{name: (48, 30, 6) for name in data.SLOTS}}
HINT = (draw.HINT_SIZE, draw.HINT_SIZE, draw.HINT_BORDER)


def png(image):
    out = io.BytesIO()
    image.save(out, "PNG")
    return out.getvalue()


def nine_slice(out, path, image, size):
    width, height, border = size
    scaling = {"type": "nine_slice", "width": width, "height": height, "border": border}
    out[f"gui/sprites/{path}.png"] = png(image)
    out[f"gui/sprites/{path}.png.mcmeta"] = (json.dumps({"gui": {"scaling": scaling}}, indent=2) + "\n").encode()


def files():
    """Every file the generator owns, as bytes by its path under textures/."""
    out = {}
    for spell in data.MARKS:
        out[f"gui/sprites/spell/{spell}.png"] = png(draw.mark_sprite(spell))
    for spell in data.BOOKS:
        out[f"item/spell_book_{spell}.png"] = png(draw.book(spell))
    for name in data.POTIONS:
        out[f"item/{name}.png"] = png(draw.potion(name))
    out["item/wizards_handbook.png"] = png(draw.handbook())
    for name, size in NINE_SLICE.items():
        nine_slice(out, f"selector/{name}", draw.panel() if name == "panel" else draw.slot(name), size)
    nine_slice(out, "hint/panel", draw.hint_panel(), HINT)
    out["gui/sprites/handbook/book.png"] = png(draw.open_book())
    for name in data.ARROWS:
        out[f"gui/sprites/handbook/{name}.png"] = png(draw.arrow(name))
    for name in data.KARMA:
        out[f"gui/karma_{name}.png"] = png(draw.karma(name))
    return out


def main():
    written = files()
    for path, content in written.items():
        target = TEXTURES / path
        target.parent.mkdir(parents=True, exist_ok=True)
        target.write_bytes(content)
    PREVIEW.mkdir(parents=True, exist_ok=True)
    preview_items.sheets(written, PREVIEW)
    print(f"{len(written)} files, preview in {PREVIEW}")


if __name__ == "__main__":
    main()
