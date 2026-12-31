#!/usr/bin/env python3
# /// script
# requires-python = ">=3.9"
# dependencies = ["numpy", "pillow"]
# ///
"""Write the structure templates of the Leaky Cauldron and Diagon Alley, and pictures of them.

purpose: the pub is data in pub.py and the street in alley.py. Edit those, not the files this writes.
inputs:  none for the template. The pictures need numpy, Pillow and the vanilla client jar that a Gradle build leaves.
output:  the templates and street.json in common, and pictures in build/structures (or --preview DIR)
example: uv run tools/structures/generate.py
"""

import argparse
import json
from pathlib import Path

import alley
import blocks
import nbt
import pub

HERE = Path(__file__).resolve().parent
ROOT = HERE.parents[1]
DATA = ROOT / "common/src/main/resources/data/harrypottermod"
TARGET = DATA / "structure/village/leaky_cauldron.nbt"
STREET = DATA / "structure/alley"
STREET_DATA = DATA / "alley/street.json"


def content():
    return nbt.dumps(pub.template())


def states(report):
    """The part of the data report that the pub and the street use."""
    full = {}
    for name, entry in json.loads(report.read_text(encoding="utf-8")).items():
        default = next(s for s in entry["states"] if s.get("default"))
        full[name.split(":")[1]] = {"properties": entry.get("properties", {}),
                                    "default": default.get("properties", {})}
    blocks.TABLE.clear()
    blocks.TABLE.update(full)
    blocks.TABLE.update(blocks.MOD_BLOCKS)
    plan = pub.build()
    used = {state.name for state in plan.blocks.values()}
    used |= {state.name for state in alley.build().blocks.values()}
    used |= {data["final_state"].split("[")[0].split(":")[1] for data in plan.block_nbt.values()
             if "final_state" in data}
    return {name: full[name] for name in sorted(used - set(blocks.MOD_BLOCKS))}


def main():
    parser = argparse.ArgumentParser(description=__doc__.splitlines()[0])
    parser.add_argument("--preview", type=Path, default=ROOT / "build/structures", help="where the pictures go")
    parser.add_argument("--no-preview", action="store_true")
    parser.add_argument("--states", type=Path, help="rewrite block_states.json from reports/blocks.json")
    args = parser.parse_args()
    if args.states:
        table = states(args.states)
        lines = ",\n".join(f"  {json.dumps(name)}: {json.dumps(entry)}" for name, entry in table.items())
        blocks.STATES.write_text("{\n" + lines + "\n}\n", encoding="utf-8")
        print(f"{len(table)} blocks in {blocks.STATES.name}")
        return
    TARGET.parent.mkdir(parents=True, exist_ok=True)
    TARGET.write_bytes(content())
    print(f"wrote {TARGET.relative_to(ROOT)}, {TARGET.stat().st_size} bytes")
    write_street()
    if not args.no_preview:
        import alley_preview
        import preview
        preview.sheets(args.preview)
        alley_preview.pictures(args.preview / "alley")
        print(f"pictures in {args.preview}")


def write_street():
    templates, data = alley.files()
    STREET.mkdir(parents=True, exist_ok=True)
    STREET_DATA.parent.mkdir(parents=True, exist_ok=True)
    for old in STREET.glob("street_*.nbt"):
        old.unlink()
    for number, content_ in enumerate(templates):
        path = STREET / f"street_{number}.nbt"
        path.write_bytes(content_)
        print(f"wrote {path.relative_to(ROOT)}, {len(content_)} bytes")
    STREET_DATA.write_text(data, encoding="utf-8")
    print(f"wrote {STREET_DATA.relative_to(ROOT)}, {len(data.encode())} bytes")
    print(f"the street takes {sum(map(len, templates)) + len(data.encode())} bytes")


if __name__ == "__main__":
    main()
