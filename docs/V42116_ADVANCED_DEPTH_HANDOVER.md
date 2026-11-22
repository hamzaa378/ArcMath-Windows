# ArcMath Studio Android 4.21.16 — Advanced depth integration handover

## Status / provenance

- Derived directly from the user-provided **v4.21.15 source release candidate**; **not** from any previously unverified v4.21.16 work.
- Source candidate only. Native Gradle APK compilation, emulator and physical-device acceptance have **not** been performed in this environment. The user previously reported a working v4.21.9 APK; preserve their last locally verified APK as rollback.
- Android app ID remains `app.arcmath.studio`; `minSdk 26`, `compileSdk 36`, `targetSdk 36`, Gradle/AGP settings unchanged, `versionName 4.21.16` / `versionCode 421160`.
- Every new capability is restricted to Advanced (Enhanced) mode. Scientific Classic, Scientific Menu, Business Review, Business Compact are not extended. All six protected physical-mode code hashes are checked against `docs/V4219_PHYSICAL_MODE_HASHES.sha256`.

## New implementation and entry points

1. **3D interactive probe:** `AdvancedSurface3D.probe(x,y)` evaluates the actual AST at a coordinate; finite-difference `∂z/∂x`, `∂z/∂y`, gradient magnitude and a tangent-plane report are shown. `AdvancedSurfaceCanvas` distinguishes taps from rotation drags, selects the closest visible grid sample, and highlights it; Android viewer also provides an exact `(x,y)` probe, report copy and visual result. Undefined or out-of-window probes are rejected.
2. **Portable 3D projects:** new `AdvancedSurfaceProject` (`AS3D1` checksum-validated, bounded Base64 project) round-trips expression, X/Y window, grid size, angle unit, source variable snapshot, camera yaw/pitch/zoom, altitude coloring, probe row/column. The 3D viewer supports **three on-device project slots** and reload from the Advanced Workspace. A loaded project is parsed into a new surface before showing it; malformed/checksum-failed projects never replace active work. The 3D project slots are stored separately from legacy AWS1 unified snapshots to avoid changing their format.
3. **Richer CAS root solving:** `AdvancedPolynomialRoots` isolates real roots of univariate polynomials of degree 1–12 using **exact polynomial GCD/square-free reduction** followed by bounded derivative critical-point isolation and bisection. It handles repeated/tangential roots and sorts distinct real approximations. CAS exposes **Find ALL real polynomial roots**. This is numeric real-root solving, **not** arbitrary symbolic/complex root solving or general CAS.
4. **Dynamic geometric constraints:** new `ONC` point at a fixed angular position on a circle whose radius follows a moving point; `PAR` and `PERP` vector constructions follow a reference segment and an independent origin point. Invalid parent movements fail atomically. `AGG4` save/load retains legacy AGG1–AGG3 support.
5. **Synchronized graph ↔ worksheet:** `AdvancedGraphTableBridge` validates graph formula changes and resamples the linked notebook; invalid operations restore the previous formula and do not corrupt worksheet data. Trace can use a numeric worksheet cell. Accessible through Advanced Workspace **Graph ↔ Worksheet** and a shortcut inside the Advanced interactive worksheet. Existing `graphf`, `graphd`, `graphi` live cell references still recalculate from graph changes. Sheet edits have existing undo/redo.

## Changed/added files

- `app/src/main/java/com/novacalc/app/math/AdvancedSurface3D.java` — original AST probing and partial derivatives.
- `app/src/main/java/com/novacalc/app/math/AdvancedSurfaceProject.java` — NEW persistent project container.
- `app/src/main/java/com/novacalc/app/math/AdvancedPolynomialRoots.java` — NEW square-free numerical root isolation.
- `app/src/main/java/com/novacalc/app/math/AdvancedPolynomialCas.java` — new `REAL_ROOTS` dispatch.
- `app/src/main/java/com/novacalc/app/math/AdvancedGeometryScene.java` — constraint rules and AGG4 support.
- `app/src/main/java/com/novacalc/app/math/AdvancedGraphTableBridge.java` — NEW synchronized operations.
- `app/src/main/java/com/novacalc/app/ui/AdvancedSurfaceCanvas.java` — pointer probe, highlighting, camera restore.
- `app/src/main/java/com/novacalc/app/MainActivity.java` — native Advanced-only entry points and controls.
- `app/build.gradle` — release version update.
- `engine-tests/V42116AdvancedIntegrationTest.java`, `engine-tests/V42116SurfaceUiTest.java` — NEW direct regression tests.
- `scripts/test_v42116_focus.ps1`, `.sh`, `verify_v42116_manifest.py`; updated README, manifest and docs.

## Tests and verification limitations

New focused source tests: **1,053 mathematical/integration assertions** and **13 Advanced UI/source assertions** pass. Full Android production Java source compiles against local Android API signature stubs; this does NOT constitute an APK build. The inherited v4.21.11–14 selected source test suites passed in the same code tree; v4.21.15 focused suite passed separately, but the single chained inherited command exceeded the runtime limit. Physical-mode hash audit passed. Check the separate verification note in `docs/V42116_TEST_EVIDENCE.md`.

### Windows fresh PowerShell session

```powershell
Set-Location "$env:USERPROFILE\Downloads"
$zip='ArcMath_Studio_Android_v4_21_16_Advanced_3D_CAS_Geometry_Sync_Source_PREDEVICE.zip'
$dest='ArcMath42116_Test'
if(Test-Path $dest){throw 'Use a new test directory'}
New-Item -ItemType Directory $dest | Out-Null
Expand-Archive -LiteralPath ".\$zip" -DestinationPath ".\$dest"
Set-Location ".\$dest\ArcMath_Studio_Android_v4_21_16_Advanced_3D_CAS_Geometry_Sync_Source_PREDEVICE"
$env:ANDROID_HOME="$env:LOCALAPPDATA\Android\Sdk"
$env:ANDROID_SDK_ROOT=$env:ANDROID_HOME
if(-not (Test-Path "$env:ANDROID_HOME\platforms\android-36\android.jar")){throw 'Install SDK Platform 36'}
powershell -NoProfile -ExecutionPolicy Bypass -File .\scripts\test_v42116_focus.ps1
if($LASTEXITCODE -ne 0){throw 'Focused regressions failed'}
powershell -NoProfile -ExecutionPolicy Bypass -File .\scripts\run_gradle.ps1 assembleDebug
if($LASTEXITCODE -ne 0){throw 'Native Gradle build failed'}
Get-Item .\app\build\outputs\apk\debug\app-debug.apk
```

For historical suites run `test_v42116_focus.ps1 -IncludeInherited`, which is deliberately optional because the chained suite can take significantly longer.

## Device acceptance: required before calling release verified

- Phone portrait and landscape: 3D tap selection, drag rotation without accidental probe, exact point entry, zoom camera, color toggle, save to three slots, restore all slot states, corrupted input rejection, keyboard/dialog return path.
- CAS: repeated roots, no-real-root, high-degree polynomials, bounds and invalid-expression messages.
- Geometry: constrained points follow parents, cannot be manually dragged, invalid movement rollback, AGG1–AGG4 load/save, touch labels not clipped.
- Graph ↔ sheet: editing f(x) updates live B-column, trace from A2, invalid replacement rolls back, undo and workbook save/reopen.
- Four physical modes: start/switch/restart, keypad artwork, all original operations still work, no Advanced-only tools appear.
- Run native Gradle `assembleDebug`, install APK and exercise the UI. No release-signed APK, Play Store submission or legal clearance is claimed.

## Known limitations and next work

- CAS numeric roots only; polynomial degree 12 bound and coefficient guard; may struggle with extremely ill-conditioned clustered roots. A general-purpose CAS, symbolic equation algebra, assumptions and complex root isolation remain unfinished.
- 3D is a wireframe sampler, not implicit surface/solid/CAS. Probe is nearest sampled point on tap or exact `(x,y)` form; it does not raycast continuous surface intersections. Three save slots are Android-local SharedPreferences, not cloud sync; archived AWS1 workspace format remains unchanged.
- Geometry follows predefined dependent constructions, not a general nonlinear constraint solver.
- Graph-to-sheet sync regenerates the entire 64×12 Advanced workbook when explicitly requested; advise users to save a workspace before replacing other worksheet content. It is not a collaborative spreadsheet.
- Native validation and Android 8.0 device verification remain outstanding.
