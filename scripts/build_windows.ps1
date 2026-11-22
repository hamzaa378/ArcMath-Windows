param([switch]$SkipTests,[string]$JdkPath='')
$ErrorActionPreference = 'Stop'
$root = (Resolve-Path (Join-Path $PSScriptRoot '..')).Path
Write-Host 'NovaCalc Android v4.18: selecting JDK, testing and building'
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
foreach ($testName in @('V46EsStatisticsCwSolverUiTest','V47MenuWrapUiTest','V47DmsPhysicalUiTest','V48DistributionUiTest','V410TableSpreadsheetUiTest','V411SpreadsheetGrabRetentionUiTest','V413KeyAndMenuParityUiTest','V414StatsDistributionSolverSymbolsUiTest','V415ContextMenusMathBoxUiTest','V416LongValuesEsUiTest','V417PowerCombinatoricsModesUiTest','V418DistributionDecimalUiTest')) {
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

} # -SkipTests bypasses every source regression suite, including v4.14, v4.15, v4.16, v4.17 and v4.18.
$launcher = Join-Path $PSScriptRoot 'run_gradle.ps1'
# Gradle is resolved by run_gradle.ps1; do not recreate the wrapper offline.

Write-Host 'Building APK (Android 8 minimum / API 26)...'
& powershell.exe -NoProfile -ExecutionPolicy Bypass -File $launcher assembleDebug
if ($LASTEXITCODE -ne 0) { throw 'Gradle assembleDebug failed (see error above).' }
$apk = Join-Path $root 'app\build\outputs\apk\debug\app-debug.apk'
if (-not (Test-Path $apk)) { throw "Expected APK not found: $apk" }
Write-Host "SUCCESS: Android APK: $apk"
