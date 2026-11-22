#!/usr/bin/env bash
# v4.21.12 source verification. Native Gradle/device acceptance is a separate gate.
set -euo pipefail
ROOT="$(cd "$(dirname "$0")/.." && pwd)"
cd "$ROOT"
if [[ "${1:-}" == '--with-inherited' ]]; then
    bash scripts/test_v42111_focus.sh
elif [[ $# -ne 0 ]]; then
    echo 'Usage: scripts/test_v42112_focus.sh [--with-inherited]' >&2; exit 2
fi
OUT="$ROOT/engine-tests/out"
mkdir -p "$OUT"
javac --release 17 -encoding UTF-8 -d "$OUT" \
    "$ROOT"/app/src/main/java/com/novacalc/app/math/*.java \
    "$ROOT/engine-tests/V42112AdvancedCoreTest.java"
java -cp "$OUT" V42112AdvancedCoreTest
bash "$ROOT/scripts/check_android_sources_with_stubs.sh"
UI="$ROOT/engine-tests/android-stub-classes"
javac --release 17 -encoding UTF-8 -cp "$UI" -d "$UI" \
    "$ROOT/engine-tests/V42112AdvancedUiIsolationTest.java"
java -Darcmath.root="$ROOT" -cp "$UI" V42112AdvancedUiIsolationTest
python3 "$ROOT/scripts/check_v4219_physical_fidelity.py"
echo 'PASS: v4.21.12 CAS/geometry/programming/linked-sheet focused tests and strict physical-source checks.'
echo 'NOTE: Android SDK Gradle compile and device tests are separate; no native build claimed.'
