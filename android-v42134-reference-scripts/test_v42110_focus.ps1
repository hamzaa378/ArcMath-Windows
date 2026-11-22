$ErrorActionPreference = 'Stop'
$root = Split-Path -Parent $PSScriptRoot
& (Join-Path $PSScriptRoot 'test_v4219_focus.ps1')
if ($LASTEXITCODE -ne 0) { throw 'Inherited v4.21.9 focused suite failed' }
. (Join-Path $PSScriptRoot 'select_java.ps1')
$javaHome = Select-NovaCalcJdk
$java = Join-Path $javaHome 'bin\java.exe'
$javac = Join-Path $javaHome 'bin\javac.exe'
$out = Join-Path $root 'engine-tests\out'
New-Item -ItemType Directory -Force -Path $out | Out-Null
$mathFiles = @(Get-ChildItem (Join-Path $root 'app\src\main\java\com\novacalc\app\math') -Filter '*.java' | ForEach-Object FullName)
& $javac --release 17 -encoding UTF-8 -d $out @mathFiles (Join-Path $root 'engine-tests\V42110AdvancedAnalysisLabTest.java')
if ($LASTEXITCODE -ne 0) { throw 'Analysis Lab numerical tests did not compile' }
& $java -cp $out V42110AdvancedAnalysisLabTest
if ($LASTEXITCODE -ne 0) { throw 'Analysis Lab numerical tests failed' }
# Recompile production UI before testing dispatch; no Bash dependency on Windows.
$ui = Join-Path $root 'engine-tests\android-stub-classes'
New-Item -ItemType Directory -Force -Path $ui | Out-Null
$stubs = @(Get-ChildItem (Join-Path $root 'engine-tests\android-stubs') -Recurse -Filter '*.java' | ForEach-Object FullName)
& $javac --release 17 -encoding UTF-8 -d $ui @stubs
if ($LASTEXITCODE -ne 0) { throw 'Android signature stubs did not compile' }
$appSources = @(Get-ChildItem (Join-Path $root 'app\src\main\java') -Recurse -Filter '*.java' | ForEach-Object FullName)
& $javac --release 17 -encoding UTF-8 -cp $ui -d $ui @appSources
if ($LASTEXITCODE -ne 0) { throw 'Production Android sources did not compile against stubs' }
& $javac --release 17 -encoding UTF-8 -cp $ui -d $ui (Join-Path $root 'engine-tests\V42110AdvancedLabUiTest.java')
if ($LASTEXITCODE -ne 0) { throw 'Analysis Lab UI tests did not compile' }
& $java -cp $ui V42110AdvancedLabUiTest
if ($LASTEXITCODE -ne 0) { throw 'Analysis Lab UI tests failed' }
$hashes = Get-Content (Join-Path $root 'docs\V4219_PHYSICAL_MODE_HASHES.sha256')
foreach ($entry in $hashes) {
    $parts = $entry -split '  ', 2
    $path = Join-Path $root ($parts[1] -replace '/', '\')
    $actual = (Get-FileHash $path -Algorithm SHA256).Hash
    if ($actual.ToLowerInvariant() -ne $parts[0].ToLowerInvariant()) { throw "Physical source changed unexpectedly: $($parts[1])" }
}
Write-Host "PASS: $($hashes.Count) strict physical-source hashes verified"
Write-Host 'PASS: v4.21.10 new and inherited focused source checks. Native APK and device tests remain separate.'
