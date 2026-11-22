$ErrorActionPreference = 'Stop'
$root = (Resolve-Path (Join-Path $PSScriptRoot '..')).Path
& (Join-Path $PSScriptRoot 'test_v4216_focus.ps1')
if ($LASTEXITCODE -ne 0) { throw 'Inherited v4.21.6 source tests failed' }
. (Join-Path $PSScriptRoot 'select_java.ps1')
$javaHome = Select-NovaCalcJdk
$javac = Join-Path $javaHome 'bin\javac.exe'
$java = Join-Path $javaHome 'bin\java.exe'
$out = Join-Path $root 'engine-tests\android-stub-classes'
& $javac --release 17 -encoding UTF-8 -cp $out -d $out (Join-Path $root 'engine-tests\V4217AdvancedStudioUiTest.java')
if ($LASTEXITCODE -ne 0) { throw 'v4.21.7 UI compilation failed' }
& $java -cp $out V4217AdvancedStudioUiTest
if ($LASTEXITCODE -ne 0) { throw 'v4.21.7 UI tests failed' }
Write-Host 'PASS: v4.21.7 focused source suites (not a native APK or device test)'
