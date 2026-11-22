# v4.21.19 Windows Python UTF-8 verification hotfix

## Symptom

Windows Python 3.14 may raise `UnicodeDecodeError: 'charmap' codec can't decode byte 0x90` while `check_v4219_physical_fidelity.py` reads UTF-8 Java source. All preceding mathematical/UI checks can pass, but the PowerShell source gate stops before Gradle `assembleDebug`.

## Fix

- `scripts/check_v4219_physical_fidelity.py`: uses `encoding='utf-8'` for text inputs.
- `scripts/test_v42119_focus.ps1` and `scripts/build_windows.ps1`: set `PYTHONUTF8=1` for the current process and children, so other inherited Python checks use UTF-8 on Windows.
- Rebuilt source and manifest digests. No `app/`, Java engine, physical keymap or Android build settings were modified.

## Run on Windows (PowerShell)

```powershell
Set-Location "$env:USERPROFILE\Downloads"
$zip = 'ArcMath_Studio_Android_v4_21_19_Windows_UTF8_Hotfix_Source.zip'
$folder = 'ArcMath42119_UTF8_Test'
if (Test-Path ".\$folder") { throw 'Choose a new test folder' }
Expand-Archive -LiteralPath ".\$zip" -DestinationPath ".\$folder"
Set-Location ".\$folder\ArcMath_Studio_Android_v4_21_19_Persistent_Constraints_CAS_Adaptive3D_Linked_Statistics_Source_PREDEVICE"
$env:ANDROID_HOME="$env:LOCALAPPDATA\Android\Sdk"
$env:ANDROID_SDK_ROOT=$env:ANDROID_HOME
if (-not (Test-Path "$env:ANDROID_HOME\platforms\android-36\android.jar")) { throw 'Install SDK Platform 36' }
powershell -NoProfile -ExecutionPolicy Bypass -File .\scripts\build_windows.ps1 -IncludeInherited
if ($LASTEXITCODE -ne 0) { throw 'Build failed' }
Get-Item .\app\build\outputs\apk\debug\app-debug.apk
```

Native Android build/device acceptance must still be performed on Windows. This is a source-compatibility hotfix, not a new functionality release.
