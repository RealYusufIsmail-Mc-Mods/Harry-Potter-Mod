"""Where a player can walk in a set of blocks, for the tests."""

from collections import deque

import blocks

HALF, TALL, STEP, DROP, GRID = 0.3, 1.8, 0.6, 1.0, 0.25
JUMP, FAR = 1.25, 40.0


def solids(grid, ground=None):
    """The boxes a player bumps into, by cell, with whether each one burns. Cells left out are ground up to ground."""
    known = {}

    def at(cell):
        found = known.get(cell)
        if found is None:
            block = grid.get(cell)
            if block is not None:
                found = [tuple(value / 16 + cell[i % 3] for i, value in enumerate(box))
                         for box in blocks.boxes(block)], block.name == "campfire"
            elif ground is not None and cell[1] <= ground:
                found = [(*cell, cell[0] + 1, cell[1] + 1, cell[2] + 1)], False
            else:
                found = [], False
            known[cell] = found
        return found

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


def walk(grid, start, limits, ground=None, grid_step=GRID, step=STEP, falls=None):
    """Every place a player can get to from start, as (x, y, z) of the feet. limits is (x0, x1, z0, z1).

    Without falls a player stays where there is floor within DROP. With falls, a player also walks off edges, and the
    places with nothing at all below are added to that set.
    """
    at = solids(grid, ground)
    seen = {(start[0], round(start[1], 4), start[2])}
    queue = deque(seen)
    x0, x1, z0, z1 = limits

    def floors(x, z, y, depth):
        return [(box[4], burns) for box, burns in near(at, x, z, y - depth, y + step) if box[4] <= y + step + 1e-6]

    while queue:
        x, y, z = queue.popleft()
        for dx, dz in ((grid_step, 0), (-grid_step, 0), (0, grid_step), (0, -grid_step)):
            nx, nz = x + dx, z + dz
            if not (x0 <= nx <= x1 and z0 <= nz <= z1):
                continue
            under = floors(nx, nz, y, DROP)
            if not under and falls is not None:
                if any(near(at, nx, nz, y, y + TALL)):
                    continue
                under = floors(nx, nz, y, FAR)
                if not under:
                    falls.add((nx, y, nz))
            if not under:
                continue
            top, burns = max(under)
            if burns or any(near(at, nx, nz, top, top + TALL)) or any(near(at, x, z, y, max(y, top) + TALL)):
                continue
            place = (nx, round(top, 4), nz)
            if place not in seen:
                seen.add(place)
                queue.append(place)
    return seen


def reaches(places, x, y, z, slack=GRID):
    return any(abs(px - x) <= slack and abs(pz - z) <= slack and abs(py - y) < 0.1 for px, py, pz in places)
