#!/usr/bin/env bash
set -euo pipefail
ROOT="$(cd "$(dirname "$0")/.." && pwd)"
# The complete preceding focused suite remains a release gate.
bash "$ROOT/scripts/test_v4219_focus.sh"
OUT="$ROOT/engine-tests/out"
mkdir -p "$OUT"
javac --release 17 -encoding UTF-8 -d "$OUT" \
    "$ROOT"/app/src/main/java/com/novacalc/app/math/*.java \
    "$ROOT/engine-tests/V42110AdvancedAnalysisLabTest.java"
java -cp "$OUT" V42110AdvancedAnalysisLabTest
bash "$ROOT/scripts/check_android_sources_with_stubs.sh"
UI="$ROOT/engine-tests/android-stub-classes"
javac --release 17 -encoding UTF-8 -cp "$UI" -d "$UI" \
    "$ROOT/engine-tests/V42110AdvancedLabUiTest.java"
java -cp "$UI" V42110AdvancedLabUiTest
python3 "$ROOT/scripts/check_v4219_physical_fidelity.py"
echo 'PASS: v4.21.10 focused regression, Advanced Analysis Lab and physical isolation (source level only).'
