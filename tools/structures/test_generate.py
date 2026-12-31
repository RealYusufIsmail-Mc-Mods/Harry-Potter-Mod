import unittest
from collections import deque

import blocks
import generate
import nbt
import pub

WIDTH, HEIGHT, DEPTH = pub.SIZE
WOOD = ("oak", "spruce", "stripped", "planks", "log")
ROOMS = {
    "pub": (range(2, 11), range(2, 5), range(1, 10)),
    "upstairs": (range(2, 11), range(6, 11), range(1, 10)),
    "yard": (range(2, 11), range(2, 5), range(11, 16)),
}
HALF, TALL, STEP, DROP, GRID = 0.3, 1.8, 0.6, 1.0, 0.25
STREET = (8.5, 1.0, -0.5)


def read():
    """The template as the game reads it: states by place, block entity data, and the rest."""
    data = nbt.loads(generate.content())
    states = [blocks.State(entry["Name"].split(":")[1], tuple(sorted(entry.get("Properties", {}).items())))
              for entry in data["palette"]]
    grid = {tuple(block["pos"]): states[block["state"]] for block in data["blocks"]}
    extra = {tuple(block["pos"]): block["nbt"] for block in data["blocks"] if "nbt" in block}
    return data, grid, extra


def as_placed(grid, extra):
    """The blocks once the game has swapped the jigsaw for its final state."""
    out = dict(grid)
    for pos, block in grid.items():
        if block.name == "jigsaw":
            out[pos] = blocks.state(extra[pos]["final_state"].split(":")[1])
    return out


def solids(grid):
    """The boxes a player bumps into, by cell, with whether each one burns. y 0 and below is ground outside."""

    def at(cell):
        if cell in grid:
            block = grid[cell]
            return [tuple(value / 16 + cell[i % 3] for i, value in enumerate(box)) for box in blocks.boxes(block)], (
                    block.name == "campfire")
        if cell[1] <= 0:
            return [(*cell, cell[0] + 1, cell[1] + 1, cell[2] + 1)], False
        return [], False

    return at


def near(at, x, z, low, high):
    """Every box that shares space with the player's footprint between two heights."""
    for cx in range(int((x - HALF) // 1), int((x + HALF) // 1) + 1):
        for cz in range(int((z - HALF) // 1), int((z + HALF) // 1) + 1):
            for cy in range(int(low // 1) - 1, int(high // 1) + 1):
                found, burns = at((cx, cy, cz))
                for box in found:
                    if (box[0] < x + HALF - 1e-6 and box[3] > x - HALF + 1e-6 and box[2] < z + HALF - 1e-6
                            and box[5] > z - HALF + 1e-6 and box[1] < high - 1e-6 and box[4] > low + 1e-6):
                        yield box, burns


def walk(grid, start):
    """Every place a player can walk to without jumping, as (x, y, z) of the feet."""
    at = solids(grid)
    seen = {(start[0], round(start[1], 4), start[2])}
    queue = deque(seen)
    while queue:
        x, y, z = queue.popleft()
        for dx, dz in ((GRID, 0), (-GRID, 0), (0, GRID), (0, -GRID)):
            nx, nz = x + dx, z + dz
            if not (-1 <= nx <= WIDTH + 1 and -1 <= nz <= DEPTH + 1):
                continue
            floors = [(box[4], burns) for box, burns in near(at, nx, nz, y - DROP, y + STEP) if box[4] <= y + STEP + 1e-6]
            if not floors:
                continue
            top, burns = max(floors)
            if burns or any(near(at, nx, nz, top, top + TALL)) or any(near(at, x, z, y, max(y, top) + TALL)):
                continue
            place = (nx, round(top, 4), nz)
            if place not in seen:
                seen.add(place)
                queue.append(place)
    return seen


def reaches(places, x, y, z):
    return any(abs(px - x) <= GRID and abs(pz - z) <= GRID and abs(py - y) < 0.1 for px, py, pz in places)


class PubTest(unittest.TestCase):
    @classmethod
    def setUpClass(cls):
        cls.data, cls.grid, cls.extra = read()
        cls.placed = as_placed(cls.grid, cls.extra)

    def name(self, pos):
        return self.grid.get(pos, blocks.AIR).name

    def test_two_runs_give_identical_bytes(self):
        self.assertEqual(generate.content(), generate.content())
        self.assertEqual(generate.content()[4:8], b"\0\0\0\0", "the gzip time")

    def test_the_written_template_matches_the_data(self):
        self.assertEqual(nbt.loads(generate.TARGET.read_bytes()), self.data)

    def test_size_is_within_the_limits(self):
        self.assertEqual(self.data["DataVersion"], 3955)
        width, height, depth = self.data["size"]
        self.assertTrue(11 <= width <= 13, width)
        self.assertTrue(16 <= depth <= 20, depth)
        self.assertLessEqual(height, 12)
        for pos in self.grid:
            self.assertTrue(all(0 <= value < size for value, size in zip(pos, self.data["size"])), pos)

    def test_every_block_state_is_complete_and_valid(self):
        for entry in self.data["palette"]:
            namespace, name = entry["Name"].split(":")
            self.assertEqual(namespace, "harrypottermod" if name in blocks.MOD_BLOCKS else "minecraft", name)
            allowed = blocks.TABLE[name]["properties"]
            properties = entry.get("Properties", {})
            self.assertEqual(set(properties), set(allowed), name)
            for key, value in properties.items():
                self.assertIn(value, allowed[key], f"{name} {key}")

    def test_one_door_jigsaw_that_ends_a_village_street(self):
        jigsaws = [pos for pos, block in self.grid.items() if block.name == "jigsaw"]
        self.assertEqual(len(jigsaws), 1)
        x, y, z = jigsaws[0]
        self.assertEqual((y, z), (1, 0), "on the front edge, one above the ground layer")
        self.assertEqual(self.grid[jigsaws[0]].get("orientation"), "north_up")
        data = self.extra[jigsaws[0]]
        self.assertEqual(data["id"], "minecraft:jigsaw")
        self.assertEqual(data["name"], "minecraft:street")
        self.assertEqual(data["target"], "minecraft:street")
        self.assertEqual(data["pool"], "minecraft:empty")
        self.assertEqual(data["joint"], "aligned")
        self.assertIn("stone_brick_stairs[facing=south,half=bottom", data["final_state"])
        door = self.grid[x, y + 1, z + 1]
        self.assertEqual((door.name, door.get("half")), ("dark_oak_door", "lower"))

    def test_one_tom_behind_the_bar_on_a_full_block(self):
        self.assertEqual(len(self.data["entities"]), 1)
        tom = self.data["entities"][0]
        self.assertEqual(tom["nbt"]["id"], "harrypottermod:tom")
        x, y, z = tom["blockPos"]
        self.assertEqual(tom["pos"], [x + 0.5, float(y), z + 0.5])
        self.assertIn(self.name((x, y - 1, z)), blocks.FULL)
        self.assertEqual([self.name((x, y, z)), self.name((x, y + 1, z))], ["air", "air"])
        self.assertEqual(tom["nbt"]["Rotation"], [-90.0, 0.0])
        self.assertTrue(blocks.is_stairs(self.grid[x + 1, y, z]), "the counter is in front of him")
        self.assertNotIn("Home", tom["nbt"])

    def test_tom_can_get_out_from_behind_the_bar(self):
        x, y, z = pub.TOM
        places = walk(self.placed, (x + 0.5, float(y), z + 0.5))
        self.assertTrue(reaches(places, 6.5, 2.0, 7.5))

    def test_the_yard_wall_is_plain_brick_with_nothing_behind(self):
        xs = sorted({x for x, y, z in pub.YARD_WALL})
        ys = sorted({y for x, y, z in pub.YARD_WALL})
        self.assertGreaterEqual(len(xs), 5)
        self.assertGreaterEqual(len(ys), 4)
        for pos in pub.YARD_WALL:
            self.assertEqual(self.name(pos), "arch_bricks" if pos in (*pub.ARCH, pub.KEY) else "bricks", pos)
        floor = ys[0] - 1
        for x in xs[1:-1]:
            self.assertIn(self.name((x, floor, pub.YARD_WALL_Z - 1)), blocks.FULL)
            for y in ys:
                self.assertEqual(self.name((x, y, pub.YARD_WALL_Z - 1)) in ("air", "composter"), True, (x, y))
        self.assertEqual([pos for pos in self.grid if pos[2] > pub.YARD_WALL_Z], [])
        self.assertIn(pub.YARD_WALL_CENTRE, pub.YARD_WALL)

    def test_the_arch_and_the_right_brick(self):
        placed = {pos: block for pos, block in self.grid.items() if block.name == "arch_bricks"}
        self.assertEqual(set(placed), {*pub.ARCH, pub.KEY})
        self.assertEqual(len(placed), 10)
        self.assertEqual({(block.get("facing"), block.get("folded")) for block in placed.values()}, {("north", "0")})
        self.assertEqual({x for x, _, _ in pub.ARCH}, {5, 6, 7})
        self.assertEqual({y for _, y, _ in pub.ARCH}, {2, 3, 4})
        self.assertEqual(sorted(block.get("cell") for block in placed.values()),
                         sorted(cell for cell in blocks.ARCH_CELLS if cell != "key_left"))
        x, y, z = pub.BIN
        self.assertEqual(self.name(pub.BIN), "composter")
        self.assertEqual(pub.KEY, (x + 2, y + 3, z + 1), "three up and two across from the bin")
        self.assertEqual(placed[pub.KEY].get("cell"), "key_right")
        for (x, y, _), cell in pub.ARCH.items():
            if cell != "centre":
                row, side = cell.split("_")
                self.assertEqual({5: "right", 6: "middle", 7: "left"}[x], side, cell)
                self.assertEqual({2: "bottom", 3: "middle", 4: "top"}[y], row, cell)
        self.assertEqual(tuple(k - t for k, t in zip(pub.KEY, pub.TOM)), (1, 3, 10), "Tom.KEY_FROM_BAR")

    def test_no_place_inside_is_dark(self):
        light = blocks.light_map(self.placed, pub.SIZE)
        for room, (xs, ys, zs) in ROOMS.items():
            dark = [(x, y, z) for x in xs for y in ys for z in zs
                    if (x, y, z) in self.placed and not blocks.opaque(self.placed[x, y, z])
                    and light.get((x, y, z), 0) < 1]
            self.assertEqual(dark, [], room)

    def test_job_sites_and_beds(self):
        sites = sorted(block.name for block in self.grid.values() if block.name in blocks.JOB_SITES)
        self.assertEqual(sites, ["cauldron", "cauldron", "composter"])
        beds = {pos: block for pos, block in self.grid.items() if block.name.endswith("_bed")}
        heads = [pos for pos, block in beds.items() if block.get("part") == "head"]
        self.assertEqual((len(beds), len(heads)), (4, 2))
        for x, y, z in heads:
            facing = beds[x, y, z].get("facing")
            dx, _, dz = blocks.STEPS[blocks.OPPOSITE[facing]]
            foot = beds[x + dx, y, z + dz]
            self.assertEqual((foot.get("part"), foot.get("facing")), ("foot", facing))

    def test_the_sign_cauldron_is_too_high_for_a_villager(self):
        signs = [pos for pos, block in self.grid.items() if block.name == "cauldron" and pos[2] == 0]
        self.assertEqual(len(signs), 1)
        self.assertGreaterEqual(signs[0][1], 4)

    def test_doors_have_two_halves(self):
        doors = {pos: block for pos, block in self.grid.items() if blocks.is_door(block)}
        self.assertEqual(len(doors), 4)
        for (x, y, z), lower in doors.items():
            if lower.get("half") == "lower":
                self.assertEqual(doors[x, y + 1, z], lower.with_(half="upper"))
                self.assertIn(self.name((x, y - 1, z)), blocks.FULL)

    def test_things_that_need_support_have_it(self):
        for (x, y, z), block in self.placed.items():
            below = self.placed.get((x, y - 1, z), blocks.AIR)
            above = self.placed.get((x, y + 1, z), blocks.AIR)
            hangs = block.get("hanging") == "true" or block.name.endswith("_hanging_sign")
            if hangs:
                self.assertTrue(above.name in blocks.FULL or (blocks.is_slab(above) and above.get("type") != "top"),
                                (block.name, x, y, z, above.name))
            elif block.name in ("lantern", "candle", "flower_pot", "campfire") or block.name.endswith(
                    ("_carpet", "_pressure_plate")):
                self.assertNotEqual(below.name, "air", (block.name, x, y, z))

    def test_nothing_floats(self):
        solid = {pos for pos, block in self.grid.items() if block.name != "air"}
        held = {pos for pos in solid if pos[1] == 0}
        queue = deque(held)
        while queue:
            x, y, z = queue.popleft()
            for dx, dy, dz in ((1, 0, 0), (-1, 0, 0), (0, 1, 0), (0, -1, 0), (0, 0, 1), (0, 0, -1)):
                pos = (x + dx, y + dy, z + dz)
                if pos in solid and pos not in held:
                    held.add(pos)
                    queue.append(pos)
        self.assertEqual(sorted(solid - held), [])

    def test_walls_and_roof_are_closed(self):
        def shuts(block):
            return (blocks.opaque(block) or blocks.is_pane(block) or blocks.is_door(block)
                    or blocks.is_trapdoor(block))

        for start in ((3, 2, 6), (6, 6, 5)):
            seen, queue = {start}, deque([start])
            while queue:
                x, y, z = queue.popleft()
                for dx, dy, dz in ((1, 0, 0), (-1, 0, 0), (0, 1, 0), (0, -1, 0), (0, 0, 1), (0, 0, -1)):
                    pos = (x + dx, y + dy, z + dz)
                    if pos in seen:
                        continue
                    self.assertIn(pos, self.placed, f"open to the outside next to {(x, y, z)}")
                    if not shuts(self.placed[pos]):
                        seen.add(pos)
                        queue.append(pos)

    def test_no_fire_next_to_wood(self):
        for (x, y, z), block in self.grid.items():
            if block.name != "campfire":
                continue
            for dx, dy, dz in ((1, 0, 0), (-1, 0, 0), (0, 1, 0), (0, -1, 0), (0, 0, 1), (0, 0, -1)):
                beside = self.name((x + dx, y + dy, z + dz))
                self.assertFalse(any(word in beside for word in WOOD), (beside, x, y, z))
        self.assertNotIn("fire", {block.name for block in self.grid.values()})

    def test_a_player_walks_from_the_street_to_the_yard(self):
        places = walk(self.placed, STREET)
        self.assertTrue(reaches(places, 8.5, 2.0, 1.5), "through the front door")
        self.assertTrue(reaches(places, 6.5, 2.0, 10.5), "through the back door")
        x, _, z = pub.YARD_WALL_CENTRE
        self.assertTrue(reaches(places, x + 0.5, 2.0, z - 0.5), "to the wall in the yard")

    def test_a_player_walks_up_the_stairs_to_both_beds(self):
        places = walk(self.placed, STREET)
        self.assertTrue(reaches(places, 10.5, 6.0, 8.5), "off the top of the stairs")
        self.assertTrue(reaches(places, 4.5, 6.0, 2.5), "to the front bed")
        self.assertTrue(reaches(places, 4.5, 6.0, 6.5), "to the back bed")


if __name__ == "__main__":
    unittest.main()
