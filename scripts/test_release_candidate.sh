#!/usr/bin/env bash
set -euo pipefail
ROOT="$(cd "$(dirname "${BASH_SOURCE[0]}")/.." && pwd)"
VERSION="$(tr -d '\r\n' < "$ROOT/VERSION")"
JAR="$ROOT/desktop/dist/ArcMathStudio-Desktop-v$VERSION.jar"
if [[ ! -f "$JAR" ]]; then bash "$ROOT/scripts/build_desktop.sh"; fi
WORK="$(mktemp -d)"
trap 'rm -rf "$WORK"' EXIT
CAPTURES="${1:-$WORK/captures}"
mkdir -p "$CAPTURES"
mapfile -d '' tests < <(find "$ROOT/desktop/tests" -maxdepth 1 -name '*.java' -print0 | sort -z)
javac --release 17 -encoding UTF-8 -cp "$JAR" -d "$WORK" "${tests[@]}"
CP="$JAR:$WORK"
java -Djava.awt.headless=true -cp "$CP" com.novacalc.desktop.ManualCheckpoint "$CAPTURES"
java -Djava.awt.headless=true -cp "$CP" ScaledQuadraticProbe
java -Djava.awt.headless=true -cp "$CP" com.novacalc.desktop.ShiftedQuadraticKeyProbe
java -Djava.awt.headless=true -cp "$CP" com.novacalc.desktop.CwErrorManualProbe
# Replay the audit's deterministic reference seeds against this release.
groups=(base dist range stat)
for ((i=0;i<40;i++)); do java -Xmx128m -cp "$CP" OracleSweep "${groups[i%4]}" "$((42619000+i))"; done
