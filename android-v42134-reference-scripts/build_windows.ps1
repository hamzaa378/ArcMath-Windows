param([switch]$SkipTests,[switch]$IncludeInherited,[string]$JdkPath='')
$ErrorActionPreference='Stop'
$env:PYTHONUTF8='1'
$root=(Resolve-Path (Join-Path $PSScriptRoot '..')).Path
Write-Host 'ArcMath Studio Android v4.21.34: ClassPad QR inspector and web bridge + native build'
. (Join-Path $PSScriptRoot 'select_java.ps1')
$null=Select-NovaCalcJdk -RequestedPath $JdkPath
if(-not $SkipTests){
  $args=@('-NoProfile','-ExecutionPolicy','Bypass','-File',(Join-Path $PSScriptRoot 'test_v42134_focus.ps1'))
  if($IncludeInherited){$args+='-IncludeInherited'}
  & powershell.exe @args
  if($LASTEXITCODE -ne 0){throw 'v4.21.34 source regressions failed'}
}
& powershell.exe -NoProfile -ExecutionPolicy Bypass -File (Join-Path $PSScriptRoot 'run_gradle.ps1') assembleDebug
if($LASTEXITCODE -ne 0){throw 'Native Gradle assembleDebug failed'}
$apk=Join-Path $root 'app\build\outputs\apk\debug\app-debug.apk'
if(-not (Test-Path $apk)){throw "Missing built APK: $apk"}
Write-Host "SUCCESS: Android debug APK $apk"
