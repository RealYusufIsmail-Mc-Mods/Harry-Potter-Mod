# Harry Potter Mod

A magic mod for Minecraft: wands, 20 spells learned from spell books, mana, karma, duels, the Leaky Cauldron and a hidden Diagon Alley. Published on CurseForge as project 1426384 (`harrypotter-mod`), so item ids and saved player data must keep working.

It runs on Fabric, NeoForge and Forge from one codebase, laid out like Ben 10.

Shared skills, agents and commands come from the `mod-kit` plugin (`RealYusufIsmail-Mc-Mods/Mod-Claude-Setup`). This file holds what is specific to this mod. The moving state is in `docs/HANDOFF.md`.

If `mod-gradle` isn't found, the plugin isn't installed. Follow the once per computer steps in that repo's README.

## Versions

| | |
|---|---|
| Mod id | `harrypottermod` |
| Minecraft | 1.21.1 |
| NeoForge | 21.1.217 |
| Fabric | Fabric API 0.116.19+1.21.1 |
| Forge | 52.1.24 |
| Java | 21 |
| Mappings | Mojang + Parchment 2024.11.17 (Forge: Mojang only) |
| Shared core | `yusufcore`, at `core_version` and `core_commit` in `gradle.properties`, packed inside every jar |
| Build | Gradle 9.8.1, ModDevGradle 2.0.137, Loom 1.17, ForgeGradle 7 |
| Default branch | `1.21.1`. `main` only changes at a release |

Versions live in `gradle.properties`. A property used in `neoforge.mods.toml`, `mods.toml` or `fabric.mod.json` must also be listed in `buildSrc/src/main/groovy/multiloader-common.gradle`.

## Layout

```
common/    all game code, assets and data. Compiles against vanilla Minecraft only
  src/generated/resources/   output of the NeoForge data run, shipped in every jar
neoforge/  entry point, event forwarding, data generators, GameTest class
fabric/    entry points, event forwarding, GameTest class
forge/     entry point, event forwarding, GameTest class
buildSrc/  shared Gradle setup
wiki/      player wiki sources, built by tools/wiki (see docs/wiki.md)
tools/wands/ writes the 3D wand models, textures and wiki/icons (see docs/wands.md)
tools/structures/ writes the Leaky Cauldron and Diagon Alley templates (see docs/design/leaky-cauldron.md)
tools/items/ writes the flat item textures, spell marks, selector and karma icons (see docs/items.md)
tools/sounds/ makes our own spell sounds
tools/core/  gets the shared core (`RealYusufIsmail-Core`) and publishes it for this build
tools/logo/  draws the logo from the Phoenix Wand
tools/page/  draws the CurseForge page's pictures (see docs/curseforge.md)
```

Packages under `common/src/main/java/io/github/realyusufismail/harrypotter/`:

| Package | Holds |
|---|---|
| `core/init` | Registration, one class for each registry, called from `HarryPotterMod.init()` |
| `spells`, `spells/impl` | `Spell`, `SpellRegistry`, and one class for each spell |
| `capabilities` | Player data: one record and one core `PlayerDataType` for each value, in `WizardDataTypes`. A helper for each, and `OldSaves`, which converts what 0.2.0 and older wrote |
| `mixin` | Converts old saves, refills mana after death, ends a duel on death and leaving, guards Diagon Alley. Keeps a village to one pub |
| `items`, `entities`, `blocks` | Items, the Avada Kedavra projectile, Tom, `ArchBricksBlock` (the wall that opens), and `ManaCrystalBlock`, which is not registered |
| `network` | The mod's own packets, declared in `ModPackets` and sent with the core's `Packets`. The core sends the player data |
| `events` | Joining, respawning, mana regeneration, villagers, trades. Plain methods that each loader calls |
| `handbook` | What the Wizard's Handbook says. A server can load it, and `gui/HandbookScreen` draws it |
| `client`, `gui` | HUD, renderers, the spell selector and the handbook screen |
| `client/effect` | What each spell looks like (`SpellEffects`), and the particles and beams it uses |
| `alley` | The one hidden Diagon Alley: its dimension, the way in and back, and what protects it |
| `worldgen` | The first Diagon Alley street, built in code and only kept for old worlds. `VillagePubs` adds the Leaky Cauldron to village street ends |
| `light` | This mod's light styles and colours, the wand tips and who has Lumos on. The core draws the light, and `client/WandLight` adds it (`docs/design/lighting.md`) |
| `gametest` | `GameTestChecks`, run by all three loaders |

## Build and verify

Once in each checkout, and again when `core_commit` changes, run `tools/core/get.sh`. It builds the shared core from that commit into `tools/core/build/repo`, the only place Gradle takes it from. The core is not on Maven Central yet.

```bash
mod-gradle build                  # the three jars, in <loader>/build/libs
mod-gradle :neoforge:runData      # after changing a data provider
mod-gametest                      # dedicated server and GameTests on all three loaders
mod-audit                         # places that are likely broken
```

While working, run one module: `mod-gradle :fabric:compileJava`, `mod-gametest :fabric:runGameTestServer`. A new worktree starts with an empty Gradle cache, so its first build takes well over ten minutes.

Visual changes also need `:fabric:runClient`, `:neoforge:runClient` and `:forge:runClient`. See the `mod-verify` skill.

## Rules for this mod

- No Javadoc or explanatory comments unless asked. The existing code has many; don't add more.
- Game logic goes in `common`. What differs between loaders comes from the core (`Services.PLATFORM`, `Packets`, `RegistrationProvider`). Only when the core lacks it, declare a small interface in `common`, implement it on each loader and list it in `META-INF/services`.
- Register through the core's `RegistrationProvider`, in a class that `HarryPotterMod.init()` calls. Fabric registers straight away, in that order, so never call `.get()` while a class loads. NeoForge and Forge throw for a provider made after the entry point has attached them.
- Declare a new packet in `ModPackets`, and attach a client handler in `HarryPotterClient.init()`, so a server never loads it. A serverbound handler checks what it is asked. The core's channels are optional, so give a packet whose format changes a new id.
- A new event needs a common method and a call from each loader. A new GameTest needs a line in each loader's test class.
- Only `client` and `gui` may use `net.minecraft.client`. Anything else crashes a dedicated server.
- New player data is a new `PlayerDataType` in `WizardDataTypes`: an immutable value with a codec whose fields are all lenient, made with `SavedFields.field` so a dropped one is logged. It is lost on death unless it has `keepOnDeath()`. Never rename an id.
- Only mana, the selected spell and known spells have `syncToOwner`. Karma and stats are not sent.
- A spell that works calls `SpellBroadcast`. It sends one `SpellEffectPacket` to the caster and everyone near, which drives both the light and the effect.
- The `HitResult` passed to `Spell.cast` only finds blocks. Spells that hit entities do their own search.
- Creative players never pay mana. `ManaHelper` handles it, so spells don't need to.
- Avada Kedavra deals magic damage and doesn't call `kill()`.
- The Leaky Cauldron only appears in new chunks, so test it in a new world.
- Diagon Alley is its own dimension, built the first time someone goes in. The street comes from `tools/structures/alley.py`; after changing it, run `generate.py`. Raise `DiagonAlley.BUILD_VERSION` once for each release that changes the street, or worlds that have one keep it.
- `Alley*Mixin` guards the street. A new way to change blocks or hurt Mr. Ollivander needs a check there.
- Tom must never be lost. If he is removed, `TomReturns` brings him back to his bar.
- `CHANGELOG.md` describes some features that nothing calls yet. Check the code before relying on it.

## Working agreements

- Start from a GitHub issue. Link the PR with `Closes #N`.
- Build what `docs/design/roadmap.md` lists for the version in progress. New ideas go to a later version.
- PRs go into `1.21.1`. Merge them yourself once every check is green and the review is closed; the user doesn't approve merges. GitHub needs all five checks, but the owner can get past them, so look first.
- Only merge into `main` at a release, as `docs/releasing.md` says.
- Don't publish to CurseForge without a clear yes from the user for that version.
- Say what was run and what was only read.

## Project skills

- `spell-content`: add or change a spell and its book.
