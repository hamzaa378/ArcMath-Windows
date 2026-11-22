param([switch]$IncludeInherited)
$ErrorActionPreference = 'Stop'
$root = (Resolve-Path (Join-Path $PSScriptRoot '..')).Path
if ($IncludeInherited) {
    & (Join-Path $PSScriptRoot 'test_v42111_focus.ps1')
    if ($LASTEXITCODE -ne 0) { throw 'v4.21.11 focused test gate failed' }
    & (Join-Path $PSScriptRoot 'test_v42112_focus.ps1')
    if ($LASTEXITCODE -ne 0) { throw 'v4.21.12 focused test gate failed' }
}
. (Join-Path $PSScriptRoot 'select_java.ps1')
$jdk=Select-NovaCalcJdk
$java=Join-Path $jdk 'bin\java.exe'
$javac=Join-Path $jdk 'bin\javac.exe'
$out=Join-Path $root 'engine-tests\out'
$ui=Join-Path $root 'engine-tests\android-stub-classes'
New-Item -ItemType Directory -Force -Path $out,$ui | Out-Null
$math=@(Get-ChildItem (Join-Path $root 'app\src\main\java\com\novacalc\app\math') -Filter '*.java' | ForEach-Object FullName)
$core=@('V42113IntegratedAdvancedCoreTest.java','V42113DynamicGeometryTest.java') | ForEach-Object { Join-Path $root ('engine-tests\'+$_) }
& $javac --release 17 -encoding UTF-8 -d $out @math @core
if ($LASTEXITCODE -ne 0) { throw 'v4.21.13 core test compilation failed' }
foreach ($suite in @('V42113IntegratedAdvancedCoreTest','V42113DynamicGeometryTest')) {
    & $java -cp $out $suite
    if ($LASTEXITCODE -ne 0) { throw "$suite failed" }
}
$stubs=@(Get-ChildItem (Join-Path $root 'engine-tests\android-stubs') -Filter '*.java' -Recurse | ForEach-Object FullName)
& $javac --release 17 -encoding UTF-8 -d $ui @stubs
if ($LASTEXITCODE -ne 0) { throw 'Android stub compilation failed' }
$sources=@(Get-ChildItem (Join-Path $root 'app\src\main\java') -Filter '*.java' -Recurse | ForEach-Object FullName)
& $javac --release 17 -encoding UTF-8 -cp $ui -d $ui @sources
if ($LASTEXITCODE -ne 0) { throw 'Production Android Java source compilation failed' }
& $javac --release 17 -encoding UTF-8 -cp $ui -d $ui (Join-Path $root 'engine-tests\V42113IntegratedUiTest.java')
if ($LASTEXITCODE -ne 0) { throw 'Integrated UI test compilation failed' }
& $java -cp $ui V42113IntegratedUiTest
if ($LASTEXITCODE -ne 0) { throw 'Integrated UI checks failed' }
$hashes=Get-Content (Join-Path $root 'docs\V4219_PHYSICAL_MODE_HASHES.sha256')
foreach ($line in $hashes) {
    $parts=$line -split '  ',2
    $physical=(Join-Path $root ($parts[1] -replace '/', '\'))
    $actual=(Get-FileHash -LiteralPath $physical -Algorithm SHA256).Hash.ToLowerInvariant()
    if ($actual -ne $parts[0].ToLowerInvariant()) { throw "Physical mode modified: $($parts[1])" }
}
Write-Host "PASS: $($hashes.Count) protected physical calculator files retained exact historical hashes"
Write-Host 'PASS: v4.21.13 focused CAS, geometry, notebook, scripts, archive and UI suites'
Write-Host 'NOTE: Native Gradle APK and device acceptance remain separate.'
