"""Pictures of Diagon Alley, cast through the blocks with the textures of the vanilla client jar.

The names on the boards and the signs are only drawn here. The templates hold plain planks and empty signs.
"""

import sys
from pathlib import Path

import numpy as np
from PIL import Image, ImageDraw, ImageFont

import alley
import blocks
import preview

SIZE = (960, 540)
REACH = 14
GLOWING = ("flame", "lantern_glow", "soul_lantern_glow", "end_rod_glow", "ochre_froglight_side",
           "ochre_froglight_top", "sea_lantern", "jack_o_lantern")


def big_lettering(text, back, ink, width, height):
    """A name several blocks high, in rows of textures from the top left."""
    small = Image.new("1", (int(ImageFont.load_default(20).getlength(text)) + len(text), 24))
    draw = ImageDraw.Draw(small)
    x = 0
    for letter in text:
        draw.text((x, 2), letter, fill=1, font=ImageFont.load_default(20))
        draw.text((x + 1, 2), letter, fill=1, font=ImageFont.load_default(20))
        x += draw.textlength(letter, font=ImageFont.load_default(20)) + 1
    letters = small.crop(small.getbbox()).resize((64 * width - 24, 64 * height - 40), Image.Resampling.NEAREST)
    image = Image.new("RGBA", (64 * width, 64 * height), (*back, 255))
    image.paste((*ink, 255), (12, 20), letters)
    whole = np.asarray(image, float)
    return [whole[64 * j:64 * j + 64, 64 * i:64 * i + 64] for j in range(height) for i in range(width)]


def lettering(text, back, ink, width):
    """A name board, one texture for each block of it."""
    image = Image.new("RGBA", (16 * width, 16), (*back, 255))
    draw = ImageDraw.Draw(image)
    edge = tuple(int(c * 0.6) for c in back)
    draw.rectangle((0, 0, 16 * width - 1, 15), outline=(*edge, 255))
    for y in (1, 14):
        draw.line((2, y, 16 * width - 3, y), fill=(*ink, 255))
    draw.fontmode = "1"
    size = 12
    while ImageFont.load_default(size).getlength(text) > 16 * width - 8:
        size -= 1
    draw.text((8 * width, 8), text, fill=(*ink, 255), font=ImageFont.load_default(size), anchor="mm")
    whole = np.asarray(image.resize((64 * width, 64), Image.Resampling.NEAREST), float)
    return [whole[:, 64 * i:64 * i + 64] for i in range(width)]


def hanging(text, back, ink):
    image = Image.new("RGBA", (64, 64), (*back, 255))
    draw = ImageDraw.Draw(image)
    draw.rectangle((1, 25, 62, 62), outline=(*ink, 255))
    words = text.split(" ")
    lines = [" ".join(words[:-1]), words[-1]] if len(words) > 1 else words
    for i, line in enumerate(lines):
        size = 17
        while ImageFont.load_default(size).getlength(line) > 56:
            size -= 1
        draw.text((32, 44 + (i - (len(lines) - 1) / 2) * 17), line, fill=(*ink, 255),
                  font=ImageFont.load_default(size), anchor="mm")
    return np.asarray(image, float)


def flood(start, blocked, steps=15):
    """Light that loses one with each block, over an array."""
    level = start
    for _ in range(steps - 1):
        spread = level.copy()
        for axis in range(3):
            low = [slice(None)] * 3
            high = [slice(None)] * 3
            low[axis], high[axis] = slice(None, -1), slice(1, None)
            low, high = tuple(low), tuple(high)
            np.maximum(spread[low], level[high] - 1, out=spread[low])
            np.maximum(spread[high], level[low] - 1, out=spread[high])
        spread[blocked] = start[blocked]
        level = spread
    return level


class Scene:
    def __init__(self, town):
        solid = [pos for pos, block in town.blocks.items() if block.name != "air"]
        self.low = np.array(solid).min(0) - (REACH, 0, REACH)
        high = np.array(solid).max(0) + (REACH, 3, REACH)
        self.shape = shape = tuple(int(v) for v in high - self.low + 1)
        self.textures = preview.Textures()
        states = np.zeros(shape, np.int16)
        table, numbers = [[]], {}
        opaque, part = np.zeros(shape, bool), np.zeros(shape, bool)
        glow = np.zeros(shape, np.int8)

        def number(key, parts):
            if key not in numbers:
                numbers[key] = len(table)
                table.append(parts())
            return numbers[key]

        ground = blocks.state("cobblestone")
        outside = number(ground, lambda: preview.parts(ground))
        states[:, 0, :] = outside
        opaque[:, 0, :] = True
        for pos, block in town.blocks.items():
            i = tuple(int(a - b) for a, b in zip(pos, self.low))
            if block.name == "air":
                states[i] = 0
                opaque[i] = False
                continue
            states[i] = number(block, lambda: self.drawn(block))
            opaque[i] = blocks.opaque(block)
            part[i] = opaque[i] and block.name not in blocks.FULL
            glow[i] = blocks.light(block)

        for text, (back, ink), cells, facing, sign in town.boards:
            face = preview.FACES.index(facing)
            rows = len({cell[1] for cell in cells})
            images = (big_lettering(text, back, ink, len(cells) // rows, rows) if rows > 1
                      else lettering(text, back, ink, len(cells)))
            for tile, image in enumerate(images):
                name = f"board_{text}_{tile}"
                self.add(name, image)
                i = tuple(int(a - b) for a, b in zip(cells[tile], self.low))
                under = town.blocks[tuple(cells[tile])].name
                faces = [preview.TEXTURES.get(under, (preview.material(under),))[0]] * 6
                faces[face] = name
                states[i] = number(name, lambda: [((0, 0, 0, 16, 16, 16), tuple(faces))])
                opaque[i] = True
            if sign:
                name = f"sign_{text}"
                self.add(name, hanging(text, back, ink))
                i = tuple(int(a - b) for a, b in zip(sign, self.low))
                board = preview.sides(name, "dark_oak_planks")
                states[i] = number(name, lambda: [((0, 0, 7, 16, 10, 9), board),
                                                  ((3, 10, 7, 4, 16, 9), preview.sides("chain")),
                                                  ((12, 10, 7, 13, 16, 9), preview.sides("chain"))])

        lamp = flood(glow.copy(), opaque & (glow == 0))
        covered = np.flip(np.maximum.accumulate(np.flip(opaque, 1), 1), 1)
        above = np.zeros_like(covered)
        above[:, :-1] = covered[:, 1:]
        sky = flood(np.where(~above & ~opaque, 15, 0).astype(np.int8), opaque)
        for level in (sky, lamp):
            spread = flood(level.copy() + 1, np.zeros(shape, bool), 2) - 1
            level[part] = np.maximum(spread[part], 0)
        near = np.zeros(shape, np.int8)
        for axis in range(3):
            for step in (1, -1):
                near += np.roll(opaque, step, axis)
        self.states, self.sky, self.lamp = states, sky / 15, lamp / 15
        self.corner = 1 - near * 0.05

        most = max(len(entry) for entry in table)
        self.box = np.zeros((len(table), most, 6))
        self.box[:, :, 3:] = -1
        self.face = np.zeros((len(table), most, 6), int)
        for i, entry in enumerate(table):
            for k, (bounds, textures) in enumerate(entry):
                self.box[i, k] = np.array(bounds) / 16
                self.face[i, k] = [self.textures.number(name) for name in textures]
        self.textures.number("flame")
        self.atlas = np.stack(self.textures.images).astype(np.float32)

    def add(self, name, image):
        self.textures.names[name] = len(self.textures.images)
        self.textures.images.append(image)

    def drawn(self, block):
        if block.name.endswith("_hanging_sign"):
            return []
        return preview.parts(block)

    def render(self, eye, rays):
        outside = 0.93 * (0.34 + 0.66 * self.sky ** 1.5)
        brightness = np.clip(np.maximum(outside, 0.25 + 0.85 * self.lamp ** 1.4) * self.corner, 0, 1.12)
        warmth = np.maximum(0, self.lamp - 0.45) * (1.3 - self.sky * 0.6)
        out = np.zeros((len(eye), 3))
        for at in range(0, len(eye), 65536):
            out[at:at + 65536] = self.cast(eye[at:at + 65536], rays[at:at + 65536], brightness, warmth)
        return out

    def cast(self, eye, rays, brightness, warmth):
        count, shape = len(eye), np.array(self.shape)
        direction = rays / np.linalg.norm(rays, axis=1, keepdims=True)
        direction = np.where(np.abs(direction) < 1e-9, 1e-9, direction)
        start = eye - self.low
        a, b = (0 - start) / direction, (shape - start) / direction
        near, far = np.maximum(np.minimum(a, b).max(axis=1), 0), np.maximum(a, b).min(axis=1)
        cell = np.clip(np.floor(start + direction * (near + 1e-6)[:, None]).astype(int), 0, shape - 1)
        step, delta = np.sign(direction).astype(int), np.abs(1 / direction)
        upcoming = (cell + (step > 0) - start) / direction
        stride = np.array((shape[1] * shape[2], shape[2], 1))
        flat_states, flat = self.states.ravel(), cell @ stride
        colour, through, depth = np.zeros((count, 3)), np.ones(count), np.full(count, np.inf)
        live = np.flatnonzero(far > near)
        while len(live):
            full = live[flat_states[flat[live]] > 0]
            if len(full):
                self.hit(full, cell[full], start, direction, brightness, warmth, colour, through, depth)
                live = live[through[live] > 0.02]
            axis = upcoming[live].argmin(axis=1)
            moved = step[live, axis]
            cell[live, axis] += moved
            flat[live] += moved * stride[axis]
            upcoming[live, axis] += delta[live, axis]
            live = live[(cell[live, axis] >= 0) & (cell[live, axis] < shape[axis])]
        height = np.clip(direction[:, 1] * 1.6 + 0.1, 0, 1)[:, None]
        background = np.array((214, 226, 238)) * (1 - height) + np.array((104, 154, 222)) * height
        fog = np.where(np.isfinite(depth), np.clip((depth - 50) / 200, 0, 0.3), 0)[:, None]
        colour = colour * (1 - fog) + background * fog * (1 - through[:, None])
        return np.clip(colour + background * through[:, None], 0, 255)

    def hit(self, rays, cells, start, direction, brightness, warmth, colour, through, depth):
        number = self.states[cells[:, 0], cells[:, 1], cells[:, 2]]
        box = self.box[number]
        low = cells[:, None, :] + box[:, :, :3]
        high = cells[:, None, :] + box[:, :, 3:]
        way = direction[rays][:, None, :]
        a = (low - start[rays][:, None, :]) / way
        b = (high - start[rays][:, None, :]) / way
        each_near = np.minimum(a, b)
        enter = each_near.max(axis=2)
        leave = np.maximum(a, b).min(axis=2)
        axis = each_near.argmax(axis=2)
        enter = np.where((leave > enter) & (enter > 0) & (box[:, :, 3] > 0), enter, np.inf)
        order = enter.argsort(axis=1)
        row = np.arange(len(rays))
        for k in range(order.shape[1]):
            which = order[:, k]
            distance = enter[row, which]
            chosen = np.flatnonzero(np.isfinite(distance) & (through[rays] > 0.02))
            if not len(chosen):
                break
            ray, part, t = rays[chosen], which[chosen], distance[chosen]
            point = start[ray] + direction[ray] * t[:, None]
            local = np.clip(point - cells[chosen], 0, 0.999)
            side = axis[chosen, part]
            normal = -np.sign(direction[ray, side])
            face = side * 2 + (normal > 0)
            x, y, z = local.T
            u = np.choose(face, (z, 1 - z, x, x, 1 - x, x))
            v = np.choose(face, (1 - y, 1 - y, z, z, 1 - y, 1 - y))
            texture = self.face[number[chosen], part, face]
            texel = self.atlas[texture, (v * 63.999).astype(int), (u * 63.999).astype(int)]
            alpha = texel[:, 3] / 255
            alpha = np.where(alpha < 0.1, 0, alpha)
            lit = point.copy()
            lit[np.arange(len(ray)), side] += normal * 0.02
            lit = tuple(np.clip(np.floor(lit).astype(int), 0, np.array(self.shape) - 1).T)
            glowing = np.isin(texture, [self.textures.names.get(n, -1) for n in GLOWING])
            tint = 1 + warmth[lit][:, None] * np.array((0.14, 0.02, -0.18))
            shade = np.where(glowing[:, None], 1.05,
                             (preview.FACE_SHADE[face] * brightness[lit])[:, None] * tint)
            colour[ray] += (through[ray] * alpha)[:, None] * texel[:, :3] * shade
            through[ray] *= 1 - alpha
            solid = alpha > 0.95
            depth[ray[solid]] = np.minimum(depth[ray[solid]], t[solid])


def inside(town, name, fov=92):
    """From just behind the door, looking across the shop."""
    info = next(shop for shop in town.shops if shop["name"] == name)
    s = next(shop for shop in alley.SHOPS if shop["name"] == name)
    door, counter = info["door"], info["counter"]["cell"]
    west = s["side"] == "west"
    far_end = s["z"] + s["width"] - 1
    south = door[2] - s["z"] < s["width"] / 2
    eye_z = (door[2] + s["z"] + s["width"] / 2 + 0.5) / 2
    eye = (door[0] + (-0.3 if west else 1.3), 66.62, eye_z)
    target = (counter[0] + 0.5, 66.1, (s["z"] + far_end) / 2 + (1.5 if south else -0.5))
    return eye, target, fov


def views(town):
    door = {shop["name"]: shop["door"] for shop in town.shops}
    olli = door["Ollivanders"]
    out = {
        "from-the-arch": ((0.5, 66.62, -23.4), (0.3, 69.3, 10), 74),
        "half-way": ((3.6, 66.62, 9), (0.4, 69.6, 40), 76),
        "square": ((3.5, 66.62, 27.5), (-4.5, 67.8, 45), 86),
        "gringotts": ((-1.5, 66.62, 73), (0.5, 76, 100), 80),
        "gringotts-from-square": ((5.5, 66.62, 40.5), (0.0, 74, 93), 48),
        "ollivanders": ((olli[0] + 9.5, 66.62, olli[2] - 9), (olli[0], 69.6, olli[2] - 1.5), 68),
        "above": ((-40, 118, -20), (2, 62, 48), 58),
    }
    for name, slug in (("Ollivanders", "ollivanders"), ("Flourish & Blotts", "flourish"), ("Eeylops Owls", "eeylops"),
                       ("Potage's Cauldrons", "potages"), ("Madam Malkin's", "malkins"),
                       ("Fortescue's Ices", "fortescues"), ("Magical Menagerie", "menagerie"),
                       ("Apothecary", "apothecary")):
        out[f"inside-{slug}"] = inside(town, name)
    stairs = next(shop for shop in town.shops if shop["name"] == "Flourish & Blotts")["upstairs"]
    low, high = stairs["min"], stairs["max"]
    out["upstairs"] = ((high[0] - 0.2, 71.62, high[2] - 0.2), (low[0] + 2, 70.4, low[2] + 2), 92)
    return out


def pictures(folder, only=None):
    folder = Path(folder)
    folder.mkdir(parents=True, exist_ok=True)
    town = alley.build()
    scene = Scene(town)
    width, height = SIZE
    for name, (eye, target, fov) in views(town).items():
        if only and name not in only:
            continue
        eyes, rays, _ = preview.perspective(eye, target, fov, width, height)
        image = scene.render(eyes, rays).reshape(height, width, 3).astype(np.uint8)
        Image.fromarray(image).save(folder / f"{name}.png")


if __name__ == "__main__":
    pictures(sys.argv[1], sys.argv[2:] or None)
