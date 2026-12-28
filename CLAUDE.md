# Harry Potter Mod

A magic mod for Minecraft: wands, 18 spells learned from spell books, mana, karma, duels and a Diagon Alley structure. Not published yet.

Shared skills, agents and commands come from the `mod-kit` plugin (`RealYusufIsmail-Mc-Mods/Mod-Claude-Setup`). This file holds what is specific to this mod. The moving state is in `docs/HANDOFF.md`.

If `mod-gradle` isn't found, the plugin isn't installed. Follow the once per computer steps in that repo's README.

## Versions

| | |
|---|---|
| Mod id | `harrypottermod` |
| Minecraft | 1.21.1 |
| Loader | NeoForge 21.1.217, one module, no Fabric |
| Java | 21 |
| Mappings | Mojang + Parchment 2024.11.17 |
| Build | Gradle 9.2.1, ModDevGradle 2.0.137 |
| Default branch | `main` |

Minecraft, NeoForge, Parchment and mod versions live in `gradle.properties`. LambDynamicLights 4.8.7 is optional: the mod compiles against its API and only `compat/` may use it.

## Layout

Packages under `src/main/java/io/github/realyusufismail/harrypotter/`:

| Package | Holds |
|---|---|
| `core/init` | Registration, one class for each registry |
| `spells`, `spells/impl` | `Spell`, `SpellRegistry`, and one class for each spell |
| `capabilities` | Player data (NeoForge attachments) and a helper for each: mana, karma, known spells, selected spell, stats |
| `items`, `entities`, `blocks` | Items, the Avada Kedavra projectile, and `ManaCrystalBlock`, which is not registered |
| `network` | The two packets: select a spell, sync known spells |
| `events` | Joining, death, mana regeneration, villagers |
| `client`, `gui` | HUD, renderers and the spell selector screen |
| `worldgen` | Diagon Alley, built in code |
| `datagen` | Language, item models and recipes, written to `src/generated/resources` |

## Build and verify

```bash
mod-gradle build
mod-gradle runData      # after changing a data provider
mod-gametest            # dedicated server and GameTests
mod-audit               # places that are likely broken
```

Visual changes also need `mod-gradle runClient`. See the `mod-verify` skill.

`mod-gametest` fails until #7 is fixed, because the dedicated server crashes while loading. There are no GameTests yet.

## Rules for this mod

- No Javadoc or explanatory comments unless asked. The existing code has many; don't add more.
- Player data is copied by hand in `PlayerCleanupHandler`. A new field is lost on death unless it is added there, until the attachments use `.copyOnDeath()`.
- Only known spells are synced to the client. Mana, karma and the selected spell are not.
- The `HitResult` passed to `Spell.cast` only finds blocks. Spells that hit entities do their own search.
- Creative players never pay mana. `ManaHelper` handles it, so spells don't need to.
- Avada Kedavra deals magic damage and doesn't call `kill()`.
- In `WandItemLightSource`, only report brightness changes. Making light sources each tick caused a memory leak, and touching `HarryPotterItemsInit` in a static block crashes on load.
- Diagon Alley only appears in new chunks, so test it in a new world.
- `CHANGELOG.md` describes some features that nothing calls yet. Check the code before relying on it.

## Working agreements

- Start from a GitHub issue. Link the PR with `Closes #N`.
- Build what `docs/design/roadmap.md` lists for the version in progress. New ideas go to a later version.
- Don't commit, push or publish unless asked.
- Say what was run and what was only read.

## Project skills

- `spell-content`: add or change a spell and its book.
