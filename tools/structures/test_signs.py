import io
import json
import unittest

from PIL import Image

import alley
import blocks
import signs
import test_alley


def asset(identifier, kind, suffix):
    namespace, path = identifier.split(":")
    assert namespace == blocks.MOD, identifier
    return signs.ASSETS / kind / f"{path}{suffix}"


def properties(key):
    return dict(pair.split("=") for pair in key.split(","))


class SignsTest(unittest.TestCase):
    @classmethod
    def setUpClass(cls):
        cls.files = signs.files()
        cls.data, cls.grid, _, _ = test_alley.read()

    def variants(self, name):
        return json.loads((signs.ASSETS / f"blockstates/{name}.json").read_bytes())["variants"]

    def test_running_twice_gives_the_same_bytes(self):
        signs.drawn_boards.cache_clear()
        self.assertEqual(signs.files(), self.files)

    def test_the_repository_holds_what_the_tool_writes_and_nothing_else(self):
        for path, content in self.files.items():
            self.assertEqual((signs.ASSETS / path).read_bytes(), content, path)
        for folder in signs.OWNED:
            there = {f"{folder}/{path.name}" for path in (signs.ASSETS / folder).iterdir()}
            self.assertEqual(there, {path for path in self.files if path.startswith(f"{folder}/")})

    def test_every_block_state_has_a_model_with_its_textures(self):
        for name in ("shop_board", "shop_sign"):
            wanted = blocks.TABLE[name]["properties"]
            variants = self.variants(name)
            count = 1
            for values in wanted.values():
                count *= len(values)
            self.assertEqual(len(variants), count, name)
            for key, variant in variants.items():
                for property_, value in properties(key).items():
                    self.assertIn(value, wanted[property_], key)
                self.assertIn(variant["y"], (0, 90, 180, 270))
                model = json.loads(asset(variant["model"], "models", ".json").read_bytes())
                for texture in model["textures"].values():
                    if texture.startswith(f"{blocks.MOD}:"):
                        self.assertTrue(asset(texture, "textures", ".png").is_file(), texture)

    def test_models_and_textures_are_ones_the_game_accepts(self):
        for path, content in self.files.items():
            if path.startswith("models/"):
                for element in json.loads(content)["elements"]:
                    self.assertTrue(all(-16 <= v <= 32 for v in element["from"] + element["to"]), path)
                    inside = all(0 <= v <= 16 for v in element["from"] + element["to"])
                    for face in element["faces"].values():
                        self.assertTrue(inside or "uv" in face, path)
                        self.assertTrue(all(0 <= v <= 16 for v in face.get("uv", [])), path)
            elif path.startswith("textures/"):
                image = Image.open(io.BytesIO(content))
                self.assertEqual((image.width % 16, image.height), (0, 16), path)

    def test_every_shop_in_the_street_has_its_whole_board_and_its_sign(self):
        for shop in self.data["shops"]:
            slug = alley.slug(shop["name"])
            facing = shop["board"]["facing"]
            cells = shop["board"]["cells"]
            self.assertEqual(16 * len(cells), signs.boards()[slug].width, shop["name"])
            for part, cell in enumerate(cells):
                self.assertEqual(self.grid[tuple(cell)],
                                 blocks.state(f"shop_board[facing={facing},part={part},shop={slug}]"), shop["name"])
            self.assertEqual(self.grid[tuple(shop["sign"])],
                             blocks.state(f"shop_sign[facing={facing},shop={slug}]"), shop["name"])
        self.assertEqual([alley.slug(shop["name"]) for shop in alley.SHOPS], blocks.SHOP_SIGNS)

    def test_the_bank_has_its_panel(self):
        panel = self.data["bank_panel"]
        self.assertEqual(len(panel["cells"]), 27)
        for i, cell in enumerate(panel["cells"]):
            row, part = divmod(i, 9)
            self.assertEqual(self.grid[tuple(cell)], blocks.state(
                f"shop_board[facing=north,part={part},shop={blocks.BANK_ROWS[row]}]"), i)
            self.assertEqual(cell, [4 - part, 79 - row, 93])

    def test_no_letter_is_cut_off_or_hard_to_read(self):
        named = {name: (colours, width, 1, 1) for name, colours, width, _ in signs.shops().values()}
        named[alley.BANK] = (alley.BANK_INK, 9, 3, 2)
        for name, (colours, width, height, scale) in named.items():
            mask = signs.lettering(name)
            self.assertGreaterEqual(mask.height, 9, name)
            self.assertLessEqual(mask.width * scale, 16 * width - 8, name)
            self.assertGreaterEqual(signs.contrast(*colours), 3, name)
            image = signs.board(name, colours, width, height, scale)
            left = (image.width - mask.width * scale) // 2
            top = (image.height - mask.height * scale) // 2
            self.assertGreaterEqual(top, 3, name)
            for y in range(mask.height * scale):
                for x in range(mask.width * scale):
                    if mask.getpixel((x // scale, y // scale)):
                        self.assertEqual(image.getpixel((left + x, top + y)), colours[1], name)

    def test_every_sign_has_its_own_picture_inside_its_frame(self):
        self.assertEqual(sorted(signs.PICTURES), sorted(blocks.SHOP_SIGNS))
        self.assertEqual(len({tuple(rows) for rows in signs.PICTURES.values()}), len(blocks.SHOP_SIGNS))
        for slug, rows in signs.PICTURES.items():
            self.assertEqual([len(row) for row in rows], [14] * 11, slug)


if __name__ == "__main__":
    unittest.main()
