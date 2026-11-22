$ErrorActionPreference = 'Stop'
$root = (Resolve-Path (Join-Path $PSScriptRoot '..')).Path
# Existing v4.21.5 focused suite (including Android production UI source against API stubs).
& (Join-Path $PSScriptRoot 'test_v4215_focus.ps1')
if ($LASTEXITCODE -ne 0) { throw 'Previous focused regression suite failed' }
. (Join-Path $PSScriptRoot 'select_java.ps1')
$jdk = Select-NovaCalcJdk
$javac = Join-Path $jdk 'bin\javac.exe'
$java = Join-Path $jdk 'bin\java.exe'
$math = @(Get-ChildItem (Join-Path $root 'app\src\main\java\com\novacalc\app\math') -Filter '*.java' | ForEach-Object { $_.FullName })
$out = Join-Path $root 'engine-tests\out'
New-Item -ItemType Directory -Force -Path $out | Out-Null
& $javac --release 17 -encoding UTF-8 -d $out @math (Join-Path $root 'engine-tests\V4216AdvancedRegionsGeometryTest.java')
if ($LASTEXITCODE -ne 0) { throw 'Advanced math compilation failed' }
& $java -cp $out V4216AdvancedRegionsGeometryTest
if ($LASTEXITCODE -ne 0) { throw 'Advanced math tests failed' }
$stubOut = Join-Path $root 'engine-tests\android-stub-classes'
$stubs = @(Get-ChildItem (Join-Path $root 'engine-tests\android-stubs') -Recurse -Filter '*.java' | ForEach-Object { $_.FullName })
$source = @(Get-ChildItem (Join-Path $root 'app\src\main\java') -Recurse -Filter '*.java' | ForEach-Object { $_.FullName })
& $javac --release 17 -encoding UTF-8 -d $stubOut @stubs @source (Join-Path $root 'engine-tests\V4216AdvancedRegionsGeometryUiTest.java')
if ($LASTEXITCODE -ne 0) { throw 'Advanced Android source compile failed' }
& $java -cp $stubOut V4216AdvancedRegionsGeometryUiTest
if ($LASTEXITCODE -ne 0) { throw 'Advanced Android-stub UI tests failed' }
Write-Host 'PASS: v4.21.6 advanced source tests. Native SDK build and actual Android device acceptance still required.'
