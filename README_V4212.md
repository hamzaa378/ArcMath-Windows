# NovaCalc v4.21.2 — LCD-contained Mode Workflows and Statistics Repair

This is a maintenance release after v4.21.1. It does not mark v4.22 desktop parity complete.

## Why this release exists

v4.21.1 moved the mode editor from a pop-up into a docked panel, but the panel still did not reproduce Android's calculator-controlled workflows. Statistics had only a comma-separated field and six values. Furthermore, key presses in other modes were treated as generic form editing, not as mode-specific calculator states.

**v4.21.2 changes the default interaction for EVERY non-scalar ES mode and CW app to a controller drawn in the calculator's original LCD.** Only the optional F5 desktop batch editor opens the old side panel. Normal HOME/MODE selection never opens another mode window or expands the main window.

## ES and CW workflows

| ES mode / CW app | Default physical-LCD workflow | Engine |
|---|---|---|
| COMP / Calculate | Existing original AST expression and LCD result | `Expression` |
| CMPLX / Complex | Original complex arithmetic and formatting | `Expression` |
| STAT / Statistics | Select 1-var or 2-var (ES also has 7 regression types); data table with cursor; frequency/sort/edit; complete result list; regression selector; separate Statistics Calc | `StatisticsTable`, `StatisticsResultLayout`, `StatisticsExpressions`, original AST |
| Distribution | Operation selection, sequential parameter entry, scrollable result | `CWMath`, `ProbabilityMath` |
| TABLE / Table | f(x), start, end, step, scrollable results and profile row caps | `Expression` AST via existing desktop table adapter |
| Spreadsheet | Set / read / evaluate cell, show sheet, clear sheet; retained SheetMath data | `SheetMath` |
| EQN / Equation | Linear system, polynomial, numeric SOLVE workflows | `EquationMath`, `PolynomialMath`, `EquationSolver` |
| Inequality | Relational selection and coefficients | `CWMath.inequality` |
| BASE-N / Base-N | Base selection, expression entry, conversions | `BaseNPhysical` |
| MATRIX / Matrix | Determinant, inverse, transpose, rank, trace, add, multiply | `MatrixMath` |
| VECTOR / Vector | Dot, cross, magnitude, unit, add, angle | `VectorMath` |
| Ratio | A:B=X:D and A:B=C:X | `CWMath.ratio` |
| Math Box | Coin/dice selection, amount and trials | `CWMath.simulate` |

All 8 ES mode names and 13 CW app names remain available. NovaCalc Enhanced uses CW layout with its separate extension profile.

### Physical key behavior

- **HOME/MODE** opens the model-specific app selector in the LCD.
- **▲▼/◀▶** moves through menus, statistical cells, rows, and result pages.
- **EXE/=** selects, commits data, proceeds to the next parameter, or evaluates.
- **TOOLS** opens Statistics editing controls or the active app's operation list.
- **BACK** returns to the preceding mode screen; HOME/MODE switches apps.
- **DEL/AC** edits the selected STAT cell or mode-specific input, not the unrelated Calculate expression.
- **CATALOG in Statistics Calc** inserts statistical variable tokens into its isolated original-AST context.
- **Ctrl+L** opens a desktop full-result inspector. It now includes every Statistics result, rather than the empty normal-mode result.
- **F5** intentionally opens the *optional legacy batch input panel* for users entering large matrices and ranges with a desktop keyboard. It is not the default hardware-mode workflow.

### Statistics behavior

The actual `StatisticsTable` from Android v4.18.3 retains CW/ES row capacities and weighted observations. Data editor supports one- and two-variable tables, optional frequency, insert/delete row and sorting. The statistics result screen uses `StatisticsResultLayout.cw()` as the source of values, including: n, x-bar, sum X, sum X², population and sample variance/SD, quartiles, median, min/max; for paired data, Y metrics, sum XY, sum X³, sum X²Y and sum X⁴. Regression results support the original 7 families. Statistics Calc uses the original `StatisticsExpressions` identifiers and the sole `Expression` AST evaluator. No second calculator parser exists.

Note: the ES hardware's original category-by-category SHIFT+1 display is not yet reproduced exactly. All values are available in an LCD scroll list. Desktop mode-specific menus for Spreadsheet, Matrix, Vector, Distribution and Equation remain functionally usable but are not yet exact replicas of all Android submenus and cell-grid workflows.

## Build on Windows

Requirements: a complete JDK 17 or newer. Tested previously by the user with Temurin 17. The code in this release has NOT been compiled or executed on Windows in this environment.

```powershell
powershell -NoProfile -ExecutionPolicy Bypass -File .\scripts\build_desktop.ps1 -JdkHome "C:\Program Files\Eclipse Adoptium\jdk-17.0.21.9-hotspot" -Test -Run
```

For bundled-runtime Windows native application image and two-scope NSIS setup:

```powershell
powershell -NoProfile -ExecutionPolicy Bypass -File .\scripts\package_windows.ps1 -JdkHome "C:\Program Files\Eclipse Adoptium\jdk-17.0.21.9-hotspot"
```

Requires NSIS 3 for Setup.exe, otherwise the script builds and tests the `jpackage` app image and reports a missing installer tool. Installer supports Current user and All users (administrator authorization). Windows installer tests must be run on Windows for both scopes.

## Build on Linux

JDK 17+ with desktop GUI libraries:

```bash
bash scripts/test_desktop.sh
java -jar desktop/dist/NovaCalc-Desktop-v4.21.2.jar
bash scripts/package_linux.sh
bash scripts/package_linux_deb.sh  # Debian-family .deb only
```

Portable x86-64 app image bundles the runtime. Tested on Linux using Xvfb with native launcher, mouse/face, mode screen and self-test checks. Debian `.deb` is extracted and its contained launcher self-tested, not installed onto Ubuntu/Mint/Debian target desktops. Fedora, Arch and other common distros should use the portable tarball if compatible with their system libraries, or build from source. No claim of native verification on each distribution.

## Inherited Android compatibility

The original **205** Android v4.18.3 source files are byte-identical to the uploaded baseline and still target Android 8.0 (API 26). Inherited mathematical engine and Android-stub UI tests passed. This is NOT the same as an Android SDK/Gradle APK build on a device.

## Verification performed

- Java 17-targeted compilation via `javac --release 17` (JDK 21 host)
- Original JAR self-test
- 27 controller assertions; 59 mode-engine assertions; 29 existing parity assertions
- 87 new LCD-mode, Statistics complete-result, regression, frequency and app assertions
- Linux Xvfb GUI creation and physical-key smoke tests
- ES/CW mode routes and Statistics screen GUI tests with no new windows
- Inherited Android engine and Android-stub UI-path suites passed
- Linux `jpackage` runtime app-image creation and native launcher GUI smoke
- Debian package integrity, extraction and self-test

**Still to verify:** actual Windows .exe GUI and installer (both scopes), native installations on target Linux distributions, exact Android UI menu parity in all non-scalar apps, actual Android APK compilation, optional JavaFX wrapper. Keep the last passing baseline until target-host verification is complete.
