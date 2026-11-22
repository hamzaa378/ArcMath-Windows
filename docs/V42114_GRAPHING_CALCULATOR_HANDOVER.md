# ArcMath Studio Android v4.21.14 — Advanced Graphing Calculator Expansion

## Scope and starting point

This source release is based on the complete `ArcMath_Studio_Android_v4_21_13_Integrated_Advanced_Workspace_Source_PREDEVICE.zip` source candidate. It is **not** a packaged, native-verified APK. The last *user-reported* working APK in the project history is v4.21.9. Preserve that installation and source as a rollback point until this version is built and accepted on a device.

The four protected hardware-fidelity calculator profiles must not receive non-original features. All new mathematics, mobile editors and 3D graphing in this update are accessible **only** from Advanced. A saved physical calculator profile must not have its key map, engine, app launcher, or display semantics modified. The six protected source files match `docs/V4219_PHYSICAL_MODE_HASHES.sha256`.

## Implemented in this release

### 1. Graph Explorer — complete-window numerical scan

`AdvancedGraphExplorer.java` adds a non-mutating window scan across ordinary plotted functions. It detects verified numerical roots, intersections between two selected functions, smooth local maxima/minima, and candidate inflection points. Bracketing/bisection and absolute-minimum refinement are used to detect both sign-changing and tangential roots. A small residual check rejects false roots at vertical poles. Results have human-readable and CSV representations. The interval and number of samples are bounded. Scans may still miss tightly spaced roots or very small oscillations, so the API does not make a proof-of-completeness claim.

**Entry points:** Advanced Workspace → Graph Explorer, Advanced Tools → Graph Explorer. The historical 14-position Advanced Analyze menu remains unchanged so old production keyboard workflows and tests continue passing.

### 2. All-function linked numerical table and parametric/polar table

`AdvancedGraphExplorer.functionTable` samples all ordinary y=f(x) functions over one interval, producing values, numerical derivatives and cumulative signed-area estimates. Undefined values become missing CSV cells. Area segments are refined against a second-resolution sample to avoid silently interpolating invalid intervals. `curvedTable` provides parameter, x/y coordinates, dx/dt, dy/dt, tangent slope, and cumulative chord-length estimates for polar/parametric plots. CSV export is independent of the calculator's Ans/memory. Numeric results can be sent as XY data to the Advanced notebook **only after explicit replacement confirmation**, and only when they fit 63 rows.

### 3. Linked worksheet calculus formulas

`AdvancedLinkedWorkbook` now interprets `graphd(1,A2)` as a live derivative and `graphi(1,A2,A3)` as a live definite integral in addition to the previous `graphf()` and `geox()/geoy()` calls. Cell dependencies inspect these new links. Use Linked Notebook → Generate live graph calculus table to fill x, y, slope, and accumulated area columns atomically, with notebook undo/redo and save/restore support. Failed formulas do not partially overwrite valid data. Ordinary graph changes still recalculate references.

### 4. Numeric systems and ODE lab

`AdvancedNumericalSolver.java` solves two real equations F(x,y)=0, G(x,y)=0 near a supplied initial guess using a damped Newton step and finite-difference Jacobian. Singular Jacobians and non-convergence report explicit errors. It also integrates y'=F(x,y) using bounded fourth-order Runge–Kutta (2–3000 steps), with CSV export and optional XY notebook transfer. Expressions reuse a compiled MathIO AST and evaluate in scoped variables; no physical-mode memory mutation. RK4 does not automatically certify an error bound or solve stiff equations.

### 5. Original 3D surface plot

`AdvancedSurface3D.java` evaluates deterministic real-valued z=f(x,y) surfaces on a 9×9 to 65×65 grid. Undefined/non-real values are gaps. `AdvancedSurfaceCanvas.java` offers a wireframe surface with on-screen tilt, rotate, zoom and drag rotation, plus XYZ CSV export. The visualization is a bounded 3D surface **viewer**, not symbolic 3D calculus, 3D inequalities, implicit 3D solids or a full 3D scene editor. It is not yet included in persistent unified-project snapshots.

### 6. Multi-argument mathematical scripting

`AdvancedMathScript.java` now accepts 1–4 argument user functions, e.g. `def dot(a,b,c)=a*b+c`, with nested calls, safe single-pass substitution, recursive-expansion guards, and the prior operation/output limits. It remains an intentionally bounded offline scripting language, not arbitrary unrestricted Java/Python execution.

### 7. Android-native integration

`MainActivity.java` gains the Graph Explorer and 3D menus, single-screen numeric result forms, CSV clipboard actions, and explicit confirmation when exporting XY samples into the notebook. Graph Explorer and Surface 3D are appended to existing Advanced-only workspace/tool dispatch without shifting historical Analyze menu positions. `AdvancedSurfaceCanvas.java` adds accessible control labels.

## Files changed/new

New production Java:
- `app/src/main/java/com/novacalc/app/math/AdvancedGraphExplorer.java`
- `app/src/main/java/com/novacalc/app/math/AdvancedNumericalSolver.java`
- `app/src/main/java/com/novacalc/app/math/AdvancedSurface3D.java`
- `app/src/main/java/com/novacalc/app/ui/AdvancedSurfaceCanvas.java`

Updated production Java:
- `app/src/main/java/com/novacalc/app/math/EnhancedGraphWorkspace.java` (read-only extra coordinates)
- `app/src/main/java/com/novacalc/app/math/AdvancedLinkedWorkbook.java` (graphd/graphi and calculus table)
- `app/src/main/java/com/novacalc/app/math/AdvancedMathScript.java` (1–4 argument functions)
- `app/src/main/java/com/novacalc/app/MainActivity.java` (Advanced-only UI routes)

Build and QA:
- `app/build.gradle`: versionCode 421140, versionName 4.21.14; minSdk26, compileSdk36, targetSdk36 retained
- `scripts/build_windows.ps1` (correct version string, includes new focused test gate before Gradle)
- `scripts/test_v42114_focus.ps1`, `scripts/test_v42114_focus.sh`
- New `engine-tests/V42114*Test.java` suites
- `docs/V42114_FEATURE_COVERAGE.csv`, this handover and README

## Verification evidence and limits

The following tests were **actually executed in the working source container**:
- v4.21.14 focused: 30 Graph Explorer + 18 numerical solver + 24 live calculus + 9 multi-argument scripting + 11 Advanced UI + 21 3D sampling/rendering/touch assertions, all passing (113 total)
- v4.21.13 integrated focused: 174 core + 26 dynamic geometry + 23 UI assertions, passing
- v4.21.12 focused: 3092 core + 55 UI assertions, passing
- v4.21.11 selected inherited suites: v4.21.9 319, v4.21.10 226, v4.21.11 3127 mathematical assertions, v4.21.8.1 26 physical-mode isolation, v4.21.9 UI 33, v4.21.10 UI 19, v4.21.11 UI 25, passing
- Enhanced crash-safety runner completed, including 10,960 randomized key actions; the renderer injection exception is an **intentional expected** test stimulus
- Android Java source compilation against minimal API signature stubs passed
- Source integrity audit: six historical physical-key/engine hashes unchanged

**Not executed / NOT VERIFIED:** native Android SDK/Gradle APK compilation, real-device interaction/gesture accessibility, Android 8 through Android 16 device matrix, full historical engine/UI suite beyond selected inherited and crash-safety suites, Play Console submission, actual manufacturer hardware-art comparison, trademark availability.

## Windows commands (fresh PowerShell session)

1. Put the v4.21.14 ZIP in Downloads.
2. Open **Windows PowerShell** (not CMD):

```powershell
Set-Location "$env:USERPROFILE\Downloads"
$release = 'ArcMath_Studio_Android_v4_21_14_Graphing_Calculator_Expansion_Source_PREDEVICE'
$destination = 'ArcMath42114_Test'
if (Test-Path ".\$destination") { throw 'Testing folder already exists. Pick a fresh destination.' }
New-Item -ItemType Directory -Path $destination | Out-Null
Expand-Archive -LiteralPath ".\$release.zip" -DestinationPath ".\$destination"
Set-Location ".\$destination\$release"
$env:ANDROID_HOME = "$env:LOCALAPPDATA\Android\Sdk"
$env:ANDROID_SDK_ROOT = $env:ANDROID_HOME
if (-not (Test-Path "$env:ANDROID_HOME\platforms\android-36\android.jar")) {
  throw 'Install Android SDK Platform 36 in Android Studio first.'
}
powershell.exe -NoProfile -ExecutionPolicy Bypass -File '.\scripts\test_v42114_focus.ps1' -IncludeInherited
if ($LASTEXITCODE -ne 0) { throw 'Source regressions failed.' }
powershell.exe -NoProfile -ExecutionPolicy Bypass -File '.\scripts\run_gradle.ps1' assembleDebug
if ($LASTEXITCODE -ne 0) { throw 'Native APK build failed.' }
Get-Item '.\app\build\outputs\apk\debug\app-debug.apk'
```

The APK path is a *conditional expected output*. A source-level test passing does not imply this APK exists. Native build does not prove all Android UI interactions. Test on a real device before adopting the version as the next accepted baseline.

## Device acceptance sequence

1. Launch each of Scientific Classic, Scientific Menu, Business Review and Business Compact; verify their original functions, memories, key labels, display and navigation; confirm no Advanced-only buttons or added non-original calculations appear.
2. Launch Advanced → Graph Explorer; graph x²−4, verify ±2 root reporting, min at 0, and Copy CSV; also try 1/x near zero and ensure no spurious root.
3. Add two crossing functions and verify the intersection scan; edit a function, re-run scan, and verify workspace not mutated by a scan.
4. Plot polar r=1 and parametric x=t,y=t² and export the parametric table.
5. Open Linked Notebook and generate a calculus table; edit the x input and graph formula; verify graphf, graphd and graphi recalculate. Undo, redo, save and restore.
6. Solve the sample x²+y²=25 and y=x from seed (3,3). Test a singular system and verify an error is shown.
7. Solve ODE y'=y, y(0)=1 to x=1 and verify ~e. Export CSV; publish <=63 XY rows with confirmation; verify Cancel leaves the notebook untouched.
8. In Math Programs, execute a user-defined 2–4 parameter function and verify nested calls and invalid arity messages.
9. Open Advanced → 3D Surface, graph z=sin(x)cos(y), drag-rotate, tilt, zoom, export XYZ; graph sqrt(x) over negative/positive X and check a domain gap.
10. Rotate device and repeat key workflows; test Android 8 low-memory device and Android 16 target-device window insets and keyboard handling. Check saved workspace size and new version's display name.

## Remaining work / roadmap

- Fully general symbolic CAS (arbitrary algebra, assumptions, symbolic integration, multivariate simplification and equation solving) is not delivered.
- 3D solid/implicit plotting, high-performance adaptive meshing, touch pinch and persistence of 3D viewport within AWS1 archive are not delivered.
- Graph Explorer numerical scans are not exhaustive proofs and may miss tightly clustered roots, extreme oscillations or near-singular features. Results require tolerance/interval review.
- General geometry constraints/loci/tangency, richer statistical tests, unlimited workbook sheets, high-volume datasets and full spreadsheet editing are not implemented.
- Programming remains intentionally sandboxed with finite resource budgets and no external file/system access.
- Native Android build, Play signing and real-device acceptance remain open gates.

## Release policy

Do not deliver a newly built APK as proven until the exact source ZIP has passed native Gradle and physical-device testing. Do not overwrite the last user-reported working APK. All non-original functionality must remain in Advanced only.
