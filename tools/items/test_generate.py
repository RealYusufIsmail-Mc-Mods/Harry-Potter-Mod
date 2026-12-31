import io
import itertools
import json
import re
import unittest

import numpy as np
from PIL import Image

import generate  # first: it puts tools/wands on the path
import arch
import draw
import item_data as data
import tom
import wizard

JAVA = generate.ROOT / "common/src/main/java/io/github/realyusufismail/harrypotter"
SELECTOR = JAVA / "gui/SpellSelectorScreen.java"
BOOK = JAVA / "gui/HandbookScreen.java"
BOOK_LAYOUT = JAVA / "handbook/HandbookLayout.java"
ARCH = JAVA / "blocks/ArchBricksBlock.java"
HINT = JAVA / "client/gui/WandHintOverlay.java"
MANA_HUD = JAVA / "client/gui/ManaHudOverlay.java"
MANA_BAR = JAVA / "capabilities/ManaBar.java"
# share of a mark's ink that the closest other mark doesn't have. The closest pair measured 0.35
MARK_DIFFERENCE = 0.3
# share of pixels that are clearly another colour or brightness. The closest pair of books measured over 0.2
BOOK_DIFFERENCE = 0.2
PARTICLE_SIZES = {"burst": 64, "feather": 16, "glow": 64, "skull": 16, "tile": 16}
SOURCES = ("common/src/main/java", "fabric/src/main/java", "neoforge/src/main/java", "forge/src/main/java")


def pixels(content, size=None):
    image = Image.open(io.BytesIO(content)).convert("RGBA")
    if size:
        image = image.resize((size, size), Image.Resampling.NEAREST)
    return np.asarray(image, int)


def luminance(rgb):
    part = np.asarray(rgb, float) / 255
    part = np.where(part <= 0.04045, part / 12.92, ((part + 0.055) / 1.055) ** 2.4)
    return part @ [0.2126, 0.7152, 0.0722]


def contrast(a, b):
    low, high = sorted((luminance(a), luminance(b)))
    return (high + 0.05) / (low + 0.05)


def inks(source):
    return {name: tuple(bytes.fromhex(value)) for name, value in
            re.findall(r"int (\w*INK) = 0xFF([0-9A-F]{6});", source.read_text(encoding="utf-8"))}


def number(source, name):
    return int(re.search(rf"int {name} = (\d+);", source.read_text(encoding="utf-8")).group(1))


class ItemArtTest(unittest.TestCase):
    @classmethod
    def setUpClass(cls):
        cls.files = generate.files()

    def test_two_runs_give_identical_files(self):
        self.assertEqual(self.files, generate.files())

    def test_written_files_match_the_data(self):
        for path, content in self.files.items():
            written = (generate.TEXTURES / path).read_bytes()
            if path.endswith(".png"):
                np.testing.assert_array_equal(pixels(content), pixels(written), path)
            else:
                self.assertEqual(content, written, path)

    def test_toms_skin_fills_the_villager_model(self):
        skin = pixels(self.files["entity/tom.png"])
        self.assertEqual(skin.shape[:2], (64, 64))
        for name, part in tom.MODEL.items():
            for side, (left, top, width, height) in tom.faces(part).items():
                alpha = skin[top:top + height, left:left + width, 3]
                if name == "hat":
                    self.assertEqual(alpha.max(), 0, "no hat on a bald head")
                elif name != "jacket":
                    self.assertEqual(alpha.min(), 255, f"a hole in the {side} of the {name}")

    def test_tom_is_bald_and_wears_an_apron(self):
        skin = pixels(self.files["entity/tom.png"])
        left, top, width, height = tom.faces(tom.MODEL["head"])["top"]
        crown = skin[top:top + height, left:left + width, :3]
        self.assertTrue((crown[..., 0] - crown[..., 2] > 20).all(), "bare skin on top, not grey hair")
        left, top, width, _ = tom.faces(tom.MODEL["jacket"])["front"]
        self.assertEqual(skin[top:top + 9, left:left + width, 3].max(), 0, "the chest shows through")
        self.assertEqual(skin[top + 11:top + 19, left + 1:left + 7, 3].min(), 255, "the apron")

    def test_the_wandmaker_covers_the_villagers_clothes(self):
        for kind in ("villager", "zombie_villager"):
            clothes = pixels(self.files[f"entity/{kind}/profession/wandmaker.png"])
            for name, part in tom.MODEL.items():
                if name in ("head", "nose", "hat", "forearms") or (kind == "zombie_villager" and "arm" in name):
                    continue
                for side, (left, top, width, height) in tom.faces(part).items():
                    if name == "jacket" and side in ("top", "bottom") or side in ("top", "bottom") and "leg" in name:
                        continue
                    alpha = clothes[top:top + height, left:left + width, 3]
                    self.assertEqual(alpha.min(), 255, f"{kind} {name} {side}")
            left, top, width, height = tom.faces(tom.MODEL["head"])["front"]
            self.assertEqual(clothes[top:top + height, left:left + width, 3].max(), 0, f"{kind} face")

    def test_the_wizard_skins_are_drawn_for_the_java_model(self):
        source = (generate.ROOT / "common/src/main/java/io/github/realyusufismail/harrypotter/client/model"
                  / "WizardModel.java").read_text()
        java, parts = {}, {}
        for part, mirrored, parent, name, numbers in re.findall(
                r'(?:PartDefinition (\w+) = )?add(Mirrored)?\((\w+), "(\w+)", ([^;]*)\);', source):
            u, v, x, y, z, w, h, d, px, py, pz, turn, inflate = [float(n.rstrip("F")) for n in numbers.split(", ")]
            if parent in parts:
                px, py, pz = (a + b for a, b in zip((px, py, pz), java[parts[parent]][3]))
            java[name] = ((u, v), (x, y, z), (w, h, d), (px, py, pz), turn, inflate, bool(mirrored))
            if part:
                parts[part] = name
        self.assertEqual(java, wizard.MODEL)
        size = tuple(int(n) for n in re.search(r"LayerDefinition\.create\(mesh, (\d+), (\d+)\)", source).groups())
        self.assertEqual(size, (wizard.WIDTH, wizard.HEIGHT))

    def test_no_two_parts_of_the_wizard_share_a_texel(self):
        owner = {}
        for name, part in wizard.MODEL.items():
            for left, top, width, height in tom.faces(part).values():
                for texel in itertools.product(range(left, left + width), range(top, top + height)):
                    self.assertTrue(texel[0] < wizard.WIDTH and texel[1] < wizard.HEIGHT, name)
                    self.assertEqual(owner.setdefault(texel, part[0]), part[0], name)

    def test_every_look_is_dressed(self):
        entity = (generate.ROOT / "common/src/main/java/io/github/realyusufismail/harrypotter/entities"
                  / "Wizard.java")
        self.assertEqual(int(number(entity, "LOOKS")), len(wizard.LOOKS))
        self.assertGreaterEqual(len(wizard.LOOKS), 8)
        skins = [pixels(self.files[f"entity/wizard/{look}.png"]) for look in range(len(wizard.LOOKS))]
        self.assertEqual(len({skin.tobytes() for skin in skins}), len(skins))

        def drawn(skin, part):
            return [bool(skin[top:top + height, left:left + width, 3].all())
                    for left, top, width, height in tom.faces(wizard.MODEL[part]).values()]

        for who, skin in zip(wizard.LOOKS, skins):
            for part in ("head", "nose", "body", "waist", "skirt", "hem", "right_arm", "right_cuff", "right_leg"):
                self.assertTrue(all(drawn(skin, part)), part)
            self.assertNotEqual(who["hat"] is None, not who["hood"])
            for part in ("brim", "crown", "peak"):
                self.assertEqual(all(drawn(skin, part)), who["hat"] is not None, part)
            self.assertEqual(all(drawn(skin, "tip")), who["hat"] == "straight")
            self.assertEqual(all(drawn(skin, "bent_tip")), who["hat"] == "bent")
        self.assertEqual({who["hat"] for who in wizard.LOOKS}, {"straight", "bent", None})
        self.assertGreaterEqual(len({who["skin"] for who in wizard.LOOKS}), 5)
        self.assertGreaterEqual(len({who["robe"] for who in wizard.LOOKS}), 8)
        for trait in ("beard", "spectacles", "hood", "old"):
            self.assertGreaterEqual(sum(bool(who[trait]) for who in wizard.LOOKS), 2, trait)

    def test_particle_definitions_list_their_frames(self):
        types = generate.particle_types()
        self.assertEqual({f"{name}.json" for name in [*data.PARTICLES, "glow", "burst"]}, set(types))
        for name, content in types.items():
            self.assertEqual(content, (generate.ASSETS / "particles" / name).read_bytes(), name)
            for texture in json.loads(content)["textures"]:
                self.assertIn(f"particle/{texture.split(':')[1]}.png", self.files)

    def test_no_minecraft_particle_is_used(self):
        used = [f"{path.relative_to(generate.ROOT)}:{number}" for folder in SOURCES
                for path in sorted((generate.ROOT / folder).rglob("*.java"))
                for number, line in enumerate(path.read_text(encoding="utf-8").splitlines(), 1)
                if re.search(r"\bParticleTypes\b", line)]
        self.assertEqual([], used)

    def test_sizes(self):
        for path, content in self.files.items():
            if not path.endswith(".png"):
                continue
            height, width = pixels(content).shape[:2]
            if path.startswith("item/"):
                expected = (32, 32)
            elif "/spell/" in path:
                expected = (16, 16)
            elif path.startswith("entity/wizard/"):
                expected = (wizard.WIDTH, wizard.HEIGHT)
            elif path.startswith("entity/"):
                expected = (64, 64)
            elif path.startswith("particle/"):
                side = PARTICLE_SIZES.get(path[len("particle/"):].rsplit("_", 1)[0], 8)
                expected = (side, side)
            elif path.startswith("block/"):
                expected = (arch.SIZE, arch.SIZE * arch.HAZE_FRAMES)
            elif "/karma_" in path:
                expected = (9, 9)
            elif path == "gui/mana_bar.png":
                expected = (61, 9)
            elif "/mana_" in path:
                expected = (50, 5)
            elif path == "gui/sprites/handbook/book.png":
                expected = draw.BOOK_SIZE
            elif path == "gui/sprites/handbook/scroll_thumb.png":
                expected = draw.THUMB[:2]
            elif "/handbook/" in path:
                expected = draw.TAB_SIZE
            elif "/hint/" in path:
                expected = generate.HINT[:2]
            else:
                expected = generate.NINE_SLICE[path.split("/")[-1][:-4]][:2]
            self.assertEqual(expected, (width, height), path)

    def test_the_arch_block_files_are_written(self):
        for path, content in generate.block_files().items():
            self.assertEqual(content, (generate.ASSETS / path).read_bytes(), path)

    def test_the_haze_hides_what_is_behind_and_tiles(self):
        frames = pixels(self.files["block/arch_haze.png"]).reshape(arch.HAZE_FRAMES, arch.SIZE, arch.SIZE, 4)
        self.assertEqual(frames[..., 3].min(), 255, "the village shows through")
        self.assertTrue((frames[..., 0] > frames[..., 2]).all(), "not warm")
        self.assertTrue((frames[0] != frames[1]).any(), "it does not move")
        for axis in (1, 2):
            steps = np.abs(np.diff(frames, axis=axis, append=frames.take([0], axis=axis)))
            edge = steps.take(arch.SIZE - 1, axis=axis)
            self.assertLessEqual(edge.max(), steps.max(), "a seam between two cells")

    def test_every_arch_state_has_a_model(self):
        source = ARCH.read_text(encoding="utf-8")
        cells = [name.lower() for name in re.findall(r"^ {8}([A-Z_]+)\(-?\d, \d\)", source, re.MULTILINE)]
        self.assertEqual(sorted(cells), sorted(arch.CELLS))
        variants = arch.block_states()["variants"]
        self.assertEqual(len(variants), 11 * 4 * 4)
        written = generate.block_files()
        for key, variant in variants.items():
            if variant["model"] != arch.BRICKS:
                self.assertIn(f"models/{variant['model'].split(':')[1]}.json", written, key)
            state = dict(part.split("=") for part in key.split(","))
            closed = state["folded"] == "0" or state["cell"].startswith("key")
            self.assertEqual(variant["model"] == arch.BRICKS, closed, key)

    def test_a_folding_brick_shrinks_to_the_edge_of_the_arch(self):
        edges = {"left": (2, 16), "right": (0, 0), "top_middle": (3, 16), "top_left": (2, 16), "top_right": (0, 0)}
        for shape in set(arch.CELLS.values()) - {None}:
            areas = [sum((x1 - x0) * (y1 - y0) for x0, y0, x1, y1 in arch.bricks(shape, folded))
                     for folded in (1, 2, 3)]
            self.assertEqual(areas, sorted(areas, reverse=True), shape)
            self.assertLess(areas[0], 256, shape)
            for folded in (1, 2, 3):
                for box in arch.bricks(shape, folded)[:1]:
                    if shape in edges:
                        side, value = edges[shape]
                        self.assertEqual(box[side], value, (shape, folded))
        self.assertEqual(arch.bricks("middle", 3), [], "something floats in the middle of the arch")

    def test_every_spell_has_a_mark_and_every_book_a_cover(self):
        spells = json.loads((generate.ROOT / "wiki/data/spells.json").read_text(encoding="utf-8"))
        self.assertEqual(set(spells), set(data.MARKS))
        self.assertEqual(set(spells), set(data.INKS))
        self.assertEqual(set(spells) - {"lumos", "nox"}, set(data.BOOKS))

    def test_marks_differ_in_shape(self):
        for a, b in itertools.combinations(data.MARKS, 2):
            one, two = draw.mask(data.MARKS[a]), draw.mask(data.MARKS[b])
            self.assertGreaterEqual((one ^ two).sum() / (one | two).sum(), MARK_DIFFERENCE, f"{a} and {b}")

    def test_books_differ_in_a_slot(self):
        for size in (32, 16):
            books = {spell: pixels(self.files[f"item/spell_book_{spell}.png"], size) for spell in data.BOOKS}
            for a, b in itertools.combinations(books, 2):
                share = (np.abs(books[a] - books[b]).max(axis=-1) > 40).mean()
                self.assertGreaterEqual(share, BOOK_DIFFERENCE, f"{a} and {b} at {size}")

    def test_handbook_text_can_be_read(self):
        used = inks(BOOK)
        self.assertEqual({"INK", "FADED_INK", "MANA_INK", "DONE_INK"}, set(used))
        book = pixels(self.files["gui/sprites/handbook/book.png"])
        top, height = number(BOOK_LAYOUT, "TEXT_TOP"), number(BOOK_LAYOUT, "TEXT_HEIGHT")
        width = number(BOOK_LAYOUT, "TEXT_WIDTH")
        for left in (number(BOOK_LAYOUT, "LEFT_TEXT"), number(BOOK_LAYOUT, "RIGHT_TEXT")):
            paper = book[top:top + height, left:left + width, :3].reshape(-1, 3)
            darkest = min(paper, key=luminance)
            for name, ink in used.items():
                self.assertGreaterEqual(contrast(ink, darkest), 4.5, f"{name} on the page at {left}")

    def test_mana_fits_inside_its_bar(self):
        bar = pixels(self.files["gui/mana_bar.png"])
        self.assertEqual(bar.shape[:2], (number(MANA_HUD, "BAR_HEIGHT"), number(MANA_HUD, "BAR_WIDTH")))
        x, y = number(MANA_HUD, "FILL_X"), number(MANA_HUD, "FILL_Y")
        width, height = number(MANA_BAR, "WIDTH"), number(MANA_HUD, "FILL_HEIGHT")
        inside = bar[y:y + height, x + 1:x + width, :3]
        for row, ink in zip(inside, data.MANA_ROWS["bar"]):
            self.assertTrue((row == ink).all())
        for name in ("fill", "cost"):
            self.assertEqual(pixels(self.files[f"gui/mana_{name}.png"]).shape[:2], (height, width))

    def test_wand_window_text_can_be_read(self):
        used = inks(HINT)
        self.assertEqual({"INK", "FADED_INK", "MANA_INK", "WARN_INK"}, set(used))
        paper = pixels(self.files["gui/sprites/hint/panel.png"])[4:-4, 4:-4, :3].reshape(-1, 3)
        darkest = min(paper, key=luminance)
        for name, ink in used.items():
            self.assertGreaterEqual(contrast(ink, darkest), 4.5, name)

    def test_selector_text_can_be_read(self):
        used = inks(SELECTOR)
        self.assertEqual({"INK", "FADED_INK", "MANA_INK"}, set(used))
        # the slot inside its frame, and the panel inside its torn edge, where the title and hint sit
        papers = {name: pixels(self.files[f"gui/sprites/selector/{name}.png"])[5:-5, 5:-5] for name in data.SLOTS}
        papers["panel"] = pixels(self.files["gui/sprites/selector/panel.png"])[4:-4, 6:-6]
        for where, paper in papers.items():
            darkest = min(paper[..., :3].reshape(-1, 3), key=luminance)
            for name, ink in used.items():
                self.assertGreaterEqual(contrast(ink, darkest), 4.5, f"{name} on {where}")
            if where != "panel":
                for spell, ink in data.INKS.items():
                    self.assertGreaterEqual(contrast(ink, darkest), 3, f"the {spell} mark on {where}")


if __name__ == "__main__":
    unittest.main()
