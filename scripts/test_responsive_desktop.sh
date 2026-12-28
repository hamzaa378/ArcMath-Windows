#!/usr/bin/env bash
set -euo pipefail
ROOT="$(cd "$(dirname "${BASH_SOURCE[0]}")/.." && pwd)"
VERSION="$(tr -d '\r\n' < "$ROOT/VERSION")"
JAR="$ROOT/desktop/dist/ArcMathStudio-Desktop-v$VERSION.jar"
[[ -f "$JAR" ]] || bash "$ROOT/scripts/build_desktop.sh"
EVIDENCE=""
if [[ $# -gt 0 ]]; then mkdir -p "$1"; EVIDENCE="$(cd "$1" && pwd)"; fi
TEST="$(mktemp -d)"
trap 'rm -rf "$TEST"' EXIT
cd "$ROOT/desktop/tests"
javac --release 17 -encoding UTF-8 -cp "$JAR" -d "$TEST" StudioHardwareUseTest.java DisplayAndArtworkAudit.java ModeInputOutputAudit.java ResolutionAudit.java CompactKeyAudit.java ResponsiveDesktopRegression.java
java -Djava.awt.headless=true -cp "$JAR:$TEST" com.novacalc.desktop.ResponsiveDesktopRegression
if [[ -n "$EVIDENCE" ]]; then
    java -Djava.awt.headless=true -cp "$JAR:$TEST" com.novacalc.desktop.ResolutionAudit "$EVIDENCE/captures" > "$EVIDENCE/scaling-after.log"
    java -Djava.awt.headless=true -cp "$JAR:$TEST" com.novacalc.desktop.CompactKeyAudit > "$EVIDENCE/compact-after.log"
fi
