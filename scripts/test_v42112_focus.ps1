param([switch]$IncludeInherited)
$ErrorActionPreference='Stop'
$root=(Resolve-Path (Join-Path $PSScriptRoot '..')).Path
if ($IncludeInherited) {
    & (Join-Path $PSScriptRoot 'test_v42111_focus.ps1')
    if (-not $?) { throw 'Inherited v4.21.11 focused suite failed' }
}
. (Join-Path $PSScriptRoot 'select_java.ps1')
$jdk=Select-NovaCalcJdk
$java=Join-Path $jdk 'bin\java.exe'
$javac=Join-Path $jdk 'bin\javac.exe'
$out=Join-Path $root 'engine-tests\out'
$ui=Join-Path $root 'engine-tests\android-stub-classes'
New-Item -Force -ItemType Directory -Path $out,$ui | Out-Null
$math=@(Get-ChildItem (Join-Path $root 'app\src\main\java\com\novacalc\app\math') -Filter '*.java' | ForEach-Object FullName)
$mathTest=Join-Path $root 'engine-tests\V42112AdvancedCoreTest.java'
& $javac --release 17 -encoding UTF-8 -d $out @math $mathTest
if ($LASTEXITCODE -ne 0) { throw 'Advanced symbolic/geometry/programming/workbook compilation failed' }
& $java -cp $out V42112AdvancedCoreTest
if ($LASTEXITCODE -ne 0) { throw 'Advanced numerical regressions failed' }
$stubs=@(Get-ChildItem (Join-Path $root 'engine-tests\android-stubs') -Filter '*.java' -Recurse | ForEach-Object FullName)
& $javac --release 17 -encoding UTF-8 -d $ui @stubs
if ($LASTEXITCODE -ne 0) { throw 'Android signature-stub compilation failed' }
$app=@(Get-ChildItem (Join-Path $root 'app\src\main\java') -Filter '*.java' -Recurse | ForEach-Object FullName)
& $javac --release 17 -encoding UTF-8 -cp $ui -d $ui @app
if ($LASTEXITCODE -ne 0) { throw 'Android production Java source compilation failed' }
$uiTest=Join-Path $root 'engine-tests\V42112AdvancedUiIsolationTest.java'
& $javac --release 17 -encoding UTF-8 -cp $ui -d $ui $uiTest
if ($LASTEXITCODE -ne 0) { throw 'Advanced UI test compilation failed' }
& $java "-Darcmath.root=$root" -cp $ui V42112AdvancedUiIsolationTest
if ($LASTEXITCODE -ne 0) { throw 'Advanced-only UI/profile isolation checks failed' }
$hashes=Get-Content (Join-Path $root 'docs\V4219_PHYSICAL_MODE_HASHES.sha256')
foreach ($record in $hashes) {
    $pair=$record -split '  ',2
    $path=Join-Path $root ($pair[1] -replace '/', '\')
    if ((Get-FileHash $path -Algorithm SHA256).Hash.ToLowerInvariant() -ne $pair[0].ToLowerInvariant()) {
        throw "Protected physical calculator component changed: $($pair[1])"
    }
}
Write-Host "PASS: $($hashes.Count) original physical-mode source hashes verified"
Write-Host 'PASS: v4.21.12 focused numerical, Android-stub and physical-mode isolation checks'
Write-Host 'NOTE: Native Gradle APK compilation and device testing must be performed separately.'
