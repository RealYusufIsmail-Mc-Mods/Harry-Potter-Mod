# Handoff log

The moving state of the mod. Keep it under 12,000 bytes. The `handoff` skill says how to update it.

## Now (28 December 2026)

- Work restarted after a break since 0.0.5.1 (2 February 2026).
- The Claude setup is in place (#6). No gameplay code has changed yet.
- The repo moved to `RealYusufIsmail-Mc-Mods/Harry-Potter-Mod`. The old address redirects.

## Next

1. Fix the dedicated server crash (#7).
2. Add the first GameTests, then `mod-setup --ci`.
3. The rest of 0.0.6 in `docs/design/roadmap.md`, with an issue for each item.

## Decisions

| Date | Decision | Why |
|---|---|---|
| 28 Dec 2026 | Stay on NeoForge 1.21.1 for now | It has the most NeoForge mods, and the mod needs fixing before it moves |
| 28 Dec 2026 | Use the shared `mod-kit` plugin | One setup for every mod |
| 28 Dec 2026 | Don't use `realyusufismail-core` | Ben 10 is on another Minecraft version, and there is little Java to share |

## Needs a client check

- Everything. Nobody has played the mod since work restarted.

## Done (newest first)

### 28 December 2026: Claude setup (#6)

- Added `CLAUDE.md`, this log, the roadmap, the release steps, the `spell-content` skill and the `mod-kit` plugin. Rewrote the README and removed the old Copilot notes.
- Ran on the code of 0.0.5.1: `build` passes, and `runData` passes with no diff. `mod-gametest` fails because `WandItem` loads client classes on the server.
- Read, but not reproduced in game: the other 0.0.6 bugs in the roadmap.
