# NovaCalc v4.3 — AST and CW mode-screen development

**Baseline:** v4.2 source with the in-progress v4.3 AST, exact-result and Ratio/Equation patches preserved. **Scope:** the original fx-991ES and fx-991CW profiles, excluding the requested QR and accessibility work. NovaCalc is an independent application and is not certified as a pixel-perfect Casio emulator.

## Changes in this release

### MathIO

- Retained AST editing and direct numerical evaluation continue to be the primary MathI path for supported constructs.
- Unfinished ordinary function calls and parenthesized groups such as `sin(30`, `pow(2,3`, `2(3+4` are now first-class incomplete AST nodes. Their serialization remains exactly what was entered; the missing closing delimiter is implicit **only at evaluation**, not inserted into source text.
- Nested parentheses and comma-delimited function arguments retain tree structure; a depth-aware separator scan avoids splitting nested argument lists.
- Source and UI tests cover editing an unfinished function, undo/redo, and direct evaluation without expression-string fallback for seven examples. Truly incomplete arguments still raise errors.
- Preserved v4.3 AST caret navigation, exact symbolic operations including GCD/LCM/MOD and radical rationalization, and numeric differential tests from the in-progress baseline.

### CW Ratio / Equation / Inequality

- Continued physical-style three-coefficient Ratio editor with separate `A:B=X:D` and `A:B=C:X` expressions. Exact rational Ratio output is derived only from literal decimal input.
- Simultaneous/Polynomial coefficient entry is shown as mathematical equations rather than a spreadsheet. Signed terms now display a subtraction sign instead of a misleading `+-` sequence.
- Added exact rational Gaussian elimination **for display** in 2/3/4-unknown simultaneous equations when every coefficient is a literal decimal and the derived exact answer agrees with the numeric engine. Otherwise the numeric result is preserved; singular cases use the existing solver.
- Inequality now uses an expression-style coefficient editor showing the chosen `>`, `<`, `≥`, or `≤` orientation on the LCD, with the same navigation and reset path as before.

### CW Matrix / Vector

- The Matrix and Vector entry screens draw bracketed coefficient/register values rather than reusing the spreadsheet-style grid. Selected values remain visibly highlighted.
- Created `CwModeEditorLayout` as a single geometry contract for the rendered cell centers and LCD tap-selection targets for 1–4 rows and columns.
- Physical app rules remain: Matrix and Vector launch to calculation mode; VARIABLE opens the register list; named registers are retained according to existing reset/app-switch rules.

## Expanded all-app audit

| Original CW app | v4.3 source status | Coverage / still to verify |
|---|---|---|
| Calculate | Existing MathIO plus unfinished-function AST support | Math output and hardware cursor behavior pending on device |
| Statistics | Existing frequency, regression and result pages | Entry and HOME smoke; screenshot/precision audit pending |
| Distribution | Existing seven distribution paths and List/Variable | List entry, retention and error tests inherited; visual matching pending |
| Spreadsheet | Existing A1:E45 formulas and edit tools | App entry and HOME smoke; exact firmware formula edge cases pending |
| Table | Existing f/g table plus optional extension rows | App entry and HOME smoke; regeneration/retention tests inherited |
| Equation | Simul, Polynomial and Solver | Improved equation visual renderer, exact rational solutions, result pages |
| Inequality | Degree, sign, coefficients, results | Sign now displayed in expression editor, BACK path tested |
| Complex | Existing complex entry and results | Entry and HOME smoke; exact hardware formatting pending |
| Base-N | Existing four bases, bit logic, tagged operands | FORMAT radix cycle plus entry/HOME smoke; edge displays pending |
| Matrix | 1–4-dimensional registers and arithmetic | Bracketed editor, common hit geometry, navigation tested |
| Vector | 2D/3D registers and arithmetic | Bracketed editor, common hit geometry, navigation tested |
| Ratio | Both ratio forms | Equation-style coefficient editor, reset, exact display, errors |
| Math Box | Existing dice/coin/number-line/circle implementation | Entry and HOME smoke; physical graphic parity pending |

**The 13-app smoke test checks entry/return paths, not every combination within those apps.** Earlier key replay suites still cover thousands of nested menu paths. Actual pixel or firmware equivalence has not been established.

## Verification and boundaries

Source-level tests completed: inherited engine, v4.3 AST, ratio/equation UI, incomplete-group AST (32 assertions), expanded CW mode and geometry (273 assertions), retained UI key-dispatch replays (3,598), Android UI compilation against local API signature stubs, and legacy static contracts. Run `bash scripts/test_engine.sh` and `bash scripts/test_ui_paths.sh` on a host with JDK 17+.

Not performed here: Android SDK/Gradle `assembleDebug`, emulator/phone install, real finger-based touch accuracy, screen comparisons with physical original fx-991ES/fx-991CW, and all physical numerical precision boundary tests. An installed Android SDK plus a working Windows build and physical reference units are required.

## Known gaps

- Some older calculator modes still invoke the compatibility expression parser; the full MathIO document is not yet a general symbolic algebra system.
- Mathematical editor source offsets, displayed glyph sizing, auto parentheses and original hardware overflow/error location still need exhaustive device comparison.
- Named Matrix/Vector operator result screens and some context-specific CATALOG/TOOLS menu hierarchy differ from firmware.
- Per-mode numerical precision and edge-case errors are not certified. QR and accessibility remain out of scope by request.

## Official reference

- fx-991CW and fx-570CW official manual: https://support.casio.com/global/en/calc/manual/fx-570CW_991CW_en/
- fx-991ES and fx-570ES official manual: https://www.casio.com/content/dam/casio/global/support/manuals/calculators/pdf/004-en/f/fx-115ES_991ES_EN.pdf
