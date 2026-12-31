"""Sheets to judge the art by: items at three sizes on light and dark, and the selector."""

import io

from PIL import Image, ImageDraw, ImageFont

import item_data as data
from preview import label

LIGHT, DARK = (198, 198, 198, 255), (44, 44, 48, 255)


def picture(written, path):
    return Image.open(io.BytesIO(written[path])).convert("RGBA")


def scaled(image, size):
    return image.resize((size, size), Image.Resampling.NEAREST)


def items(written):
    names = [f"spell_book_{spell}" for spell in data.BOOKS] + list(data.POTIONS) + ["wizards_handbook"]
    columns, cell_w = 6, 150
    lines = (len(names) + columns - 1) // columns
    out = Image.new("RGBA", (columns * cell_w * 2, lines * 110), LIGHT)
    for side, back in enumerate((LIGHT, DARK)):
        left = side * columns * cell_w
        ImageDraw.Draw(out).rectangle((left, 0, left + columns * cell_w - 1, out.height), fill=back)
        for i, name in enumerate(names):
            x, y = left + (i % columns) * cell_w + 8, (i // columns) * 110 + 8
            image = picture(written, f"item/{name}.png")
            out.alpha_composite(scaled(image, 64), (x, y))
            out.alpha_composite(scaled(image, 32), (x + 72, y))
            out.alpha_composite(scaled(image, 16), (x + 112, y))
            ImageDraw.Draw(out).text((x, y + 72), name.replace("spell_book_", ""),
                                     fill=(20, 20, 20) if side == 0 else (230, 230, 230))
    return out


def marks(written):
    spells = list(data.MARKS)
    out = Image.new("RGBA", (10 * 150, 2 * 180), (*data.PARCHMENT, 255))
    for i, spell in enumerate(spells):
        x, y = (i % 10) * 150 + 8, (i // 10) * 180 + 8
        image = picture(written, f"gui/sprites/spell/{spell}.png")
        out.alpha_composite(scaled(image, 128), (x, y))
        out.alpha_composite(image, (x + 40, y + 132))
        out.alpha_composite(scaled(image, 32), (x + 70, y + 132))
        ImageDraw.Draw(out).text((x, y + 166), spell, fill=(40, 24, 12))
    return out


def nine_slice(image, width, height, border):
    """Tiles the edges and middle as the game does."""
    out = Image.new("RGBA", (width, height))
    xs = ((0, border, 0, border), (border, width - border, border, image.width - border),
          (width - border, width, image.width - border, image.width))
    ys = ((0, border, 0, border), (border, height - border, border, image.height - border),
          (height - border, height, image.height - border, image.height))
    for left, right, from_left, from_right in xs:
        for top, bottom, from_top, from_bottom in ys:
            part = image.crop((from_left, from_top, from_right, from_bottom))
            region = Image.new("RGBA", (right - left, bottom - top))
            for x in range(0, region.width, part.width):
                for y in range(0, region.height, part.height):
                    region.paste(part, (x, y))
            out.alpha_composite(region, (left, top))
    return out


def selector(written):
    out = Image.new("RGBA", (240, 200), (20, 20, 22, 255))
    out.alpha_composite(nine_slice(picture(written, "gui/sprites/selector/panel.png"), 216, 190, 10), (12, 5))
    draw = ImageDraw.Draw(out)
    draw.fontmode = "1"
    font = ImageFont.load_default(size=10)
    ink = (44, 24, 12)
    draw.text((84, 12), "SELECT SPELL", fill=ink, font=font)
    rows = (("slot", "accio", "Accio", 10), ("slot_hovered", "aguamenti", "Aguamenti", 8),
            ("slot_selected", "alohomora", "Alohomora", 5), ("slot", "sectumsempra", "Sectumsempra", 30))
    for i, (slot, spell, name, cost) in enumerate(rows):
        y = 30 + i * 35
        out.alpha_composite(nine_slice(picture(written, f"gui/sprites/selector/{slot}.png"), 200, 30, 6), (20, y))
        out.alpha_composite(picture(written, f"gui/sprites/spell/{spell}.png"), (20 + 22, y + 7))
        draw = ImageDraw.Draw(out)
        draw.fontmode = "1"
        draw.text((27, y + 10), str(i + 1), fill=(84, 54, 30), font=font)
        draw.text((64, y + 10), name, fill=ink, font=font)
        draw.text((190, y + 10), f"{cost} *", fill=(30, 50, 110), font=font)
    draw.text((42, 176), "Click to select spell - ESC to close", fill=ink, font=font)
    return out.resize((720, 600), Image.Resampling.NEAREST)


def handbook(written):
    out = Image.new("RGBA", (640, 260), DARK)
    out.alpha_composite(picture(written, "gui/sprites/handbook/book.png"), (8, 8))
    for i, name in enumerate(("tab", "tab_chosen", "scroll_thumb")):
        out.alpha_composite(picture(written, f"gui/sprites/handbook/{name}.png"), (320 + i * 28, 12))
    panel_image = picture(written, "gui/sprites/hint/panel.png")
    out.alpha_composite(nine_slice(panel_image, 220, 46, 6), (320, 48))
    return out.resize((1280, 520), Image.Resampling.NEAREST)


def particles(written):
    names = sorted(path for path in written if path.startswith("particle/"))
    out = Image.new("RGBA", (10 * 110, ((len(names) + 9) // 10) * 130), (46, 44, 60, 255))
    for i, path in enumerate(names):
        x, y = (i % 10) * 110 + 8, (i // 10) * 130 + 8
        out.alpha_composite(scaled(picture(written, path), 96), (x, y))
        ImageDraw.Draw(out).text((x, y + 102), path[len("particle/"):-4], fill=(230, 230, 230))
    return out


def sheets(written, folder):
    particles(written).save(folder / "particles.png")
    handbook(written).save(folder / "handbook.png")
    items(written).save(folder / "items.png")
    marks(written).save(folder / "marks.png")
    selector(written).save(folder / "selector.png")
    karma = Image.new("RGBA", (6 * 100, 100), DARK)
    for i, name in enumerate(data.KARMA):
        karma.alpha_composite(scaled(picture(written, f"gui/karma_{name}.png"), 72), (i * 100 + 14, 14))
    for name, x, y in (("bar", 0, 0), ("fill", 8, 2), ("cost", 8, 2)):
        image = picture(written, f"gui/mana_{name}.png")
        if name == "fill":
            image = image.crop((0, 0, 30, 5))
        elif name == "cost":
            image, x = image.crop((30, 0, 38, 5)), x + 30
        karma.alpha_composite(image.resize((image.width * 4, image.height * 4), Image.NEAREST),
                              (314 + x * 4, 32 + y * 4))
    karma.save(folder / "karma.png")
    everything = Image.new("RGBA", (2100, 2800), (90, 90, 96, 255))
    y = 0
    for part, text in ((items(written), "items at 64, 32 and 16"), (marks(written), "marks"),
                       (selector(written), "selector"), (karma, "karma"), (handbook(written), "handbook and window"),
                       (particles(written), "particles")):
        everything.alpha_composite(part, (0, y))
        label(everything, 1810, y, text)
        y += part.height
    everything.crop((0, 0, 2100, y)).save(folder / "preview.png")
