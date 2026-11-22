# ArcMath Studio Android v4.21.15 — Advanced Depth and Reliability Handover

## Release classification and rollback

This is a COMPLETE SOURCE TREE candidate based on v4.21.14, not a native Android-verified APK. The previously user-reported working native APK remains v4.21.9; preserve that installation and source for rollback until a v4.21.15 native build and on-device acceptance are confirmed. The source implements Android API 36 targeting and Android 8.0 API 26 minimum. It is intended for independent Advanced-only mathematical features, not hardware emulation.

## Major implementations and end-to-end entry points

### 1. Rational polynomial factorization in Advanced CAS
- `AdvancedPolynomialCas.java`: new `FACTOR_RATIONAL` case and exact `factorRational(Poly)` operation. Normalize coefficients using integer LCM/GCD, enumerate rational root theorem candidates and divide exactly through monic linear factors, preserving repeated roots and rational roots. Handles zero, constant, no-rational-root and multiple roots.
- Bounded candidate counts and primitive endpoint coefficient values; over-limit cases fail explicitly instead of being reported as irreducible. Results are exact rational factors only; NOT a full CAS, general polynomial factorization over algebraic extensions, transcendental integration or unrestricted symbolic solving.
- UI: Advanced Workspace → Symbolic CAS → Factor rational roots (exact). No changes to the four physical calculators.

### 2. Dependent geometry circle intersections
- `AdvancedGeometryScene.java`: constructed line-circle and circle-circle intersections, each with selectable branch ±1. Updates whenever source points move. Tangencies allowed; disjoint, concentric, degenerate and invalid branch inputs rejected. Invalid source movement is rolled back transactionally.
- `AGG3` scene format is emitted only when one of the new construction rules is used; preexisting scenes still save in `AGG2` and older AGG1/AGG2 files continue loading. New rule source data are validated and computed when loading.
- UI: Advanced Workspace → Geometry Canvas → Constructions → dependent circle-line/circle-circle intersection. Both are linked to live points and can be used in worksheet `geox()`/`geoy()` reference formulas.

### 3. More trustworthy 3D surface rendering
- `AdvancedSurface3D.java`: samples now validate midpoint continuity of each prospective mesh edge, avoiding direct connections across many unrepresented poles and domain holes. Unsafe edges remain unrendered. This is a bounded numerical heuristic, NOT a formal proof of continuity for arbitrary oscillatory surfaces.
- `AdvancedSurfaceCanvas.java`: height-dependent altitude palette toggle and camera reset. Original wireframe remains the default and rotation/tilt/zoom controls stay.
- UI: Advanced Workspace → 3D Surface → Height colors / Reset camera.
- Computational cost: up to 65×65 finite samples and approximately 8,320 additional midpoint checks at maximum resolution. The rendering thread still uses Canvas; benchmark on low-end Android before shipping.

### 4. 3D cross-sections linked to the notebook
- `AdvancedSurface3D.Section`: resamples the ORIGINAL compiled AST (not an approximation of the mesh) for x-varying at fixed y or y-varying at fixed x. Can export `axis,z` CSV, plus XY-formatted CSV for notebook import.
- UI: 3D Surface → Cross-section → table / graph. One native form asks for varying axis, fixed coordinate, 2–63 samples, and explicit YES/NO for replacing Advanced worksheet data. YES imports coordinate and surface-height columns into A/B via existing transactional `AdvancedLinkedWorkbook.importXYcsv`, with worksheet undo. NO displays/copies the section CSV without replacing anything.
- Partial-domain rows are omitted; fewer than two real rows are rejected. Current behavior publishes notebook XY data only; creating the scatter plot remains a separate notebook action.

## Protected physical calculators

Scientific Classic (original fx-991ES), Scientific Menu (original fx-991CW), Business Review (original DJ-120D), and Business Compact (original MJ-12D) retain their distinct key maps and mathematical engines. **Do not add non-original features to these four modes.** All six tracked historical physical-mode source files still match `docs/V4219_PHYSICAL_MODE_HASHES.sha256` from the corrected v4.21.8.1 baseline. This is source integrity evidence, not a complete real-hardware parity certificate.

## Source files changed/new

Changed: `AdvancedPolynomialCas.java`, `AdvancedGeometryScene.java`, `AdvancedSurface3D.java`, `AdvancedSurfaceCanvas.java`, `MainActivity.java`, `app/build.gradle`, `scripts/build_windows.ps1`, `README.md`.

New: `engine-tests/V42115ExactCasGeometryTest.java`, `engine-tests/V42115SurfaceIntegrityTest.java`, `engine-tests/V42115AdvancedUiIsolationTest.java`, `scripts/test_v42115_focus.sh`, `scripts/test_v42115_focus.ps1`, `scripts/verify_v42115_manifest.py`, this handover, `docs/V42115_FEATURE_COVERAGE.csv`, and regenerated release manifests.

## Verification performed in source container (2026-11-17)

- New: **906** exact algebra/geometry assertions, **44** 3D-sampling/color/cross-section/notebook assertions, **8** UI source/isolation assertions = **958** new assertions, PASS.
- Inherited selected **v4.21.11, v4.21.12, v4.21.13 and v4.21.14** focused suites completed successfully using `bash scripts/test_v42114_focus.sh --with-inherited`. This includes algebra, dynamic geometry, linked workbook, graph analysis, script execution, and existing Canvas/UI stub behavior.
- Enhanced crash-safety script passed, including **10,960 deterministic randomized key actions**, Canvas-path and Base-N checks. A deliberate injected renderer exception appears in that test's log before its PASS message; this is expected test instrumentation.
- Android Java compilation against minimal Android API signature stubs completed, PASS.
- Six protected physical calculator source-file hashes matched, PASS.
- The v4.21.15 source manifest and outer ZIP are verified separately before delivery.

**NOT VERIFIED:** Native Gradle assembleDebug or assembleRelease for v4.21.15, real Android 8–16 device acceptance, low-end device performance, complete historical full-suite acceptance beyond selected inherited tests, comprehensive Casio hardware artwork/button correctness, Google Play release eligibility, complete symbolic algebra/geometry/3D graphing implementation. Keep the ZIP labeled PREDEVICE until the Windows native APK and real-device checks pass.

## Reproduction: Windows PowerShell (fresh terminal)

After placing `ArcMath_Studio_Android_v4_21_15_Advanced_Depth_Reliability_Source_PREDEVICE.zip` in Downloads:

```powershell
Set-Location "$env:USERPROFILE\Downloads"
$name = 'ArcMath_Studio_Android_v4_21_15_Advanced_Depth_Reliability_Source_PREDEVICE'
$dest = 'ArcMath42115_Test'
if (Test-Path ".\$dest") { throw 'Use a new validation folder; do not overwrite a prior test build.' }
New-Item -ItemType Directory -Path $dest | Out-Null
Expand-Archive -LiteralPath ".\$name.zip" -DestinationPath ".\$dest"
Set-Location ".\$dest\$name"
$env:ANDROID_HOME = "$env:LOCALAPPDATA\Android\Sdk"
$env:ANDROID_SDK_ROOT = $env:ANDROID_HOME
if (-not (Test-Path "$env:ANDROID_HOME\platforms\android-36\android.jar")) {throw 'Install Android SDK Platform 36 first.'}
python .\scripts\verify_v42115_manifest.py
powershell -NoProfile -ExecutionPolicy Bypass -File .\scripts\test_v42115_focus.ps1 -IncludeInherited
if ($LASTEXITCODE -ne 0) {throw 'Source regression gate failed'}
powershell -NoProfile -ExecutionPolicy Bypass -File .\scripts\run_gradle.ps1 assembleDebug
if ($LASTEXITCODE -ne 0) {throw 'Native Gradle build failed'}
Get-Item .\app\build\outputs\apk\debug\app-debug.apk
```

For the **full historical** Python/Java regression pipeline (may take much longer), use `powershell -NoProfile -ExecutionPolicy Bypass -File .\scripts\build_windows.ps1`; its source test gate includes v4.21.15. Do not confuse test-stub compilation with a native Android build.

## Device acceptance / release gates

1. Launch Advanced in portrait and landscape; confirm no cross-mode CW menus, no nested input popup for new form fields, no disappearance of other calculator state.
2. CAS: factor `(x-1)^2`, `x^2-0.25`, `x^2+1` and a bounded input error; compare exact factors by expansion.
3. Geometry: make an intersection, drag a parent, then drag it into a disjoint state. Confirm rollback and correct undo/save/load across app restart; check tangency.
4. 3D: test `x+y`, `1/x`, `sqrt(x)`, `sin(x)*cos(y)` at low and high resolution; inspect domain gaps, animation smoothness, color toggle and camera reset.
5. 3D section: sample x at y=1 from `z=x+y` and send 31 points into worksheet; confirm 31 rows, CSV, undo and graph scatter publication. Check invalid fixed coordinate rejection.
6. Confirm no new shortcuts/buttons/functions in Scientific Classic, Scientific Menu, Business Review or Business Compact. Compare keypad artwork against actual specific model hardware, not alternate variants.
7. Confirm Android 8 minimum behavior on actual device or emulator; API 36 build, target compliance, store naming/trademark/artwork review, permission/privacy and app-signing checks.

## Next work, in priority order

- Interactive 3D probing, more stable adaptive sampling, axis labels and persisted 3D scene in unified workspace archive.
- CAS: polynomial real-root isolation, better symbolic assumptions and exact factorization beyond small endpoint-coefficient bounds; later more general symbolic math.
- Geometry: circle-to-point radius dependencies, tangent constructions, constraints and dragging stability.
- Linked views: cross-section selection highlights in 3D and 2D, project-wide undo/redo, more worksheet functions, undoable scatter plot publication and faster numerical tables.
- Reliability: full historical suite execution, native/device acceptance, low-end performance and official hardware art audit for the four protected modes.
