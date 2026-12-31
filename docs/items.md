# The flat items, the spell selector and the particles

A Python generator draws the spell books, mana potions, Wizard's Handbook, spell marks, selector art, handbook art, wand window panel, karma icons, mana bar, spell particles, Tom the barman's skin, the witches and wizards of Diagon Alley and the wandmaker's clothes. Change the generator, not the files it writes. The wands have their own generator, see [wands.md](wands.md).

```bash
python3 tools/items/generate.py
python3 -m unittest discover -s tools/items
```

You need Python 3.9 or newer, numpy and Pillow.

`item_data.py` holds the marks, colours and bottle shapes. `draw.py` turns them into pictures. Each picture has a fixed seed, so two runs give the same files.

## Files it owns

All under `common/src/main/resources/assets/harrypottermod/textures/`.

| File | What it is |
|---|---|
| `item/spell_book_<id>.png` | A 32x32 book |
| `item/<tier>_mana_potion.png`, `item/mana_potion.png`, `item/wizards_handbook.png` | 32x32 |
| `gui/sprites/spell/<id>.png` | A 16x16 mark |
| `gui/sprites/selector/<name>.png` and `.mcmeta` | Nine-slice parchment panel and slots |
| `gui/sprites/handbook/book.png` | 300x200, the open book |
| `gui/sprites/handbook/tab.png` and `tab_chosen.png` | 24x24 bookmarks down the left edge |
| `gui/sprites/handbook/scroll_thumb.png` | 4x8 nine-slice, the scroll mark |
| `gui/sprites/hint/panel.png` and `.mcmeta` | Nine-slice parchment for the wand window |
| `gui/karma_<good/neutral/evil>.png` | 9x9, used by the font in `assets/harrypottermod/font/karma.json` |
| `gui/mana_bar.png` | 61x9, the empty mana bar with its drop |
| `gui/mana_<fill/cost>.png` | 50x5, the mana inside it, and the part the chosen spell will use |
| `entity/tom.png` | 64x64, Tom's skin on the villager model. `tom.py` draws it |
| `entity/wizard/<look>.png` | 128x64, one for each look of a witch or wizard. `wizard.py` draws them on the model in `client/model/WizardModel.java`, and a test compares the two |
| `entity/villager/profession/wandmaker.png`, `entity/zombie_villager/profession/wandmaker.png` and `.mcmeta` | 64x64, drawn over the villager's own clothes, so every part of them has to be covered. `wandmaker.py` draws them |

The generator also owns `textures/particle/<name>_<frame>.png` and `assets/harrypottermod/particles/<name>.json`, which lists the frames of one particle type.

`build/items/preview.png` shows everything at several sizes, and `build/items/tom.png`, `wizards.png` and `wandmaker.png` show those skins folded onto the model. None of them are in Git.

## Rules

- A mark is a plain shape, drawn two pixels wide, so it can be read at half size. No two may differ only in colour. The test measures this.
- A book's leather is a muted form of its spell's colour. Its binding shows the kind of spell: charms have corner patches and ribbons, jinxes a strap, curses iron corners, the unforgivable curse iron bands, Protego an iron rim and Episkey cloth.
- Selector text must keep 4.5 to 1 contrast. The test reads the colours from `SpellSelectorScreen`.
- Handbook and wand window text must keep the same contrast. The test reads the inks from `HandbookScreen` and `WandHintOverlay`, and the text area from `handbook/HandbookLayout`.
- The selected row has a heavier frame, corner pieces and a bold name, so it doesn't rely on colour.

A new spell needs a mark, an ink colour and, if it has a book, a book entry.

## The arch bricks

`arch.py` writes what the brick wall behind the Leaky Cauldron looks like while it opens:

| File, under `common/src/main/resources/assets/harrypottermod/` | What it is |
|---|---|
| `textures/block/arch_haze.png` and `.mcmeta` | The warm haze behind an open cell, 8 frames of 16x16 that tile |
| `models/block/arch_bricks/<shape>_<folded>.json` | What is left of a brick at folding stage 1 to 3, with the haze behind it |
| `blockstates/arch_bricks.json` | A model for every state. Closed cells and the right brick use `minecraft:block/bricks` |

The models face north and the block state file turns them. A cell's name says which way its brick folds: the sides to their own side, the middle column up, the top corners into the corner. The names must match `ArchBricksBlock.Cell`.

## Particles

- The shapes are text drawings in `PARTICLES` in `item_data.py`. `draw.py` draws `glow` and `burst` itself.
- Most are 8x8. The sizes of the others are in `PARTICLE_SIZES` in `test_generate.py`.
- They are white or grey so that the game can tint them. A few have their own colours.
- A new type also needs a line in `core/init/HarryPotterParticles.java`. Each loader registers the whole list on the client.
- `client/effect/SpellEffects.java` says what each spell looks like. `SpellBeam` draws the beams from the `streak` picture.
