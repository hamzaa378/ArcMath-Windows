# ArcMath Studio 4.25.1 — Android-derived LCD tables and CW submenus

## Reference and scope

Baseline: the **Windows GUI-smoke-fixed ArcMath Studio 4.25.0** source. Android reference: **ArcMath Studio Android 4.21.27** uploaded ZIP. The Android app and mathematical source files are preserved; this release changes only the desktop presentation/controller boundary and desktop scripts/tests.

## Fixed and verified

- The desktop LCD no longer flattens the **CW/ES NumberTable, Spreadsheet, Statistics, Distribution List, Math Box, and calculator coefficient-grid** models into strings. A structured, read-only viewport now takes columns, visible rows and active row/column from the existing Android-derived model objects. No new expression parser or evaluator is introduced.
- The LCD draws **row numbers, explicit column headings, cell selection highlights**, and for CW Table/Spreadsheet **continuous grid boundaries** like the Android `CalculatorSkin` presentation. Equation/Inequality coefficients and Ratio additionally use separate Android-derived mathematical arrangements (editable equation terms; A:B=X:D or A:B=C:X) instead of a generic coefficient table. Spreadsheet shows four visible columns with horizontal column paging to E; Enhanced Table respects its configured visible row density.
- Selected cell content is separately displayed in the bottom LCD strip. `Ctrl+L` still exposes the unabridged selected/formatted values through the existing full-result inspector. Long values are not modified in the underlying model.
- Device/global-menu and in-mode menu views use **unnumbered CW entries** with chevrons for child submenus as defined by Android's `PhysicalMenus`; the **ES numbered 1–9 style** is retained. LEFT/RIGHT/EXE behavior remains managed by the existing key controllers.
- The supplied earlier Windows GUI-test repair is retained; source and tests no longer assume a fixed saved calculator profile at startup.

## Tests

New: `desktop/tests/V4251TableMenuParityTest.java` (36 assertions). Includes CW Table cell typing/commit/TOOLS, Spreadsheet A–E viewport, CW and ES Statistics, Distribution List and submenu, Equation selection, and CW/ES Settings navigation. It also renders real headless Java2D LCD screenshots.

Inherited: `scripts/test_desktop.sh` printed passing results through its final GUI and 4.25.1 regression group. The long aggregate command exceeded the execution-tool limit, so it should be rerun on the user's Windows host for independent native signoff.

## Build for Windows

From a fresh PowerShell window:

```powershell
Set-Location "$env:USERPROFILE\Downloads\ArcMath_Studio_v4.25.1_Source"
powershell.exe -NoProfile -ExecutionPolicy Bypass -File .\scripts\package_windows.ps1 -JdkHome "C:\Program Files\Eclipse Adoptium\jdk-17.0.21.9-hotspot"
```

NSIS 3 is needed to generate the setup EXE. Setup source preserves both current-user and all-users install scope. The Windows native app image, installer creation, actual installation, and uninstall workflows are **not verified in this Linux environment**. Keep the existing v4.25.0 ZIP/installation as rollback until those tests pass.

## Still outstanding

This addresses specific source-confirmed rendering and submenu differences, not all physical-calculator fidelity. Some coefficient editor screens are still rendered as general-purpose coefficient grids rather than Android's full natural-equation notation; exceptional edit/recovery paths and exact font metrics remain open. Full Windows/Android equivalence is **not certified**. No new Enhanced graph function is introduced.
