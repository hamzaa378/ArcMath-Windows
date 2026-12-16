#!/usr/bin/env bash
set -euo pipefail
ROOT="$(cd "$(dirname "${BASH_SOURCE[0]}")/.." && pwd)"
JAR="$ROOT/desktop/dist/ArcMathStudio-Desktop-v4.26.20.jar"
[[ -f "$JAR" ]] || bash "$ROOT/scripts/build_desktop.sh"
TEST="$(mktemp -d)"
trap 'rm -rf "$TEST"' EXIT
cd "$ROOT/desktop/tests"
javac --release 17 -encoding UTF-8 -cp "$JAR" -d "$TEST" StudioHardwareUseTest.java DisplayAndArtworkAudit.java ModeInputOutputAudit.java ResolutionAudit.java CompactKeyAudit.java ResponsiveDesktopRegression.java
java -Djava.awt.headless=true -cp "$JAR:$TEST" com.novacalc.desktop.ResponsiveDesktopRegression
if [[ $# -gt 0 ]]; then
    mkdir -p "$1"
    java -Djava.awt.headless=true -cp "$JAR:$TEST" com.novacalc.desktop.ResolutionAudit "$1/captures" > "$1/scaling-after.log"
    java -Djava.awt.headless=true -cp "$JAR:$TEST" com.novacalc.desktop.CompactKeyAudit > "$1/compact-after.log"
fi
