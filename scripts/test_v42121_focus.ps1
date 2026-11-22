param([switch]$IncludeInherited)
$ErrorActionPreference='Stop'
$env:PYTHONUTF8='1'
$root=(Resolve-Path (Join-Path $PSScriptRoot '..')).Path
Push-Location $root
try {
  . (Join-Path $PSScriptRoot 'select_java.ps1')
  $jdk=Select-NovaCalcJdk
  $javac=Join-Path $jdk 'bin\javac.exe';$java=Join-Path $jdk 'bin\java.exe'
  $out=Join-Path $root 'engine-tests\out';$ui=Join-Path $root 'engine-tests\android-stub-classes'
  New-Item -ItemType Directory -Force -Path $out,$ui | Out-Null
  $math=@(Get-ChildItem 'app\src\main\java\com\novacalc\app\math' -Filter '*.java' | ForEach-Object FullName)
  & $javac --release 17 -encoding UTF-8 -d $out @math 'engine-tests\V42121ProgressiveTest.java' 'engine-tests\V42121OnlineReferenceTest.java'
  if($LASTEXITCODE -ne 0){throw 'C/D/B mathematics or published-spec compilation failed'}
  & $java -cp $out V42121ProgressiveTest
  if($LASTEXITCODE -ne 0){throw 'C/D/B numerical and workspace regression failed'}
  & $java -cp $out V42121OnlineReferenceTest
  if($LASTEXITCODE -ne 0){throw 'Online manufacturer-spec contract failed'}
  $stubs=@(Get-ChildItem 'engine-tests\android-stubs' -Recurse -Filter '*.java' | ForEach-Object FullName)
  & $javac --release 17 -encoding UTF-8 -d $ui @stubs
  if($LASTEXITCODE -ne 0){throw 'Android stub compilation failed'}
  $sources=@(Get-ChildItem 'app\src\main\java' -Recurse -Filter '*.java' | ForEach-Object FullName)
  & $javac --release 17 -encoding UTF-8 -cp $ui -d $ui @sources
  if($LASTEXITCODE -ne 0){throw 'Android source compilation failed'}
  & $javac --release 17 -encoding UTF-8 -cp $ui -d $ui 'engine-tests\V42121AdvancedUiTest.java'
  if($LASTEXITCODE -ne 0){throw 'New Android UI test compilation failed'}
  & $java -cp $ui V42121AdvancedUiTest
  if($LASTEXITCODE -ne 0){throw 'Advanced UI/physical isolation regression failed'}
  if($IncludeInherited){
    $mathTests=@('V42120AdvancedDepthTest','V42119AdvancedDepthTest','V42118AdvancedDiagnosticsTest',
      'V42117FiveLabsTest','V42116AdvancedIntegrationTest','V42115ExactCasGeometryTest','V42113IntegratedAdvancedCoreTest')
    foreach($n in $mathTests){
      & $javac --release 17 -encoding UTF-8 -cp $out -d $out "engine-tests\$n.java"
      if($LASTEXITCODE -ne 0){throw "Inherited mathematics compilation failed: $n"}
      & $java -cp $out $n
      if($LASTEXITCODE -ne 0){throw "Inherited mathematics failed: $n"}
    }
    $uiTests=@('V42120AdvancedUiTest','V42119AdvancedUiTest','V42118AdvancedUiTest',
      'V42117FiveLabsUiTest','V42116SurfaceUiTest','V42113IntegratedUiTest')
    foreach($n in $uiTests){
      & $javac --release 17 -encoding UTF-8 -cp $ui -d $ui "engine-tests\$n.java"
      if($LASTEXITCODE -ne 0){throw "Inherited UI compilation failed: $n"}
      & $java -cp $ui $n
      if($LASTEXITCODE -ne 0){throw "Inherited UI failed: $n"}
    }
  }
  $py=Get-Command py -ErrorAction SilentlyContinue
  if($py){$python='py';$pythonArgs=@('-3')}
  else{$python='python';$pythonArgs=@()}
  & $python @pythonArgs 'scripts\check_v4219_physical_fidelity.py'
  if($LASTEXITCODE -ne 0){throw 'Protected physical-source integrity check failed'}
  & $python @pythonArgs 'scripts\verify_v42121_manifest.py'
  if($LASTEXITCODE -ne 0){throw 'v4.21.21 source manifest verification failed'}
  Write-Host 'PASS: v4.21.21 C -> D -> B Advanced source verification; native APK/device acceptance separate.'
} finally {Pop-Location}
