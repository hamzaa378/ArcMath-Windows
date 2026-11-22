#!/usr/bin/env bash
set -euo pipefail
ROOT="$(cd "$(dirname "$0")/.." && pwd)"
# v4.21.5 includes the v4.21.4 feature and four physical-mode audits.
bash "$ROOT/scripts/test_v4215_focus.sh"
OUT="$ROOT/engine-tests/out"
mkdir -p "$OUT"
javac --release 17 -encoding UTF-8 -d "$OUT" \
    "$ROOT"/app/src/main/java/com/novacalc/app/math/*.java \
    "$ROOT/engine-tests/V4216AdvancedRegionsGeometryTest.java"
java -cp "$OUT" V4216AdvancedRegionsGeometryTest
# Fresh source compile using minimal Android API signature stubs; this is NOT Gradle.
bash "$ROOT/scripts/check_android_sources_with_stubs.sh"
UIOUT="$ROOT/engine-tests/android-stub-classes"
javac --release 17 -encoding UTF-8 -cp "$UIOUT" -d "$UIOUT" \
    "$ROOT/engine-tests/V4216AdvancedRegionsGeometryUiTest.java"
java -cp "$UIOUT" V4216AdvancedRegionsGeometryUiTest
printf '%s\n' 'PASS: v4.21.6 focused numerical + Android-stub UI suites (no native APK/device certification)'
