#!/usr/bin/env bash
set -euo pipefail
ROOT="$(cd "$(dirname "$0")/.." && pwd)"
cd "$ROOT"
OUT="$ROOT/engine-tests/out"
UI="$ROOT/engine-tests/android-stub-classes"
mkdir -p "$OUT" "$UI"
javac --release 17 -encoding UTF-8 -d "$OUT" \
  "$ROOT"/app/src/main/java/com/novacalc/app/math/*.java "$ROOT/engine-tests/V42120AdvancedDepthTest.java"
java -cp "$OUT" V42120AdvancedDepthTest
bash "$ROOT/scripts/check_android_sources_with_stubs.sh"
javac --release 17 -encoding UTF-8 -cp "$UI" -d "$UI" "$ROOT/engine-tests/V42120AdvancedUiTest.java"
java -cp "$UI" V42120AdvancedUiTest
if [[ "${1:-}" == "--inherited" ]]; then
  for test in V42119AdvancedDepthTest V42118AdvancedDiagnosticsTest V42117FiveLabsTest V42116AdvancedIntegrationTest V42115ExactCasGeometryTest V42113IntegratedAdvancedCoreTest; do
    javac --release 17 -encoding UTF-8 -cp "$OUT" -d "$OUT" "$ROOT/engine-tests/$test.java"
    java -cp "$OUT" "$test"
  done
  for test in V42119AdvancedUiTest V42118AdvancedUiTest V42117FiveLabsUiTest V42116SurfaceUiTest V42113IntegratedUiTest; do
    javac --release 17 -encoding UTF-8 -cp "$UI" -d "$UI" "$ROOT/engine-tests/$test.java"
    java -cp "$UI" "$test"
  done
fi
python3 "$ROOT/scripts/check_v4219_physical_fidelity.py"
python3 "$ROOT/scripts/verify_v42120_manifest.py"
echo 'PASS: v4.21.20 source gate (not native APK/device acceptance).'
