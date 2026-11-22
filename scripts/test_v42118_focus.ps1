param([switch]$IncludeInherited)
$ErrorActionPreference = 'Stop'
$root=(Resolve-Path (Join-Path $PSScriptRoot '..')).Path
Push-Location $root
try {
    . (Join-Path $PSScriptRoot 'select_java.ps1')
    $jdk=Select-NovaCalcJdk
    $javac=Join-Path $jdk 'bin\javac.exe'
    $java=Join-Path $jdk 'bin\java.exe'
    $out=Join-Path $root 'engine-tests\out'
    $ui=Join-Path $root 'engine-tests\android-stub-classes'
    New-Item -ItemType Directory -Force -Path $out,$ui | Out-Null
    $math=@(Get-ChildItem 'app\src\main\java\com\novacalc\app\math' -Filter '*.java' | ForEach-Object FullName)
    $test=Join-Path $root 'engine-tests\V42118AdvancedDiagnosticsTest.java'
    & $javac --release 17 -encoding UTF-8 -d $out @math $test
    if($LASTEXITCODE -ne 0){throw 'v4.21.18 math compilation failed'}
    & $java -cp $out V42118AdvancedDiagnosticsTest
    if($LASTEXITCODE -ne 0){throw 'v4.21.18 mathematical regression failed'}
    $stubs=@(Get-ChildItem 'engine-tests\android-stubs' -Recurse -Filter '*.java' | ForEach-Object FullName)
    & $javac --release 17 -encoding UTF-8 -d $ui @stubs
    if($LASTEXITCODE -ne 0){throw 'Android stub compilation failed'}
    $source=@(Get-ChildItem 'app\src\main\java' -Recurse -Filter '*.java' | ForEach-Object FullName)
    & $javac --release 17 -encoding UTF-8 -cp $ui -d $ui @source
    if($LASTEXITCODE -ne 0){throw 'Production Android Java source compilation failed'}
    & $javac --release 17 -encoding UTF-8 -cp $ui -d $ui 'engine-tests\V42118AdvancedUiTest.java'
    if($LASTEXITCODE -ne 0){throw 'New UI tests compilation failed'}
    & $java -cp $ui V42118AdvancedUiTest
    if($LASTEXITCODE -ne 0){throw 'v4.21.18 UI regression failed'}
    if($IncludeInherited){
        & $javac --release 17 -encoding UTF-8 -cp $out -d $out 'engine-tests\V42117FiveLabsTest.java' 'engine-tests\V42116AdvancedIntegrationTest.java'
        if($LASTEXITCODE -ne 0){throw 'Inherited math compilation failed'}
        & $java -cp $out V42117FiveLabsTest
        if($LASTEXITCODE -ne 0){throw 'Inherited v4.21.17 math failed'}
        & $java -cp $out V42116AdvancedIntegrationTest
        if($LASTEXITCODE -ne 0){throw 'Inherited v4.21.16 math failed'}
        & $javac --release 17 -encoding UTF-8 -cp $ui -d $ui 'engine-tests\V42117FiveLabsUiTest.java' 'engine-tests\V42116SurfaceUiTest.java'
        if($LASTEXITCODE -ne 0){throw 'Inherited UI compilation failed'}
        & $java -cp $ui V42117FiveLabsUiTest
        if($LASTEXITCODE -ne 0){throw 'Inherited v4.21.17 UI failed'}
        & $java -cp $ui V42116SurfaceUiTest
        if($LASTEXITCODE -ne 0){throw 'Inherited v4.21.16 UI failed'}
    }
    $py=Get-Command py -ErrorAction SilentlyContinue
    $python=Get-Command python -ErrorAction SilentlyContinue
    if($py){& py -3 'scripts\check_v4219_physical_fidelity.py';if($LASTEXITCODE -ne 0){throw 'Physical mode hash check failed'}
            & py -3 'scripts\verify_v42118_manifest.py';if($LASTEXITCODE -ne 0){throw 'Release manifest failed'}}
    elseif($python){& python 'scripts\check_v4219_physical_fidelity.py';if($LASTEXITCODE -ne 0){throw 'Physical mode hash check failed'}
                   & python 'scripts\verify_v42118_manifest.py';if($LASTEXITCODE -ne 0){throw 'Release manifest failed'}}
    else {
       $hashes=Get-Content 'docs\V4219_PHYSICAL_MODE_HASHES.sha256'
       foreach($line in $hashes){$parts=$line -split '  ',2
         $actual=(Get-FileHash -LiteralPath $parts[1] -Algorithm SHA256).Hash.ToLowerInvariant()
         if($actual -ne $parts[0]){throw "Physical source changed: $($parts[1])"}}
       Write-Host 'PASS: 6 protected physical source files unchanged'
       Write-Warning 'Python is missing; archive/inventory verification skipped, install Python 3 and rerun'
    }
    Write-Host 'PASS: v4.21.18 source-level release gate (NOT native APK/device acceptance)'
} finally {Pop-Location}
