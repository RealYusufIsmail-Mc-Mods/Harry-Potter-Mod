import json
import unittest
from collections import deque

import alley
import blocks
import generate
import nbt
from walking import JUMP, reaches, walk

SIDES = ((1, 0, 0), (-1, 0, 0), (0, 1, 0), (0, -1, 0), (0, 0, 1), (0, 0, -1))
BANNED = {"chest", "trapped_chest", "ender_chest", "barrel", "hopper", "dropper", "dispenser", "furnace",
          "shulker_box", "chiseled_bookshelf", "decorated_pot", "crafter", "jukebox", "lectern", "enchanting_table",
          "anvil", "beacon", "dragon_egg", "spawner", "trial_spawner", "vault", "bee_nest", "beehive", "diamond_block",
          "emerald_block", "iron_block", "netherite_block", "ancient_debris", "tnt", "fire"}
ARRIVAL = (0.5, 65.0, -22.5)
PORCH = (0.5, 68.0, 96.5)


def read():
    """The written files put back together: states by world position, block entity data and the json."""
    data = json.loads(generate.STREET_DATA.read_text(encoding="utf-8"))
    grid, extra, sizes = {}, {}, []
    for entry in data["templates"]:
        name = entry["id"].split("/")[-1]
        template = nbt.loads((generate.STREET / f"{name}.nbt").read_bytes())
        states = [blocks.State(e["Name"].split(":")[1], tuple(sorted(e.get("Properties", {}).items())))
                  for e in template["palette"]]
        sizes.append((entry["pos"], template["size"], len(template["blocks"]), template))
        for block in template["blocks"]:
            pos = tuple(o + p for o, p in zip(entry["pos"], block["pos"]))
            assert pos not in grid, f"two templates at {pos}"
            grid[pos] = states[block["state"]]
            if "nbt" in block:
                extra[pos] = block["nbt"]
    return data, grid, extra, sizes


def add(pos, other):
    return tuple(a + b for a, b in zip(pos, other))


def inside(pos, box):
    return all(low <= value <= high for value, low, high in zip(pos, box["min"], box["max"]))


def cell_of(place):
    return tuple(int(value // 1) for value in place)


class AlleyTest(unittest.TestCase):
    @classmethod
    def setUpClass(cls):
        cls.data, cls.grid, cls.extra, cls.sizes = read()
        low, high = cls.data["bounds"]["min"], cls.data["bounds"]["max"]
        cls.limits = (low[0] - 2, high[0] + 3, low[2] - 2, high[2] + 3)
        cls.falls = set()
        cls.places = walk(cls.grid, ARRIVAL, cls.limits, grid_step=0.5, falls=cls.falls)
        cls.cells = {cell_of(place) for place in cls.places}

    def name(self, pos):
        return self.grid.get(tuple(pos), blocks.AIR).name

    def reached(self, cell, places=None):
        x, y, z = cell
        return reaches(places or self.places, x + 0.5, y, z + 0.5, slack=0.01)

    def test_two_runs_give_the_written_files(self):
        first, second = alley.files(), alley.files()
        self.assertEqual(first, second)
        templates, data = first
        self.assertEqual(data, generate.STREET_DATA.read_text(encoding="utf-8"))
        written = sorted(generate.STREET.glob("*.nbt"), key=lambda path: int(path.stem.split("_")[1]))
        self.assertEqual([path.read_bytes() for path in written], templates)

    def test_the_slices_fit_together(self):
        end = None
        for pos, size, count, template in self.sizes:
            self.assertTrue(all(1 <= s <= 48 for s in size), size)
            self.assertEqual(count, size[0] * size[1] * size[2], "air is written too")
            self.assertEqual(template["DataVersion"], 3955)
            self.assertEqual(template["entities"], [])
            if end is not None:
                self.assertEqual(pos[2], end)
            end = pos[2] + size[2]
        built = {pos: block for pos, block in alley.build().blocks.items() if block.name != "air"}
        self.assertEqual({pos: block for pos, block in self.grid.items() if block.name != "air"}, built)

    def test_every_state_is_complete_and_from_the_game(self):
        for block in set(self.grid.values()):
            allowed = blocks.TABLE[block.name]["properties"]
            self.assertEqual(set(dict(block.properties)), set(allowed), block.name)
            for key, value in block.properties:
                self.assertIn(value, allowed[key], f"{block.name} {key}")

    def test_the_street_fits_the_world_and_the_budget(self):
        low, high = self.data["bounds"]["min"], self.data["bounds"]["max"]
        for value, least, most in zip(zip(low, high), (-40, 58, -30), (40, 110, 125)):
            self.assertTrue(least <= value[0] <= value[1] <= most, value)
        self.assertLess(sum(block.name != "air" for block in self.grid.values()), 70_000)
        self.assertLess(len(self.extra), 60)
        files = [*generate.STREET.glob("*.nbt"), generate.STREET_DATA]
        self.assertLess(sum(path.stat().st_size for path in files), 600_000)

    def test_beds_have_their_data_and_nothing_can_be_written_on(self):
        for pos, block in self.grid.items():
            self.assertNotIn("sign", block.name.replace("shop_sign", ""))
            if block.name.endswith("_bed"):
                self.assertEqual(self.extra[pos]["id"], "minecraft:bed")
                dx, _, dz = blocks.STEPS[block.get("facing")]
                other = 1 if block.get("part") == "foot" else -1
                self.assertEqual(self.name((pos[0] + dx * other, pos[1], pos[2] + dz * other)), block.name)

    def test_the_arch_and_where_players_arrive(self):
        self.assertEqual(self.data["arrival"], [0, 65, -23])
        self.assertEqual(self.data["arch"], {"cell": [0, 65, -25], "facing": "south"})
        for x in range(-1, 2):
            for y in range(65, 68):
                self.assertEqual(self.name((x, y, -25)), "air")
        for x in range(-3, 4):
            for y in range(65, 71):
                self.assertIn(self.name((x, y, -26)), {"bricks", "mud_bricks", "granite"})
        for x in range(-4, 5):
            for z in range(-24, -18):
                self.assertIn(self.name((x, 64, z)), blocks.FULL)
                self.assertEqual([self.name((x, 65, z)), self.name((x, 66, z))], ["air", "air"], (x, z))

    def clear_runs(self):
        """For each row of the street, the widest stretch free at feet and head."""
        def clear(x, z):
            return all(not blocks.boxes(self.grid.get((x, y, z), blocks.AIR)) for y in (65, 66))

        runs = {}
        for z in range(-17, 91):
            best = run = []
            for x in range(-14, 15):
                run = [*run, x] if clear(x, z) else []
                best = max(best, run, key=len)
            runs[z] = best
        return runs

    def test_the_street_is_never_under_seven_wide_and_bends(self):
        runs = self.clear_runs()
        narrow = {z: len(run) for z, run in runs.items() if len(run) < 7 and z not in alley.SQUARE}
        self.assertEqual(narrow, {})
        middles = [(run[0] + run[-1]) / 2 for z, run in runs.items() if z not in alley.SQUARE]
        self.assertGreaterEqual(max(middles) - min(middles), 4)
        square = [len(runs[z]) for z in range(33, 42)]
        self.assertGreaterEqual(max(square), 13)

    def test_few_runners_are_red(self):
        red = [s["name"] for s in alley.SHOPS
               if self.grid.get(tuple(self.door_step(s["name"])), blocks.AIR).name == "red_carpet"]
        self.assertLessEqual(len(red), 3, red)

    def door_step(self, name):
        shop = next(shop for shop in self.data["shops"] if shop["name"] == name)
        behind = blocks.STEPS[blocks.OPPOSITE[shop["counter"]["facing"]]]
        return add(shop["door"], behind)

    def test_every_upstairs_is_furnished(self):
        plain = {"air", "lantern"}
        for shop in self.data["shops"]:
            if not shop["upstairs"]:
                continue
            things = {block.name for pos, block in self.grid.items() if inside(pos, shop["upstairs"])} - plain
            self.assertGreaterEqual(len([t for t in things if not t.endswith("_carpet")]), 5, shop["name"])

    def test_no_wool_among_the_owl_cages(self):
        box = next(shop for shop in self.data["shops"] if shop["name"] == "Eeylops Owls")["bounds"]
        wool = [pos for pos, block in self.grid.items() if inside(pos, box) and block.name.endswith("_wool")
                and pos[1] < 69]
        self.assertEqual(wool, [])

    def test_shops_differ(self):
        names = [shop["name"] for shop in self.data["shops"]]
        self.assertEqual((len(names), len(set(names))), (16, 16))
        for side in ("west", "east"):
            row = sorted((s for s in alley.SHOPS if s["side"] == side), key=lambda s: s["z"])
            for a, b in zip(row, row[1:]):
                self.assertNotEqual(a["roof"], b["roof"], (a["name"], b["name"]))
        for s in alley.SHOPS:
            self.assertTrue(9 <= s["width"] <= 13 and 11 <= s["depth"] <= 14, s["name"])
        self.assertGreaterEqual(sum(shop["upstairs"] is not None for shop in self.data["shops"]), 8)

    def test_each_shops_data(self):
        for shop in self.data["shops"]:
            name, counter = shop["name"], shop["counter"]
            self.assertTrue(inside(counter["cell"], shop["bounds"]), name)
            self.assertEqual([self.name(add(counter["cell"], (0, up, 0))) for up in (0, 1)], ["air", "air"], name)
            self.assertTrue(self.name(add(counter["cell"], (0, -1, 0))) in blocks.FULL, name)
            step = blocks.STEPS[counter["facing"]]
            self.assertNotEqual(self.name(add(counter["cell"], step)), "air", f"{name} counter")
            self.assertTrue(self.name(shop["door"]).endswith("_door"), name)
            board = shop["board"]
            s = next(s for s in alley.SHOPS if s["name"] == name)
            self.assertEqual(len(board["cells"]), s["width"], name)
            out = blocks.STEPS[board["facing"]]
            left_to_right = -1 if board["facing"] == "east" else 1
            for a, b in zip(board["cells"], board["cells"][1:]):
                self.assertEqual(add(a, (0, 0, left_to_right)), tuple(b), name)
            for part, cell in enumerate(board["cells"]):
                self.assertEqual(self.grid[tuple(cell)], blocks.state(
                    f"shop_board[facing={board['facing']},part={part},shop={alley.slug(name)}]"), name)
                self.assertFalse(blocks.opaque(self.grid.get(add(cell, out), blocks.AIR)), (name, cell))
            self.assertEqual(self.grid[tuple(shop["sign"])],
                             blocks.state(f"shop_sign[facing={board['facing']},shop={alley.slug(name)}]"), name)

    def test_a_player_reaches_every_shop_counter_and_upstairs_room(self):
        for shop in self.data["shops"]:
            name, counter = shop["name"], shop["counter"]
            step = blocks.STEPS[counter["facing"]]
            self.assertTrue(self.reached(shop["door"]), f"{name} door")
            self.assertTrue(self.reached(add(add(counter["cell"], step), step)), f"{name} counter")
            self.assertTrue(self.reached(counter["cell"]), f"{name} behind the counter")
            if shop["upstairs"]:
                room = shop["upstairs"]
                front = room["max" if counter["facing"] == "east" else "min"][0]
                self.assertTrue(any(inside(cell, room) and abs(cell[0] - front) <= 2 for cell in self.cells),
                                f"{name} upstairs")

    def test_a_player_reaches_the_square_the_bank_and_the_way_back(self):
        for spot in ((0.5, 65.0, 31.5), (0.5, 65.0, 43.5), (-6.5, 65.0, 37.5), PORCH, (-10.5, 65.0, 37.5)):
            self.assertTrue(reaches(self.places, *spot, slack=0.01), spot)
        back = walk(self.grid, PORCH, self.limits, grid_step=0.5)
        self.assertTrue(reaches(back, *ARRIVAL, slack=0.01))

    def test_nobody_gets_out_or_falls_through_even_by_jumping(self):
        falls = set()
        jumping = walk(self.grid, ARRIVAL, self.limits, grid_step=0.5, step=JUMP, falls=falls)
        low, high = self.data["bounds"]["min"], self.data["bounds"]["max"]
        for places, gone in ((self.places, self.falls), (jumping, falls)):
            self.assertEqual(gone, set())
            outside = [(x, y, z) for x, y, z in places
                       if not (low[0] < x < high[0] and 65 <= y < high[1] and low[2] < z < high[2])]
            self.assertEqual(outside, [])

    def test_people_have_somewhere_to_walk(self):
        lane = self.data["lane"]
        self.assertEqual([z for _, _, z in lane], sorted(z for _, _, z in lane))
        self.assertLessEqual(max(b[2] - a[2] for a, b in zip(lane, lane[1:])), 6)
        fountain = {(x, z) for x in range(-3, 4) for z in range(alley.SQUARE_MIDDLE - 3, alley.SQUARE_MIDDLE + 4)}
        stops = [*lane, *self.data["entrances"], *(shop["window"] for shop in self.data["shops"])]
        for stop in stops:
            x, y, z = stop
            self.assertTrue(self.reached(stop), stop)
            self.assertEqual([self.name((x, y, z)), self.name((x, y + 1, z))], ["air", "air"], stop)
            self.assertNotIn((x, z), fountain, stop)
            self.assertGreaterEqual(abs(x - alley.ARRIVAL[0]) + abs(z - alley.ARRIVAL[2]), 3, stop)
        for shop in self.data["shops"]:
            step = add(shop["door"], blocks.STEPS[shop["counter"]["facing"]])
            self.assertTrue(self.reached(step), shop["name"])
            self.assertTrue(inside(shop["window"], {"min": [-14, 65, -19], "max": [14, 65, 92]}), shop["name"])

    def test_the_bank_hall_is_an_empty_lit_room_behind_closed_doors(self):
        low, high = self.data["bank_hall"]["min"], self.data["bank_hall"]["max"]
        self.assertTrue(all(b - a + 1 >= size for a, b, size in zip(low, high, (21, 12, 24))))
        self.assertFalse(any(inside(cell, self.data["bank_hall"]) for cell in self.cells))
        self.assertEqual([self.name((x, 68, 97)) for x in (-1, 0, 1)], ["iron_door"] * 3)
        light = self.light()
        for x in range(low[0], high[0] + 1):
            for z in range(low[2], high[2] + 1):
                self.assertIn(self.name((x, low[1] - 1, z)), blocks.FULL)
                if self.name((x, low[1], z)) == "air":
                    self.assertGreaterEqual(light.get((x, low[1], z), 0), 1, (x, z))

    def test_ollivander_and_knockturn(self):
        ollivander = self.data["ollivander"]
        shop = next(s for s in self.data["shops"] if s["name"] == "Ollivanders")
        self.assertEqual((ollivander["cell"], ollivander["facing"]), (shop["counter"]["cell"], "east"))
        self.assertTrue(inside(ollivander["cell"], ollivander["box"]))
        low, high = ollivander["box"]["min"], ollivander["box"]["max"]
        self.assertTrue(inside(low, shop["bounds"]) and inside(high, shop["bounds"]))
        for x in range(low[0], high[0] + 1):
            for z in range(low[2], high[2] + 1):
                self.assertEqual(self.name((x, 65, z)), "air")
        arch = self.data["knockturn"]
        self.assertEqual([b - a + 1 for a, b in zip(arch["min"], arch["max"])], [1, 4, 3])
        for z in range(arch["min"][2], arch["max"][2] + 1):
            for y in range(65, 69):
                self.assertEqual(self.name((arch["min"][0], y, z)), "dark_oak_planks")

    def light(self):
        if not hasattr(AlleyTest, "levels"):
            low, high = self.data["bounds"]["min"], self.data["bounds"]["max"]
            AlleyTest.levels = blocks.light_map(self.grid, [value + 1 for value in high],
                                                [value - 1 for value in low])
        return AlleyTest.levels

    def test_nowhere_a_player_stands_is_dark(self):
        light = self.light()
        dark = [cell for cell in self.cells if light.get(cell, 0) < 1 and self.name(cell) == "air"]
        self.assertEqual(dark[:10], [])
        for shop in self.data["shops"]:
            box = shop["bounds"]
            standable = [(x, y, z) for (x, y, z), block in self.grid.items() if block.name == "air"
                         and inside((x, y, z), box) and self.name((x, y - 1, z)) in blocks.FULL
                         and self.name((x, y + 1, z)) == "air" and y in (65, 70)]
            self.assertEqual([p for p in standable if light.get(p, 0) < 1], [], shop["name"])

    def test_things_that_need_support_have_it(self):
        for pos, block in self.grid.items():
            name = block.name
            if name == "air":
                continue
            below = self.grid.get(add(pos, (0, -1, 0)), blocks.AIR)
            above = self.grid.get(add(pos, (0, 1, 0)), blocks.AIR)
            if block.get("hanging") == "true" or name == "shop_sign":
                under_it = (above.name in blocks.FULL or above.name == "iron_door"
                            or above.name == "chain" or blocks.is_slab(above) and above.get("type") != "top"
                            or blocks.is_stairs(above) and above.get("half") == "bottom")
                self.assertTrue(under_it, (name, pos, above.name))
            elif name.endswith(("lantern", "candle", "_carpet", "_pressure_plate", "cake", "campfire")) and name not in (
                    "sea_lantern", "jack_o_lantern") or name.startswith("potted_"):
                self.assertNotEqual(below.name, "air", (name, pos))
            elif name == "ladder":
                behind = add(pos, blocks.STEPS[blocks.OPPOSITE[block.get("facing")]])
                self.assertIn(self.name(behind), blocks.FULL, (name, pos))
            elif blocks.is_door(block):
                half = block.get("half")
                other = above if half == "lower" else below
                self.assertEqual(other, block.with_(half="upper" if half == "lower" else "lower"), pos)
                if half == "lower":
                    self.assertIn(below.name, blocks.FULL, pos)
            elif name == "water":
                for side in SIDES:
                    if side != (0, 1, 0):
                        self.assertIn(self.name(add(pos, side)), blocks.FULL | {"water"}, pos)
            elif name.endswith("_leaves"):
                self.assertEqual(block.get("persistent"), "true", pos)

    def test_no_block_can_fall(self):
        falls = {"gravel", "sand", "red_sand", "suspicious_sand", "suspicious_gravel", "anvil", "chipped_anvil",
                 "damaged_anvil", "dragon_egg", "scaffolding", "pointed_dripstone"}
        found = {state.name for state in self.grid.values()
                 if state.name in falls or state.name.endswith("concrete_powder")}
        self.assertEqual(found, set())

    def test_nothing_floats(self):
        solid = {pos for pos, block in self.grid.items() if block.name != "air"}
        held = {pos for pos in solid if pos[1] == 64}
        queue = deque(held)
        while queue:
            pos = queue.popleft()
            for side in SIDES:
                other = add(pos, side)
                if other in solid and other not in held:
                    held.add(other)
                    queue.append(other)
        self.assertEqual(sorted((pos, self.name(pos)) for pos in solid - held)[:12], [])

    def test_no_containers_job_blocks_or_valuables(self):
        cauldrons = next(s for s in self.data["shops"] if s["name"] == "Potage's Cauldrons")["bounds"]
        for pos, block in self.grid.items():
            name = block.name
            self.assertFalse(name in BANNED or name.endswith(("_ore", "_shulker_box")), (name, pos))
            if name == "cauldron":
                near = all(low - 2 <= v <= high + 2 for v, low, high in zip(pos, cauldrons["min"], cauldrons["max"]))
                self.assertTrue(near, pos)
            else:
                self.assertNotIn(name, blocks.JOB_SITES, pos)
            if name == "gold_block":
                self.assertGreater(pos[2], 90, "only Gringotts has gold")


if __name__ == "__main__":
    unittest.main()
