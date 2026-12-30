"""Draws the written model the way Minecraft 1.21.1 would, for the preview sheet and the wiki icon.

The transforms follow ItemTransform, ItemInHandRenderer, ItemInHandLayer and ItemFrameRenderer.
Shading follows vanilla, which lights each face by its nearest axis.
"""

import numpy as np
from PIL import Image, ImageDraw, ImageFont

from bake import base_of, rot, rotation_xyz

BACKGROUND = (118, 124, 132)
PANEL_TEXT = (245, 245, 245)
ICON_SIZE = 64


def unit(v):
    v = np.asarray(v, float)
    return v / np.linalg.norm(v)


LEVEL_LIGHTS = (unit([0.2, 1.0, -0.7]), unit([-0.2, 1.0, 0.7]))


def gui_flat_lights():
    """The lights for a model with "gui_light": "front"."""
    m = rot("y", -22.5) @ rot("x", 135)
    return tuple(m @ light for light in LEVEL_LIGHTS)


def affine(linear=None, offset=(0, 0, 0)):
    m = np.eye(4)
    if linear is not None:
        m[:3, :3] = linear
    m[:3, 3] = offset
    return m


def move(x, y, z):
    return affine(offset=(x, y, z))


def turn(axis, degrees):
    return affine(rot(axis, degrees))


def grow(x, y=None, z=None):
    y = x if y is None else y
    z = x if z is None else z
    return affine(np.diag([x, y, z]))


FACE_CORNERS = {
    "down": ((0, 0, 1), (0, 0, 0), (1, 0, 0), (1, 0, 1)),
    "up": ((0, 1, 0), (0, 1, 1), (1, 1, 1), (1, 1, 0)),
    "north": ((1, 1, 0), (1, 0, 0), (0, 0, 0), (0, 1, 0)),
    "south": ((0, 1, 1), (0, 0, 1), (1, 0, 1), (1, 1, 1)),
    "west": ((0, 1, 0), (0, 0, 0), (0, 0, 1), (0, 1, 1)),
    "east": ((1, 1, 1), (1, 0, 1), (1, 0, 0), (1, 1, 0)),
}
# NORTH and SOUTH come first so that a 45 degree face falls to them, as Direction.values() does
AXES = np.array([(0, -1, 0), (0, 1, 0), (0, 0, -1), (0, 0, 1), (-1, 0, 0), (1, 0, 0)], float)


def nearest_axis(normal):
    return AXES[int(np.argmax(np.round(AXES @ normal, 4)))]


def quads(model, image):
    """Faces in model space, in blocks."""
    texture = np.asarray(image.convert("RGBA"), float)
    out = []
    for element in model["elements"]:
        low, high = np.array(element["from"], float), np.array(element["to"], float)
        rotation = element.get("rotation")
        for name, face in element["faces"].items():
            corners = np.where(np.array(FACE_CORNERS[name], bool), high, low)
            if rotation:
                origin = np.array(rotation["origin"], float)
                corners = (corners - origin) @ rot(rotation["axis"], rotation["angle"]).T + origin
            u1, v1, u2, v2 = face["uv"]
            uvs = np.array([(u1, v1), (u1, v2), (u2, v2), (u2, v1)], float) / 16
            normal = unit(np.cross(corners[1] - corners[0], corners[2] - corners[0]))
            out.append((corners / 16, uvs, texture, nearest_axis(normal)))
    return out


def display_matrix(model, name, left=False):
    d = model["display"][name]
    rx, ry, rz = d["rotation"]
    tx, ty, tz = np.array(d["translation"], float) / 16
    if left:
        ry, rz, tx = -ry, -rz, -tx
    return move(tx, ty, tz) @ affine(rotation_xyz((rx, ry, rz))) @ grow(*d["scale"]) @ move(-0.5, -0.5, -0.5)


def transformed(faces, matrix):
    normal_matrix = np.linalg.inv(matrix[:3, :3]).T
    return [(c @ matrix[:3, :3].T + matrix[:3, 3], uv, tex, unit(normal_matrix @ n)) for c, uv, tex, n in faces]


def box(low, high, colour, matrix=None):
    texture = np.array([[[*colour, 255]]], float)
    out = []
    for name, pattern in FACE_CORNERS.items():
        corners = np.where(np.array(pattern, bool), high, low).astype(float)
        normal = unit(np.cross(corners[1] - corners[0], corners[2] - corners[0]))
        out.append((corners, np.full((4, 2), 0.5), texture, normal))
    return transformed(out, np.eye(4) if matrix is None else matrix)


def render(faces, size, project, lights=LEVEL_LIGHTS, background=BACKGROUND, image=None):
    """project maps camera space points to (pixel x, pixel y, 1 / w), larger 1 / w being closer."""
    width, height = size
    colour = np.zeros((height, width, 4))
    if image is not None:
        colour[:] = image
    elif background is not None:
        colour[:] = (*background, 255)
    depth = np.full((height, width), -np.inf)
    for corners, uvs, texture, normal in faces:
        xs, ys, near, weight = project(corners)
        light = min(1.0, sum(max(0.0, float(l @ normal)) for l in lights) * 0.6 + 0.4)
        for tri in ((0, 1, 2), (0, 2, 3)):
            ax, ay = xs[list(tri)], ys[list(tri)]
            area = (ax[1] - ax[0]) * (ay[2] - ay[0]) - (ax[2] - ax[0]) * (ay[1] - ay[0])
            if area >= -1e-9:
                continue
            x0, x1 = max(int(np.floor(ax.min())), 0), min(int(np.ceil(ax.max())) + 1, width)
            y0, y1 = max(int(np.floor(ay.min())), 0), min(int(np.ceil(ay.max())) + 1, height)
            if x0 >= x1 or y0 >= y1:
                continue
            px, py = np.meshgrid(np.arange(x0, x1) + 0.5, np.arange(y0, y1) + 0.5)
            b1 = ((px - ax[0]) * (ay[2] - ay[0]) - (ax[2] - ax[0]) * (py - ay[0])) / area
            b2 = ((ax[1] - ax[0]) * (py - ay[0]) - (px - ax[0]) * (ay[1] - ay[0])) / area
            bary = np.stack([1 - b1 - b2, b1, b2])
            inside = np.all(bary >= -1e-6, axis=0)
            if not inside.any():
                continue
            z = np.tensordot(near[list(tri)], bary, 1)
            closer = inside & (z > depth[y0:y1, x0:x1])
            if not closer.any():
                continue
            w = weight[list(tri)][:, None, None] * bary
            uv = np.tensordot(uvs[list(tri)].T, w / w.sum(axis=0), 1)
            th, tw = texture.shape[:2]
            tx = np.clip((uv[0] * tw).astype(int), 0, tw - 1)
            ty = np.clip((uv[1] * th).astype(int), 0, th - 1)
            sample = texture[ty, tx].copy()
            sample[..., :3] *= light
            depth[y0:y1, x0:x1][closer] = z[closer]
            colour[y0:y1, x0:x1][closer] = sample[closer]
    return Image.fromarray(np.round(colour).astype(np.uint8), "RGBA")


def ortho(size, scale, centre=(0, 0)):
    def project(points):
        x = size[0] / 2 + (points[:, 0] - centre[0]) * scale
        y = size[1] / 2 - (points[:, 1] - centre[1]) * scale
        return x, y, points[:, 2], np.ones(len(points))
    return project


def perspective(size, fov):
    focal = size[1] / 2 / np.tan(np.radians(fov) / 2)

    def project(points):
        w = np.maximum(-points[:, 2], 0.05)
        x = size[0] / 2 + points[:, 0] / w * focal
        y = size[1] / 2 - points[:, 1] / w * focal
        return x, y, 1 / w, 1 / w
    return project


def smooth_render(faces, size, scale, centre=(0, 0), lights=LEVEL_LIGHTS, background=BACKGROUND, samples=3):
    big = (size[0] * samples, size[1] * samples)
    image = render(faces, big, ortho(big, scale * samples, centre), lights, background)
    return image.resize(size, Image.Resampling.BOX)


def side_view(faces, size, spin, tilt, centre, scale):
    """The wand lying left to right, tip to the right. Coordinates in model units."""
    view = turn("x", tilt) @ turn("z", -90) @ turn("y", spin) @ move(-0.5, -centre / 16, -0.5)
    return smooth_render(transformed(faces, view), size, scale * 16)


def first_person_hand(model):
    """Item space to camera space, as ItemInHandRenderer places the right hand."""
    return move(0.56, -0.52, -0.72) @ display_matrix(model, "firstperson_righthand")


def player_body():
    """Player model space to the world, from the feet of a player facing +z."""
    return turn("y", 180) @ grow(-1, -1, 1) @ grow(0.9375) @ move(0, -1.501, 0)


def right_arm_of(body, crouching=False):
    # HumanoidModel lowers the arm's pivot by 3.2 and tips it 0.4 radians forward to crouch
    pivot, lean = (5.2, np.degrees(0.4)) if crouching else (2, 0)
    return body @ move(-5 / 16, pivot / 16, 0) @ turn("x", lean - 18)


def third_person_hand(model, right_arm):
    held = right_arm @ turn("x", -90) @ turn("y", 180) @ move(1 / 16, 0.125, -0.625)
    return held @ display_matrix(model, "thirdperson_righthand")


def tips(model):
    """The top of the wand in a right hand: from the camera in first person, from the feet in third and crouching."""
    top = max(model["elements"], key=lambda element: element["to"][1])
    x, _, z = top["rotation"]["origin"]
    point = np.array([x / 16, top["to"][1] / 16, z / 16, 1])
    # PlayerRenderer also draws a crouching player two pixels lower
    crouched = right_arm_of(move(0, -0.125, 0) @ player_body(), crouching=True)
    hands = (first_person_hand(model), third_person_hand(model, right_arm_of(player_body())),
             third_person_hand(model, crouched))
    return tuple((hand @ point)[:3] for hand in hands)


def first_person(model, faces, size):
    hand = first_person_hand(model)
    sky = np.zeros((size[1], size[0], 4))
    horizon = size[1] // 2
    sky[:horizon] = (128, 170, 222, 255)
    sky[horizon:] = (98, 126, 74, 255)
    image = render(transformed(faces, hand), size, perspective(size, 70), image=sky)
    draw = ImageDraw.Draw(image)
    cx, cy = size[0] // 2, horizon
    draw.line((cx - 8, cy, cx + 8, cy), fill=(235, 235, 235), width=2)
    draw.line((cx, cy - 8, cx, cy + 8), fill=(235, 235, 235), width=2)
    return image


def part(low, high, colour, matrix):
    return box(np.array(low) / 16, np.array(high) / 16, colour, matrix)


def third_person(model, faces, size, yaw, pitch):
    skin, shirt, legs, hair = (196, 148, 116), (64, 86, 104), (52, 54, 78), (78, 55, 38)
    body = player_body()
    scene = []
    scene += part((-4, -8, -4), (4, -5, 4), hair, body)
    scene += part((-4, -5, -4), (4, 0, 4), skin, body)
    scene += part((-4, 0, -2), (4, 12, 2), shirt, body)
    scene += part((-3.9, 12, -2), (0.1, 24, 2), legs, body)
    scene += part((-0.1, 12, -2), (3.9, 24, 2), legs, body)
    scene += part((-1, -2, -2), (3, 10, 2), shirt, body @ move(5 / 16, 2 / 16, 0))
    right_arm = right_arm_of(body)
    scene += part((-3, -2, -2), (1, 8, 2), shirt, right_arm)
    scene += part((-3, 8, -2), (1, 10, 2), skin, right_arm)
    scene += transformed(faces, third_person_hand(model, right_arm))
    camera = move(0, 0, -3.4) @ turn("x", pitch) @ turn("y", yaw) @ move(0, -0.95, 0)
    return render(transformed(scene, camera), size, perspective(size, 36))


def item_frame(model, faces, size):
    frame = grow(1)
    scene = box((-0.375, -0.375, -0.02), (0.375, 0.375, 0.0), (150, 104, 66), frame)
    for low, high in (((-0.5, 0.375), (0.5, 0.5)), ((-0.5, -0.5), (0.5, -0.375)),
                      ((-0.5, -0.375), (-0.375, 0.375)), ((0.375, -0.375), (0.5, 0.375))):
        scene += box((*low, -0.02), (*high, 0.045), (108, 82, 48), frame)
    # ItemFrameRenderer turns the item 180 degrees, then halves it
    held = move(0, 0, 0.0625) @ turn("y", 180) @ grow(0.5) @ display_matrix(model, "fixed")
    scene += transformed(faces, held)
    camera = turn("x", 8) @ turn("y", -18)
    return smooth_render(transformed(scene, camera), size, size[0] / 1.25, samples=1)


def on_ground(model, faces, size):
    scene = box((-1, -0.1, -1), (1, 0, 1), (98, 126, 74))
    scene += transformed(faces, move(0, 0.25, 0) @ turn("y", 25) @ display_matrix(model, "ground"))
    camera = turn("x", 30) @ move(0, -0.2, 0)
    return smooth_render(transformed(scene, camera), size, size[0] / 1.0, samples=1)


def gui_faces(model, faces):
    # GuiGraphics scales by (16, -16, 16), which flips the normals that get lit
    placed = transformed(faces, grow(1, -1, 1) @ display_matrix(model, "gui"))
    flip = np.array([1.0, -1.0, 1.0])
    return [(c * flip, uv, tex, n) for c, uv, tex, n in placed]


def gui_slot(model, faces, scale, enlarge):
    pixels = 16 * scale
    frame = 18 * scale
    slot = Image.new("RGBA", (frame, frame), (139, 139, 139, 255))
    draw = ImageDraw.Draw(slot)
    draw.rectangle((0, 0, frame - 1, scale - 1), fill=(55, 55, 55, 255))
    draw.rectangle((0, 0, scale - 1, frame - 1), fill=(55, 55, 55, 255))
    draw.rectangle((0, frame - scale, frame - 1, frame - 1), fill=(255, 255, 255, 255))
    draw.rectangle((frame - scale, 0, frame - 1, frame - 1), fill=(255, 255, 255, 255))
    item = render(gui_faces(model, faces), (pixels, pixels), ortho((pixels, pixels), pixels),
                  gui_flat_lights(), background=None)
    slot.alpha_composite(item, (scale, scale))
    return slot.resize((frame * enlarge, frame * enlarge), Image.Resampling.NEAREST)


def icon(model, image):
    size = (ICON_SIZE, ICON_SIZE)
    faces = gui_faces(model, quads(model, image))
    return smooth_render(faces, size, ICON_SIZE, lights=gui_flat_lights(), background=None, samples=4)



def silhouette(model, image, height=32, width=14):
    faces = quads(model, image)
    points = np.concatenate([corners for corners, *_ in faces])
    low, high = points.min(axis=0), points.max(axis=0)
    scale = height / (high[1] - low[1])
    centre = ((low[0] + high[0]) / 2, (low[1] + high[1]) / 2)
    drawn = smooth_render(faces, (width, height), scale, centre, background=None, samples=8)
    return np.asarray(drawn)[..., 3] >= 100


def lineup(made):
    column, names = 360, [name for name, *_ in made]
    out = Image.new("RGBA", (column * len(made), 2320), (*BACKGROUND, 255))
    longest = max(wand["rings"][-1][0] for _, wand, _, _ in made)
    for i, (name, wand, model, image) in enumerate(made):
        faces = quads(model, image)
        x = column * i
        for y, spin, tilt in ((0, 112.5, 18), (800, 0, 0)):
            view = turn("x", tilt) @ turn("y", spin) @ move(-0.5, -0.5, -0.5)
            drawn = smooth_render(transformed(faces, view), (column, 800), 760 / longest * 16, background=None)
            out.alpha_composite(drawn, (x, y))
        grip = wand["grip_centre"] + base_of(wand)
        view = turn("x", 12) @ turn("y", 30) @ move(-0.5, -grip / 16, -0.5)
        drawn = smooth_render(transformed(faces, view), (column, 520), 80 * 16, background=None)
        out.alpha_composite(drawn, (x, 1620))
        mask = silhouette(model, image)
        black = np.zeros((*mask.shape, 4), np.uint8)
        black[..., 3] = mask * 255
        white = Image.new("RGBA", (column - 8, 160), (255, 255, 255, 255))
        white.alpha_composite(Image.fromarray(black).resize((14 * 5, 32 * 5), Image.Resampling.NEAREST), (80, 0))
        white.alpha_composite(Image.fromarray(black), (230, 64))
        out.alpha_composite(white, (x + 4, 2145))
        label(out, x, 0, name)
    label(out, 0, 800, "side")
    label(out, 0, 1610, "grip")
    label(out, 0, 2112, "32 pixels tall: x5 and real size")
    return out


def label(sheet, x, y, text):
    draw = ImageDraw.Draw(sheet)
    font = ImageFont.load_default(size=22)
    left, top, right, bottom = draw.textbbox((x + 10, y + 8), text, font=font)
    draw.rectangle((left - 5, top - 3, right + 5, bottom + 3), fill=(40, 42, 48, 255))
    draw.text((x + 10, y + 8), text, font=font, fill=PANEL_TEXT)


def sheet(wand, model, image):
    faces = quads(model, image)
    out = Image.new("RGBA", (1800, 2620), (70, 74, 82, 255))
    grip = wand["grip_centre"] + base_of(wand)

    fit = min(1.0, 15.0 / wand["rings"][-1][0])

    def put(picture, x, y, text):
        out.alpha_composite(picture, (x, y))
        label(out, x, y, text)

    put(side_view(faces, (1800, 250), 0, 0, 8, 112 * fit), 0, 0, "side")
    put(side_view(faces, (1800, 290), 112.5, 24, 8, 112 * fit), 0, 256, "turned and tilted")
    put(side_view(faces, (897, 360), 0, 12, grip, 150), 0, 552, "grip")
    put(side_view(faces, (897, 360), 45, 12, 13.2, 205), 903, 552, "shaft and tip")
    put(first_person(model, faces, (1194, 672)), 0, 918, "first person, FOV 70")
    put(third_person(model, faces, (600, 672), 90, 6), 1200, 918, "third person, from the right")
    put(third_person(model, faces, (597, 560), 40, 12), 0, 1596, "third person, front")
    put(item_frame(model, faces, (597, 560)), 602, 1596, "item frame")
    put(on_ground(model, faces, (596, 560)), 1204, 1596, "on the ground")

    two, three = gui_slot(model, faces, 2, 5), gui_slot(model, faces, 3, 5)
    panel = Image.new("RGBA", (897, 456), (*BACKGROUND, 255))
    panel.alpha_composite(two, (40, 100))
    panel.alpha_composite(three, (280, 60))
    panel.alpha_composite(gui_slot(model, faces, 2, 1), (640, 120))
    panel.alpha_composite(gui_slot(model, faces, 3, 1), (710, 111))
    put(panel, 0, 2162, "inventory slot: GUI scale 2 and 3, enlarged and real size")
    flat = Image.new("RGBA", (897, 456), (*BACKGROUND, 255))
    flat.alpha_composite(image.resize((384, 384), Image.Resampling.NEAREST), (256, 56))
    put(flat, 903, 2162, f"texture, {image.width}x{image.height} x6")
    return out
