# ArcMath Studio Android v4.21.29 — Sensitivity and Safe Import

## Baseline and release boundary

This source candidate branches from the exact v4.21.28 QR/manual/Advanced archive. On 2026-11-21 the user confirmed the v4.21.28 Windows native debug APK compiled successfully using JDK 17 and Android SDK 36, after the inherited source suite passed. This is **not** evidence of an APK build for v4.21.29.

The original fx-991ES, fx-991CW, DJ-120D and MJ-12D runtime arithmetic, keymaps and presentation are not changed in v4.21.29. The original CW QR Version 3 / 11 routing and the app-vs-manufacturer boundary remain unchanged. Five protected source hashes and the commercial UI patch normalization are checked by `scripts/check_v42128_fidelity.py`.

## A. Advanced-only numerical uncertainty propagation

`AdvancedSensitivityLab.analyze(graph, functionIndex, nominalX, sigmaX, evenSamples)` evaluates a plotted ordinary `y=f(x)` formula using the existing graph AST, which respects the current Advanced angle and variable environment. It does not parse and execute a separate calculator, modify Ans or registers, or alter graph/worksheet/project state.

* A finite input `x` is modeled as `Normal(nominalX, sigmaX^2)` with known user-selected standard deviation. Supported even sample counts: 200–4000. A fixed random seed and symmetric +/- sampled normal variates make reruns byte-for-byte repeatable.
* It reports the central output, left and right finite-difference slopes, a derivative estimate when the local slopes agree, and first-order propagated output sigma `|df/dx|*sigmaX` when defined.
* It reports sampled output mean, standard deviation, median, empirical 2.5% and 97.5% output quantiles, and CSV columns `sample,input_x,output_y`. Quantiles are **not parameter confidence intervals**, not uncertainty in the model coefficients, and not distribution-free guarantees.
* All sampled output values must be finite with bounded magnitude. An additional 129-point sweep across nominal x +/- 4 standard deviations rejects common domain gaps. This is a numerical safety check, not a proof of continuity or completeness.
* Results are observations from a specified measurement uncertainty model; they cannot establish the quality of the physical sensor, a fitted statistical model, or uncertain constants not supplied by the user.

Access through **Advanced → Integrated Workspace → Sensitivity & Uncertainty**, or **Advanced → Labs & Tools → Sensitivity**. Choose an existing graph function, nominal x, positive input sigma and an even sample count. Calculate and copy the CSV without changing the plot.

## B. Two-stage Advanced workspace import

Previously the Import Snapshot option directly replaced the active workspace after validation. v4.21.29 separates **review** and **commit**:

1. If the clipboard contains a complete `AWS1:`/`AWS2:` snapshot, it is read directly, avoiding a potentially huge Base64 string in an EditText widget. Otherwise the user may paste a snapshot manually.
2. It verifies the bounded archive checksum and decodes all graph, geometry, constraints and workbook sections into disposable objects. The preview compares incoming versus current formula counts and geometry points and shows the incoming worksheet revision.
3. **Keep current** cancels without changing the workspace. Only **Replace workspace** calls the original transaction-based importer, which performs its own complete validation again before committing.
4. A successful import retains the existing one-step Undo Import capability. It does not touch any original physical calculator profile.

The checksum protects against accidental corruption; it is not an authentication signature and must not be treated as proof that the file came from a trusted sender.

## C. Validation and evidence

This release contains `V42129SensitivityTest.java` and `V42129SafeImportUiTest.java` together with inherited v4.21.28, v4.21.27, v4.21.26, commercial, physical-key, CW, Advanced, phase portrait, exact-rational and graph regression tests. The source audit compares protected physical source bytes. The manifest file SHA list detects changed or missing release files.

Run on Windows from a fresh PowerShell:

```powershell
$ErrorActionPreference = 'Stop'
Set-Location "$env:USERPROFILE\Downloads"
$archive = 'ArcMath_Studio_Android_v4_21_29_Sensitivity_Safe_Import_Source_PREDEVICE.zip'
$folder = 'ArcMath42129_Validation'
if (Test-Path ".\$folder") { throw 'Validation folder already exists' }
Expand-Archive -LiteralPath ".\$archive" -DestinationPath ".\$folder"
Set-Location ".\$folder\ArcMath_Studio_Android_v4_21_29_Sensitivity_Safe_Import_Source_PREDEVICE"
$env:ANDROID_HOME = "$env:LOCALAPPDATA\Android\Sdk"
$env:ANDROID_SDK_ROOT = $env:ANDROID_HOME
$env:PYTHONUTF8 = '1'
if (-not (Test-Path "$env:ANDROID_HOME\platforms\android-36\android.jar")) { throw 'Install Android SDK Platform 36 first' }
& powershell.exe -NoProfile -ExecutionPolicy Bypass -File '.\scripts\build_windows.ps1' -IncludeInherited
if ($LASTEXITCODE -ne 0) { throw 'Native Android build or regression suite failed' }
Get-Item '.\app\build\outputs\apk\debug\app-debug.apk'
```

On Linux with JDK 17+ available, `bash scripts/test_v42129_focus.sh --inherited` validates Java with `--release 17` and Android UI test stubs. It is not a substitute for an Android SDK/Gradle native build.

## D. Gates still pending

* v4.21.29 native Android APK build and UI/device testing are **NOT VERIFIED** by the Linux stub compilation.
* Screen height, clipboard behavior on current Android versions, keyboard visibility, runtime performance with 4000 simulated samples and actual user navigation require device/emulator verification.
* Original-physical-calculator hardware fidelity acceptance remains deferred at the user's direction. The manufacturer's CW proprietary ClassPad QR encoding is not implemented; ArcMath QR is branded independent standard QR.
* Real-world uncertainty may be non-normal, correlated with other inputs or include function/model error, none of which is covered by this single-input Normal propagation lab.

## Recommended next features

Interactive probability/output distribution histograms linked to the graph and uncertainty samples; multiple correlated input uncertainties and sensitivity rankings for mathematical workspaces; project-level dataset provenance and autosave recovery; physical-mode parity checklist against exact original model manuals; Android accessibility and back navigation tests. Continue Android-first and do not port new Advanced functionality to Windows/Linux until the Android source and UI are accepted.
