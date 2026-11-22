#!/usr/bin/env bash
set -euo pipefail
ROOT="$(cd "$(dirname "$0")/.." && pwd)"
cd "$ROOT"
OUT="$ROOT/engine-tests/out-v42125"
UI="$ROOT/engine-tests/android-stub-classes-v42125"
mkdir -p "$OUT" "$UI"
javac --release 17 -encoding UTF-8 -d "$OUT" "$ROOT"/app/src/main/java/com/novacalc/app/math/*.java \
    "$ROOT/engine-tests/V42124PhasePortraitTest.java" \
    "$ROOT/engine-tests/V42123GraphMathTest.java" \
    "$ROOT/engine-tests/V42122EngineeringTest.java" \
    "$ROOT/engine-tests/V42121ProgressiveTest.java" \
    "$ROOT/engine-tests/V42121OnlineReferenceTest.java"
for n in V42124PhasePortraitTest V42123GraphMathTest V42122EngineeringTest V42121ProgressiveTest V42121OnlineReferenceTest; do java -cp "$OUT" "$n"; done
find "$ROOT/engine-tests/android-stubs" -name '*.java' -print0 | xargs -0 javac --release 17 -encoding UTF-8 -d "$UI"
find "$ROOT/app/src/main/java" -name '*.java' -print0 | xargs -0 javac --release 17 -encoding UTF-8 -cp "$UI" -d "$UI"
javac --release 17 -encoding UTF-8 -cp "$UI" -d "$UI" \
    "$ROOT/engine-tests/V42125UniversalFeedbackTest.java" \
    "$ROOT/engine-tests/V42124AdvancedUiTest.java" \
    "$ROOT/engine-tests/V42123AdvancedUiTest.java" \
    "$ROOT/engine-tests/V42122AdvancedUiTest.java" \
    "$ROOT/engine-tests/V42121AdvancedUiTest.java"
for n in V42125UniversalFeedbackTest V42124AdvancedUiTest V42123AdvancedUiTest V42122AdvancedUiTest V42121AdvancedUiTest; do java -cp "$UI" "$n"; done
if [[ "${1:-}" == '--inherited' ]]; then
  for n in V42120AdvancedDepthTest V42119AdvancedDepthTest V42118AdvancedDiagnosticsTest V42117FiveLabsTest V42116AdvancedIntegrationTest V42115ExactCasGeometryTest V42113IntegratedAdvancedCoreTest; do
    javac --release 17 -encoding UTF-8 -cp "$OUT" -d "$OUT" "$ROOT/engine-tests/$n.java"
    java -cp "$OUT" "$n"
  done
  for n in V42120AdvancedUiTest V42119AdvancedUiTest V42118AdvancedUiTest V42117FiveLabsUiTest V42116SurfaceUiTest V42113IntegratedUiTest; do
    javac --release 17 -encoding UTF-8 -cp "$UI" -d "$UI" "$ROOT/engine-tests/$n.java"
    java -cp "$UI" "$n"
  done
fi
export PYTHONUTF8=1
python3 "$ROOT/scripts/check_v42125_physical_fidelity.py"
python3 "$ROOT/scripts/verify_v42125_manifest.py"
echo 'PASS: ArcMath Studio v4.21.25 universal feedback verified source gate. Native Android APK and phone acceptance separate.'
