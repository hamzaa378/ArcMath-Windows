# NovaCalc v3.3 — Structured MathIO, original CW CATALOG/FUNCTION/TABLE paths

## Scope

Android 10+ independent offline scientific calculator; distinct **original fx-991ES** and **original fx-991CW** profiles, not PLUS, CW+, or original Casio firmware. Original QR behavior remains excluded by user request.

This release continues v3.2 and targets documented deficiencies rather than replacing the calculator with a separate UI. **It does not establish complete original-calculator parity**.

### 1. Mathematical editor and exact output

- `MathTemplateTree` indexes nested fraction, square/cube root, powers, mixed fraction, definite integral, derivative and summation forms with child-slot boundaries. `NaturalMathEditor` now uses it for some cursor movement and deleting empty templates together.
- `SymbolicMath` conservatively returns exact rational arithmetic, reduced simple radicals, rational multiples of π, and selected standard-angle trig values where the input syntax proves exactness. Tested examples: `1/3+1/6` → `1/2`, `sqrt(8)` → `2√2`, `π/6+π/3` → `π/2`, `sin(π/6)` → `1/2`, `tan(45)` → `1`. Decimal measurements are **not** guessed into fractions or radicals.
- Unsupported symbolic forms revert to the existing numerical engine. The implementation is **not** a general symbolic algebra system, and expression editing still uses serialized text underneath the structural template index. Complex exact forms, arbitrary algebraic simplification, nested template replacement and the full original undo/error state machine are incomplete.

### 2. SHIFT/ALPHA and SETUP/SETTINGS

- On original ES, `SHIFT + ×` and `SHIFT + ÷` insert infix `nPr` and `nCr` that evaluate directly (e.g. `10nPr4 = 5040`). ES `SHIFT + 0` maps to Rnd and `SHIFT + .` to Ran#. ES `SHIFT + Ans` routes to the DRG angle-tag menu.
- CW has its four-section SETTINGS menu and distinct nested Number Format `Fix`, `Sci`, `Norm` options, rather than reusing ES digit prompts.
- Existing source and regression checks preserve the physically distinct ES and CW keypad profiles. Some individual SHIFT/ALPHA legends, command availability, editing-state restrictions and error messages still need exact reference-device comparison.

### 3. CW CATALOG

- Nine general categories retain the original ordering. `Sci Constants` now opens **six physical CW categories with 47 constants**, rather than a generic 40-item NovaCalc list. `Unit Conversions` now opens **nine physical categories with 40 directional conversion commands**.
- Common physical examples, including `CATALOG → Probability → Permutation(P)` and `Combination(C)`, now insert infix calculation operators; `Random Integer` inserts `ranint(` and `Round Off` inserts `rnd(` for direct expression editing. Ran# emits three decimal digits (0.000–0.999).
- Simple conversion commands rewrite the existing calculation into a mathematically equivalent expression, including affine temperature conversions; they are not yet rendered as the proprietary conversion arrow glyph.
- Constants are individually supplied **independent approximate CODATA-era values**; exact 2018 calculator decimal rounding is not certified. App-specific CATALOG restrictions are still a functional subset, not an exhaustive per-screen menu equivalence.

### 4. CW FUNCTION

- The normal FUNCTION menu provides `Define f(x)`, `Define g(x)`, `f(x)` and `g(x)`.
- In a defining-equation input form, FUNCTION now shows only the **opposite** callable function (`g(x)` when defining f; `f(x)` when defining g), matching the original composite-definition workflow.
- Undefined f/g registers now remain genuinely undefined instead of silently defaulting to x and x² on a fresh CW installation; f/g recursion is guarded.
- CW clears f/g definitions on relevant MathI/LineI changes and original Reset/AC TABLE operations. The exact firmware retention/error-state rules still require device verification.

### 5. CW TABLE

- HOME → Table opens a table editor rather than generating default x/x² output. TOOLS maintains the original **Define f(x)/g(x), Table Range, Table Type, Edit, Recalculate** order.
- Table Range now requires explicit **Execute** after Start/End/Step; Table Type changes delete generated rows but retain registered functions and range.
- The Edit submenu now offers only **Insert Row** and **Delete All**; edit x directly using EXE, delete a row using DEL, and derive an x value from the preceding row using `+` or `−`.
- Undefined f/g values remain blank within the table; a numeric error in one column does not prevent values in the other. AC clears generated data and f/g but retains Table Range and Table Type; changing Input/Output clears generated data. Leaving Table for another app discards the table range/data as described by the original CW manual.
- **Strict default limits:** ES 30 rows, CW one function 45, CW paired f/g 30. Optional NovaCalc extension offers up to 100, 250 or 500 rows. Visible rows (Auto,4,6,8,10) and enlarged secondary yellow legends remain independent UI customization settings.

## Verification

- **2,772 Java assertions passed**, including 55 mathematical-editor/key checks and 321 new CATALOG/FUNCTION/TABLE tests.
- Android Java sources compile against minimal API signature stubs, **not** the Android SDK.
- Geometry checks cover ES/CW portrait/landscape and 14 viewport mappings. v2.0–v3.3 source integration checks pass.
- **NOT RUN:** native Gradle/Android SDK `assembleDebug`, emulator/device installation, screenshot comparison with actual original ES and CW units, accessibility scanning/TalkBack on Canvas keys.
- The delivered ZIP contains source and tests only. It **must not** be represented as an installable verified v3.3 APK.

## Build on Windows

With JDK 17, Android SDK Platform 35 / Build Tools and compatible Gradle setup, extract into a clean directory and run:

```powershell
powershell.exe -ExecutionPolicy Bypass -File .\scripts\build_windows.ps1
```

Confirm `assembleDebug` succeeds, then test the resulting `app\build\outputs\apk\debug\app-debug.apk` on Android 10+.

## Original-model reference manuals

- Original fx-991ES: https://www.casio.com/content/dam/casio/global/support/manuals/calculators/pdf/004-en/f/fx-115ES_991ES_EN.pdf
- Original fx-991CW: https://support.casio.com/global/en/calc/manual/fx-570CW_991CW_en/
- CW Table: https://support.casio.com/global/en/calc/manual/fx-570CW_991CW_en/using_calculator_apps/creating_a_number_table.html
- CW Function: https://support.casio.com/global/en/calc/manual/fx-570CW_991CW_en/registering_and_using_defining_equations/registering_and_using_defining_equations.html
- CW Constants: https://support.casio.com/global/en/calc/manual/fx-570CW_991CW_en/advanced_calculations/scientific_constants.html
- CW Unit conversions: https://support.casio.com/global/en/calc/manual/fx-570CW_991CW_en/advanced_calculations/unit_conversions.html
