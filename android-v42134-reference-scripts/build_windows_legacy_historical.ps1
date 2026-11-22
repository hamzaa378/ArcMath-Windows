param([switch]$SkipTests,[string]$JdkPath='')
$ErrorActionPreference = 'Stop'
$root = (Resolve-Path (Join-Path $PSScriptRoot '..')).Path
Write-Host 'ArcMath Studio Android v4.21.18: selecting JDK, testing and building'
. (Join-Path $PSScriptRoot 'select_java.ps1')
$selected = Select-NovaCalcJdk -RequestedPath $JdkPath
$java = Join-Path $selected 'bin\java.exe'
$javac = Join-Path $selected 'bin\javac.exe'
Write-Host 'Android SDK location will be validated by run_gradle.ps1 (env, local.properties or Android Studio default).'
if (-not $SkipTests) {
    $mathFiles = @(Get-ChildItem (Join-Path $root 'app\src\main\java\com\novacalc\app\math') -Filter '*.java' | ForEach-Object {$_.FullName})
    $engineTest = Join-Path $root 'engine-tests\EngineTest.java'
    $regressionTest = Join-Path $root 'engine-tests\FeatureRegressionTest.java'
    $cwTest = Join-Path $root 'engine-tests\CWRegressionTest.java'
    $graphTest = Join-Path $root 'engine-tests\GraphRegressionTest.java'
    $keyTest = Join-Path $root 'engine-tests\PhysicalKeysTest.java'
    $statTest = Join-Path $root 'engine-tests\StatisticsEditorTest.java'
    $catalogTest = Join-Path $root 'engine-tests\CatalogParityTest.java'
    $workflowTest = Join-Path $root 'engine-tests\RealCalculatorWorkflowTest.java'
    $vectorExprTest = Join-Path $root 'engine-tests\VectorExpressionTest.java'
    $statParityTest = Join-Path $root 'engine-tests\StatisticsParityTest.java'
    $parity19Test = Join-Path $root 'engine-tests\ParityExpansionTest.java'
    $fractionPowerTest = Join-Path $root 'engine-tests\FractionPowerParityTest.java'
    $statsFormatTest = Join-Path $root 'engine-tests\StatisticsFlowFormattingTest.java'
    $v20Test = Join-Path $root 'engine-tests\V2MathIOAndDisplayTest.java'
    $v20NavigationTest = Join-Path $root 'engine-tests\V2NavigationAndMathBoxTest.java'
    $baseNTableTest = Join-Path $root 'engine-tests\BaseNAndTableParityTest.java'
    $manual22Test = Join-Path $root 'engine-tests\ManualParityV22Test.java'
    $table23Test = Join-Path $root 'engine-tests\V23TableTest.java'
    $v24Test = Join-Path $root 'engine-tests\V24ParityRegressionTest.java'
    $outDir = Join-Path $root 'engine-tests\out'
    New-Item -ItemType Directory -Force -Path $outDir | Out-Null
    & $javac --release 17 -encoding UTF-8 -d $outDir @mathFiles $engineTest $regressionTest $cwTest $graphTest $keyTest $statTest $catalogTest $workflowTest $vectorExprTest $statParityTest $parity19Test $fractionPowerTest $statsFormatTest $v20Test $v20NavigationTest $baseNTableTest $manual22Test $table23Test $v24Test
    if ($LASTEXITCODE -ne 0) { throw 'Java math source compilation failed.' }
    & $java -cp $outDir EngineTest
    if ($LASTEXITCODE -ne 0) { throw 'Original engine regression checks failed.' }
    & $java -cp $outDir FeatureRegressionTest
    if ($LASTEXITCODE -ne 0) { throw 'New feature regression checks failed.' }
    & $java -cp $outDir CWRegressionTest
    if ($LASTEXITCODE -ne 0) { throw 'CW feature regression checks failed.' }
    & $java -cp $outDir GraphRegressionTest
    if ($LASTEXITCODE -ne 0) { throw 'Offline graph regression checks failed.' }
    & $java -cp $outDir PhysicalKeysTest
    if ($LASTEXITCODE -ne 0) { throw 'SHIFT/keymap regression checks failed.' }
    & $java -cp $outDir StatisticsEditorTest
    if ($LASTEXITCODE -ne 0) { throw 'STAT table and variable regression checks failed.' }
    & $java -cp $outDir CatalogParityTest
    if ($LASTEXITCODE -ne 0) { throw 'CATALOG hierarchy / f-g function regression checks failed.' }
    & $java -cp $outDir RealCalculatorWorkflowTest
    if ($LASTEXITCODE -ne 0) { throw 'Real calculator editor and matrix/vector workflow checks failed.' }
    & $java -cp $outDir VectorExpressionTest
    if ($LASTEXITCODE -ne 0) { throw 'Direct vector-register expression checks failed.' }
    & $java -cp $outDir StatisticsParityTest
    if ($LASTEXITCODE -ne 0) { throw 'Quartile, weighted frequency and stats parity checks failed.' }
    & $java -cp $outDir ParityExpansionTest
    if ($LASTEXITCODE -ne 0) { throw 'v1.9 MathIO, Statistics Calc, spreadsheet and undo checks failed.' }
    & $java -cp $outDir FractionPowerParityTest
    if ($LASTEXITCODE -ne 0) { throw 'Mixed fraction and power rendering editor checks failed.' }
    & $java -cp $outDir StatisticsFlowFormattingTest
    if ($LASTEXITCODE -ne 0) { throw 'Statistics EXE / result order / number formatting checks failed.' }
    & $java -cp $outDir V2MathIOAndDisplayTest
    if ($LASTEXITCODE -ne 0) { throw 'v2.0 nested MathIO and LCD number-format checks failed.' }
    & $java -cp $outDir V2NavigationAndMathBoxTest
    if ($LASTEXITCODE -ne 0) { throw 'v2.0 navigation and Math Box checks failed.' }
    & $java -cp $outDir BaseNAndTableParityTest
    if ($LASTEXITCODE -ne 0) { throw 'v2.1 Base-N and TABLE physical-mode checks failed.' }
    & $java -cp $outDir ManualParityV22Test
    if ($LASTEXITCODE -ne 0) { throw 'v2.2 manual-based Distribution/Inequality workflow checks failed.' }
    & $java -cp $outDir V23TableTest
    if ($LASTEXITCODE -ne 0) { throw 'v2.3 TABLE range and editor checks failed.' }
    & $java -cp $outDir V24ParityRegressionTest
    if ($LASTEXITCODE -ne 0) { throw 'v2.4 spreadsheet and natural MathIO regressions failed.' }
    $v25Test = Join-Path $root 'engine-tests\V25PolynomialParityTest.java'
    & $javac --release 17 -encoding UTF-8 -cp $outDir -d $outDir $v25Test
    if ($LASTEXITCODE -ne 0) { throw 'v2.5 polynomial vertex test compilation failed.' }
    & $java -cp $outDir V25PolynomialParityTest
    if ($LASTEXITCODE -ne 0) { throw 'v2.5 polynomial vertex and min(y) checks failed.' }
    $math25 = Join-Path $root 'engine-tests\V25MathIOEntryTest.java'
    & $javac --release 17 -encoding UTF-8 -cp $outDir -d $outDir $math25
    if ($LASTEXITCODE -ne 0) { throw 'v2.5 editable MathIO test compilation failed.' }
    & $java -cp $outDir V25MathIOEntryTest
    if ($LASTEXITCODE -ne 0) { throw 'v2.5 editable MathIO regression failed.' }
    $sheet25 = Join-Path $root 'engine-tests\V25SpreadsheetReferenceTest.java'
    & $javac --release 17 -encoding UTF-8 -cp $outDir -d $outDir $sheet25
    if ($LASTEXITCODE -ne 0) { throw 'v2.5 copied-sheet-reference tests failed to compile.' }
    & $java -cp $outDir V25SpreadsheetReferenceTest
    if ($LASTEXITCODE -ne 0) { throw 'v2.5 copied-sheet-reference checks failed.' }
    $nativeKey30 = Join-Path $root 'engine-tests\V30PhysicalPathsTest.java'
    & $javac --release 17 -encoding UTF-8 -cp $outDir -d $outDir $nativeKey30
    if ($LASTEXITCODE -ne 0) { throw 'v3.0 physical route contract compilation failed.' }
    & $java -cp $outDir V30PhysicalPathsTest
    if ($LASTEXITCODE -ne 0) { throw 'v3.0 physical key route contract checks failed.' }
    $v31Test = Join-Path $root 'engine-tests\V31DisplayAndTableTest.java'
    & $javac --release 17 -encoding UTF-8 -cp $outDir -d $outDir $v31Test
    if ($LASTEXITCODE -ne 0) { throw 'v3.1 TABLE and settings test compilation failed.' }
    & $java -cp $outDir V31DisplayAndTableTest
    if ($LASTEXITCODE -ne 0) { throw 'v3.1 TABLE and settings regression failed.' }
    foreach ($testName in @('V33MathIOAndMenuTest','V33CatalogFunctionTableTest')) {
        $testPath = Join-Path $root ('engine-tests\' + $testName + '.java')
        & $javac --release 17 -encoding UTF-8 -cp $outDir -d $outDir $testPath
        if ($LASTEXITCODE -ne 0) { throw ($testName + ' failed to compile.') }
        & $java -cp $outDir $testName
        if ($LASTEXITCODE -ne 0) { throw ($testName + ' failed.') }
    }
    $v35EngineTest = Join-Path $root 'engine-tests\V35PhysicalEditingTest.java'
    & $javac --release 17 -encoding UTF-8 -cp $outDir -d $outDir $v35EngineTest
    if ($LASTEXITCODE -ne 0) { throw 'v3.5 MathIO parity test compilation failed.' }
    & $java -cp $outDir V35PhysicalEditingTest
    if ($LASTEXITCODE -ne 0) { throw 'v3.5 MathIO parity tests failed.' }
    $v36EngineTest = Join-Path $root 'engine-tests\V36StructuredMathIOTest.java'
    & $javac --release 17 -encoding UTF-8 -cp $outDir -d $outDir $v36EngineTest
    if ($LASTEXITCODE -ne 0) { throw 'v3.6 MathIO test compilation failed.' }
    & $java -cp $outDir V36StructuredMathIOTest
    if ($LASTEXITCODE -ne 0) { throw 'v3.6 structured MathIO tests failed.' }
    $v37EngineTest = Join-Path $root 'engine-tests\V37MathIOAcceptanceTest.java'
    & $javac --release 17 -encoding UTF-8 -cp $outDir -d $outDir $v37EngineTest
    if ($LASTEXITCODE -ne 0) { throw 'v3.7 MathIO acceptance test compilation failed.' }
    & $java -cp $outDir V37MathIOAcceptanceTest
    if ($LASTEXITCODE -ne 0) { throw 'v3.7 structured MathIO source acceptance failed.' }
    $v38EngineTest = Join-Path $root 'engine-tests\V38AstAndHitTestingTest.java'
    & $javac --release 17 -encoding UTF-8 -cp $outDir -d $outDir $v38EngineTest
    if ($LASTEXITCODE -ne 0) { throw 'v3.8 AST and LCD selection tests failed to compile.' }
    & $java -Xmx768m -cp $outDir V38AstAndHitTestingTest
    if ($LASTEXITCODE -ne 0) { throw 'v3.8 AST and LCD selection tests failed.' }

    $v39EngineTest = Join-Path $root 'engine-tests\V39ModeEngineTest.java'
    & $javac --release 17 -encoding UTF-8 -cp $outDir -d $outDir $v39EngineTest
    if ($LASTEXITCODE -ne 0) { throw 'v3.9 mode mathematical test compilation failed.' }
    & $java -cp $outDir V39ModeEngineTest
    if ($LASTEXITCODE -ne 0) { throw 'v3.9 mode mathematical tests failed.' }

    $v40EngineTest = Join-Path $root 'engine-tests\V40ModeEngineTest.java'
    & $javac --release 17 -encoding UTF-8 -cp $outDir -d $outDir $v40EngineTest
    if ($LASTEXITCODE -ne 0) { throw 'v4.0 mode engine test compilation failed.' }
    & $java -cp $outDir V40ModeEngineTest
    if ($LASTEXITCODE -ne 0) { throw 'v4.0 mode mathematical tests failed.' }

    $v41AstTest = Join-Path $root 'engine-tests\V41AstAndSymbolicTest.java'
    & $javac --release 17 -encoding UTF-8 -cp $outDir -d $outDir $v41AstTest
    if ($LASTEXITCODE -ne 0) { throw 'v4.1 AST/exact results test compilation failed.' }
    & $java -Xmx768m -cp $outDir V41AstAndSymbolicTest
    if ($LASTEXITCODE -ne 0) { throw 'v4.1 AST/exact result regression failed.' }

    $nestedAstTest = Join-Path $root 'engine-tests\V41AstNestedEditorTest.java'
    & $javac --release 17 -encoding UTF-8 -cp $outDir -d $outDir $nestedAstTest
    if ($LASTEXITCODE -ne 0) { throw 'v4.1 nested AST ownership test compilation failed.' }
    & $java -Xmx768m -cp $outDir V41AstNestedEditorTest
    if ($LASTEXITCODE -ne 0) { throw 'v4.1 nested AST ownership regression failed.' }

    # v4.2 source-owned MathIO, algebraic exact results and randomized rationals.
    $astExactTest = Join-Path $root 'engine-tests\V42AstSymbolicParityTest.java'
    & $javac --release 17 -encoding UTF-8 -cp $outDir -d $outDir $astExactTest
    if ($LASTEXITCODE -ne 0) { throw 'v4.2 AST and exact result test compilation failed.' }
    & $java -Xmx768m -cp $outDir V42AstSymbolicParityTest
    if ($LASTEXITCODE -ne 0) { throw 'v4.2 AST and exact-result test failed.' }
    $v43AstTest = Join-Path $root 'engine-tests\V43AstParityTest.java'
    & $javac --release 17 -encoding UTF-8 -cp $outDir -d $outDir $v43AstTest
    if ($LASTEXITCODE -ne 0) { throw 'v4.3 AST test compilation failed.' }
    & $java -Xmx768m -cp $outDir V43AstParityTest
    if ($LASTEXITCODE -ne 0) { throw 'v4.3 AST and exact-result regression failed.' }

    $v43IncompleteAstTest = Join-Path $root 'engine-tests\V43ExpandedAstTest.java'
    & $javac --release 17 -encoding UTF-8 -cp $outDir -d $outDir $v43IncompleteAstTest
    if ($LASTEXITCODE -ne 0) { throw 'v4.3 incomplete-group AST test compilation failed.' }
    & $java -cp $outDir V43ExpandedAstTest
    if ($LASTEXITCODE -ne 0) { throw 'v4.3 incomplete-group AST tests failed.' }

    # JVM-only UI-state replay against MainActivity.onKey. Compiles with local
    # Android test doubles; never mistaken for Android instrumented tests.
    $stubOut = Join-Path $root 'engine-tests\android-stub-classes'
    New-Item -ItemType Directory -Force -Path $stubOut | Out-Null
    $stubSources = @(Get-ChildItem (Join-Path $root 'engine-tests\android-stubs') -Filter '*.java' -Recurse | ForEach-Object {$_.FullName})
    $uiSources = @(Get-ChildItem (Join-Path $root 'app\src\main\java') -Filter '*.java' -Recurse | ForEach-Object {$_.FullName})
    $uiTest = Join-Path $root 'engine-tests\UiPathReplayTest.java'
    & $javac --release 17 -encoding UTF-8 -d $stubOut @stubSources @uiSources $uiTest
    if ($LASTEXITCODE -ne 0) { throw 'UI replay harness compilation failed.' }
    & $java -Xmx768m -cp $stubOut UiPathReplayTest
    if ($LASTEXITCODE -ne 0) { throw 'UI routing regression failed.' }
    $v35UiTest = Join-Path $root 'engine-tests\V35PhysicalUiTest.java'
    & $javac --release 17 -encoding UTF-8 -cp $stubOut -d $stubOut $v35UiTest
    if ($LASTEXITCODE -ne 0) { throw 'v3.5 UI workflow test compilation failed.' }
    & $java -cp $stubOut V35PhysicalUiTest
    if ($LASTEXITCODE -ne 0) { throw 'v3.5 production UI key-path checks failed.' }
    $v36UiTest = Join-Path $root 'engine-tests\V36PhysicalMathUiTest.java'
    & $javac --release 17 -encoding UTF-8 -cp $stubOut -d $stubOut $v36UiTest
    if ($LASTEXITCODE -ne 0) { throw 'v3.6 MathIO UI test compilation failed.' }
    & $java -cp $stubOut V36PhysicalMathUiTest
    if ($LASTEXITCODE -ne 0) { throw 'v3.6 MathIO physical-key dispatch checks failed.' }
    $v37UiTest = Join-Path $root 'engine-tests\V37MathUiTest.java'
    & $javac --release 17 -encoding UTF-8 -cp $stubOut -d $stubOut $v37UiTest
    if ($LASTEXITCODE -ne 0) { throw 'v3.7 MathIO key-path test compilation failed.' }
    & $java -cp $stubOut V37MathUiTest
    if ($LASTEXITCODE -ne 0) { throw 'v3.7 MathIO key-path acceptance failed.' }
    foreach ($testName in @('V38MathSelectionUiTest','V38MathTouchUiTest')) {
        $testPath = Join-Path $root ('engine-tests\' + $testName + '.java')
        & $javac --release 17 -encoding UTF-8 -cp $stubOut -d $stubOut $testPath
        if ($LASTEXITCODE -ne 0) { throw ($testName + ' failed to compile.') }
        & $java -cp $stubOut $testName
        if ($LASTEXITCODE -ne 0) { throw ($testName + ' failed.') }
    }

    $v39UiTest = Join-Path $root 'engine-tests\V39ModeUiTest.java'
    & $javac --release 17 -encoding UTF-8 -cp $stubOut -d $stubOut $v39UiTest
    if ($LASTEXITCODE -ne 0) { throw 'v3.9 mode UI test compilation failed.' }
    & $java -cp $stubOut V39ModeUiTest
    if ($LASTEXITCODE -ne 0) { throw 'v3.9 mode UI path tests failed.' }
    $v40UiTest = Join-Path $root 'engine-tests\V40ModeUiTest.java'
    & $javac --release 17 -encoding UTF-8 -cp $stubOut -d $stubOut $v40UiTest
    if ($LASTEXITCODE -ne 0) { throw 'v4.0 mode UI test compilation failed.' }
    & $java -cp $stubOut V40ModeUiTest
    if ($LASTEXITCODE -ne 0) { throw 'v4.0 mode UI path tests failed.' }
    $v41UiTest = Join-Path $root 'engine-tests\V41MathUiTest.java'
    & $javac --release 17 -encoding UTF-8 -cp $stubOut -d $stubOut $v41UiTest
    if ($LASTEXITCODE -ne 0) { throw 'v4.1 production MathIO integration test compilation failed.' }
    & $java -cp $stubOut V41MathUiTest
    if ($LASTEXITCODE -ne 0) { throw 'v4.1 production MathIO integration test failed.' }
    $v42UiTest = Join-Path $root 'engine-tests\V42MathUiTest.java'
    & $javac --release 17 -encoding UTF-8 -cp $stubOut -d $stubOut $v42UiTest
    if ($LASTEXITCODE -ne 0) { throw 'v4.2 MathIO UI integration test compilation failed.' }
    & $java -cp $stubOut V42MathUiTest
    if ($LASTEXITCODE -ne 0) { throw 'v4.2 MathIO UI integration test failed.' }
    foreach ($testName in @('V43RatioEquationUiTest','V43ExpandedModeUiTest')) {
        $testPath = Join-Path $root ('engine-tests\' + $testName + '.java')
        & $javac --release 17 -encoding UTF-8 -cp $stubOut -d $stubOut $testPath
        if ($LASTEXITCODE -ne 0) { throw ($testName + ' failed to compile.') }
        & $java -cp $stubOut $testName
        if ($LASTEXITCODE -ne 0) { throw ($testName + ' failed.') }
    }
    $v43UiTest = Join-Path $root 'engine-tests\V43MathUiTest.java'
    & $javac --release 17 -encoding UTF-8 -cp $stubOut -d $stubOut $v43UiTest
    if ($LASTEXITCODE -ne 0) { throw 'v4.3 UI test compilation failed.' }
    & $java -cp $stubOut V43MathUiTest
    if ($LASTEXITCODE -ne 0) { throw 'v4.3 UI navigation regression failed.' }
# v4.4 AST and exact-result regression tests, plus the physical-layout
# key-label and 6.1–6.7-inch-class phone typography checks.
foreach ($testName in @('V44AstNumericParityTest','V44SymbolicTreeExpansionTest')) {
    $testPath = Join-Path $root ('engine-tests\' + $testName + '.java')
    & $javac --release 17 -encoding UTF-8 -cp $outDir -d $outDir $testPath
    if ($LASTEXITCODE -ne 0) { throw ($testName + ' compilation failed.') }
    & $java -Xmx768m -cp $outDir $testName
    if ($LASTEXITCODE -ne 0) { throw ($testName + ' failed.') }
}
foreach ($testName in @('V44AstMathUiTest','V44PhysicalVisualUiTest')) {
    $testPath = Join-Path $root ('engine-tests\' + $testName + '.java')
    & $javac --release 17 -encoding UTF-8 -cp $stubOut -d $stubOut $testPath
    if ($LASTEXITCODE -ne 0) { throw ($testName + ' compilation failed.') }
    & $java -cp $stubOut $testName
    if ($LASTEXITCODE -ne 0) { throw ($testName + ' failed.') }
}
# v4.5 replacement engine and real key-dispatch tests.
foreach ($testName in @('V45UnifiedAstTest')) {
    $testPath = Join-Path $root ('engine-tests\' + $testName + '.java')
    & $javac --release 17 -encoding UTF-8 -cp $outDir -d $outDir $testPath
    if ($LASTEXITCODE -ne 0) { throw ($testName + ' compilation failed.') }
    & $java -cp $outDir $testName
    if ($LASTEXITCODE -ne 0) { throw ($testName + ' failed.') }
}
foreach ($testName in @('V45UnifiedUiTest')) {
    $testPath = Join-Path $root ('engine-tests\' + $testName + '.java')
    & $javac --release 17 -encoding UTF-8 -cp $stubOut -d $stubOut $testPath
    if ($LASTEXITCODE -ne 0) { throw ($testName + ' compilation failed.') }
    & $java -cp $stubOut $testName
    if ($LASTEXITCODE -ne 0) { throw ($testName + ' failed.') }
}
# v4.6 ES Statistics, CW Solver and v4.7 circular menus + DMS/legends.
foreach ($testName in @('V46SolverAndCompatibilityTest','V47SexagesimalAndLegendsTest')) {
    $testPath = Join-Path $root ('engine-tests\' + $testName + '.java')
    & $javac --release 17 -encoding UTF-8 -cp $outDir -d $outDir $testPath
    if ($LASTEXITCODE -ne 0) { throw ($testName + ' compilation failed.') }
    & $java -cp $outDir $testName
    if ($LASTEXITCODE -ne 0) { throw ($testName + ' failed.') }
}
foreach ($testName in @('V46EsStatisticsCwSolverUiTest','V47MenuWrapUiTest','V47DmsPhysicalUiTest','V48DistributionUiTest','V410TableSpreadsheetUiTest','V411SpreadsheetGrabRetentionUiTest','V413KeyAndMenuParityUiTest','V414StatsDistributionSolverSymbolsUiTest','V415ContextMenusMathBoxUiTest','V416LongValuesEsUiTest','V417PowerCombinatoricsModesUiTest','V418DistributionDecimalUiTest','V4181CwStatusAndKeyArtworkUiTest')) {
    $testPath = Join-Path $root ('engine-tests\' + $testName + '.java')
    & $javac --release 17 -encoding UTF-8 -cp $stubOut -d $stubOut $testPath
    if ($LASTEXITCODE -ne 0) { throw ($testName + ' compilation failed.') }
    & $java -cp $stubOut $testName
    if ($LASTEXITCODE -ne 0) { throw ($testName + ' failed.') }
}
# v4.18: visible probabilities, scientific previews and lossless selected-cell paging.
$v418Numeric = Join-Path $root 'engine-tests\V418NumericPreviewTest.java'
& $javac --release 17 -encoding UTF-8 -cp $outDir -d $outDir $v418Numeric
if ($LASTEXITCODE -ne 0) { throw 'v4.18 numeric preview regression compilation failed.' }
& $java -cp $outDir V418NumericPreviewTest
if ($LASTEXITCODE -ne 0) { throw 'v4.18 numeric preview regression failed.' }

# v4.13 pure Java scientific-notation LCD and AST evaluator checks.
$v413Math = Join-Path $root 'engine-tests\V413ScientificLayoutTest.java'
& $javac --release 17 -encoding UTF-8 -cp $outDir -d $outDir $v413Math
if ($LASTEXITCODE -ne 0) { throw 'v4.13 scientific-notation test compilation failed.' }
& $java -cp $outDir V413ScientificLayoutTest
if ($LASTEXITCODE -ne 0) { throw 'v4.13 scientific-notation regression failed.' }
# v4.14 pure Java math/Statistics/Distribution and LCD glyph boundary tests.
$v414Engine = Join-Path $root 'engine-tests\V414EquationDistributionStatisticsEngineTest.java'
& $javac --release 17 -encoding UTF-8 -cp $outDir -d $outDir $v414Engine
if ($LASTEXITCODE -ne 0) { throw 'v4.14 engine regression compilation failed.' }
& $java -cp $outDir V414EquationDistributionStatisticsEngineTest
if ($LASTEXITCODE -ne 0) { throw 'v4.14 engine regression failed.' }

# v4.18.1: documented invalid-input and numeric-boundary regression checks.
$v4181Invalid = Join-Path $root 'engine-tests\V4181InvalidBoundaryTest.java'
& $javac --release 17 -encoding UTF-8 -cp $outDir -d $outDir $v4181Invalid
if ($LASTEXITCODE -ne 0) { throw 'v4.18.1 invalid/boundary compilation failed.' }
& $java -cp $outDir V4181InvalidBoundaryTest
if ($LASTEXITCODE -ne 0) { throw 'v4.18.1 invalid/boundary regression failed.' }

# v4.18.2: source-level physical menu hygiene and FORMAT result guard.
$v4182Menus = Join-Path $root 'engine-tests\V4182MenuAndFormatParityUiTest.java'
& $javac --release 17 -encoding UTF-8 -cp $stubOut -d $stubOut $v4182Menus
if ($LASTEXITCODE -ne 0) { throw 'v4.18.2 menu parity test compilation failed.' }
& $java -cp $stubOut V4182MenuAndFormatParityUiTest
if ($LASTEXITCODE -ne 0) { throw 'v4.18.2 menu parity test failed.' }
# v4.18.3 optional Enhanced CW profile and physical profile isolation.
$v4183Profile = Join-Path $root 'engine-tests\V4183EnhancedProfileUiTest.java'
& $javac --release 17 -encoding UTF-8 -cp $stubOut -d $stubOut $v4183Profile
if ($LASTEXITCODE -ne 0) { throw 'v4.18.3 enhanced profile test compilation failed.' }
& $java -cp $stubOut V4183EnhancedProfileUiTest
if ($LASTEXITCODE -ne 0) { throw 'v4.18.3 enhanced profile test failed.' }
# v4.18.4 modal LCD, retained results and hardware icon redraws.
foreach ($suite in @('V4184LcdMenuOverlayUiTest','V4184PhysicalIconUiTest')) {
    $source = Join-Path $root ("engine-tests\" + $suite + '.java')
    & $javac --release 17 -encoding UTF-8 -cp $stubOut -d $stubOut $source
    if ($LASTEXITCODE -ne 0) { throw ($suite + ' compilation failed.') }
    & $java -cp $stubOut $suite
    if ($LASTEXITCODE -ne 0) { throw ($suite + ' regression failed.') }
}
# Include the current graph, Base-N and drawing-path regression suites in the
# native Windows build preflight; older source packages stopped at v4.18.4.
foreach ($suite in @('EnhancedGraphG1Test','BaseNCrashEdgeTest')) {
    $source = Join-Path $root ("engine-tests\" + $suite + '.java')
    & $javac --release 17 -encoding UTF-8 -cp $outDir -d $outDir $source
    if ($LASTEXITCODE -ne 0) { throw ($suite + ' compilation failed.') }
    & $java -cp $outDir $suite
    if ($LASTEXITCODE -ne 0) { throw ($suite + ' regression failed.') }
}
foreach ($suite in @('EnhancedGraphG1UiTest','V4191BaseNRenderingAndESLegendTest','V4191BaseNConversionAdditionUiTest')) {
    $source = Join-Path $root ("engine-tests\" + $suite + '.java')
    & $javac --release 17 -encoding UTF-8 -cp $stubOut -d $stubOut $source
    if ($LASTEXITCODE -ne 0) { throw ($suite + ' compilation failed.') }
    & $java -cp $stubOut $suite
    if ($LASTEXITCODE -ne 0) { throw ($suite + ' regression failed.') }
}
# v4.19.2: Android View's actual public dispatchTouchEvent signature
# and Home -> Base-N touch delivery through the framework's dispatch entry.
$touchContract = Join-Path $root 'engine-tests\V4192AndroidTouchDispatchContractUiTest.java'
& $javac --release 17 -encoding UTF-8 -cp $stubOut -d $stubOut $touchContract
if ($LASTEXITCODE -ne 0) { throw 'v4.19.2 Android touch contract compilation failed.' }
& $java -cp $stubOut V4192AndroidTouchDispatchContractUiTest
if ($LASTEXITCODE -ne 0) { throw 'v4.19.2 Android touch dispatch regression failed.' }
# v4.19.3: physical scientific-notation rendering and statistics UI parity.
$v4193Display = Join-Path $root 'engine-tests\V4193NotationStatisticsArtworkUiTest.java'
& $javac --release 17 -encoding UTF-8 -cp $stubOut -d $stubOut $v4193Display
if ($LASTEXITCODE -ne 0) { throw 'v4.19.3 display contract compilation failed.' }
& $java -cp $stubOut V4193NotationStatisticsArtworkUiTest
if ($LASTEXITCODE -ne 0) { throw 'v4.19.3 display UI regression failed.' }
# v4.19.4: after-EXE operator/number input starts from Ans or a fresh
# calculation, in ES/CW/Enhanced and MathI/LineI.
$ansFlow = Join-Path $root 'engine-tests\V4194AnsContinuationUiTest.java'
& $javac --release 17 -encoding UTF-8 -cp $stubOut -d $stubOut $ansFlow
if ($LASTEXITCODE -ne 0) { throw 'v4.19.4 Ans continuation test compilation failed.' }
& $java -cp $stubOut V4194AnsContinuationUiTest
if ($LASTEXITCODE -ne 0) { throw 'v4.19.4 Ans continuation UI regression failed.' }
# v4.20.0: DJ-120D and MJ-12D standalone calculator profiles + independent engines.
foreach ($suite in @('V420CommercialTest','V420CommercialFuzzTest')) {
    $source = Join-Path $root ("engine-tests\" + $suite + '.java')
    & $javac --release 17 -encoding UTF-8 -cp $outDir -d $outDir $source
    if ($LASTEXITCODE -ne 0) { throw ($suite + ' compilation failed.') }
    & $java -cp $outDir $suite
    if ($LASTEXITCODE -ne 0) { throw ($suite + ' regression failed.') }
}
foreach ($suite in @('V420CommercialAndroidUiTest','V420CommercialChooserTouchTest')) {
    $source = Join-Path $root ("engine-tests\" + $suite + '.java')
    & $javac --release 17 -encoding UTF-8 -cp $stubOut -d $stubOut $source
    if ($LASTEXITCODE -ne 0) { throw ($suite + ' compilation failed.') }
    & $java -cp $stubOut $suite
    if ($LASTEXITCODE -ne 0) { throw ($suite + ' regression failed.') }
}
# v4.20.1: model-corrected MU / GT / GO TO / persistence checks.
$commercialUpgrade = Join-Path $root 'engine-tests\V4201CommercialParityTest.java'
& $javac --release 17 -encoding UTF-8 -cp $outDir -d $outDir $commercialUpgrade
if ($LASTEXITCODE -ne 0) { throw 'v4.20.1 commercial test compilation failed.' }
& $java -cp $outDir V4201CommercialParityTest
if ($LASTEXITCODE -ne 0) { throw 'v4.20.1 commercial regression failed.' }
$commercialUi = Join-Path $root 'engine-tests\V4201CommercialLifecycleUiTest.java'
& $javac --release 17 -encoding UTF-8 -cp $stubOut -d $stubOut $commercialUi
if ($LASTEXITCODE -ne 0) { throw 'v4.20.1 commercial UI test compilation failed.' }
& $java -cp $stubOut V4201CommercialLifecycleUiTest
if ($LASTEXITCODE -ne 0) { throw 'v4.20.1 commercial UI regression failed.' }
# v4.20.2: Casio review and rear Memory Clear semantics.
$commercialReset = Join-Path $root 'engine-tests\V4202CommercialRearResetReviewTest.java'
& $javac --release 17 -encoding UTF-8 -cp $outDir -d $outDir $commercialReset
if ($LASTEXITCODE -ne 0) { throw 'v4.20.2 commercial reset test compilation failed.' }
& $java -cp $outDir V4202CommercialRearResetReviewTest
if ($LASTEXITCODE -ne 0) { throw 'v4.20.2 commercial reset regression failed.' }
$commercialDisplay = Join-Path $root 'engine-tests\V4203CommercialDisplayAndKeyTest.java'
& $javac --release 17 -encoding UTF-8 -cp $outDir -d $outDir $commercialDisplay
if ($LASTEXITCODE -ne 0) { throw 'v4.20.3 commercial display test compilation failed.' }
& $java -cp $outDir V4203CommercialDisplayAndKeyTest
if ($LASTEXITCODE -ne 0) { throw 'v4.20.3 commercial display test failed.' }
$commercialDisplayUI = Join-Path $root 'engine-tests\V4203CommercialDisplayUiTest.java'
& $javac --release 17 -encoding UTF-8 -cp $stubOut -d $stubOut $commercialDisplayUI
if ($LASTEXITCODE -ne 0) { throw 'v4.20.3 commercial display UI test compilation failed.' }
& $java -cp $stubOut V4203CommercialDisplayUiTest
if ($LASTEXITCODE -ne 0) { throw 'v4.20.3 commercial display UI test failed.' }
$commercialResetUI = Join-Path $root 'engine-tests\V4202CommercialReviewUiTest.java'
& $javac --release 17 -encoding UTF-8 -cp $stubOut -d $stubOut $commercialResetUI
if ($LASTEXITCODE -ne 0) { throw 'v4.20.2 commercial reset UI test compilation failed.' }
& $java -cp $stubOut V4202CommercialReviewUiTest
if ($LASTEXITCODE -ne 0) { throw 'v4.20.2 commercial reset UI regression failed.' }
# v4.20.4: physical step ledger continuation and history/correction integrity.
$commercialContinuation = Join-Path $root 'engine-tests\V4204CommercialContinuationAndCorrectionTest.java'
& $javac --release 17 -encoding UTF-8 -cp $outDir -d $outDir $commercialContinuation
if ($LASTEXITCODE -ne 0) { throw 'v4.20.4 commercial continuation compilation failed.' }
& $java -cp $outDir V4204CommercialContinuationAndCorrectionTest
if ($LASTEXITCODE -ne 0) { throw 'v4.20.4 commercial continuation regression failed.' }
# v4.20.5: Enhanced graph calculus/physical-model correction limits.
$enhancedCommercial4205 = Join-Path $root 'engine-tests\V4205EnhancedCommercialBoundaryTest.java'
& $javac --release 17 -encoding UTF-8 -cp $outDir -d $outDir $enhancedCommercial4205
if ($LASTEXITCODE -ne 0) { throw 'v4.20.5 calculus/commercial regression compilation failed.' }
& $java -cp $outDir V4205EnhancedCommercialBoundaryTest
if ($LASTEXITCODE -ne 0) { throw 'v4.20.5 calculus/commercial regression failed.' }
$enhancedUi4205 = Join-Path $root 'engine-tests\V4205EnhancedGraphUiAndProfileTest.java'
& $javac --release 17 -encoding UTF-8 -cp $stubOut -d $stubOut $enhancedUi4205
if ($LASTEXITCODE -ne 0) { throw 'v4.20.5 graph UI regression compilation failed.' }
& $java -cp $stubOut V4205EnhancedGraphUiAndProfileTest
if ($LASTEXITCODE -ne 0) { throw 'v4.20.5 graph UI regression failed.' }
# v4.20.6: geometric curve sampling and physical commercial hold-to-review.
foreach ($suite in @('V4206CurveGeometryTest')) {
    $source = Join-Path $root ("engine-tests\" + $suite + '.java')
    & $javac --release 17 -encoding UTF-8 -cp $outDir -d $outDir $source
    if ($LASTEXITCODE -ne 0) { throw ($suite + ' compilation failed.') }
    & $java -cp $outDir $suite
    if ($LASTEXITCODE -ne 0) { throw ($suite + ' regression failed.') }
}
foreach ($suite in @('V4206EnhancedCurvesUiTest','V4206CommercialHeldReviewUiTest')) {
    $source = Join-Path $root ("engine-tests\" + $suite + '.java')
    & $javac --release 17 -encoding UTF-8 -cp $stubOut -d $stubOut $source
    if ($LASTEXITCODE -ne 0) { throw ($suite + ' compilation failed.') }
    & $java -cp $stubOut $suite
    if ($LASTEXITCODE -ne 0) { throw ($suite + ' regression failed.') }
}
# v4.20.7: separate authentic DJ/MJ key geometry and accessible options.
$commercialLayout = Join-Path $root 'engine-tests\V4207CommercialKeypadLayoutUiTest.java'
& $javac --release 17 -encoding UTF-8 -cp $stubOut -d $stubOut $commercialLayout
if ($LASTEXITCODE -ne 0) { throw 'v4.20.7 commercial UI test compilation failed.' }
& $java -cp $stubOut V4207CommercialKeypadLayoutUiTest
if ($LASTEXITCODE -ne 0) { throw 'v4.20.7 commercial UI test failed.' }
# v4.20.9: visual theme isolation and model-specific physical geometry.
$artAudit = Join-Path $root 'engine-tests\V4209ArtworkThemeUiTest.java'
& $javac --release 17 -encoding UTF-8 -cp $stubOut -d $stubOut $artAudit
if ($LASTEXITCODE -ne 0) { throw 'v4.20.9 artwork audit compilation failed.' }
& $java -cp $stubOut V4209ArtworkThemeUiTest
if ($LASTEXITCODE -ne 0) { throw 'v4.20.9 artwork audit failed.' }
# v4.21: Enhanced polar/parametric trace and physical Distribution typography.
$traceEngine = Join-Path $root 'engine-tests\V4210ExtraCurveTraceTest.java'
& $javac --release 17 -encoding UTF-8 -cp $outDir -d $outDir $traceEngine
if ($LASTEXITCODE -ne 0) { throw 'v4.21 curve trace test compilation failed.' }
& $java -cp $outDir V4210ExtraCurveTraceTest
if ($LASTEXITCODE -ne 0) { throw 'v4.21 curve trace regression failed.' }
foreach ($suite in @('V4210EnhancedTraceUiTest','V4210DistributionTypographyUiTest')) {
    $source = Join-Path $root ("engine-tests\" + $suite + '.java')
    & $javac --release 17 -encoding UTF-8 -cp $stubOut -d $stubOut $source
    if ($LASTEXITCODE -ne 0) { throw ($suite + ' compilation failed.') }
    & $java -cp $stubOut $suite
    if ($LASTEXITCODE -ne 0) { throw ($suite + ' failed.') }
}
# v4.21.1: original CW RIGHT submenu routing and Enhanced graph/table linkage.
$graphTableTest = Join-Path $root 'engine-tests\V4211GraphValueTableTest.java'
& $javac --release 17 -encoding UTF-8 -cp $outDir -d $outDir $graphTableTest
if ($LASTEXITCODE -ne 0) { throw 'v4.21.1 graph table compilation failed.' }
& $java -cp $outDir V4211GraphValueTableTest
if ($LASTEXITCODE -ne 0) { throw 'v4.21.1 graph table engine regression failed.' }
foreach ($suite in @('V4211PhysicalSubmenuUiTest','V4211EnhancedGraphTableUiTest')) {
    $source = Join-Path $root ("engine-tests\" + $suite + '.java')
    & $javac --release 17 -encoding UTF-8 -cp $stubOut -d $stubOut $source
    if ($LASTEXITCODE -ne 0) { throw ($suite + ' compilation failed.') }
    & $java -cp $stubOut $suite
    if ($LASTEXITCODE -ne 0) { throw ($suite + ' regression failed.') }
}
# v4.21.2: saved Enhanced workspace and viewport scaling, independent of physical modes.
$graphPersistence = Join-Path $root 'engine-tests\V4212GraphPersistenceAspectTest.java'
& $javac --release 17 -encoding UTF-8 -cp $outDir -d $outDir $graphPersistence
if ($LASTEXITCODE -ne 0) { throw 'v4.21.2 graph persistence compilation failed.' }
& $java -cp $outDir V4212GraphPersistenceAspectTest
if ($LASTEXITCODE -ne 0) { throw 'v4.21.2 graph persistence regression failed.' }
$graphSlotUi = Join-Path $root 'engine-tests\V4212GraphWorkspaceUiTest.java'
& $javac --release 17 -encoding UTF-8 -cp $stubOut -d $stubOut $graphSlotUi
if ($LASTEXITCODE -ne 0) { throw 'v4.21.2 graph slot UI compilation failed.' }
& $java -cp $stubOut V4212GraphWorkspaceUiTest
if ($LASTEXITCODE -ne 0) { throw 'v4.21.2 graph slot UI regression failed.' }
# v4.21.3: new scatter regression and four physical model safety checks.
$scatterEngine = Join-Path $root 'engine-tests\V4213EnhancedScatterTest.java'
& $javac --release 17 -encoding UTF-8 -cp $outDir -d $outDir $scatterEngine
if ($LASTEXITCODE -ne 0) { throw 'v4.21.3 scatter engine test compilation failed.' }
& $java -cp $outDir V4213EnhancedScatterTest
if ($LASTEXITCODE -ne 0) { throw 'v4.21.3 scatter engine regression failed.' }
foreach ($suite in @('V4213EnhancedScatterUiTest','V4213FourModeAcceptanceAudit')) {
    $source = Join-Path $root ("engine-tests\" + $suite + '.java')
    & $javac --release 17 -encoding UTF-8 -cp $stubOut -d $stubOut $source
    if ($LASTEXITCODE -ne 0) { throw ($suite + ' compilation failed.') }
    & $java -cp $stubOut $suite
    if ($LASTEXITCODE -ne 0) { throw ($suite + ' regression failed.') }
}
# v4.21.4: inequality shading, piecewise plots and dataset editing/import/export.
$advancedEngine = Join-Path $root 'engine-tests\V4214EnhancedAdvancedGraphTest.java'
& $javac --release 17 -encoding UTF-8 -cp $outDir -d $outDir $advancedEngine
if ($LASTEXITCODE -ne 0) { throw 'v4.21.4 advanced graph engine compilation failed.' }
& $java -cp $outDir V4214EnhancedAdvancedGraphTest
if ($LASTEXITCODE -ne 0) { throw 'v4.21.4 advanced graph engine regression failed.' }
$advancedUi = Join-Path $root 'engine-tests\V4214EnhancedAdvancedGraphUiTest.java'
& $javac --release 17 -encoding UTF-8 -cp $stubOut -d $stubOut $advancedUi
if ($LASTEXITCODE -ne 0) { throw 'v4.21.4 advanced graph UI compilation failed.' }
& $java -cp $stubOut V4214EnhancedAdvancedGraphUiTest
if ($LASTEXITCODE -ne 0) { throw 'v4.21.4 advanced graph UI regression failed.' }
    # v4.21.5 advanced numerical and NCG4 integration. Includes regressions,
    # implicit contours, sequences, named datasets and statistical graph views.
    $advancedTest = Join-Path $root 'engine-tests\V4215AdvancedNumericalTest.java'
    & $javac --release 17 -encoding UTF-8 -cp $outDir -d $outDir $advancedTest
    if ($LASTEXITCODE -ne 0) { throw 'v4.21.5 advanced numerical compilation failed.' }
    & $java -cp $outDir V4215AdvancedNumericalTest
    if ($LASTEXITCODE -ne 0) { throw 'v4.21.5 advanced numerical test failed.' }
    # v4.21.7 Advanced Studio navigation and mode isolation, real production dispatcher.
    $studioTest = Join-Path $root 'engine-tests\V4217AdvancedStudioUiTest.java'
    & $javac --release 17 -encoding UTF-8 -cp $stubOut -d $stubOut $studioTest
    if ($LASTEXITCODE -ne 0) { throw 'v4.21.7 Studio UI test compilation failed.' }
    & $java -cp $stubOut V4217AdvancedStudioUiTest
    if ($LASTEXITCODE -ne 0) { throw 'v4.21.7 Studio UI regression failed.' }
    # v4.21.8: test all four calculator profiles and the practical modules.
    foreach ($suite in @('V4216AdvancedRegionsGeometryTest','V4218PracticalMathTest')) {
        $source = Join-Path $root ("engine-tests\" + $suite + '.java')
        & $javac --release 17 -encoding UTF-8 -cp $outDir -d $outDir $source
        if ($LASTEXITCODE -ne 0) { throw ($suite + ' compilation failed.') }
        & $java -cp $outDir $suite
        if ($LASTEXITCODE -ne 0) { throw ($suite + ' regression failed.') }
    }
    foreach ($suite in @('V4215AdvancedUiTest','V4216AdvancedRegionsGeometryUiTest','V4218FourModeUsabilityTest')) {
        $source = Join-Path $root ("engine-tests\" + $suite + '.java')
        & $javac --release 17 -encoding UTF-8 -cp $stubOut -d $stubOut $source
        if ($LASTEXITCODE -ne 0) { throw ($suite + ' compilation failed.') }
        if ($suite -eq 'V4218FourModeUsabilityTest') {
            & $java "-Darcmath.root=$root" -cp $stubOut $suite
        } else {
            & $java -cp $stubOut $suite
        }
        if ($LASTEXITCODE -ne 0) { throw ($suite + ' regression failed.') }
    }
    # v4.21.9 standalone Advanced recipes, recovery and strict physical-source gate.
    $advancedRecipeTest = Join-Path $root 'engine-tests\V4219AdvancedPlotRecipesTest.java'
    & $javac --release 17 -encoding UTF-8 -cp $outDir -d $outDir $advancedRecipeTest
    if ($LASTEXITCODE -ne 0) { throw 'v4.21.9 Advanced recipe tests did not compile.' }
    & $java -cp $outDir V4219AdvancedPlotRecipesTest
    if ($LASTEXITCODE -ne 0) { throw 'v4.21.9 Advanced recipes failed.' }
    $advancedUiTest = Join-Path $root 'engine-tests\V4219AdvancedRecoveryUiTest.java'
    & $javac --release 17 -encoding UTF-8 -cp $stubOut -d $stubOut $advancedUiTest
    if ($LASTEXITCODE -ne 0) { throw 'v4.21.9 Advanced UI tests did not compile.' }
    & $java "-Darcmath.root=$root" -cp $stubOut V4219AdvancedRecoveryUiTest
    if ($LASTEXITCODE -ne 0) { throw 'v4.21.9 Advanced UI tests failed.' }
    $physicalHashes = Get-Content (Join-Path $root 'docs\V4219_PHYSICAL_MODE_HASHES.sha256')
    foreach ($item in $physicalHashes) {
        $parts = $item -split '  ', 2
        $physicalPath = Join-Path $root ($parts[1] -replace '/', '\')
        $actual = (Get-FileHash $physicalPath -Algorithm SHA256).Hash.ToLowerInvariant()
        if ($actual -ne $parts[0].ToLowerInvariant()) { throw "Physical component changed: $($parts[1])" }
    }
    Write-Host "PASS: $($physicalHashes.Count) preserved physical component SHA256 checks"
    # v4.21.10: graph Analysis Lab and production menu dispatch, Advanced only.
    foreach ($suite in @('V42110AdvancedAnalysisLabTest')) {
        $source = Join-Path $root ("engine-tests\" + $suite + '.java')
        & $javac --release 17 -encoding UTF-8 -cp $outDir -d $outDir $source
        if ($LASTEXITCODE -ne 0) { throw ($suite + ' compilation failed.') }
        & $java -cp $outDir $suite
        if ($LASTEXITCODE -ne 0) { throw ($suite + ' regression failed.') }
    }
    $labUiTest = Join-Path $root 'engine-tests\V42110AdvancedLabUiTest.java'
    & $javac --release 17 -encoding UTF-8 -cp $stubOut -d $stubOut $labUiTest
    if ($LASTEXITCODE -ne 0) { throw 'v4.21.10 Advanced Lab UI test compilation failed.' }
    & $java -cp $stubOut V42110AdvancedLabUiTest
    if ($LASTEXITCODE -ne 0) { throw 'v4.21.10 Advanced Lab UI regression failed.' }
    # v4.21.11: Advanced-native integrated mathematical workbench.
    $workbenchTest = Join-Path $root 'engine-tests\V42111AdvancedMathWorkbenchTest.java'
    & $javac --release 17 -encoding UTF-8 -cp $outDir -d $outDir $workbenchTest
    if ($LASTEXITCODE -ne 0) { throw 'v4.21.11 Workbench math test compilation failed.' }
    & $java -cp $outDir V42111AdvancedMathWorkbenchTest
    if ($LASTEXITCODE -ne 0) { throw 'v4.21.11 Workbench numerical regression failed.' }
    $workbenchUiTest = Join-Path $root 'engine-tests\V42111UnifiedWorkbenchUiTest.java'
    & $javac --release 17 -encoding UTF-8 -cp $stubOut -d $stubOut $workbenchUiTest
    if ($LASTEXITCODE -ne 0) { throw 'v4.21.11 Workbench UI compilation failed.' }
    & $java -cp $stubOut V42111UnifiedWorkbenchUiTest
    if ($LASTEXITCODE -ne 0) { throw 'v4.21.11 Workbench UI regression failed.' }


    # v4.21.12 Advanced-only CAS/interactive geometry/programming/linked workbook.
    $v42112Math = Join-Path $root 'engine-tests\V42112AdvancedCoreTest.java'
    & $javac --release 17 -encoding UTF-8 -cp $outDir -d $outDir $v42112Math
    if ($LASTEXITCODE -ne 0) { throw 'v4.21.12 math core tests failed to compile' }
    & $java -cp $outDir V42112AdvancedCoreTest
    if ($LASTEXITCODE -ne 0) { throw 'v4.21.12 math core checks failed' }
    $v42112Ui = Join-Path $root 'engine-tests\V42112AdvancedUiIsolationTest.java'
    & $javac --release 17 -encoding UTF-8 -cp $stubOut -d $stubOut $v42112Ui
    if ($LASTEXITCODE -ne 0) { throw 'v4.21.12 Android UI tests failed to compile' }
    & $java "-Darcmath.root=$root" -cp $stubOut V42112AdvancedUiIsolationTest
    if ($LASTEXITCODE -ne 0) { throw 'v4.21.12 Advanced-only UI/physical isolation failed' }
    # v4.21.13: integrated lab workspace, symbolic GCD/integration, scripts,
    # geometry constraints, worksheet transactions and physical isolation.
    foreach ($suite in @('V42113IntegratedAdvancedCoreTest','V42113DynamicGeometryTest')) {
        $source = Join-Path $root ("engine-tests\" + $suite + '.java')
        & $javac --release 17 -encoding UTF-8 -cp $outDir -d $outDir $source
        if ($LASTEXITCODE -ne 0) { throw ($suite + ' compilation failed') }
        & $java -cp $outDir $suite
        if ($LASTEXITCODE -ne 0) { throw ($suite + ' regression failed') }
    }
    $v42113Ui = Join-Path $root 'engine-tests\V42113IntegratedUiTest.java'
    & $javac --release 17 -encoding UTF-8 -cp $stubOut -d $stubOut $v42113Ui
    if ($LASTEXITCODE -ne 0) { throw 'v4.21.13 integration UI compilation failed' }
    & $java -cp $stubOut V42113IntegratedUiTest
    if ($LASTEXITCODE -ne 0) { throw 'v4.21.13 integration UI regression failed' }
    # v4.21.14: Graph Explorer, 3D surface, live calculus notebook, RK4,
    # multi-argument math scripts and physical-profile isolation.
    & powershell.exe -NoProfile -ExecutionPolicy Bypass -File (Join-Path $PSScriptRoot 'test_v42114_focus.ps1')
    if ($LASTEXITCODE -ne 0) { throw 'v4.21.14 focused graphing regression gate failed' }
    & powershell.exe -NoProfile -ExecutionPolicy Bypass -File (Join-Path $PSScriptRoot 'test_v42115_focus.ps1')
    if ($LASTEXITCODE -ne 0) { throw 'v4.21.15 Advanced depth regression gate failed' }
} # -SkipTests bypasses source regressions; use test_v42115_focus.ps1 for fast testing.
$launcher = Join-Path $PSScriptRoot 'run_gradle.ps1'
# Gradle is resolved by run_gradle.ps1; do not recreate the wrapper offline.

Write-Host 'Building APK (Android 8 minimum / API 26)...'
& powershell.exe -NoProfile -ExecutionPolicy Bypass -File $launcher assembleDebug
if ($LASTEXITCODE -ne 0) { throw 'Gradle assembleDebug failed (see error above).' }
$apk = Join-Path $root 'app\build\outputs\apk\debug\app-debug.apk'
if (-not (Test-Path $apk)) { throw "Expected APK not found: $apk" }
Write-Host "SUCCESS: Android APK: $apk"
