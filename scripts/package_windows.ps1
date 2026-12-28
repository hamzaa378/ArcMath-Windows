param(
    [switch]$SkipTests,
    [switch]$ImageOnly,
    [string]$NsIsPath = '',
    [string]$JdkHome = ''
)
$ErrorActionPreference = 'Stop'
if ($env:OS -ne 'Windows_NT') { throw 'Build and validate the Windows installer on a Windows computer.' }
. (Join-Path $PSScriptRoot 'resolve_jdk.ps1')
$jdk = Resolve-NovaCalcJdk -JdkHome $JdkHome -RequireJpackage
Write-Host "Windows installer will use JDK: $($jdk.Home)"
$root = (Resolve-Path (Join-Path $PSScriptRoot '..')).Path
$dist = Join-Path $root 'desktop\dist'
$version=(Get-Content (Join-Path $root 'VERSION') -Raw).Trim()
$jarName="ArcMathStudio-Desktop-v$version.jar"
$imageDir = Join-Path $root 'desktop\native-packages'
$image = Join-Path $imageDir 'ArcMathStudio'
$inputDir = Join-Path $root 'desktop\build\package-input'
New-Item -ItemType Directory -Force -Path $inputDir | Out-Null
Get-ChildItem $inputDir -File | Remove-Item -Force

& (Join-Path $PSScriptRoot 'build_desktop.ps1') -JdkHome $jdk.Home -Test:(-not $SkipTests)
if ($LASTEXITCODE -ne 0) { throw 'Compilation / desktop tests failed.' }
New-Item -ItemType Directory -Force -Path $imageDir, $dist | Out-Null
Copy-Item (Join-Path $dist $jarName) $inputDir
if (Test-Path $image) { Remove-Item -Recurse -Force $image }
& ($jdk.Jpackage) --type app-image --name ArcMathStudio --app-version $version `
    --input $inputDir --main-jar $jarName `
    --main-class com.novacalc.desktop.SwingLauncher --icon (Join-Path $root 'desktop\installer\windows\ArcMathStudio.ico') --dest $imageDir
if ($LASTEXITCODE -ne 0) { throw 'jpackage Windows app image build failed.' }
$launcher = Join-Path $image 'ArcMathStudio.exe'
if (-not (Test-Path $launcher)) { throw "Native Windows launcher not created: $launcher" }
$smoke=Start-Process -FilePath $launcher -ArgumentList '--self-test' -Wait -PassThru
if ($smoke.ExitCode -ne 0) { throw "Native Windows launcher self-test failed: $($smoke.ExitCode)" }
Write-Host "PASS: Native Windows launcher: $launcher"
Copy-Item (Join-Path $root "docs\THIRD_PARTY_RUNTIME_NOTICES.md") $image
Copy-Item (Join-Path $root "docs\THIRD_PARTY_NSIS_NOTICE.txt") $image
if ($ImageOnly) { return }

if ($NsIsPath -ne '') {
    if (-not (Test-Path $NsIsPath -PathType Leaf)) { throw "makensis.exe not found at $NsIsPath" }
    $makensis = (Resolve-Path $NsIsPath).Path
} else {
    $command = Get-Command 'makensis.exe' -ErrorAction SilentlyContinue
    if ($null -eq $command) {
        $candidates = @()
        if (${env:ProgramFiles(x86)}) { $candidates += (Join-Path ${env:ProgramFiles(x86)} 'NSIS\makensis.exe') }
        if ($env:ProgramFiles) { $candidates += (Join-Path $env:ProgramFiles 'NSIS\makensis.exe') }
        $found = @($candidates | Where-Object { Test-Path $_ } | Select-Object -First 1)
        if ($found.Count -gt 0) { $makensis = $found[0] }
        else { throw 'Install NSIS 3 (makensis.exe), or pass -NsIsPath. The native app image was built, but the installer was NOT produced.' }
    } else { $makensis = $command.Source }
}
$script = Join-Path $root 'desktop\installer\windows\NovaCalcInstaller.nsi'
& $makensis "/DAPP_IMAGE=$image" "/DOUTPUT_DIR=$dist" "/DAPP_VERSION=$version" "/DAPP_ARCH=x64" $script
if ($LASTEXITCODE -ne 0) { throw 'NSIS installer compilation failed.' }
$setup = Join-Path $dist "ArcMathStudio_v${version}_Windows_Setup.exe"
if (-not (Test-Path $setup)) { throw "Installer build reported success but output missing: $setup" }
Write-Host "PASS: Built Windows installer: $setup"
Write-Host 'NEXT: Run the installer on real Windows and verify both Current user and All users install/uninstall paths.'
