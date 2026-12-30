# Wands and textures

Status: agreed 30 December 2026. Steps 1 to 3 are built. Step 4 is not. The lore behind it is in [lore.md](lore.md).

## Today

Seven carved 3D wands, one for each row below. See [wands.md](../wands.md). They differ in shape, core, durability and power.

## Goal

A wand looks like a carved piece of wood in the hand, and each player's wand is their own.

## The look

- **3D models** with a grip, a shaft that narrows, and a tip. Rings, knots, twists or bark make each one different.
- **Natural and hand-made:** visible grain, worn edges, small bends. No gold trim or gems on ordinary wands.
- **A shape you can recognise** from two metres away.
- **The tip lights up** with Lumos and flashes with each spell's colour.

| Item today | Becomes | Shape |
|---|---|---|
| Basic Wand | Ash, unicorn hair. Second-hand | Pale, straight, chipped, thread around the grip |
| Apprentice Wand | Vine, dragon heartstring | Two living vine stems wound round each other |
| Phoenix Wand | Holly, phoenix feather | Reddish, rippled grip |
| Unicorn Wand | Willow, unicorn hair | Slim, pale, gently curved |
| Dragon Wand | Blackthorn, dragon heartstring | Dark, thorn stubs, heavy grip |
| Master Wand | Walnut, dragon heartstring | Smooth, dark, carved rings |
| Elder Wand | Elder, thestral tail hair, 15" | Long, grey, knots like berry clusters |

The item ids stay the same, because the mod is live on CurseForge and players own these.

## How to make them

- **Plain Minecraft item models**, built from thin boxes. Four boxes for each short section make an eight-sided shape that looks round. They need no extra library and work on all three loaders.
- **A Python generator** in `tools/`, like Ben 10's alien generator. It writes the models and 64x64 textures with wood grain and soft shadows, and draws a preview sheet, so a design can be judged without starting the game.
- **Edit the generator, not the images.**

The other flat items get the same treatment: spell books, handbook and mana potions. `tools/items` draws them, see [items.md](../items.md).

## Your own wand (second step)

Each wand stores its wood, core, length, flexibility and master.

- **Ollivander's shop:** you try wands. Wrong ones misfire, and the right one answers with sparks and light. It depends on the player and the world, so it can't be re-rolled.
- **Cores change how it plays:** unicorn is steady, dragon hits harder but can misfire, phoenix starts weak and grows. Woods give a small bonus to one kind of spell.
- **Loyalty:** a wand works worse for someone it hasn't accepted. Disarming or beating its master in a duel wins it.
- **The Elder Wand** is never sold or crafted. One per world, and it follows whoever beats its master.

## Order

1. The generator and one finished wand, checked in game on each loader
2. The other six wands
3. Books, potions and the handbook
4. Wood, core and loyalty, with Ollivander's scene
