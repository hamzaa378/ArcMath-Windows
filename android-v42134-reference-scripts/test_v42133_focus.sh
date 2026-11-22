#!/usr/bin/env bash
set -euo pipefail
ROOT="$(cd "$(dirname "$0")/.." && pwd)"
cd "$ROOT"
export PYTHONUTF8=1
OUT="$ROOT/engine-tests/out-v42133"
UI="$ROOT/engine-tests/android-stub-classes-v42133"
mkdir -p "$OUT" "$UI"
javac --release 17 -encoding UTF-8 -d "$OUT" app/src/main/java/com/novacalc/app/math/*.java \
  engine-tests/V42132GroupingAndStatsMathTest.java engine-tests/V42133HigherMathematicsTest.java engine-tests/V42128QrAndManualMathTest.java engine-tests/V42126PhysicalParityMathTest.java engine-tests/V42129SensitivityTest.java engine-tests/V42130CorrelatedUncertaintyTest.java engine-tests/V42130DistributionAndProvenanceTest.java
java -cp "$OUT" V42133HigherMathematicsTest
java -cp "$OUT" V42132GroupingAndStatsMathTest
java -cp "$OUT" V42130CorrelatedUncertaintyTest
java -cp "$OUT" V42130DistributionAndProvenanceTest
java -cp "$OUT" V42129SensitivityTest
java -cp "$OUT" V42128QrAndManualMathTest
java -cp "$OUT" V42126PhysicalParityMathTest
find engine-tests/android-stubs -name '*.java' -print0 | xargs -0 javac --release 17 -encoding UTF-8 -d "$UI"
find app/src/main/java -name '*.java' -print0 | xargs -0 javac --release 17 -encoding UTF-8 -cp "$UI" -d "$UI"
javac --release 17 -encoding UTF-8 -cp "$UI" -d "$UI" \
  engine-tests/V42132UiFormattingAndBrandingTest.java \
  engine-tests/V42128QrAndAdvancedUiTest.java \
  engine-tests/V42127OriginalModelSetupUiTest.java \
  engine-tests/V42126PhysicalInputOutputUiTest.java
javac --release 17 -encoding UTF-8 -cp "$UI" -d "$UI" engine-tests/V42129SafeImportUiTest.java engine-tests/V42130UiAndRecoveryTest.java engine-tests/V42131TableInputOutputUiTest.java
javac --release 17 -encoding UTF-8 -d "$UI" engine-tests/V42133AdvancedUiAuditTest.java
java -cp "$UI" V42133AdvancedUiAuditTest
java -cp "$UI" V42132UiFormattingAndBrandingTest
java -cp "$UI" V42131TableInputOutputUiTest
java -cp "$UI" V42130UiAndRecoveryTest
java -cp "$UI" V42129SafeImportUiTest
java -cp "$UI" V42128QrAndAdvancedUiTest
java -cp "$UI" V42127OriginalModelSetupUiTest
java -cp "$UI" V42126PhysicalInputOutputUiTest
if [[ "${1:-}" == "--inherited" ]];then
  for n in CWRegressionTest V420CommercialTest V4203CommercialDisplayAndKeyTest V4204CommercialContinuationAndCorrectionTest V42124PhasePortraitTest V42123GraphMathTest V42122EngineeringTest;do
    javac --release 17 -encoding UTF-8 -cp "$OUT" -d "$OUT" "engine-tests/$n.java"
    java -cp "$OUT" "$n"
  done
  for n in V4211PhysicalSubmenuUiTest V4184LcdMenuOverlayUiTest V4203CommercialDisplayUiTest V4207CommercialKeypadLayoutUiTest V4213FourModeAcceptanceAudit V42125UniversalFeedbackTest V42124AdvancedUiTest;do
    javac --release 17 -encoding UTF-8 -cp "$UI" -d "$UI" "engine-tests/$n.java"
    java -cp "$UI" "$n"
  done
fi
python3 scripts/check_v42128_fidelity.py
python3 scripts/check_v2_ui_contracts.py
python3 scripts/verify_v42133_manifest.py
printf 'PASS: v4.21.33 higher mathematics, QR audit contract, inherited source regression, and protected-mode gate. Native APK/device verification separate.\n'
