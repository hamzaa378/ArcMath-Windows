param([switch]$IncludeInherited)
$ErrorActionPreference='Stop'
# Python 3.14 on Windows otherwise defaults to CP1252 when reading Java files.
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
    & $javac --release 17 -encoding UTF-8 -d $out @math 'engine-tests\V42120AdvancedDepthTest.java'
    if($LASTEXITCODE -ne 0){throw 'v4.21.20 math compilation failed'}
    & $java -cp $out V42120AdvancedDepthTest
    if($LASTEXITCODE -ne 0){throw 'v4.21.20 math regression failed'}
    $stubs=@(Get-ChildItem 'engine-tests\android-stubs' -Recurse -Filter '*.java' | ForEach-Object FullName)
    & $javac --release 17 -encoding UTF-8 -d $ui @stubs
    if($LASTEXITCODE -ne 0){throw 'Android test stubs failed'}
    $sources=@(Get-ChildItem 'app\src\main\java' -Recurse -Filter '*.java' | ForEach-Object FullName)
    & $javac --release 17 -encoding UTF-8 -cp $ui -d $ui @sources
    if($LASTEXITCODE -ne 0){throw 'Android Java source compilation failed'}
    & $javac --release 17 -encoding UTF-8 -cp $ui -d $ui 'engine-tests\V42120AdvancedUiTest.java'
    if($LASTEXITCODE -ne 0){throw 'v4.21.20 UI checks could not compile'}
    & $java -cp $ui V42120AdvancedUiTest
    if($LASTEXITCODE -ne 0){throw 'v4.21.20 UI regression failed'}
    if($IncludeInherited){
        $oldMath=@('V42119AdvancedDepthTest','V42118AdvancedDiagnosticsTest','V42117FiveLabsTest',
          'V42116AdvancedIntegrationTest','V42115ExactCasGeometryTest','V42113IntegratedAdvancedCoreTest')
        foreach($n in $oldMath){& $javac --release 17 -encoding UTF-8 -cp $out -d $out "engine-tests\$n.java"
            if($LASTEXITCODE -ne 0){throw "Inherited source compile failed: $n"}}
        foreach($n in $oldMath){& $java -cp $out $n
            if($LASTEXITCODE -ne 0){throw "Inherited source check failed: $n"}}
        $oldUi=@('V42119AdvancedUiTest','V42118AdvancedUiTest','V42117FiveLabsUiTest',
          'V42116SurfaceUiTest','V42113IntegratedUiTest')
        foreach($n in $oldUi){& $javac --release 17 -encoding UTF-8 -cp $ui -d $ui "engine-tests\$n.java"
            if($LASTEXITCODE -ne 0){throw "Inherited UI compile failed: $n"}}
        foreach($n in $oldUi){& $java -cp $ui $n
            if($LASTEXITCODE -ne 0){throw "Inherited UI check failed: $n"}}
    }
    $py=Get-Command py -ErrorAction SilentlyContinue
    $python=Get-Command python -ErrorAction SilentlyContinue
    if($py){& py -3 'scripts\check_v4219_physical_fidelity.py';if($LASTEXITCODE -ne 0){throw 'Physical source integrity failed'}
            & py -3 'scripts\verify_v42120_manifest.py';if($LASTEXITCODE -ne 0){throw 'v4.21.20 inventory failed'}}
    elseif($python){& python 'scripts\check_v4219_physical_fidelity.py';if($LASTEXITCODE -ne 0){throw 'Physical source integrity failed'}
                   & python 'scripts\verify_v42120_manifest.py';if($LASTEXITCODE -ne 0){throw 'v4.21.20 inventory failed'}}
    else{throw 'Python 3 needed for source integrity verification'}
    Write-Host 'PASS: ArcMath v4.21.20 source-level gate. Native APK/device tests are separate.'
} finally {Pop-Location}
