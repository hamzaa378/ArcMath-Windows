$ErrorActionPreference = 'Stop'
$root = Split-Path -Parent $PSScriptRoot
& (Join-Path $PSScriptRoot 'test_v4218_focus.ps1')
if ($LASTEXITCODE -ne 0) { throw 'Inherited v4.21.8 source tests failed' }
. (Join-Path $PSScriptRoot 'select_java.ps1')
$javaHome = Select-NovaCalcJdk
$java = Join-Path $javaHome 'bin\java.exe'
$javac = Join-Path $javaHome 'bin\javac.exe'
$out = Join-Path $root 'engine-tests\out'
New-Item -ItemType Directory -Force -Path $out | Out-Null
$mathFiles = @(Get-ChildItem (Join-Path $root 'app\src\main\java\com\novacalc\app\math') -Filter '*.java' | ForEach-Object FullName)
& $javac --release 17 -encoding UTF-8 -d $out @mathFiles (Join-Path $root 'engine-tests\V4219AdvancedPlotRecipesTest.java')
if ($LASTEXITCODE -ne 0) { throw 'Advanced plot recipes did not compile' }
& $java -cp $out V4219AdvancedPlotRecipesTest
if ($LASTEXITCODE -ne 0) { throw 'Advanced recipes regression failed' }
$ui = Join-Path $root 'engine-tests\android-stub-classes'
& $javac --release 17 -encoding UTF-8 -cp $ui -d $ui (Join-Path $root 'engine-tests\V4219AdvancedRecoveryUiTest.java')
if ($LASTEXITCODE -ne 0) { throw 'Advanced UI test did not compile' }
& $java "-Darcmath.root=$root" -cp $ui V4219AdvancedRecoveryUiTest
if ($LASTEXITCODE -ne 0) { throw 'Advanced UI regression failed' }
$hashes = Get-Content (Join-Path $root 'docs\V4219_PHYSICAL_MODE_HASHES.sha256')
foreach ($entry in $hashes) {
    $parts = $entry -split '  ', 2
    $path = Join-Path $root ($parts[1] -replace '/', '\')
    $actual = (Get-FileHash $path -Algorithm SHA256).Hash
    if ($actual.ToLowerInvariant() -ne $parts[0].ToLowerInvariant()) { throw "Physical source changed unexpectedly: $($parts[1])" }
}
Write-Host "PASS: $($hashes.Count) physical-source hashes match v4.21.8.1"
Write-Host 'PASS: v4.21.9 inherited + new focused checks (APK/device checks separate)'
