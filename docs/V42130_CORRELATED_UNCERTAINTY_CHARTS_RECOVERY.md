# ArcMath Studio Android 4.21.30 — Correlated uncertainty, native plots and recovery vault

## Starting point and protected boundary

The 4.21.30 source is directly extended from the 4.21.29 source. The user reports that 4.21.29 completed its Windows Android debug APK build. This does not establish 4.21.30 APK or device acceptance. No fx-991ES, fx-991CW, DJ-120D or MJ-12D physical-engine code, model keymap or physical UI implementation is intentionally modified. Cross-version protected-file fidelity remains gated by `scripts/check_v42128_fidelity.py`.

## 1. Correlated two-input uncertainty

Open **ArcMath Advanced → Integrated Workspace → Correlated X/Y Uncertainty** or **Labs & Tools → Correlated inputs**. Enter a deterministic two-variable expression `z=f(x,y)` such as `x+2*y`, nominal `(x, y)`, positive standard deviations `(σx, σy)`, input correlation `ρ` in `[-0.99, 0.99]`, and an even sample count 200–4000. The engine uses the same MathIO evaluation AST already used by Advanced 3D surfaces; it is read-only and evaluates in a copy of calculator variables, overriding x/y only in that copy. The chosen angle setting is honored.

With two independent standard normal draws `u` and `v`, the model is `X=x0+σx*u` and `Y=y0+σy*(ρ*u+sqrt(1-ρ²)*v)`. Symmetric antithetic draws are seeded with 42130 to obtain reproducible finite samples. This assumes the user-specified inputs jointly follow a bivariate Normal distribution. The display provides central value, numerical partial derivatives, covariance-aware first-order standard deviation, Monte Carlo output mean/standard deviation/median/2.5% and 97.5% quantiles, and the observed sampled input correlation. CSV contains raw sample, x, y, and output z. A malformed expression, correlation magnitude above 0.99, a non-finite or too-large number, unstable sampling, local non-smoothness or common domain gap results in rejection rather than a partial output. Numerical probes are not a mathematical proof of continuity.

**Sanity example**: `z=x+2*y`, x=1, y=2, σx=0.1, σy=0.2, ρ=0.5. Central z=5; first-order σz=sqrt(0.01+0.16+0.04)=sqrt(0.21)≈0.45826. The sample standard deviation will be close to that value. Unlike a fitted regression, this does not estimate a correlation or imply causality.

## 2. Interactive uncertainty distribution

Both the existing one-input sensitivity engine and the new two-input engine now open an Advanced-only **Calculate & Plot** view. The native chart shows a 20-bin histogram, supports touch selection of a bin, and toggles to an empirical CDF using the same immutable sample dataset. Sample CSV and histogram CSV are separate actions. If any input changes since calculation, both exports refuse to use a stale result until recalculation.

The chart does not claim a Normal output distribution. Its CDF uses actual simulated samples, and its empirical quantiles are not confidence intervals for fitted parameters or a claim that the input model is correct. For constant outputs, it creates a readable padded display range. This functionality does not overwrite graph, table, geometry, variables or physical-mode storage.

## 3. Crash-resilient import recovery slot

The existing two-stage review and validated workspace transaction are unchanged. Now, **after all incoming workspace sections validate and before replacing any live object**, the importer creates a complete snapshot of the current Advanced workspace and synchronously persists it to the `advancedPreImportBackupV42130` app preferences key. A failed synchronous save aborts import. The latest successful import therefore leaves a durable local *pre-import backup* independent of the 12 manual workspace-history checkpoints and the in-memory Undo Import. Successful subsequent imports replace this one-slot backup. This is **not** an always-on autosave for every edit and is **not** backed up across app uninstall/data clear.

From **Integrated Workspace → Recovery Vault & Fingerprints** or **Labs & Tools → Recovery Vault**, the user can inspect current or backup snapshot metadata and SHA-256 fingerprints, copy the backup, review/confirm restoration, or deliberately clear the backup after a second confirmation. A backup restore itself is an import, and therefore replaces the slot with the workspace that was active immediately before the restore. This supports reversible switching between two states but not multiple versioned backup history. Saved history/projects remain independently available.

SHA-256 fingerprints are an exact-byte identifier, **not** a cryptographic signature or proof of an authentic author. Snapshots must still be trusted before importing. The existing archive CRC ensures accidental corruption is rejected but is not authentication.

## 4. Regression tests and build gates

Run `scripts/test_v42130_focus.ps1 -IncludeInherited` on Windows, or `bash scripts/test_v42130_focus.sh --inherited` on Linux with Java 17+. Suites cover the new two-input mathematical propagation, deterministic CSV, samples, covariance, false-domain input rejection, histogram/CDF, bin bounds, immutable sample data, on-device UI API stub compilation, touch selection, new navigation paths, pre-import vault ordering, historical v4.21.29 safe-import tests, original-model physical checks, inherited advanced math and source file SHA integrity.

### Fresh Windows PowerShell build (safe separate directory)

```powershell
$ErrorActionPreference = 'Stop'
Set-Location "$env:USERPROFILE\Downloads"
$release = 'ArcMath_Studio_Android_v4_21_30_Uncertainty_Visualization_Recovery_Source_PREDEVICE'
$destination = 'ArcMath42130_Validation'
if (Test-Path ".\$destination") { throw 'Validation folder already exists' }
Expand-Archive -LiteralPath ".\$release.zip" -DestinationPath ".\$destination"
Set-Location ".\$destination\$release"
$env:ANDROID_HOME = "$env:LOCALAPPDATA\Android\Sdk"
$env:ANDROID_SDK_ROOT = $env:ANDROID_HOME
$env:PYTHONUTF8 = '1'
if (-not (Test-Path "$env:ANDROID_HOME\platforms\android-36\android.jar")) { throw 'Android SDK Platform 36 is missing' }
powershell.exe -NoProfile -ExecutionPolicy Bypass -File '.\scripts\build_windows.ps1' -IncludeInherited
if ($LASTEXITCODE -ne 0) { throw 'Release build/regression verification failed' }
Get-Item '.\app\build\outputs\apk\debug\app-debug.apk'
```

### Still pending

* Windows SDK native v4.21.30 Gradle build and APK installation are **not verified** in this source-only environment.
* Android real-device workflow acceptance: keyboard fields, new dialog scroll performance, chart touch targets, accessibility/readable text and 4000-sample responsiveness.
* Actual original calculator device/manual visual and mathematical parity remains separate; no physical hardware parity claims follow from source regression alone.
* A pre-import snapshot is the only durable automatic rollback point in this version. Auto-recovery of unrelated in-progress workspace changes is not implemented. Device-app data backup/uninstall safety is not guaranteed.

## Android-first future targets

1. Multi-input uncertainty using covariance matrices (n>2) with positive-definiteness checks.
2. Touch-linked distributions and worksheet rows, optional quantile graph overlays, project-scoped report saves.
3. Better automatic revision journal, dataset provenance and offline restoration before applying additional risky edits.
4. Android native usability acceptance, followed by Windows and Linux Advanced parity (not part of this source release).
