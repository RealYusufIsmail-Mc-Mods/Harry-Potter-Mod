# Releasing a version

The mod is on CurseForge as project 1426384 (`harrypotter-mod`). The latest version is 0.2.0, with a file for each loader.

## Before

1. Merge every PR for the version into `1.21.1`.
2. Run `tools/core/get.sh`, then `mod-gradle :neoforge:runData`, `mod-gradle build` and `mod-gametest`. The data run must leave no diff.
3. The user plays it on each loader (`mod-gradle :fabric:runClient`, `:neoforge:runClient`, `:forge:runClient`) in a new world and works through "Needs a client check" in the handoff log.
4. Check `mod_version` in `gradle.properties` and set the date in `CHANGELOG.md`.
5. Update `docs/design/roadmap.md`.
6. Open a release PR with steps 4 and 5, and merge it into `1.21.1`.

## Release

7. Get a clear yes from the user for this version.
8. Run `mod-gradle curseForgeDryRun`. It builds the three jars, shows what would be uploaded and sends nothing. Check the versions and the changelog.
9. Run `mod-gradle publishCurseForge` with the token in `CURSEFORGE_TOKEN`. It uploads the Fabric, NeoForge and Forge files. If one loader fails, run only that one again (`:forge:publishCurseForge`), or the others are uploaded twice.
10. Tag `v1.21.1-<version>` and push the tag. `release.yml` then makes a GitHub release with the three jars.
11. Open a `sync/main-<version>` PR from `1.21.1` into `main`, and merge it with a merge commit.

## After

12. Check that the file is on the site. Approval can take a while.
13. Open the [wiki](https://realyusufismail-mc-mods.github.io/Harry-Potter-Mod/). The note about an unreleased version must be gone, and the links must work.
14. Give the user the text in `docs/curseforge.md` for the CurseForge page. Only the user can change that page.
15. Set `mod_version` to the next version, so test builds don't look like the released one. Add its heading to `CHANGELOG.md`, with "Unreleased", when the first change goes in.
16. Add an entry to `docs/HANDOFF.md`.
