"""The wandmaker's clothes, drawn over a villager or zombie villager: silver hair, a long green coat, a waistcoat with
wands in the pocket and a tape measure round the neck. Clear pixels show the villager underneath.
"""

from PIL import Image

from tom import MODEL, Skin, faces

HAIR = (198, 198, 202)
COAT = (46, 66, 58)
CUFF = (86, 104, 92)
WAISTCOAT = (104, 66, 70)
CRAVAT = (226, 218, 198)
BRASS = (204, 164, 84)
TAPE = (222, 226, 230)
MARKS = (120, 126, 134)
WANDS = ((150, 104, 62), (92, 62, 44), (190, 160, 116))
LINING = (34, 46, 42)
TROUSERS = (58, 54, 60)
SHOES = (38, 32, 32)
ZOMBIE_ARM = ((44, 22), (0, 0, 0), (4, 12, 4))
# how far down the hair reaches in each column of the back, and of a side counted from the back
BACK_HAIR = (8, 9, 8, 9, 9, 8, 9, 8)
SIDE_HAIR = (9, 8, 8, 7, 5, 4, 2, 1)


def hair(skin):
    face = faces(MODEL["hat"])
    skin.cover(face["top"], HAIR, 10)
    for x in (2, 5):
        skin.shade(face["top"], x, 1, x, 6, 0.9)
    for x, reach in enumerate(BACK_HAIR):
        skin.paint(face["back"], x, 0, x, reach, HAIR, 12)
    for x in (1, 4, 6):
        skin.shade(face["back"], x, 2, x, 8, 0.86)
    for name in ("right", "left"):
        for step, reach in enumerate(SIDE_HAIR):
            x = step if name == "right" else 7 - step
            skin.paint(face[name], x, 0, x, reach, HAIR, 12)
        skin.shade(face[name], 2 if name == "right" else 5, 2, 2 if name == "right" else 5, 7, 0.86)
    skin.paint(face["front"], 0, 0, 7, 0, HAIR, 10)
    for x in (0, 1, 6, 7):
        skin.dot(face["front"], x, 1, HAIR, 10)


def body(skin):
    face = faces(MODEL["body"])
    for name in face:
        skin.cover(face[name], COAT)
    waistcoat(skin, face["front"])


def waistcoat(skin, front):
    skin.paint(front, 1, 0, 6, 11, WAISTCOAT, 6)
    skin.paint(front, 3, 0, 4, 2, CRAVAT, 4)
    skin.dot(front, 3, 3, CRAVAT, 4)
    for y in (4, 6, 8, 10):
        skin.dot(front, 4, y, BRASS)
    for x, colour in zip((1, 2, 3), WANDS):
        skin.paint(front, x, 5 + x % 2, x, 7, colour, 3)
    skin.shade(front, 1, 8, 3, 8, 0.7)


def coat(skin):
    """The jacket layer: open at the front, down to the ankles at the back."""
    face = faces(MODEL["jacket"])
    skin.cover(face["back"], COAT, 5)
    skin.shade(face["back"], 3, 11, 4, 19, 0.82)
    skin.paint(face["back"], 1, 0, 6, 0, TAPE, 2)
    for name in ("right", "left"):
        skin.cover(face[name], COAT, 5)
        skin.shade(face[name], 2, 10, 2, 19, 0.86)
        skin.paint(face[name], 1, 11, 4, 11, CUFF, 4)
    front = face["front"]
    waistcoat(skin, front)
    skin.paint(front, 1, 12, 6, 19, LINING, 3)
    for edge, tape in ((0, 1), (7, 6)):
        skin.paint(front, edge, 0, edge, 19, COAT, 5)
        skin.paint(front, tape, 9, tape, 18, COAT, 5)
        skin.paint(front, tape, 0, tape, 8 if tape == 1 else 6, TAPE, 2)
        for y in range(1, 8 if tape == 1 else 6, 2):
            skin.dot(front, tape, y, MARKS)
    for name in ("right", "front", "left", "back"):
        skin.shade(face[name], 0, 19, face[name][2] - 1, 19, 0.75)


def sleeve(skin, part, cuff):
    face = faces(part)
    skin.cover(face["top"], COAT)
    for name in ("right", "front", "left", "back"):
        skin.paint(face[name], 0, 0, 3, cuff - 1, COAT, 5)
        skin.shade(face[name], 1, 2, 2, 2, 0.86)
        skin.paint(face[name], 0, cuff, 3, cuff, CUFF, 4)
    return face


def folded_arms(skin):
    face = sleeve(skin, MODEL["right arm"], 7)
    skin.cover(face["bottom"], COAT)
    for name, side in faces(MODEL["forearms"]).items():
        if side[2] == 4:
            skin.cover(side, COAT)
            continue
        for sleeve_end, cuff in ((0, 1), (7, 6)):
            skin.paint(side, sleeve_end, 0, sleeve_end, side[3] - 1, COAT, 5)
            skin.paint(side, cuff, 0, cuff, side[3] - 1, CUFF, 4)


def legs(skin):
    face = faces(MODEL["right leg"])
    for name in ("right", "front", "left", "back"):
        skin.paint(face[name], 0, 0, 3, 9, TROUSERS, 5)
        skin.paint(face[name], 0, 10, 3, 11, SHOES, 4)
    skin.cover(face["bottom"], SHOES, 3)


def draw(zombie=False):
    skin = Skin("wandmaker")
    for part in (hair, body, coat, legs):
        part(skin)
    if zombie:
        sleeve(skin, ZOMBIE_ARM, 8)
    else:
        folded_arms(skin)
    return Image.fromarray(skin.pixels, "RGBA")


def hat():
    """Tells the game to leave out the hat of the villager's biome."""
    return {"villager": {"hat": "full"}}
