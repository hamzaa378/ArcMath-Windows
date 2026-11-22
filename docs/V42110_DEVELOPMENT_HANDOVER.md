# ArcMath Studio Android v4.21.10 — source handover and acceptance

**Checkpoint:** v4.21.10 source release candidate, developed from v4.21.9. The user confirmed that their v4.21.9 APK builds and runs on Windows/Android. This package has **not** undergone native Android Gradle compilation or on-device UI acceptance in this environment.

## Non-negotiable model separation

- `Scientific Classic` (physical fx-991ES), `Scientific Menu` (physical fx-991CW), `Business Review` (physical DJ-120D), and `Business Compact` (physical MJ-12D) retain only hardware-native controls/functions. No invented keys, graphs, everyday utilities or Advanced tools are added to them.
- `Advanced Studio` is the sole home of the new Analysis Lab, graph presets, graph overview, and the preexisting expanded features.
- No change to original six physical keypad/engine source files recorded in `docs/V4219_PHYSICAL_MODE_HASHES.sha256`; same strict hash verifier retained. An unchanged file is NOT proof of real-device pixel-fidelity.

## Scope and implementation

1. `app/src/main/java/com/novacalc/app/math/AdvancedAnalysisLab.java`: pure Java, no new parser, uses `EnhancedGraphWorkspace.value()` with the established AST and current graph angle unit. A bounded numerical table for a selected ordinary y=f(x) function. Outputs x, f(x), estimated derivative, running signed definite integral. Computes composite-Simpson area with guard checks for detected poles/nonfinite results, invalid domains and overflow; a slope at a cusp is marked undefined. `Report` is immutable with readable and CSV exports. Width 1e-8..1e8, 2–81 rows; invalid requests never modify the workspace. Numerical analysis is approximate; it cannot mathematically prove continuity or singularity absence.
2. `app/src/main/java/com/novacalc/app/MainActivity.java`: Analysis Lab reachable from **Advanced → Graph → Analyze → Graph table / Analysis Lab → Analysis Lab**. Select an existing y=f(x) curve, enter start/end/rows in **one native Android sheet**, calculate, read or copy CSV. Modal stays open after calculation/copy; cancel does not alter the graph. Existing Graph Value Table remains available. Graph → Files → Plot inventory shows formulas/curve families, inequalities and datasets without editing. Graph → View → Quick windows / all tools → Quick presets supplies standard, positive, small, angle-aware trigonometric, near-trace and reset views. Historical graph toolbar menu positions remain stable.
3. `app/build.gradle`: `versionCode 421100`, `versionName 4.21.10`. Android 8 minSdk26, compile/target API36 unchanged. Java 17 unchanged. Provisional `app.arcmath.studio` identity unchanged. Keep architecture and Android source API compatible with v4.21.9.
4. `scripts/build_windows.ps1`: updated version banner and new checks in the historical full build gate; `scripts/test_v42110_focus.ps1` / `.sh` provide targeted inherited + new tests.
5. `engine-tests/V42110AdvancedAnalysisLabTest.java` and `engine-tests/V42110AdvancedLabUiTest.java`: regression for numerical accuracy, CSV, malformed/domain-boundary inputs, menu dispatch, persisted graph immutability and physical-mode guard paths.

## Verification (source only)

- 226 new numerical/correctness/isolation assertions passed.
- 19 new production Android-stub UI/menu/isolation assertions passed.
- Inherited v4.21.9 focused source suite passed, including the v4.21.8 Advanced-only practical guard, v4.21.7 21 UI assertions, v4.21.6 25 UI assertions, and v4.21.9 graph recipes/recovery.
- Java Android-stub source compilation passed (not equivalent to a Gradle native Android build).
- All six historical physical-mode component hashes match the corrected v4.21.8.1 baseline.
- Native Android Gradle `assembleDebug` for this new source: **NOT RUN** in this environment (Android SDK API36 unavailable here).
- v4.21.10 phone touchscreen, keyboard, rotation, clipboard and CSV paste into spreadsheet: **NOT VERIFIED**.
- The very large *full historical* engine/UI suite was not run to completion for v4.21.10; focused inherited tests are distinct.

## Windows reproduction (fresh PowerShell)

Place the extracted project folder inside Downloads and start a NEW PowerShell window:

```powershell
Set-Location "$env:USERPROFILE\Downloads\ArcMath_Studio_Android_v4_21_10_Advanced_Analysis_Lab_Source_PREDEVICE"
$env:ANDROID_HOME = "$env:LOCALAPPDATA\Android\Sdk"
$env:ANDROID_SDK_ROOT = $env:ANDROID_HOME
Test-Path "$env:ANDROID_HOME\platforms\android-36\android.jar"
powershell -NoProfile -ExecutionPolicy Bypass -File ".\scripts\test_v42110_focus.ps1"
powershell -NoProfile -ExecutionPolicy Bypass -File ".\scripts\run_gradle.ps1" assembleDebug
Get-Item ".\app\build\outputs\apk\debug\app-debug.apk" | Select-Object FullName,Length,LastWriteTime
```

JDK17, Android SDK Platform36, compatible Android Gradle Plugin/Gradle and network access for initial dependency resolution required. If `Test-Path` returns False, use Android Studio SDK Manager to install Android API36 before building. The script `scripts/build_windows.ps1` runs the expensive historical suite + release-specific checks before Gradle; do not call a timeout a pass.

## Phone acceptance: blockers before promoting to installed baseline

1. Launch all FIVE profiles. Inspect their first screens and restart behavior; no new utility actions appear on physical keypads.
2. In Advanced, open a graph (`y=x^2`), Analyze → Graph table / Analysis Lab → Analysis Lab. On Android, use 0, 2, 21 rows; verify `f(1)=1`, `f'(1)≈2`, final signed integral `≈2.666667`. Copy CSV, paste into a spreadsheet and inspect all columns/row counts.
3. Change rows from 2 to 81, then test invalid row count 0, reversed range, empty inputs and a domain error such as `sqrt(x)` spanning negative x. UI should explain the error and preserve the earlier graph.
4. Test `sin(x)` from 0 to π (RAD angle) with 31 rows: signed area ≈2. Change angle unit in saved workspace and verify view presets use ±720 DEG or ±800 GRAD rather than ±4π RAD.
5. View → Quick windows / all tools → Quick presets: verify standard, near-trace and reset; close and reopen app to confirm saved graph window. Files → Plot inventory should show all plotted curve types.
6. Verify orientation changes, small screens, long expressions, copy clipboard, Android back navigation, switch to ES/CW/DJ/MJ and back, and graph recovery. Compare physical-mode key artwork with appropriate original hardware; source hashes do not establish pixel accuracy.
7. Record APK build output and run the `scripts/build_windows.ps1` full historical suite to completion. Do not publish or rename a physical hardware mode until external brand/trademark checks are complete.

## Known limitations and next steps

- Adaptive contour refinement and complete interactive geometry/linked graph–table selection are still outstanding. Existing implicit contour engine remains unchanged.
- Numerical slopes/integrals do not guarantee continuity, differentiability, or exact answers; extremely narrow singularities may escape sampling. A detected gap causes rejection rather than a fabricated result.
- Analysis Lab is available for ordinary y=f(x) functions. Parametric/polar tools already have their separate geometry analysis; piecewise, region/contour and sequence plots are not entered as ordinary function Lab curves.
- Currently CSV is copied to Android clipboard, not directly written as a file. Clipboard and keyboard experience need real-device acceptance.
- Windows and Linux desktop ports are separate and not updated in this Android source release.
- Preserve the last user-verified v4.21.9 APK/source as rollback. Never claim `v4.21.10` accepted until native build, device, and full historical tests are independently confirmed.
