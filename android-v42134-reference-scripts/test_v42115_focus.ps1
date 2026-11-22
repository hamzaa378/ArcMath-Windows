param([switch]$IncludeInherited)
$ErrorActionPreference='Stop'
$root=(Resolve-Path (Join-Path $PSScriptRoot '..')).Path
Push-Location $root
try {
    if($IncludeInherited){
        & powershell.exe -NoProfile -ExecutionPolicy Bypass -File (Join-Path $PSScriptRoot 'test_v42114_focus.ps1') -IncludeInherited
        if($LASTEXITCODE -ne 0){ throw 'Inherited v4.21.11–14 regression tests failed' }
    }
    . (Join-Path $PSScriptRoot 'select_java.ps1')
    $jdk=Select-NovaCalcJdk
    $javac=Join-Path $jdk 'bin\javac.exe'
    $java=Join-Path $jdk 'bin\java.exe'
    $out=Join-Path $root 'engine-tests\out'
    $ui=Join-Path $root 'engine-tests\android-stub-classes'
    New-Item -ItemType Directory -Force -Path $out,$ui | Out-Null
    $math=@(Get-ChildItem (Join-Path $root 'app\src\main\java\com\novacalc\app\math') -Filter '*.java' | ForEach-Object FullName)
    $casTest=Join-Path $root 'engine-tests\V42115ExactCasGeometryTest.java'
    & $javac --release 17 -encoding UTF-8 -d $out @math $casTest
    if($LASTEXITCODE -ne 0){ throw 'v4.21.15 Advanced math compilation failed' }
    & $java -cp $out V42115ExactCasGeometryTest
    if($LASTEXITCODE -ne 0){ throw 'v4.21.15 CAS and dynamic geometry regression failed' }
    $stubFiles=@(Get-ChildItem (Join-Path $root 'engine-tests\android-stubs') -Recurse -Filter '*.java' | ForEach-Object FullName)
    & $javac --release 17 -encoding UTF-8 -d $ui @stubFiles
    if($LASTEXITCODE -ne 0){ throw 'Android API stubs did not compile' }
    $androidFiles=@(Get-ChildItem (Join-Path $root 'app\src\main\java') -Recurse -Filter '*.java' | ForEach-Object FullName)
    & $javac --release 17 -encoding UTF-8 -cp $ui -d $ui @androidFiles
    if($LASTEXITCODE -ne 0){ throw 'Android production Java sources did not compile' }
    $testFiles=@('V42115SurfaceIntegrityTest','V42115AdvancedUiIsolationTest')
    foreach($name in $testFiles){
        & $javac --release 17 -encoding UTF-8 -cp $ui -d $ui (Join-Path $root ("engine-tests\$name.java"))
        if($LASTEXITCODE -ne 0){throw "$name compilation failed"}
        & $java -cp $ui $name
        if($LASTEXITCODE -ne 0){throw "$name failed"}
    }
    $hashes=Get-Content (Join-Path $root 'docs\V4219_PHYSICAL_MODE_HASHES.sha256')
    foreach($line in $hashes){
        $parts=$line -split '  ',2
        $actual=(Get-FileHash -LiteralPath (Join-Path $root ($parts[1] -replace '/', '\')) -Algorithm SHA256).Hash.ToLowerInvariant()
        if($actual -ne $parts[0].ToLowerInvariant()){throw "Physical-mode protected file changed: $($parts[1])"}
    }
    Write-Host "PASS: $($hashes.Count) physical-mode files preserved"
    Write-Host 'PASS: v4.21.15 focused source acceptance gate'
    Write-Host 'NOT VERIFIED: Native Android build and actual-device acceptance'
} finally {Pop-Location}
