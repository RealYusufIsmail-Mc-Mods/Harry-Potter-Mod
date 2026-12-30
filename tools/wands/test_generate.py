import copy
import itertools
import json
import re
import unittest

import numpy as np
from PIL import Image

import bake
import generate
import preview
from wand_data import WANDS

DISPLAY = {
    "thirdperson_righthand", "thirdperson_lefthand", "firstperson_righthand", "firstperson_lefthand",
    "ground", "gui", "fixed", "head",
}
JAVA = generate.ROOT / "common/src/main/java/io/github/realyusufismail/harrypotter"
PROVIDER = generate.ROOT / (
    "neoforge/src/main/java/io/github/realyusufismail/harrypotter/datagen/HarryPotterItemModelProvider.java")
SILHOUETTES_APART = 0.15


def difference(one, other):
    return min(np.logical_xor(one, np.roll(other, shift, 1)).sum() / np.logical_or(one, np.roll(other, shift, 1)).sum()
               for shift in range(-3, 4))


class WandTest(unittest.TestCase):
    def check_model(self, model):
        self.assertNotIn("parent", model)
        self.assertEqual(DISPLAY, set(model["display"]))
        for element in model["elements"]:
            for value in element["from"] + element["to"]:
                self.assertTrue(-16 <= value <= 32, value)
            self.assertIn(element["rotation"]["angle"], (-22.5, 22.5), "a face at 45 degrees is lit at random")
            for face in element["faces"].values():
                self.assertIn(face["texture"].lstrip("#"), model["textures"])
                self.assertTrue(all(0 <= v <= 16 for v in face["uv"]), face["uv"])

    def test_written_files_match_the_data(self):
        for wand in WANDS:
            path = generate.ASSETS / f"models/item/{wand['id']}.json"
            model = json.loads(path.read_text(encoding="utf-8"))
            image = bake.texture(wand)
            self.assertEqual(json.loads(json.dumps(bake.model(wand, image, generate.MOD))), model)
            self.check_model(model)
            written = Image.open(generate.ASSETS / f"textures/item/{wand['id']}.png").convert("RGBA")
            self.assertEqual(image.tobytes(), written.tobytes(), wand["id"])
            self.assertEqual((64, 64), image.size)
            self.assertEqual((255, 255), image.getextrema()[3])
            self.assertEqual(image.tobytes(), bake.texture(wand).tobytes())
            self.assertEqual(bake.model(wand, image, generate.MOD), bake.model(wand, image, generate.MOD))

    def test_every_registered_wand_has_data_and_one_owner(self):
        items = (JAVA / "core/init/HarryPotterItemsInit.java").read_text(encoding="utf-8")
        registered = re.findall(r'ITEMS\.register\("(\w+_wand)"', items)
        self.assertEqual(sorted(registered), sorted(wand["id"] for wand in WANDS))
        self.assertNotIn("_WAND", PROVIDER.read_text(encoding="utf-8"), "the data generator would claim a wand's model")

    def test_no_wand_has_more_than_twice_the_boxes_of_the_phoenix_wand(self):
        boxes = {wand["id"]: len(bake.model(wand, bake.texture(wand), generate.MOD)["elements"]) for wand in WANDS}
        for name, count in boxes.items():
            self.assertLessEqual(count, 2 * boxes["phoenix_wand"], name)

    def test_the_silhouettes_differ(self):
        shapes = {}
        for wand in WANDS:
            image = bake.texture(wand)
            shapes[wand["id"]] = preview.silhouette(bake.model(wand, image, generate.MOD), image)
        for one, other in itertools.combinations(shapes, 2):
            self.assertGreater(difference(shapes[one], shapes[other]), SILHOUETTES_APART, f"{one} and {other}")

    def test_the_game_starts_light_and_spells_at_each_tip(self):
        java = (JAVA / "light/WandTip.java").read_text(encoding="utf-8")
        entries = re.findall(r'(?:"(\w+)", |(PHOENIX) = )new Tip\(([^)]*)\)', java)
        written = {name or "phoenix_wand": [float(v) for v in values.split(",")] for name, _, values in entries}
        self.assertEqual(sorted(wand["id"] for wand in WANDS), sorted(written))
        for wand in WANDS:
            path = generate.ASSETS / f"models/item/{wand['id']}.json"
            first, third, crouched = preview.tips(json.loads(path.read_text(encoding="utf-8")))
            # a right hand is on the player's right, which is -x for a player facing +z
            actual = [*first, -third[0], third[1], third[2], crouched[1], crouched[2]]
            for expected, value in zip(written[wand["id"]], actual, strict=True):
                self.assertAlmostEqual(expected, value, delta=0.03, msg=f"{wand['id']} {np.round(actual, 3)}")

    def test_a_longer_wand_needs_only_data(self):
        wand = copy.deepcopy(next(wand for wand in WANDS if wand["id"] == "phoenix_wand"))
        wand["rings"] = [(ring[0] * 1.3, *ring[1:]) for ring in wand["rings"]]
        del wand["twist"]
        image = bake.texture(wand)
        self.check_model(bake.model(wand, image, generate.MOD))
        self.assertTrue(np.asarray(image).std() > 0)


if __name__ == "__main__":
    unittest.main()
