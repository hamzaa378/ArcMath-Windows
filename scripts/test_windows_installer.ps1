param(
    [ValidateSet('CurrentUser','AllUsers')][string]$Scope='CurrentUser',
    [switch]$KeepInstalled
)
$ErrorActionPreference='Stop'
if($env:OS -ne 'Windows_NT'){throw 'This test must run on actual Windows.'}
$root=(Resolve-Path (Join-Path $PSScriptRoot '..')).Path
$setup=Join-Path $root 'desktop\dist\ArcMathStudio_v4.26.18_Windows_Setup.exe'
if(-not(Test-Path $setup)){throw "Build the NSIS installer first: $setup"}
if($Scope -eq 'AllUsers'){
    $principal=[Security.Principal.WindowsPrincipal] [Security.Principal.WindowsIdentity]::GetCurrent()
    if(-not $principal.IsInRole([Security.Principal.WindowsBuiltInRole]::Administrator)){
        throw 'Open PowerShell with Run as administrator to test /AllUsers. This cannot elevate silently.'
    }
}
$registration=if($Scope -eq 'AllUsers'){'HKLM:\Software\Microsoft\Windows\CurrentVersion\Uninstall\ArcMathStudio'}else{'HKCU:\Software\Microsoft\Windows\CurrentVersion\Uninstall\ArcMathStudio'}
if(Test-Path $registration){throw "Existing ${Scope} ArcMath Studio installation detected; uninstall it manually before testing: $registration"}
Write-Host "Installing via /S /$Scope on Windows..."
$process=Start-Process -FilePath $setup -ArgumentList @('/S',"/$Scope") -Wait -PassThru
if($process.ExitCode -ne 0){throw "NSIS setup exited $($process.ExitCode)"}
if(-not(Test-Path $registration)){throw "Installer did not register correct scope: $registration"}
$info=Get-ItemProperty $registration
$launcher=Join-Path $info.InstallLocation 'ArcMathStudio.exe'
if(-not(Test-Path $launcher)){throw "Expected executable missing: $launcher"}
$test=Start-Process -FilePath $launcher -ArgumentList '--self-test' -Wait -PassThru
if($test.ExitCode -ne 0){throw "Native launcher self-test failed: $($test.ExitCode)"}
Write-Host "PASS: $Scope installation, registry registration, and native self-test."
if(-not $KeepInstalled){
    $uninstaller=Join-Path $info.InstallLocation 'Uninstall.exe'
    $uninstall=Start-Process -FilePath $uninstaller -ArgumentList '/S' -Wait -PassThru
    if($uninstall.ExitCode -ne 0){throw "Uninstaller failed: $($uninstall.ExitCode)"}
    if(Test-Path $registration){throw 'Uninstaller did not remove its registration'}
    Write-Host "PASS: $Scope silent uninstall and registry cleanup."
}
