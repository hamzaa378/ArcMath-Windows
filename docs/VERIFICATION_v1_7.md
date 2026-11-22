# NovaCalc v1.7 — Verification record

## Completed on source package

- Java 17-compatible source compiled and exercised by nine pure-Java suites.
- Passing assertions: 212 core engine + 90 extended + 134 CW + 44 graph + 70 physical key maps + 101 STAT/variables + 56 CATALOG + 114 grids/matrices/vectors/equations + 53 vector expressions = **874 assertions**.
- Android Activity, Canvas skin, and math files compiled with minimal Android signature stubs. This proves Java signature compatibility only, not a full Android build.
- Static launcher/key/menu/grid contracts checked. Two profiles × portrait/landscape key layouts, six simulated viewport sizes each, pass geometric overlap and clipping checks.
- ZIP contents and integrity should be checked during packaging; compiled `.class` artifacts are intentionally excluded.

## NOT completed here

- Real Android Gradle/SDK compile (`assembleDebug`) and APK generation.
- Instrumented UI test, emulator execution or installation on Android 10 / 11 / 12 / 13 / 14 / 15+.
- Pixel-level screenshot comparison against actual physical calculators.
- TalkBack navigation and touch-legibility assessment on small/large screens.
- Full reference-vector comparison with Casio firmware for rounding, overflow, exact roots or error categories.

## Recommended acceptance checks on Windows

1. Run `.\scripts\build_windows.ps1` in PowerShell. Confirm all nine JVM suites pass and Gradle produces an APK.
2. Select CW on startup. HOME → Matrix → TOOLS → MatD → specify 4 rows and 4 columns → enter identity matrix → BACK. Reopen MatD and confirm the values are retained.
3. CW HOME → Equation → Simul Equation → 4 Unknowns; enter identity rows with RHS 1,2,3,4 → EXE to solve; check four result pages.
4. CW HOME → Vector → TOOLS → VctA and VctB; enter (1,2,3), (4,5,6), then evaluate `dot(VctA,VctB)` → 32 and `cross(VctA,VctB)` → (-3,6,-3).
5. CW CATALOG → Vector → VctD; confirm availability. Switch to ES; verify only three vector/matrix registers are offered.
6. ES MODE → STAT and CW HOME → Statistics; enter multiple x and Freq rows using the LCD grid, then check means and standard deviations.
7. Test AC/BACK while editing matrix/grid: no unexpected data loss; use TOOLS explicitly to clear cells.
8. Rotate device. Confirm all keypad cells, display and navigation controls remain visible and touchable.
9. Inspect SHIFT labels, smaller keys, long expression rendering, calculator selection and in-app help on actual Android 10+ devices.

## Official reference

- https://support.casio.com/global/en/calc/manual/fx-570CW_991CW_en/
- https://support.casio.com/global/en/calc/manual/fx-570ESPLUS_991ESPLUS_en/
