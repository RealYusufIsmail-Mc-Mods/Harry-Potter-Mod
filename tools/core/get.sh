#!/usr/bin/env bash
# purpose: publishes the shared core at core_commit to tools/core/build/repo, where Gradle looks for it
# inputs:  core_commit and core_version in gradle.properties, JDK 21, git; CORE_TRIES for more than one try
# output:  tools/core/build/repo, stamped with the commit. Does nothing if that commit is already there
# example: tools/core/get.sh
set -euo pipefail

ROOT="$(cd "$(dirname "$0")/../.." && pwd)"
OUT="$ROOT/tools/core/build"
SOURCE="$OUT/source"
REPO="$OUT/repo"
URL=https://github.com/RealYusufIsmail-Mc-Mods/RealYusufIsmail-Core.git

prop() { sed -n "s/^$1=//p" "$ROOT/gradle.properties"; }
COMMIT=$(prop core_commit)
VERSION=$(prop core_version)
MC=$(prop minecraft_version)

[ "$(cat "$REPO/commit" 2> /dev/null)" = "$COMMIT" ] && exit 0

publish() {
    rm -rf "$REPO" "$OUT/publishing"
    [ -d "$SOURCE/.git" ] || git init --quiet "$SOURCE" || return 1
    git -C "$SOURCE" fetch --quiet --depth 1 "$URL" "$COMMIT" || return 1
    git -C "$SOURCE" checkout --quiet --force --detach "$COMMIT" || return 1
    bash "$SOURCE/gradlew" -p "$SOURCE" publishToMavenLocal -Dmaven.repo.local="$OUT/publishing" \
        --no-daemon --max-workers=2 --console=plain || return 1
}

tries=${CORE_TRIES:-1}
for try in $(seq "$tries"); do
    publish && break
    [ "$try" = "$tries" ] && { echo "Could not build the shared core at $COMMIT" >&2; exit 1; }
    echo "Try $try of $tries failed, trying again" >&2
    sleep 30
done

for module in common fabric neoforge forge; do
    jar="yusufcore-$module-$MC-$VERSION.jar"
    [ -f "$OUT/publishing/io/github/realyusufismail/yusufcore-$module-$MC/$VERSION/$jar" ] \
        || { echo "The core at $COMMIT did not publish $jar. Check core_version" >&2; exit 1; }
done
echo "$COMMIT" > "$OUT/publishing/commit"
mv "$OUT/publishing" "$REPO"
