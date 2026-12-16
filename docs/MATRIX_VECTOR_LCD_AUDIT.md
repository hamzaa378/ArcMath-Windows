# ArcMath Studio: Matrix and Vector LCD audit

Baseline: the previously delivered LCD Parity Edition. This pass covers the practical CW and ES PLUS Matrix and Vector workflows. It does not replace the Table and Statistics work or change the Advanced and business profile layouts.

| Workflow | Updated behavior |
| --- | --- |
| CW definition | TOOLS from the blank calculation screen goes directly to MatA–D or VctA–D. Existing registers offer Edit or Define New. |
| Matrix and vector editors | Visible cells are bracketed, not presented as a spreadsheet with invented row/column headings. Key presses and mouse clicks agree on the selected cell. EXE or = commits the current value, including the last cell, without closing the editor. Back or AC discards an unfinished draft and leaves committed entries intact. |
| CW Store | TOOLS → Store copies a matrix or vector from its editor or its answer screen. The destination opens in its own editor; changes there do not modify the source or the saved answer. |
| Answers | MatAns and VctAns are selectable, read-only bracket displays with the selected entry at the bottom right. CW vectors use a column; ES PLUS vectors use a row. A result can be used in a subsequent calculation. The CW inverse fixture retains the exact fraction 1/2. |
| ES PLUS Data | SHIFT+4 (Matrix) and SHIFT+5 (Vector) can enter Data while still in an editor, so the calculator can move from editing A to editing B without opening an unrelated screen. |

## Verification

The same 17 focused Swing tests pass **17/17** on this build and **2/17** on the prior LCD Parity JAR. The tests exercise on-screen buttons, menu selection and real Swing rendering, including bracket and pointer alignment at 540×590 and 1040×720. Independent calculations include `[[2,1],[1,1]] × [[2,-1],[-1,2]] = [[3,0],[1,1]]`, the vector example `(1,2)+(3,4)=(4,6)`, inverse fractions, singular inverse recovery, and independent memory copies. The two older physical workflow tests now explicitly exit the editor after the final EXE, following the documented key sequence; their arithmetic assertions remain. The Windows ZIP includes runnable evidence logs and before/after captures. It was built and tested through Swing on Linux. Native Windows and physical hardware, and every remaining submenu beyond this scope, are not certified.

Manufacturer references: [CW Matrix](https://support.casio.com/global/en/calc/manual/fx-570CW_991CW_en/using_calculator_apps/matrix_calculations.html), [CW Vector](https://support.casio.com/global/en/calc/manual/fx-570CW_991CW_en/using_calculator_apps/vector_calculations.html), [ES PLUS Matrix](https://support.casio.com/global/en/calc/manual/fx-570ESPLUS_991ESPLUS_en/using_calculation_modes/matrix.html), and [ES PLUS Vector](https://support.casio.com/global/en/calc/manual/fx-570ESPLUS_991ESPLUS_en/using_calculation_modes/vector_calculations.html). The bundled images are recordings from ArcMath, not Casio's assets.

Extract the Windows ZIP and run `Start_ArcMath.bat` with Java 17 or newer. To regenerate the evidence from source, build the desktop JAR and run `python scripts/test_mode_audit.py --screenshots NEW_FOLDER`. Pass the preceding LCD Parity JAR through `--previous` for the before/after test counts.
