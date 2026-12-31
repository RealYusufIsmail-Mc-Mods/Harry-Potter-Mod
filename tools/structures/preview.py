"""Pictures to judge the pub by: a plan of each layer, and textured views cast through the blocks.

The block textures are read from the vanilla client jar while this runs. None of them is written into the repository
as a file of its own.
"""

import io
import sys
import zipfile
from pathlib import Path

import numpy as np
from PIL import Image, ImageDraw

import blocks
import pub
import signs

HERE = Path(__file__).resolve().parent
ROOT = HERE.parents[1]
sys.path.insert(0, str(HERE.parent / "items"))

import tom

FACES = ("west", "east", "down", "up", "north", "south")
FACE_SHADE = np.array([0.66, 0.66, 0.52, 1.0, 0.82, 0.82])
MARGIN = 14
SKY = np.array([(178, 190, 204), (128, 146, 170)], float)


class Textures:
    def __init__(self):
        jars = sorted(ROOT.glob("*/build/moddev/artifacts/*client-extra*.jar"))
        if not jars:
            raise SystemExit("no vanilla client jar. Run a Gradle build first, or use --no-preview")
        self.jar = zipfile.ZipFile(jars[0])
        self.names, self.images = {}, []

    def number(self, name):
        glows = {"flame": (255, 196, 84, 255), "lantern_glow": (255, 206, 120, 255),
                 "soul_lantern_glow": (120, 220, 230, 255), "end_rod_glow": (250, 236, 214, 255)}
        if name in glows and name not in self.names:
            image = np.zeros((64, 64, 4)) + glows[name]
            if name.endswith("lantern_glow"):
                image[:8] = image[-8:] = image[:, :8] = image[:, -8:] = (58, 62, 76, 255)
            self.names[name] = len(self.images)
            self.images.append(image)
        if name not in self.names:
            if name.startswith("shop_"):
                image = signs.tile(name)
            elif name == "sign_board":
                image = self.sign_board()
            else:
                raw = self.jar.read(f"assets/minecraft/textures/block/{name}.png")
                image = Image.open(io.BytesIO(raw)).convert("RGBA").crop((0, 0, 16, 16))
                if name == "water_still":
                    image = Image.fromarray((np.asarray(image, float) * (0.25, 0.45, 0.9, 1.2)).clip(0, 255)
                                            .astype(np.uint8), "RGBA")
                elif name.endswith("leaves"):
                    image = Image.fromarray((np.asarray(image, float) * (0.45, 0.68, 0.25, 1)).astype(np.uint8),
                                            "RGBA")
                elif name == "fern":
                    image = Image.fromarray((np.asarray(image, float) * (0.5, 0.75, 0.3, 1)).astype(np.uint8), "RGBA")
            self.names[name] = len(self.images)
            self.images.append(np.asarray(image.resize((64, 64), Image.Resampling.NEAREST), float))
        return self.names[name]

    def sign_board(self):
        planks = self.jar.read("assets/minecraft/textures/block/spruce_planks.png")
        image = Image.open(io.BytesIO(planks)).convert("RGBA").resize((64, 64), Image.Resampling.NEAREST)
        draw = ImageDraw.Draw(image)
        for text, y in (("The Leaky", 30), ("Cauldron", 46)):
            draw.text((32 - draw.textlength(text) / 2, y), text, fill=(20, 12, 6, 255))
        return image


def sides(side, top=None, bottom=None):
    top = top or side
    return (side, side, bottom or top, top, side, side)


PLAIN = {"cauldron": "cauldron_side", "composter": "composter_side"}
FAMILY = {"brick": "bricks", "deepslate_tile": "deepslate_tiles", "deepslate_brick": "deepslate_bricks",
          "dark_oak": "dark_oak_planks", "spruce": "spruce_planks", "stone_brick": "stone_bricks"}


# blocks whose textures are not named after them: the side and the top
TEXTURES = {
    "quartz_block": ("quartz_block_side", "quartz_block_top"), "smooth_quartz": ("quartz_block_bottom",) * 2,
    "quartz_bricks": ("quartz_bricks",) * 2, "quartz_pillar": ("quartz_pillar", "quartz_pillar_top"),
    "purpur_pillar": ("purpur_pillar", "purpur_pillar_top"), "bookshelf": ("bookshelf", "oak_planks"),
    "hay_block": ("hay_block_side", "hay_block_top"), "pumpkin": ("pumpkin_side", "pumpkin_top"),
    "melon": ("melon_side", "melon_top"), "jack_o_lantern": ("jack_o_lantern", "pumpkin_top"),
    "bone_block": ("bone_block_side", "bone_block_top"), "honeycomb_block": ("honeycomb_block",) * 2,
    "dried_kelp_block": ("dried_kelp_side", "dried_kelp_top"), "water": ("water_still",) * 2,
    "ochre_froglight": ("ochre_froglight_side", "ochre_froglight_top"),
}
STONES = {"brick": "bricks", "deepslate_tile": "deepslate_tiles", "deepslate_brick": "deepslate_bricks",
          "stone_brick": "stone_bricks", "nether_brick": "nether_bricks", "mud_brick": "mud_bricks",
          "polished_blackstone_brick": "polished_blackstone_bricks", "quartz": "quartz_block_side",
          "smooth_quartz": "quartz_block_bottom"}


def material(name):
    if name == "arch_bricks":
        return "bricks"
    for ending in ("_stairs", "_slab", "_wall", "_fence", "_pressure_plate"):
        if name.endswith(ending):
            stem = name[:-len(ending)]
            return STONES.get(stem) or (f"{stem}_planks" if stem in blocks.WOODS else stem)
    return name


def cross(texture, low=0, high=16):
    """A plant, as two thin upright panels."""
    return [((1, low, 7.9, 15, high, 8.1), sides(texture)), ((7.9, low, 1, 8.1, high, 15), sides(texture))]


def parts(block):
    """The boxes to draw for one block, in sixteenths, each with the texture of its six faces."""
    name = block.name
    if name == "air":
        return []
    if name == "jigsaw":
        return parts(blocks.state("stone_brick_stairs[facing=south]"))
    if name == "shop_board":
        faces = [signs.side_texture(block.get("shop"))] * 6
        faces[FACES.index(block.get("facing"))] = f"shop_board:{block.get('shop')}:{block.get('part')}"
        return [((0, 0, 0, 16, 16, 16), tuple(faces))]
    if name == "shop_sign":
        return signs.sign_parts(block.get("shop"), block.get("facing"))
    if name in TEXTURES:
        side, end = TEXTURES[name]
        box = (0, 0, 0, 16, 14, 16) if name == "water" else (0, 0, 0, 16, 16, 16)
        return [(box, sides(side, end))]
    if name.endswith("_leaves"):
        return [((0, 0, 0, 16, 16, 16), sides(name))]
    if name.startswith("potted_"):
        plant = {"azalea_bush": "azalea_plant", "cactus": "cactus_side"}.get(name[7:], name[7:])
        return [((5, 0, 5, 11, 6, 11), sides("flower_pot"))] + cross(plant, 5, 16)
    if name == "chain":
        return [((7, 0, 7, 9, 16, 9), sides("chain"))]
    if name == "cobweb":
        return cross("cobweb")
    if name.endswith("_button"):
        return [((5, 0, 6, 11, 2, 10), sides(name[:-7] + "_planks"))]
    if name == "ladder":
        return [(box, sides("ladder")) for box in blocks.boxes(block)]
    if name == "iron_bars":
        return [(box, sides("iron_bars")) for box in blocks.boxes(block)]
    if name == "end_rod":
        return [(box, sides("end_rod_glow")) for box in blocks.boxes(block)]
    if name == "lightning_rod":
        return [((7, 0, 7, 9, 16, 9), sides("lightning_rod"))]
    if name == "cake":
        return [((1, 0, 1, 15, 8, 15), sides("cake_side", "cake_top"))]
    if name == "soul_lantern":
        return [((5, 0, 5, 11, 9, 11), sides("soul_lantern_glow", "anvil"))]
    if name.endswith("_log") or name.endswith("_stem") and name != "mushroom_stem":
        side, end = name, f"{name}_top"
        axis = block.get("axis")
        faces = [side] * 6
        for i in {"x": (0, 1), "y": (2, 3), "z": (4, 5)}[axis]:
            faces[i] = end
        return [((0, 0, 0, 16, 16, 16), tuple(faces))]
    if name.endswith("_door"):
        half = "top" if block.get("half") == "upper" else "bottom"
        return [(blocks.face_slab(blocks.OPPOSITE[block.get("facing")], 3), sides(f"{name}_{half}"))]
    if name.endswith("_pane"):
        glass = sides(name[:-5])
        return [(box, glass) for box in blocks.boxes(block)]
    if name.endswith("_trapdoor"):
        return [(box, sides(name)) for box in blocks.boxes(block)]
    if name.endswith("_fence"):
        wood = sides(material(name))
        out = [((6, 0, 6, 10, 16, 10), wood)]
        for side in blocks.STEPS:
            if block.get(side) == "true":
                out += [(blocks.side_box(side, 2, y, y + 3), wood) for y in (6, 12)]
        return out
    if name.endswith("_wall"):
        stone = sides(material(name))
        out = [((4, 0, 4, 12, 16, 12), stone)]
        return out + [(blocks.side_box(side, 6, 0, 14), stone) for side in blocks.STEPS if block.get(side) != "none"]
    if name.endswith("_bed"):
        cloth = "white_wool" if block.get("part") == "head" else "red_wool"
        return [((0, 3, 0, 16, 9, 16), sides("red_wool", cloth, "spruce_planks")),
                ((0, 0, 0, 3, 3, 3), sides("spruce_planks")), ((13, 0, 13, 16, 3, 16), sides("spruce_planks"))]
    if name.endswith("_carpet"):
        return [((0, 0, 0, 16, 1, 16), sides(name[:-7] + "_wool"))]
    if name.endswith("_pressure_plate"):
        return [((1, 0, 1, 15, 1, 15), sides(material(name)))]
    if name.endswith("_hanging_sign"):
        return [((1, 0, 7, 15, 10, 9), sides("sign_board", "spruce_planks")),
                ((3, 10, 7, 4, 16, 9), sides("chain")), ((12, 10, 7, 13, 16, 9), sides("chain"))]
    if name.endswith("candle"):
        count = int(block.get("candles"))
        out = []
        for x, z in ((7, 7), (4, 9), (10, 5), (9, 11))[:count]:
            out.append(((x, 0, z, x + 2, 6, z + 2), sides("end_stone" if name == "candle" else name[:-7] + "_wool")))
            out.append(((x, 7, z, x + 2, 10, z + 2), sides("flame")))
        return out
    if name == "lantern":
        low = 1 if block.get("hanging") == "true" else 0
        out = [((5, low, 5, 11, low + 7, 11), sides("lantern_glow", "anvil")),
               ((6, low + 7, 6, 10, low + 9, 10), sides("anvil"))]
        if low:
            out.append(((7, 10, 7, 9, 16, 9), sides("chain")))
        return out
    if name == "campfire":
        log = sides("campfire_log_lit", "campfire_log")
        out = [((0, 0, 1, 16, 4, 5), log), ((0, 0, 11, 16, 4, 15), log), ((1, 3, 0, 5, 7, 16), log),
               ((11, 3, 0, 15, 7, 16), log)]
        return out + [((1, 1, 8, 15, 16, 8.2), sides("campfire_fire")), ((8, 1, 1, 8.2, 16, 15), sides("campfire_fire"))]
    if name in ("cauldron", "composter"):
        foot = 3 if name == "cauldron" else 0
        faces = sides(f"{name}_side", f"{name}_top", f"{name}_bottom")
        walls = [(0, foot, 0, 16, 16, 2), (0, foot, 14, 16, 16, 16), (0, foot, 2, 2, 16, 14), (14, foot, 2, 16, 16, 14),
                 (2, foot, 2, 14, foot + 2, 14)]
        legs = [(x, 0, z, x + 3, foot, z + 3) for x in (0, 13) for z in (0, 13)] if foot else []
        return [(box, faces) for box in walls + legs]
    if name == "flower_pot":
        return [((5, 0, 5, 11, 6, 11), sides("flower_pot"))]
    if name.endswith(("_stairs", "_slab")):
        return [(box, sides(material(name))) for box in blocks.boxes(block)]
    return [((0, 0, 0, 16, 16, 16), sides(material(name)))]


class Scene:
    def __init__(self):
        self.plan = pub.build()
        self.textures = Textures()
        self.light = blocks.light_map(self.plan.blocks, pub.SIZE)
        self.skin = tom.draw()

    def block(self, x, y, z):
        """The template, with a street in front of it and grass around."""
        if (x, y, z) in self.plan.blocks:
            return self.plan.blocks[x, y, z]
        if y == 0:
            if -4 <= z < 0:
                return blocks.State("gravel")
            return blocks.State("grass_block_top" if not (0 <= x < 13 and 0 <= z < 18) else "dirt")
        return blocks.AIR

    def sky(self, x, y, z):
        for above in range(y + 1, pub.SIZE[1]):
            block = self.plan.blocks.get((x, above, z), blocks.AIR)
            if blocks.opaque(block):
                return False
        return True

    def render(self, eye, rays, hide=lambda x, y, z: False, night=False):
        """Colours for rays from the given origins and directions, arrays of the same length."""
        origin = np.array((-MARGIN, -1, -MARGIN))
        shape = np.array((pub.SIZE[0] + 2 * MARGIN, pub.SIZE[1] + 4, pub.SIZE[2] + 2 * MARGIN))
        states, numbers, table = np.zeros(shape, int), {None: 0}, [[]]
        brightness = np.zeros(shape)
        warmth = np.zeros(shape)
        for index in np.ndindex(*shape):
            x, y, z = (int(v) for v in origin + index)
            block = self.block(x, y, z)
            level = self.light.get((x, y, z), 0) / 15
            day = 0.45 if night else 1.0
            outside = day if self.sky(x, y, z) else day * 0.34
            brightness[index] = min(1.08, max(outside, 0.16 + 0.9 * level))
            warmth[index] = max(0.0, level - outside)
            if block.name == "air" or hide(x, y, z):
                continue
            if block not in numbers:
                numbers[block] = len(table)
                table.append(parts(block) if block.name != "grass_block_top"
                             else [((0, 0, 0, 16, 16, 16), sides("moss_block"))])
            states[index] = numbers[block]

        most = max(len(entry) for entry in table)
        box = np.zeros((len(table), most, 6))
        box[:, :, 3:] = -1
        face = np.zeros((len(table), most, 6), int)
        for i, entry in enumerate(table):
            for k, (bounds, textures) in enumerate(entry):
                box[i, k] = np.array(bounds) / 16
                face[i, k] = [self.textures.number(name) for name in textures]
        atlas = np.stack(self.textures.images)

        count = len(eye)
        direction = rays / np.linalg.norm(rays, axis=1, keepdims=True)
        direction = np.where(np.abs(direction) < 1e-9, 1e-9, direction)
        start = eye - origin
        a, b = (0 - start) / direction, (shape - start) / direction
        near = np.maximum(np.minimum(a, b).max(axis=1), 0)
        far = np.maximum(a, b).min(axis=1)
        entry = start + direction * (near + 1e-6)[:, None]
        cell = np.clip(np.floor(entry).astype(int), 0, shape - 1)
        step = np.sign(direction).astype(int)
        delta = np.abs(1 / direction)
        upcoming = (cell + (step > 0) - start) / direction

        colour = np.zeros((count, 3))
        through = np.ones(count)
        depth = np.full(count, np.inf)
        live = np.flatnonzero(far > near)
        while len(live):
            here = cell[live]
            number = states[here[:, 0], here[:, 1], here[:, 2]]
            full = live[number > 0]
            if len(full):
                self.hit(full, cell[full], states, box, face, atlas, start, direction, brightness, warmth, colour,
                         through, depth)
            live = live[through[live] > 0.02]
            axis = upcoming[live].argmin(axis=1)
            cell[live, axis] += step[live, axis]
            upcoming[live, axis] += delta[live, axis]
            inside = (cell[live, axis] >= 0) & (cell[live, axis] < shape[axis])
            live = live[inside]

        if not hide(*pub.TOM):
            x, y, z = pub.TOM
            distance, skin = tom.cast(self.skin, eye, direction, np.array((x + 0.5, y, z + 0.5)), pub.TOM_YAW)
            front = np.flatnonzero(distance < depth)
            colour[front] = skin[front] * brightness[tuple(np.array(pub.TOM) + (0, 1, 0) - origin)]
            through[front] = 0

        height = np.clip(direction[:, 1] * 2 + 0.3, 0, 1)[:, None]
        background = SKY[0] * (1 - height) + SKY[1] * height
        if night:
            background = background * 0.28
        return np.clip(colour + background * through[:, None], 0, 255)

    def hit(self, rays, cells, states, box, face, atlas, start, direction, brightness, warmth, colour, through, depth):
        number = states[cells[:, 0], cells[:, 1], cells[:, 2]]
        low = cells[:, None, :] + box[number, :, :3]
        high = cells[:, None, :] + box[number, :, 3:]
        way = direction[rays][:, None, :]
        a = (low - start[rays][:, None, :]) / way
        b = (high - start[rays][:, None, :]) / way
        each_near = np.minimum(a, b)
        enter = each_near.max(axis=2)
        leave = np.maximum(a, b).min(axis=2)
        axis = each_near.argmax(axis=2)
        enter = np.where((leave > enter) & (enter > 0) & (box[number, :, 3] > 0), enter, np.inf)
        order = enter.argsort(axis=1)
        row = np.arange(len(rays))
        for k in range(order.shape[1]):
            which = order[:, k]
            distance = enter[row, which]
            open_ = np.isfinite(distance) & (through[rays] > 0.02)
            if not open_.any():
                continue
            chosen = np.flatnonzero(open_)
            ray, part, t = rays[chosen], which[chosen], distance[chosen]
            point = start[ray] + direction[ray] * t[:, None]
            local = np.clip(point - cells[chosen], 0, 0.999)
            side = axis[chosen, part]
            normal_sign = -np.sign(direction[ray, side])
            face_number = side * 2 + (normal_sign > 0)
            x, y, z = local.T
            u = np.choose(face_number, (z, 1 - z, x, x, 1 - x, x))
            v = np.choose(face_number, (1 - y, 1 - y, z, z, 1 - y, 1 - y))
            texture = face[number[chosen], part, face_number]
            texel = atlas[texture, (v * 63.999).astype(int), (u * 63.999).astype(int)]
            alpha = texel[:, 3] / 255
            alpha = np.where(alpha < 0.1, 0, alpha)
            outward = np.zeros((len(ray), 3))
            outward[np.arange(len(ray)), side] = normal_sign
            lit_cell = np.clip(np.floor(point + outward * 0.02).astype(int), 0, np.array(states.shape) - 1)
            glowing = np.isin(texture, [self.textures.names.get(n, -1) for n in ("flame", "lantern_glow",
                                                                                 "campfire_fire")])
            level = brightness[tuple(lit_cell.T)]
            warm = warmth[tuple(lit_cell.T)][:, None]
            tint = 1 + warm * np.array((0.10, -0.02, -0.22))
            shade = np.where(glowing[:, None], 1.0, (FACE_SHADE[face_number] * level)[:, None] * tint)
            colour[ray] += (through[ray] * alpha)[:, None] * texel[:, :3] * shade
            through[ray] *= 1 - alpha
            solid = alpha > 0.95
            depth[ray[solid]] = np.minimum(depth[ray[solid]], t[solid])


def perspective(eye, target, fov, width, height):
    eye, target = np.array(eye, float), np.array(target, float)
    forward = target - eye
    forward /= np.linalg.norm(forward)
    right = np.cross(forward, (0, 1, 0))
    right /= np.linalg.norm(right)
    up = np.cross(right, forward)
    half = np.tan(np.radians(fov) / 2)
    x = ((np.arange(width) + 0.5) / width * 2 - 1) * half * width / height
    y = (1 - (np.arange(height) + 0.5) / height * 2) * half
    xs, ys = np.meshgrid(x, y)
    rays = forward + xs.reshape(-1, 1) * right + ys.reshape(-1, 1) * up
    return np.tile(eye, (width * height, 1)), rays, width


def isometric(centre, towards, span, width, height):
    """Parallel rays. towards is the way the camera looks, span the height of the picture in blocks."""
    centre, forward = np.array(centre, float), np.array(towards, float)
    forward /= np.linalg.norm(forward)
    right = np.cross(forward, (0, 1, 0))
    right /= np.linalg.norm(right)
    up = np.cross(right, forward)
    x = ((np.arange(width) + 0.5) / width - 0.5) * span * width / height
    y = (0.5 - (np.arange(height) + 0.5) / height) * span
    xs, ys = np.meshgrid(x, y)
    origins = centre - forward * 60 + xs.reshape(-1, 1) * right + ys.reshape(-1, 1) * up
    return origins, np.tile(forward, (width * height, 1)), width


# name: camera, what is cut away, night
def views():
    return {
        "front": (perspective((5.0, 2.7, -12.5), (6.5, 5.4, 1), 52, 900, 800), {}),
        "front-left": (perspective((21, 8, -10), (6, 4.5, 4), 45, 900, 800), {}),
        "front-right": (perspective((-9, 8, -10), (7, 4.5, 4), 45, 900, 800), {}),
        "back": (perspective((17, 12, 29), (6, 3.5, 10), 42, 900, 800), {}),
        "street-night": (perspective((11, 2.7, -9), (6.5, 4.8, 1), 55, 900, 800), dict(night=True)),
        "cut-ground": (isometric((6.5, 2, 7), (0.35, -1.0, 0.62), 17, 900, 800),
                       dict(hide=lambda x, y, z: y >= 4 and 0 <= z <= 17 and 0 <= x <= 12)),
        "cut-upper": (isometric((6.5, 6, 6), (0.35, -1.0, 0.62), 17, 900, 800),
                      dict(hide=lambda x, y, z: (y >= 8 and 0 <= x <= 12) or z >= 11 and y > 0)),
        "cut-side": (isometric((6.5, 5, 8.5), (1.0, -0.22, 0.12), 14, 1100, 700),
                     dict(hide=lambda x, y, z: x <= 4 and y > 0 and 0 <= z <= 17)),
        "cut-front": (isometric((6.5, 5.5, 5), (0.08, -0.2, 1.0), 13, 900, 800),
                      dict(hide=lambda x, y, z: z <= 3 and y > 1)),
        "inside-door": (perspective((8.4, 3.62, 2.1), (4.0, 3.0, 7.5), 80, 960, 640), {}),
        "inside-bar": (perspective((8.9, 3.62, 7.4), (2.5, 2.9, 5.0), 72, 960, 640), {}),
        "inside-fire": (perspective((5.3, 3.62, 2.4), (10.2, 2.7, 6.0), 72, 960, 640), {}),
        "inside-back": (perspective((5.7, 3.62, 9.5), (6.6, 3.0, 2.0), 80, 960, 640), {}),
        "upstairs": (perspective((9.6, 7.62, 8.4), (3.0, 6.7, 2.0), 80, 960, 640), {}),
        "yard": (perspective((6.8, 3.62, 11.2), (5.4, 3.2, 16), 85, 960, 640), {}),
        "yard-back": (perspective((3.0, 3.62, 15.6), (8.0, 4.6, 9), 80, 960, 640), {}),
    }


def plans(scene, scale=20):
    """Each layer from above, the street at the top. Air shows the layer below, faded."""
    width, height, depth = pub.SIZE
    atlas = scene.textures
    columns = 4
    tile_w, tile_h = (width + 1) * scale, (depth + 2) * scale
    out = Image.new("RGB", (columns * tile_w, -(-height // columns) * tile_h), (34, 34, 40))
    draw = ImageDraw.Draw(out)

    def cell(block, fade):
        image = Image.new("RGBA", (16, 16))
        for bounds, textures in sorted(parts(block), key=lambda part: part[0][4]):
            picture = atlas.images[atlas.number(textures[3])]
            picture = Image.fromarray(picture.astype(np.uint8), "RGBA").resize((16, 16), Image.Resampling.NEAREST)
            x0, z0, x1, z1 = int(bounds[0]), int(bounds[2]), max(int(bounds[0]) + 1, int(bounds[3])), max(
                int(bounds[2]) + 1, int(bounds[5]))
            piece = picture.crop((x0, z0, x1, z1))
            shade = 0.55 + 0.45 * bounds[4] / 16
            piece = Image.fromarray((np.asarray(piece, float) * (shade, shade, shade, 1)).astype(np.uint8), "RGBA")
            image.alpha_composite(piece, (x0, z0))
        if fade < 1:
            image = Image.blend(Image.new("RGBA", (16, 16), (34, 34, 40, 255)), image, fade)
        return image.resize((scale, scale), Image.Resampling.NEAREST)

    for y in range(height):
        left, top = (y % columns) * tile_w, (y // columns) * tile_h
        draw.text((left + 4, top + 4), f"y = {y}  (street above, x = 0 on the left)", fill=(240, 240, 240))
        for z in range(depth):
            for x in range(width):
                at = (left + scale // 2 + x * scale, top + scale + z * scale)
                block = scene.plan.blocks.get((x, y, z), blocks.AIR)
                if block.name != "air":
                    image = cell(block, 1)
                else:
                    below = scene.plan.blocks.get((x, y - 1, z), blocks.AIR)
                    image = cell(below, 0.3) if below.name != "air" else None
                if image:
                    out.paste(image, at, image)
        draw.rectangle((left + scale // 2, top + scale, left + scale // 2 + width * scale,
                        top + scale + depth * scale), outline=(120, 120, 130))
        x, ty, z = pub.TOM
        if y == ty:
            at = (left + scale // 2 + x * scale + 4, top + scale + z * scale + 4)
            draw.ellipse((*at, at[0] + scale - 8, at[1] + scale - 8), fill=(230, 60, 60))
    return out


def sheets(folder, only=None):
    folder = Path(folder)
    folder.mkdir(parents=True, exist_ok=True)
    scene = Scene()
    if not only or "plans" in only:
        plans(scene).save(folder / "plans.png")
    for name, ((eye, rays, width), options) in views().items():
        if only and name not in only:
            continue
        colours = scene.render(eye, rays, **options)
        Image.fromarray(colours.reshape(-1, width, 3).astype(np.uint8), "RGB").save(folder / f"{name}.png")


if __name__ == "__main__":
    sheets(Path(sys.argv[1]), sys.argv[2:] or None)
