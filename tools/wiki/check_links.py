#!/usr/bin/env python3
"""Check the built wiki: every local link resolves and nothing in the data is missing."""

import json
import re
import sys
from html.parser import HTMLParser
from urllib.parse import unquote, urlsplit

from build import CURSEFORGE, GENERATED, MOD, NOTICE, OUT, ROOT


class Page(HTMLParser):
    def __init__(self, path):
        super().__init__()
        self.ids = set()
        self.links = []
        self.words = []
        self.feed(path.read_text(encoding="utf-8"))
        self.text = " ".join(" ".join(self.words).split())

    def handle_starttag(self, tag, attrs):
        attrs = dict(attrs)
        if "id" in attrs:
            self.ids.add(attrs["id"])
        for name in ("href", "src"):
            if attrs.get(name) is not None:
                self.links.append((tag, attrs[name]))

    def handle_data(self, data):
        self.words.append(data)


def check_target(pages, source, link, problems):
    parts = urlsplit(link)
    target = (source.parent / unquote(parts.path)).resolve() if parts.path else source
    where = source.relative_to(OUT)
    if not target.is_file():
        problems.append(f"{where}: broken link {link}")
    elif parts.fragment and (target not in pages or parts.fragment not in pages[target].ids):
        problems.append(f"{where}: missing anchor {link}")


def main():
    pages = {path.resolve(): Page(path) for path in sorted(OUT.rglob("*.html"))}
    if not pages:
        sys.exit(f"No pages in {OUT}. Run tools/wiki/build.py first.")
    problems = []

    for path, page in pages.items():
        where = path.relative_to(OUT.resolve())
        for tag, link in page.links:
            if urlsplit(link).scheme or link.startswith("//"):
                if tag != "a" or link != CURSEFORGE:
                    problems.append(f"{where}: unexpected outside address {link}")
                continue
            check_target(pages, path, link, problems)
        if NOTICE not in page.text:
            problems.append(f"{where}: no fan notice")
        for placeholder in re.findall(r"\{[A-Za-z0-9_]*\}", page.text):
            problems.append(f"{where}: unfilled placeholder {placeholder}")

    css = OUT / "style.css"
    for link in re.findall(r'url\("?([^")]+)"?\)', css.read_text(encoding="utf-8")):
        if not (OUT / link).is_file():
            problems.append(f"style.css: missing file {link}")

    data = json.loads((ROOT / "wiki/data/mod.json").read_text(encoding="utf-8"))
    lang = json.loads((GENERATED / f"assets/{MOD}/lang/en_us.json").read_text(encoding="utf-8"))
    site = " ".join(page.text for page in pages.values())
    wanted = [lang[f"spell.{MOD}.{spell['id']}"] for spell in data["spells"]]
    wanted += [lang[f"item.{MOD}.{item['id'].split(':')[1]}"] for item in data["items"]]
    wanted += [command["command"] for command in data["commands"]]
    problems += [f"not on the site: {text}" for text in wanted if text not in site]

    for spell in data["spells"]:
        if (OUT / "spells" / f"{spell['id']}.html").resolve() not in pages:
            problems.append(f"no page for spell {spell['id']}")
    recipes = pages.get((OUT / "recipes.html").resolve())
    for recipe in sorted((GENERATED / f"data/{MOD}/recipe").glob("*.json")):
        if recipes is None or recipe.stem not in recipes.ids:
            problems.append(f"recipe not on the recipes page: {recipe.stem}")

    for problem in problems:
        print(problem)
    links = sum(len(page.links) for page in pages.values())
    print(f"Checked {len(pages)} pages and {links} links: {len(problems)} problem(s)")
    sys.exit(1 if problems else 0)


if __name__ == "__main__":
    main()
