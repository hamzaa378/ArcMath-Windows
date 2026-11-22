#!/usr/bin/env bash
set -euo pipefail
ROOT="$(cd "$(dirname "$0")/.." && pwd)"
bash "$ROOT/scripts/check_android_sources_with_stubs.sh"
mkdir -p "$ROOT/engine-tests/out"
javac --release 17 -encoding UTF-8 -d "$ROOT/engine-tests/out" "$ROOT"/app/src/main/java/com/novacalc/app/math/*.java "$ROOT/engine-tests/V4211GraphValueTableTest.java"
java -cp "$ROOT/engine-tests/out" V4211GraphValueTableTest
javac --release 17 -encoding UTF-8 -cp "$ROOT/engine-tests/android-stub-classes" -d "$ROOT/engine-tests/android-stub-classes" "$ROOT/engine-tests/V4211PhysicalSubmenuUiTest.java" "$ROOT/engine-tests/V4211EnhancedGraphTableUiTest.java"
java -cp "$ROOT/engine-tests/android-stub-classes" V4211PhysicalSubmenuUiTest
java -cp "$ROOT/engine-tests/android-stub-classes" V4211EnhancedGraphTableUiTest
