#!/usr/bin/env bash
# Reproducible targeted headless tests (not a substitute for native device verification).
set -euo pipefail
ROOT="$(cd "$(dirname "${BASH_SOURCE[0]}")/.." && pwd)"
VERSION="$(tr -d '\r\n' < "$ROOT/VERSION")"
JAR="${ARCMATH_TEST_JAR:-$ROOT/desktop/dist/ArcMathStudio-Desktop-v$VERSION.jar}"
if [[ ! -f "$JAR" ]]; then
  [[ -z "${ARCMATH_TEST_JAR:-}" ]] || { echo "Missing explicit test JAR: $JAR" >&2; exit 2; }
  bash "$ROOT/scripts/build_desktop.sh"
fi
TEST="$(mktemp -d)"
trap 'rm -rf "$TEST"' EXIT
CAPTURES="${1:-$TEST/captures}"
mkdir -p "$CAPTURES"
mapfile -d '' tests < <(find "$ROOT/desktop/tests" -maxdepth 1 -name '*.java' -print0 | sort -z)
javac --release 17 -encoding UTF-8 -cp "$JAR" -d "$TEST" "${tests[@]}"
CP="$JAR:$TEST"
for name in HF9KeyboardMenuTest ShiftedQuadraticKeyProbe V4269WindowsTableStateParityTest V4263Android42137ParityTest DesktopBrandingResourceAudit PhysicalLinearPowerPropertyOracle EngineeringSymbolPropertyOracle PhysicalPowerPostfixPropertyOracle PhysicalConversionPropertyOracle SpreadsheetBatchCacheAudit SpreadsheetReferencePropertyOracle CommercialRareWorkflowAudit PhysicalBaseNPropertyOracle ScientificDeviceMemoryAudit PhysicalStatisticsPrecisionAudit CommercialRegisterLimitAudit PhysicalDecimalPrecisionAudit PhysicalDiscreteComplexAudit PhysicalRoundingAudit PhysicalCalculusPropertyOracle PhysicalCalculusAudit StreamedArgumentsAudit PhysicalShiftKeyAudit EsMultiStatementAudit TableSheetEnterAudit SpreadsheetManualAudit SpreadsheetEdgeAudit StructuredFractionAudit FractionErrorAudit CoefficientCommitAudit FractionPropertyOracle PhysicalRangeAudit PhysicalRangePropertyOracle PhysicalFollowupAudit CommercialManualFollowupAudit CommercialLedgerAudit CommercialCorrectionFocusAudit CommercialAddModeAudit CommercialCorrectionPropertyAudit EsStructuredMemoryAudit CwStatInputContextAudit TableLiveSetupAudit BaseAnswerAudit RealModeIsolationAudit TouchPaintClipAudit HF8PhysicalWorkflowTest; do
    java -Djava.awt.headless=true -Darcmath.userDataDir="$TEST/state-$name" -cp "$CP" "com.novacalc.desktop.$name"
done
for name in PhysicalEsTokenCapacityAudit SpreadsheetEColumnReferenceAudit PhysicalDraftViewportAudit PhysicalPowerGroupingArtworkAudit PhysicalComplexExactDisplayAudit PhysicalComplexDecimalAudit TouchQuickAccessAudit AllKeyTouchHitAudit PhysicalOddRootAudit PhysicalRandomTokenAudit PhysicalRandomDisplayAudit PhysicalExactAnsExpressionAudit PhysicalLinearPowerAudit PhysicalVariableExactMemoryAudit CwVariableGridGeometryAudit CwVariableFunctionAudit CwScientificTokenAudit PhysicalPowerPostfixAudit PhysicalCalculusKeyWorkflowAudit EngineeringSymbolAudit StructuredNaturalFunctionAudit CatalogModeRestrictionAudit PhysicalCursorReplayAudit DistributionMemoryPersistenceAudit PhysicalDistributionPrecisionAudit StructuredErrorRecoveryAudit CoefficientManualArtworkAudit RatioManualArtworkAudit StatefulModeRotationAudit PhysicalBaseNWorkflowAudit PhysicalExponentialKeyAudit RegisterScalarContextAudit PhysicalRegisterMemoryAudit DecimalRegisterCoreAudit PhysicalCoordinatePrecisionAudit PhysicalRareFunctionAudit PhysicalSexagesimalAudit PhysicalStatisticsMemoryAudit PhysicalNonlinearRegressionAudit EquationPageArtworkAudit PhysicalDisplayPrecisionAudit PhysicalSpreadsheetPrecisionAudit PhysicalTablePrecisionAudit PhysicalHighDegreeAudit PhysicalLinearAlgebraAudit InequalityArtworkAudit PhysicalEquationPrecisionAudit MathBoxManualArtworkAudit PhysicalCalcSolveFollowupAudit IndicatorArtworkAudit DistributionParameterManualAudit DistributionListManualAudit PhysicalProfileArtworkAudit CwMenuArtworkAudit SpreadsheetArtworkAudit SpreadsheetWorkflowAudit StructuredNaturalFractionAudit FractionManualAudit FractionConversionAudit CoordinateContextAudit EsErrorManualAudit EsSolveManualPromptAudit RotationPointerAudit TouchLargeKeyAudit AdvancedDiscoverabilityAudit; do
    java -Djava.awt.headless=true -Darcmath.userDataDir="$TEST/state-$name" -cp "$CP" "com.novacalc.desktop.$name" "$CAPTURES"
done

java -Djava.awt.headless=true -cp "$CP" com.novacalc.desktop.DistributionProbabilityOracle "$ROOT/desktop/tests/fixtures/distribution_reference.csv"
java -Djava.awt.headless=true -cp "$CP" com.novacalc.desktop.PhysicalDistributionPropertyOracle "$ROOT/desktop/tests/fixtures/physical_distribution_decimal_reference.csv"
java -Djava.awt.headless=true -cp "$CP" com.novacalc.desktop.PhysicalDecimalPropertyOracle "$ROOT/desktop/tests/fixtures/decimal_reference.csv"
java -Djava.awt.headless=true -cp "$CP" com.novacalc.desktop.PhysicalRegressionPropertyOracle "$ROOT/desktop/tests/fixtures/stat_regression_reference.csv"
java -Djava.awt.headless=true -cp "$CP" com.novacalc.desktop.PhysicalTranscendentalPropertyOracle "$ROOT/desktop/tests/fixtures/transcendental_reference.csv"
java -Djava.awt.headless=true -cp "$CP" com.novacalc.desktop.PhysicalTrigPropertyOracle "$ROOT/desktop/tests/fixtures/trig_reference.csv"
java -Djava.awt.headless=true -cp "$CP" com.novacalc.desktop.PhysicalOddRootPropertyOracle "$ROOT/desktop/tests/fixtures/odd_root_reference.csv"
java -Djava.awt.headless=true -cp "$CP" com.novacalc.desktop.PhysicalCoordinatePropertyOracle "$ROOT/desktop/tests/fixtures/coordinate_reference.csv"
java -Djava.awt.headless=true -cp "$CP" com.novacalc.desktop.PhysicalComplexPropertyOracle "$ROOT/desktop/tests/fixtures/complex_decimal_reference.csv"
java -Djava.awt.headless=true -cp "$CP" com.novacalc.desktop.SpreadsheetImplicitReferenceOracle
