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
| `wiki/data/mod.json` | Spells, wands, items, trades, commands, mana, karma and titles. Written by `./gradlew :neoforge:runData`, so don't edit it |
| `common/src/generated/resources` | Names, recipes and item models |
| `common/src/main/resources` | Textures and the Diagon Alley placement |
| `wiki/icons` | The icon for an item with a 3D model, used in place of its texture. See [wands.md](wands.md) |
| `gradle.properties`, `CHANGELOG.md`, `docs/design/roadmap.md` | Versions and the roadmap page |

## The words

The text for each spell is in `wiki/data/spells.json`. A number is written as a placeholder such as `{DAMAGE}`, and the builder fills it from that spell's `values` in `mod.json`. The other page text is in `tools/wiki/build.py`.

The builder stops if a spell or command has no text, a placeholder is unknown, or the shops in Diagon Alley change. When you change what a spell does, read its text again: the builder can't check that.

The site isn't online yet. That is issue #29.
