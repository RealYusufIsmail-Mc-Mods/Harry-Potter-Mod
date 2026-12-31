#!/usr/bin/env python3
"""Write the 3D wand models, textures and wiki icons, and a preview sheet.

purpose: the wands are data in wand_data.py. Edit that, not the files this writes.
inputs:  none. Needs numpy and Pillow.
output:  models/item/<id>.json and textures/item/<id>.png in common, wiki/icons/<id>.png, build/wands/preview.png
example: python3 tools/wands/generate.py
         python3 tools/wands/generate.py elder_wand --no-sheets
"""

import json
import sys
from pathlib import Path

from PIL import Image

import bake
import preview
from wand_data import WANDS

ROOT = Path(__file__).resolve().parents[2]
MOD = "harrypottermod"
ASSETS = ROOT / "common/src/main/resources/assets" / MOD
ICONS = ROOT / "wiki/icons"
PREVIEW = ROOT / "build/wands"


def compact(value, indent=0):
    """JSON with each element face and display entry on one line."""
    flat = json.dumps(value)
    if not isinstance(value, (dict, list)) or len(flat) + indent <= 110:
        return flat
    pad = " " * (indent + 2)
    if isinstance(value, dict):
        body = ",\n".join(f"{pad}{json.dumps(k)}: {compact(v, indent + 2)}" for k, v in value.items())
        return "{\n" + body + "\n" + " " * indent + "}"
    body = ",\n".join(pad + compact(v, indent + 2) for v in value)
    return "[\n" + body + "\n" + " " * indent + "]"


def main():
    for folder in (ASSETS / "models/item", ASSETS / "textures/item", ICONS, PREVIEW):
        folder.mkdir(parents=True, exist_ok=True)
    sheets = "--no-sheets" not in sys.argv[1:]
    only = [name for name in sys.argv[1:] if not name.startswith("-")]
    made = []
    for wand in (wand for wand in WANDS if not only or wand["id"] in only):
        model_path = ASSETS / f"models/item/{wand['id']}.json"
        texture_path = ASSETS / f"textures/item/{wand['id']}.png"
        texture = bake.texture(wand)
        model_path.write_text(compact(bake.model(wand, texture, MOD)) + "\n", encoding="utf-8")
        texture.save(texture_path)

        model = json.loads(model_path.read_text(encoding="utf-8"))
        image = Image.open(texture_path).convert("RGBA")
        preview.icon(model, image).save(ICONS / f"{wand['id']}.png")
        if sheets:
            preview.sheet(wand, model, image).save(PREVIEW / f"{wand['id']}.png")
        made.append((wand["id"], wand, model, image))
        print(f"{wand['id']}: {len(model['elements'])} elements")
    if sheets and not only:
        preview.lineup(made).save(PREVIEW / "preview.png")
        print(f"sheets: {PREVIEW}")


if __name__ == "__main__":
    main()
