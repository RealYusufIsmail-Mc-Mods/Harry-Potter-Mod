# Harry Potter Mod

![Harry Potter Mod: 20 spells, seven wands and a hidden Diagon Alley](docs/images/banner.png)

A Minecraft mod that adds wands, spells and a piece of the wizarding world. For Minecraft 1.21.1 on Fabric, NeoForge and Forge.

The latest release is 0.2.0, on [CurseForge](https://www.curseforge.com/minecraft/mc-mods/harrypotter-mod) for all three loaders. Many spell books are only available in Creative mode for now. The [roadmap](docs/design/roadmap.md) shows what comes next.

## What's in it

- **20 spells**, from Lumos and Accio to Protego and Avada Kedavra
- **Seven wands**, and spell books that teach you new spells
- **Mana** that refills over time, and potions that restore it
- **Karma** that drops when you use dark magic
- **Duels** with other players
- **Diagon Alley**, a hidden street of sixteen shops behind the Leaky Cauldron, with shopkeepers, shoppers, and Mr. Ollivander, who sells wands
- **Advancements** that lead you from your first spell to every shop in the street

## How to play

The [player wiki](https://realyusufismail-mc-mods.github.io/Harry-Potter-Mod/) lists every spell, wand, recipe and trade.

You start with a Basic Wand, a Wizard's Handbook, and the Lumos and Nox spells.

| Do this | To |
|---|---|
| Right-click with a wand | Cast the selected spell |
| Shift + right-click with a wand | Choose a spell |
| Right-click with a spell book | Learn its spell |

| Command | What it does |
|---|---|
| `/handbook` | Opens the guide book |
| `/wizardstats` | Shows your stats |
| `/duel <player>` | Challenges someone to a duel |
| `/diagonalley` | Takes you to Diagon Alley |

The Leaky Cauldron is a pub in about half of all new villages. In its yard, right-click the brick three up and two across from the bin with a wand, and the wall opens. The pub only appears in newly explored areas. `/diagonalley` works everywhere.

The light from Lumos works with [Sodium](https://modrinth.com/mod/sodium), [Iris](https://modrinth.com/mod/iris) and shader packs on Fabric and NeoForge. On NeoForge, Sodium 0.8.15 needs NeoForge 21.1.262 or newer.

On Fabric you also need [Fabric API](https://modrinth.com/mod/fabric-api).

## Build it

You need JDK 21.

```bash
tools/core/get.sh               # once, and when core_commit changes: builds the shared core the mod carries
./gradlew build                 # one mod file for each loader, in <loader>/build/libs
./gradlew :fabric:runClient     # starts the game with the mod, or use :neoforge or :forge
```

The [player wiki](https://realyusufismail-mc-mods.github.io/Harry-Potter-Mod/) is built from the mod's own files. [docs/wiki.md](docs/wiki.md) says how.

## Work on it with Claude

The repo is set up for Claude Code. [CLAUDE.md](CLAUDE.md) describes the code and [docs/HANDOFF.md](docs/HANDOFF.md) says what is happening now. The shared skills and tools come from [Mod-Claude-Setup](https://github.com/RealYusufIsmail-Mc-Mods/Mod-Claude-Setup), which has a short install step for each computer.

## Licence

Copyright 2026 Yusuf Ismail. Everything made for this project is under the [Apache License 2.0](LICENSE): code, art, sounds, tools, docs and Claude skills.

This is an unofficial fan project. It is not affiliated with or endorsed by Warner Bros., J.K. Rowling, HBO, Mojang or Microsoft. The licence gives no rights in Harry Potter names or logos. See [NOTICE](NOTICE).
