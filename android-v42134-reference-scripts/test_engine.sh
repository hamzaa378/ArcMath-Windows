#!/usr/bin/env bash
set -euo pipefail
ROOT="$(cd "$(dirname "$0")/.." && pwd)"
mkdir -p "$ROOT/engine-tests/out"
javac --release 17 -encoding UTF-8 -d "$ROOT/engine-tests/out" "$ROOT"/app/src/main/java/com/novacalc/app/math/*.java "$ROOT"/engine-tests/EngineTest.java "$ROOT"/engine-tests/FeatureRegressionTest.java "$ROOT"/engine-tests/CWRegressionTest.java "$ROOT"/engine-tests/GraphRegressionTest.java "$ROOT"/engine-tests/PhysicalKeysTest.java "$ROOT"/engine-tests/StatisticsEditorTest.java "$ROOT"/engine-tests/RealCalculatorWorkflowTest.java "$ROOT"/engine-tests/VectorExpressionTest.java "$ROOT"/engine-tests/ParityExpansionTest.java "$ROOT"/engine-tests/StatisticsParityTest.java "$ROOT"/engine-tests/FractionPowerParityTest.java "$ROOT"/engine-tests/StatisticsFlowFormattingTest.java "$ROOT"/engine-tests/V2MathIOAndDisplayTest.java "$ROOT"/engine-tests/V2NavigationAndMathBoxTest.java "$ROOT"/engine-tests/BaseNAndTableParityTest.java "$ROOT"/engine-tests/ManualParityV22Test.java "$ROOT"/engine-tests/V24ParityRegressionTest.java
java -cp "$ROOT/engine-tests/out" EngineTest
java -cp "$ROOT/engine-tests/out" FeatureRegressionTest
java -cp "$ROOT/engine-tests/out" CWRegressionTest

java -cp "$ROOT/engine-tests/out" GraphRegressionTest

java -cp "$ROOT/engine-tests/out" PhysicalKeysTest
java -cp "$ROOT/engine-tests/out" StatisticsEditorTest

javac --release 17 -encoding UTF-8 -cp "$ROOT/engine-tests/out" -d "$ROOT/engine-tests/out" "$ROOT/engine-tests/CatalogParityTest.java"
java -cp "$ROOT/engine-tests/out" CatalogParityTest
java -cp "$ROOT/engine-tests/out" RealCalculatorWorkflowTest
java -cp "$ROOT/engine-tests/out" VectorExpressionTest

java -cp "$ROOT/engine-tests/out" ParityExpansionTest

java -cp "$ROOT/engine-tests/out" StatisticsParityTest

java -cp "$ROOT/engine-tests/out" FractionPowerParityTest
java -cp "$ROOT/engine-tests/out" StatisticsFlowFormattingTest

java -cp "$ROOT/engine-tests/out" V2MathIOAndDisplayTest

java -cp "$ROOT/engine-tests/out" V2NavigationAndMathBoxTest

java -cp "$ROOT/engine-tests/out" BaseNAndTableParityTest
java -cp "$ROOT/engine-tests/out" ManualParityV22Test

javac --release 17 -encoding UTF-8 -cp "$ROOT/engine-tests/out" -d "$ROOT/engine-tests/out" "$ROOT/engine-tests/V23TableTest.java"
java -cp "$ROOT/engine-tests/out" V23TableTest

java -cp "$ROOT/engine-tests/out" V24ParityRegressionTest

# Manual-verified quadratic/cubic vertex pages and paired-data min(y).
javac --release 17 -encoding UTF-8 -cp "$ROOT/engine-tests/out" -d "$ROOT/engine-tests/out" "$ROOT/engine-tests/V25PolynomialParityTest.java"
java -cp "$ROOT/engine-tests/out" V25PolynomialParityTest

javac --release 17 -encoding UTF-8 -cp "$ROOT/engine-tests/out" -d "$ROOT/engine-tests/out" "$ROOT/engine-tests/V25MathIOEntryTest.java"
java -cp "$ROOT/engine-tests/out" V25MathIOEntryTest

javac --release 17 -encoding UTF-8 -cp "$ROOT/engine-tests/out" -d "$ROOT/engine-tests/out" "$ROOT/engine-tests/V25SpreadsheetReferenceTest.java"
java -cp "$ROOT/engine-tests/out" V25SpreadsheetReferenceTest

# v3.0 deliberately preserves exact physical-key paths where verified.
javac --release 17 -encoding UTF-8 -cp "$ROOT/engine-tests/out" -d "$ROOT/engine-tests/out" "$ROOT/engine-tests/V30PhysicalPathsTest.java"
java -cp "$ROOT/engine-tests/out" V30PhysicalPathsTest

# v3.1 independent user-selectable TABLE density, nonphysical extra capacity,
# and optional engineering-symbol display: preserve physical limits by default.
javac --release 17 -encoding UTF-8 -cp "$ROOT/engine-tests/out" -d "$ROOT/engine-tests/out" "$ROOT/engine-tests/V31DisplayAndTableTest.java"
java -cp "$ROOT/engine-tests/out" V31DisplayAndTableTest

# v3.3 conservative exact-symbolic results and nested MathIO/menu regression suite.
javac --release 17 -encoding UTF-8 -cp "$ROOT/engine-tests/out" -d "$ROOT/engine-tests/out" "$ROOT/engine-tests/V33MathIOAndMenuTest.java"
java -cp "$ROOT/engine-tests/out" V33MathIOAndMenuTest

# Original CW catalog category paths, registered-function context and table retention.
javac --release 17 -encoding UTF-8 -cp "$ROOT/engine-tests/out" -d "$ROOT/engine-tests/out" "$ROOT/engine-tests/V33CatalogFunctionTableTest.java"
java -cp "$ROOT/engine-tests/out" V33CatalogFunctionTableTest

# Original CW MathI INS and SHIFT-arrow template-boundary paths.
javac --release 17 -encoding UTF-8 -cp "$ROOT/engine-tests/out" -d "$ROOT/engine-tests/out" "$ROOT/engine-tests/V35PhysicalEditingTest.java"
java -cp "$ROOT/engine-tests/out" V35PhysicalEditingTest

# v3.6 immutable structural MathIO slots, logarithmic base/index roots,
# atomic editing, nested rendering and bounded randomized edit sequences.
javac --release 17 -encoding UTF-8 -cp "$ROOT/engine-tests/out" -d "$ROOT/engine-tests/out" "$ROOT/engine-tests/V36StructuredMathIOTest.java"
java -cp "$ROOT/engine-tests/out" V36StructuredMathIOTest

# v3.7 manual-referenced MathIO editing and renderer acceptance, including
# protected selections, physical exponent glyphs and long-expression overflow.
javac --release 17 -encoding UTF-8 -cp "$ROOT/engine-tests/out" -d "$ROOT/engine-tests/out" "$ROOT/engine-tests/V37MathIOAcceptanceTest.java"
java -cp "$ROOT/engine-tests/out" V37MathIOAcceptanceTest

# v3.8 independent MathIO document AST, touch anchors, selection and fuzz.
javac --release 17 -encoding UTF-8 -cp "$ROOT/engine-tests/out" -d "$ROOT/engine-tests/out" "$ROOT/engine-tests/V38AstAndHitTestingTest.java"
java -Xmx768m -cp "$ROOT/engine-tests/out" V38AstAndHitTestingTest

# v3.9 CW Ratio, Solver, Simul Equation, Inequality, Distribution,
# Vector and Base-N mathematical parity checks from official examples.
javac --release 17 -encoding UTF-8 -cp "$ROOT/engine-tests/out" -d "$ROOT/engine-tests/out" "$ROOT/engine-tests/V39ModeEngineTest.java"
java -cp "$ROOT/engine-tests/out" V39ModeEngineTest

# v4.0 reset policy, distribution ordering/row errors and matrix dimension parity.
javac --release 17 -encoding UTF-8 -cp "$ROOT/engine-tests/out" -d "$ROOT/engine-tests/out" "$ROOT/engine-tests/V40ModeEngineTest.java"
java -cp "$ROOT/engine-tests/out" V40ModeEngineTest

# v4.1 persistent AST editing, calculus and conservative exact symbolic output.
javac --release 17 -encoding UTF-8 -cp "$ROOT/engine-tests/out" -d "$ROOT/engine-tests/out" "$ROOT/engine-tests/V41AstAndSymbolicTest.java"
java -Xmx768m -cp "$ROOT/engine-tests/out" V41AstAndSymbolicTest

# v4.1 follow-up: ordinary parenthesized syntax and MathIO template selection
# must be owned by one AST, not reconstructed display strings.
javac --release 17 -encoding UTF-8 -cp "$ROOT/engine-tests/out" -d "$ROOT/engine-tests/out" "$ROOT/engine-tests/V41AstNestedEditorTest.java"
java -Xmx768m -cp "$ROOT/engine-tests/out" V41AstNestedEditorTest

# v4.2 AST-transaction and conservative exact-algebra regression.
javac --release 17 -encoding UTF-8 -cp "$ROOT/engine-tests/out" -d "$ROOT/engine-tests/out" "$ROOT/engine-tests/V42AstSymbolicParityTest.java"
java -Xmx768m -cp "$ROOT/engine-tests/out" V42AstSymbolicParityTest

# v4.3 authoritative AST caret navigation, symbolic exactness and differential evaluation.
javac --release 17 -encoding UTF-8 -cp "$ROOT/engine-tests/out" -d "$ROOT/engine-tests/out" "$ROOT/engine-tests/V43AstParityTest.java"
java -Xmx768m -cp "$ROOT/engine-tests/out" V43AstParityTest

# v4.3 exact literal-coefficient Ratio output and common coefficient hit geometry.
javac --release 17 -encoding UTF-8 -cp "$ROOT/engine-tests/out" -d "$ROOT/engine-tests/out" "$ROOT/engine-tests/V43RatioEquationGeometryTest.java"
java -cp "$ROOT/engine-tests/out" V43RatioEquationGeometryTest

# v4.3 AST handles incomplete parentheses and function calls as tree nodes.
javac --release 17 -encoding UTF-8 -cp "$ROOT/engine-tests/out" -d "$ROOT/engine-tests/out" "$ROOT/engine-tests/V43ExpandedAstTest.java"
java -cp "$ROOT/engine-tests/out" V43ExpandedAstTest

# v4.4 source-level MathIO parity: EXP input, implicit priority,
# exact surd sign decisions and AST-owned calculus/power templates.
for test in V44AstNumericParityTest V44SymbolicTreeExpansionTest; do
  javac --release 17 -encoding UTF-8 -cp "$ROOT/engine-tests/out" -d "$ROOT/engine-tests/out" "$ROOT/engine-tests/${test}.java"
  java -Xmx768m -cp "$ROOT/engine-tests/out" "$test"
done

# v4.5 one-authoritative-parser migration proof; no legacy string fallback.
python3 "$ROOT/scripts/check_no_legacy_parser.py"
javac --release 17 -encoding UTF-8 -cp "$ROOT/engine-tests/out" -d "$ROOT/engine-tests/out" "$ROOT/engine-tests/V45UnifiedAstTest.java"
java -cp "$ROOT/engine-tests/out" V45UnifiedAstTest

# v4.6 numerical CW Solver parity, supported implicit products and AST consistency.
javac --release 17 -encoding UTF-8 -cp "$ROOT/engine-tests/out" -d "$ROOT/engine-tests/out" "$ROOT/engine-tests/V46SolverAndCompatibilityTest.java"
java -cp "$ROOT/engine-tests/out" V46SolverAndCompatibilityTest

# v4.7 CW SHIFT+plus DMS is evaluated by the same AST (no legacy parser).
javac --release 17 -encoding UTF-8 -cp "$ROOT/engine-tests/out" \
    -d "$ROOT/engine-tests/out" "$ROOT/engine-tests/V47SexagesimalAndLegendsTest.java"
java -cp "$ROOT/engine-tests/out" V47SexagesimalAndLegendsTest

# v4.13: EXP source token renders as 10^ superscript while retaining AST math.
javac --release 17 -encoding UTF-8 -cp "$ROOT/engine-tests/out" \
    -d "$ROOT/engine-tests/out" "$ROOT/engine-tests/V413ScientificLayoutTest.java"
java -cp "$ROOT/engine-tests/out" V413ScientificLayoutTest

# v4.14: solver/Distribution/Statistics numeric boundaries and LCD constant glyphs.
javac --release 17 -encoding UTF-8 -cp "$ROOT/engine-tests/out" -d "$ROOT/engine-tests/out" "$ROOT/engine-tests/V414EquationDistributionStatisticsEngineTest.java"
java -cp "$ROOT/engine-tests/out" V414EquationDistributionStatisticsEngineTest

# v4.18 readable probabilities and guaranteed recovery of every original value digit.
javac --release 17 -encoding UTF-8 -cp "$ROOT/engine-tests/out" -d "$ROOT/engine-tests/out" "$ROOT/engine-tests/V418NumericPreviewTest.java"
java -cp "$ROOT/engine-tests/out" V418NumericPreviewTest

# v4.18.1: invalid boundaries across Distribution, Base-N, Solver, Sheet, Matrix and Vector.
javac --release 17 -encoding UTF-8 -cp "$ROOT/engine-tests/out" -d "$ROOT/engine-tests/out" "$ROOT/engine-tests/V4181InvalidBoundaryTest.java"
java -cp "$ROOT/engine-tests/out" V4181InvalidBoundaryTest

# Independent commercial desk calculator engines for DJ-120D and MJ-12D.
javac --release 17 -encoding UTF-8 -cp "$ROOT/engine-tests/out" -d "$ROOT/engine-tests/out"   "$ROOT/engine-tests/V420CommercialTest.java" "$ROOT/engine-tests/V420CommercialFuzzTest.java"
java -cp "$ROOT/engine-tests/out" V420CommercialTest
java -cp "$ROOT/engine-tests/out" V420CommercialFuzzTest

# v4.20.1: verified markup profit, GT correction, native GO TO, fixed
# selectors, independent session snapshots and cross-model isolation.
javac --release 17 -encoding UTF-8 -cp "$ROOT/engine-tests/out" -d "$ROOT/engine-tests/out" "$ROOT/engine-tests/V4201CommercialParityTest.java"
java -cp "$ROOT/engine-tests/out" V4201CommercialParityTest

# v4.20.2: Casio final-result ANS review, rear memory clear and safe snapshots.
javac --release 17 -encoding UTF-8 -cp "$ROOT/engine-tests/out" -d "$ROOT/engine-tests/out" "$ROOT/engine-tests/V4202CommercialRearResetReviewTest.java"
java -cp "$ROOT/engine-tests/out" V4202CommercialRearResetReviewTest

# v4.20.3: physical DISP setup, review indicators and bounded 12-digit input.
javac --release 17 -encoding UTF-8 -cp "$ROOT/engine-tests/out" -d "$ROOT/engine-tests/out" "$ROOT/engine-tests/V4203CommercialDisplayAndKeyTest.java"
java -cp "$ROOT/engine-tests/out" V4203CommercialDisplayAndKeyTest

# v4.20.4: exact continuation step counts, transactional multi-result CORRECT,
# GT reconciliation and bounded 150-step review for both commercial models.
javac --release 17 -encoding UTF-8 -cp "$ROOT/engine-tests/out" -d "$ROOT/engine-tests/out" "$ROOT/engine-tests/V4204CommercialContinuationAndCorrectionTest.java"
java -cp "$ROOT/engine-tests/out" V4204CommercialContinuationAndCorrectionTest

# v4.20.5: Enhanced-only numerical calculus and commercial correction boundaries.
javac --release 17 -encoding UTF-8 -cp "$ROOT/engine-tests/out" -d "$ROOT/engine-tests/out" "$ROOT/engine-tests/V4205EnhancedCommercialBoundaryTest.java"
java -cp "$ROOT/engine-tests/out" V4205EnhancedCommercialBoundaryTest
# v4.20.6: Enhanced parametric/polar sampled curves, shared limit and no memory mutation.
javac --release 17 -encoding UTF-8 -cp "$ROOT/engine-tests/out" -d "$ROOT/engine-tests/out" "$ROOT/engine-tests/V4206CurveGeometryTest.java"
java -cp "$ROOT/engine-tests/out" V4206CurveGeometryTest

# v4.21 Enhanced curve-parameter trace (pure Java); physical engines unchanged.
javac --release 17 -encoding UTF-8 -cp "$ROOT/engine-tests/out" -d "$ROOT/engine-tests/out" "$ROOT/engine-tests/V4210ExtraCurveTraceTest.java"
java -cp "$ROOT/engine-tests/out" V4210ExtraCurveTraceTest

# v4.21.1 Enhanced graph-to-table is a read-only AST projection.
javac --release 17 -encoding UTF-8 -cp "$ROOT/engine-tests/out" -d "$ROOT/engine-tests/out" "$ROOT/engine-tests/V4211GraphValueTableTest.java"
java -cp "$ROOT/engine-tests/out" V4211GraphValueTableTest

# v4.21.2 graph snapshot validation and equal-axis numerical viewport.
javac --release 17 -encoding UTF-8 -cp "$ROOT/engine-tests/out" -d "$ROOT/engine-tests/out" "$ROOT/engine-tests/V4212GraphPersistenceAspectTest.java"
java -cp "$ROOT/engine-tests/out" V4212GraphPersistenceAspectTest

# v4.21.3: Enhanced XY scatter/linear regression with legacy workspace restore.
javac --release 17 -encoding UTF-8 -cp "$ROOT/engine-tests/out" -d "$ROOT/engine-tests/out" "$ROOT/engine-tests/V4213EnhancedScatterTest.java"
java -cp "$ROOT/engine-tests/out" V4213EnhancedScatterTest

# v4.21.4: shaded inequalities, piecewise domains and editable CSV dataset.
javac --release 17 -encoding UTF-8 -cp "$ROOT/engine-tests/out" -d "$ROOT/engine-tests/out" "$ROOT/engine-tests/V4214EnhancedAdvancedGraphTest.java"
java -cp "$ROOT/engine-tests/out" V4214EnhancedAdvancedGraphTest
