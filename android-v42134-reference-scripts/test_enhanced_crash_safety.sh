#!/usr/bin/env bash
set -euo pipefail
ROOT="$(cd "$(dirname "$0")/.." && pwd)"
bash "$ROOT/scripts/check_android_sources_with_stubs.sh"
mkdir -p "$ROOT/engine-tests/out"
javac --release 17 -encoding UTF-8 -d "$ROOT/engine-tests/out" "$ROOT"/app/src/main/java/com/novacalc/app/math/*.java "$ROOT/engine-tests/EnhancedGraphG1Test.java" "$ROOT/engine-tests/BaseNCrashEdgeTest.java" "$ROOT/engine-tests/V4206CurveGeometryTest.java"
for test in EnhancedGraphG1Test BaseNCrashEdgeTest V4206CurveGeometryTest; do
  java -cp "$ROOT/engine-tests/out" "$test"
done
javac --release 17 -encoding UTF-8 -cp "$ROOT/engine-tests/android-stub-classes" -d "$ROOT/engine-tests/android-stub-classes"   "$ROOT/engine-tests/EnhancedGraphG1UiTest.java" "$ROOT/engine-tests/MenuCrashSafetyTest.java" "$ROOT/engine-tests/MenuDispatchFuzzTest.java" "$ROOT/engine-tests/V4191BaseNRenderingAndESLegendTest.java" "$ROOT/engine-tests/V4191BaseNConversionAdditionUiTest.java" "$ROOT/engine-tests/V4206EnhancedCurvesUiTest.java" "$ROOT/engine-tests/V4206CommercialHeldReviewUiTest.java"
for test in EnhancedGraphG1UiTest MenuCrashSafetyTest MenuDispatchFuzzTest V4191BaseNRenderingAndESLegendTest V4191BaseNConversionAdditionUiTest V4206EnhancedCurvesUiTest V4206CommercialHeldReviewUiTest; do
  java -Xmx768m -cp "$ROOT/engine-tests/android-stub-classes" "$test"
done

# v4.21: new curve tracing must be safe for undefined and boundary parameters.
javac --release 17 -encoding UTF-8 -cp "$ROOT/engine-tests/out" -d "$ROOT/engine-tests/out" "$ROOT/engine-tests/V4210ExtraCurveTraceTest.java"
java -cp "$ROOT/engine-tests/out" V4210ExtraCurveTraceTest
