# ArcMath Studio: physical LCD parity audit

This revision starts from the previously delivered Mode Audit JAR. It targets the real fx-991CW and fx-991ES PLUS (2nd edition) Table and Statistics workflows, with an adjacent CW Spreadsheet check. Advanced and business profiles are separate; their interfaces were not redesigned in this pass.

## What the physical references changed

| Screen / action | Corrected behavior |
| --- | --- |
| CW Table, blank or populated | Four visible rows, fixed-width left-packed columns, higher-contrast vertical rails from headings through all visible rows, and the selected value at the right of the bottom line. Tested blank, f-only, g-only, and dual layouts. The original Casio uses vertical dividers, not full spreadsheet-style horizontal boxes. |
| CW Table x input | Type into the selected x position. The edit line stays at the bottom of the same table; arrows edit the draft; EXE commits and recalculates the row. AC/BACK cancel a live draft and an invalid draft leaves the stored data untouched. An ordinary LCD click selects a cell; deliberately clicking the same x cell again edits it inline without opening another menu. |
| CW Table stepping and retention | With a preceding x, EXE/+ add Step and minus subtracts it; without a preceding x those keys do not open another editor. A displayed FIX value is not reused as the numerical input or saved to a register in place of the raw result. The viewport scrolls only when selection crosses its edge. |
| CW Table settings | Function and Range remain genuine separate actions. The Table Range form scrolls to the Execute row. f(x)/g(x) registration goes back to the table and updates applicable rows. |
| ES PLUS Table | Entry starts with a blank f(X) prompt, then Start, End, and Step. Its read-only result has three visible rows and three narrow rails. AC returns to the existing function. |
| CW Statistics editor | Four visible rows with vertical rails, no fabricated screen title. Unused frequency cells are blank; a populated observation defaults to Freq=1, and an unentered paired value displays zero. VARIABLE opens Store for the selected observation; CATALOG does not substitute for VARIABLE. |
| ES PLUS STAT | Three editor rows and a two-column, numbered Type/STAT command menu. Click positions use the same layout as the drawn items. |
| CW Statistics results | Values sit immediately after their equals signs in six-line pages, not against the far-right edge. UP/DOWN and Page Up/Down show whole pages; a partial final page is not backfilled with previous lines. Regression formula and coefficients use the manual's separate indented layout. Clicking a result row no longer opens a made-up detail screen; Ctrl+L remains available for full text. |
| CW Statistics Calc | An idle screen identifies the statistics model at bottom right. When calculating successive commands, the most recent two answers occupy different rows. Catalog uses inline ŷ, x̂, x̂₁/x̂₂, and →t commands in the relevant context. No disjoint Estimate or Standardize form interrupts the expression. |
| CW Spreadsheet | In-cell draft remains on the grid. Shift+opening parenthesis enters the formula equals sign. Mouse targeting follows the same gutter width as the painted columns, and Cut & Paste is listed before Copy & Paste. |

## Verification

- The same **24** screen, key-sequence, arithmetic, and pointer cases scored **4/24** on the prior build and **24/24** here. The suite checks actual Swing pixels for rails and Statistics placement, not only state strings. Rails were checked at 540×590 and 1040×720. Other tests include the manual’s weighted data and full page sequence plus f/g results, independent formula entry, and selected values.
- Of 19 additional regression suites, 14 pass. Three older suites explicitly require the superseded Android-style Statistics behavior: CATALOG as Store (V4243), a separate statistics Normal form (V4268), or seven results-editor rows and tap-to-detail (V4271). The assertions have been preserved as historical evidence. V4270 and V4278 already failed on the previous JAR, for a separate x-value editor and error recovery, respectively. See the result log, not a claim of a clean historical test run.
- See the preview for before/after Java Swing captures of the same examples. Casio reference images were reviewed separately and are not bundled. These are Linux Swing tests, not native Windows or tests on physical hardware. This is not an exhaustive firmware or all-command submenu parity claim; detailed comparison in this release focused on all Table display types and the documented Statistics and adjacent Spreadsheet paths listed above. Native DPI/input and behavior outside those paths remain separate verification work.

## Primary references and corroboration

- [Original fx-991CW Table](https://support.casio.com/global/en/calc/manual/fx-570CW_991CW_en/using_calculator_apps/creating_a_number_table.html), including published LCD images `using_calc04_disp01.png` and `using_calc04_disp05.png`.
- [Original fx-991CW Statistics](https://support.casio.com/global/en/calc/manual/fx-570CW_991CW_en/using_calculator_apps/statistical_calculations.html), including LCD images `using_calc01_disp01.png`, `disp17`, `disp18`, `disp22`, `disp27`, and `disp36` in the same image series.
- [Casio CW UK Table documentation](https://www.casio.com/content/dam/casio/global/support/manuals/calculators/pdf/2022/f/fx-991CW%2BUK_EN.pdf), used as supplemental clarification for x receiving the configured end value. UK+ defaults are not substituted for those of the original model.
- [fx-991ES PLUS Table](https://support.casio.com/global/en/calc/manual/fx-570ESPLUS_991ESPLUS_en/using_calculation_modes/creating_number.html) and [STAT](https://support.casio.com/global/en/calc/manual/fx-570ESPLUS_991ESPLUS_en/using_calculation_modes/stat.html), including LCD images `TABLE_4.png`, `img36.png`, `img38.png`, `img40.png`, and `img41.png`.
- [fx-991CW Spreadsheet](https://support.casio.com/global/en/calc/manual/fx-570CW_991CW_en/using_calculator_apps/using_spreadsheet.html).
- [Community Table example](https://www.reddit.com/r/calculators/comments/1w70xs8/cant_solve_2_variable_equation_if_i_know_1_in_the/) corroborates typing directly into the x column; the official screenshots control the rendering. Video listings were consulted for discovery; no video playback is used as verification evidence.

## Run it

Extract the Windows package and double-click `Start_ArcMath.bat` with Java 17+. For source tests, rebuild with the repository's Windows or Linux build script, then run `python scripts/test_mode_audit.py`. Add `--previous PATH_TO_PREVIOUS_JAR` and `--screenshots PATH` to compare the previous binary and capture current screens.
