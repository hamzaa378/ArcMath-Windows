$ErrorActionPreference='Stop'
$root=(Resolve-Path (Join-Path $PSScriptRoot '..')).Path
. (Join-Path $PSScriptRoot 'select_java.ps1')
$jdk=Select-NovaCalcJdk
$java=Join-Path $jdk 'bin\java.exe'
$javac=Join-Path $jdk 'bin\javac.exe'
$mathFiles=@(Get-ChildItem (Join-Path $root 'app\src\main\java\com\novacalc\app\math') -Filter '*.java' | ForEach-Object {$_.FullName})
$out=Join-Path $root 'engine-tests\out'
New-Item -ItemType Directory -Force -Path $out | Out-Null
& $javac --release 17 -encoding UTF-8 -d $out @mathFiles (Join-Path $root 'engine-tests\V4215AdvancedNumericalTest.java')
if($LASTEXITCODE -ne 0){throw 'Advanced numerical source compilation failed'}
& $java -cp $out V4215AdvancedNumericalTest
if($LASTEXITCODE -ne 0){throw 'Advanced numerical tests failed'}
$stubOut=Join-Path $root 'engine-tests\android-stub-classes'
New-Item -ItemType Directory -Force -Path $stubOut | Out-Null
$stubs=@(Get-ChildItem (Join-Path $root 'engine-tests\android-stubs') -Recurse -Filter '*.java' | ForEach-Object {$_.FullName})
$source=@(Get-ChildItem (Join-Path $root 'app\src\main\java') -Recurse -Filter '*.java' | ForEach-Object {$_.FullName})
& $javac --release 17 -encoding UTF-8 -d $stubOut @stubs @source (Join-Path $root 'engine-tests\V4215AdvancedUiTest.java')
if($LASTEXITCODE -ne 0){throw 'Production Android UI signature source compilation failed'}
& $java -cp $stubOut V4215AdvancedUiTest
if($LASTEXITCODE -ne 0){throw 'Production Android UI signature tests failed'}
Write-Host 'PASS: v4.21.5 numerical and UI source checks. Native Android SDK/device tests still required.'
