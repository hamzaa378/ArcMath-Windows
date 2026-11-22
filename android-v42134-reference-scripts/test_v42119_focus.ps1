param([switch]$IncludeInherited)
$ErrorActionPreference='Stop'
# Force UTF-8 for Python 3.14+ on Windows; do not depend on the CP1252 locale.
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
    & $javac --release 17 -encoding UTF-8 -d $out @math 'engine-tests\V42119AdvancedDepthTest.java'
    if($LASTEXITCODE -ne 0){throw 'v4.21.19 numerical source compilation failed'}
    & $java -cp $out V42119AdvancedDepthTest
    if($LASTEXITCODE -ne 0){throw 'v4.21.19 numerical tests failed'}
    $stubs=@(Get-ChildItem 'engine-tests\android-stubs' -Recurse -Filter '*.java' | ForEach-Object FullName)
    & $javac --release 17 -encoding UTF-8 -d $ui @stubs
    if($LASTEXITCODE -ne 0){throw 'Android test-stub compilation failed'}
    $sources=@(Get-ChildItem 'app\src\main\java' -Recurse -Filter '*.java' | ForEach-Object FullName)
    & $javac --release 17 -encoding UTF-8 -cp $ui -d $ui @sources
    if($LASTEXITCODE -ne 0){throw 'Android production Java failed to compile against stubs'}
    & $javac --release 17 -encoding UTF-8 -cp $ui -d $ui 'engine-tests\V42119AdvancedUiTest.java'
    if($LASTEXITCODE -ne 0){throw 'New Advanced UI source test compile failed'}
    & $java -cp $ui V42119AdvancedUiTest
    if($LASTEXITCODE -ne 0){throw 'New Advanced UI test failed'}
    if($IncludeInherited){
        $oldMath=@('V42118AdvancedDiagnosticsTest','V42117FiveLabsTest','V42116AdvancedIntegrationTest',
          'V42113IntegratedAdvancedCoreTest','V42115ExactCasGeometryTest')
        foreach($n in $oldMath){ & $javac --release 17 -encoding UTF-8 -cp $out -d $out "engine-tests\$n.java"
            if($LASTEXITCODE -ne 0){throw "Inherited math compile failed: $n"}}
        foreach($n in $oldMath){ & $java -cp $out $n
            if($LASTEXITCODE -ne 0){throw "Inherited math failed: $n"}}
        $oldUi=@('V42118AdvancedUiTest','V42117FiveLabsUiTest','V42116SurfaceUiTest','V42113IntegratedUiTest')
        foreach($n in $oldUi){ & $javac --release 17 -encoding UTF-8 -cp $ui -d $ui "engine-tests\$n.java"
            if($LASTEXITCODE -ne 0){throw "Inherited UI compile failed: $n"}}
        foreach($n in $oldUi){ & $java -cp $ui $n
            if($LASTEXITCODE -ne 0){throw "Inherited UI failed: $n"}}
    }
    $py=Get-Command py -ErrorAction SilentlyContinue
    $python=Get-Command python -ErrorAction SilentlyContinue
    if($py){ & py -3 'scripts\check_v4219_physical_fidelity.py';if($LASTEXITCODE -ne 0){throw 'Physical mode integrity failed'}
              & py -3 'scripts\verify_v42119_manifest.py';if($LASTEXITCODE -ne 0){throw 'Package inventory failed'} }
    elseif($python){ & python 'scripts\check_v4219_physical_fidelity.py';if($LASTEXITCODE -ne 0){throw 'Physical mode integrity failed'}
                     & python 'scripts\verify_v42119_manifest.py';if($LASTEXITCODE -ne 0){throw 'Package inventory failed'} }
    else {throw 'Python 3 is required for complete source integrity verification'}
    Write-Host 'PASS: v4.21.19 source gate. Native APK build and physical-device acceptance NOT verified.'
} finally {Pop-Location}
