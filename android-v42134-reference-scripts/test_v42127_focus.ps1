param([switch]$IncludeInherited)
$ErrorActionPreference='Stop'
$env:PYTHONUTF8='1'
$root=(Resolve-Path (Join-Path $PSScriptRoot '..')).Path
Push-Location $root
try {
  . (Join-Path $PSScriptRoot 'select_java.ps1')
  $jdk=Select-NovaCalcJdk
  $javac=Join-Path $jdk 'bin\javac.exe'; $java=Join-Path $jdk 'bin\java.exe'
  $out=Join-Path $root 'engine-tests\out-v42127'
  $ui=Join-Path $root 'engine-tests\android-stub-classes-v42127'
  New-Item -ItemType Directory -Force -Path $out,$ui | Out-Null
  $math=@(Get-ChildItem 'app\src\main\java\com\novacalc\app\math' -Filter '*.java' | ForEach-Object FullName)
  & $javac --release 17 -encoding UTF-8 -d $out @math 'engine-tests\V42126PhysicalParityMathTest.java'
  if($LASTEXITCODE -ne 0){throw 'Math compilation failed'}
  & $java -cp $out V42126PhysicalParityMathTest
  if($LASTEXITCODE -ne 0){throw 'Physical math and format tests failed'}
  $stubs=@(Get-ChildItem 'engine-tests\android-stubs' -Recurse -Filter '*.java' | ForEach-Object FullName)
  & $javac --release 17 -encoding UTF-8 -d $ui @stubs
  if($LASTEXITCODE -ne 0){throw 'Android stub compilation failed'}
  $sources=@(Get-ChildItem 'app\src\main\java' -Recurse -Filter '*.java' | ForEach-Object FullName)
  & $javac --release 17 -encoding UTF-8 -cp $ui -d $ui @sources
  if($LASTEXITCODE -ne 0){throw 'Production source compilation failed'}
  & $javac --release 17 -encoding UTF-8 -cp $ui -d $ui 'engine-tests\V42126PhysicalInputOutputUiTest.java'
  if($LASTEXITCODE -ne 0){throw 'UI test compilation failed'}
  & $java -cp $ui V42126PhysicalInputOutputUiTest
  if($LASTEXITCODE -ne 0){throw 'Physical UI tests failed'}
  & $javac --release 17 -encoding UTF-8 -cp $ui -d $ui 'engine-tests\V42127OriginalModelSetupUiTest.java'
  if($LASTEXITCODE -ne 0){throw 'Original-model UI test compilation failed'}
  & $java -cp $ui V42127OriginalModelSetupUiTest
  if($LASTEXITCODE -ne 0){throw 'Original-model UI test failed'}
  if($IncludeInherited){
    foreach($n in @('CWRegressionTest','V420CommercialTest','V4203CommercialDisplayAndKeyTest','V4204CommercialContinuationAndCorrectionTest','V42124PhasePortraitTest','V42123GraphMathTest','V42122EngineeringTest','V42121ProgressiveTest')){
      & $javac --release 17 -encoding UTF-8 -cp $out -d $out "engine-tests\$n.java"
      if($LASTEXITCODE -ne 0){throw "Inherited numerical compilation failed: $n"}
      & $java -cp $out $n
      if($LASTEXITCODE -ne 0){throw "Inherited numerical test failed: $n"}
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
  & $python @pythonArgs 'scripts\check_v42127_fidelity.py'
  if($LASTEXITCODE -ne 0){throw 'Physical key/engine protection failed'}
  & $python @pythonArgs 'scripts\verify_v42127_manifest.py'
  if($LASTEXITCODE -ne 0){throw 'Source SHA256 integrity check failed'}
  Write-Host 'PASS: v4.21.27 model identity, ES setup, physical input/output source gate. Native APK and physical-hardware acceptance separate.'
} finally {Pop-Location}
