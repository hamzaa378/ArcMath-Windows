# ArcMath Studio Android v4.21.27 — Original model identities and ES setup restoration

**Release type:** complete cumulative Android source candidate, native APK and on-device testing pending. Built from v4.21.26. Minimum Android 8.0 (API 26); compile/target SDK 36. Java 17.

## Public names
- **ArcMath Studio** is the sole public-facing application name. The installed application ID remains `app.arcmath.studio`; the historical Java namespace `com.novacalc.app` and stable profile keys (`ES`, `CW`, `ENHANCED`, `DJ-120D`, `MJ-12D`) remain for backwards compatibility.
- Hardware-reference mode labels are now `fx-991ES`, `fx-991CW`, `DJ-120D`, `MJ-12D`; the fifth mode is `ArcMath Advanced`. These model names identify intended compatibility, not affiliation or endorsement. Do not use manufacturer logos.
- The original model referred to as “fx-991CQ” in the conversation is **fx-991CW**. This targets original fx-991ES non-PLUS, fx-991CW non-CW+, DJ-120D non-Plus, and MJ-12D non-Da.

## Fixes that were actually implemented
1. Replaced generic chooser labels and display headers, restored original model labels in the commercial options, display and key guide, and standardized help assets and app-only diagnostic labels under ArcMath Studio.
2. Restored the original fx-991ES **SHIFT MODE second SETUP page**: from the eighth first-page item press DOWN, and use 1/2 fraction result, 3 CMPLX a+bi or r∠θ, 4 STAT frequency, 5 decimal point, 6 contrast. The physical ES page contains no Advanced-only maths. Original first-page settings remain unchanged; BACK can navigate menu history.
3. Fixed ES CMPLX result formatting: setting polar result now actually displays a magnitude and angle; rectangular conversion remains possible.
4. Fixed a no-op general accessibility submenu action, “Visible TABLE rows”, outside the original physical calculation menus.
5. Left physical-engine and original keymapping files byte-for-byte unchanged; commercial UI changes are audited as pure display-text substitutions on top of the previously approved app-level haptics/sound settings.
6. Added `engine-tests/V42127OriginalModelSetupUiTest.java` covering navigation, displayed model IDs, original submenus, output settings and regression of compatible profile IDs.

## Why this is NOT 100% physical parity
- The fx-991CW manufacturer-specific QR handoff is not implemented. We did not add a fake proprietary QR protocol.
- Complete original model firmware behavior, every MathIO edit/error transition, all output-format edge cases, exact menu geometry and all commercial review timing are not fully proven by public materials or Android stubs.
- Online manuals and community forums are evidence for expected behavior, not a substitute for original-device verification.
- The four physical modes remain restricted to original hardware-supported calculator functions. All extra graphing, CAS, programmable maths and practical calculators stay in ArcMath Advanced.
- Google Play publication still requires review of model-name/trademark presentation, independent artwork and disclosure of no manufacturer affiliation.

## Windows verification (fresh PowerShell, ZIP already in Downloads)

```powershell
Set-Location "$env:USERPROFILE\Downloads"
$release = "ArcMath_Studio_Android_v4_21_27_Model_Identity_ES_Setup_Source_PREDEVICE"
if (Test-Path ".\ArcMath42127_Check") { throw "Use a fresh validation folder." }
Expand-Archive -LiteralPath ".\$release.zip" -DestinationPath ".\ArcMath42127_Check"
Set-Location ".\ArcMath42127_Check\$release"
$env:ANDROID_HOME="$env:LOCALAPPDATA\Android\Sdk"
$env:ANDROID_SDK_ROOT=$env:ANDROID_HOME
$env:PYTHONUTF8="1"
if (-not (Test-Path "$env:ANDROID_HOME\platforms\android-36\android.jar")) { throw "SDK API 36 missing" }
powershell -NoProfile -ExecutionPolicy Bypass -File .\scripts\build_windows.ps1 -IncludeInherited
if ($LASTEXITCODE -ne 0) { throw "Regression or native APK build failed" }
Get-Item .\app\build\outputs\apk\debug\app-debug.apk
```

Linux/JDK 17 + Python 3: `bash scripts/test_v42127_focus.sh --inherited`.

See `docs/V42127_MODEL_PARITY_HANDOVER.md` and `docs/V42127_FOUR_MODE_ACCEPTANCE.csv` for implementation scope, evidence and remaining acceptance work.
