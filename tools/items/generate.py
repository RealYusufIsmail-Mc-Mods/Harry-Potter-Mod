#!/usr/bin/env python3
"""Write the flat item textures, spell marks, selector slots, karma icons, mana bar, particles, Tom's skin, the
witches and wizards, the wandmaker's clothes, the arch bricks, and preview sheets.

purpose: the art is data in item_data.py. Edit that or draw.py, not the files this writes.
inputs:  none. Needs numpy and Pillow.
output:  textures, particle definitions, block models and one block state file in common, and build/items/preview.png
         tom.png, wizards.png and wandmaker.png
example: python3 tools/items/generate.py
"""

import io
import json
import sys
from pathlib import Path

HERE = Path(__file__).resolve().parent
ROOT = HERE.parents[1]
sys.path.insert(0, str(HERE.parent / "wands"))

from PIL import Image

import arch
import draw
import item_data as data
import preview_items
import tom
import wandmaker
import wizard

MOD = "harrypottermod"
ASSETS = ROOT / "common/src/main/resources/assets" / MOD
TEXTURES = ASSETS / "textures"
PREVIEW = ROOT / "build/items"

# border and size of each nine-slice sprite, as parchment() and slot() draw them
NINE_SLICE = {"panel": (64, 64, 10), **{name: (48, 30, 6) for name in data.SLOTS}}
HINT = (draw.HINT_SIZE, draw.HINT_SIZE, draw.HINT_BORDER)
TABS = ("tab", "tab_chosen")


def png(image):
    out = io.BytesIO()
    image.save(out, "PNG")
    return out.getvalue()


def nine_slice(out, path, image, size):
    width, height, border = size
    scaling = {"type": "nine_slice", "width": width, "height": height, "border": border}
    out[f"gui/sprites/{path}.png"] = png(image)
    out[f"gui/sprites/{path}.png.mcmeta"] = (json.dumps({"gui": {"scaling": scaling}}, indent=2) + "\n").encode()


def particle_frames():
    """The pictures of each particle type, by its name."""
    frames = {name: [draw.particle(art) for art in arts] for name, arts in data.PARTICLES.items()}
    return {**frames, "glow": [draw.glow()], "burst": [draw.burst(*frame) for frame in data.BURST_FRAMES]}


def particle_types():
    """The particle definitions, as bytes by their path under particles/."""
    out = {}
    for name, frames in particle_frames().items():
        textures = [f"{MOD}:{name}_{i}" for i in range(len(frames))]
        out[f"{name}.json"] = (json.dumps({"textures": textures}, indent=2) + "\n").encode()
    return out


def block_files():
    """The arch bricks' block state and models, as bytes by their path under the assets."""
    out = {"blockstates/arch_bricks.json": arch.block_states()}
    out.update({f"models/block/{name}.json": model for name, model in arch.models().items()})
    return {path: (json.dumps(content, indent=2) + "\n").encode() for path, content in out.items()}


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
    out["entity/tom.png"] = png(tom.draw())
    for look in range(len(wizard.LOOKS)):
        out[f"entity/wizard/{look}.png"] = png(wizard.draw(look))
    for kind in ("villager", "zombie_villager"):
        clothes = f"entity/{kind}/profession/wandmaker.png"
        out[clothes] = png(wandmaker.draw(zombie=kind == "zombie_villager"))
        out[f"{clothes}.mcmeta"] = (json.dumps(wandmaker.hat(), indent=2) + "\n").encode()
    for name, size in NINE_SLICE.items():
        nine_slice(out, f"selector/{name}", draw.panel() if name == "panel" else draw.slot(name), size)
    nine_slice(out, "hint/panel", draw.hint_panel(), HINT)
    out["gui/sprites/handbook/book.png"] = png(draw.open_book())
    for name in TABS:
        out[f"gui/sprites/handbook/{name}.png"] = png(draw.bookmark(name))
    nine_slice(out, "handbook/scroll_thumb", draw.scroll_thumb(), draw.THUMB)
    for name in data.KARMA:
        out[f"gui/karma_{name}.png"] = png(draw.karma(name))
    for name in data.MANA_ROWS:
        out[f"gui/mana_{name}.png"] = png(draw.mana(name))
    for name, frames in particle_frames().items():
        for i, image in enumerate(frames):
            out[f"particle/{name}_{i}.png"] = png(image)
    out["block/arch_haze.png"] = png(arch.haze())
    out["block/arch_haze.png.mcmeta"] = (json.dumps(arch.animation(), indent=2) + "\n").encode()
    return out


def main():
    written = files()
    for path, content in written.items():
        target = TEXTURES / path
        target.parent.mkdir(parents=True, exist_ok=True)
        target.write_bytes(content)
    types = particle_types()
    (ASSETS / "particles").mkdir(parents=True, exist_ok=True)
    for path, content in types.items():
        (ASSETS / "particles" / path).write_bytes(content)
    blocks = block_files()
    for path, content in blocks.items():
        target = ASSETS / path
        target.parent.mkdir(parents=True, exist_ok=True)
        target.write_bytes(content)
    PREVIEW.mkdir(parents=True, exist_ok=True)
    preview_items.sheets(written, PREVIEW)
    tom.sheet(tom.draw()).save(PREVIEW / "tom.png")
    wizard.sheet().save(PREVIEW / "wizards.png")
    tom.sheet(Image.alpha_composite(tom.draw(), wandmaker.draw())).save(PREVIEW / "wandmaker.png")
    print(f"{len(written) + len(types) + len(blocks)} files, preview in {PREVIEW}")


if __name__ == "__main__":
    main()
