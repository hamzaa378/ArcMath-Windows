# NovaCalc v2.5 — Implemented-feature audit and remaining differences

## Scope and interpretation

This is a source- and Java-regression-level audit of the ES-style and **original fx-991CW**-style profiles. It is **not** a claim that NovaCalc reproduces Casio's firmware, LCD glyphs, numerical algorithms, trademarks, online services or every physical key sequence. `Implemented` in the CSV means the listed operation has an implementation and representative checks; it does not certify pixel-perfect or full workflow parity. Some legacy entries were written before later features and have been revised here.

The separate `docs/function_inventory.csv` now records **316 entries**: 281 implemented, 18 partial, 14 additional/extension functions and 3 missing. Counts refer to entries, not independent physical-calculator instructions or fully device-tested features.

## Specific missing feature: Polynomial minimum / maximum of y

The omission was in the result-page sequence, not polynomial root solving. Both calculators display the quadratic vertex after the roots:

- Example `x² + 2x - 2 = 0`: root pages are followed by **minimum x = -1** and **minimum y = -3**.
- Example `-2x² + 4x + 30 = 0`: vertex **maximum x = 1** and **maximum y = 32**.
- The original **CW** additionally displays cubic local extrema when they exist. `x³ - 3x = 0` has a local maximum `(-1, 2)` and local minimum `(1, -2)`. When a cubic has none, a `No Local Max/Min` page appears.
- CW quartic equations display roots without invented vertex pages. ES cubic also does not acquire the CW-only local-extrema sequence.
- After the final root/coordinate page, EXE returns to the coefficient editor with values retained, rather than trapping the user at the last result.

The following are **different concepts**: `min(y)` in **paired-variable Statistics** is the smallest observed y-data value. It was already calculated by `StatisticsTable` and displayed by `StatisticsResultLayout`; the polynomial minimum/maximum is a curve's turning-point coordinate. The v2.5 regression tests verify both and ensure they are not confused.

## Other targeted improvements during the audit

| Area | Source-level change | Boundary |
|---|---|---|
| Blank-base xʸ | `()^()` is generated at the beginning of a line and drawn as an editable base/exponent pair | Text-backed templates, not a full semantic MathIO tree |
| Calculus templates | Nested `intg(f(x),a,b)`, `diff(f(x),point)` and `sigma(f(x),from,to)` are navigable and evaluate numerically | No symbolic indefinite integration or differentiation |
| LCD rendering | Larger expression/result text, left-aligned menus, larger result-page values and statistics rows showing five visible lines | Physical-phone readability and overflow still need screenshots/touch testing |
| CW Spreadsheet invalid references | Relative copied references outside A1–E45 replace invalid coordinate(s) with `?`; evaluating the cell shows `ERROR` | Other firmware-specific spreadsheet errors and memory accounting remain approximate |
| Versioned Android project | Version `2.5.0`, Android 10 (`minSdk 29`), JDK 17 build scripts, existing launcher icon | APK was **not** built or device-tested in this environment |

## Previously labelled “implemented” functions requiring further physical-parity checks

1. **Polynomial equations:** root computations worked while the quadratic vertex pages were missing. This gap is now fixed in code. Complex-root display controls, exact surd results and edge cases with repeated or ill-conditioned roots still need hardware-equivalent verification.
2. **Statistics:** x/y results, summations, sample and population deviations, quartiles and regression formulas exist. All original calculator label order, cutoffs, zero-frequency behavior, precision and app-specific CATALOG restrictions have not been exhaustively validated against physical devices.
3. **MathIO / fractions / powers:** basic templates, nesting and rendering operate, but full object-level selection, placeholder deletion rules, cursor transitions, MathI/MathO exact forms and arbitrarily deep expressions are not firmware-equivalent.
4. **Equation / Inequality:** supported solver screens are interactive, but complete error-message transitions, complex-roots toggle and exact symbolic answers remain partial.
5. **Base-N / TABLE / Distribution:** calculations and LCD tables exist, but every app-specific key label, result view, boundary condition and return path still needs direct comparison.
6. **Spreadsheet:** five-column editor, formulas, Copy/Cut, Fill and Auto Calc are present; exact command byte accounting, formulas with compound invalid references, specific `ERROR` variants, and all paste-state visuals are not finished.
7. **Physical UI:** ES and CW have separate key layouts and SHIFT/ALPHA or VARIABLE controls; some key legends, shortcuts, haptic behavior and portrait/landscape touch targets remain approximate. Screen-reader virtual keys are not yet implemented.
8. **Numerical parity:** double-based numerical methods can differ from original Casio rounding, intermediate precision, numerical integration and root finding. Passing a mathematical test is not a guarantee of an identical firmware display.
9. **CW QR handoff:** **missing**. A standard QR carrying NovaCalc data would not be the same as the original Casio online QR service. This project does not mislabel an offline graph as official handoff.

## Reproducible checks

Run from the project root on a system with Java 17 or later:

```bash
bash scripts/test_engine.sh
bash scripts/check_android_sources_with_stubs.sh
python3 scripts/check_keypad_geometry.py
python3 scripts/check_v24_workflow.py
```

The v2.5 tests include `V25PolynomialParityTest`, `V25MathIOEntryTest` and `V25SpreadsheetReferenceTest`, in addition to all earlier suites. The API-stub compilation proves Java signature consistency only, not an Android Gradle build or runtime behavior.

## Manufacturer references

- Original fx-991CW User's Guide, *High-order Equations from 2nd to 4th Degree*: https://support.casio.com/en/manual/004/fx-570CW_991CW_EN.pdf
- fx-991ES PLUS User's Guide, quadratic solution and vertex results: https://support.casio.com/storage/en/manual/pdf/EN/004/fx-570_991ES_PLUS_EN.pdf
- Original CW spreadsheet relative/absolute references: https://support.casio.com/global/en/calc/manual/fx-570CW_991CW_en/using_calculator_apps/using_spreadsheet.html
- Original CW Statistics menu and paired-variable variables: https://support.casio.com/global/en/calc/manual/fx-570CW_991CW_en/using_calculator_apps/statistical_calculations.html
