"""Turns one wand's data into a Minecraft item model and a 64x64 texture."""

import numpy as np
from PIL import Image

from wand_data import CREST, GROOVE

SIZE = 64
STRIP = 32
FACET = STRIP // 8
# the length the inventory, item frame and ground scales are chosen for
USUAL_LENGTH = 15.0
NARROW = np.tan(np.pi / 8)
SUPER = 4
CAP_GAP = 0.001
# the largest change in width from one section to the next, so the taper doesn't stair-step
MAX_STEP = 0.13
END_STEP = 0.26
SHAFT_STEP = 0.05
# sections for each turn of a carved spiral
TWIST_STEPS = 7
STEM_STEPS = 24
CHIP_STEP = 0.2
SWELL_STEP = 0.22
CURVE_STEP = 0.035
SPIKES = {"+x": ("z", 22.5, 0, 1), "-x": ("z", -22.5, 0, -1), "+z": ("x", -22.5, 2, 1), "-z": ("x", 22.5, 2, -1)}
THORN = ((0.0, 0.34, 1.0, 1.3, 0.0), (0.3, 0.57, 0.72, 0.92, 0.05), (0.54, 0.8, 0.46, 0.58, 0.13),
         (0.77, 1.0, 0.22, 0.28, 0.23))

# box axis, turn, then face name and the facet it shows (facet 0 is just south of east)
# No face may sit at 45 degrees: it is as near one axis as the next, so Minecraft lights each section differently
BOXES = (
    ("x", -22.5, (("east", 0), ("west", 4))),
    ("x", 22.5, (("east", 7), ("west", 3))),
    ("z", 22.5, (("south", 1), ("north", 5))),
    ("z", -22.5, (("south", 2), ("north", 6))),
)

VANILLA_HANDLE = (3.0, 3.0, 8.0)
VANILLA_HANDHELD = {
    "thirdperson": ((0, -90, 55), (0, 4.0, 0.5), 0.85),
    "firstperson": ((0, -90, 25), (1.13, 3.2, 1.13), 0.68),
}


def rot(axis, degrees):
    a = np.radians(degrees)
    c, s = np.cos(a), np.sin(a)
    i, j = {"x": (1, 2), "y": (2, 0), "z": (0, 1)}[axis]
    m = np.eye(3)
    m[i, i] = m[j, j] = c
    m[i, j], m[j, i] = -s, s
    return m


def rotation_xyz(angles):
    return rot("x", angles[0]) @ rot("y", angles[1]) @ rot("z", angles[2])


def length_of(wand):
    return wand["rings"][-1][0]


def base_of(wand):
    """Where the pommel sits, so that the wand is centred in the block."""
    return 8 - length_of(wand) / 2


def split_at(rings, position):
    """The texture changes strip halfway along, so a ring has to sit there."""
    for i, (low, high) in enumerate(zip(rings, rings[1:])):
        if low[0] < position < high[0]:
            t = (position - low[0]) / (high[0] - low[0])
            ring = tuple(low[k] + (high[k] - low[k]) * t for k in range(4)) + (low[4],)
            return rings[: i + 1] + [ring] + rings[i + 1 :]
    return rings


def twist_fade(twist, position):
    return np.clip(np.minimum(position - twist["from"], twist["to"] - position) / 0.5, 0, 1)


def bend(wand, position):
    curve = wand.get("curve", {})
    arc = np.sin(np.pi * position / length_of(wand)) - 0.5
    return curve.get("x", 0) * arc, curve.get("z", 0) * arc


def centre(wand, position):
    rings = wand["rings"]
    at = [r[0] for r in rings]
    x, z = [np.interp(position, at, [r[k] for r in rings]) + bend(wand, position)[k - 2] for k in (2, 3)]
    return float(x), float(z)


def stem_fade(stems, position):
    return np.clip(np.minimum(position - stems["from"], stems["to"] - position) / 0.8, 0, 1)


def notched(wand, position, width, x, z):
    for at, around, long, _, depth in wand.get("chips", []):
        near = max(0.0, 1 - abs(position - at) / (long / 2))
        cut = depth * np.sqrt(near)
        angle = 2 * np.pi * around
        width, x, z = width - cut, x - np.cos(angle) * cut / 2, z - np.sin(angle) * cut / 2
    return width, x, z


def swollen(swell, position, width, x, z, angle):
    """A swelling that grows out of one side and fades back into the wood."""
    at, long, height = swell
    grow = height * max(0.0, 1 - ((position - at) / (long / 2)) ** 2) ** 2
    return width + grow, x + np.cos(angle) * grow / 2, z + np.sin(angle) * grow / 2


def near_any(spans, low, high):
    return any(low < at + long / 2 and high > at - long / 2 for at, long in spans)


def sections(wand):
    rings, twist, stems = split_at(wand["rings"], length_of(wand) / 2), wand.get("twist"), wand.get("stems")
    if stems:
        rings = split_at(split_at(rings, stems["from"]), stems["to"])
    out = []
    for low, high in zip(rings, rings[1:]):
        if low[0] < 1.2 or low[0] >= wand["tip"]:
            step = END_STEP
        else:
            step = MAX_STEP if low[0] < wand["shaft"] else SHAFT_STEP
        count = max(1, int(np.ceil(abs(high[1] - low[1]) / step - 1e-6)))
        if twist and twist["from"] < (low[0] + high[0]) / 2 < twist["to"]:
            count = max(count, int(np.ceil((high[0] - low[0]) * twist["rate"] * TWIST_STEPS)))
        wound = stems and stems["from"] < (low[0] + high[0]) / 2 < stems["to"]
        if wound:
            count = max(count, int(np.ceil((high[0] - low[0]) * stems["rate"] * STEM_STEPS - 1e-6)))
        if near_any([(at, long) for at, _, long, _, _ in wand.get("chips", [])], low[0], high[0]):
            count = max(count, int(np.ceil((high[0] - low[0]) / CHIP_STEP)))
        swells = [(at, long) for at, _, long, _ in wand.get("swells", [])]
        swells += [(at, long) for at, _, long, _ in wand.get("nodes", [])]
        if near_any(swells, low[0], high[0]):
            count = max(count, int(np.ceil((high[0] - low[0]) / SWELL_STEP)))
        if "curve" in wand:
            shift = np.subtract(centre(wand, high[0]), centre(wand, low[0]))
            count = max(count, int(np.ceil(np.abs(shift).max() / CURVE_STEP)))
        for i in range(count):
            mid = (i + 0.5) / count
            start, end = [low[0] + (high[0] - low[0]) * j / count for j in (i, i + 1)]
            x, z = [low[k] + (high[k] - low[k]) * mid for k in (2, 3)]
            middle = (start + end) / 2
            x, z = x + bend(wand, middle)[0], z + bend(wand, middle)[1]
            if twist:
                angle = 2 * np.pi * twist["rate"] * (middle - twist["from"])
                x += twist["offset"] * twist_fade(twist, middle) * np.cos(angle)
                z += twist["offset"] * twist_fade(twist, middle) * np.sin(angle)
            width = low[1] + (high[1] - low[1]) * mid
            width, x, z = notched(wand, middle, width, x, z)
            for at, around, long, height in wand.get("swells", []):
                width, x, z = swollen((at, long, height), middle, width, x, z, 2 * np.pi * around)
            part = {"from": start, "to": end, "width": width, "x": x, "z": z, "chain": 0, "turn": 0}
            if not wound:
                out.append(part)
                continue
            angle = 2 * np.pi * stems["rate"] * (middle - stems["from"])
            far = stems["offset"] * (0.25 + 0.75 * stem_fade(stems, middle))
            for stem, sign in enumerate((1, -1)):
                uneven = 1 + stems["uneven"] * np.sin(middle * (1.9 + 0.8 * stem) + 2.6 * stem) * stem_fade(stems, middle)
                thick, side_x, side_z = width * stems["width"] * uneven, x + sign * far * np.cos(angle), z + sign * far * np.sin(angle)
                for at, on, long, height in wand.get("nodes", []):
                    if on == stem:
                        thick, side_x, side_z = swollen((at, long, height), middle, thick, side_x, side_z, angle + stem * np.pi)
                out.append(part | {
                    "width": thick,
                    "x": side_x,
                    "z": side_z,
                    "axis": (x, z),
                    "chain": stem + 1,
                    "turn": stem * 4,
                })
    return out


def covers(cover, part):
    if cover is None:
        return False
    shift = np.hypot(cover["x"] - part["x"], cover["z"] - part["z"])
    return cover["width"] / 2 >= part["width"] / 2 + shift - 0.004


def number(value):
    value = round(float(value), 4)
    return int(value) if value == int(value) else value


def side_uv(facet, low, high, half):
    strip = 0 if (low + high) / 2 < half else 1
    top = (strip + 1) * half
    left = (strip * STRIP + facet * FACET) / 4
    v_from, v_to = [np.clip((top - s) / half * SIZE, 0, SIZE) / 4 for s in (high, low)]
    # seen from outside, the angle around the wand grows to the left
    return [number(left + FACET / 4), number(v_from), number(left), number(v_to)]


def cap_uv(shade, facet, position, part, half):
    """The darkest spot beside the step. A step catches full light, so plain wood there would sparkle."""
    strip = 0 if (part["from"] + part["to"]) / 2 < half else 1
    top = (strip + 1) * half
    row = int(np.clip((top - position) / half * SIZE, 1, SIZE - 2))
    left = strip * STRIP + facet * FACET
    area = shade[row - 1 : row + 2, left : left + FACET]
    dy, dx = np.unravel_index(np.argmin(area), area.shape)
    u, v = left + int(dx), row - 1 + int(dy)
    return [u / 4, v / 4, (u + 1) / 4, (v + 1) / 4]


def neighbour(parts, part, edge, other):
    for near in parts:
        if near["chain"] == part["chain"] and abs(near[other] - part[edge]) < 1e-6:
            return near
    return None


def elements(wand, shade):
    parts, base, half = sections(wand), base_of(wand), length_of(wand) / 2
    out = []
    for part in parts:
        below = neighbour(parts, part, "from", "to")
        above = neighbour(parts, part, "to", "from")
        x, z = 8 + part["x"], 8 + part["z"]
        wide, thin = part["width"] / 2, part["width"] / 2 * NARROW
        for k, (axis, angle, faces) in enumerate(BOXES):
            faces = [(name, (facet + part["turn"]) % 8) for name, facet in faces]
            half_x, half_z = (wide, thin) if axis == "x" else (thin, wide)
            low, high = base + part["from"], base + part["to"]
            cap_down = not covers(below, part)
            cap_up = not covers(above, part)
            gap = k * CAP_GAP + (part["chain"] % 10) * CAP_GAP / 2
            if cap_down:
                low -= gap
            if cap_up:
                high += gap
            element = {
                "from": [number(x - half_x), number(low), number(z - half_z)],
                "to": [number(x + half_x), number(high), number(z + half_z)],
                "rotation": {"origin": [number(x), number(low), number(z)], "axis": "y", "angle": angle},
                "faces": {},
            }
            for name, facet in faces:
                element["faces"][name] = {"uv": side_uv(facet, part["from"], part["to"], half), "texture": "#wood"}
            if cap_up:
                element["faces"]["up"] = {"uv": cap_uv(shade, faces[0][1], part["to"], part, half), "texture": "#wood"}
            if cap_down:
                element["faces"]["down"] = {"uv": cap_uv(shade, faces[0][1], part["from"], part, half), "texture": "#wood"}
            out.append(element)
    return out + thorns(wand, shade) + thread_end(wand, shade)


def spot(shade, facet, position, half, pick):
    strip = 0 if position < half else 1
    row = int(np.clip(((strip + 1) * half - position) / half * SIZE, 3, SIZE - 4))
    left = strip * STRIP + facet * FACET
    area = shade[row - 3 : row + 4, left : left + FACET]
    dy, dx = np.unravel_index(pick(area), area.shape)
    u, v = left + int(dx), row - 3 + int(dy)
    return [u / 4, v / 4, (u + 1) / 4, (v + 1) / 4]


def spike(wand, position, direction, reach, width, pieces, lean, uvs):
    axis, angle, along, sign = SPIKES[direction]
    x, z = centre(wand, position)
    middle = [8 + x, base_of(wand) + position, 8 + z]
    surface = width_at(wand, position) / 2 - 0.12
    root = list(middle)
    root[along] += sign * surface
    out = []
    for (start, end, thick, tall, up), uv in zip(pieces, uvs):
        size = (width * thick, width * tall, width * thick)
        at = (root[0], root[1] + width * up, root[2])
        low, high = [c - v / 2 for c, v in zip(at, size)], [c + v / 2 for c, v in zip(at, size)]
        ends = sorted((root[along] + sign * start * reach, root[along] + sign * end * reach))
        low[along], high[along] = ends
        faces = {name: {"uv": uv, "texture": "#wood"} for name in ("north", "south", "east", "west", "up", "down")}
        out.append({
            "from": [number(v) for v in low],
            "to": [number(v) for v in high],
            "rotation": {"origin": [number(v) for v in root], "axis": axis, "angle": angle * lean},
            "faces": faces,
        })
    return out


def thorns(wand, shade):
    half, out = length_of(wand) / 2, []
    for position, direction, reach, width in wand.get("thorns", []):
        facet = {"+x": 0, "+z": 2, "-x": 4, "-z": 6}[direction]
        wood = side_uv(facet, position - 0.3, position + 0.3, half)
        point = spot(shade, facet, position, half, np.argmax)
        out += spike(wand, position, direction, reach, width, THORN, 1, (wood, wood, point, point))
    return out


def middling(area):
    return np.argsort(area, axis=None)[area.size // 2]


def thread_end(wand, shade):
    thread = wand.get("thread")
    if not thread or "end" not in thread:
        return []
    position, sign, long = thread["end"]
    x, z = centre(wand, position)
    root = [8 + x + sign * (width_at(wand, position) / 2 - 0.02), base_of(wand) + position, 8 + z]
    uv = spot(shade, 0 if sign > 0 else 4, position, length_of(wand) / 2, middling)
    faces = {name: {"uv": uv, "texture": "#wood"} for name in ("north", "south", "east", "west", "up", "down")}
    return [{
        "from": [number(root[0] - 0.07), number(root[1] - long), number(root[2] - 0.07)],
        "to": [number(root[0] + 0.07), number(root[1]), number(root[2] + 0.07)],
        "rotation": {"origin": [number(v) for v in root], "axis": "z", "angle": sign * 22.5},
        "faces": faces,
    }]


def placed(rotation, scale, point, target):
    moved = rotation_xyz(rotation) @ (np.multiply(scale, np.subtract(point, 8)))
    return [round(float(v), 2) for v in np.subtract(target, moved)]


def aim(direction):
    """The x and z angles that turn the wand's +y axis onto a direction."""
    d = np.asarray(direction, float)
    d /= np.linalg.norm(d)
    return [round(float(np.degrees(np.arctan2(d[2], d[1]))), 1), 0, round(float(-np.degrees(np.arcsin(d[0]))), 1)]


def arm_chain():
    """Rotation from held item space to the world for a player facing +z, as ItemInHandLayer builds it."""
    body = rot("y", 180) @ np.diag([-1.0, -1.0, 1.0])
    arm = rot("x", -18)
    return body @ arm @ rot("x", -90) @ rot("y", 180)


def entry(rotation, translation, scale):
    return {"rotation": rotation, "translation": translation, "scale": scale}


def display(wand):
    at = wand["grip_centre"]
    held_at = next(s for s in sections(wand) if s["from"] <= at < s["to"])
    held_x, held_z = held_at.get("axis", (held_at["x"], held_at["z"]))
    grip = (8 + held_x, base_of(wand) + at, 8 + held_z)
    middle = (8, 8, 8)
    fit = USUAL_LENGTH / length_of(wand)
    out = {}

    held = {
        "thirdperson": (aim(arm_chain().T @ np.array([0.0, 0.22, 1.0])), [1.0, 0.95, 1.0], 0),
        "firstperson": (aim([-0.40, 0.66, -0.64]), [0.95, 0.9, 0.95], 1.6),
    }
    for view, (rotation, scale, lift) in held.items():
        v_rotation, v_translation, v_scale = VANILLA_HANDHELD[view]
        target = np.add(v_translation, rotation_xyz(v_rotation) @ (v_scale * np.subtract(VANILLA_HANDLE, 8)))
        # vanilla keeps the handle below the screen edge, so the hand is lifted to show the carved grip
        target = np.add(target, (0, lift, 0))
        translation = placed(rotation, scale, grip, target)
        out[f"{view}_righthand"] = entry(rotation, translation, scale)
        # Minecraft negates x translation, y and z rotation for the left hand, so equal entries give a mirrored hold
        out[f"{view}_lefthand"] = out[f"{view}_righthand"]

    for name, rotation, scale, target in (
        ("gui", [0, 0, -45], [2.2, 1.36, 2.2], (0, 0, 0)),
        ("fixed", [0, 0, 45], [2.0, 1.8, 2.0], (0, 0, 0)),
        ("ground", [0, 0, -45], [0.9, 0.7, 0.9], (0, 2, 0)),
    ):
        if name == "gui":
            wide, long = wand.get("slot", (1.0, 1.0))
            scale = [scale[0] * wide, scale[1] * long, scale[2] * wide]
        scale = [round(v * fit, 3) for v in scale]
        out[name] = entry(rotation, placed(rotation, scale, middle, target), scale)
    out["head"] = entry([0, 180, 0], [0, 13, 7], [1, 1, 1])
    return out


def model(wand, image, namespace):
    shade = np.asarray(image.convert("L"), int)
    texture = f"{namespace}:item/{wand['id']}"
    return {
        "gui_light": "front",
        "textures": {"wood": texture, "particle": texture},
        "display": display(wand),
        "elements": elements(wand, shade),
    }


def smooth(t):
    return t * t * (3 - 2 * t)


class Noise:
    """Value noise on the unrolled wand, seamless around it."""

    def __init__(self, rng, around, along, length):
        self.around, self.along, self.length = around, along, length
        self.grid = rng.random((around, int(np.ceil(length * along)) + 3))

    def __call__(self, turn, position):
        x = (turn % 1.0) * self.around
        y = np.clip(position, 0, self.length) * self.along
        xi, yi = np.floor(x).astype(int), np.floor(y).astype(int)
        fx, fy = smooth(x - xi), smooth(y - yi)
        a, b = xi % self.around, (xi + 1) % self.around
        low = self.grid[a, yi] * (1 - fx) + self.grid[b, yi] * fx
        high = self.grid[a, yi + 1] * (1 - fx) + self.grid[b, yi + 1] * fx
        return low * (1 - fy) + high * fy - 0.5


def wrapped(turn):
    return (turn + 0.5) % 1.0 - 0.5


def bell(distance, spread):
    return np.exp(-((distance / spread) ** 2))


def width_at(wand, position):
    rings = wand["rings"]
    return np.interp(position, [r[0] for r in rings], [r[1] for r in rings])


def wood_values(wand, turn, position):
    grain = wand["grain"]
    length = length_of(wand)
    rng = np.random.default_rng(wand["seed"])
    drift = Noise(rng, 5, 0.55, length)
    wander = Noise(rng, 4, 0.3, length)
    ripple = Noise(rng, 9, 1.1, length)
    weight = Noise(rng, 7, 0.9, length)
    fibre = Noise(rng, 32, 0.8, length)
    wobble = Noise(rng, 6, 1.4, length)

    spiral = 0
    if wand.get("stems"):
        stems = wand["stems"]
        spiral = stems["rate"] * (np.clip(position, stems["from"], stems["to"]) - stems["from"])
    phase = (turn - spiral) * grain["lines"] + grain["wander"] * wander(turn, position) * 2 + 0.4 * ripple(turn, position)
    phase += 0.07 * position
    knot_dark = np.zeros_like(turn)
    knot_ring = np.zeros_like(turn)
    for around, along, size in grain["knots"]:
        across = wrapped(turn - around) * np.pi * width_at(wand, along)
        ds = position - along
        push = bell(across, size * 1.7) * bell(ds, size * 4.0)
        phase += 1.1 * np.tanh(across / (size * 0.6)) * push
        radius = np.hypot(across, ds / 2.3) + 0.06 * wobble(turn, position)
        knot_dark += bell(radius, size * 0.55)
        knot_ring += bell(radius - size * 0.95, size * 0.22) - 0.8 * bell(radius - size * 1.35, size * 0.22)

    line = bell((phase % 1.0) - 0.5, 0.11 + 0.09 * np.clip(weight(turn, position) + 0.3, 0, 1))
    late = bell(((phase * 2.3 + 0.4) % 1.0) - 0.5, 0.12) * np.clip(weight(turn + 0.37, position) * 2.5, 0, 1)

    value = np.full_like(turn, 0.66)
    value += grain["drift"] * 2 * drift(turn, position) + 0.045 * fibre(turn, position)
    value -= grain["depth"] * (0.6 + 0.8 * np.clip(weight(turn + 0.5, position) + 0.5, 0, 1)) * line
    value -= 0.09 * late
    value += 0.07 * bell(((phase - 0.27) % 1.0) - 0.5, 0.12)
    value -= 0.45 * np.clip(knot_dark, 0, 1) + 0.22 * knot_ring
    return value


def carving(wand, turn, position, value):
    length = length_of(wand)
    rng = np.random.default_rng(wand["seed"] + 1)
    hand = Noise(rng, 6, 1.3, length)
    nick = Noise(rng, 16, 1.6, length)
    rings, twist = wand["rings"], wand.get("twist")
    for low, high in zip(rings, rings[1:]):
        kind = low[4]
        if kind not in (GROOVE, CREST):
            continue
        centre = (low[0] + high[0]) / 2
        if kind == GROOVE:
            lean = 0.03 * np.sin(turn * 2 * np.pi + centre * 2.4) + 0.05 * hand(turn, position)
            d = position - centre - lean
            depth = 0.34 + 0.12 * rng.random()
            value -= depth * bell(d, 0.09)
            value += 0.17 * bell(d - 0.18, 0.08) + 0.05 * bell(d + 0.17, 0.06)
        else:
            worn = 0.07 + 0.14 * np.clip(hand(turn + 0.2, position) + 0.4, 0, 1)
            value += worn * bell(position - centre, 0.13)

    if twist:
        fade = twist_fade(twist, position)
        # turns away from the bottom of the groove, which lies opposite the raised side
        around = wrapped(turn - twist["rate"] * (position - twist["from"]) - 0.5 + 0.12 * hand(turn, position))
        value -= twist["groove"] * fade * bell(around, 0.13)
        value += 0.2 * fade * bell(np.abs(around) - 0.3, 0.1) + 0.06 * fade * bell(np.abs(around) - 0.5, 0.15)

    stems = wand.get("stems")
    if stems:
        fade = stem_fade(stems, position)
        inward = wrapped(turn - stems["rate"] * (position - stems["from"]) - 0.5)
        value -= stems["crease"] * fade * bell(inward, 0.14)
        value += 0.13 * fade * bell(wrapped(inward - 0.5), 0.12)

    # knife cuts left along the shaft, one tone to a facet
    shaft = smooth(np.clip((position - wand["shaft"]) / 0.6, 0, 1))
    facet = np.floor((turn % 1.0) * 8).astype(int) % 8
    for k in range(8):
        offset = rng.random() * 3
        stretch = np.floor((position + offset) / (1.7 + rng.random())).astype(int)
        tone = rng.random(32)[stretch % 32] - 0.5
        value += np.where(facet == k, 0.11 * tone * shaft * wand.get("knife", 1.0), 0)
    value += 0.05 * nick(turn, position) * shaft
    for around in (0.19, 0.69):
        edge = wrapped(turn - around - 0.012 * position)
        value += 0.09 * bell(edge, 0.035) * shaft * np.clip(hand(turn, position) + 0.6, 0, 1)
    return value


def marks(wand, turn, position, value):
    grain = wand["grain"]
    rng = np.random.default_rng(wand["seed"] + 2)
    length = length_of(wand)
    for _ in range(grain["pores"]):
        around, along = rng.random(), rng.random() * length
        across = wrapped(turn - around) * np.pi * width_at(wand, along)
        value -= 0.2 * bell(across, 0.05) * bell(position - along, 0.1 + 0.08 * rng.random())
    for _ in range(grain["scratches"]):
        around, along = rng.random(), 1.0 + rng.random() * (length - 2)
        slope = (rng.random() - 0.5) * 3
        long = 0.15 + 0.25 * rng.random()
        across = wrapped(turn - around) * np.pi * width_at(wand, along)
        d = position - along - across * slope
        streak = bell(across, long) * bell(d, 0.055)
        value += 0.2 * streak - 0.09 * bell(across, long) * bell(d + 0.11, 0.055)
    for along, around, long, wide, _ in wand.get("chips", []):
        across = wrapped(turn - around) * np.pi * width_at(wand, along)
        ragged = 0.22 * np.sin(position * 23 + turn * 31) * np.sin(position * 11 - turn * 17)
        edge = np.hypot(across / wide, (position - along) / (long / 2)) + ragged
        value = np.where(edge < 1, 0.86 + (value - 0.66) * 0.4, value)
        value -= 0.3 * bell(edge - 1.12, 0.16)
    for along, around, long, height in wand.get("swells", []):
        across = wrapped(turn - around) * np.pi * width_at(wand, along)
        ragged = 0.16 * np.sin(position * 17 + turn * 29) * np.sin(position * 7 - turn * 13)
        edge = np.hypot(across / (0.25 + height), (position - along) / (long * 0.34)) + ragged
        value -= 0.42 * bell(edge - 1.0, 0.13)
        value += 0.16 * bell(edge - 0.55, 0.22) - 0.2 * bell(edge, 0.2)
    for along, _, long, _ in wand.get("nodes", []):
        stems = wand["stems"]
        across = wrapped(turn - stems["rate"] * (along - stems["from"])) * np.pi * width_at(wand, along) * stems["width"]
        edge = np.hypot(across / 0.3, (position - along) / (long * 0.3))
        value -= 0.4 * bell(edge - 0.9, 0.2)
        value += 0.22 * bell(edge, 0.4)
    return value


def thread_cover(wand, turn, position):
    thread = wand["thread"]
    rng = np.random.default_rng(wand["seed"] + 4)
    loose = Noise(rng, 6, 2.0, length_of(wand))
    phase = (position + 0.1 * loose(turn, position)) / thread["spacing"] - turn
    across = (phase % 1.0) - 0.5
    inside = smooth(np.clip(np.minimum(position - thread["from"], thread["to"] - position) / 0.12, 0, 1))
    cover = inside * np.clip((0.46 - np.abs(across)) / 0.08, 0, 1)
    tone = 0.62 - 1.6 * across**2 + 0.3 * across + 0.5 * loose(turn + 0.31, position * 1.7)
    return cover, np.clip(tone, 0, 1)


def ramp(value, colours):
    stops = [s for s, _ in colours]
    return np.stack([np.interp(value, stops, [c[i] for _, c in colours]) for i in range(3)], axis=-1)


def mossy(wand, turn, position):
    moss = wand["moss"]
    patch = Noise(np.random.default_rng(wand["seed"] + 5), 5, 0.7, length_of(wand))
    return smooth(np.clip(patch(turn, position) * 3 + moss["amount"], 0, 1))


def handling(wand, turn, position, value):
    length = length_of(wand)
    rng = np.random.default_rng(wand["seed"] + 3)
    patch = Noise(rng, 5, 0.8, length)
    value -= 0.11 * smooth(np.clip((2.2 - position) / 2.2, 0, 1))
    grip = bell(position - wand["grip_centre"], 1.6)
    value += grip * (0.05 + 0.13 * bell(wrapped(turn - 0.62), 0.13) * np.clip(patch(turn, position) + 0.6, 0, 1))
    value -= 0.14 * smooth(np.clip((position - (length - 0.45)) / 0.45, 0, 1))
    value -= 0.05 * smooth(np.clip(patch(turn + 0.5, position) * 3, 0, 1))
    return value


def texture(wand):
    fine_w, fine_h = STRIP * SUPER, SIZE * SUPER
    half = length_of(wand) / 2
    strips, threads, greens = [], [], []
    for strip in range(2):
        turn = (np.arange(fine_w) + 0.5) / fine_w
        position = (strip + 1) * half - (np.arange(fine_h) + 0.5) / fine_h * half
        turn, position = np.meshgrid(turn, position)
        value = wood_values(wand, turn, position)
        if wand.get("twist"):
            value = 0.64 + (value - 0.64) * (1 - 0.45 * twist_fade(wand["twist"], position))
        value = carving(wand, turn, position, value)
        value = marks(wand, turn, position, value)
        value = handling(wand, turn, position, value)
        value = value.reshape(SIZE, SUPER, STRIP, SUPER).mean(axis=(1, 3))
        strips.append(value)
        if "moss" in wand:
            greens.append(mossy(wand, turn, position).reshape(SIZE, SUPER, STRIP, SUPER).mean(axis=(1, 3)))
        if "thread" in wand:
            layers = thread_cover(wand, turn, position)
            threads.append([v.reshape(SIZE, SUPER, STRIP, SUPER).mean(axis=(1, 3)) for v in layers])
    value = np.clip(np.hstack(strips), 0, 1)
    rgb = ramp(value, wand["wood"])
    if greens:
        rgb = rgb + (ramp(value, wand["moss"]["colours"]) - rgb) * np.hstack(greens)[..., None]
    if threads:
        cover, tone = [np.hstack(layer) for layer in zip(*threads)]
        rgb = rgb + (ramp(tone, wand["thread"]["colours"]) - rgb) * cover[..., None]
    alpha = np.full((SIZE, SIZE, 1), 255.0)
    return Image.fromarray(np.round(np.concatenate([rgb, alpha], axis=-1)).astype(np.uint8), "RGBA")
