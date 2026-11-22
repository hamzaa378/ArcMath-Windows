# NovaCalc 1.4 Physical Keys and On-Screen Interaction

## Selecting the calculator

On every cold launch you get two large options on the fullscreen app: **Classic ES** and **Modern CW**. Tap one. The ES app opens the COMP display, and the CW profile opens its HOME app grid. The original screen behind the chooser is replaced by your selection; no bottom toolbars are used.

You can switch later without leaving the calculator: `ES SHIFT` → `MODE` → arrow to **Change calculator style** → `=`; or `CW SHIFT` → `HOME`. CW `SETTINGS` also has **Change calculator style**.

## Important SHIFT legends

| ES key | SHIFT function | CW key | SHIFT function |
|---|---|---|---|
| sin | sin⁻¹ | sin | sin⁻¹ |
| cos | cos⁻¹ | cos | cos⁻¹ |
| tan | tan⁻¹ | tan | tan⁻¹ |
| ×10ˣ | π | 7 | π |
| ln | eˣ | 8 | e (`exp(1)`) |
| log | 10ˣ | log | 10ˣ |
| √ | cube root | √ | cube root |
| x² | x³ | x² | x³ |
| xʸ | nth root | xʸ | nth root |
| log□ | function catalog | log□ | ln |
| 7 | constants | 9 | i |
| 8 | conversions | HOME | choose style |
| MODE | settings | SETTINGS | choose style |

Gold labels are inside the upper part of each key so they remain visible even on compact screens. Pink labels represent ES ALPHA variables. Tap SHIFT once, then the desired key.

### Test the shifted trigonometric functions

1. Choose **ES** or **CW**.
2. In DEG mode, press `SHIFT` → `tan` → `1` → `)` → `=`/`EXE`. The expression is `atan(1)` and the answer should be **45**.
3. Press `AC`, then `SHIFT` → `sin` → `0` → `.` → `5` → `)` → `=`/`EXE` to get **30**.
4. Press `AC`, then insert π: **ES SHIFT + ×10ˣ**, or **CW SHIFT + 7**. `π` should appear in the expression. For example, `2×π` equals roughly **6.283185307**.
5. `hyp` → `sin` enters `sinh(`; `hyp` → `SHIFT` → `sin` enters `asinh(`.

### LCD menus

`MODE` on ES displays eight scientific modes. `HOME` on CW shows 13 applications. CW `CATALOG` and `TOOLS`, and ES `SHIFT + log□`, open command menus in the LCD. Select items with up/down, confirm with `=` or `EXE`/center OK, or tap a visible item. `AC`/BACK cancels. Long menus scroll as the selection moves.

### Editing an operation without leaving the calculator

For example, to solve two linear equations on ES:

1. `MODE` → `5` for EQN, choose **2 unknowns**.
2. The LCD shows `Equation 1` and default comma-separated coefficients. Press `AC` to clear the field, then enter `2,1,5`. To type a comma, use `SHIFT` + `)` (or ES `SHIFT + log□` → CATALOG token comma).
3. Press `=` to move to Equation 2; enter `1,-1,1`.
4. Press `=` to solve. The resulting coefficients correspond to `2x+y=5` and `x-y=1`, so `x=2` and `y=1`.

Each input field is drawn inside the LCD. LEFT and RIGHT move the cursor, UP and DOWN move through fields, DEL removes a character, and AC clears the current field. The final `=`/EXE evaluates.

**Function names/letters/text entries**: While editing, CW `CATALOG` and ES `SHIFT + log□` open a token menu containing variable names, constants, parentheses, comma, arithmetic signs, `sin(`, `cos(`, `ln(`, `BIN`, `OCT`, `DEC`, `HEX`, `FIX`, `SCI`, `NORM1`, `NORM2`, semicolon, `MatA`/`MatB`/`MatC`, `VctA`/`VctB`/`VctC`, and spreadsheet formulas such as `SUM(`. Choose a token with arrows and EXE. This avoids an Android phone keyboard for mathematical inputs.

**Leaving a calculation field**: CW `BACK` or ES `ON` cancels. CW `HOME` returns to the HOME grid. Tapping the LCD outside a special mode opens an on-screen result/detail view navigated using the calculator arrows.

## What is not a physical-firmware replica yet

Editable stacked fractions, multi-level root/exponent templates, every original ES/CW key sequence, the CW QR graph handoff, and screen-reader focus for each drawn Canvas key are not complete. Numerical solvers, calculus, and charting require independent validation for precision-critical tasks. The app runs on Android 10+ by manifest setting, but individual phone sizes and Android releases remain to be tested.
