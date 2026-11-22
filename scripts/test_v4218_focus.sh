#!/usr/bin/env bash
set -euo pipefail
ROOT="$(cd "$(dirname "$0")/.." && pwd)"
# Full inherited v4.21.7 focused suite stays enabled, no substitutions.
bash "$ROOT/scripts/test_v4217_focus.sh"
OUT="$ROOT/engine-tests/out"
mkdir -p "$OUT"
javac --release 17 -encoding UTF-8 -d "$OUT" \
    "$ROOT"/app/src/main/java/com/novacalc/app/math/*.java \
    "$ROOT/engine-tests/V4218PracticalMathTest.java"
java -cp "$OUT" V4218PracticalMathTest
# Recompile production sources against Android stub signatures, then execute
# the real four-profile key dispatcher and strict Advanced-only feature-boundary regression.
bash "$ROOT/scripts/check_android_sources_with_stubs.sh"
UIOUT="$ROOT/engine-tests/android-stub-classes"
javac --release 17 -encoding UTF-8 -cp "$UIOUT" -d "$UIOUT" \
    "$ROOT/engine-tests/V4218FourModeUsabilityTest.java"
java -Darcmath.root="$ROOT" -cp "$UIOUT" V4218FourModeUsabilityTest
printf '%s\n' 'PASS: v4.21.8 new + inherited focused source suites (native APK / device tests separate)'
