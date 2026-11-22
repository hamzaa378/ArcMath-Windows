param([switch]$IncludeInherited)
$ErrorActionPreference='Stop'
$root=(Resolve-Path (Join-Path $PSScriptRoot '..')).Path
if ($IncludeInherited) {
    & (Join-Path $PSScriptRoot 'test_v42110_focus.ps1')
    if (-not $?) { throw 'Inherited v4.21.10 suite failed' }
}
. (Join-Path $PSScriptRoot 'select_java.ps1')
$jdk=Select-NovaCalcJdk
$java=Join-Path $jdk 'bin\java.exe'
$javac=Join-Path $jdk 'bin\javac.exe'
$out=Join-Path $root 'engine-tests\out'
$ui=Join-Path $root 'engine-tests\android-stub-classes'
New-Item -Force -ItemType Directory -Path $out,$ui | Out-Null
$mathFiles=@(Get-ChildItem (Join-Path $root 'app\src\main\java\com\novacalc\app\math') -Filter '*.java' | ForEach-Object FullName)
$tests=@('V4219AdvancedPlotRecipesTest','V42110AdvancedAnalysisLabTest','V42111AdvancedMathWorkbenchTest')
$testSources=@($tests | ForEach-Object { Join-Path $root ("engine-tests\" + $_ + '.java') })
& $javac --release 17 -encoding UTF-8 -d $out @mathFiles @testSources
if ($LASTEXITCODE -ne 0) { throw 'Workbench mathematical source compilation failed' }
foreach($name in $tests) {
    & $java -cp $out $name
    if ($LASTEXITCODE -ne 0) { throw "Workbench numerical suite failed: $name" }
}
$stubFiles=@(Get-ChildItem (Join-Path $root 'engine-tests\android-stubs') -Filter '*.java' -Recurse | ForEach-Object FullName)
& $javac --release 17 -encoding UTF-8 -d $ui @stubFiles
if ($LASTEXITCODE -ne 0) { throw 'Android signature-stub compilation failed' }
$productionSources=@(Get-ChildItem (Join-Path $root 'app\src\main\java') -Filter '*.java' -Recurse | ForEach-Object FullName)
& $javac --release 17 -encoding UTF-8 -cp $ui -d $ui @productionSources
if ($LASTEXITCODE -ne 0) { throw 'Android source compilation against stubs failed' }
$uiTests=@('V4218FourModeUsabilityTest','V4219AdvancedRecoveryUiTest','V42110AdvancedLabUiTest','V42111UnifiedWorkbenchUiTest')
$uiTestSources=@($uiTests | ForEach-Object { Join-Path $root ("engine-tests\" + $_ + '.java') })
& $javac --release 17 -encoding UTF-8 -cp $ui -d $ui @uiTestSources
if ($LASTEXITCODE -ne 0) { throw 'Workbench Android UI tests did not compile' }
foreach ($name in $uiTests) {
    & $java "-Darcmath.root=$root" -cp $ui $name
    if ($LASTEXITCODE -ne 0) { throw "Workbench UI suite failed: $name" }
}
$hashLines=Get-Content (Join-Path $root 'docs\V4219_PHYSICAL_MODE_HASHES.sha256')
foreach($entry in $hashLines) {
    $parts=$entry -split '  ',2
    $expected=$parts[0].ToLowerInvariant()
    $path=Join-Path $root ($parts[1] -replace '/', '\')
    if ((Get-FileHash $path -Algorithm SHA256).Hash.ToLowerInvariant() -ne $expected) {
        throw "Physical mode source changed unexpectedly: $($parts[1])"
    }
}
Write-Host "PASS: $($hashLines.Count) protected physical-mode source hashes"
Write-Host 'PASS: v4.21.11 focused numerical, UI, prior selected and physical isolation checks.'
Write-Host 'NOTE: Native Android APK/device verification and full historical regression completion remain separate.'
