# Handoff log

The moving state of the mod. Keep it under 12,000 bytes. The `handoff` skill says how to update it.

## Now (30 December 2026)

- The mod is being split into `common`, `fabric`, `neoforge` and `forge` (#9), on branch `t3/multi-loader-fabric-neoforge-forge`.
- All three loaders run from the shared code and pass the same 12 GameTests. #9 and #7 stay open until the client check is done.
- The research and designs for new wands, textures and a light engine are written, and the user said to go ahead: `docs/design/lore.md`, `wands.md`, `lighting.md`.

## Next

1. Finish #9: the same GameTests pass on all three loaders, then an independent review, then a client check.
2. The other 0.0.6 fixes in `docs/design/roadmap.md`, with an issue for each item.
3. 0.1.0, wands and light. Start with the generator, one finished wand and the basic Lumos light, so the user can try both before the rest.

## Decisions

| Date | Decision | Why |
|---|---|---|
| 30 Dec 2026 | PRs merge into `1.21.1` without the user's approval, and `main` only changes at a release | The user asked for it, like Ben 10 |
| 30 Dec 2026 | Fabric, NeoForge and Forge from one codebase, still on 1.21.1 | The user asked for it, like Ben 10. Replaces the NeoForge only decision of 28 December |
| 30 Dec 2026 | Player data is stored by our own mixin, not by each loader | One implementation and one set of tests. Data from 0.0.5.1 is still read |
| 30 Dec 2026 | Wands and light come before the survival path | The user asked for them now and said to keep going |
| 30 Dec 2026 | Build our own light engine | The user asked for it. LambDynamicLights has no Forge version and Lumos never controlled it |
| 28 Dec 2026 | Use the shared `mod-kit` plugin | One setup for every mod |
| 28 Dec 2026 | Don't use `realyusufismail-core` | Ben 10 is on another Minecraft version, and there is little Java to share |

## Needs a client check

- Everything, on each loader. Nobody has played the mod since work restarted.
- The mana bar and F1, the spell selector, learning a book, the Avada Kedavra projectile, and changing dimension.
- A shipped jar on a real server, on each loader. The GameTests only run the development setup.
- A world from 0.0.5.1 still has its mana, spells and karma.
- Fabric: cast Lumos, quit to the title and reopen the world. Casting it again must turn it off.

## Done (newest first)

### 30 December 2026: research

- Lore from the books, films and first two HBO episodes, with a comparison of all 18 spells.
- The mod **is** published: CurseForge project 1426384, about 5,500 downloads. Earlier notes said it wasn't.

### 28 December 2026: Claude setup (#6)

- Added `CLAUDE.md`, this log, the roadmap, the release steps, the `spell-content` skill and the `mod-kit` plugin. Rewrote the README and removed the old Copilot notes.
- Ran on the code of 0.0.5.1: `build` passes, and `runData` passes with no diff. `mod-gametest` fails because `WandItem` loads client classes on the server.
- Read, but not reproduced in game: the other 0.0.6 bugs in the roadmap.
