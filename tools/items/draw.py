"""Draws the flat items, spell marks, selector slots and karma icons from item_data."""

import zlib

import numpy as np
from PIL import Image

import item_data as data
from bake import Noise

SIZE = 32
IRON = (132, 132, 138)
BOOK_SIZE = (300, 200)
PAGE_LEFT, PAGE_TOP, PAGE_BOTTOM = 10, 7, 13
TAB_SIZE = (24, 24)
THUMB = (4, 8, 1)
HINT_SIZE, HINT_BORDER = 32, 6


def rng_for(name):
    return np.random.default_rng(zlib.crc32(name.encode()))


def rows(art):
    lines = [line.strip() for line in art.strip().splitlines()]
    assert len({len(line) for line in lines} | {len(lines)}) == 1, "art is not square"
    return lines


def mask(art, chars="#"):
    return np.array([[c in chars for c in line] for line in rows(art)])


def grain(rng, width, height, cell, period=None):
    """Value noise from -0.5 to 0.5, one value per pixel. With a period it repeats in both directions."""
    across, down = period or (width, height)
    around = max(1, round(across / cell))
    steps = max(1, round(down / cell))
    noise = Noise(rng, around, steps / down, down)
    if period:
        noise.grid[:, steps] = noise.grid[:, 0]
    x, y = np.meshgrid(np.arange(width) % across, np.arange(height) % down)
    return noise((x + 0.5) / across, y + 0.5)


def mix(a, b, t):
    return tuple(int(round(x + (y - x) * t)) for x, y in zip(a, b))


def shade(colour, amount):
    """Darker below zero and cooler, lighter above zero and warmer."""
    if amount < 0:
        return mix(colour, (18, 8, 16), min(1, -amount))
    return mix(colour, (255, 236, 196), min(1, amount))


class Canvas:
    def __init__(self, width=SIZE, height=SIZE):
        self.pixels = np.zeros((height, width, 4), np.uint8)

    def put(self, x, y, colour, alpha=255):
        if 0 <= y < self.pixels.shape[0] and 0 <= x < self.pixels.shape[1]:
            self.pixels[y, x] = (*colour, alpha)

    def fill(self, x0, y0, x1, y1, colour, alpha=255):
        for y in range(y0, y1 + 1):
            for x in range(x0, x1 + 1):
                self.put(x, y, colour, alpha)

    def clear(self, x, y):
        self.put(x, y, (0, 0, 0), 0)

    def outline(self, colour):
        """A one pixel rim around everything drawn so far."""
        solid = self.pixels[:, :, 3] > 0
        near = np.zeros_like(solid)
        near[1:] |= solid[:-1]
        near[:-1] |= solid[1:]
        near[:, 1:] |= solid[:, :-1]
        near[:, :-1] |= solid[:, 1:]
        self.pixels[near & ~solid] = (*colour, 255)

    def image(self):
        return Image.fromarray(self.pixels.copy(), "RGBA")


def mark_sprite(spell):
    ink = data.INKS[spell]
    shape = mask(data.MARKS[spell])
    tone = grain(rng_for(spell), 16, 16, 3)
    out = Canvas(16, 16)
    for y, x in zip(*np.nonzero(shape)):
        lit = (y == 0 or not shape[y - 1, x]) or (x == 0 or not shape[y, x - 1])
        out.put(int(x), int(y), shade(ink, (0.16 if lit else 0) + 0.12 * tone[y, x]))
    return out.image()


def leather(canvas, rng, x0, y0, x1, y1, colour, cloth=False):
    coarse, fine = grain(rng, SIZE, SIZE, 6), grain(rng, SIZE, SIZE, 1.6)
    speck = rng.random((SIZE, SIZE))
    for y in range(y0, y1 + 1):
        for x in range(x0, x1 + 1):
            light = 0.10 - 0.22 * ((x - x0) / (x1 - x0 + 1) * 0.4 + (y - y0) / (y1 - y0 + 1) * 0.6)
            value = light + 0.26 * coarse[y, x] + 0.14 * fine[y, x]
            if cloth:
                value = light + 0.12 * coarse[y, x] + (0.09 if (x + y) % 2 else -0.07)
            elif speck[y, x] < 0.04:
                value -= 0.16
            canvas.put(x, y, shade(colour, value))


def pages(canvas, rng, x0, y0, x1, y1, upright):
    tone = rng.random(SIZE)
    for y in range(y0, y1 + 1):
        for x in range(x0, x1 + 1):
            line = x - x0 if upright else y - y0
            along = y if upright else x
            colour = (232, 218, 180) if line % 2 == 0 else (188, 166, 124)
            canvas.put(x, y, shade(colour, -0.12 * (tone[(along // 3 + line * 7) % SIZE] > 0.6)))


def corner(canvas, x, y, dx, dy, size, colour, rivet=None):
    for i in range(size):
        for j in range(size - i):
            edge = i + j == size - 1
            canvas.put(x + dx * i, y + dy * j, shade(colour, -0.28 if edge else 0.2 - 0.1 * (i + j)))
    if rivet:
        canvas.put(x + dx, y + dy, rivet)


def stamp(canvas, rng, spell, x0, y0, colour, under):
    shape = mask(data.MARKS[spell])
    for y, x in zip(*np.nonzero(shape)):
        canvas.put(x0 + x + 1, y0 + y + 1, shade(under, -0.6))
    wear = rng.random(shape.shape)
    for y, x in zip(*np.nonzero(shape)):
        lit = 0.14 if y == 0 or not shape[y - 1, x] else 0.0
        worn = 0.22 if wear[y, x] < 0.09 else 0.0
        canvas.put(x0 + x, y0 + y, mix(shade(colour, lit), under, worn))


def iron_band(canvas, x0, x1, y):
    for x in range(x0, x1 + 1):
        canvas.put(x, y, shade(IRON, 0.18 - 0.2 * (x - x0) / (x1 - x0)))
        canvas.put(x, y + 1, shade(IRON, -0.4))
    for x in range(x0 + 2, x1, 5):
        canvas.put(x, y, (214, 212, 206))
        canvas.put(x, y + 1, (52, 50, 56))


def book(spell):
    look = data.BOOKS[spell]
    kind, hide = look["kind"], look["leather"]
    rng = rng_for("book " + spell)
    canvas = Canvas()

    # back board, page block, then spine and front cover over them
    leather(canvas, rng, 5, 3, 28, 30, shade(hide, -0.35))
    pages(canvas, rng, 27, 3, 28, 28, True)
    pages(canvas, rng, 7, 28, 28, 29, False)
    leather(canvas, rng, 3, 1, 6, 29, shade(hide, -0.16), kind == data.HEALING)
    leather(canvas, rng, 7, 1, 26, 27, hide, kind == data.HEALING)
    for y in range(1, 30):
        canvas.put(4, y, shade(tuple(int(v) for v in canvas.pixels[y, 4, :3]), 0.2))
    for y in range(1, 28):
        canvas.put(7, y, shade(hide, -0.42))
        canvas.put(8, y, shade(hide, 0.16 if y % 9 else 0.04))
    for x in range(9, 27):
        canvas.put(x, 1, shade(hide, 0.24 - 0.12 * (rng.random() < 0.3)))
        canvas.put(x, 27, shade(hide, -0.3))
    for y in range(2, 28):
        canvas.put(26, y, shade(hide, -0.22 if rng.random() > 0.12 else 0.2))

    heights = {1: [14], 2: [7, 21], 3: [5, 14, 23]}.get(look["bands"], [])
    for y in heights:
        for x in range(3, 7):
            canvas.put(x, y, shade(hide, 0.34 - 0.09 * abs(x - 4)))
            canvas.put(x, y + 1, shade(hide, -0.55))

    if kind == data.CHARM:
        for x, y, dx, dy in ((26, 1, -1, 1), (26, 27, -1, -1)):
            corner(canvas, x, y, dx, dy, 4, shade(hide, -0.3))
    elif kind == data.JINX:
        for x in range(10, 25, 2):
            canvas.put(x, 3, shade(hide, 0.45))
        for x, y, dx, dy in ((26, 1, -1, 1), (26, 27, -1, -1), (9, 1, 1, 1), (9, 27, 1, -1)):
            corner(canvas, x, y, dx, dy, 4, shade(hide, -0.42))
        for x in range(9, 30):
            canvas.put(x, 23, shade((112, 76, 44), 0.18))
            canvas.put(x, 24, (102, 66, 38))
            canvas.put(x, 25, (54, 32, 20))
        canvas.fill(22, 22, 26, 26, (196, 168, 104))
        canvas.fill(23, 23, 25, 25, (70, 46, 26))
        canvas.fill(23, 24, 27, 24, (224, 200, 140))
    elif kind == data.CURSE:
        for x, y, dx, dy in ((26, 1, -1, 1), (26, 27, -1, -1), (9, 1, 1, 1), (9, 27, 1, -1)):
            corner(canvas, x, y, dx, dy, 5, IRON, (222, 218, 210))
        for x, y in ((13, 3), (14, 4), (14, 5), (15, 6), (21, 26), (20, 25), (20, 24), (19, 23), (25, 12), (24, 13)):
            canvas.put(x, y, shade(hide, -0.6))
            canvas.put(x + 1, y, shade(hide, 0.2))
        for x, y in ((3, 1), (3, 11), (3, 12), (3, 29), (28, 30), (12, 30), (13, 30)):
            canvas.clear(x, y)
    elif kind == data.UNFORGIVABLE:
        iron_band(canvas, 3, 26, 2)
        iron_band(canvas, 3, 26, 24)
        canvas.fill(24, 11, 29, 16, shade(IRON, -0.1))
        canvas.fill(24, 11, 29, 11, shade(IRON, 0.35))
        canvas.fill(24, 16, 29, 16, shade(IRON, -0.45))
        canvas.fill(26, 13, 27, 14, (20, 18, 22))
    elif kind == data.DEFENSIVE:
        for x in range(9, 27):
            canvas.put(x, 1, shade(IRON, 0.35))
            canvas.put(x, 2, shade(IRON, -0.15))
            canvas.put(x, 26, shade(IRON, 0.05))
            canvas.put(x, 27, shade(IRON, -0.4))
        for y in range(1, 28):
            canvas.put(25, y, shade(IRON, 0.2))
            canvas.put(26, y, shade(IRON, -0.3))
        for x, y in ((10, 2), (17, 2), (24, 2), (10, 26), (17, 26), (24, 26), (25, 9), (25, 19)):
            canvas.put(x, y, (232, 232, 226))
    elif kind == data.HEALING:
        thread = (236, 224, 196)
        for x in range(10, 25, 3):
            canvas.fill(x, 3, x + 1, 3, thread)
            canvas.fill(x, 25, x + 1, 25, thread)

    stamp(canvas, rng, spell, 9 if kind != data.DEFENSIVE else 8, 6 if kind != data.JINX else 5, look["stamp"], hide)
    canvas.outline(shade(hide, -0.72))

    if "ribbon" in look:
        ribbon = look["ribbon"]
        for y in range(27, 32):
            canvas.put(19, y, shade(ribbon, 0.2))
            canvas.put(20, y, shade(ribbon, -0.05))
            canvas.put(21, y, shade(ribbon, -0.45))
        canvas.clear(20, 31)
    return canvas.image()


def liquid_colour(depth):
    stops = [s for s, _ in data.LIQUID]
    return tuple(int(round(np.interp(depth, stops, [c[i] for _, c in data.LIQUID]))) for i in range(3))


def potion(name):
    bottle = data.POTIONS[name]
    rng = rng_for(name)
    canvas = Canvas()
    glass, level = bottle["glass"], bottle["level"]
    bottom = max(glass)
    swirl = grain(rng, SIZE, SIZE, 5)
    for y, half in glass.items():
        left, right = 16 - half, 15 + half
        for x in range(left, right + 1):
            side = (x - left) / max(1, right - left)
            edge = x in (left, right) or y == bottom or (y - 1 in glass and abs(x - 15.5) > glass[y - 1])
            if y > level and not edge:
                depth = (y - level) / (bottom - level) + 0.55 * (side - 0.4) ** 2 + 0.3 * swirl[y, x]
                canvas.put(x, y, liquid_colour(np.clip(depth, 0, 1)))
            elif y == level and not edge:
                canvas.put(x, y, (188, 232, 255))
            elif edge:
                canvas.put(x, y, mix((196, 222, 232), (84, 112, 140), min(1, side * 1.1)))
            else:
                canvas.put(x, y, mix((214, 236, 242), (150, 184, 204), side), 150)
    for y, half in glass.items():
        if y >= 10 and half >= 4 and y < bottom - 1 and y - 1 in glass and glass[y - 1] >= half - 1:
            x = 16 - half + 2
            canvas.put(x, y, (236, 250, 255) if y % 11 else (180, 224, 250))
            if half >= 9 and y < bottom - 6:
                canvas.put(x + 1, y, mix((236, 250, 255), liquid_colour(0.2), 0.55))
    wide = [y for y, half in glass.items() if y > level + 1 and y < bottom - 2 and half >= 4]
    for _ in range(len(wide) // 3):
        y = int(rng.choice(wide))
        x = int(rng.integers(16 - glass[y] + 4, 16 + glass[y] - 2))
        canvas.put(x, y, (170, 220, 255))

    cork = bottle["cork"]
    for y in range(cork["top"], cork["bottom"] + 1):
        half = cork["half"] - (1 if y == cork["top"] else 0)
        for x in range(16 - half, 16 + half):
            side = (x - 16 + half) / (2 * half)
            tone = shade((180, 128, 76), 0.16 - 0.5 * side + (0.18 if y <= cork["top"] + 1 else 0))
            canvas.put(x, y, shade(tone, -0.3) if rng.random() < 0.14 else tone)

    if bottle["twine"]:
        y = bottle["twine"]
        half = glass[y]
        for x in range(16 - half - 1, 16 + half + 1):
            canvas.put(x, y, (192, 156, 100) if x % 2 else (146, 108, 66))
        for dx, dy in ((0, 1), (0, 2), (1, 3), (1, 4)):
            canvas.put(16 + half + dx, y + dy, (170, 132, 84))

    label = bottle["label"]
    if label:
        x0, x1 = 16 - label["half"], 15 + label["half"]
        for y in range(label["top"], label["bottom"] + 1):
            for x in range(x0, x1 + 1):
                side = (x - x0) / (x1 - x0)
                canvas.put(x, y, shade((228, 210, 166), -0.3 * side + 0.1 * swirl[y, x]))
        for x, y in ((x0, label["top"]), (x1, label["bottom"]), (x1, label["top"] + 1)):
            canvas.put(x, y, liquid_colour(0.6))
        drop = ["...##...", "...##...", "..####..", ".######.", "########", "########", ".######."]
        for j, line in enumerate(drop):
            for i, c in enumerate(line):
                if c == "#":
                    canvas.put(12 + i, label["top"] + 2 + j, (36, 62, 140))

    canvas.outline((30, 36, 56))
    return canvas.image()


def handbook():
    """A thick guide that has been carried everywhere: paper slips, a strap and a patched cover."""
    rng = rng_for("wizards_handbook")
    canvas = Canvas()
    hide = (126, 82, 46)

    for x, colour in ((8, (214, 196, 150)), (14, (150, 52, 44)), (23, (214, 196, 150))):
        canvas.fill(x, 2, x + 2, 6, colour)
        canvas.fill(x + 2, 2, x + 2, 6, shade(colour, -0.3))
    for y, colour in ((10, (84, 118, 90)), (19, (214, 196, 150))):
        canvas.fill(27, y, 30, y + 2, colour)
        canvas.fill(27, y + 2, 30, y + 2, shade(colour, -0.3))

    leather(canvas, rng, 3, 8, 28, 30, shade(hide, -0.32))
    pages(canvas, rng, 6, 23, 27, 29, False)
    pages(canvas, rng, 27, 7, 27, 28, True)
    leather(canvas, rng, 1, 5, 5, 29, shade(hide, -0.2))
    leather(canvas, rng, 6, 5, 26, 22, hide)
    for y in (8, 14, 20, 26):
        for x in range(1, 6):
            canvas.put(x, y, shade(hide, 0.36 - 0.09 * abs(x - 2)))
            canvas.put(x, y + 1, shade(hide, -0.55))
    for x in range(6, 27):
        canvas.put(x, 5, shade(hide, 0.28))
        canvas.put(x, 22, shade(hide, -0.36))
    for y in range(5, 23):
        canvas.put(6, y, shade(hide, -0.4))
    for x, y in ((8, 7), (9, 8), (24, 20), (23, 19), (24, 7), (10, 19), (25, 13)):
        canvas.put(x, y, shade(hide, 0.34))

    # a parchment patch pasted on the front, with a plain wand drawn on it
    canvas.fill(8, 9, 17, 18, (224, 206, 162))
    canvas.fill(8, 18, 17, 18, (174, 150, 108))
    canvas.clear(8, 9)
    canvas.put(8, 9, hide)
    for i in range(7):
        canvas.put(10 + i, 16 - i, (58, 36, 22))
        canvas.put(10 + i, 17 - i, (112, 74, 44) if i < 3 else (224, 206, 162))
    for x, y in ((14, 10), (16, 12)):
        canvas.put(x, y, (58, 36, 22))

    strap = (86, 48, 30)
    for y in range(4, 31):
        if 23 <= y <= 29:
            canvas.fill(20, y, 22, y, shade(strap, -0.1))
        else:
            canvas.fill(20, y, 22, y, strap)
        canvas.put(20, y, shade(strap, 0.22))
        canvas.put(22, y, shade(strap, -0.4))
    canvas.fill(19, 13, 23, 18, (192, 170, 112))
    canvas.fill(20, 14, 22, 17, (66, 44, 26))
    canvas.fill(19, 13, 23, 13, (232, 214, 158))
    canvas.fill(19, 18, 23, 18, (128, 104, 64))
    canvas.fill(21, 14, 21, 18, (232, 214, 158))

    canvas.outline((36, 20, 12))
    return canvas.image()


def parchment(name, width, height, border, paper, mottle):
    """Paper whose middle repeats without a seam when the sprite is tiled."""
    rng = rng_for(name)
    period = (width - 2 * border, height - 2 * border)
    wide = (width + period[0], height + period[1])
    layers = [(9, mottle), (4, mottle * 0.6), (1.2, mottle * 0.5)]
    value = sum(amount * grain(rng, wide[0], wide[1], cell, period) for cell, amount in layers)
    shift_x, shift_y = period[0] - border % period[0], period[1] - border % period[1]
    value = value[shift_y:shift_y + height, shift_x:shift_x + width]
    canvas = Canvas(width, height)
    for y in range(height):
        for x in range(width):
            canvas.put(x, y, shade(paper, float(value[y, x])))
    return canvas, rng


def hint_panel():
    """A small slip of parchment with a dark rim, for the window on the screen."""
    size, border = HINT_SIZE, HINT_BORDER
    canvas, rng = parchment("hint_panel", size, size, border, data.PAGE, 0.09)
    for y in range(size):
        for x in range(size):
            depth = min(x, y, size - 1 - x, size - 1 - y)
            paper = tuple(int(v) for v in canvas.pixels[y, x, :3])
            if depth == 0:
                canvas.put(x, y, (58, 32, 16))
            elif depth == 1:
                canvas.put(x, y, (150, 108, 62))
            elif depth < border - 1:
                canvas.put(x, y, mix(paper, (132, 90, 48), (0.34, 0.2, 0.1)[min(2, depth - 2)]))
    for x0 in (0, size - 1):
        for y0 in (0, size - 1):
            canvas.clear(x0, y0)
    return canvas.image()


def panel():
    width = height = 64
    border = 10
    canvas, rng = parchment("panel", width, height, border, data.PARCHMENT, 0.16)
    # nicks torn out of each edge, placed by hand so the repeats are hard to see
    nicks = ((3, 4), (7, 8, 9, 31), (19, 36, 37), (12, 13, 26))
    for y in range(height):
        for x in range(width):
            sides = (y, height - 1 - y, x, width - 1 - x)
            side = int(np.argmin(sides))
            along = x if side < 2 else y
            tear = (along - border) % (width - 2 * border) in nicks[side]
            depth = sides[side]
            if depth < tear:
                canvas.clear(x, y)
                continue
            if depth < 6:
                paper = tuple(int(v) for v in canvas.pixels[y, x, :3])
                canvas.put(x, y, mix(paper, (92, 54, 26), (0.85, 0.55, 0.36, 0.22, 0.12, 0.05)[depth]))
    return canvas.image()


def slot(name):
    look = data.SLOTS[name]
    width, height, border = 48, 30, 6
    canvas, rng = parchment(name, width, height, border, look["paper"], 0.07)
    edge, frame = look["edge"], look["frame"]
    for y in range(height):
        for x in range(width):
            depth = min(x, y, width - 1 - x, height - 1 - y)
            if depth < frame:
                canvas.put(x, y, shade(edge, 0.12 if depth == 1 else 0))
            elif name == "slot_selected" and depth == frame + 1:
                canvas.put(x, y, edge)
            elif depth == frame:
                lit = y == frame or x == frame
                paper = tuple(int(v) for v in canvas.pixels[y, x, :3])
                canvas.put(x, y, shade(paper, 0.3 if lit else -0.16))
    if name == "slot_selected":
        for x0, dx in ((0, 1), (width - 1, -1)):
            for y0, dy in ((0, 1), (height - 1, -1)):
                for i in range(6):
                    for j in range(6 - i):
                        canvas.put(x0 + dx * i, y0 + dy * j, edge)
    for x0 in (0, width - 1):
        for y0 in (0, height - 1):
            canvas.clear(x0, y0)
    return canvas.image()


def open_book():
    """An old leather book lying open: two parchment pages with their edges showing."""
    width, height = BOOK_SIZE
    rng = rng_for("open_book")
    canvas = Canvas(width, height)
    coarse, fine = grain(rng, width, height, 14), grain(rng, width, height, 2.4)
    for y in range(height):
        for x in range(width):
            depth = min(x, y, width - 1 - x, height - 1 - y)
            value = 0.22 * coarse[y, x] + 0.16 * fine[y, x] - (0.3 if depth < 1 else 0) + (0.14 if depth == 1 else 0)
            canvas.put(x, y, shade(data.COVER, float(value)))

    middle = width // 2
    left, right, top, bottom = PAGE_LEFT, width - PAGE_LEFT - 1, PAGE_TOP, height - PAGE_BOTTOM - 1
    for step, tone in ((5, -0.12), (4, 0.0), (3, -0.2), (2, 0.0), (1, -0.24)):
        canvas.fill(left - step, top + step, right + step, bottom + step, shade(data.PAGE, tone - 0.1))

    mottle = grain(rng, width, height, 22)
    speck = grain(rng, width, height, 5)
    for y in range(top, bottom + 1):
        for x in range(left, right + 1):
            gutter = abs(x - middle + 0.5) - 0.5
            edge = min(x - left, right - x, y - top, bottom - y)
            value = float(0.09 * mottle[y, x] + 0.05 * speck[y, x])
            paper = shade(data.PAGE, value)
            if edge < 7:
                paper = mix(paper, (132, 90, 48), (0.55, 0.4, 0.28, 0.2, 0.13, 0.08, 0.04)[edge])
            if gutter < 11:
                paper = mix(paper, (60, 34, 18), 0.66 * (1 - gutter / 11) ** 1.8)
            canvas.put(x, y, paper)

    for x0, dx in ((0, 1), (width - 1, -1)):
        for y0, dy in ((0, 1), (height - 1, -1)):
            corner(canvas, x0, y0, dx, dy, 11, data.BRASS, (250, 232, 170))
            for i in range(3):
                for j in range(3 - i):
                    canvas.clear(x0 + dx * i, y0 + dy * j)
    for y in range(bottom - 2, height):
        canvas.put(middle + 4, y, shade(data.RIBBON, 0.2))
        canvas.put(middle + 5, y, data.RIBBON)
        canvas.put(middle + 6, y, data.RIBBON)
        canvas.put(middle + 7, y, shade(data.RIBBON, -0.4))
    canvas.clear(middle + 5, height - 1)
    canvas.clear(middle + 6, height - 1)
    canvas.clear(middle + 5, height - 2)
    canvas.clear(middle + 6, height - 2)
    return canvas.image()


def bookmark(name):
    """A tab that sticks out of the book's left edge. The open one is paler and carries the ribbon."""
    width, height = TAB_SIZE
    chosen = name == "tab_chosen"
    rng = rng_for(name)
    canvas = Canvas(width, height)
    mottle = grain(rng, width, height, 7)
    for y in range(height):
        for x in range(width):
            inward = max(0, 4 - min(y, height - 1 - y)) if x < 4 else 0
            if x < inward - 1:
                continue
            depth = min(x - max(0, inward - 1), y, height - 1 - y, width - 1 - x)
            paper = shade(data.PAGE, (0.08 if chosen else -0.2) + 0.1 * float(mottle[y, x]))
            if depth == 0:
                paper = (58, 32, 16)
            elif depth == 1:
                paper = shade(paper, -0.25)
            canvas.put(x, y, paper)
    if chosen:
        for y in range(2, height - 2):
            canvas.put(2, y, data.RIBBON)
    return canvas.image()


def scroll_thumb():
    width, height, _ = THUMB
    canvas = Canvas(width, height)
    canvas.fill(0, 0, width - 1, height - 1, (58, 32, 16))
    canvas.fill(1, 1, width - 2, height - 2, data.COVER)
    canvas.fill(1, 1, 1, height - 2, shade(data.COVER, 0.3))
    return canvas.image()


def karma(name):
    icon = data.KARMA[name]
    canvas = Canvas(9, 9)
    for y, line in enumerate(rows(icon["pixels"])):
        for x, c in enumerate(line):
            if c != ".":
                canvas.put(x, y, icon["colour"] if c == "#" else icon["shade"])
    return canvas.image()


def mana(name):
    inside = data.MANA_ROWS[name]
    if name != "bar":
        canvas = Canvas(data.MANA_WIDTH, len(inside))
        for y, ink in enumerate(inside):
            for x in range(data.MANA_WIDTH):
                canvas.put(x, y, ink)
        return canvas.image()
    left, right = 5, 5 + data.MANA_WIDTH + 5
    canvas = Canvas(right + 1, 9)
    for x in range(left + 1, right):
        canvas.put(x, 1, data.MANA_RIM)
        canvas.put(x, 7, data.MANA_RIM)
        for y, ink in enumerate(inside):
            cap = x < left + 3 or x > right - 3
            canvas.put(x, y + 2, data.MANA_CAP[y] if cap else ink)
    for y in range(2, 7):
        canvas.put(left, y, data.MANA_RIM)
        canvas.put(right, y, data.MANA_RIM)
    for y, line in enumerate(rows(data.MANA_DROP)):
        for x, c in enumerate(line):
            if c != ".":
                canvas.put(x, y, data.MANA_INKS[c])
    return canvas.image()


def particle(art):
    lines = rows(art)
    out = Canvas(len(lines), len(lines))
    for y, line in enumerate(lines):
        for x, c in enumerate(line):
            if c != ".":
                r, g, b, alpha = data.PARTICLE_INKS[c]
                out.put(x, y, (r, g, b), alpha)
    return out.image()


def lit(size, strength):
    """A picture of white light whose strength at each point the function gives, from 0 to 1."""
    out = Canvas(size, size)
    for y in range(size):
        for x in range(size):
            alpha = round(min(1.0, strength(x + 0.5 - size / 2, y + 0.5 - size / 2)) * 32) * 255 // 32
            if alpha:
                out.put(x, y, (255, 255, 255), min(255, alpha))
    return out.image()


def glow():
    return lit(data.GLOW_SIZE, lambda dx, dy: max(0.0, 1 - np.hypot(dx, dy) / (data.GLOW_SIZE / 2)) ** 1.5)


def burst(core, start, end):
    def strength(dx, dy):
        out = np.hypot(dx, dy)
        value = max(0.0, 1 - out / core) ** 1.3
        for ray in range(8):
            angle = ray * np.pi / 4
            along = dx * np.cos(angle) + dy * np.sin(angle)
            across = abs(dy * np.cos(angle) - dx * np.sin(angle))
            # the four straight rays are longer than the four between them
            reach = end if ray % 2 == 0 else start + (end - start) * 0.6
            if start <= along < reach and across < 1.2 + 2.4 * (1 - along / reach):
                value = max(value, 1 - (along - start) / (reach - start))
        return value

    return lit(data.BURST_SIZE, strength)
