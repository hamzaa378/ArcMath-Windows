# NovaCalc v4.0 — CW app-state and menu parity release

This is a major **source** release based on v3.9. It preserves the original fx-991ES and fx-991CW as separate profiles. QR behavior and accessibility are excluded from this development scope. **Original hardware equivalence is not certified**.

## Implemented, actual code changes

| Module | Before (v3.9) | v4.0 behavior |
|---|---|---|
| Distribution type menu | Normal selections appeared first | CW physical menu order: Binomial PD, Binomial CD, Normal PD, Normal CD, Inverse Normal, Poisson PD, Poisson CD |
| Distribution List | An invalid x could prevent calculation for the entire list | Invalid x displays `ERROR` in that row's P cell, while other valid rows are computed; editing invalidates stale results |
| CW Matrix entry | Opens the register list on app launch | Starts on calculation screen. `VARIABLE` opens MatA–D register selection; newly defined matrices choose Rows, Columns, Confirm separately |
| MatAns / VctAns | Result page did not seed further arithmetic | An operator starts an expression from MatAns or VctAns; HOME retains the transient result, changing to another app clears it |
| CW Reset | Reset Settings & Data left matrix/vector registers in memory | `Settings & Data`, `Variable Memory` and `Initialize All` each apply distinct memory/data policies |
| Registered functions | f(x), g(x) could persist after HOME | CW HOME clears f(x), g(x), but does not erase named MatA–D and VctA–D registers |
| Windows and Linux regression entry points | No v4.0 mode tests | Both include new engine and real production-dispatcher tests; v4.0 Android versionCode 40 |

## Key routes and usage

**CW Matrix:** HOME → Matrix opens the calculation expression screen. Press VARIABLE, select MatA through MatD, choose Define if not already stored, then Rows → Columns → Confirm and enter coefficients. Press EXE/OK to commit elements. For matrix results, use `+`, `−`, `×` or `÷` to continue from MatAns. BACK leaves the result screen.

**CW Vector:** HOME → Vector opens the calculation expression screen. Press VARIABLE to select or edit VctA–D. After a vector result, an operator begins another expression from VctAns.

**CW Distribution:** HOME → Distribution shows the documented order. Binomial/Poisson provide List or Variable; Normal types use Variable. List entries with out-of-domain x show `ERROR` in that individual probability cell. Lists retain a 45-row physical-mode limit.

**CW Reset:** SETTINGS → Reset → Settings & Data | Variable Memory | Initialize All → Yes. Settings & Data clears application data/settings while preserving ordinary variable memory. Variable Memory clears ordinary variable/Ans memory while preserving application data. Initialize All clears both categories. Contrast and Auto Power Off stay unchanged as in the documented workflow.

**CW HOME state:** HOME clears registered f(x), g(x); named matrices/vectors remain. MatAns and VctAns survive visiting HOME, but are cleared when the selected app changes.

## How to build and verify

```bash
bash scripts/test_engine.sh
bash scripts/test_ui_paths.sh
bash scripts/check_android_sources_with_stubs.sh
python scripts/check_keypad_geometry.py
```

On Windows with Android SDK Platform 35, Build Tools and JDK 17–22:

```powershell
powershell.exe -ExecutionPolicy Bypass -File .\scripts\build_windows.ps1
```

A passing JVM test or Java compilation against Android stubs does **not** prove that `assembleDebug` succeeds. The APK is verified only after a native Android SDK/Gradle build succeeds on the target development PC.

## Remaining non-QR gaps

- Full AST-owned MathIO editing and exact symbolic simplification beyond the supported expression subset.
- Original menu and error details for every app/state combination and every SHIFT/ALPHA legend.
- Extreme-argument solver precision, numerical rounding and exact display formats.
- Full original Spreadsheet, Statistics, Math Box, Equation, Inequality and Table UI acceptance paths.
- Keycap glyph/font metrics, LCD contrast/overflow, correct touch handling on all device sizes, and direct physical-ES/CW comparison.

Some NovaCalc extras (extended table capacities and offline graphing) are deliberately distinct from original calculator firmware. Do not treat those as original Casio functions.

## Source references

Original fx-991CW calculator manual:
- Distribution: https://support.casio.com/global/en/calc/manual/fx-570CW_991CW_en/using_calculator_apps/distribution_calculations.html
- Matrix: https://support.casio.com/global/en/calc/manual/fx-570CW_991CW_en/using_calculator_apps/matrix_calculations.html
- Vector: https://support.casio.com/global/en/calc/manual/fx-570CW_991CW_en/using_calculator_apps/vector_calculations.html
- Reset: https://support.casio.com/global/en/calc/manual/fx-570CW_991CW_en/calculator_settings_and_reset/reset.html

Independent application, not affiliated with Casio. Documentation links are intended as behavior references, not proof of literal firmware parity.
