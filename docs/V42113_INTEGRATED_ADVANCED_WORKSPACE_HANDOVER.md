# ArcMath Studio Android v4.21.13 — Integrated Advanced workspace handover

## Release identity and safety gate

- Based on **v4.21.12** (not a clean-room rewrite). New Android `versionName=4.21.13`, `versionCode=421130`, `minSdk=26`, `compileSdk=36`, `targetSdk=36`.
- **Pre-device source candidate**, not a built APK or Play Store submission. No Android SDK Platform 36 is installed in the code-execution container, so native Gradle compilation was not possible here. Java Android-signature-stub checks are not a substitute.
- **Last explicitly user-reported working APK remains v4.21.9**. Preserve it as rollback until the v4.21.13 APK passes Windows compilation and physical-device acceptance.
- The four manufacturer-style scientific/business calculators are **hardware-fidelity modes**. This release adds **no non-native calculations or buttons** to them. Their six protected source components match the retained v4.21.8.1 SHA-256 evidence in `docs/V4219_PHYSICAL_MODE_HASHES.sha256`.
- ArcMath Advanced is the **only** place for programmable mathematics, symbolic algebra, graphs, dynamic geometry, spreadsheets, practical tools, and research features.

## What actually changed

### One native Advanced workspace instead of separate top-level labs

- The Advanced Studio **Tools** tile opens a task grid in a scrollable Android dialog with 12 large buttons: graph/analysis, live worksheet, dynamic geometry, symbolic algebra, programs, results, copy/save/restore/import workspace, undo import, and more tools.
- Dashboard displays live graph plot count, geometry-point count, worksheet revision, angle mode, last result and result count. The dialog uses the same existing graph, geometry and worksheet model instances; it does not create stale duplicates.
- The existing specialized Advanced tools remain available through **More Tools** for backward compatibility. Physical modes cannot launch the integrated workspace.
- `AdvancedResultShelf`: the most recent 12 calculations produced by native Advanced lab forms can be inspected and copied. This is in-session history, not guaranteed persistent across force stop.

### Unified project export/import and transactional restore

- `AdvancedWorkspaceArchive` provides a portable `AWS1:` checksum-verified export for **graph (NCG), dynamic geometry (AGG2), linked worksheet (ALW1), last script and last result**.
- Import decodes and validates **all sections before changing active state**. Invalid/CRC-corrupt imports must leave the current graph, geometry and worksheet intact.
- The imported graph and geometry are reattached to the workbook, preserving formulas such as `=graphf(1,A2)` and `=geox(M)` after restore. Empty-graph projects are supported.
- Save the complete workspace to local Android preferences, copy a snapshot to the clipboard, restore with a confirmation dialog, paste an exported snapshot, or undo one previous import.
- Scope: the snapshot does not include physical calculator memory, UI settings, commercial tapes or history. Legacy NCG/ALW/AGG snapshots remain readable by their original modules; this is a new outer envelope, not a migration that replaces them.
- **Limitations:** local preferences are not a document manager/cloud backup. `AWS1` has size ceilings. No multi-level integrated project history, merge/conflict handling, encryption or collaborative editing.

### More useful Advanced spreadsheet editing

- `AdvancedLinkedWorkbook` now has a bounded **24-entry undo/redo** history for cell edits, graph-sampled tables, geometry-linked tables, and imported XY tables. History is in memory; saved sheets retain only cell values/formulas.
- **Atomic rectangular TSV paste:** every pasted formula is evaluated against the completed rectangle before the change is committed. One invalid or out-of-bounds cell cancels the entire operation without advancing the revision.
- **Fill down** from a formula cell through row 64 supports relative `A2`, absolute `$A$2`, mixed `A$2` and `$A2` references, including `graphf(1,A2)` arguments.
- Cell dependency inspection reports other cells, live graph function indices and geometry point references.
- Touch worksheet exposes **Undo**, **Redo**, and **Paste cells**. The worksheet Tools menu retains historical positions and appends Undo, Redo, paste, fill-down and dependency inspection.
- Formula edits remain restricted to the bounded Advanced 64×12 sheet and cannot affect the physical CW spreadsheet.
- **Limitations:** no Excel compatibility, massive sheets, formats/chart styles, multi-sheet references, pivot tables, freeform drag fill, multi-user editing or persistent undo history. Graph-to-sheet references recalculate when evaluated; published scatter series are still snapshots unless republished.

### Extended dynamic geometry, not just static drawings

- `AdvancedGeometryScene` adds **five source-dependent constructions**:
  - dependent translation by `(dx,dy)`;
  - dependent rotation around a named center;
  - fraction-based point on a line segment;
  - perpendicular projection to the infinite line through two points;
  - reflection across that line.
- Existing midpoint, centroid and line intersections remain dependent on parent points. Derived points are now visibly distinguished and cannot be directly dragged; move their original reference points instead.
- Geometry canvas adds **zoom, pan, fit-to-points and snap-to-grid** controls, with adaptive grid density. Invalid/degenerate constructions reject changes instead of corrupting the scene.
- New construction types use existing **AGG2** save/load grammar. `AGG1`/older `AGG2` snapshots remain supported; new saves with these rules will require v4.21.13 or later to interpret their new rule tags.
- **Limitations:** not a full constraint solver or CAD sketcher; no automatic tangency/coincidence/equal-length solver, arbitrary locus visualization, constructions on arbitrary conics, multi-touch pinch, dynamic 3D geometry, or universal theorem proving.

### CAS and bounded mathematical programs

- `AdvancedPolynomialCas` adds **exact monic polynomial GCD** via rational Euclidean division and **exact rational definite integration** for degree-12-or-lower polynomials, with decimal endpoints treated as rationals. Accessible through new entries in **Advanced → Symbolic CAS**.
- CAS retains symbolic derivatives for supported elementary functions, and exact polynomial expand/simplify/derivative/antiderivative/division/linear-quadratic roots. **Not a full general-purpose CAS**: no unrestricted symbolic integration, tensor algebra, advanced assumptions, arbitrary multivariate factorization or universal equation solving.
- `AdvancedMathScript` adds safe **one-argument `def f(t) = ...` functions** with nested call evaluation, bounded expansion depth, reserved-name checks and prevention of recursive definitions. Defined functions also expand into the plotted expression so plots do not depend on transient program variables after saving.
- Existing bounded `let`, `print`, `assert`, `if/else`, `for`, `plot` and `table` constructs remain. No raw Java execution, reflection, OS/file/network access, module imports or unbounded recursion. This is deliberately **not unrestricted programming**; the quotas are important for a phone-calculator app.

## Key source and test files

| File | Purpose |
|---|---|
| `app/src/main/java/com/novacalc/app/MainActivity.java` | Integrated dashboard, result shelf, one-shot project export/import, native lab routes and new worksheet/geometry controls |
| `app/src/main/java/com/novacalc/app/math/AdvancedWorkspaceArchive.java` | Portable AWS1 checksum wrapper and bounded decoding |
| `app/src/main/java/com/novacalc/app/math/AdvancedResultShelf.java` | Recent Advanced results, capped at 12 |
| `app/src/main/java/com/novacalc/app/math/AdvancedLinkedWorkbook.java` | Transactional paste/fill, undo/redo and dependency inspection |
| `app/src/main/java/com/novacalc/app/math/AdvancedGeometryScene.java` | New dependent geometry rules, save/load semantics |
| `app/src/main/java/com/novacalc/app/ui/AdvancedGeometryCanvas.java` | Zoom, pan, snap and safe editable-point drag |
| `app/src/main/java/com/novacalc/app/math/AdvancedPolynomialCas.java` | Exact rational polynomial GCD/integrals |
| `app/src/main/java/com/novacalc/app/math/AdvancedMathScript.java` | Bounded one-argument math functions |
| `app/build.gradle` | 4.21.13 version identity; Android 8 minimum/API36 target |
| `engine-tests/V42113IntegratedAdvancedCoreTest.java` | 174 mathematical, archive, worksheet and script checks |
| `engine-tests/V42113DynamicGeometryTest.java` | 26 live geometry, validation and recovery checks |
| `engine-tests/V42113IntegratedUiTest.java` | 23 Android-stub UI, import and four-mode boundary checks |
| `scripts/test_v42113_focus.sh` / `.ps1` | Repeatable focused release gates with optional inherited suites |
| `scripts/build_windows.ps1` | Historical native build path now includes the v4.21.13 tests |

## Verification recorded in source environment

- `bash scripts/test_v42113_focus.sh`: **PASS** — 174 new integrated core assertions, 26 new dynamic-geometry assertions, 23 new Android-stub UI assertions, Java production sources compiled using `javac --release 17`, six protected physical source hashes matched.
- `bash scripts/test_v42113_focus.sh --with-inherited`: **PASS** — v4.21.11 inherited suite (including earlier 3,127 workbench checks, 319 graph recipe checks, 226 Analysis Lab checks), v4.21.12 inherited suite (3,092 core and 55 Android-stub UI checks), plus new v4.21.13 gates.
- `scripts/check_v4219_physical_fidelity.py`: **PASS**, six protected physical components remain byte-identical to previous known correction baseline.
- **Not completed:** full historical engine and UI replay, native Android Gradle debug/release build, signing, Android 8 through 16 device coverage, orientation/IME/accessibility testing, Play Console review, IP/trademark clearance.

## Windows reproduction from a fresh PowerShell session

1. Put `ArcMath_Studio_Android_v4_21_13_Integrated_Advanced_Workspace_Source_PREDEVICE.zip` in Downloads.
2. Start a fresh Windows PowerShell session. The commands below create an isolated extraction folder and do not assume an activated environment.

```powershell
Set-Location "$env:USERPROFILE\Downloads"
$archive = 'ArcMath_Studio_Android_v4_21_13_Integrated_Advanced_Workspace_Source_PREDEVICE'
$destination = 'ArcMath42113_Validation'
if (Test-Path ".\$destination") { throw 'The destination already exists; use a fresh folder name' }
New-Item -ItemType Directory -Path $destination | Out-Null
Expand-Archive -LiteralPath ".\$archive.zip" -DestinationPath ".\$destination"
Set-Location ".\$destination\$archive"
$env:ANDROID_HOME = "$env:LOCALAPPDATA\Android\Sdk"
$env:ANDROID_SDK_ROOT = $env:ANDROID_HOME
if (-not (Test-Path "$env:ANDROID_HOME\platforms\android-36\android.jar")) {
  throw 'Android SDK 36 is missing; install it using Android Studio SDK Manager'
}
# Focused checks; append -IncludeInherited for older suites.
powershell -NoProfile -ExecutionPolicy Bypass -File '.\scripts\test_v42113_focus.ps1' -IncludeInherited
if ($LASTEXITCODE -ne 0) { throw 'Focus/inherited tests failed' }
# Build the new native Android debug APK.
powershell -NoProfile -ExecutionPolicy Bypass -File '.\scripts\run_gradle.ps1' assembleDebug
if ($LASTEXITCODE -ne 0) { throw 'Gradle build failed' }
Get-Item '.\app\build\outputs\apk\debug\app-debug.apk'
```

- Source tests require JDK17+ and use the bundled JDK selector; Gradle 8.11.1 is configured with Android Gradle Plugin 8.10.1.
- For the **long** all-history + native build flow, use `powershell -NoProfile -ExecutionPolicy Bypass -File '.\scripts\build_windows.ps1'` from the same extracted project directory. The long suite has previously exceeded this environment's execution limit; only treat it as passed if the command actually completes with exit code zero.
- Debug APK path after a successful native build: `app\build\outputs\apk\debug\app-debug.apk`.
- APK build success does not establish correct keyboard focus, orientation, model artwork, gesture support or publishing eligibility.

## Android device acceptance checklist

- [ ] Install the APK and independently verify all **four** real-life calculator modes. No Advanced extra buttons or features must appear. Check original physical keys, labels, menus, state isolation and calculation parity.
- [ ] Advanced Studio home → Tools opens the new 2-column Integrated Workspace dashboard, not physical CW HOME. Check Android accessibility labels and scrolling in portrait/landscape.
- [ ] Open all four lab views and return to the dashboard without losing current work. Test soft keyboard dismissal and dialog layers.
- [ ] CAS: exact GCD of `x^3-3*x^2+3*x-1` and `x^2-2*x+1` returns `(x-1)^2`; exact integral of `x^2` from `0,3` returns `9`.
- [ ] Geometry: A=(0,0), B=(4,0), C=(1,3); create on-segment P at 0.25, reflection Q across AB, and translation T from A. Drag A/B and verify P/Q/T and `geox(...)` worksheet values refresh. Test zoom, pan, fit, snap, and no direct dragging of derived points.
- [ ] Script: `def square(t)=t^2` then `print square(5)` and `plot square(x)`. Confirm plot persists after app relaunch and program does not request network/file access.
- [ ] Worksheet: A2=2, B2=`=graphf(1,A2)`, fill down to B4; change A3 and plotted formula, verify live results. Test absolute references `$A$2`; paste two TSV rows, undo and redo. Test invalid/circular paste leaves the original cells untouched.
- [ ] Full snapshot: export AWS1, change geometry and worksheet, import and confirm original graph+geometry+worksheet are restored together; undo import once. Test corrupt snapshot produces a readable error without changes.
- [ ] Cycle through portrait/landscape, Android 8+ devices, OS font size/keyboard configurations and screen readers. Test after process death / app restart. Verify no trace of incomplete previous source folders is needed to build.

## What cannot yet be declared complete

A full general-purpose CAS, industrial-grade geometry constraint solver, unrestricted or extensible programming language, and full-scale spreadsheet require independent design and acceptance work beyond this update. The new release provides a **working integrated mathematical workspace foundation** and meaningful new functionality, not those finished products. The next workstream should add interactive plot-to-sheet brushing, cell dependency visualization, persistent multi-level project undo, richer symbolic assumptions/solvers, geometry constraints and multi-touch gestures, larger formula catalog, and native device acceptance with performance limits.
