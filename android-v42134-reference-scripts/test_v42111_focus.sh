#!/usr/bin/env bash
set -euo pipefail
ROOT="$(cd "$(dirname "$0")/.." && pwd)"
cd "$ROOT"
if [[ "${1:-}" == '--with-inherited' ]]; then
    bash scripts/test_v42110_focus.sh
elif [[ $# -gt 0 ]]; then
    echo 'Usage: scripts/test_v42111_focus.sh [--with-inherited]' >&2; exit 2
fi
OUT="$ROOT/engine-tests/out"
mkdir -p "$OUT"
javac --release 17 -encoding UTF-8 -d "$OUT" \
    "$ROOT"/app/src/main/java/com/novacalc/app/math/*.java \
    "$ROOT/engine-tests/V4219AdvancedPlotRecipesTest.java" \
    "$ROOT/engine-tests/V42110AdvancedAnalysisLabTest.java" \
    "$ROOT/engine-tests/V42111AdvancedMathWorkbenchTest.java"
java -cp "$OUT" V4219AdvancedPlotRecipesTest
java -cp "$OUT" V42110AdvancedAnalysisLabTest
java -cp "$OUT" V42111AdvancedMathWorkbenchTest
bash "$ROOT/scripts/check_android_sources_with_stubs.sh"
UI="$ROOT/engine-tests/android-stub-classes"
javac --release 17 -encoding UTF-8 -cp "$UI" -d "$UI" \
    "$ROOT/engine-tests/V4218FourModeUsabilityTest.java" \
    "$ROOT/engine-tests/V4219AdvancedRecoveryUiTest.java" \
    "$ROOT/engine-tests/V42110AdvancedLabUiTest.java" \
    "$ROOT/engine-tests/V42111UnifiedWorkbenchUiTest.java"
java -Darcmath.root="$ROOT" -cp "$UI" V4218FourModeUsabilityTest
java -Darcmath.root="$ROOT" -cp "$UI" V4219AdvancedRecoveryUiTest
java -cp "$UI" V42110AdvancedLabUiTest
java -cp "$UI" V42111UnifiedWorkbenchUiTest
python3 "$ROOT/scripts/check_v4219_physical_fidelity.py"
echo 'PASS: v4.21.11 focused, v4.21.9/10 selected inherited and strict physical-isolation checks.'
echo 'NOTE: This does NOT establish a native APK build, full historical suite, or device acceptance.'
