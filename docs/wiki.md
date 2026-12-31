# The player wiki

A static site in `build/wiki`, which git ignores. You need Python 3.9 or newer and nothing else.

```bash
python3 tools/wiki/build.py
python3 tools/wiki/check_links.py
```

Open `build/wiki/index.html` in a browser.

## Where the facts come from

| File | What it gives |
|---|---|
| `wiki/data/mod.json` | Spells, wands, items, trades, commands, mana, karma, titles and the order of the advancements. Written by `./gradlew :neoforge:runData`, so don't edit it |
| `common/src/generated/resources` | Names, recipes, item models and advancements |
| `common/src/main/resources` | Textures |
| `wiki/icons` | The icon for an item with a 3D model, used in place of its texture. See [wands.md](wands.md) |
| `gradle.properties`, `CHANGELOG.md`, `docs/design/roadmap.md` | Versions and the roadmap page |

## The words

The text for each spell is in `wiki/data/spells.json`. A number is written as a placeholder such as `{DAMAGE}`, and the builder fills it from that spell's `values` in `mod.json`. The other page text is in `tools/wiki/build.py`.

The builder stops if a spell or command has no text, a placeholder is unknown, or the shops in Diagon Alley change. When you change what a spell does, read its text again: the builder can't check that.

## Online

The wiki is at <https://realyusufismail-mc-mods.github.io/Harry-Potter-Mod/>. `.github/workflows/wiki.yml` builds it and puts it online each time a change to its files reaches `1.21.1`. To do it by hand, run the "Wiki" workflow on GitHub.

It always shows `1.21.1`. While that version isn't released, each page says so at the top. The version heading in `CHANGELOG.md` decides that: "Unreleased" shows the note, and a date removes it. Until the next version has a heading, the wiki stays on the released one.
