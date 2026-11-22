#!/usr/bin/env bash
set -euo pipefail
ROOT="$(cd "$(dirname "$0")/.." && pwd)"
cd "$ROOT"
OUT="$ROOT/engine-tests/out"
UI="$ROOT/engine-tests/android-stub-classes"
mkdir -p "$OUT" "$UI"
javac --release 17 -encoding UTF-8 -d "$OUT" "$ROOT"/app/src/main/java/com/novacalc/app/math/*.java \
  "$ROOT/engine-tests/V42122EngineeringTest.java" "$ROOT/engine-tests/V42121ProgressiveTest.java" \
  "$ROOT/engine-tests/V42121OnlineReferenceTest.java"
java -cp "$OUT" V42122EngineeringTest
java -cp "$OUT" V42121ProgressiveTest
java -cp "$OUT" V42121OnlineReferenceTest
bash "$ROOT/scripts/check_android_sources_with_stubs.sh"
javac --release 17 -encoding UTF-8 -cp "$UI" -d "$UI" \
  "$ROOT/engine-tests/V42122AdvancedUiTest.java" "$ROOT/engine-tests/V42121AdvancedUiTest.java"
java -cp "$UI" V42122AdvancedUiTest
java -cp "$UI" V42121AdvancedUiTest
if [[ "${1:-}" == "--inherited" ]]; then
  for n in V42120AdvancedDepthTest V42119AdvancedDepthTest V42118AdvancedDiagnosticsTest V42117FiveLabsTest V42116AdvancedIntegrationTest V42115ExactCasGeometryTest V42113IntegratedAdvancedCoreTest; do
    javac --release 17 -encoding UTF-8 -cp "$OUT" -d "$OUT" "$ROOT/engine-tests/$n.java"
    java -cp "$OUT" "$n"
  done
  for n in V42120AdvancedUiTest V42119AdvancedUiTest V42118AdvancedUiTest V42117FiveLabsUiTest V42116SurfaceUiTest V42113IntegratedUiTest; do
    javac --release 17 -encoding UTF-8 -cp "$UI" -d "$UI" "$ROOT/engine-tests/$n.java"
    java -cp "$UI" "$n"
  done
fi
python3 "$ROOT/scripts/check_v4219_physical_fidelity.py"
python3 "$ROOT/scripts/verify_v42122_manifest.py"
echo 'PASS: v4.21.22 verified source gate; native APK and phone checks separate.'
