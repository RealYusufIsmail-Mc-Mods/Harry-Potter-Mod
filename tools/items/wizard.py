"""The looks of the witches and wizards: a 128x64 skin for each, on the model in client/model/WizardModel.java.

Every look uses the same model. What a look does not have, a hat, a hood, a beard or long hair, is left clear.
Each part of MODEL is its place on the texture, the corner and size of the box, the pivot, the turn about x in
radians, how far it is inflated and whether it is mirrored.
"""

import zlib

import numpy as np
from PIL import Image

import tom

WIDTH, HEIGHT = 128, 64


def box(uv, corner, size, pivot=(0, 0, 0), turn=0.0, inflate=0.0, mirrored=False):
    return uv, corner, size, pivot, turn, inflate, mirrored


MODEL = {
    "head": box((0, 0), (-4, -8, -4), (8, 8, 8)),
    "nose": box((0, 16), (-1, -4, -5), (2, 2, 1)),
    "brim": box((32, 0), (-6, -8.25, -6), (12, 1, 12)),
    "crown": box((80, 0), (-4, -12, -4), (8, 4, 8)),
    "peak": box((8, 16), (-3, -15, -3), (6, 3, 6)),
    "tip": box((32, 16), (-2, -18, -2), (4, 3, 4)),
    "point": box((48, 16), (-1, -21, -1), (2, 3, 2)),
    "bent_tip": box((56, 16), (-2, -3, -2), (4, 3, 4), (0, -14.5, 0.25), -0.5),
    "bent_point": box((0, 25), (-1, -4, -1), (2, 4, 2), (0, -16.75, 1.5), -1.7),
    "hood": box((80, 12), (-4, -8, -4), (8, 8, 8), inflate=0.6),
    "cowl": box((112, 12), (-2, -7, 4), (4, 5, 2)),
    "hair": box((8, 25), (-4.5, -6, 3), (9, 9, 2)),
    "bun": box((32, 23), (-2, -7, 4), (4, 4, 3)),
    "beard": box((48, 23), (-3, -2, -5), (6, 8, 1)),
    "body": box((0, 36), (-4, 0, -2), (8, 12, 4)),
    "waist": box((24, 36), (-4.5, 9, -3), (9, 5, 6)),
    "skirt": box((54, 36), (-5, 14, -4), (10, 5, 8)),
    "hem": box((80, 49), (-6, 19, -5), (12, 5, 10)),
    "right_arm": box((24, 48), (-3, -2, -2), (4, 12, 4), (-5, 2, 0)),
    "right_cuff": box((40, 49), (-3.5, 5, -2.5), (5, 4, 5), (-5, 2, 0)),
    "left_arm": box((24, 48), (-1, -2, -2), (4, 12, 4), (5, 2, 0), mirrored=True),
    "left_cuff": box((40, 49), (-1.5, 5, -2.5), (5, 4, 5), (5, 2, 0), mirrored=True),
    "right_leg": box((60, 50), (-1.5, 10, -2.5), (3, 2, 4), (-2, 12, 0)),
    "left_leg": box((60, 50), (-1.5, 10, -2.5), (3, 2, 4), (2, 12, 0), mirrored=True),
}

STRAIGHT = ("brim", "crown", "peak", "tip", "point")
BENT = ("brim", "crown", "peak", "bent_tip", "bent_point")


def look(skin, hair, robe, trim, hat=None, hood=False, beard=None, locks="short", spectacles=False, old=False):
    return dict(skin=skin, hair=hair, robe=robe, trim=trim, hat=hat, hood=hood, beard=beard, locks=locks,
                spectacles=spectacles, old=old)


PALE, FAIR, TAN, OLIVE, BROWN, DARK = ((224, 184, 158), (206, 160, 128), (184, 134, 96), (166, 124, 82),
                                       (132, 90, 62), (90, 60, 44))
BLACK, CHESTNUT, AUBURN, GINGER, IRON, WHITE = ((34, 28, 26), (84, 52, 30), (130, 58, 30), (176, 92, 34),
                                                (142, 138, 132), (216, 212, 204))

LOOKS = [
    look(PALE, IRON, (62, 78, 112), (170, 140, 84), hat="straight", spectacles=True, old=True),
    look(BROWN, BLACK, (26, 92, 94), (196, 170, 108), hat="bent", locks="bun"),
    look(TAN, BLACK, (82, 74, 88), (150, 60, 66), hood=True, beard="short"),
    look(FAIR, AUBURN, (40, 88, 52), (180, 150, 80), hat="bent", locks="long"),
    look(BROWN, WHITE, (142, 70, 40), (206, 178, 120), hat="bent", beard="long", locks="long", old=True),
    look(TAN, CHESTNUT, (178, 128, 44), (90, 44, 30), hat="straight", spectacles=True),
    look(OLIVE, IRON, (92, 104, 48), (188, 168, 118), hat="straight", locks="bun", old=True),
    look(PALE, GINGER, (104, 72, 44), (200, 170, 110), hood=True, beard="short"),
    look(DARK, BLACK, (120, 36, 46), (214, 176, 96), hat="straight", locks="long"),
    look(OLIVE, IRON, (38, 52, 44), (128, 156, 82), hat="bent", beard="short", old=True),
    look(FAIR, CHESTNUT, (226, 214, 190), (204, 92, 128), hat="straight"),
    look(PALE, CHESTNUT, (148, 98, 134), (232, 206, 224), hat="straight", locks="bun", old=True),
]


class Skin(tom.Skin):
    def __init__(self, number):
        self.pixels = np.zeros((HEIGHT, WIDTH, 4), np.uint8)
        self.rng = np.random.default_rng(zlib.crc32(f"wizard {number}".encode()))


def dim(colour, factor):
    return tuple(int(min(255, value * factor)) for value in colour)


def whole(skin, part, colour, grain=5):
    faces = tom.faces(MODEL[part])
    for face in faces.values():
        skin.cover(face, colour, grain)
    return faces


def around(skin, faces, y0, y1, colour, grain=4):
    for name in ("right", "front", "left", "back"):
        skin.paint(faces[name], 0, y0, faces[name][2] - 1, y1, colour, grain)


def head(skin, who):
    face = whole(skin, "head", who["skin"], 3)
    front, hair = face["front"], who["hair"]
    skin.cover(face["top"], hair, 10)
    skin.paint(face["back"], 0, 0, 7, 5, hair, 10)
    for name, back in (("right", 0), ("left", 7)):
        skin.paint(face[name], 0, 0, 7, 1, hair, 10)
        skin.paint(face[name], min(back, abs(back - 3)), 2, max(back, abs(back - 3)), 5, hair, 10)
        skin.paint(face[name], 4, 3, 4, 4, dim(who["skin"], 0.85))
    skin.paint(front, 0, 0, 7, 0, hair, 10)
    skin.dot(front, 0, 1, hair, 10)
    skin.dot(front, 7, 1, hair, 10)
    for x in (1, 2, 5, 6):
        skin.dot(front, x, 2, dim(hair, 0.8), 6)
    for x, colour in ((1, (228, 224, 214)), (2, (50, 56, 66)), (5, (50, 56, 66)), (6, (228, 224, 214))):
        skin.dot(front, x, 3, colour)
    skin.paint(front, 3, 6, 4, 6, dim(who["skin"], 0.62), 2)
    skin.paint(front, 1, 7, 6, 7, dim(who["skin"], 0.9), 3)
    if who["old"]:
        for x, y in ((1, 4), (6, 4), (3, 1), (4, 1), (2, 5), (5, 5)):
            skin.dot(front, x, y, dim(who["skin"], 0.78), 3)
    if who["spectacles"]:
        rim = (58, 46, 30)
        for x, y in ((1, 4), (2, 4), (5, 4), (6, 4), (0, 3), (3, 3), (4, 3), (7, 3)):
            skin.dot(front, x, y, rim)
        for name, near in (("right", 7), ("left", 0)):
            for step in range(4):
                skin.dot(face[name], abs(near - step), 3, rim)
    nose = whole(skin, "nose", dim(who["skin"], 0.9), 3)
    skin.shade(nose["bottom"], 0, 0, 1, 0, 0.75)


def hat(skin, who):
    if who["hat"] is None:
        return
    cloth = dim(who["robe"], 0.82)
    for part in STRAIGHT if who["hat"] == "straight" else BENT:
        faces = whole(skin, part, cloth, 6)
        if part == "brim":
            skin.shade(faces["bottom"], 0, 0, 11, 11, 0.7)
        if part == "crown":
            around(skin, faces, 2, 3, who["trim"])
            skin.dot(faces["front"], 3, 2, (222, 190, 90))
            skin.dot(faces["front"], 4, 2, (222, 190, 90))


def hood(skin, who):
    if not who["hood"]:
        return
    cloth = dim(who["robe"], 0.9)
    face = whole(skin, "hood", cloth, 6)
    front = face["front"]
    left, top, width, height = front
    skin.pixels[top + 1:top + height, left + 1:left + width - 1] = 0
    edge = dim(cloth, 0.72)
    skin.paint(front, 0, 0, 7, 1, cloth, 6)
    skin.paint(front, 1, 1, 6, 1, edge, 4)
    for x in (0, 7):
        skin.paint(front, x, 1, x, 7, edge, 4)
    bottom = face["bottom"]
    skin.pixels[bottom[1]:bottom[1] + bottom[3], bottom[0]:bottom[0] + bottom[2]] = 0
    cowl = whole(skin, "cowl", cloth, 6)
    skin.shade(cowl["back"], 0, 4, 3, 4, 0.8)


def hair(skin, who):
    if who["hood"] or who["locks"] == "short":
        return
    faces = whole(skin, "hair" if who["locks"] == "long" else "bun", who["hair"], 14)
    if who["locks"] == "long":
        for x in (1, 4, 7):
            skin.shade(faces["back"], x, 1, x, 8, 0.82)
    else:
        skin.shade(faces["back"], 1, 1, 2, 2, 0.8)


def beard(skin, who):
    if who["beard"] is None:
        return
    face = tom.faces(MODEL["beard"])
    colour = who["hair"]
    rows = [(0, 1), (0, 5), (0, 5), (0, 5), (1, 4), (1, 4), (1, 4), (2, 3)]
    for y, (x0, x1) in enumerate(rows[:8 if who["beard"] == "long" else 3]):
        skin.paint(face["front"], x0, y, x1, y, colour, 16)
        skin.paint(face["back"], 5 - x1, y, 5 - x0, y, dim(colour, 0.8), 8)
        if x0 == 0:
            skin.dot(face["right"], 0, y, colour, 14)
            skin.dot(face["left"], 0, y, colour, 14)
    skin.paint(face["front"], 4, 0, 5, 0, colour, 16)
    skin.paint(face["front"], 2, 0, 3, 0, dim(who["skin"], 0.62), 2)
    skin.paint(face["top"], 0, 0, 5, 0, colour, 10)


def robe(skin, who):
    cloth, trim = who["robe"], who["trim"]
    body = whole(skin, "body", cloth)
    front = body["front"]
    skin.paint(front, 2, 0, 5, 0, dim(who["skin"], 0.85), 3)
    skin.paint(front, 3, 1, 4, 1, dim(who["skin"], 0.85), 3)
    for x, y in ((1, 0), (2, 1), (3, 2), (4, 2), (5, 1), (6, 0)):
        skin.dot(front, x, y, trim, 4)
    skin.paint(front, 4, 3, 4, 8, dim(cloth, 0.7), 3)
    for y in (4, 6):
        skin.dot(front, 3, y, trim, 4)
    around(skin, body, 9, 9, dim(trim, 0.7))
    for part in ("waist", "skirt", "hem"):
        faces = whole(skin, part, cloth)
        width = faces["front"][2]
        middle = width // 2
        skin.paint(faces["front"], middle, 0, middle, faces["front"][3] - 1, dim(cloth, 0.68), 3)
        for name in ("right", "front", "left", "back"):
            side = faces[name]
            for x in range(1, side[2] - 1, 3):
                if name != "front" or abs(x - middle) > 1:
                    skin.shade(side, x, 1, x, side[3] - 1, 0.86)
        if part == "hem":
            around(skin, faces, 3, 3, trim)
            around(skin, faces, 4, 4, dim(cloth, 0.72))
            skin.shade(faces["bottom"], 0, 0, 11, 9, 0.6)
    arm = whole(skin, "right_arm", cloth)
    skin.paint(arm["bottom"], 0, 0, 3, 3, who["skin"], 3)
    around(skin, arm, 10, 11, who["skin"], 3)
    cuff = whole(skin, "right_cuff", cloth)
    around(skin, cuff, 3, 3, trim)
    skin.shade(cuff["bottom"], 0, 0, 4, 4, 0.55)
    boots = whole(skin, "right_leg", (44, 34, 28), 3)
    skin.shade(boots["front"], 0, 1, 2, 1, 0.75)


def draw(number):
    skin, who = Skin(number), LOOKS[number]
    for part in (head, hat, hood, hair, beard, robe):
        part(skin, who)
    return Image.fromarray(skin.pixels, "RGBA")


def view(skin, yaw, height=400, width=200):
    """A witch or wizard from the south, turned to this yaw. Yaw 0 shows the face."""
    x, y = np.meshgrid((np.arange(width) + 0.5) / width - 0.5, 0.5 - (np.arange(height) + 0.5) / height)
    span = 3.0
    origins = np.stack([x.ravel() * span * width / height, y.ravel() * span + 1.83, np.full(x.size, 4.0)], axis=1)
    directions = np.tile(np.array([0.0, -0.12, -1.0]), (x.size, 1))
    distance, colours = tom.cast(skin, origins, directions, np.zeros(3), yaw, MODEL)
    out = np.where(np.isfinite(distance)[:, None], colours, (150, 170, 190))
    return Image.fromarray(out.reshape(height, width, 3).astype(np.uint8), "RGB")


def sheet(columns=6):
    """Every look from the front and from the side."""
    pairs = []
    for number in range(len(LOOKS)):
        skin = draw(number)
        pair = Image.new("RGB", (408, 400), (40, 40, 44))
        for i, yaw in enumerate((0, -90)):
            pair.paste(view(skin, yaw), (i * 200, 0))
        pairs.append(pair)
    rows = (len(pairs) + columns // 2 - 1) // (columns // 2)
    out = Image.new("RGB", (408 * columns // 2, 408 * rows), (40, 40, 44))
    for i, pair in enumerate(pairs):
        out.paste(pair, (408 * (i % (columns // 2)), 408 * (i // (columns // 2))))
    return out
