# NovaCalc v4.24.4 — Desktop mode-workflow parity pass

**Source:** v4.24.3 desktop + unmodified Android v4.21.1 source.  
**Targets:** Windows (Java 17+ and NSIS packaging scripts) and Linux x86-64.  
**Status:** Targeted mode corrections and Linux launcher tests passed; not complete Android parity.

## Changes grounded in Android v4.21.1

| Mode | Change on Windows/Linux | Reference behavior |
|---|---|---|
| Spreadsheet | `Show Cell` defaults to **Formula** (not Value); toggling Formula/Value changes the LCD grid representation without changing stored formulas. Scientific-function keys do not unexpectedly create a new cell while the sheet is selected; digits, decimal, and `=` open fresh cell entry. Copy/Cut destination selection and the in-LCD editor are retained. | `MainActivity.sheetShowFormula=true`; `MainActivity` spreadsheet key dispatcher |
| Distribution | Variable screens use the original distribution-specific labels (Normal PD/CD, Inverse Normal, Binomial PD/CD, Poisson PD/CD), a final **Execute** row, and return to the parameter editor after results. Recalled parameter values are retained across app navigation within a desktop controller session, using shared model state instead of a per-screen map. List parameters also display the appropriate PD/CD title and Execute row. The existing probability engine and Ans update are retained. | `MainActivity.distributionVariableForm`, `distributionListForm`, `distributionParametersMemory` |
| Matrix | `MATRIX • TOOLS` operations now prompt for source registers on the physical LCD, as Android does, instead of silently assuming `MatA`/`MatB`. The supplied shared `SavedValues.matrix` codec handles matrix input; results use `MatrixMath` and update `MatAns`. Integer powers are validated as integers from 0 to 100 rather than silently truncating 2.5 to 2. | `MainActivity.matrixOperations` and `resolveMatrix` |
| Vector | The CW dimension menu initially reads **Dimensions / Confirm**. Picking 2D or 3D goes to the matching confirmation screen; Confirm opens the correct-size `CalculatorGrid`. | `MainActivity.vectorDimensions`, `openVectorDimensionConfirm` |
| Equation/Solver | Existing AST-based Solver workflow and initial-value return behavior retained; newly tested against the surrounding corrected modes. | `MainActivity.cwSolver*` |
| Profiles | All eight ES modes, thirteen CW apps, Enhanced app isolation and the independent DJ-120D/MJ-12D profiles retained. No unimplemented Enhanced graph functions introduced. | Android v4.21.1 source |

## Test evidence

- **284 new JVM-only assertions passed** (`desktop/tests/V4244ModeParityTest.java`) across CW and Enhanced: Spreadsheet, Distribution, Matrix and Vector, Matrix operations, Equation/Solver and profile inventory. It runs with standard JDK 17 and is included in Windows `build_desktop.ps1 -Test` and Linux `test_desktop.sh`.
- Prior **342 three-profile mode-flow** and **120 Spreadsheet/Solver** checks passed after the changes.
- Prior **44 Statistics** and **32 selector** checks passed separately.
- Full desktop suite passed its reported groups through APK-style GUI tests but the combined execution exceeded this environment's limit; the remaining selector/Statistics groups passed separately. Do not call the whole combined run completed.
- Inherited Android mathematical suite passed all groups logged through v4.20.6 Enhanced parametric/polar before the combined command timed out; the entire command was not marked complete.
- Focused Android v4.21.1 stubs-based regression **22 graph-to-table + 35 submenu + 10 value-table** assertions passed. These stubs are **not** Android device or emulator tests.
- **96 Android app files** (from uploaded v4.21.1) are byte-for-byte unchanged.
- Linux JDK 17-targeted JAR compiled. Linux native `jpackage` launcher passed `--self-test` and a GUI-start smoke test under Xvfb. Debian package extraction and bundled launcher self-test passed. Real installation on each Linux distribution remains to be verified.
- **Windows native executable/NSIS installer and both install scopes have NOT been tested on Windows.** The source and scripts are provided for local compilation and acceptance.

## Windows build and all-users installer

From a clean ZIP extraction, with full JDK 17+:

```powershell
powershell -NoProfile -ExecutionPolicy Bypass -File .\scripts\build_desktop.ps1 -JdkHome "C:\Program Files\Eclipse Adoptium\jdk-17.0.21.9-hotspot" -Test -Run
```

To create the Windows native executable and installer (requires NSIS 3):

```powershell
powershell -NoProfile -ExecutionPolicy Bypass -File .\scripts\package_windows.ps1 -JdkHome "C:\Program Files\Eclipse Adoptium\jdk-17.0.21.9-hotspot"
```

Expected setup, if packaging succeeds: `desktop\dist\NovaCalc_v4.24.4_Windows_Setup.exe`. It should provide **Current user** and **All users** with administrator authorization for all users. Verify both installation and uninstallation on Windows before certification.

## Remaining Android parity gaps

- Android production mode state and desktop remain distinct controllers, though they call the same calculation classes. Many secondary-key combinations and detailed screen transition/recovery cases are unverified.
- Matrix register-form manual character input, all Matrix/Vector operations and edge cases, Spreadsheet formula/Grab editing, exact LCD glyph metrics, multi-process session restoration, and every Equation/Distribution submenu have not been exhaustively tested against Android production UI on a device.
- The commercial profiles and Enhanced graph features remain present, but this release's new test focus is CW and Enhanced structured modes; it does not establish comprehensive ES/commercial behavior parity.
- Do not advertise full Android equivalence, pixel-exact physical calculator parity, or a tested Windows installer based on this release.

**Rollback:** Keep the previous v4.24.3 source as the last prior release until the v4.24.4 Windows installer and intended mode workflows pass acceptance on Windows.
