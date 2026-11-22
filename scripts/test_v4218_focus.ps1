$ErrorActionPreference = 'Stop'
$root = (Resolve-Path (Join-Path $PSScriptRoot '..')).Path
& (Join-Path $PSScriptRoot 'test_v4217_focus.ps1')
if ($LASTEXITCODE -ne 0) { throw 'Inherited v4.21.7 source suites failed' }
. (Join-Path $PSScriptRoot 'select_java.ps1')
$javaHome = Select-NovaCalcJdk
$javac = Join-Path $javaHome 'bin\javac.exe'
$java = Join-Path $javaHome 'bin\java.exe'
$math = @(Get-ChildItem (Join-Path $root 'app\src\main\java\com\novacalc\app\math') -Filter '*.java' | ForEach-Object {$_.FullName})
$out = Join-Path $root 'engine-tests\out'
New-Item -ItemType Directory -Force -Path $out | Out-Null
& $javac --release 17 -encoding UTF-8 -d $out @math (Join-Path $root 'engine-tests\V4218PracticalMathTest.java')
if ($LASTEXITCODE -ne 0) { throw 'v4.21.8 practical math compilation failed' }
& $java -cp $out V4218PracticalMathTest
if ($LASTEXITCODE -ne 0) { throw 'v4.21.8 practical math tests failed' }
$uiOut = Join-Path $root 'engine-tests\android-stub-classes'
& $javac --release 17 -encoding UTF-8 -cp $uiOut -d $uiOut (Join-Path $root 'engine-tests\V4218FourModeUsabilityTest.java')
if ($LASTEXITCODE -ne 0) { throw 'v4.21.8 UI compilation failed' }
& $java "-Darcmath.root=$root" -cp $uiOut V4218FourModeUsabilityTest
if ($LASTEXITCODE -ne 0) { throw 'v4.21.8.1 mode-fidelity regression failed' }
Write-Host 'PASS: v4.21.8 focused suites. Native APK/device acceptance are separate.'
