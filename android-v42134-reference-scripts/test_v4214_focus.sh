#!/usr/bin/env bash
set -euo pipefail
ROOT="$(cd "$(dirname "$0")/.." && pwd)"
mkdir -p "$ROOT/engine-tests/out"
javac --release 17 -encoding UTF-8 -d "$ROOT/engine-tests/out" \
    "$ROOT"/app/src/main/java/com/novacalc/app/math/*.java \
    "$ROOT/engine-tests/V4214EnhancedAdvancedGraphTest.java" \
    "$ROOT/engine-tests/V4213EnhancedScatterTest.java"
java -cp "$ROOT/engine-tests/out" V4214EnhancedAdvancedGraphTest
java -cp "$ROOT/engine-tests/out" V4213EnhancedScatterTest
bash "$ROOT/scripts/check_android_sources_with_stubs.sh"
for suite in V4214EnhancedAdvancedGraphUiTest V4213EnhancedScatterUiTest V4213FourModeAcceptanceAudit; do
    javac --release 17 -encoding UTF-8 -cp "$ROOT/engine-tests/android-stub-classes" \
        -d "$ROOT/engine-tests/android-stub-classes" "$ROOT/engine-tests/$suite.java"
    java -cp "$ROOT/engine-tests/android-stub-classes" "$suite"
done
