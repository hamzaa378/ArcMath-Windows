#!/usr/bin/env bash
set -euo pipefail
ROOT="$(cd "$(dirname "${BASH_SOURCE[0]}")/.." && pwd)"
VERSION="$(tr -d '\r\n' < "$ROOT/VERSION")"
CLASSES="$ROOT/desktop/build/classes"
DIST="$ROOT/desktop/dist"
mkdir -p "$CLASSES" "$DIST"
find "$CLASSES" -type f -name '*.class' -delete
mapfile -d '' sources < <(find "$ROOT/desktop/core/src/main/java" "$ROOT/desktop/src/main/java" -name '*.java' -print0 | sort -z)
javac --release 17 -encoding UTF-8 -d "$CLASSES" "${sources[@]}"
if [[ -d "$ROOT/desktop/src/main/resources" ]]; then cp -a "$ROOT/desktop/src/main/resources/." "$CLASSES/"; fi
jar --create --file "$DIST/ArcMathStudio-Desktop-v$VERSION.jar" --main-class com.novacalc.desktop.SwingLauncher -C "$CLASSES" .
java -jar "$DIST/ArcMathStudio-Desktop-v$VERSION.jar" --self-test
printf 'Built: %s\n' "$DIST/ArcMathStudio-Desktop-v$VERSION.jar"
