param(
    [ValidateSet('CurrentUser','AllUsers')][string]$Scope='CurrentUser',
    [switch]$KeepInstalled,
    [string]$SetupPath="",
    [string]$ExpectedJar=""
)
$ErrorActionPreference='Stop'
if($env:OS -ne 'Windows_NT'){throw 'This test must run on actual Windows.'}
$root=(Resolve-Path (Join-Path $PSScriptRoot '..')).Path
$version=(Get-Content (Join-Path $root 'VERSION') -Raw).Trim()
$setup=if($SetupPath -ne ''){(Resolve-Path $SetupPath).Path}else{Join-Path $root "desktop\dist\ArcMathStudio_v${version}_Windows_Setup.exe"}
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
if($info.DisplayVersion -ne $version){throw "Incorrect installed version: $($info.DisplayVersion)"}
$installedJar=Join-Path $info.InstallLocation "app\ArcMathStudio-Desktop-v$version.jar"
if(-not(Test-Path $installedJar)){throw "Missing installed JAR: $installedJar"}
if($ExpectedJar -ne '' -and (Get-FileHash -Algorithm SHA256 $ExpectedJar).Hash -ne (Get-FileHash -Algorithm SHA256 $installedJar).Hash){throw 'Installed JAR digest does not match the release.'}
$launcher=Join-Path $info.InstallLocation 'ArcMathStudio.exe'
$java=Join-Path $info.InstallLocation 'runtime\bin\java.exe'
$javaw=Join-Path $info.InstallLocation 'runtime\bin\javaw.exe'
if(Test-Path $launcher){
    $test=Start-Process -FilePath $launcher -ArgumentList '--self-test' -Wait -PassThru
}else{
    if(-not(Test-Path $java) -or -not(Test-Path $javaw)){throw 'Bundled Windows Java runtime missing'}
    $argline='-jar "'+$installedJar+'" --self-test'
    $test=Start-Process -FilePath $java -ArgumentList $argline -Wait -PassThru
}
if($test.ExitCode -ne 0){throw "Installed launcher self-test failed: $($test.ExitCode)"}
$programs=if($Scope -eq 'AllUsers'){[Environment]::GetFolderPath('CommonPrograms')}else{[Environment]::GetFolderPath('Programs')}
$shortcut=Join-Path $programs 'ArcMathStudio\ArcMath Studio.lnk'
if(-not(Test-Path $shortcut)){throw "Start Menu shortcut missing: $shortcut"}
$wsh=New-Object -ComObject WScript.Shell
$link=$wsh.CreateShortcut($shortcut)
$expectedTarget=if(Test-Path $launcher){$launcher}else{$javaw}
if($link.TargetPath -ne $expectedTarget){throw "Start menu shortcut has wrong target: $($link.TargetPath)"}
Write-Host "PASS: $Scope installation, registry registration, and native self-test."
if(-not $KeepInstalled){
    $uninstaller=Join-Path $info.InstallLocation 'Uninstall.exe'
    $uninstall=Start-Process -FilePath $uninstaller -ArgumentList '/S' -Wait -PassThru
    if($uninstall.ExitCode -ne 0){throw "Uninstaller failed: $($uninstall.ExitCode)"}
    if(Test-Path $registration){throw 'Uninstaller did not remove its registration'}
    if(Test-Path $shortcut){throw 'Uninstaller did not remove the Start menu shortcut'}
    if(Test-Path $installedJar){throw 'Uninstaller did not remove installed JAR'}
    Write-Host "PASS: $Scope silent uninstall and registry cleanup."
}
