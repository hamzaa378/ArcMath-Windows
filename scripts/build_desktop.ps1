param([switch]$Run,[switch]$Test,[string]$JdkHome='')
$ErrorActionPreference='Stop'
. (Join-Path $PSScriptRoot 'resolve_jdk.ps1')
$jdk=Resolve-NovaCalcJdk -JdkHome $JdkHome
$root=(Resolve-Path (Join-Path $PSScriptRoot '..')).Path
$classes=Join-Path $root 'desktop\build\classes'
$dist=Join-Path $root 'desktop\dist'
$version=(Get-Content (Join-Path $root 'VERSION') -Raw).Trim()
New-Item -ItemType Directory -Force -Path $classes,$dist | Out-Null
Get-ChildItem -Path $classes -Filter '*.class' -Recurse | Remove-Item -Force
$sourceRoots=@((Join-Path $root 'desktop\core\src\main\java'),(Join-Path $root 'desktop\src\main\java'))
$src=@(Get-ChildItem -Path $sourceRoots -Recurse -Filter '*.java' | ForEach-Object {$_.FullName})
if ($src.Count -eq 0) {throw 'Desktop source inventory is empty'}
Write-Host "Using full JDK: $($jdk.Home)"
& ($jdk.Javac) --release 17 -encoding UTF-8 -d $classes @src
if ($LASTEXITCODE -ne 0) {throw 'Desktop compilation failed'}
$resources=Join-Path $root 'desktop\src\main\resources'
if (Test-Path $resources -PathType Container) {Copy-Item -Path (Join-Path $resources '*') -Destination $classes -Recurse -Force}
$jar=Join-Path $dist ("ArcMathStudio-Desktop-v$version.jar")
& ($jdk.Jar) --create --file $jar --main-class com.novacalc.desktop.SwingLauncher -C $classes .
if ($LASTEXITCODE -ne 0) {throw 'JAR packaging failed'}
& ($jdk.Java) -jar $jar --self-test
if ($LASTEXITCODE -ne 0) {throw 'Desktop self-test failed'}
Write-Host "Built $jar"
if ($Test) {
    & python (Join-Path $PSScriptRoot 'test_desktop.py') --jdk-home $jdk.Home
    if ($LASTEXITCODE -ne 0) {throw 'Desktop targeted tests failed'}
}
if ($Run) {& ($jdk.Java) -jar $jar; if ($LASTEXITCODE -ne 0) {throw 'Launcher failed'}}
