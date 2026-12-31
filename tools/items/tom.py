"""Tom the barman's 64x64 skin for the villager model, and that model, to check where the skin lands.

The boxes and texture places are those of VillagerModel in Minecraft 1.21.1. Model y points down and his face is at -z.
Each part of MODEL is its place on the texture, the corner and size of the box, the pivot, the turn about x in
radians, how far it is inflated and whether it is mirrored.
"""

import zlib

import numpy as np
from PIL import Image

MODEL = {
    "head": ((0, 0), (-4, -10, -4), (8, 10, 8), (0, 0, 0), 0.0, 0.0, False),
    "hat": ((32, 0), (-4, -10, -4), (8, 10, 8), (0, 0, 0), 0.0, 0.51, False),
    "nose": ((24, 0), (-1, -1, -6), (2, 4, 2), (0, -2, 0), 0.0, 0.0, False),
    "body": ((16, 20), (-4, 0, -3), (8, 12, 6), (0, 0, 0), 0.0, 0.0, False),
    "jacket": ((0, 38), (-4, 0, -3), (8, 20, 6), (0, 0, 0), 0.0, 0.5, False),
    "right arm": ((44, 22), (-8, -2, -2), (4, 8, 4), (0, 3, -1), -0.75, 0.0, False),
    "left arm": ((44, 22), (4, -2, -2), (4, 8, 4), (0, 3, -1), -0.75, 0.0, True),
    "forearms": ((40, 38), (-4, 2, -2), (8, 4, 4), (0, 3, -1), -0.75, 0.0, False),
    "right leg": ((0, 22), (-2, 0, -2), (4, 12, 4), (-2, 12, 0), 0.0, 0.0, False),
    "left leg": ((0, 22), (-2, 0, -2), (4, 12, 4), (2, 12, 0), 0.0, 0.0, True),
}
SCALE = 0.9375

SKIN = (184, 140, 115)
SKIN_DEEP = (132, 92, 76)
CREASE = (146, 104, 86)
HAIR = (170, 166, 158)
SHIRT = (200, 194, 176)
GRIME = (150, 138, 112)
WAISTCOAT = (94, 62, 40)
APRON = (158, 150, 130)
TROUSERS = (66, 54, 44)
BOOTS = (42, 32, 26)


def faces(part):
    """The rectangle of each face on the texture, as left, top, width, height."""
    (u, v), _, (dx, dy, dz) = part[:3]
    return {"top": (u + dz, v, dx, dz), "bottom": (u + dz + dx, v, dx, dz), "right": (u, v + dz, dz, dy),
            "front": (u + dz, v + dz, dx, dy), "left": (u + dz + dx, v + dz, dz, dy),
            "back": (u + 2 * dz + dx, v + dz, dx, dy)}


class Skin:
    def __init__(self, name="tom"):
        self.pixels = np.zeros((64, 64, 4), np.uint8)
        self.rng = np.random.default_rng(zlib.crc32(name.encode()))

    def dot(self, face, x, y, colour, grain=0):
        left, top, width, height = face
        if 0 <= x < width and 0 <= y < height:
            step = int(self.rng.integers(-grain, grain + 1)) if grain else 0
            self.pixels[top + y, left + x] = [*np.clip(np.array(colour) + step, 0, 255), 255]

    def paint(self, face, x0, y0, x1, y1, colour, grain=5):
        for y in range(y0, y1 + 1):
            for x in range(x0, x1 + 1):
                self.dot(face, x, y, colour, grain)

    def cover(self, face, colour, grain=5):
        self.paint(face, 0, 0, face[2] - 1, face[3] - 1, colour, grain)

    def shade(self, face, x0, y0, x1, y1, factor):
        left, top, _, _ = face
        area = self.pixels[top + y0:top + y1 + 1, left + x0:left + x1 + 1, :3]
        area[...] = np.clip(area * factor, 0, 255)


def head(skin):
    face = faces(MODEL["head"])
    for name in face:
        skin.cover(face[name], SKIN)
    top = face["top"]
    skin.paint(top, 2, 2, 5, 5, (196, 154, 130), 3)
    skin.paint(top, 3, 3, 4, 4, (206, 168, 144), 2)
    skin.dot(top, 5, 1, CREASE, 3)

    front = face["front"]
    skin.paint(front, 1, 0, 6, 0, (198, 156, 132), 3)
    skin.paint(front, 1, 2, 6, 2, (162, 120, 98), 3)
    skin.paint(front, 3, 2, 4, 2, (176, 132, 108), 3)
    skin.paint(front, 2, 1, 5, 1, (194, 150, 126), 3)
    for x in (1, 2, 5, 6):
        skin.dot(front, x, 4, HAIR, 8)
    skin.dot(front, 0, 3, HAIR, 8)
    skin.dot(front, 7, 3, HAIR, 8)
    skin.dot(front, 3, 3, CREASE, 3)
    skin.dot(front, 4, 3, CREASE, 3)
    for x, colour in ((1, (214, 204, 190)), (2, (58, 66, 74)), (5, (58, 66, 74)), (6, (214, 204, 190))):
        skin.dot(front, x, 5, colour)
    for x in (1, 2, 5, 6):
        skin.dot(front, x, 6, CREASE, 4)
    for x in (0, 7):
        skin.paint(front, x, 5, x, 6, SKIN_DEEP if x else (150, 108, 90), 4)
    skin.paint(front, 1, 7, 1, 8, SKIN_DEEP, 4)
    skin.paint(front, 6, 7, 6, 8, SKIN_DEEP, 4)
    skin.paint(front, 2, 8, 5, 8, (100, 58, 52), 2)
    skin.dot(front, 1, 9, (112, 72, 60))
    skin.dot(front, 6, 9, (112, 72, 60))
    skin.paint(front, 2, 9, 5, 9, (180, 154, 138), 10)
    skin.dot(front, 1, 8, (172, 128, 108), 3)
    skin.dot(front, 6, 8, (172, 128, 108), 3)
    skin.shade(front, 0, 0, 0, 9, 0.9)
    skin.shade(front, 7, 0, 7, 9, 0.9)

    for name in ("right", "left"):
        side = face[name]
        near = 7 if name == "right" else 0
        step = -1 if name == "right" else 1
        ear = near + step * 4
        for y in range(5, 9):
            for x in range(8):
                if (x - near) * step >= 5 or (y >= 7 and (x - near) * step >= 3):
                    skin.dot(side, x, y, HAIR, 12)
        skin.paint(side, ear, 5, ear, 6, (196, 140, 122), 3)
        skin.dot(side, ear, 7, SKIN_DEEP, 3)
        skin.dot(side, ear + step, 6, SKIN_DEEP, 3)
        skin.paint(side, min(near, near + step), 2, max(near, near + step), 2, CREASE, 4)
        skin.shade(side, 0, 9, 7, 9, 0.85)

    back = face["back"]
    for y in range(5, 9):
        for x in range(8):
            if y in (6, 7) or (y == 5 and x not in (3, 4)) or (y == 8 and x % 2 == 0):
                skin.dot(back, x, y, HAIR, 14)
    skin.shade(back, 0, 9, 7, 9, 0.82)
    skin.shade(face["bottom"], 0, 0, 7, 7, 0.75)


def nose(skin):
    face = faces(MODEL["nose"])
    for name in face:
        skin.cover(face[name], (172, 122, 100), 4)
    skin.paint(face["front"], 0, 2, 1, 3, (172, 108, 92), 4)
    skin.shade(face["right"], 0, 3, 1, 3, 0.85)
    skin.shade(face["left"], 0, 3, 1, 3, 0.85)
    skin.shade(face["bottom"], 0, 0, 1, 1, 0.7)


def body(skin):
    face = faces(MODEL["body"])
    for name in face:
        skin.cover(face[name], SHIRT)
    front = face["front"]
    for y in range(12):
        opening = 1 if y < 7 else 0
        for x in range(8):
            if not 4 - opening <= x <= 3 + opening:
                skin.dot(front, x, y, WAISTCOAT, 6)
    for x, y in ((1, 0), (2, 0), (5, 0), (6, 0)):
        skin.dot(front, x, y, SHIRT, 4)
    skin.dot(front, 2, 1, SHIRT, 4)
    skin.dot(front, 5, 1, SHIRT, 4)
    for y in (7, 9):
        skin.dot(front, 4, y, (52, 36, 26))
    for x, y in ((3, 2), (4, 4), (3, 6)):
        skin.dot(front, x, y, GRIME, 5)
    skin.paint(front, 3, 0, 4, 0, SKIN_DEEP, 3)
    skin.shade(front, 1, 7, 2, 7, 0.75)
    skin.shade(front, 5, 7, 6, 7, 0.75)

    back = face["back"]
    skin.cover(back, WAISTCOAT, 6)
    skin.paint(back, 0, 0, 7, 0, SHIRT)
    skin.shade(back, 2, 1, 5, 3, 1.18)
    skin.shade(back, 0, 5, 7, 5, 0.8)
    skin.paint(back, 2, 8, 5, 8, (70, 46, 30), 3)
    for name in ("right", "left"):
        side = face[name]
        skin.paint(side, 0, 2, 5, 11, WAISTCOAT, 6)
        skin.shade(side, 0, 2, 5, 2, 0.8)
    for name in ("right", "front", "left", "back"):
        width = face[name][2]
        skin.shade(face[name], 0, 11, width - 1, 11, 0.8)
    top = face["top"]
    skin.paint(top, 3, 2, 4, 3, SKIN_DEEP, 3)


def apron(skin):
    """The jacket layer. Only the apron and its ties are drawn, the rest stays clear."""
    face = faces(MODEL["jacket"])
    front = face["front"]
    skin.paint(front, 0, 10, 7, 10, (118, 108, 90), 3)
    skin.paint(front, 1, 11, 6, 18, APRON, 6)
    for x in (2, 5):
        skin.shade(front, x, 12, x, 18, 0.86)
    skin.shade(front, 1, 18, 6, 18, 0.82)
    skin.paint(front, 1, 13, 2, 14, GRIME, 6)
    skin.dot(front, 4, 16, (130, 104, 82), 4)
    skin.dot(front, 5, 15, (130, 104, 82), 4)
    for name in ("right", "left", "back"):
        width = face[name][2]
        skin.paint(face[name], 0, 10, width - 1, 10, (118, 108, 90), 3)
    back = face["back"]
    skin.paint(back, 3, 9, 4, 11, (138, 126, 104), 4)
    skin.paint(back, 3, 12, 3, 14, (118, 108, 90), 3)
    skin.paint(back, 5, 12, 5, 13, (118, 108, 90), 3)


def arms(skin):
    upper = faces(MODEL["right arm"])
    for name in upper:
        skin.cover(upper[name], SHIRT)
    for name in ("right", "front", "left", "back"):
        side = upper[name]
        skin.shade(side, 0, 0, 3, 0, 1.05)
        skin.shade(side, 1, 2, 2, 2, 0.87)
        skin.shade(side, 0, 4, 1, 4, 0.9)
        skin.shade(side, 2, 3, 3, 3, 0.92)
        skin.paint(side, 0, 6, 3, 6, (214, 208, 190), 4)
        skin.paint(side, 0, 7, 3, 7, (164, 154, 132), 4)
    skin.dot(upper["front"], 1, 4, GRIME, 4)
    skin.dot(upper["front"], 2, 1, GRIME, 4)
    skin.shade(upper["bottom"], 0, 0, 3, 3, 0.75)

    middle = faces(MODEL["forearms"])
    for name in middle:
        skin.cover(middle[name], SKIN)
        width, height = middle[name][2], middle[name][3]
        if width == 8:
            skin.paint(middle[name], 0, 0, 0, height - 1, (178, 170, 150), 4)
            skin.paint(middle[name], 7, 0, 7, height - 1, (178, 170, 150), 4)
        else:
            skin.cover(middle[name], SHIRT)
    front = middle["front"]
    skin.shade(front, 3, 0, 4, 3, 1.06)
    for x, y in ((3, 1), (4, 2), (3, 3), (2, 2), (5, 1)):
        skin.dot(front, x, y, CREASE, 4)
    skin.shade(front, 0, 3, 7, 3, 0.82)


def legs(skin):
    face = faces(MODEL["right leg"])
    for name in face:
        skin.cover(face[name], TROUSERS)
    for name in ("right", "front", "left", "back"):
        side = face[name]
        skin.shade(side, 0, 5, 3, 5, 0.85)
        skin.paint(side, 0, 9, 3, 11, BOOTS, 4)
        skin.shade(side, 0, 11, 3, 11, 0.75)
    skin.paint(face["front"], 1, 9, 2, 9, (70, 56, 44), 3)
    skin.cover(face["bottom"], (34, 26, 22), 3)


def draw():
    skin = Skin()
    for part in (head, nose, body, apron, arms, legs):
        part(skin)
    return Image.fromarray(skin.pixels, "RGBA")


def turned(points, matrix):
    """Each point times the matrix. Plain sums, because the BLAS of some macOS numpy builds warns for no reason."""
    return (points[:, None, :] * matrix[None]).sum(axis=2)


def cast(skin, origins, directions, feet, yaw, model=MODEL):
    """Where rays in block coordinates meet Tom: the distance to each hit, or infinity, and its colour."""
    texture = np.asarray(skin.convert("RGBA"), float)
    turn = np.radians(180 - yaw)
    cos, sin = np.cos(turn), np.sin(turn)
    back = np.array([[cos, 0, -sin], [0, 1, 0], [sin, 0, cos]])
    flip = np.array([-16.0, -16.0, 16.0]) / SCALE
    start = turned(origins - feet, back) * flip + (0, 24.016, 0)
    ray = turned(directions, back) * flip
    nearest = np.full(len(origins), np.inf)
    colours = np.zeros((len(origins), 3))
    for part in model.values():
        _, corner, size, pivot, angle, inflate, mirrored = part
        c, s = np.cos(angle), np.sin(angle)
        unturn = np.array([[1, 0, 0], [0, c, s], [0, -s, c]])
        local = turned(start - pivot, unturn)
        heading = turned(ray, unturn)
        heading = np.where(np.abs(heading) < 1e-9, 1e-9, heading)
        low = np.array(corner, float) - inflate
        high = np.array(corner, float) + size + inflate
        a, b = (low - local) / heading, (high - local) / heading
        enter, leave = np.minimum(a, b).max(axis=1), np.maximum(a, b).min(axis=1)
        for distance in (enter, leave):
            hit = np.flatnonzero((leave > enter) & (distance > 0) & (distance < nearest))
            if not len(hit):
                continue
            point = (local[hit] + heading[hit] * distance[hit, None] - low) / (high - low)
            point = np.clip(point, 0, 0.9999)
            if mirrored:
                point[:, 0] = 0.9999 - point[:, 0]
            colour, solid = sample(texture, part, point)
            nearest[hit[solid]] = distance[hit[solid]]
            colours[hit[solid]] = colour[solid]
    return nearest, colours


def sample(texture, part, point):
    """The texel and face shade for points on the surface of a box, given from 0 to 1 along each side."""
    x, y, z = point.T
    edge = np.stack([x, 1 - x, y, 1 - y, z, 1 - z], axis=1).argmin(axis=1)
    out = np.zeros((len(point), 4))
    shade = np.ones(len(point))
    face = faces(part)
    for number, (name, u, v, light) in enumerate((
            ("right", 1 - z, y, 0.65), ("left", z, y, 0.65), ("top", x, 1 - z, 1.0), ("bottom", x, 1 - z, 0.55),
            ("front", x, y, 0.92), ("back", 1 - x, y, 0.72))):
        chosen = edge == number
        left, top, width, height = face[name]
        column = left + (u[chosen] * width).astype(int).clip(0, width - 1)
        row = top + (v[chosen] * height).astype(int).clip(0, height - 1)
        out[chosen] = texture[row, column]
        shade[chosen] = light
    return out[:, :3] * shade[:, None], out[:, 3] > 127


def view(skin, yaw, height=640, width=360):
    """Tom from the south, turned to this yaw. Yaw 0 shows his face."""
    x, y = np.meshgrid((np.arange(width) + 0.5) / width - 0.5, 0.5 - (np.arange(height) + 0.5) / height)
    span = 2.2
    origins = np.stack([x.ravel() * span * width / height, y.ravel() * span + 1.45, np.full(x.size, 4.0)], axis=1)
    directions = np.tile(np.array([0.0, -0.12, -1.0]), (x.size, 1))
    distance, colours = cast(skin, origins, directions, np.zeros(3), yaw)
    out = np.where(np.isfinite(distance)[:, None], colours, (150, 170, 190))
    return Image.fromarray(out.reshape(height, width, 3).astype(np.uint8), "RGB")


def sheet(skin):
    """The skin and the model from the front, a quarter turn, the side and the back."""
    views = [view(skin, yaw) for yaw in (0, -35, -90, 180)]
    out = Image.new("RGB", (512 + sum(v.width for v in views), 640), (40, 40, 44))
    flat = skin.resize((512, 512), Image.Resampling.NEAREST)
    out.paste(flat, (0, 64), flat)
    x = 512
    for picture in views:
        out.paste(picture, (x, 0))
        x += picture.width
    return out
