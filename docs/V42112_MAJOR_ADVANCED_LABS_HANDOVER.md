# ArcMath Studio Android v4.21.12 — Major Advanced Labs continuation guide

**Status:** SOURCE CANDIDATE / PRE-DEVICE. Built from complete v4.21.11 source; v4.21.9 was the latest APK reported working by the user. This source has **NOT** had its own Android Gradle APK compiled or run on a real Android device here. The Android UI was compiled against source-level Java API test stubs only. DO NOT represent this as Google Play ready.

## Objective and boundary

Build an independent Advanced mathematical workstation combining a bounded symbolic algebra capability, draggable geometry, safe mathematical programming and linked graph/table/spreadsheet calculations. **All extra features are Advanced-only.** The original ES, CW, DJ-120D and MJ-12D modes must not receive unoriginal mathematical operations or key shortcuts. Existing calculator modes are not general graphing calculators. Previous key legends, physical operation semantics and commercial-memory behavior are preserved.

## What changed

### 1. Advanced symbolic algebra

- `AdvancedPolynomialCas.java`: exact, bounded, univariate polynomial expression parser with rational coefficients; simplify/expand, symbolic derivative and antiderivative, polynomial division with quotient/remainder, evaluation, and degree <=2 root solving. Highest polynomial degree 12; up to 80 digits per rational numerator/denominator and expression complexity budget. Supports `x`, numeric literals, parentheses, `+ - *`, division by a constant polynomial, and nonnegative integer powers.
- `AdvancedSymbolicDerivative.java`: symbolic differentiation of elementary real expressions, including product, quotient, power, chain rules and `sin`, `cos`, `tan`, `exp`, `ln`, base-10 `log`, `sqrt`, `asin`, `acos`, `atan`. Reports an expression and can evaluate it at x. **Radian calculus semantics.**
- Accessible via Advanced Studio → Tools → Symbolic CAS. All parameters are in a single Android editor.
- **NOT a complete CAS**: no general symbolic integration of transcendental functions, multivariate Groebner bases, symbolic matrix eigensystems, assumption engine, exact analytic solutions for arbitrary degree, or general simplification proofs. No external CAS library included. This release does NOT meet the originally requested complete CAS criterion.

### 2. Interactive geometry

- `AdvancedGeometryScene.java`: named points, segments, circles, distances, slopes, angles, triangle areas, centroids, midpoints, line intersections, translations, rotations, and versioned snapshots. Line/circle objects keep references to named points so their positions update when points move. Midpoint/centroid/line-intersection **derived points** also track their source points with transactional recalculation and rollback if a construction becomes invalid.
- `AdvancedGeometryCanvas.java`: independent Cartesian touch canvas in Advanced; drag point handles; realtime segment and circle redraw. Initial window -10..10 in both axes; one pointer dragging only.
- `MainActivity` integrates a native geometry tool and named construction editors. Saves geometry in app-local preferences; AGG2 snapshots, with AGG1 load compatibility. `AdvancedGeometryScene.load` rejects malformed inputs.
- **NOT full CAD/geometry**: no advanced constraint solver, snapping, pinch zoom, geometry intersections for arbitrary conics, sweep, full compass/straightedge construction history or dynamic proof engine. Derived rotation/translation points are presently independent snapshots, not constraint-tracked constructions.

### 3. Offline math programming

- `AdvancedMathScript.java`: safe, bounded interpreter in shared pure Java. Commands `let`, `print`, `assert`, `for .. from .. to .. step .. / end`, `if`/`else`/`end`, `plot`, and `table .. from .. to .. step ..`. Numeric expressions evaluated by the app's existing `Expression` AST (RAD/DEG/GRAD setting respected).
- Quotas: 200 source lines, 16k script chars, maximum 4 nested control blocks, 500 iterations per loop, 8,000 bounded script operations, 24k output characters. No arbitrary Java/code evaluation, reflection, filesystem, networking or external scripts. Script variables are held separately from calculator memory.
- Generated `plot` formulas freeze script variables into numeric constants to preserve graph persistence. On successful run, plots add via a validated copy of the current graph. Script-created XY table CSV can also populate the Advanced worksheet if it fits 2–63 rows; its CSV is always copied to clipboard when present. Last successful script remains in app-local preferences.
- **NOT a full programming language**: no user-defined functions, modules, external libraries, unbounded recursion or automated file access.

### 4. Truly linked graph / geometry / spreadsheet values

- `AdvancedLinkedWorkbook.java`: a **separate** 64-row by 12-column Advanced sheet. This does not change the physical CW Spreadsheet's memory/capacity limits. Formulas support arithmetic, cell references and live `graphf(curveIndex,cell)` calls. When the x cell or current graph function changes, dependent values recalculate automatically on evaluation. Formulas also support `geox(point)` / `geoy(point)` for live geometry coordinates. Circular references, nonfinite values, corrupt snapshots and invalid cells are rejected. ALW1 versioned snapshot with CRC32.
- `AdvancedSpreadsheetCanvas.java`: native touch-selectable sheet UI, 12 visible rows × 4 columns, with row/column page controls and tap-to-edit native input forms.
- Create linked tables from current graph, edit formula cells, copy evaluated CSV, publish selected X/Y worksheet columns as scatter to the **same Advanced graph**, import script-generated XY tables, and link live geometry point coordinates.
- **Important:** the graph and geometry remain source-of-truth for `graphf`, `geox`, `geoy`; workbook stores formulas and references, not a synchronized duplicate of those objects. Script CSV import creates a snapshot table; `graphf`/`geo*` are the live bindings. Renaming/deleting a referenced point or graph can produce an explicit cell ERROR rather than quietly retaining stale results.
- **NOT yet a full spreadsheet product**: no 100k-row models, general spreadsheet formulas/formatting, collaboration, dependency graph visualizer, Excel import, dynamic array formulas, full cell-fill handles, bulk editing, chart style designer, or graph/table/sheet drag-and-drop.

## Android entry points

1. Select **ArcMath Advanced** in the calculator profile chooser.
2. Tap **TOOLS** on Advanced Studio home.
3. The first-level **LABS & TOOLS** menu contains: Math Workbench, Symbolic CAS, Geometry Canvas, Math Programs, Linked Notebook, Everyday Tools, Graphs & Analysis, Scientific Expression Editor and Specialist Compatibility.
4. Within Linked Notebook, choose **Open interactive spreadsheet grid** to tap/edit cells, or **Generate live table from graph**. For geometry, create `A`, `B`, etc., then drag on the canvas, or link geometry coordinates to the notebook.
5. To plot program results, type `plot x^2` in the math script. For table CSV: `table x^2 from -2 to 2 step 1`.

## Main file responsibilities

| File | Ownership |
| --- | --- |
| `app/src/main/java/com/novacalc/app/math/AdvancedPolynomialCas.java` | exact bounded polynomial CAS |
| `app/src/main/java/com/novacalc/app/math/AdvancedSymbolicDerivative.java` | symbolic chain/product/quotient derivatives |
| `app/src/main/java/com/novacalc/app/math/AdvancedGeometryScene.java` | transactional geometry constructions, dependencies, save/load |
| `app/src/main/java/com/novacalc/app/ui/AdvancedGeometryCanvas.java` | touch dragging and geometry rendering |
| `app/src/main/java/com/novacalc/app/math/AdvancedMathScript.java` | bounded math script interpreter, plot and table outputs |
| `app/src/main/java/com/novacalc/app/math/AdvancedLinkedWorkbook.java` | live graph/geometry formulas, CSV, sheet snapshots |
| `app/src/main/java/com/novacalc/app/ui/AdvancedSpreadsheetCanvas.java` | tap-to-edit paged worksheet |
| `app/src/main/java/com/novacalc/app/MainActivity.java` | Advanced-only routing, editor dialogs and persistence |
| `app/src/main/java/com/novacalc/app/ui/CalculatorSkin.java` | Advanced Tools tile subtitle only; physical behavior unchanged |
| `app/build.gradle` | version 4.21.12, minSdk26, compile/targetSdk36 |
| `engine-tests/V42112AdvancedCoreTest.java` | 3,092 mathematical + error-path assertions |
| `engine-tests/V42112AdvancedUiIsolationTest.java` | 55 pointer/UI/profile assertions |
| `scripts/test_v42112_focus.sh` / `.ps1` | reproducible focused validation |
| `scripts/build_windows.ps1` | full Windows suite includes v4.21.12 gates |

## Verification performed in source environment

- `bash scripts/test_v42112_focus.sh`: **PASS**, 3,092 mathematical/geometry/programming/worksheet assertions, 55 Android-stub UI/pointer/physical-profile assertions, Java production-source compile using JDK21 `--release 17`, protected six-file hash audit.
- `bash scripts/test_v42111_focus.sh` against updated source: **PASS**, including 319 recipes, 226 Analysis Lab assertions, 3,127 previous workbench assertions, selected older UI/physical-profile suites, and protected six-file hash audit.
- `bash scripts/test_enhanced_crash_safety.sh`: **PASS** with 10,960 randomized UI-key dispatch actions, 417 physical CW Canvas/legend assertions, 1,412 ES/CW Base-N assertions and the crash-injection fault-recovery test. The printed `injected rendering fault` stack trace is expected, not a failed test. Two older legacy tests were updated to stop expecting Advanced to host the physical CW HOME/Base-N launcher; calculator engines were not changed.
- `AdvancedLinkedWorkbook.put` now rejects nonnumeric raw entries and verifies whitespace-trimmed formula edits transactionally; scripts accept partially-defined graph curves such as `1/x` and `sqrt(x)`. Seven new assertions cover these cases.
- Source/package SHA-256 verification performed during release packaging.
- **NOT tested:** Gradle Android SDK native APK compilation for v4.21.12; Android phone taps, keyboard focus, switching orientation, long scripts in UI, battery/performance, actual Play submission; full historical engine/UI regression suites beyond focused inherited checks.
- User-reported v4.21.9 APK is a known prior working baseline. No later APK success is implied.

## Windows build from a fresh PowerShell window

Place the ZIP in Downloads (or adjust the path):

```powershell
Set-Location "$env:USERPROFILE\Downloads"
$release="ArcMath_Studio_Android_v4_21_12_CAS_Geometry_Programming_Linked_Sheets_Source_PREDEVICE"
if (Test-Path ".\$release") { throw "Folder exists: extract into a fresh folder or rename the existing one" }
Expand-Archive -LiteralPath ".\$release.zip" -DestinationPath "." -Force
Set-Location ".\$release"
$env:ANDROID_HOME="$env:LOCALAPPDATA\Android\Sdk"
$env:ANDROID_SDK_ROOT=$env:ANDROID_HOME
if (-not (Test-Path "$env:ANDROID_HOME\platforms\android-36\android.jar")) { throw 'Install Android SDK Platform 36 in Android Studio SDK Manager' }
powershell -NoProfile -ExecutionPolicy Bypass -File '.\scripts\test_v42112_focus.ps1'
if ($LASTEXITCODE -ne 0) { throw 'Focused regression failed' }
powershell -NoProfile -ExecutionPolicy Bypass -File '.\scripts\run_gradle.ps1' assembleDebug
if ($LASTEXITCODE -ne 0) { throw 'Native Gradle APK build failed' }
Get-Item '.\app\build\outputs\apk\debug\app-debug.apk'
```

For the much longer combined historical regression and APK path, run `powershell -NoProfile -ExecutionPolicy Bypass -File .\scripts\build_windows.ps1`. JDK 17 from Eclipse Adoptium was detected by previous Windows builds; verify it is still installed. For focused inherited checks on Windows, add `-IncludeInherited` to `test_v42112_focus.ps1`.

## Manual Android acceptance checklist

- [ ] Select each of the four physical modes. Verify their original menus/keys, and that no CAS/geometry/scripts/worksheet tools appear.
- [ ] Select Advanced → Tools; open each of the five primary labs and return without changing physical memory.
- [ ] CAS: simplify `(x+1)^2-x^2`, differentiate `sin(x^2)`, compare at x=1 with ≈1.08060461; verify invalid symbolic requests show clear errors.
- [ ] Geometry: add points A=(0,0), B=(4,0), C=(0,3); connect them, drag B, verify segments and calculated midpoint move; serialize/relaunch and verify recovery.
- [ ] Program: run `let a=2`, `for i from 1 to 5 step 1`, `print a*i`, `end`; plot `x^2+a`; verify plot survives relaunch with a frozen constant.
- [ ] Worksheet: graph `x^2`, generate linked table, edit A3 to 3 and see B3=9. Change graph to `x^3` and see B3=27. Edit C3=`=B3*2` and see 54. Publish XY to scatter.
- [ ] Link geometry points to the sheet and move a point; check geox/geoy values update.
- [ ] Script table CSV import to worksheet and clipboard.
- [ ] Verify portrait/landscape, soft keyboard and all Android 8+ compatibility relevant to the device.
- [ ] Verify workspace recovery does not overwrite existing user data. Test crash recovery and corrupted snapshots.

## Next work and release gate

Do **not** label the CAS or entire geometry/programming/spreadsheet system feature-complete. Priority next: build v4.21.12 APK on Windows, run actual-device acceptance, test/repair editor lifecycle/orientation, add symbolic function integrations beyond basic derivatives, geometry constraints/snap/zoom, richer scripting functions/conditions, and workbook bulk operations/undo. Preserve working v4.21.9 APK for rollback until v4.21.12 is actually built and accepted.
