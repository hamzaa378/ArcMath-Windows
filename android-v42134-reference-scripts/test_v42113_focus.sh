#!/usr/bin/env bash
# v4.21.13 focused tests. Native Gradle/device acceptance remains separate.
set -euo pipefail
ROOT="$(cd "$(dirname "$0")/.." && pwd)"
cd "$ROOT"
if [[ "${1:-}" == '--with-inherited' ]]; then
    bash scripts/test_v42111_focus.sh
    bash scripts/test_v42112_focus.sh
elif [[ $# -ne 0 ]]; then
    echo 'Usage: scripts/test_v42113_focus.sh [--with-inherited]' >&2; exit 2
fi
OUT="$ROOT/engine-tests/out"
mkdir -p "$OUT"
javac --release 17 -encoding UTF-8 -d "$OUT" \
    "$ROOT"/app/src/main/java/com/novacalc/app/math/*.java \
    "$ROOT"/engine-tests/V42113IntegratedAdvancedCoreTest.java \
    "$ROOT"/engine-tests/V42113DynamicGeometryTest.java
java -cp "$OUT" V42113IntegratedAdvancedCoreTest
java -cp "$OUT" V42113DynamicGeometryTest
bash scripts/check_android_sources_with_stubs.sh
UI="$ROOT/engine-tests/android-stub-classes"
javac --release 17 -encoding UTF-8 -cp "$UI" -d "$UI" \
    "$ROOT/engine-tests/V42113IntegratedUiTest.java"
java -cp "$UI" V42113IntegratedUiTest
python3 scripts/check_v4219_physical_fidelity.py
printf 'PASS: v4.21.13 integrated workspace, CAS, dynamic geometry, scripts, atomic workbook and physical isolation gates.\n'
printf 'NOT VERIFIED: native Gradle APK, physical Android device, full historical suite.\n'
