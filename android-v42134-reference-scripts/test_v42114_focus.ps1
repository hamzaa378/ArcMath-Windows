param([switch]$IncludeInherited)
$ErrorActionPreference = 'Stop'
$root = (Resolve-Path (Join-Path $PSScriptRoot '..')).Path
if ($IncludeInherited) {
    & (Join-Path $PSScriptRoot 'test_v42113_focus.ps1') -IncludeInherited
    if ($LASTEXITCODE -ne 0) { throw 'Inherited v4.21.11–13 tests failed' }
}
. (Join-Path $PSScriptRoot 'select_java.ps1')
$jdk = Select-NovaCalcJdk
$javac = Join-Path $jdk 'bin\javac.exe'
$java = Join-Path $jdk 'bin\java.exe'
$out = Join-Path $root 'engine-tests\out'
$ui = Join-Path $root 'engine-tests\android-stub-classes'
New-Item -ItemType Directory -Force -Path $out,$ui | Out-Null
$math = @(Get-ChildItem (Join-Path $root 'app\src\main\java\com\novacalc\app\math') -Filter '*.java' | ForEach-Object FullName)
$core = @('V42114GraphingExplorerTest','V42114NumericalSolverTest','V42114LinkedCalculusTest','V42114MultivariateScriptTest')
$uiTests = @('V42114GraphingUiTest','V42114Surface3DTest')
$coreFiles = @($core | ForEach-Object { Join-Path $root ('engine-tests\' + $_ + '.java') })
& $javac --release 17 -encoding UTF-8 -d $out @math @coreFiles
if ($LASTEXITCODE -ne 0) { throw 'Advanced math compilation failed' }
foreach ($test in $core) {
    & $java -cp $out $test
    if ($LASTEXITCODE -ne 0) { throw "$test failed" }
}
$stubFiles = @(Get-ChildItem (Join-Path $root 'engine-tests\android-stubs') -Filter '*.java' -Recurse | ForEach-Object FullName)
& $javac --release 17 -encoding UTF-8 -d $ui @stubFiles
if ($LASTEXITCODE -ne 0) { throw 'Android signature stubs failed' }
$androidFiles = @(Get-ChildItem (Join-Path $root 'app\src\main\java') -Filter '*.java' -Recurse | ForEach-Object FullName)
& $javac --release 17 -encoding UTF-8 -cp $ui -d $ui @androidFiles
if ($LASTEXITCODE -ne 0) { throw 'Production Android Java compilation failed' }
$uiFiles = @($uiTests | ForEach-Object { Join-Path $root ('engine-tests\' + $_ + '.java') })
& $javac --release 17 -encoding UTF-8 -cp $ui -d $ui @uiFiles
if ($LASTEXITCODE -ne 0) { throw 'Advanced UI regression compilation failed' }
foreach ($test in $uiTests) {
    & $java -cp $ui $test
    if ($LASTEXITCODE -ne 0) { throw "$test failed" }
}
$hashes = Get-Content (Join-Path $root 'docs\V4219_PHYSICAL_MODE_HASHES.sha256')
foreach ($line in $hashes) {
    $parts = $line -split '  ', 2
    $target = Join-Path $root ($parts[1] -replace '/', '\')
    $actual = (Get-FileHash -LiteralPath $target -Algorithm SHA256).Hash.ToLowerInvariant()
    if ($actual -ne $parts[0].ToLowerInvariant()) { throw "Physical calculator file changed: $($parts[1])" }
}
Write-Host "PASS: $($hashes.Count) protected physical files unchanged"
Write-Host 'PASS: v4.21.14 Advanced graphing-calculator source and UI checks'
Write-Host 'NOT VERIFIED: native APK or physical device.'
