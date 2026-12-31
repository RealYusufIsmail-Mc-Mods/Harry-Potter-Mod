#!/usr/bin/env python3
"""Build the player wiki into build/wiki from the mod's own files."""

import html
import json
import re
import shutil
import struct
import sys
from pathlib import Path

ROOT = Path(__file__).resolve().parents[2]
OUT = ROOT / "build" / "wiki"
MOD = "harrypottermod"
JAVA = ROOT / "common/src/main/java/io/github/realyusufismail/harrypotter"
GENERATED = ROOT / "common/src/generated/resources"
RESOURCES = ROOT / "common/src/main/resources"
CURSEFORGE = "https://www.curseforge.com/minecraft/mc-mods/harrypotter-mod"
SITE = "Harry Potter Mod wiki"
NOTICE = (
    "An unofficial fan project. It is not affiliated with or endorsed by J.K. Rowling, "
    "Warner Bros., Mojang or Microsoft."
)

NAV = [
    ("getting-started.html", "Getting started"),
    ("spells/index.html", "Spells"),
    ("wands.html", "Wands"),
    ("mana-and-karma.html", "Mana and karma"),
    ("duels.html", "Duels"),
    ("leaky-cauldron.html", "The Leaky Cauldron"),
    ("diagon-alley.html", "Diagon Alley"),
    ("advancements.html", "Advancements"),
    ("items.html", "Items"),
    ("recipes.html", "Recipes"),
    ("commands.html", "Commands"),
    ("roadmap.html", "Roadmap"),
]

VANILLA_NAMES = {
    "minecraft:axolotl_bucket": "Bucket of axolotl",
    "minecraft:cod_bucket": "Bucket of cod",
    "minecraft:leather_chestplate": "Leather tunic",
    "minecraft:leather_helmet": "Leather cap",
    "minecraft:leather_leggings": "Leather trousers",
    "minecraft:map": "Empty map",
    "minecraft:tropical_fish_bucket": "Bucket of tropical fish",
    "minecraft:writable_book": "Book and quill",
}

LEVELS = {1: "Novice", 2: "Apprentice", 3: "Journeyman", 4: "Expert", 5: "Master"}

COMMANDS = {
    "/diagonalley": "Takes you to Diagon Alley.",
    "/duel <player>": "Challenges a player to a duel.",
    "/duel accept": "Accepts the challenge sent to you.",
    "/duel decline": "Turns the challenge down.",
    "/duel forfeit": "Gives up. The other player wins.",
    "/handbook": "Opens the Wizard's Handbook where you left it.",
    "/handbook <page>": "Opens the handbook at a chapter or spell, from 0 to {LAST_PAGE}. 0 is the contents.",
    "/karma add <player> <amount>": "Adds to a player's karma. A minus number takes karma away.",
    "/karma get": "Shows your karma, the Unforgivable Curses you have used and your top health.",
    "/karma get <player>": "Shows the same for another player.",
    "/karma set <player> <amount>": "Sets a player's karma, from {KARMA_MIN} to {KARMA_MAX}. It does not give back lost health.",
    "/mana add <amount>": "Adds to your own mana.",
    "/mana check": "Shows your mana.",
    "/mana restore": "Fills your mana.",
    "/mana set <amount>": "Sets your own mana.",
    "/spell clear": "Makes you forget every spell, including Lumos and Nox.",
    "/spell forget <spell>": "Makes you forget one spell.",
    "/spell give <player> <spell>": "Teaches a spell to a player.",
    "/spell learn <spell>": "Teaches a spell to you.",
    "/spell list": "Lists the spells you know.",
    "/wizardstats": "Shows your title, spells cast, magic kills and duel record.",
}

SHOPS = {
    "Potage's Cauldrons": "Cauldrons and copper.",
    "Eeylops Owls": "Cages and perches. There are no owls yet.",
    "Flourish & Blotts": "Bookshelves and ladders.",
    "Madam Malkin's": "Robes in many colours.",
    "Ollivanders": "Stacks of wand boxes, and Mr. Ollivander.",
    "Quality Quidditch": "Broom racks. There are no brooms yet.",
    "Slug & Jiggers": "Shelves of potion ingredients.",
    "Scribbulus": "Paper, books and black candles.",
    "Owl Post": "Pigeonholes for the post.",
    "Apothecary": "Jars and herbs.",
    "Gambol & Japes": "Bright blocks, cakes and jack o'lanterns.",
    "Twilfitt's": "Robes on stands, and tall mirrors.",
    "Fortescue's Ices": "An ice cream counter and small tables.",
    "Wiseacre's": "Shelves of instruments.",
    "Magical Menagerie": "Cages. There are no animals yet.",
    "Obscurus Books": "Bookshelves.",
}


def read(path):
    return Path(path).read_text(encoding="utf-8")


def load_json(path):
    return json.loads(read(path))


def require(match, what):
    if not match:
        sys.exit(f"build.py: could not find {what}")
    return match


def esc(text):
    return html.escape(str(text), quote=True)


def number(value):
    return f"{value:g}" if value != int(value) else str(int(value))


def plural(value, unit):
    return f"{number(value)} {unit}{'' if value == 1 else 's'}"


def seconds(ticks):
    return plural(ticks / 20, "second")


def hearts(health):
    if health == 1:
        return "half a heart"
    return plural(health / 2, "heart")


def roman(value):
    return ["I", "II", "III", "IV", "V", "VI", "VII", "VIII", "IX", "X"][value - 1]


def spell_value(key, value):
    if key.endswith("_TICKS"):
        return seconds(value)
    if key.endswith("_SECONDS"):
        return plural(value, "second")
    if key.endswith("_AMPLIFIER") and value < 10:
        return f"level {roman(value + 1)}"
    if (key.endswith("DAMAGE") or key == "HEAL_AMOUNT") and value < 1000:
        return hearts(value)
    if key.endswith("RANGE") or key == "PLACE_DISTANCE":
        return plural(value, "block")
    if key == "REPAIR_AMOUNT":
        return number(value)
    sys.exit(f"build.py: no way to write {key}={value} for a player")


def fill(text, lookup, where):
    def swap(match):
        value = lookup(match.group(1))
        if value is None:
            sys.exit(f"build.py: unknown placeholder {match.group(0)} in {where}")
        return value

    return re.sub(r"\{([A-Za-z0-9_]+)\}", swap, text)


def title_case_id(item_id):
    return item_id.split(":")[1].replace("_", " ").capitalize()


def png_width(path):
    with open(path, "rb") as handle:
        return struct.unpack(">I", handle.read(24)[16:20])[0]


class Mod:
    def __init__(self):
        self.data = load_json(ROOT / "wiki/data/mod.json")
        self.prose = load_json(ROOT / "wiki/data/spells.json")
        self.lang = load_json(GENERATED / f"assets/{MOD}/lang/en_us.json")
        self.props = dict(
            line.split("=", 1)
            for line in read(ROOT / "gradle.properties").splitlines()
            if "=" in line and not line.startswith("#")
        )
        self.items = {item["id"]: item for item in self.data["items"]}
        self.spells = {spell["id"]: spell for spell in self.data["spells"]}
        self.wands = sorted(self.data["wands"], key=lambda wand: (wand["power"], wand["durability"]))
        self.books = {item["spell"]: item["id"] for item in self.data["items"] if "spell" in item}
        self.recipes = {
            path.stem: load_json(path)
            for path in sorted((GENERATED / f"data/{MOD}/recipe").glob("*.json"))
        }
        if set(self.prose) != set(self.spells):
            sys.exit(f"build.py: spells.json differs from mod.json: {set(self.prose) ^ set(self.spells)}")
        commands = {command["command"] for command in self.data["commands"]}
        if set(COMMANDS) != commands:
            sys.exit(f"build.py: command text differs from mod.json: {set(COMMANDS) ^ commands}")
        self.read_versions()
        self.read_street()
        self.read_java()

    def read_versions(self):
        changelog = read(ROOT / "CHANGELOG.md")
        entries = re.findall(r"^## \[([^\]]+)\] - (.+)$", changelog, re.MULTILINE)
        self.released = require(
            next((v for v, date in entries if date[:1].isdigit()), None), "a dated changelog entry"
        )
        self.version = self.props["mod_version"]
        self.unreleased = (self.version, "Unreleased") in entries
        if self.version not in dict(entries):
            self.version = self.released

    def read_street(self):
        self.street = load_json(RESOURCES / f"data/{MOD}/alley/street.json")
        self.shops = self.street["shops"]
        names = {shop["name"] for shop in self.shops}
        if names != set(SHOPS):
            sys.exit(f"build.py: the shops differ from street.json: {names ^ set(SHOPS)}")

    def read_java(self):
        self.spell_index_page = int(require(
            re.search(r"SPELL_INDEX_PAGE\s*=\s*(\d+)", read(JAVA / "items/HandbookPages.java")), "SPELL_INDEX_PAGE"
        ).group(1))

    def name(self, item_id):
        if not item_id.startswith(MOD):
            return VANILLA_NAMES.get(item_id, title_case_id(item_id))
        return self.lang[f"item.{MOD}.{item_id.split(':')[1]}"]

    def spell_name(self, spell_id):
        return self.lang[f"spell.{MOD}.{spell_id}"]

    def texture(self, item_id):
        model = load_json(GENERATED / f"assets/{MOD}/models/item/{item_id.split(':')[1]}.json")
        return model["textures"]["layer0"].split("/", 1)[1] + ".png"

    def trade_levels(self, item_id):
        return sorted({t["level"] for t in self.data["trades"] if t["result"]["item"] == item_id})

    def recipe_for(self, item_id):
        return next((key for key, r in self.recipes.items() if r["result"]["id"] == item_id), None)

    def sources(self, item_id):
        found = []
        if item_id in self.data["starter"]["items"]:
            found.append("start")
        if self.recipe_for(item_id):
            found.append("craft")
        if self.trade_levels(item_id):
            found.append("buy")
        return found


def short_source(sources, levels):
    if "start" in sources:
        return "From the start" + (", craft or buy" if "craft" in sources else "")
    words = []
    if "craft" in sources:
        words.append("Craft")
    if "buy" in sources:
        level = f" (level {', '.join(map(str, levels))})"
        words.append(("or buy" if words else "Buy") + level)
    return " ".join(words) or "Creative only"


def item_source(mod, item_id):
    return short_source(mod.sources(item_id), mod.trade_levels(item_id))


def spell_source(mod, spell_id):
    if spell_id in mod.data["starter"]["spells"]:
        return "From the start"
    source = item_source(mod, mod.books[spell_id])
    return "Creative or /spell give" if source == "Creative only" else source


def long_source(mod, up, spell_id=None, item_id=None):
    if spell_id in mod.data["starter"]["spells"]:
        return "You know it from the start."
    target = item_id or mod.books[spell_id]
    parts = []
    if "start" in mod.sources(target):
        parts.append("You start with one.")
    if mod.recipe_for(target):
        parts.append(f'<a href="{up}recipes.html#{mod.recipe_for(target)}">Craft it</a>.')
    levels = mod.trade_levels(target)
    if levels:
        names = " or ".join(f"{level} ({LEVELS[level]})" for level in levels)
        parts.append(f'<a href="{up}diagon-alley.html#trades">Buy it from a wandmaker</a> at level {names}.')
    if not parts:
        if spell_id:
            return "Only in Creative mode, or an operator can teach it with <code>/spell give</code>."
        return "Only in Creative mode for now."
    return " ".join(parts)


def layout(mod, path, title, body):
    up = "../" * path.count("/")
    links = []
    for target, label in NAV:
        current = ""
        if target == path:
            current = ' aria-current="page"'
        elif path.startswith("spells/") and target.startswith("spells/"):
            current = ' aria-current="true"'
        links.append(f'<li><a href="{up}{target}"{current}>{label}</a></li>')
    banner = ""
    if mod.unreleased:
        banner = (
            f'<p class="version">This wiki is for version {esc(mod.version)}, which is not out yet. '
            f"The version on CurseForge is older ({esc(mod.released)}) and differs.</p>"
        )
    home = ' aria-current="page"' if path == "index.html" else ""
    page_title = SITE if path == "index.html" else f"{title} | {SITE}"
    return f"""<!DOCTYPE html>
<html lang="en-GB">
<head>
<meta charset="utf-8">
<meta name="viewport" content="width=device-width, initial-scale=1">
<title>{esc(page_title)}</title>
<link rel="icon" href="{up}icon.png">
<link rel="stylesheet" href="{up}style.css">
<script src="{up}site.js" defer></script>
</head>
<body>
<a class="skip" href="#main">Skip to the page</a>
<header>
<a class="home" href="{up}index.html"{home}><img src="{up}icon.png" alt="" width="48" height="48"> {SITE}</a>
<nav aria-label="Wiki pages"><ul>{''.join(links)}</ul></nav>
</header>
<main id="main" tabindex="-1">
{banner}
{body}
</main>
<footer>
<p>{NOTICE}</p>
<p><a href="{CURSEFORGE}">Download the mod from CurseForge</a></p>
</footer>
</body>
</html>
"""


def table(headers, rows, caption, extra=""):
    head = "".join(f'<th scope="col" role="columnheader">{h}</th>' for h in headers)
    body = []
    for row in rows:
        attrs, cells = row if isinstance(row, tuple) else ("", row)
        tds = "".join(
            f'<td role="cell" data-label="{esc(headers[i])}">{cell}</td>' for i, cell in enumerate(cells)
        )
        body.append(f'<tr role="row"{attrs}>{tds}</tr>')
    return (
        f'<table role="table" class="ledger {extra}"><caption>{caption}</caption>'
        f'<thead role="rowgroup"><tr role="row">{head}</tr></thead>'
        f'<tbody role="rowgroup">{"".join(body)}</tbody></table>'
    )


def icon(mod, up, item_id, size=32):
    render = f"{item_id.split(':')[1]}.png"
    if (ROOT / "wiki/icons" / render).is_file():
        return f'<img class="render" src="{up}icons/{render}" width="{size}" height="{size}" alt="">'
    texture = mod.texture(item_id)
    width = png_width(RESOURCES / f"assets/{MOD}/textures/item/{texture}")
    scale = max(1, size // width)
    return (
        f'<img src="{up}textures/{texture}" width="{width * scale}" height="{width * scale}" alt="">'
    )


def filter_form(noun, types):
    options = "".join(f'<option value="{esc(value)}">{esc(label)}</option>' for value, label in types)
    return (
        '<form class="filter" role="search" hidden>'
        '<label>Name <input type="search" name="name" autocomplete="off"></label>'
        f'<label>Type <select name="type"><option value="">All types</option>{options}</select></label>'
        f'<p role="status" data-noun="{noun}"></p></form>'
    )


def spell_stack(mod, up, caption):
    rows = []
    for spell in mod.spells.values():
        name = mod.spell_name(spell["id"])
        attrs = f' class="box {spell["type"]}" data-name="{esc(name.lower())}" data-type="{spell["type"]}"'
        rows.append(
            (
                attrs,
                [
                    f'<a class="label" href="{up}spells/{spell["id"]}.html">{esc(name)}</a>',
                    spell["type"].capitalize(),
                    str(spell["mana"]),
                    seconds(spell["cooldownTicks"]),
                    spell_source(mod, spell["id"]),
                ],
            )
        )
    return table(["Spell", "Type", "Mana", "Cooldown", "How to get it"], rows, caption, "stack")


def home_page(mod):
    sections = [
        ("getting-started.html", "Getting started", "What you start with and how to cast."),
        ("wands.html", "Wands", "Seven wands and what each one changes."),
        ("mana-and-karma.html", "Mana and karma", "What spells cost, and what dark magic costs you."),
        ("duels.html", "Duels", "Fight another player and earn a title."),
        ("leaky-cauldron.html", "The Leaky Cauldron", "The pub in villages, and Tom the landlord."),
        ("diagon-alley.html", "Diagon Alley", "The street, Mr. Ollivander and wandmaker trades."),
        ("advancements.html", "Advancements", "What to try next, and what it earns you."),
    ]
    links = "".join(f'<li><a href="{href}">{name}</a> {text}</li>' for href, name, text in sections)
    return f"""<h1>{SITE}</h1>
<p>A Minecraft {mod.props['minecraft_version']} mod with wands, {len(mod.spells)} spells, duels and Diagon Alley. Pick a spell, or start with <a href="getting-started.html">the basics</a>.</p>
{spell_stack(mod, '', 'Every spell')}
<h2>The rest of the wiki</h2>
<ul class="plain">{links}</ul>"""


def spells_page(mod):
    types = sorted({spell["type"] for spell in mod.spells.values()})
    return f"""<h1>Spells</h1>
<p>Most spells that hit creatures pick the nearest one roughly where you are looking. That can be a friend or a pet. Avada Kedavra is different: you have to aim it. Walls block spells.</p>
<p>Spells that work on blocks only reach as far as your hand does. Right-clicking a door, chest or other block you can use by hand uses the block, not the spell.</p>
<p>A cast that fails costs nothing. Each spell has its own cooldown.</p>
{filter_form('spells', [(t, t.capitalize()) for t in types])}
{spell_stack(mod, '../', 'Every spell')}"""


def power_values(mod, spell, power):
    values = spell["values"]
    ticks = lambda key: seconds(max(1, int(values[key] * power + 0.5)))
    health = lambda key: hearts(round(values[key] * power, 2))
    rows = {
        "aparecium": lambda: f"Lasts {ticks('EFFECT_DURATION_TICKS')}",
        "episkey": lambda: f"Heals {health('HEAL_AMOUNT')}, regeneration {ticks('REGEN_DURATION_TICKS')}",
        "incendio": lambda: f"{health('FIRE_DAMAGE')} damage, burns {plural(values['FIRE_DURATION_SECONDS'] * power, 'second')}",
        "lumos_solem": lambda: f"Burns {plural(values['FIRE_DURATION_SECONDS'] * power, 'second')}",
        "obliviate": lambda: f"Lasts {ticks('EFFECT_DURATION_TICKS')}, blindness {ticks('BLINDNESS_DURATION_TICKS')}",
        "petrificus_totalus": lambda: f"Holds {ticks('BIND_DURATION_TICKS')}, blindness {ticks('BLINDNESS_DURATION_TICKS')}",
        "protego": lambda: f"Lasts {ticks('SHIELD_DURATION_TICKS')}",
        "reducto": lambda: f"{health('DAMAGE')} damage",
        "sectumsempra": lambda: f"{health('INITIAL_DAMAGE')} damage, bleeds {ticks('BLEED_DURATION_TICKS')}",
        "stupefy": lambda: f"{health('DAMAGE')} damage, stuns {ticks('STUN_DURATION_TICKS')}",
        "wingardium_leviosa": lambda: f"Lifts {ticks('LEVITATION_DURATION_TICKS')}",
    }
    if spell["id"] not in rows:
        sys.exit(f"build.py: {spell['id']} uses wand power but has no row for the wand table")
    return rows[spell["id"]]()


def powers(mod):
    grouped = {}
    for wand in mod.wands:
        grouped.setdefault(wand["power"], []).append(mod.name(wand["id"]))
    return sorted(grouped.items())


def prose_lookup(mod, spell):
    karma = mod.data["karma"]
    changes = {entry["spell"]: -entry["change"] for entry in karma["changes"]}
    extra = {
        "KARMA_LOSS": lambda: str(changes[spell["id"]]),
        "HEALTH_LOSS": lambda: hearts(karma["healthLostPerUnforgivableCurse"]),
        "LOWEST_HEALTH": lambda: hearts(karma["minMaxHealth"]),
        "WAND_LOSS": lambda: {2: "half"}.get(spell["values"]["WAND_DURABILITY_DIVISOR"]),
    }

    def lookup(key):
        if key in spell["values"]:
            return spell_value(key, spell["values"][key])
        return extra[key]() if key in extra else None

    return lookup


def spell_page(mod, spell, previous, following):
    spell_id = spell["id"]
    name = mod.spell_name(spell_id)
    lookup = prose_lookup(mod, spell)
    paragraphs = "".join(
        f"<p>{esc(fill(text, lookup, f'spells.json {spell_id}'))}</p>" for text in mod.prose[spell_id]
    )
    facts = [
        ("Type", spell["type"].capitalize()),
        ("Mana", str(spell["mana"])),
        ("Cooldown", seconds(spell["cooldownTicks"])),
        ("Wand power", "Changes it" if spell["usesWandPower"] else "Makes no difference"),
        ("How to get it", long_source(mod, "../", spell_id=spell_id)),
    ]
    if spell_id in mod.books:
        book = mod.books[spell_id]
        facts.append(("Book", f"{icon(mod, '../', book)} {esc(mod.name(book))}"))
    terms = "".join(f"<div><dt>{term}</dt><dd>{value}</dd></div>" for term, value in facts)
    note = wand_table = ""
    if spell["usesWandPower"]:
        note = '<p class="note">The numbers in the text are at 100% wand power. No wand is exactly 100%, so look at the table for yours.</p>'
        rows = [
            [f"{number(power * 100)}%: {esc(', '.join(names))}", power_values(mod, spell, power)]
            for power, names in powers(mod)
        ]
        wand_table = "<h2>With each wand</h2>" + table(["Wand", "What happens"], rows, f"{esc(name)} by wand")
    return f"""<div class="end {spell['type']}"><h1 class="label">{esc(name)}</h1><p>{spell['type'].capitalize()}</p></div>
<dl class="facts">{terms}</dl>
{note}
{paragraphs}
{wand_table}
<nav class="steps" aria-label="More spells">
<a href="{previous}.html">Previous: {esc(mod.spell_name(previous))}</a>
<a href="{following}.html">Next: {esc(mod.spell_name(following))}</a>
</nav>"""


def wands_page(mod):
    rows = []
    for wand in mod.wands:
        rows.append(
            (
                ' class="box wand"',
                [
                    f'<span class="label">{icon(mod, "", wand["id"])} {esc(mod.name(wand["id"]))}</span>',
                    esc(wand["core"]),
                    f"{number(wand['power'] * 100)}%",
                    str(wand["durability"]),
                    item_source(mod, wand["id"]),
                ],
            )
        )
    levels = powers(mod)
    headers = ["Spell"] + [f"{number(power * 100)}%" for power, _ in levels]
    grid = [
        [f'<a href="spells/{s["id"]}.html">{esc(mod.spell_name(s["id"]))}</a>']
        + [power_values(mod, s, power) for power, _ in levels]
        for s in mod.spells.values()
        if s["usesWandPower"]
    ]
    key = "".join(f"<li><strong>{number(p * 100)}%</strong> {esc(', '.join(n))}</li>" for p, n in levels)
    return f"""<h1>Wands</h1>
<p>You need a wand to cast. Every cast that works uses 1 durability, so the durability is how many casts a new wand has. Creative mode does not wear wands.</p>
{table(["Wand", "Core", "Power", "Durability", "How to get it"], rows, "All wands", "stack")}
<p>The level is the wandmaker's level. See <a href="diagon-alley.html#trades">wandmaker trades</a> for prices.</p>
<h2 id="power">What wand power changes</h2>
<p>Power changes the damage, healing and time of these spells. It does not change mana, cooldown or range, and it does nothing for the other spells.</p>
<ul class="plain">{key}</ul>
{table(headers, grid, "Spells by wand power", "power")}"""


def mana_page(mod):
    mana, karma = mod.data["mana"], mod.data["karma"]
    regen = mana["regenPerSecond"]
    normal = regen["base"] + regen["standingBonus"]
    food = mana["wellFedAboveFoodLevel"]
    rows = [
        ["Normally", f"{number(normal)} a second"],
        ["While sprinting", f"{number(normal + regen['sprintingChange'])} a second"],
        [f"Hunger above {food} points ({number(food / 2)} drumsticks)", f"{number(regen['wellFedBonus'])} more a second"],
        ["With the Regeneration effect", f"{number(regen['regenerationEffectBonus'])} more a second"],
    ]
    potions = [
        [f"{icon(mod, '', p['id'])} {esc(mod.name(p['id']))}", f"{p['manaRestored']} mana", item_source(mod, p["id"])]
        for p in mod.data["potions"]
    ]
    changes = [
        [f'<a href="spells/{c["spell"]}.html">{esc(mod.spell_name(c["spell"]))}</a>', str(c["change"])]
        for c in karma["changes"]
    ]
    return f"""<h1>Mana and karma</h1>
<h2 id="mana">Mana</h2>
<p>You can hold {mana['max']} mana. Each spell costs some of it, and it comes back on its own. It fills up when you respawn. In Creative mode spells cost nothing. A cast that fails costs nothing.</p>
{table(["When", "Mana you get back"], rows, "How fast mana returns")}
<h2 id="potions">Mana potions</h2>
<p>Right-click to drink one. You cannot drink one when your mana is full.</p>
{table(["Potion", "Gives back", "How to get it"], potions, "Mana potions")}
<h2 id="karma">Karma</h2>
<p>Karma starts at 0 and stays between {karma['min']} and {karma['max']}. In play it only goes down. Nothing raises it except the <code>/karma</code> command.</p>
<p>At {karma['darkWizardAtOrBelow']} or lower you are called a Dark Wizard. At {karma['lightWizardAtOrAbove']} or higher you are a Light Wizard. Karma does nothing else yet. <code>/karma get</code> shows yours.</p>
{table(["Spell", "Karma"], changes, "What dark magic costs")}
<h2 id="health">Losing health for good</h2>
<p>Each Avada Kedavra takes {hearts(karma['healthLostPerUnforgivableCurse'])} from your top health for good. You start with {hearts(karma['baseMaxHealth'])}, and it cannot go below {hearts(karma['minMaxHealth'])}. It also <a href="spells/avada_kedavra.html">damages your wand</a>.</p>"""


def duels_page(mod):
    titles = [[t["name"], str(t["spellsCast"]), str(t["duelsWon"])] for t in mod.data["titles"]]
    return f"""<h1>Duels</h1>
<h2>Starting a duel</h2>
<p>Type <code>/duel</code> and then the other player's name. They answer with <code>/duel accept</code> or <code>/duel decline</code>. You must both be online and alive, and neither of you can already be in a duel. A player can only have one challenge waiting for an answer.</p>
<h2>Winning and losing</h2>
<p>A duel is an ordinary fight. Nothing protects you or heals you afterwards, and if you die you drop your things as you normally would.</p>
<ul>
<li>If you die in any way, you lose, even if the other player did not do it.</li>
<li>If you leave the game, you lose.</li>
<li><code>/duel forfeit</code> gives up, and you lose.</li>
<li>If the server stops, nobody gets a loss.</li>
</ul>
<h2 id="titles">Wizard titles</h2>
<p>You get the highest title whose two numbers you have both reached. <code>/wizardstats</code> shows your title and your record.</p>
{table(["Title", "Spells cast", "Duels won"], titles, "Wizard titles")}"""


def pub_page():
    return """<h1>The Leaky Cauldron</h1>
<p>An old pub with a bar, a fire and two beds upstairs.</p>
<h2 id="find">Finding it</h2>
<p>About half of all villages have one, in plains, desert, savanna, snowy and taiga villages. Look at the ends of the streets for red bricks and a cauldron over the door. A village never has more than one, and abandoned villages have none.</p>
<p>It only appears in villages that have not been generated yet. In an old world you must explore somewhere new.</p>
<h2 id="tom">Tom</h2>
<p>Tom is the landlord. He stands at the bar and does not trade. Right-click him to hear a hint about what to do next. It depends on whether you have a wand and which spells you know.</p>
<p>He goes back to his bar if something moves him away. If he dies, he comes back after about a minute, once you are near the pub.</p>
<h2 id="yard">The yard</h2>
<p>The back door leads to a small yard with a bin and a brick wall. The wall hides the way to <a href="diagon-alley.html">Diagon Alley</a>.</p>
<ol>
<li>Hold any wand and face the wall.</li>
<li>Find the brick three up and two across from the bin.</li>
<li>Right-click it. The bricks fold away into an arch.</li>
<li>Walk through.</li>
</ol>
<p>The arch stays open for about 10 seconds. Right-click the brick again to keep it open or to open it again. Do not sneak, because that opens the spell selector.</p>
<p>If you have no wand with you, right-click Tom. He comes out and opens the wall for you.</p>
<p>Do not break the arch or that brick. They cannot be put back, and that wall will not open again. You can still use another pub or <code>/diagonalley</code>.</p>"""


def slug(name):
    return name.lower().replace("'", "").replace("&", "and").replace(" ", "_")


def diagon_page(mod):
    low, high = mod.street["bounds"]["min"], mod.street["bounds"]["max"]
    middle = mod.street["arch"]["cell"][0]
    shops = [
        [
            esc(shop["name"]),
            "West" if shop["door"][0] < middle else "East",
            "Yes" if shop["upstairs"] else "No",
            esc(SHOPS[shop["name"]]),
        ]
        for shop in mod.shops
    ]
    trades = []
    for level, level_name in LEVELS.items():
        rows = []
        for trade in (t for t in mod.data["trades"] if t["level"] == level):
            result = trade["result"]["item"]
            if result.startswith(MOD):
                sells = f"{icon(mod, '', result)} {esc(mod.name(result))}"
            elif result == "minecraft:enchanted_book":
                sells = "Enchanted book with no enchantment (no special use yet)"
            elif result == "minecraft:book":
                sells = "Plain book (no special use yet)"
            else:
                sys.exit(f"build.py: no words for a trade that sells {result}")
            price = " and ".join(
                plural(cost["count"], title_case_id(cost["item"]).lower()) for cost in trade["costs"]
            )
            rows.append([sells, price, str(trade["maxUses"])])
        trades.append(table(["Sells", "Price", "Times before restock"], rows, f"Level {level}: {level_name}", "trades"))
    counters = []
    for shop in mod.shops:
        offers = mod.data["shops"].get(slug(shop["name"]))
        if offers is None:
            continue
        rows = []
        for offer in offers:
            result, cost = offer["result"], offer["cost"]
            what = mod.name(result["item"])
            if "colour" in offer:
                what = f"{offer['colour'].replace('_', ' ').capitalize()} {what.lower()}"
            if result["count"] > 1:
                what = f"{result['count']} × {what}"
            price = plural(cost["count"], title_case_id(cost["item"]).lower())
            rows.append([esc(what), price, str(offer["maxUses"])])
        keeper = mod.lang[f"entity.{MOD}.wizard.{slug(shop['name'])}"]
        caption = esc(shop["name"] if keeper.startswith(shop["name"]) else f"{shop['name']}: {keeper}")
        counters.append(table(["Sells", "Price", "Times before restock"], rows, caption, "trades"))
    job = " or ".join(title_case_id(b).lower() for b in mod.data["wandmaker"]["jobBlocks"])
    return f"""<h1>Diagon Alley</h1>
<p>A crooked street of {len(mod.shops)} shops, about {high[2] - low[2] + 1} blocks long and {high[0] - low[0] + 1} wide. Halfway along it opens into a square with a fountain and market stalls. Gringotts, the white bank, stands at the far end.</p>
<h2 id="find">Finding it</h2>
<p>There is one Diagon Alley in each world, and it is hidden. Everyone on a server meets in the same street.</p>
<p>The way in is behind <a href="leaky-cauldron.html#yard">the Leaky Cauldron</a>. Every pub leads to the same street. <code>/diagonalley</code> also takes you there, and it works in old worlds too.</p>
<p>In older versions the street was built out in the world. If you already have one, it stays, but new ones no longer appear.</p>
<p>If you visited the hidden street before 0.2.0, the new one takes its place when the world starts. Mr. Ollivander keeps his trades. Dropped items and what was in chests move to the arch. Anything else built there is removed.</p>
<h2 id="back">Going back</h2>
<p>Walk back through the arch you arrived by. You come out where you came in. That is the yard of the pub, or the place where you typed the command.</p>
<h2 id="rules">What you can do there</h2>
<p>Magic protects the street. You cannot break or place blocks, and monsters do not appear. Nobody who works or shops there can be hurt. Server operators in Creative mode can still build.</p>
<h2 id="people">Witches and wizards</h2>
<p>Witches and wizards in robes and pointed hats walk the street while you are there. They come out of the shops and from beside the arch, stop to look in windows and go in again through a door.</p>
<h2 id="shops">The shops</h2>
<p>Every shop has someone behind the counter. Right-click them to trade. Every shop has its name on a board over its window and a painted sign that hangs below it.</p>
<p>Gringotts' doors are shut, and the way to Knockturn Alley off the square is boarded up.</p>
{table(["Shop", "Side", "Upstairs", "Inside"], shops, "Shops on the street, from the arch")}
<h2 id="sells">Who sells what</h2>
<p>Shopkeepers take emeralds. Like a villager, they restock what has sold out up to twice a day. Mr. Ollivander sells wandmaker trades, below.</p>
{''.join(counters)}
<h2 id="ollivander">Mr. Ollivander</h2>
<p>He is a level 5 wandmaker, so he only has master trades: two of the ones in the level 5 table, picked at random.</p>
<h2 id="wandmaker">Make your own wandmaker</h2>
<p>Put an {job} near a villager who has no job. The villager becomes a wandmaker.</p>
<h2 id="trades">Wandmaker trades</h2>
<p>Each time a wandmaker reaches a level, it gets two trades picked at random from that level's table. You will not get every trade from one villager.</p>
{''.join(trades)}"""


def advancements_page(mod):
    advancements = {
        key: load_json(GENERATED / f"data/{MOD}/advancement/{key.split(':')[1]}.json")
        for key in mod.data["advancements"]
    }
    titles = {key: mod.lang[a["display"]["title"]["translate"]] for key, a in advancements.items()}
    rows = []
    for key, advancement in advancements.items():
        display = advancement["display"]
        task = mod.lang[display["description"]["translate"]]
        if display.get("hidden"):
            task += " (hidden in the game until you earn it)"
        experience = advancement.get("rewards", {}).get("experience")
        rows.append(
            [
                f'{icon(mod, "", display["icon"]["id"])} {esc(titles[key])}',
                esc(task),
                esc(titles[advancement["parent"]]) if "parent" in advancement else "The first one",
                display.get("frame", "task").capitalize(),
                f"{experience} experience" if experience else "None",
            ]
        )
    return f"""<h1>Advancements</h1>
<p>The mod has its own tab of {len(rows)} advancements. Press L in the game to see it. The tab appears once you have the Wizard's Handbook.</p>
<p>You cannot earn them while spectating. If your world is older than these, the spells you already know count when you next join.</p>
{table(["Advancement", "What to do", "Comes after", "Kind", "Reward"], rows, "All advancements", "stack")}"""


def items_page(mod):
    kinds = []
    for item_id, item in mod.items.items():
        if "spell" in item:
            kind = "book"
        elif any(w["id"] == item_id for w in mod.wands):
            kind = "wand"
        elif any(p["id"] == item_id for p in mod.data["potions"]):
            kind = "potion"
        else:
            kind = "other"
        kinds.append((item_id, item, kind))
    labels = {"wand": "Wand", "book": "Spell book", "potion": "Potion", "other": "Other"}
    pages = {"wand": "wands.html", "potion": "mana-and-karma.html#potions", "other": "getting-started.html"}
    rows = []
    for item_id, item, kind in sorted(kinds, key=lambda k: (list(labels).index(k[2]), mod.name(k[0]))):
        name = mod.name(item_id)
        link = f"spells/{item['spell']}.html" if "spell" in item else pages[kind]
        attrs = f' data-name="{esc(name.lower())}" data-type="{kind}"'
        rows.append(
            (
                attrs,
                [
                    f'{icon(mod, "", item_id)} <a href="{link}">{esc(name)}</a>',
                    labels[kind],
                    str(item["maxStackSize"]),
                    item_source(mod, item_id),
                ],
            )
        )
    return f"""<h1>Items</h1>
<p>Everything the mod adds that you can hold. All of it is in the Harry Potter Magic tab in Creative mode.</p>
{filter_form('items', list(labels.items()))}
{table(["Item", "Type", "Stacks to", "How to get it"], rows, "All items")}"""


def recipe_cells(recipe):
    if recipe["type"] == "minecraft:crafting_shaped":
        pattern = [row.ljust(3) for row in recipe["pattern"]]
        pattern += ["   "] * (3 - len(pattern))
        return [recipe["key"][c]["item"] if c != " " else None for row in pattern for c in row]
    if recipe["type"] == "minecraft:crafting_shapeless":
        items = [i["item"] for i in recipe["ingredients"]]
        return items + [None] * (9 - len(items))
    sys.exit(f"build.py: cannot draw a {recipe['type']} recipe")


def recipes_page(mod):
    def cell(item_id):
        if item_id is None:
            return "<td></td>"
        if item_id.startswith(MOD):
            return f'<td>{icon(mod, "", item_id, 48)}<span class="hidden">{esc(mod.name(item_id))}</span></td>'
        return f"<td>{esc(mod.name(item_id))}</td>"

    blocks = []
    for key, recipe in mod.recipes.items():
        cells = recipe_cells(recipe)
        rows = "".join(f"<tr>{''.join(cell(c) for c in cells[i:i + 3])}</tr>" for i in (0, 3, 6))
        result = recipe["result"]["id"]
        name = mod.name(result)
        shape = "In any order." if recipe["type"].endswith("shapeless") else "In this shape."
        counts = {}
        for item_id in filter(None, cells):
            counts[item_id] = counts.get(item_id, 0) + 1
        needs = ", ".join(f"{n} × {mod.name(i).lower()}" for i, n in counts.items())
        blocks.append(
            f'<section id="{key}"><h2>{esc(name)}</h2><p>{shape} You need: {esc(needs)}.</p>'
            f'<div class="recipe"><table class="grid" aria-label="Crafting grid for {esc(name)}">{rows}</table>'
            f'<span aria-hidden="true">&#8594;</span><figure>{icon(mod, "", result, 64)}'
            f"<figcaption>{recipe['result']['count']} {esc(name)}</figcaption></figure></div></section>"
        )
    return f"""<h1>Recipes</h1>
<p>Use a crafting table. These are the only {len(mod.recipes)} recipes the mod has.</p>
{''.join(blocks)}"""


def commands_page(mod):
    words = {
        "LAST_PAGE": str(mod.spell_index_page + len(mod.spells)),
        "KARMA_MIN": str(mod.data["karma"]["min"]),
        "KARMA_MAX": str(mod.data["karma"]["max"]),
    }
    rows = [
        [
            f"<code>{esc(c['command'])}</code>",
            "Everyone" if c["permissionLevel"] == 0 else "Operators",
            esc(fill(COMMANDS[c["command"]], words.get, c["command"])),
        ]
        for c in mod.data["commands"]
    ]
    ids = ", ".join(f"<code>{spell_id}</code>" for spell_id in mod.spells)
    return f"""<h1>Commands</h1>
<p>Operators means server operators, or a single player world with cheats on.</p>
{table(["Command", "Who", "What it does"], rows, "All commands")}
<h2 id="spell-names">Spell names for commands</h2>
<p>Where a command asks for a spell, type one of these: {ids}.</p>"""


def getting_started_page(mod):
    starter = mod.data["starter"]
    items = "".join(f"<li>{icon(mod, '', i)} {esc(mod.name(i))}</li>" for i in starter["items"])
    spells = " and ".join(mod.spell_name(s) for s in starter["spells"])
    props = mod.props
    controls = [
        ["Right-click with a wand", "Cast the selected spell"],
        ["Shift + right-click with a wand", "Open the spell selector"],
        ["Right-click with a spell book", "Learn its spell"],
        ["Right-click with the handbook", "Open the guide book"],
    ]
    loaders = [
        ["NeoForge", esc(props["neo_version"]), "Nothing else"],
        ["Fabric", esc(props["fabric_loader_version"]) + " (loader)", f"Fabric API {esc(props['fabric_version'])}"],
        ["Forge", esc(props["forge_version"]), "Nothing else"],
    ]
    return f"""<h1>Getting started</h1>
<h2 id="install">Install</h2>
<p>You need Minecraft {esc(props['minecraft_version'])} and one of these. The <a href="{CURSEFORGE}">download is on CurseForge</a>.</p>
{table(["Loader", "Built with", "Also needs"], loaders, f"Version {esc(mod.version)}")}
<p>The light from Lumos works with Sodium, Iris and shader packs on Fabric and NeoForge. On NeoForge, Sodium 0.8.15 needs NeoForge 21.1.262 or newer.</p>
<h2 id="start">What you start with</h2>
<ul class="plain">{items}</ul>
<p>You also know {spells}, and {mod.spell_name(starter['selectedSpell'])} is already selected.</p>
<h2 id="controls">Controls</h2>
{table(["Do this", "To"], controls, "Controls")}
<p>Right-clicking a door, chest or other block you can use by hand uses the block instead of casting.</p>
<h2 id="learn">Learning more spells</h2>
<p>Right-click with a spell book to learn its spell. The book is used up, except in Creative mode. Only <a href="recipes.html">some books can be crafted</a> or <a href="diagon-alley.html#trades">bought</a>. The <a href="spells/index.html">spell list</a> shows how to get each one.</p>
<h2 id="wand">Looking after your wand</h2>
<p>Each cast wears your wand a little. When it breaks, you can <a href="recipes.html#basic_wand">craft a new Basic Wand</a>, or buy a better one.</p>"""


def inline(text):
    text = re.sub(r"\[([^\]]+)\]\([^)]+\)", r"\1", text)
    text = esc(text)
    return re.sub(r"`([^`]+)`", r"<code>\1</code>", text)


def roadmap_page(mod):
    rows, sections, section = [], {}, None
    for line in read(ROOT / "docs/design/roadmap.md").splitlines():
        line = re.sub(r"\s*\(#\d+\)|, listed below", "", line)
        if line.startswith("|") and not set(line) <= set("|-: "):
            rows.append([inline(cell.strip()) for cell in line.strip("|").split("|")])
        elif line.startswith("## "):
            section = line[3:]
            sections[section] = []
        elif line.startswith("- ") and section:
            sections[section].append(re.sub(r"^- (\[.\] )?", "", line))
    planned = {row[0] for row in rows if row[1] == "Planned"}
    shown = [
        f"<h2>{inline(title)}</h2>{bullets(entry for entry in entries if entry != 'Release')}"
        for title, entries in sections.items()
        if title.split(":")[0] in planned or title.startswith("Ideas")
    ]
    changes = require(
        re.search(rf"^## \[{re.escape(mod.version)}\].*?\n(.*?)(?=^---|^## |\Z)", read(ROOT / "CHANGELOG.md"), re.MULTILINE | re.DOTALL),
        f"CHANGELOG section {mod.version}",
    ).group(1)
    groups = re.findall(r"^### (.+)\n((?:.*\n)*?)(?=^### |\Z)", changes, re.MULTILINE)
    notes = "".join(
        f"<h3>{inline(title)}</h3>{bullets(line[2:] for line in body.splitlines() if line.startswith('- '))}"
        for title, body in groups
    )
    return f"""<h1>Roadmap</h1>
<p>What each version is about. Plans can change, and there are no dates.</p>
{table(rows[0], rows[1:], "Versions")}
<h2>What changes in {esc(mod.version)}</h2>
{notes}
{"".join(shown)}"""


def bullets(entries):
    return f"<ul>{''.join(f'<li>{inline(entry)}</li>' for entry in entries)}</ul>"


def build():
    mod = Mod()
    shutil.rmtree(OUT, ignore_errors=True)
    (OUT / "spells").mkdir(parents=True)
    for name in ("style.css", "site.js", "icon.png"):
        shutil.copy(ROOT / "wiki" / name, OUT / name)
    shutil.copytree(ROOT / "wiki/fonts", OUT / "fonts")
    shutil.copytree(ROOT / "wiki/icons", OUT / "icons")
    shutil.copytree(RESOURCES / f"assets/{MOD}/textures/item", OUT / "textures")

    pages = {
        "index.html": (SITE, home_page(mod)),
        "getting-started.html": ("Getting started", getting_started_page(mod)),
        "spells/index.html": ("Spells", spells_page(mod)),
        "wands.html": ("Wands", wands_page(mod)),
        "mana-and-karma.html": ("Mana and karma", mana_page(mod)),
        "duels.html": ("Duels", duels_page(mod)),
        "leaky-cauldron.html": ("The Leaky Cauldron", pub_page()),
        "diagon-alley.html": ("Diagon Alley", diagon_page(mod)),
        "advancements.html": ("Advancements", advancements_page(mod)),
        "items.html": ("Items", items_page(mod)),
        "recipes.html": ("Recipes", recipes_page(mod)),
        "commands.html": ("Commands", commands_page(mod)),
        "roadmap.html": ("Roadmap", roadmap_page(mod)),
    }
    order = list(mod.spells)
    for index, spell_id in enumerate(order):
        body = spell_page(mod, mod.spells[spell_id], order[index - 1], order[(index + 1) % len(order)])
        pages[f"spells/{spell_id}.html"] = (mod.spell_name(spell_id), body)
    for path, (title, body) in pages.items():
        (OUT / path).write_text(layout(mod, path, title, body), encoding="utf-8")
    print(f"Built {len(pages)} pages in {OUT.relative_to(ROOT)}")


if __name__ == "__main__":
    build()
