# NovaCalc v4.21.3 — Android-first Enhanced Graphing + physical model verification

**Starting source:** v4.21.2. **Target:** Android API 26 onward. **Scope:** Enhanced-only new plotting functions; verification, not refactoring, for ES/CW/DJ/MJ.

## Enhanced change list

- New XY scatter dataset, with 2–64 paired observations entered through a four-field keypad form (two points at a time). Original graph functions and polar/parametric curves continue working.
- Optional centered least-squares regression line with slope, intercept and R². Regression data stays scoped to Enhanced and does not change Ans, independent memory or statistic registers.
- Points are rendered as separate markers; the optional fit is drawn as an overlay, not a fifth independently editable Cartesian function.
- A scatter-only graph is supported; it does not consume the four-curve budget. Off-screen, nonfinite and out-of-limit input is rejected without discarding existing points. Requires at least two distinct x values for fitting.
- Save/load now uses NCG2 for scatter data while maintaining compatibility with existing NCG1 v4.21.2 saved slots. Files have bounded size and validated counts before restore.
- All existing 23 Graph Workspace commands keep their indices; four new entries are appended: Add scatter observations, Toggle linear fit, Scatter statistics, Clear scatter observations.
- The scientific fx-991ES and fx-991CW, DJ-120D and MJ-12D engines and physical key maps were not changed.

## Four physical-model parity audit

### fx-991ES

Reference: [Original Casio fx-991ES, not ES PLUS](https://support.casio.com/pdf/004/fx-115ES_991ES_Eng.pdf).

**Modes:** COMP, CMPLX, STAT, BASE-N, EQN, MATRIX, TABLE, VECTOR.

**Keys/display:** SHIFT/ALPHA legends, REPLAY pad, natural fraction/root, scientific notation, LCD cursor, S-D conversion.

**Behavior:** Ans continuation, history replay, decimal/fraction conversion, statistic result ordering, equation result navigation.

**Edge cases:** BASE-N overflow and invalid digit, matrix singularity, numerical rounding and constants, TABLE bounds.

**Certification boundary:** Mode/key and selected workflow assertions were run against local source and Android API stubs. Hardware-exact numeric rounding, all nested menu screens, pixel art, power behavior and rapid-touch input are **not** certified.

### fx-991CW

Reference: [Original Casio fx-991CW, not regional variant](https://support.casio.com/global/en/calc/manual/fx-570CW_991CW_en/using_calculator_apps/using_spreadsheet.html).

**Apps:** Calculate, Statistics, Distribution, Spreadsheet, Table, Equation, Inequality, Complex, Base-N, Matrix, Vector, Ratio, Math Box.

**Menus:** SETTINGS roots, RIGHT/EXE/BACK, Spreadsheet Auto Calc, Spreadsheet Show Cell, Statistics Frequency/Sort, Distribution List/Variable, Table TOOLS and function definitions.

**Display:** status row, fixed-size probabilities, large selected value paging, result/exponent typography, HOME icons.

**Behavior:** Ans continuation, BASE-N signed and convert, Spreadsheet 5x45, TABLE edit/recalculate, Statistics regression labels.

**Missing:** Original QR workflow, excluded in source.

**Certification boundary:** Mode/key and selected workflow assertions were run against local source and Android API stubs. Hardware-exact numeric rounding, all nested menu screens, pixel art, power behavior and rapid-touch input are **not** certified.

### DJ-120D

Reference: [Original DJ-120D, not Plus](https://www.casio-intl.com/asia/en/calc/products/DJ-120D/).

**Hardware:** six-column keypad, GO TO key, 000 key, tall + column 5, LCD memory and GT indicators.

**Arithmetic:** 12-digit bound, four operations, memory and GT, MU percent profit, rounding selector, decimal selector.

**Review:** up to 150 reviewed steps, CORRECT and replay, AUTO REVIEW, GO TO invalid steps, AC and rear reset.

**Display:** four localized groupings, DISP presets, step indicators, decimal/separator punctuation.

**Runtime:** rapid input rollover, portrait and landscape hitboxes, LCD visual comparison.

**Certification boundary:** Mode/key and selected workflow assertions were run against local source and Android API stubs. Hardware-exact numeric rounding, all nested menu screens, pixel art, power behavior and rapid-touch input are **not** certified.

### MJ-12D

Reference: [Original MJ-12D, not MJ-120D](https://www.casio-intl.com/asia/en/calc/products/MJ-12D/).

**Hardware:** four active keys in top review row, no GO TO, no 000, tall + column 4, model-specific clear keys.

**Arithmetic:** 12-digit bound, four operations, memory and GT, MU percent profit, no DJ rounding slider.

**Review:** up to 150 reviewed steps, CORRECT and replay, AUTO REVIEW, no GO TO.

**Display:** four localized groupings, DISP presets, function indicators, selected answer status.

**Runtime:** rapid input rollover, portrait and landscape hitboxes, LCD visual comparison.

**Certification boundary:** Mode/key and selected workflow assertions were run against local source and Android API stubs. Hardware-exact numeric rounding, all nested menu screens, pixel art, power behavior and rapid-touch input are **not** certified.

## Source test coverage and what it cannot show

- `V4213FourModeAcceptanceAudit` checks mode inventory, source-key layout, DJ/MJ physical controls, basic manual arithmetic, model isolation, and selected production CW menus.
- Inherited regressions exercise additional ES/CW numerical, MathIO, BASE-N, Matrix, Table, Spreadsheet, Stats, and commercial review paths.
- Tests are **not** an exhaustive physical-Casio comparison. Casio's original fx-991ES manual must not be replaced with an ES PLUS manual, and MJ-12D must not be replaced by MJ-120D.
- Source tests cannot establish exact LCD font sizes, stroke geometry, touchscreen key rollover, Android lifecycle or native CPU/OS crashes. Test with an SDK-built APK on multiple phones and with side-by-side calculator photos/videos.
- Known gap: original CW QR handoff was intentionally excluded in existing NovaCalc source; it is not certified as matching original hardware.
- Native Android SDK/Gradle build was unavailable in this environment. Compilation uses the project's Android API stubs, not an Android SDK.

## Android device acceptance sequence

1. Build on Windows: `powershell -NoProfile -ExecutionPolicy Bypass -File .\scripts\build_windows.ps1`.
2. Verify mode cards ES/CW/Enhanced/DJ-120D/MJ-12D are separate. Enter and exit each without stale overlays.
3. ES: compare all eight MODE items, REPLAY, SHIFT/ALPHA, TABLE and result notation against the original fx-991ES.
4. CW: compare 13 HOME icons and all corresponding SETTINGS, TOOLS and CATALOG menus, including submenu RIGHT/EXE/BACK, Base-N, Table, Spreadsheet and Distribution.
5. DJ: inspect all 36 grid positions, tall +, GO TO and `000`; perform manual arithmetic, 150-step review/CORRECT, GT and rounding on real hardware.
6. MJ: inspect top-four review row, no GO TO/000, clear buttons, tall +, display groupings and identical 150-step review rules on MJ-12D hardware.
7. Enhanced: plot XY points, toggle regression, inspect slope and R², save/reload the graph, then switch back to CW and verify no graph menu leaked.
8. Repeat on both phones, at 100% and enlarged display/font settings, portrait and landscape, with screenshots and Logcat on failure.

Full tracking checklist: `docs/V4213_FOUR_MODE_ACCEPTANCE_MATRIX.csv`.
