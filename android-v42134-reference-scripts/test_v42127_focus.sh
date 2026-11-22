#!/usr/bin/env bash
set -euo pipefail
ROOT="$(cd "$(dirname "$0")/.." && pwd)"
cd "$ROOT"
OUT="$ROOT/engine-tests/out-v42127"
UI="$ROOT/engine-tests/android-stub-classes-v42127"
mkdir -p "$OUT" "$UI"
javac --release 17 -encoding UTF-8 -d "$OUT" "$ROOT"/app/src/main/java/com/novacalc/app/math/*.java \
  "$ROOT/engine-tests/V42126PhysicalParityMathTest.java"
java -cp "$OUT" V42126PhysicalParityMathTest
find "$ROOT/engine-tests/android-stubs" -name '*.java' -print0 | xargs -0 javac --release 17 -encoding UTF-8 -d "$UI"
find "$ROOT/app/src/main/java" -name '*.java' -print0 | xargs -0 javac --release 17 -encoding UTF-8 -cp "$UI" -d "$UI"
javac --release 17 -encoding UTF-8 -cp "$UI" -d "$UI" "$ROOT/engine-tests/V42126PhysicalInputOutputUiTest.java"
java -cp "$UI" V42126PhysicalInputOutputUiTest
javac --release 17 -encoding UTF-8 -cp "$UI" -d "$UI" "$ROOT/engine-tests/V42127OriginalModelSetupUiTest.java"
java -cp "$UI" V42127OriginalModelSetupUiTest
if [[ "${1:-}" == "--inherited" ]]; then
  for n in CWRegressionTest V420CommercialTest V4203CommercialDisplayAndKeyTest V4204CommercialContinuationAndCorrectionTest; do
    javac --release 17 -encoding UTF-8 -cp "$OUT" -d "$OUT" "$ROOT/engine-tests/$n.java"
    java -cp "$OUT" "$n"
  done
  for n in V4211PhysicalSubmenuUiTest V4184LcdMenuOverlayUiTest V4203CommercialDisplayUiTest V4207CommercialKeypadLayoutUiTest V4213FourModeAcceptanceAudit V42125UniversalFeedbackTest V42124AdvancedUiTest; do
    javac --release 17 -encoding UTF-8 -cp "$UI" -d "$UI" "$ROOT/engine-tests/$n.java"
    java -cp "$UI" "$n"
  done
  for n in V42124PhasePortraitTest V42123GraphMathTest V42122EngineeringTest V42121ProgressiveTest; do
    javac --release 17 -encoding UTF-8 -cp "$OUT" -d "$OUT" "$ROOT/engine-tests/$n.java"
    java -cp "$OUT" "$n"
  done
fi
export PYTHONUTF8=1
python3 scripts/check_v42127_fidelity.py
python3 scripts/verify_v42127_manifest.py
printf 'PASS: v4.21.27 original-model identity and ES setup source gate; native Android and original hardware acceptance separate.\n'
