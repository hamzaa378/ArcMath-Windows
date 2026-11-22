#!/usr/bin/env bash
set -euo pipefail
ROOT="$(cd "$(dirname "${BASH_SOURCE[0]}")/.." && pwd)"
CLASSES="$ROOT/desktop/build/classes"
DIST="$ROOT/desktop/dist"
mkdir -p "$CLASSES" "$DIST"
find "$CLASSES" -type f -name '*.class' -delete
{
  find "$ROOT/app/src/main/java/com/novacalc/app/math" -name '*.java' -print
  printf "%s\n" "$ROOT/app/src/main/java/com/novacalc/app/ui/CommercialKeypadLayout.java"
  find "$ROOT/desktop/src/main/java" -name '*.java' -print
} | LC_ALL=C sort > "$ROOT/desktop/build/sources.txt"
javac --release 17 -encoding UTF-8 -d "$CLASSES" @"$ROOT/desktop/build/sources.txt"
jar --create --file "$DIST/ArcMathStudio-Desktop-v4.26.0.jar" --main-class com.novacalc.desktop.SwingLauncher -C "$CLASSES" .
printf 'Built: %s\n' "$DIST/ArcMathStudio-Desktop-v4.26.0.jar"
java -jar "$DIST/ArcMathStudio-Desktop-v4.26.0.jar" --self-test
