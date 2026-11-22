# v4.21.20 Engineering Handover — Advanced CAS / Geometry / Adaptive 3D / Linked Statistics

## Source baseline and status

Built directly on the existing v4.21.19 source tree with its Windows Python 3.14 UTF-8 verification fix. The owner reports **v4.21.19's APK build succeeded**; that report is not evidence of v4.21.20 native compilation or phone usability. Protect the previous working APK and archived release before testing this candidate.

- Environment: Java 17, Gradle 8.11.1, Android Gradle Plugin 8.10.1, minSdk 26, targetSdk/compileSdk 36.
- Package/application ID: `app.arcmath.studio`; existing engine namespace `com.novacalc.app` retained for compatibility.
- Strict hardware fidelity: Scientific Classic, Scientific Menu, Business Review and Business Compact receive **no new non-native functions**. The six historical protected source hashes are checked by `scripts/check_v4219_physical_fidelity.py` against `docs/V4219_PHYSICAL_MODE_HASHES.sha256`. Other shared source files are modified only on Advanced-gated branches.
- Version 4.21.20 is **not** a Play Store readiness or legal brand assessment.

## Actual implemented changes

### Symbolic CAS
- `AdvancedCasExpansion.integrateTwoLinears(numerator, denominator1, denominator2)` integrates a degree-bounded rational polynomial over the product of two nonconstant rational-coefficient linear polynomials.
- Uses exact `AdvancedPolynomialCas.Q`, polynomial long division, partial fractions for distinct factors, and a separate correct repeated-root case.
- Reports logarithmic primitives with absolute values and domain warning, or `1/(ax+b)` terms when factors repeat. Refuses quadratic/other unsupported denominators. This does **not** implement arbitrary symbolic integration or a globally general CAS.
- Android: Advanced → Symbolic / Equations → Rational integral over two linear factors; 3 visible inputs, result copy/reuse through existing result shelf.

### Geometric constraints
- `AdvancedGeometryConstraints`: adds MID target start end; EQUAL segment1start segment1end segment2start segment2end; ONCIRCLE point center radius. Rules can be mixed with FIX, DIST, HORIZ, VERT, COINC, PAR, PERP and ANGLE.
- Existing `AdvancedPersistentConstraints` retains rules using AGCP1, re-solves on point drags and prevents out-of-band mutation/saves.
- Invalid radius, missing geometry references, nonconvergence and impossible constraints fail without altering the previous project. Dependent points remain governed by `AdvancedGeometryScene`.
- These rules use bounded local nonlinear least squares; not a complete generalized constraint engine, symbolic degrees-of-freedom analyzer, or CAD sketch solver.

### Adaptive 3D performance
- `AdvancedAdaptiveSurface.build(surface,tolerance,maxDepth)` accepts depth 0–3 with explicit upper-bound budgets and skips nonfinite/unstable cells.
- `AdvancedSurfaceCanvas.cycleAdaptiveQuality()` cycles Uniform, Fast (depth 0/tolerance 0.060), Balanced (depth 1/0.030), Fine (depth 3/0.012), then Uniform. Existing `toggleAdaptive()` remains supported for legacy UI callers/tests.
- Mesh is generated only on selection and reused during camera rotation, tilt and zoom; detail switching builds replacement mesh before committing state. The existing shaded face view, XYZ probing and saved 3D project slots are retained.
- Test example: `sin(x)*cos(y)` over [-3,3]²: Fast **289** sampled vertices, Balanced **1089**, Fine **1373** (depends on expression/window). **This is sampling workload evidence, not phone FPS or latency measurement**.
- This is explicit z=f(x,y) adaptive detail only. Full implicit-surface adaptivity, crack-free guaranteed meshing, hardware GPU pipeline, off-main-thread rendering and true performance benchmarks remain unfinished.

### Live workbook / regression
- `AdvancedLinkedWorkbook` now recognizes the following range formulas (single vertical column of up to 63 nonblank cells):
  - `=statsum(A2:A9)`, `=statmin(A2:A9)`, `=statmax(A2:A9)`, `=statmedian(A2:A9)`, `=statvar(A2:A9)` (sample variance), `=statstderr(A2:A9)` (standard error of the sample mean).
  - `=covar(A2:A9,B2:B9)` (sample covariance), `=rsquared(A2:A9,B2:B9)` (squared Pearson correlation).
  - `=regpredict(A2:A9,B2:B9,A10)` (ordinary least-squares linear prediction at live cell A10; two or more X/Y observations, variable X).
- Formula evaluation evaluates statistical ranges before ordinary cell substitution, detects cycles and rejects blanks, mismatched ranges and invalid fits. Put/paste operations preserve old cells on failure, and undo/redo still work. NAL1 workbook snapshot format and AWS1/AWS2 workspace snapshots remain unchanged.
- `MainActivity` adds a phone-input dialog accessed from Advanced's interactive spreadsheet and linked-worksheet menu. It inserts a prediction and R² in two verified empty destination cells via atomic paste. Data may include graph-backed cell expressions, so editing the graph updates the fitted statistics. No physical CW Spreadsheet path is modified.
- The model is unweighted simple linear regression and ignores nonlinear model selection; do not treat R² or extrapolated predictions as evidence of causation or uncertainty calibration.

## Changed production files

- `app/src/main/java/com/novacalc/app/math/AdvancedCasExpansion.java`
- `app/src/main/java/com/novacalc/app/math/AdvancedGeometryConstraints.java`
- `app/src/main/java/com/novacalc/app/math/AdvancedAdaptiveSurface.java`
- `app/src/main/java/com/novacalc/app/math/AdvancedLinkedWorkbook.java`
- `app/src/main/java/com/novacalc/app/ui/AdvancedSurfaceCanvas.java`
- `app/src/main/java/com/novacalc/app/MainActivity.java`
- `app/build.gradle` (versionName/versionCode only)

New test and release files: `engine-tests/V42120AdvancedDepthTest.java`, `engine-tests/V42120AdvancedUiTest.java`, `scripts/test_v42120_focus.ps1`, `.sh`, `scripts/verify_v42120_manifest.py`, current manifest and handover. Historical tests/scripts remain separately available.

## Reproducible validation

### Windows PowerShell (from a fresh session)

```powershell
Set-Location "$env:USERPROFILE\Downloads"
$release = 'ArcMath_Studio_Android_v4_21_20_Symbolic_Geometry_3D_LiveData_Source_PREDEVICE'
$destination = 'ArcMath42120_Validation'
if (Test-Path ".\$destination") { throw 'Use a fresh validation directory' }
Expand-Archive -LiteralPath ".\$release.zip" -DestinationPath ".\$destination"
Set-Location ".\$destination\$release"
$env:ANDROID_HOME = "$env:LOCALAPPDATA\Android\Sdk"
$env:ANDROID_SDK_ROOT = $env:ANDROID_HOME
$env:PYTHONUTF8 = '1'
if (-not (Test-Path "$env:ANDROID_HOME\platforms\android-36\android.jar")) { throw 'Install Android SDK Platform 36' }
powershell -NoProfile -ExecutionPolicy Bypass -File '.\scripts\test_v42120_focus.ps1' -IncludeInherited
if ($LASTEXITCODE -ne 0) { throw 'Source regressions failed' }
powershell -NoProfile -ExecutionPolicy Bypass -File '.\scripts\run_gradle.ps1' assembleDebug
if ($LASTEXITCODE -ne 0) { throw 'Native debug APK build failed' }
Get-Item '.\app\build\outputs\apk\debug\app-debug.apk'
```

### Source-only Linux

`bash scripts/test_v42120_focus.sh --inherited`

Java tests compile all math source with `--release 17 -encoding UTF-8` and Android UI source with the project-provided API stubs. The hash verifier checks that every packaged source file matches the current manifest; a v4.21.19 source manifest is deliberately historical and MUST NOT be used to gate v4.21.20.

## Acceptance criteria remaining

1. Build v4.21.20 debug APK successfully with Android SDK 36 and JDK 17 on Windows, install on Android 8+; verify no runtime class/resource exceptions.
2. CAS: compare primitives by differentiating on several nonsingular intervals; test repeated and proportional factors, polynomial quotients, exact rational coefficients and invalid input.
3. Geometry: create/edit MID, EQUAL and ONCIRCLE constraints, drag source points and inspect residuals. Verify save/restart/restore, undo conflict, multi-rule overconstraints, portrait and landscape.
4. 3D: compare Uniform/Fast/Balanced/Fine rendering on physical phones, measure frame time, heat and memory using smooth, oscillatory, steep and discontinuous functions. Verify cache reuse while rotating. Test edge transitions with no misleading bridges.
5. Worksheet: test live graph-backed training ranges, prediction cells, R² updates after graph expression changes, editing target x, cycle/malformed rejection, and UI keyboard/clipboard behavior.
6. Verify four hardware profiles with real manual workflows and screenshot art comparisons; source identity is not an adequate substitute for manual fidelity acceptance.
7. Run the complete older historical regression chain if a full release gate requires it; focused checks do not imply comprehensive parity.

## Next engineering gaps

General CAS simplification and integrals; degrees-of-freedom analysis/constraint diagnostics; crack-free adaptive tessellation with background generation; notebook batch recalculation/dependency display and advanced statistical model selection; native performance and Play Store legal checks. Continue large, coherent releases without altering the hardware-fidelity modes.
