#!/usr/bin/env python3
# /// script
# requires-python = ">=3.9"
# dependencies = ["numpy", "pillow"]
# ///
"""Write the Leaky Cauldron structure template and pictures of it.

purpose: the pub is data in pub.py. Edit that, not the .nbt this writes.
inputs:  none for the template. The pictures need numpy, Pillow and the vanilla client jar that a Gradle build leaves.
output:  the template in common, and pictures in build/structures (or --preview DIR)
example: uv run tools/structures/generate.py
"""

import argparse
import json
from pathlib import Path

import blocks
import nbt
import pub

HERE = Path(__file__).resolve().parent
ROOT = HERE.parents[1]
TARGET = ROOT / "common/src/main/resources/data/harrypottermod/structure/village/leaky_cauldron.nbt"


def content():
    return nbt.dumps(pub.template())


def states(report):
    """The part of the data report that this pub uses."""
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
    if not args.no_preview:
        import preview
        preview.sheets(args.preview)
        print(f"pictures in {args.preview}")


if __name__ == "__main__":
    main()
