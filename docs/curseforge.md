# The CurseForge page

The text for the mod's page on CurseForge. Only the user can change that page. The project icon is `docs/images/curseforge-logo.png`, 400x400 because CurseForge asks for that. `tools/logo` draws it.

`tools/page/pictures.py` draws the banner and the other pictures from the game's own models, icons and names, and from the screenshots in `tools/page/shots`. The page loads them from `1.21.1`, so a merge changes them on CurseForge too. Don't show anything as part of the mod before its version is out.

```bash
uv run --no-project --python 3.12 --with numpy --with pillow --with brotli python tools/page/pictures.py
```

Keep it to what the mod does.

## The text for 0.2.0

````markdown
[![Downloads](http://cf.way2muchnoise.eu/1426384.svg)](https://www.curseforge.com/minecraft/mc-mods/harrypotter-mod) [![Minecraft versions](http://cf.way2muchnoise.eu/versions/1426384.svg)](https://www.curseforge.com/minecraft/mc-mods/harrypotter-mod/files) [![Licence](https://img.shields.io/badge/License-Apache--2.0-green.svg)](https://github.com/RealYusufIsmail-Mc-Mods/Harry-Potter-Mod/blob/1.21.1/LICENSE)

![Harry Potter Mod: 20 spells, seven wands and a hidden Diagon Alley](https://raw.githubusercontent.com/RealYusufIsmail-Mc-Mods/Harry-Potter-Mod/1.21.1/docs/images/banner.png)

Pick up a wand and learn magic in Minecraft. Light a cave with Lumos, throw a zombie back with Stupefy, or challenge a friend to a duel. Then find the Leaky Cauldron, tap the right brick, and walk into Diagon Alley.

[Player wiki](https://realyusufismail-mc-mods.github.io/Harry-Potter-Mod/) · [Changelog](https://github.com/RealYusufIsmail-Mc-Mods/Harry-Potter-Mod/blob/main/CHANGELOG.md) · [Report a bug](https://github.com/RealYusufIsmail-Mc-Mods/Harry-Potter-Mod/issues)

## Getting started

1. Join a world. You start with a Basic Wand, the Wizard's Handbook, and two spells: Lumos and Nox.
2. **Right-click** with the wand to cast.
3. **Shift + right-click** with the wand to choose a spell.
4. Right-click a spell book to learn its spell.
5. Look for a village with a Leaky Cauldron, or type `/diagonalley` to go straight to Diagon Alley.

You can craft or buy some spell books. The others are only in Creative mode for now.

## The spells

![The 20 spells and their symbols](https://raw.githubusercontent.com/RealYusufIsmail-Mc-Mods/Harry-Potter-Mod/1.21.1/docs/images/spells.jpg)

Casting costs mana, which refills over time. Potions restore it faster. Dark magic lowers your karma.

![Lumos, Wingardium Leviosa, Stupefy, Incendio, Lumos Solem and Avada Kedavra in the game](https://raw.githubusercontent.com/RealYusufIsmail-Mc-Mods/Harry-Potter-Mod/1.21.1/docs/images/casting.jpg)

The light is real. Lumos lights the world around your wand, and spells light up what they fly past. It works with Sodium, Iris and shader packs on Fabric and NeoForge.

## The wands

![The seven wands and their power](https://raw.githubusercontent.com/RealYusufIsmail-Mc-Mods/Harry-Potter-Mod/1.21.1/docs/images/wands.jpg)

A stronger wand makes your spells stronger.

## The Leaky Cauldron and Diagon Alley

![The Leaky Cauldron, Tom, and the wall opening](https://raw.githubusercontent.com/RealYusufIsmail-Mc-Mods/Harry-Potter-Mod/1.21.1/docs/images/pub.jpg)

The Leaky Cauldron is a pub in about half of all new villages. In the yard behind it, right-click the brick **three up and two across from the bin** with a wand, and the wall opens. If you have no wand, ask Tom.

Behind the wall is Diagon Alley, a crooked street of sixteen shops. Every pub leads to the same street, so players on a server can meet there.

![Diagon Alley: the street, a shop and Gringotts](https://raw.githubusercontent.com/RealYusufIsmail-Mc-Mods/Harry-Potter-Mod/1.21.1/docs/images/next.jpg)

Go into any shop. Mr. Ollivander sells wands, and the other shopkeepers sell their own goods for emeralds. Witches and wizards walk the street and look in the windows. Gringotts is still closed.

The pub only appears in areas you haven't explored yet.

## Never lost

The Wizard's Handbook has a tab for spells, wands, potions, places and duels, and ticks off what to do next. Nineteen advancements lead you from your first spell to buying in every shop.

## Commands

| Command | What it does |
|---|---|
| `/handbook` | Opens the guide book |
| `/wizardstats` | Shows your stats |
| `/duel <player>` | Challenges someone to a duel |
| `/diagonalley` | Takes you to Diagon Alley |

## Requirements

| | Fabric | NeoForge | Forge |
|---|---|---|---|
| Minecraft | 1.21.1 | 1.21.1 | 1.21.1 |
| Also needs | [Fabric API](https://www.curseforge.com/minecraft/mc-mods/fabric-api) | Nothing | Nothing |

With Sodium 0.8.15 on NeoForge, use NeoForge 21.1.262 or newer.

**Coming from 0.0.5.1?** Back up your world first. Your spells, mana and karma are converted when you join. Going back to 0.0.5.1 afterwards loses that progress.

**Coming from 0.1.0?** The new Diagon Alley replaces the old one when the world starts. Dropped items and what was in chests move to the arch, and anything else built in the old street is removed.

You can use this mod in modpacks.

## What's next

These are plans, and none of them is in the mod yet.

- **0.3.0:** Galleons, Sickles and Knuts, Gringotts and its vaults, Knockturn Alley, and witches and wizards who talk to you
- **0.4.0:** the wand chooses you, and every spell book can be found in survival
- **0.5.0:** owls, brooms and magical creatures

## Source and bugs

The code is on [GitHub](https://github.com/RealYusufIsmail-Mc-Mods/Harry-Potter-Mod) under the Apache License 2.0. Report bugs [there](https://github.com/RealYusufIsmail-Mc-Mods/Harry-Potter-Mod/issues), and say which loader and version you use.

Made by RealYusufIsmail. Textures in earlier versions by callout662.

This is an unofficial fan project. It is not affiliated with or endorsed by Warner Bros., J.K. Rowling, HBO, Mojang or Microsoft.
````
