# ArcMath Studio v4.26.21 – Physical menu parity update

Baseline: the delivered v4.26.20 candidate. This is a new, independently packaged candidate; the previous archive remains unchanged.

## Actual differences corrected

| Profile / screen | Previous mismatch | Candidate behavior |
|---|---|---|
| ES SETUP | Multiple arrow presses, desktop list, MthIO submenu stayed open | One down/up changes pages; numbered two-column menu; numeric format prompts and choice completion. |
| ES contrast | Placeholder only | Left/right adjusts modeled LCD contrast; AC exits. |
| ES COMP CALC / SOLVE | Generic middle-of-screen fields and an additional Execute confirmation | Expression above value prompt; direct last equals executes SOLVE; result includes the equation, solution and residual. |
| ES COMP RCL / STO | Fake numbered variable menu and cached Ans | Red-label physical keys select register; typed expression evaluates before STO. |
| ES CLR | Missing physical path | SHIFT 9 → Setup/Memory/All → equals-confirm / AC-cancel. |
| ES CONST / CONV | CONST absent; CONV list numbering wrong and later options unreachable | Two-digit physical code entry; 40 codes each; model-specific conversion ordering and factors. |
| ES hyp | Toggle followed by trig key | Numbered six-function menu, including inverse functions. |
| ES CMPLX | Output-format commands changed persistent settings | Per-expression output-format selection leaves setup unchanged. |
| ES STAT | Editor and calculation menu mixed; Del-A used extra confirmation | Separate editor Type/Data/Edit and calculation command categories; Del-A clears immediately; AC closes nested menu. |
| ES BASE-N | Ten items on one list, later codes inaccessible and required parenthesized prefix | Two numbered pages, direct radix prefix with no added closing parenthesis; official 36 example reproduced. |
| ES EQN | Cursor-driven generic list | Numbered equation-mode selection; only number key chooses equation. |
| ES MATRIX | Dimension choices reversed; secondary stored-register menu | Correct descending dimension order incl. code 4 = 2×3, 5 = 2×2; number selection opens dimension/editor directly. |
| ES VECTOR | Numbered selection already correct | Rechecked two-dimensional entry and SHIFT 5 command flow; common LCD rendering. |
| ES TABLE | Previously corrected prompt flow | Rechecked function and Start route; no new table engine changes. |
| CW STAT | Visible arrows did not always enter nested menus | RIGHT now follows supported paired-STAT and Tools submenu routes. |
| CW MATRIX / VECTOR | Heading overlapped first selection row | Separate heading and touch-aware rows. |
| Scientific LCD | Extra software mode heading / incorrect caret, linear results could use stacked math | Simplified ES indicators and cursor, respects linear output, numbered physical menus. |
| DJ/MJ | Not scientific app menus | Existing physical key, review, memory, overflow, and idle regressions rerun; no redesign of these profiles. |
| Advanced | No matching physical model | Existing extension and layout regressions retained. |

## Evidence
- Targeted live Swing manual-derived menu scenarios: 5/17 baseline, 17/17 candidate. These are deliberately selected scenarios, **not** a percentage of complete device functionality.
- Standard mode-audit runner: 226 live Swing usability assertions and six suites with 19 + 21 + 24 + 17 + 22 + 17 = 120 passing scenarios, zero failures.
- HF10: 6/6 programs, including 395 model, 163 geometry, 493 skin, 226 usability, 220 commercial checks and 19 visual/output trials. Some coverage overlaps with the previous runner; do not add them as independent tests.
- Responsive regression: 948 assertions.
- Java build self-test passes. Java 17 target; Linux headless Swing with actual components and synthetic pointer/key-cap events. No physical calculator, native Windows, real monitor DPI, or complete pixel-level verification.
- Screenshots and test logs are included in the consolidated candidate.

## Remaining equivalence work
- ES DRG input still needs physical postfix behavior; scientific constants use the existing modern CODATA values rather than validated 2014 firmware values and display numeric forms. CONST/CONV structured editor context coverage and mixed-base hexadecimal letter entry from other radix modes need additional tests. CONST/CONV codes verified through the scalar examples, not all 80 entries independently.
- CALC/SOLVE display and menu behavior are materially improved, not an exact firmware reproduction. Numeric no-solution continuation, cursor movement, receipt of format commands inside multi-statements, mode-specific menus and every alternate key remain to be compared.
- CW app-specific Catalog, Tools, all setting-dependent menus, QR interoperability, and every nested menu remain distinct equivalence tasks. The broader regression covers the app routes and selected calculations, not every submenu. DJ/MJ physical timing and LCD segment shapes are not hardware-verified.
- Windows scaling needs native testing before claiming full parity. Advanced is an ArcMath extension; it has no physical counterpart.

## Primary references (model-specific official Casio guides)
- [ES PLUS 2nd edition setup](https://support.casio.com/global/en/calc/manual/fx-570ESPLUS_991ESPLUS_en/calculation_calculator/configuring_calculator.html)
- [ES CALC](https://support.casio.com/global/en/calc/manual/fx-570ESPLUS_991ESPLUS_en/function_calculations/using_CALC.html), [ES SOLVE](https://support.casio.com/global/en/calc/manual/fx-570ESPLUS_991ESPLUS_en/function_calculations/using_SOLVE.html)
- [ES Statistics](https://support.casio.com/global/en/calc/manual/fx-570ESPLUS_991ESPLUS_en/using_calculation_modes/stat.html), [ES Base-N](https://support.casio.com/global/en/calc/manual/fx-570ESPLUS_991ESPLUS_en/using_calculation_modes/base-n_calculations.html)
- [ES Matrix](https://support.casio.com/global/en/calc/manual/fx-570ESPLUS_991ESPLUS_en/using_calculation_modes/matrix.html), [ES Vector](https://support.casio.com/global/en/calc/manual/fx-570ESPLUS_991ESPLUS_en/using_calculation_modes/vector_calculations.html)
- [ES constants](https://support.casio.com/global/en/calc/manual/fx-570ESPLUS_991ESPLUS_en/function_calculations/scientific_constants.html), [ES conversions](https://support.casio.com/global/en/calc/manual/fx-570ESPLUS_991ESPLUS_en/function_calculations/metric_conversion.html)
- [CW Statistics](https://support.casio.com/global/en/calc/manual/fx-570CW_991CW_en/using_calculator_apps/statistical_calculations.html), [CW Settings](https://support.casio.com/global/en/calc/manual/fx-570CW_991CW_en/calculator_apps_and_menus/using_the_settings_menu.html)

Rebuild: `bash scripts/build_desktop.sh` or Windows PowerShell build script. Run `python scripts/test_mode_audit.py`, `python scripts/test_hf10.py`, and `bash scripts/test_responsive_desktop.sh`.
