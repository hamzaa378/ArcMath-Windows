# Fullscreen ES / CW keypad guide (v1.4)

There is no bottom toolbar. A single calculator body fills the available Android screen, including in landscape. Android's system bars are hidden temporarily while the calculator is in use and can reappear on system gestures. Use the keys on the calculator to navigate.

## First launch and profile selection

Every cold launch shows a full-screen chooser for ES or CW. Selecting CW opens the physical-style HOME grid. Gold secondary legends are displayed within the actual keys. ES SHIFT + ×10ˣ or CW SHIFT + 7 enters π; SHIFT + tan enters tan⁻¹ on both profiles.

## Change calculator profile

ES: `SHIFT` → `MODE` (SETUP) → **Change calculator style** → Modern CW.

CW: `SETTINGS` → **Change calculator style** → Classic ES.

The last profile is stored locally but the next cold launch still asks you to choose. It preserves the expression, Ans, memories, angle settings, and matrix/vector registers. Both profiles use the same math engine but have distinct key arrangements.

## ES profile

The ES layout places SHIFT/ALPHA near the circular REPLAY arrows, MODE and ON at the top of the keypad, the white scientific keys below, and a four-row white numeric block ending in `=`. SHIFT exposes yellow secondary actions, ALPHA exposes pink variables. `MODE` displays eight apps on the LCD; press a number from `1` to `8`. `SHIFT`+`log□` opens the function catalog; `SHIFT`+`9` opens the guide; `SHIFT`+`7` constants; `SHIFT`+`8` conversions. `SHIFT`+`MODE` opens setup.

## CW profile

The CW layout uses a dark body, rounded keys and a cursor/OK navigation pad. `HOME` displays six app tiles per LCD page, three pages in total. Use arrows and `OK/EXE`, or tap an app tile. The 13 apps are Calculate, Statistics, Distribution, Spreadsheet, Table, Equation, Inequality, Complex, Base-N, Matrix, Vector, Ratio and Math Box.

CW has `SETTINGS`, `VARIABLE`, `FUNCTION`, `CATALOG`, `TOOLS`, `FORMAT`, and `EXE` keys. `SETTINGS` changes degrees/radians, number format and original calculator preferences; `VARIABLE` manages memory; `FUNCTION` manages f(x) and g(x); `CATALOG` opens the app-specific function list; `TOOLS` opens the current app's functions; `FORMAT` provides eligible result conversions **after** a calculation; `EXE` evaluates an expression. Optional NovaCalc-specific features are available by long-pressing the unmarked black brand/header bar for 0.75 seconds, not inside the simulated physical CATALOG/TOOLS/SETTINGS menus.

### Practical examples

1. **Calculate**: `2 + 3 × 4 EXE` → 14. 
2. **Inverse Normal**: HOME → Distribution → Inverse Normal. Enter area 0.975, μ=0, σ=1 → approximately 1.959964.
3. **Inequality**: HOME → Inequality. Enter coefficients `1,0,-1` and `>=` → x≤−1 or x≥1. For NovaCalc-only graphics, long-press the dark header → NovaCalc: Math Box extras → Number line.
4. **Ratio**: HOME → Ratio → A:B=X:D, enter 2,3,9 → X=6.
5. **Spreadsheet**: HOME → Spreadsheet; use the four arrow keys to focus A1, B1 etc. Enter `2` in A1, press EXE at A2 and enter `=A1*3`. A2 evaluates to 6. The NovaCalc header-long-press extras provide relative Copy/Fill; 5 columns ×45 rows exist, at most 170 nonempty cells.
6. **Math Box**: HOME → Math Box → Dice Roll (1–3 dice, 1–250 trials); NovaCalc-only Unit Circle and Number Line visualization are located in header-long-press extras; neither is a native fx-991CW Math Box item.
7. **f(x) plot**: long-press the black header → NovaCalc: CALC/Graph extras → Offline graph; enter formula and range. Results display directly in the LCD and do not require QR scanning or network access.
8. **Function memory**: FUNCTION → Set f(x) to `x^2+1`; evaluate f(3) to obtain 10. TABLE can reuse the saved functions.
9. **Prime factors**: long-press header → NovaCalc: CALC/Graph extras → Prime factorization; 360 yields `2^3 × 3^2 × 5`.

## LCD-only function interaction

All routine math operation pickers and input forms use the calculator LCD: arrows navigate choices/fields, EXE or = advances and calculates, DEL edits, AC clears a field, and CATALOG inserts expression tokens. Matrix rows can be written with commas and semicolons; CATALOG provides matrix register names, spreadsheet functions and number-base names. Android native dialogs are retained only for the optional accessible-key fallback and HTML help.

## Screen sizing and accessibility

Portrait and landscape use independent drawn keypad geometry. Keys and their touch rectangles scale with the available view on both axes to fill it; no external control strip or scroll container reduces the height. Small devices may have smaller than ideal buttons: manual usability testing remains mandatory. For long results, tap the LCD. The SETUP accessible native-keypad mode offers focusable Android buttons for TalkBack; the drawn physical keys still lack individual TalkBack virtual nodes.

## Accuracy and parity

NovaCalc is not Casio firmware. Full mathematical two-dimensional editing, QR graph handoff, full original SHIFT legend and key-sequence parity, exact equation/matrix/key wizard sequences, and some advanced display behaviors remain incomplete. Formula sampling, numerical derivatives/integrals and root solving are approximate. See the 307-entry function-by-function audit for explicit implementation statuses.
