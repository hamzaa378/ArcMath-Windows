# ArcMath Studio: calculator mode and LCD audit

Edition: Mode Audit, based on the previously shipped Desktop Display Audit build. The target physical models are the original **fx-991CW**, **fx-991ES PLUS (2nd edition)**, **DJ-120D** and **MJ-12D**. Advanced is an ArcMath extension, not a Casio profile.

## What changed

| Workflow | What to try | Expected result |
| --- | --- | --- |
| CW Statistics | HOME → Statistics → 1-Variable. Use TOOLS → Frequency → On. Enter x = 1, 2, 5 and Freq = 1, 2, 1; EXE → 1-Var Results. | n = 4, x̄ = 2.5, σx = 1.5, sx ≈ 1.73205, Q1 = 1.5, Med = 2, Q3 = 3.5. Results use aligned labels and right-aligned values. In Statistics Calc, TOOLS → Results returns via BACK without discarding the draft. |
| Classic STAT | MODE 3 → 1. Enter 2, 4 with =. Press AC, enter 2+, then SHIFT 1 → Var → x̄ → =. | The selected statistic is inserted into the existing expression. LCD shows 2+x̄ at the upper left and 5 at the lower right. Frequency SETUP changes rebuild the active editor. Switching between paired regression models retains paired data; changing to 1-VAR resets it. |
| Classic Equation | MODE 5 → 1. Enter 1, 2, 3 / 2, 3, 4, confirming every coefficient with =. | The last = commits the last coefficient. A separate = displays X = −1. The next = displays Y = 2. The next = goes back to the unchanged coefficients. |
| Scientific polynomial | CW Equation → Polynomial → degree 2; enter 1, 0, −2. Classic EQN → quadratic; enter 1, 1, 3/4. | CW real roots get exact surds in natural output. Classic shows the exact fractional complex roots in conjugate order for the documented example. Physical results are paged, with a short label on the left and result at the lower right. CW Polynomial TOOLS can disable complex roots. |
| CW Table | Define f(x)=1000x, set FIX 2, generate x = 0.001 through 0.003 in steps of 0.001. Redefine f(x)=2000x. | The first x displays as 0.00 but is stored as 0.001, so f(x) changes from 1.00 to 2.00. Definition entry is separate from the range and result table. f(x)=1/(x−1) is accepted; x=1 shows Math ERROR without discarding valid adjacent rows. |
| Classic Table | MODE 7 → f(x)=X²+1/2 → Start −1, End 1, Step 0.5, pressing = at every prompt. | The table is read-only, with five rows. Press AC to return to f(x). Value prompts, function input, and table output use separate LCD layouts. |
| CW Distribution | HOME → Distribution → Normal PD, x=0, μ=0, σ=1. Advance to Execute. | The parameter screen keeps labels on the left and values on the right, with a separate Execute row. P = 0.3989422804 appears on the answer screen. |

## Capacity and memory checks

- **Statistics rows:** CW: 160 (x), 80 (x and y or x and Freq), 53 (x, y, Freq). ES PLUS: 80, 40, and 26, respectively.
- **Number Table:** CW 45 rows with one function or 30 with two; ES PLUS 30 rows with one function. The cap and the first rejected oversized range were tested.
- **Scientific overflow:** The physical exponent range is bounded above by ±9.999999999 × 10⁹⁹. The audit enters 10⁹⁹ and then attempts 10⁹⁹ × 10, verifying Math ERROR and unchanged Ans on both profiles. Advanced retains its separate larger numeric range. Per-function intermediate range and every underflow case are not asserted.
- **Business:** 12 digits and 150 review steps for the non-Plus profiles. Arithmetic continues beyond review capacity; the audit verifies a 156-term result, a 150-line review ledger, and 13-digit arithmetic overflow. M+ memory and Grand Total stay separate; AC clears the entry and review ledger, not independent memory. Rear reset clears both registers.
- **CW Spreadsheet:** 45 × 5 addresses, 1,700 bytes shared and a 49-byte edit limit. Constants cost 14 bytes (121 full constants fit, with six bytes left); formulas cost their input bytes plus 15. The test rejects a 122nd constant without modifying prior cells. TOOLS → Available Memory shows remaining bytes, not a misleading cell count.
- **Replay versus input bytes:** ES PLUS documents approximately 200 bytes for recent replay and a 99-byte expression-input limit. Replay accounting in ArcMath is an approximation; the 99-byte firmware token budget is not fully emulated or claimed. CW replay and memory timing are likewise not firmware-identical.

## Evidence and coverage

The same independent Swing audit passes **21/21** on the Mode Audit build versus **9/21** on the previous Display Audit build. A separate run of 16 selected regressions passed, including the prior artwork/formatting suite, all 13 CW and 8 ES mode entry routes at three desktop sizes, commercial keypad/memory, Statistics and Table Catalog, coefficient editor, Advanced workflows and graph checks. The portable bundle includes the revised screenshots and before/after logs. The modes not listed above were covered by the existing mode-entry and selected regression cases, not every command in every submenu.

Tests ran on Linux using real Swing components offscreen. These results do not establish pixel-for-pixel parity, round-off parity for all numerical routines, Windows-native DPI/input behavior, or a complete physical-device submenu audit. Some older suites still fail on both builds (e.g. V4278 error-recovery expectation, historical Table modal-routing expectations); they are not represented as passing. Advanced tools retain their own workflows.

## Casio references

- [fx-991CW manual and app index](https://support.casio.com/global/en/calc/manual/fx-570CW_991CW_en/index.html)
- [CW Statistics](https://support.casio.com/global/en/calc/manual/fx-570CW_991CW_en/using_calculator_apps/statistical_calculations.html)
- [ES PLUS Statistics](https://support.casio.com/global/en/calc/manual/fx-570ESPLUS_991ESPLUS_en/using_calculation_modes/stat.html)
- [CW Equation](https://support.casio.com/global/en/calc/manual/fx-570CW_991CW_en/using_calculator_apps/equation_calculations.html)
- [ES PLUS Equation](https://support.casio.com/global/en/calc/manual/fx-570ESPLUS_991ESPLUS_en/using_calculation_modes/equation_calculations.html)
- [CW Table](https://support.casio.com/global/en/calc/manual/fx-570CW_991CW_en/using_calculator_apps/creating_a_number_table.html)
- [ES PLUS Table](https://support.casio.com/global/en/calc/manual/fx-570ESPLUS_991ESPLUS_en/using_calculation_modes/creating_number.html)
- [CW Distribution](https://support.casio.com/global/en/calc/manual/fx-570CW_991CW_en/using_calculator_apps/distribution_calculations.html)
- [CW Spreadsheet](https://support.casio.com/global/en/calc/manual/fx-570CW_991CW_en/using_calculator_apps/using_spreadsheet.html) and [CW error limits](https://support.casio.com/global/en/calc/manual/fx-570CW_991CW_en/technical_information/errors.html)
- [CW scientific range](https://support.casio.com/global/en/calc/manual/fx-570CW_991CW_en/technical_information/calculation_ranges.html), [ES PLUS range](https://support.casio.com/global/en/calc/manual/fx-570ESPLUS_991ESPLUS_en/technical_informatoin/calculation_ranges.html), [ES input rules](https://support.casio.com/global/en/calc/manual/fx-570ESPLUS_991ESPLUS_en/inputting_expressions_values/basic_input_rules.html) and [ES replay](https://support.casio.com/global/en/calc/manual/fx-570ESPLUS_991ESPLUS_en/basic_calculations/calculation_history.html)
- [DJ-120D](https://www.casio.com/in/basic-calculators/product.DJ-120D/) and [MJ-12D](https://www.casio.com/in/basic-calculators/product.MJ-12D/) specifications. Casio India's feature section identifies the original models as 150-step units; do not substitute the Plus models' 300-step specs.

## Reproduce

From source root, use a full JDK 17+ and build with `bash scripts/build_desktop.sh` or `powershell -ExecutionPolicy Bypass -File scripts/build_desktop.ps1`. Then run `python scripts/test_mode_audit.py`. Use `--previous path/to/previous.jar` for a before/after comparison. For the portable Windows ZIP, extract it and launch `Start_ArcMath.bat` using Java 17+.
