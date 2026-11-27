param([string]$JdkHome='',[switch]$Gui)
$ErrorActionPreference='Stop'
$env:PYTHONUTF8='1'
. (Join-Path $PSScriptRoot 'resolve_jdk.ps1')
$jdk=Resolve-NovaCalcJdk -JdkHome $JdkHome
& (Join-Path $PSScriptRoot 'build_desktop.ps1') -JdkHome $jdk.Home
if ($LASTEXITCODE -ne 0) {throw 'Build failed'}
$argsList=@((Join-Path $PSScriptRoot 'test_desktop.py'),'--jdk-home',$jdk.Home,'--compile-all')
if ($Gui) {$argsList+='--gui'}
& python @argsList
if ($LASTEXITCODE -ne 0) {throw 'HF8 targeted verification failed'}
Write-Host 'PASS: HF8 desktop targeted verification'
