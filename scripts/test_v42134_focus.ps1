param([switch]$IncludeInherited)
$ErrorActionPreference='Stop'
$env:PYTHONUTF8='1'
$root=(Resolve-Path (Join-Path $PSScriptRoot '..')).Path
Push-Location $root
try {
  . (Join-Path $PSScriptRoot 'select_java.ps1')
  $jdk=Select-NovaCalcJdk
  $javac=Join-Path $jdk 'bin\javac.exe'; $java=Join-Path $jdk 'bin\java.exe'
  $out=Join-Path $root 'engine-tests\out-v42134'
  $ui=Join-Path $root 'engine-tests\android-stub-classes-v42134'
  New-Item -ItemType Directory -Force -Path $out,$ui | Out-Null
  $math=@(Get-ChildItem 'app\src\main\java\com\novacalc\app\math' -Filter '*.java' | ForEach-Object FullName)
  & $javac --release 17 -encoding UTF-8 -d $out @math 'engine-tests\V42132GroupingAndStatsMathTest.java' 'engine-tests\V42133HigherMathematicsTest.java' 'engine-tests\V42128QrAndManualMathTest.java' 'engine-tests\V42126PhysicalParityMathTest.java' 'engine-tests\V42129SensitivityTest.java' 'engine-tests\V42130CorrelatedUncertaintyTest.java' 'engine-tests\V42130DistributionAndProvenanceTest.java'
  if($LASTEXITCODE -ne 0){throw 'New/physical mathematical compilation failed'}
  & $javac --release 17 -encoding UTF-8 -cp $out -d $out 'engine-tests\V42134ClassPadInteropTest.java'
  if($LASTEXITCODE -ne 0){throw 'ClassPad interoperability test compilation failed'}
  & $java -cp $out 'V42134ClassPadInteropTest'
  if($LASTEXITCODE -ne 0){throw 'ClassPad interoperability test failed'}
  foreach($n in @('V42133HigherMathematicsTest','V42132GroupingAndStatsMathTest','V42130CorrelatedUncertaintyTest','V42130DistributionAndProvenanceTest','V42129SensitivityTest','V42128QrAndManualMathTest','V42126PhysicalParityMathTest')){
    & $java -cp $out $n
    if($LASTEXITCODE -ne 0){throw "Mathematical test failed: $n"}
  }
  $stubs=@(Get-ChildItem 'engine-tests\android-stubs' -Recurse -Filter '*.java' | ForEach-Object FullName)
  & $javac --release 17 -encoding UTF-8 -d $ui @stubs
  if($LASTEXITCODE -ne 0){throw 'Android stub compilation failed'}
  $sources=@(Get-ChildItem 'app\src\main\java' -Recurse -Filter '*.java' | ForEach-Object FullName)
  & $javac --release 17 -encoding UTF-8 -cp $ui -d $ui @sources
  if($LASTEXITCODE -ne 0){throw 'Production Android Java source compilation failed'}
  foreach($n in @('V42133AdvancedUiAuditTest','V42132UiFormattingAndBrandingTest','V42131TableInputOutputUiTest','V42130UiAndRecoveryTest','V42129SafeImportUiTest','V42128QrAndAdvancedUiTest','V42127OriginalModelSetupUiTest','V42126PhysicalInputOutputUiTest')){
    & $javac --release 17 -encoding UTF-8 -cp $ui -d $ui "engine-tests\$n.java"
    if($LASTEXITCODE -ne 0){throw "UI compilation failed: $n"}
    & $java -cp $ui $n
    if($LASTEXITCODE -ne 0){throw "UI test failed: $n"}
  }
  if($IncludeInherited){
    foreach($n in @('CWRegressionTest','V420CommercialTest','V4203CommercialDisplayAndKeyTest','V4204CommercialContinuationAndCorrectionTest','V42124PhasePortraitTest','V42123GraphMathTest','V42122EngineeringTest')){
      & $javac --release 17 -encoding UTF-8 -cp $out -d $out "engine-tests\$n.java"
      if($LASTEXITCODE -ne 0){throw "Inherited math compilation failed: $n"}
      & $java -cp $out $n
      if($LASTEXITCODE -ne 0){throw "Inherited math test failed: $n"}
    }
    foreach($n in @('V4211PhysicalSubmenuUiTest','V4184LcdMenuOverlayUiTest','V4203CommercialDisplayUiTest','V4207CommercialKeypadLayoutUiTest','V4213FourModeAcceptanceAudit','V42125UniversalFeedbackTest','V42124AdvancedUiTest')){
      & $javac --release 17 -encoding UTF-8 -cp $ui -d $ui "engine-tests\$n.java"
      if($LASTEXITCODE -ne 0){throw "Inherited UI compilation failed: $n"}
      & $java -cp $ui $n
      if($LASTEXITCODE -ne 0){throw "Inherited UI test failed: $n"}
    }
  }
  $py=Get-Command py -ErrorAction SilentlyContinue
  if($py){$python='py';$pythonArgs=@('-3')}else{$python='python';$pythonArgs=@()}
  if(Get-Command node -ErrorAction SilentlyContinue){
    & node --test 'web\classpad-bridge\tests\interop.test.mjs'
    if($LASTEXITCODE -ne 0){throw 'Web interoperability tests failed'}
  }else{Write-Host 'NOT VERIFIED: Node.js missing; web tests skipped.'}
  & $python @pythonArgs 'scripts\check_v42128_fidelity.py'
  if($LASTEXITCODE -ne 0){throw 'Model-specific source fidelity check failed'}
  & $python @pythonArgs 'scripts\check_v2_ui_contracts.py'
  if($LASTEXITCODE -ne 0){throw 'LCD/input/output source contract failed'}
  & $python @pythonArgs 'scripts\verify_v42134_manifest.py'
  if($LASTEXITCODE -ne 0){throw 'Package source integrity check failed'}
  Write-Host 'PASS: v4.21.34 ClassPad capture and Android interop, inherited source fidelity and integrity. APK/device acceptance separate.'
} finally {Pop-Location}
