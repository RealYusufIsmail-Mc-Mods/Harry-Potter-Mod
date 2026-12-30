import copy
import json
import unittest

import numpy as np

import bake
import generate
from wand_data import WANDS

DISPLAY = {
    "thirdperson_righthand", "thirdperson_lefthand", "firstperson_righthand", "firstperson_lefthand",
    "ground", "gui", "fixed", "head",
}


class WandTest(unittest.TestCase):
    def check_model(self, model):
        self.assertNotIn("parent", model)
        self.assertEqual(DISPLAY, set(model["display"]))
        for element in model["elements"]:
            for value in element["from"] + element["to"]:
                self.assertTrue(-16 <= value <= 32, value)
            if "rotation" in element:
                self.assertIn(element["rotation"]["angle"], (-45, -22.5, 0, 22.5, 45))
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
            self.assertEqual((64, 64), image.size)
            self.assertEqual((255, 255), image.getextrema()[3])
            self.assertEqual(image.tobytes(), bake.texture(wand).tobytes())

    def test_a_longer_wand_needs_only_data(self):
        wand = copy.deepcopy(WANDS[0])
        wand["rings"] = [(ring[0] * 1.3, *ring[1:]) for ring in wand["rings"]]
        del wand["twist"]
        image = bake.texture(wand)
        self.check_model(bake.model(wand, image, generate.MOD))
        self.assertTrue(np.asarray(image).std() > 0)


if __name__ == "__main__":
    unittest.main()
