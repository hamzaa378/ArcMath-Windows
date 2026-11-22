# NovaCalc v1.5 — physical key workflows

These are the actual key paths implemented in NovaCalc v1.5. Some differ from Casio firmware; items marked **partial** are not exact calculator parity.

## Colored modifiers and secondary legends

- **ES**: SHIFT key gold; ALPHA key pink. SHIFT legends yellow/gold; ALPHA legends pink/red. Select a modifier, then the labeled key once. LCD indicators **S** or **A** show active state.
- **CW**: Gold SHIFT key and gold legends. CW has a dedicated **VARIABLE** list rather than a separate pink ALPHA key. On the CW number block, SHIFT+4=A, 5=B, 6=C, 1=D, 2=E, 3=F, 0=x, .=y, ×10ˣ=z.
- Both: SHIFT then sin/cos/tan enters inverse trig functions. **ES SHIFT+×10ˣ** or **CW SHIFT+7** enters π. CW SHIFT+8 enters e, SHIFT+9 enters i.

## ES mode and memory navigation

**General calculation:** MODE → 1 COMP. For STAT choose MODE → 3, then choose a STAT data type; a row/column editor opens in the LCD. Use arrows to select a cell, type its number, = to commit. **SHIFT → 1** opens the in-STAT menu for results and data operations; choose with arrows or number keys. A Freq column can be switched in the ES SETUP extension menu (changing it clears the current STAT data).

**Store a number:** calculate `2+3=` then `SHIFT → RCL (STO) → (-)` (red **A**). The display confirms A ← 5.

**Recall:** `RCL → (-)` (red **A**) displays A = 5.

**Insert the value into an expression:** `ALPHA → (-)` inserts `a`; add `×2=` to calculate 10. ALPHA follows red labels: `(-)=A`, `°′″=B`, `hyp=C`, `sin=D`, `cos=E`, `tan=F`, `)=X`, `S⇔D=Y`, `M+=M`.

**Angle settings:** `SHIFT → MODE → 3` DEG; `SHIFT → MODE → 4` RAD; `SHIFT → MODE → 5` GRAD.

**Number format:** `SHIFT → MODE → 6 → digit` FIX, `7 → digit` SCI, `8 → 1/2` NORM. `SHIFT → MODE → 1` opens a limited MathO/LineO preview; `2` activates linear expression view. Full editable MathIO is **not** implemented.

**NovaCalc-only settings:** SHIFT → MODE → 9 (`More`) → choose sounds, haptics, memory reset, guide or change calculator style. This is an **extension**, not an original Casio firmware path.

## CW HOME, settings, variables and statistics

**Calculator selection:** launch NovaCalc → choose CW → HOME → select app with arrows → OK/EXE. HOME always returns to the CW app grid. HOME → Statistics → 1-Variable or 2-Variable opens the LCD table. Type one cell at a time, EXE commits and moves down; arrows move horizontally/vertically. TOOLS → results, regression results, frequency and row operations. No comma-separated STAT data entry is required.

**CW variable list:** press VARIABLE in a calculator app, select A–F or x/y/z with arrows, then EXE. Choose insert, store Ans, edit, clear, or save the selected statistics cell. SHIFT-number shortcuts insert variable names directly in calculations and LCD fields. Variables are persisted across launches.

**Settings path:** press SETTINGS within a calculator app → Calc Settings → Angle Unit / Number Format / Input/Output / Statistics (Frequency). Within Number Format choose Fix/Sci/Norm, then a digit. SETTINGS → System Settings → change style, toggle key feedback or open guide. SETTINGS → Reset for memory/settings reset. BACK returns one menu level. SETTINGS on the CW HOME screen opens Get Started instead.

**FORMAT:** press FORMAT to toggle rational/decimal view; SHIFT → FORMAT opens the advanced format menu.

**QR-labelled function:** CW SHIFT → x offers an *offline* plotted function as a NovaCalc alternative; true QR code handoff has not been implemented.

## Remaining differences

Native exact 2D MathIO entry, authentic QR graph handoff, identical physical screen fonts/symbol spacing, every original engineering/base-n menu sequence, complete CW spreadsheet navigation parity and individual screen-reader focus on Canvas keys are not present. Calculus and root results are numerical approximations. Test important results independently.
