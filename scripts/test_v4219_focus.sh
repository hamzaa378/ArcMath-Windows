#!/usr/bin/env bash
set -euo pipefail
ROOT="$(cd "$(dirname "$0")/.." && pwd)"
# Last verified inherited source acceptance remains mandatory.
bash "$ROOT/scripts/test_v4218_focus.sh"
OUT="$ROOT/engine-tests/out"
mkdir -p "$OUT"
javac --release 17 -encoding UTF-8 -d "$OUT" \
    "$ROOT"/app/src/main/java/com/novacalc/app/math/*.java \
    "$ROOT/engine-tests/V4219AdvancedPlotRecipesTest.java"
java -cp "$OUT" V4219AdvancedPlotRecipesTest
bash "$ROOT/scripts/check_android_sources_with_stubs.sh"
UI="$ROOT/engine-tests/android-stub-classes"
javac --release 17 -encoding UTF-8 -cp "$UI" -d "$UI" \
    "$ROOT/engine-tests/V4219AdvancedRecoveryUiTest.java"
java -Darcmath.root="$ROOT" -cp "$UI" V4219AdvancedRecoveryUiTest
python3 "$ROOT/scripts/check_v4219_physical_fidelity.py"
printf 'PASS: v4.21.9 inherited + new source tests. APK/device verification separate.\n'
