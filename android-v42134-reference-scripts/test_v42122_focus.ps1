param([switch]$IncludeInherited)
$ErrorActionPreference='Stop'
$env:PYTHONUTF8='1'
$root=(Resolve-Path (Join-Path $PSScriptRoot '..')).Path
Push-Location $root
try {
  . (Join-Path $PSScriptRoot 'select_java.ps1')
  $jdk=Select-NovaCalcJdk
  $javac=Join-Path $jdk 'bin\javac.exe'; $java=Join-Path $jdk 'bin\java.exe'
  $out=Join-Path $root 'engine-tests\out'; $ui=Join-Path $root 'engine-tests\android-stub-classes'
  New-Item -ItemType Directory -Force -Path $out,$ui | Out-Null
  $math=@(Get-ChildItem 'app\src\main\java\com\novacalc\app\math' -Filter '*.java' | ForEach-Object FullName)
  & $javac --release 17 -encoding UTF-8 -d $out @math 'engine-tests\V42122EngineeringTest.java' 'engine-tests\V42121ProgressiveTest.java' 'engine-tests\V42121OnlineReferenceTest.java'
  if($LASTEXITCODE -ne 0){throw 'Mathematics compilation failed'}
  foreach($n in @('V42122EngineeringTest','V42121ProgressiveTest','V42121OnlineReferenceTest')){
    & $java -cp $out $n; if($LASTEXITCODE -ne 0){throw "Mathematics test failed: $n"}
  }
  $stubs=@(Get-ChildItem 'engine-tests\android-stubs' -Recurse -Filter '*.java' | ForEach-Object FullName)
  & $javac --release 17 -encoding UTF-8 -d $ui @stubs
  if($LASTEXITCODE -ne 0){throw 'Android stubs compilation failed'}
  $sources=@(Get-ChildItem 'app\src\main\java' -Recurse -Filter '*.java' | ForEach-Object FullName)
  & $javac --release 17 -encoding UTF-8 -cp $ui -d $ui @sources
  if($LASTEXITCODE -ne 0){throw 'Android application-source compilation failed'}
  & $javac --release 17 -encoding UTF-8 -cp $ui -d $ui 'engine-tests\V42122AdvancedUiTest.java' 'engine-tests\V42121AdvancedUiTest.java'
  if($LASTEXITCODE -ne 0){throw 'New Android UI test compilation failed'}
  foreach($n in @('V42122AdvancedUiTest','V42121AdvancedUiTest')){
    & $java -cp $ui $n; if($LASTEXITCODE -ne 0){throw "Android UI test failed: $n"}
  }
  if($IncludeInherited){
    foreach($n in @('V42120AdvancedDepthTest','V42119AdvancedDepthTest','V42118AdvancedDiagnosticsTest','V42117FiveLabsTest','V42116AdvancedIntegrationTest','V42115ExactCasGeometryTest','V42113IntegratedAdvancedCoreTest')){
      & $javac --release 17 -encoding UTF-8 -cp $out -d $out "engine-tests\$n.java"
      if($LASTEXITCODE -ne 0){throw "Inherited numerical compile failed: $n"}
      & $java -cp $out $n; if($LASTEXITCODE -ne 0){throw "Inherited numerical failed: $n"}
    }
    foreach($n in @('V42120AdvancedUiTest','V42119AdvancedUiTest','V42118AdvancedUiTest','V42117FiveLabsUiTest','V42116SurfaceUiTest','V42113IntegratedUiTest')){
      & $javac --release 17 -encoding UTF-8 -cp $ui -d $ui "engine-tests\$n.java"
      if($LASTEXITCODE -ne 0){throw "Inherited UI compile failed: $n"}
      & $java -cp $ui $n; if($LASTEXITCODE -ne 0){throw "Inherited UI failed: $n"}
    }
  }
  $py=Get-Command py -ErrorAction SilentlyContinue
  if($py){$python='py';$pythonArgs=@('-3')}else{$python='python';$pythonArgs=@()}
  & $python @pythonArgs 'scripts\check_v4219_physical_fidelity.py'
  if($LASTEXITCODE -ne 0){throw 'Physical-mode source integrity failed'}
  & $python @pythonArgs 'scripts\verify_v42122_manifest.py'
  if($LASTEXITCODE -ne 0){throw 'Source manifest verification failed'}
  Write-Host 'PASS: v4.21.22 Advanced source gate; native build/device tests are separate.'
} finally {Pop-Location}
