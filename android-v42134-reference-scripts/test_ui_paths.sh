#!/usr/bin/env bash
set -euo pipefail
ROOT="$(cd "$(dirname "$0")/.." && pwd)"
bash "$ROOT/scripts/check_android_sources_with_stubs.sh"
javac --release 17 -encoding UTF-8 -cp "$ROOT/engine-tests/android-stub-classes" \
    -d "$ROOT/engine-tests/android-stub-classes" "$ROOT/engine-tests/UiPathReplayTest.java"
java -Xmx768m -Dnovacalc.traceCsv="$ROOT/docs/V44_UI_SOURCE_PATH_REPLAY.csv" \
    -cp "$ROOT/engine-tests/android-stub-classes" UiPathReplayTest

# Direct production MainActivity UI-workflow checks for v3.5.
javac --release 17 -encoding UTF-8 -cp "$ROOT/engine-tests/android-stub-classes" \
    -d "$ROOT/engine-tests/android-stub-classes" "$ROOT/engine-tests/V35PhysicalUiTest.java"
java -cp "$ROOT/engine-tests/android-stub-classes" V35PhysicalUiTest

# v3.6 checks the actual ES/CW key dispatcher for MathIO template creation,
# entering nested slots, handling DEL, and evaluating edited expressions.
javac --release 17 -encoding UTF-8 -cp "$ROOT/engine-tests/android-stub-classes" \
    -d "$ROOT/engine-tests/android-stub-classes" "$ROOT/engine-tests/V36PhysicalMathUiTest.java"
java -cp "$ROOT/engine-tests/android-stub-classes" V36PhysicalMathUiTest

# v3.7 true production onKey checks: natural functions, exponent shortcuts,
# inverse-trig glyphs, nested deletion and hardware-style error recovery.
javac --release 17 -encoding UTF-8 -cp "$ROOT/engine-tests/android-stub-classes" \
    -d "$ROOT/engine-tests/android-stub-classes" "$ROOT/engine-tests/V37MathUiTest.java"
java -cp "$ROOT/engine-tests/android-stub-classes" V37MathUiTest

# v3.8 MainActivity mathematical range selection and CalculatorSkin LCD touches.
for test in V38MathSelectionUiTest V38MathTouchUiTest; do
  javac --release 17 -encoding UTF-8 -cp "$ROOT/engine-tests/android-stub-classes" \
    -d "$ROOT/engine-tests/android-stub-classes" "$ROOT/engine-tests/$test.java"
  java -cp "$ROOT/engine-tests/android-stub-classes" "$test"
done

# v3.9 original CW menu sequences, coefficient grids and result transitions.
javac --release 17 -encoding UTF-8 -cp "$ROOT/engine-tests/android-stub-classes" \
  -d "$ROOT/engine-tests/android-stub-classes" "$ROOT/engine-tests/V39ModeUiTest.java"
java -cp "$ROOT/engine-tests/android-stub-classes" V39ModeUiTest

# v4.0 real MainActivity navigation, reset, register state, Distribution and MatAns/VctAns.
javac --release 17 -encoding UTF-8 -cp "$ROOT/engine-tests/android-stub-classes" \
  -d "$ROOT/engine-tests/android-stub-classes" "$ROOT/engine-tests/V40ModeUiTest.java"
java -cp "$ROOT/engine-tests/android-stub-classes" V40ModeUiTest

# v4.1 production MathIO editor and result-path tests.
javac --release 17 -encoding UTF-8 -cp "$ROOT/engine-tests/android-stub-classes" \
    -d "$ROOT/engine-tests/android-stub-classes" "$ROOT/engine-tests/V41MathUiTest.java"
java -cp "$ROOT/engine-tests/android-stub-classes" V41MathUiTest

# v4.2 production key dispatch for structural edit and exact display.
javac --release 17 -encoding UTF-8 -cp "$ROOT/engine-tests/android-stub-classes" -d "$ROOT/engine-tests/android-stub-classes" "$ROOT/engine-tests/V42MathUiTest.java"
java -cp "$ROOT/engine-tests/android-stub-classes" V42MathUiTest

# v4.3 real ES/CW arrow dispatch into the retained AST; no new edit snapshots.
javac --release 17 -encoding UTF-8 -cp "$ROOT/engine-tests/android-stub-classes" -d "$ROOT/engine-tests/android-stub-classes" "$ROOT/engine-tests/V43MathUiTest.java"
java -cp "$ROOT/engine-tests/android-stub-classes" V43MathUiTest

# v4.3 original CW Ratio and Simultaneous/Polynomial coefficient-screen UI parity.
javac --release 17 -encoding UTF-8 -cp "$ROOT/engine-tests/android-stub-classes" -d "$ROOT/engine-tests/android-stub-classes" "$ROOT/engine-tests/V43RatioEquationUiTest.java"
java -cp "$ROOT/engine-tests/android-stub-classes" V43RatioEquationUiTest

# v4.3 expanded 13-app smoke audit plus Inequality, Matrix, Vector and
# mathematically exact Simul Equation results and matching tap geometry.
javac --release 17 -encoding UTF-8 -cp "$ROOT/engine-tests/android-stub-classes" -d "$ROOT/engine-tests/android-stub-classes" "$ROOT/engine-tests/V43ExpandedModeUiTest.java"
java -cp "$ROOT/engine-tests/android-stub-classes" V43ExpandedModeUiTest

# v4.4 ES/CW real key dispatch for numerical EXP and precedence in MathI/LineI.
javac --release 17 -encoding UTF-8 -cp "$ROOT/engine-tests/android-stub-classes" \
  -d "$ROOT/engine-tests/android-stub-classes" "$ROOT/engine-tests/V44AstMathUiTest.java"
java -cp "$ROOT/engine-tests/android-stub-classes" V44AstMathUiTest

# v4.4 typography/SHIFT-ALPHA glyph contracts and direct Ratio LCD touch
# alongside representative Equation, Inequality, Distribution, Matrix,
# Vector and Base-N menu paths. JVM-only; physical screenshots remain pending.
javac --release 17 -encoding UTF-8 -cp "$ROOT/engine-tests/android-stub-classes" \
  -d "$ROOT/engine-tests/android-stub-classes" "$ROOT/engine-tests/V44PhysicalVisualUiTest.java"
java -cp "$ROOT/engine-tests/android-stub-classes" V44PhysicalVisualUiTest

# v4.5 source/UI regression: ES and CW, MathIO and LineIO use one AST evaluator.
javac --release 17 -encoding UTF-8 -cp "$ROOT/engine-tests/android-stub-classes" -d "$ROOT/engine-tests/android-stub-classes" "$ROOT/engine-tests/V45UnifiedUiTest.java"
java -cp "$ROOT/engine-tests/android-stub-classes" V45UnifiedUiTest

# v4.6 manual-verified ES STAT and CW Solver: Execute is part of the same LCD,
# result BACK returns to initial value, previous INPUT is retained.
javac --release 17 -encoding UTF-8 -cp "$ROOT/engine-tests/android-stub-classes" -d "$ROOT/engine-tests/android-stub-classes" "$ROOT/engine-tests/V46EsStatisticsCwSolverUiTest.java"
java -cp "$ROOT/engine-tests/android-stub-classes" V46EsStatisticsCwSolverUiTest

# v4.7: circular ES/CW menus and HOME, with a bounded statistics exception.
javac --release 17 -encoding UTF-8 -cp "$ROOT/engine-tests/android-stub-classes" -d "$ROOT/engine-tests/android-stub-classes" "$ROOT/engine-tests/V47MenuWrapUiTest.java"
java -cp "$ROOT/engine-tests/android-stub-classes" V47MenuWrapUiTest

# v4.7 physical DMS, gold legends, AST results and symbol key spacing.
javac --release 17 -encoding UTF-8 -cp "$ROOT/engine-tests/android-stub-classes" \
    -d "$ROOT/engine-tests/android-stub-classes" "$ROOT/engine-tests/V47DmsPhysicalUiTest.java"
java -cp "$ROOT/engine-tests/android-stub-classes" V47DmsPhysicalUiTest

# v4.8 manual-matched CW Distribution List -> N,p/Execute -> x/P results.
javac --release 17 -encoding UTF-8 -cp "$ROOT/engine-tests/android-stub-classes" \
    -d "$ROOT/engine-tests/android-stub-classes" "$ROOT/engine-tests/V48DistributionUiTest.java"
java -cp "$ROOT/engine-tests/android-stub-classes" V48DistributionUiTest

# v4.10: real key-path Table four-row growth, Store catalog, Table Range
# single-LCD editor and Spreadsheet 4-column viewport / Confirm / next-row entry.
javac --release 17 -encoding UTF-8 -cp "$ROOT/engine-tests/android-stub-classes" \
    -d "$ROOT/engine-tests/android-stub-classes" "$ROOT/engine-tests/V410TableSpreadsheetUiTest.java"
java -cp "$ROOT/engine-tests/android-stub-classes" V410TableSpreadsheetUiTest

# v4.11: Spreadsheet Grab's live LCD grid, DEL, contextual A= Store,
# f/g HOME retention, physical power-off clearing, and ON-safe navigation.
javac --release 17 -encoding UTF-8 -cp "$ROOT/engine-tests/android-stub-classes" \
    -d "$ROOT/engine-tests/android-stub-classes" "$ROOT/engine-tests/V411SpreadsheetGrabRetentionUiTest.java"
java -cp "$ROOT/engine-tests/android-stub-classes" V411SpreadsheetGrabRetentionUiTest

# v4.13: original CW INS=SHIFT+DEL, contextual Solver =, catalog powers,
# and SHIFT+AC from menu/editor/table. No fallback primary-key injection.
javac --release 17 -encoding UTF-8 -cp "$ROOT/engine-tests/android-stub-classes" \
  -d "$ROOT/engine-tests/android-stub-classes" "$ROOT/engine-tests/V413KeyAndMenuParityUiTest.java"
java -cp "$ROOT/engine-tests/android-stub-classes" V413KeyAndMenuParityUiTest

# v4.14: real Statistics TOOLS/Frequency/DEL, distribution xInv/N,
# Solver nonconvergence, and physical constant/power LCD symbols.
javac --release 17 -encoding UTF-8 -cp "$ROOT/engine-tests/android-stub-classes" -d "$ROOT/engine-tests/android-stub-classes" "$ROOT/engine-tests/V414StatsDistributionSolverSymbolsUiTest.java"
java -cp "$ROOT/engine-tests/android-stub-classes" V414StatsDistributionSolverSymbolsUiTest

# v4.15: original 991CW Distribution x/P Store, nested TOOLS, Statistics
# selected-cell Store, Math Box parameter/result/back/frequency/catalog paths.
javac --release 17 -encoding UTF-8 -cp "$ROOT/engine-tests/android-stub-classes" -d "$ROOT/engine-tests/android-stub-classes" "$ROOT/engine-tests/V415ContextMenusMathBoxUiTest.java"
java -cp "$ROOT/engine-tests/android-stub-classes" V415ContextMenusMathBoxUiTest

# v4.16: LCD overflow coverage, cross-profile result paging, ES equals/AC,
# uniform ES top-row key geometry and nPr/nCr complete SHIFT markings.
javac --release 17 -encoding UTF-8 -cp "$ROOT/engine-tests/android-stub-classes" -d "$ROOT/engine-tests/android-stub-classes" "$ROOT/engine-tests/V416LongValuesEsUiTest.java"
java -cp "$ROOT/engine-tests/android-stub-classes" V416LongValuesEsUiTest

# v4.17: infix nPr/nCr display, ON/off touch hit slop, Complex result form,
# and Table/Spreadsheet/Equation/Calculate cross-app regressions.
javac --release 17 -encoding UTF-8 -cp "$ROOT/engine-tests/android-stub-classes" \
  -d "$ROOT/engine-tests/android-stub-classes" "$ROOT/engine-tests/V417PowerCombinatoricsModesUiTest.java"
java -cp "$ROOT/engine-tests/android-stub-classes" V417PowerCombinatoricsModesUiTest

# v4.18 source-level recording canvas for Distribution probability cells and results.
javac --release 17 -encoding UTF-8 -cp "$ROOT/engine-tests/android-stub-classes" -d "$ROOT/engine-tests/android-stub-classes" "$ROOT/engine-tests/V418DistributionDecimalUiTest.java"
java -cp "$ROOT/engine-tests/android-stub-classes" V418DistributionDecimalUiTest

# v4.18.1: CW MathIO/angle/FIX/SCI/engineering/complex status and physical key artwork.
javac --release 17 -encoding UTF-8 -cp "$ROOT/engine-tests/android-stub-classes" -d "$ROOT/engine-tests/android-stub-classes" "$ROOT/engine-tests/V4181CwStatusAndKeyArtworkUiTest.java"
java -cp "$ROOT/engine-tests/android-stub-classes" V4181CwStatusAndKeyArtworkUiTest

# v4.18.2: FORMAT contextual results, physical menu hygiene and app-only extras.
javac --release 17 -encoding UTF-8 -cp "$ROOT/engine-tests/android-stub-classes" -d "$ROOT/engine-tests/android-stub-classes" "$ROOT/engine-tests/V4182MenuAndFormatParityUiTest.java"
java -cp "$ROOT/engine-tests/android-stub-classes" V4182MenuAndFormatParityUiTest

# v4.18.3: optional CW-derived Enhanced profile; physical-mode isolation,
# touch chooser, persistent history, app switching and LCD tools.
javac --release 17 -encoding UTF-8 -cp "$ROOT/engine-tests/android-stub-classes" \
  -d "$ROOT/engine-tests/android-stub-classes" "$ROOT/engine-tests/V4183EnhancedProfileUiTest.java"
java -cp "$ROOT/engine-tests/android-stub-classes" V4183EnhancedProfileUiTest

# v4.18.4: menu state/last-line overlay correction and documented CW icon redraw.
for suite in V4184LcdMenuOverlayUiTest V4184PhysicalIconUiTest; do
  javac --release 17 -encoding UTF-8 -cp "$ROOT/engine-tests/android-stub-classes" \
    -d "$ROOT/engine-tests/android-stub-classes" "$ROOT/engine-tests/$suite.java"
  java -cp "$ROOT/engine-tests/android-stub-classes" "$suite"
done

# v4.19.2: Android public dispatch API and real touch entry into CW Base-N.
javac --release 17 -encoding UTF-8 -cp "$ROOT/engine-tests/android-stub-classes" \
  -d "$ROOT/engine-tests/android-stub-classes" "$ROOT/engine-tests/V4192AndroidTouchDispatchContractUiTest.java"
java -cp "$ROOT/engine-tests/android-stub-classes" V4192AndroidTouchDispatchContractUiTest

# v4.19.3: raised scientific notation, CW statistics scrolling, regression
# equation, Distribution footer and physical CATALOG/FUNCTION artwork.
javac --release 17 -encoding UTF-8 -cp "$ROOT/engine-tests/android-stub-classes" \
  -d "$ROOT/engine-tests/android-stub-classes" "$ROOT/engine-tests/V4193NotationStatisticsArtworkUiTest.java"
java -cp "$ROOT/engine-tests/android-stub-classes" V4193NotationStatisticsArtworkUiTest

# v4.19.4: fresh expression after EXE vs. Ans-driven binary continuation.
javac --release 17 -encoding UTF-8 -cp "$ROOT/engine-tests/android-stub-classes" -d "$ROOT/engine-tests/android-stub-classes" "$ROOT/engine-tests/V4194AnsContinuationUiTest.java"
java -cp "$ROOT/engine-tests/android-stub-classes" V4194AnsContinuationUiTest

# v4.20.0: two commercial modes are separate profile choices, never Enhanced tools.
for suite in V420CommercialAndroidUiTest V420CommercialChooserTouchTest; do
  javac --release 17 -encoding UTF-8 -cp "$ROOT/engine-tests/android-stub-classes" -d "$ROOT/engine-tests/android-stub-classes" "$ROOT/engine-tests/${suite}.java"
  java -cp "$ROOT/engine-tests/android-stub-classes" "$suite"
done

# v4.20.1: standalone commercial UI, lifecycle and native GO TO touch flows.
javac --release 17 -encoding UTF-8 -cp "$ROOT/engine-tests/android-stub-classes" -d "$ROOT/engine-tests/android-stub-classes" "$ROOT/engine-tests/V4201CommercialLifecycleUiTest.java"
java -cp "$ROOT/engine-tests/android-stub-classes" V4201CommercialLifecycleUiTest

# v4.20.2: model-isolated rear reset and finalized-only Auto Review UI.
javac --release 17 -encoding UTF-8 -cp "$ROOT/engine-tests/android-stub-classes" -d "$ROOT/engine-tests/android-stub-classes" "$ROOT/engine-tests/V4202CommercialReviewUiTest.java"
java -cp "$ROOT/engine-tests/android-stub-classes" V4202CommercialReviewUiTest

# v4.20.3: real commercial DISP long-press wiring and isolated screen state.
javac --release 17 -encoding UTF-8 -cp "$ROOT/engine-tests/android-stub-classes" -d "$ROOT/engine-tests/android-stub-classes" "$ROOT/engine-tests/V4203CommercialDisplayUiTest.java"
java -cp "$ROOT/engine-tests/android-stub-classes" V4203CommercialDisplayUiTest

# v4.20.5: graph calculus accessible only from Enhanced; physical modes isolated.
javac --release 17 -encoding UTF-8 -cp "$ROOT/engine-tests/android-stub-classes" -d "$ROOT/engine-tests/android-stub-classes" "$ROOT/engine-tests/V4205EnhancedGraphUiAndProfileTest.java"
java -cp "$ROOT/engine-tests/android-stub-classes" V4205EnhancedGraphUiAndProfileTest
# v4.20.6: Enhanced graph forms and commercial held-review touch lifecycle.
for suite in V4206EnhancedCurvesUiTest V4206CommercialHeldReviewUiTest; do
    javac --release 17 -encoding UTF-8 -cp "$ROOT/engine-tests/android-stub-classes" -d "$ROOT/engine-tests/android-stub-classes" "$ROOT/engine-tests/${suite}.java"
    java -cp "$ROOT/engine-tests/android-stub-classes" "$suite"
done

# v4.20.7: actual DJ/MJ six-column geometry, bounded widths and accessible options.
javac --release 17 -encoding UTF-8 -cp "$ROOT/engine-tests/android-stub-classes" -d "$ROOT/engine-tests/android-stub-classes" "$ROOT/engine-tests/V4207CommercialKeypadLayoutUiTest.java"
java -cp "$ROOT/engine-tests/android-stub-classes" V4207CommercialKeypadLayoutUiTest

# v4.20.9: render both reference profiles unchanged and Enhanced-only workbench skin.
javac --release 17 -encoding UTF-8 -cp "$ROOT/engine-tests/android-stub-classes" -d "$ROOT/engine-tests/android-stub-classes" "$ROOT/engine-tests/V4209ArtworkThemeUiTest.java"
java -cp "$ROOT/engine-tests/android-stub-classes" V4209ArtworkThemeUiTest

# v4.21 parameter trace UI and fixed physical Distribution LCD typography.
for suite in V4210EnhancedTraceUiTest V4210DistributionTypographyUiTest; do
  javac --release 17 -encoding UTF-8 -cp "$ROOT/engine-tests/android-stub-classes" -d "$ROOT/engine-tests/android-stub-classes" "$ROOT/engine-tests/${suite}.java"
  java -cp "$ROOT/engine-tests/android-stub-classes" "$suite"
done

# v4.21.1 physical CW submenu chevrons/RIGHT and Enhanced graph table.
for suite in V4211PhysicalSubmenuUiTest V4211EnhancedGraphTableUiTest; do
  javac --release 17 -encoding UTF-8 -cp "$ROOT/engine-tests/android-stub-classes" -d "$ROOT/engine-tests/android-stub-classes" "$ROOT/engine-tests/${suite}.java"
  java -cp "$ROOT/engine-tests/android-stub-classes" "$suite"
done

# v4.21.2 Enhanced-only graph slots; physical modes never gain these controls.
javac --release 17 -encoding UTF-8 -cp "$ROOT/engine-tests/android-stub-classes" -d "$ROOT/engine-tests/android-stub-classes" "$ROOT/engine-tests/V4212GraphWorkspaceUiTest.java"
java -cp "$ROOT/engine-tests/android-stub-classes" V4212GraphWorkspaceUiTest

# v4.21.3: Enhanced-only scatter UI and physical four-model acceptance matrix.
for suite in V4213EnhancedScatterUiTest V4213FourModeAcceptanceAudit; do
  javac --release 17 -encoding UTF-8 -cp "$ROOT/engine-tests/android-stub-classes" -d "$ROOT/engine-tests/android-stub-classes" "$ROOT/engine-tests/${suite}.java"
  java -cp "$ROOT/engine-tests/android-stub-classes" "$suite"
done

# v4.21.4: production Enhanced-only graph menus and CSV clipboard paths.
javac --release 17 -encoding UTF-8 -cp "$ROOT/engine-tests/android-stub-classes" -d "$ROOT/engine-tests/android-stub-classes" "$ROOT/engine-tests/V4214EnhancedAdvancedGraphUiTest.java"
java -cp "$ROOT/engine-tests/android-stub-classes" V4214EnhancedAdvancedGraphUiTest
