#!/usr/bin/env bash
set -euo pipefail
ROOT="$(cd "$(dirname "$0")/.." && pwd)"
# Preserve all v4.21.4 focused regressions, including physical-mode isolation.
bash "$ROOT/scripts/test_v4214_focus.sh"
# New numerical layer, implicit contours, recursion, regression and NCG4.
mkdir -p "$ROOT/engine-tests/out"
javac --release 17 -encoding UTF-8 -d "$ROOT/engine-tests/out" \
    "$ROOT"/app/src/main/java/com/novacalc/app/math/*.java \
    "$ROOT/engine-tests/V4215AdvancedNumericalTest.java"
java -cp "$ROOT/engine-tests/out" V4215AdvancedNumericalTest
# Android signature stubs test actual production MainActivity and graph menus,
# not a Gradle APK and not physical Android device instrumentation.
javac --release 17 -encoding UTF-8 -cp "$ROOT/engine-tests/android-stub-classes" \
    -d "$ROOT/engine-tests/android-stub-classes" "$ROOT/engine-tests/V4215AdvancedUiTest.java"
java -cp "$ROOT/engine-tests/android-stub-classes" V4215AdvancedUiTest
echo 'PASS: v4.21.5 focused source-level verification complete (NOT a native Android APK test)'
