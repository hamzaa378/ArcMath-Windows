#!/usr/bin/env bash
# v4.21.19 source-only gate; use run_gradle.ps1 for native Android compilation.
set -euo pipefail
ROOT="$(cd "$(dirname "$0")/.." && pwd)"
cd "$ROOT"
OUT="$ROOT/engine-tests/out"; UI="$ROOT/engine-tests/android-stub-classes"
mkdir -p "$OUT" "$UI"
javac --release 17 -encoding UTF-8 -d "$OUT" "$ROOT"/app/src/main/java/com/novacalc/app/math/*.java \
  "$ROOT/engine-tests/V42119AdvancedDepthTest.java"
java -cp "$OUT" V42119AdvancedDepthTest
bash "$ROOT/scripts/check_android_sources_with_stubs.sh"
javac --release 17 -encoding UTF-8 -cp "$UI" -d "$UI" "$ROOT/engine-tests/V42119AdvancedUiTest.java"
java -cp "$UI" V42119AdvancedUiTest
if [[ "${1:-}" == '--with-inherited' ]]; then
  javac --release 17 -encoding UTF-8 -cp "$OUT" -d "$OUT" \
    "$ROOT/engine-tests/V42118AdvancedDiagnosticsTest.java" \
    "$ROOT/engine-tests/V42117FiveLabsTest.java" \
    "$ROOT/engine-tests/V42116AdvancedIntegrationTest.java" \
    "$ROOT/engine-tests/V42113IntegratedAdvancedCoreTest.java" \
    "$ROOT/engine-tests/V42115ExactCasGeometryTest.java"
  for t in V42118AdvancedDiagnosticsTest V42117FiveLabsTest V42116AdvancedIntegrationTest V42113IntegratedAdvancedCoreTest V42115ExactCasGeometryTest; do
    java -cp "$OUT" "$t"
  done
  javac --release 17 -encoding UTF-8 -cp "$UI" -d "$UI" \
    "$ROOT/engine-tests/V42118AdvancedUiTest.java" \
    "$ROOT/engine-tests/V42117FiveLabsUiTest.java" \
    "$ROOT/engine-tests/V42116SurfaceUiTest.java" \
    "$ROOT/engine-tests/V42113IntegratedUiTest.java"
  for t in V42118AdvancedUiTest V42117FiveLabsUiTest V42116SurfaceUiTest V42113IntegratedUiTest; do
    java -cp "$UI" "$t"
  done
elif [[ "${1:-}" != '' ]]; then
  echo 'Usage: bash scripts/test_v42119_focus.sh [--with-inherited]' >&2; exit 2
fi
python3 "$ROOT/scripts/check_v4219_physical_fidelity.py"
python3 "$ROOT/scripts/verify_v42119_manifest.py"
echo 'PASS: v4.21.19 source-level gate; native APK and physical-device tests NOT run'
