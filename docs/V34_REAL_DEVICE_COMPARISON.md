# v3.4 — Physical device and Android acceptance matrix

**Status: Not yet performed.** This procedure is for comparing NovaCalc v3.4 with two actual **original** calculator devices, fx-991ES and fx-991CW. It is not evidence that the authoring environment had physical access to them. Do not substitute fx-991ES PLUS or fx-991CW+ observations for the original models.

## Prepare evidence

1. Build v3.4 on Windows; record the `assembleDebug` exit status and APK SHA-256. Install the newly built APK on Android 10+.
2. Photograph or record the same key sequences on the original physical calculator and on NovaCalc. Capture each page after key presses, including display text, selection, scroll indicators, soft error, and response to BACK, AC and arrows.
3. Compare a portrait phone and a landscape device, different Android font scales, yellow legends, HOME icons, glyphs for fractions/surd/integral and the right-chevron only on submenus. A source geometry pass cannot establish physical-key artwork fidelity.
4. Run original ES and CW separately. Some paths below are unique to one model. For a discrepancy, record **physical sequence, physical display, NovaCalc display, expected physical behavior, screen size, screenshot/log, severity**.
5. The generated `V34_UI_SOURCE_PATH_REPLAY.csv` enumerates most deterministic source menu-selection traces to six levels. The CSV is *not* a log of a physical device.

## Manual test cases

| ID | Profile | Exact key path / action | Physical-calculator acceptance criterion | Actual device result |
|---|---|---|---|---|
| CW-01 | CW | HOME while HOME visible | Remains on HOME app screen | NOT TESTED |
| CW-02 | CW | HOME → Calculate → EXE → SETTINGS | Four groups: Calc Settings, System Settings, Reset, Get Started | NOT TESTED |
| CW-03 | CW | HOME screen → SETTINGS | Displays Get Started, not ordinary SETTINGS | NOT TESTED |
| CW-04 | CW | SETTINGS → Calc Settings → Input/Output | MathI/MathO, MathI/DecimalO, LineI/LineO, LineI/DecimalO | NOT TESTED |
| CW-05 | CW | SETTINGS → Calc Settings → Angle Unit → Radian | Returns to Calc Settings after selection, preserves highlight | NOT TESTED |
| CW-06 | CW | SETTINGS → Calc Settings → Number Format → Fix | Numeric Fix 0–9 submenu | NOT TESTED |
| CW-07 | CW | SETTINGS → Calc Settings → Number Format → Sci | Numeric Sci 1–10 submenu | NOT TESTED |
| CW-08 | CW | SETTINGS → Calc Settings → Number Format → Norm | Norm 1 and Norm 2 | NOT TESTED |
| CW-09 | CW | SETTINGS → System Settings | Contrast, Auto Power Off, MultiLine Font; separately labelled NovaCalc extensions | NOT TESTED |
| CW-10 | CW | SETTINGS → Reset | Settings & Data, Variable Memory, Initialize All (verify data-retention rules) | NOT TESTED |
| CW-11 | CW | CATALOG → Func Analysis using RIGHT | Enters real submenu, BACK or LEFT restores parent highlight | NOT TESTED |
| CW-12 | CW | CATALOG → Sci Constants | Six original categories with selectable constants | NOT TESTED |
| CW-13 | CW | CATALOG → Unit Conversions | Original category navigation; compare expression/unit formatting | NOT TESTED |
| CW-14 | CW | FUNCTION → Define f(x) | Definition editor; inside editor FUNCTION offers g(x) only | NOT TESTED |
| CW-15 | CW | FUNCTION → Define g(x) | Definition editor; inside editor FUNCTION offers f(x) only | NOT TESTED |
| CW-16 | CW | HOME → Table → EXE → TOOLS | Define f(x)/g(x), Table Range, Table Type, Edit, Recalculate | NOT TESTED |
| CW-17 | CW | Table → TOOLS → Table Type | Paired f/g default, single f or g; native 30/45-row limits | NOT TESTED |
| CW-18 | CW | Table → TOOLS → Table Range | Start → End → Step → Execute | NOT TESTED |
| CW-19 | CW | Table → TOOLS → Edit | Insert Row and Delete All; DEL on selected row deletes it | NOT TESTED |
| CW-20 | CW | Table with defined f/g → edit x-cell | Recomputes appropriate cells; changing Table Type clears data | NOT TESTED |
| CW-21 | CW | HOME → Equation → Simul Equation → 3 Unknowns | Coefficient grid; AC resets all coefficients to zero | NOT TESTED |
| CW-22 | CW | Equation coefficient grid → BACK → BACK | Returns to unknowns/degree selection then Equation main menu | NOT TESTED |
| CW-23 | CW | HOME → Equation → Polynomial → degree 2 | Coefficient grid, roots, extrema when applicable, EXE result paging | NOT TESTED |
| CW-24 | CW | HOME → Inequality → degree 2 → ≥0 | Sign menu, coefficient grid, AC clears grid, BACK restores sign menu | NOT TESTED |
| CW-25 | CW | HOME → Statistics | One/two-variable selection, data grid, tool results, correct Freq behavior | NOT TESTED |
| CW-26 | CW | HOME → Distribution | Select distribution, list/variable entry as appropriate | NOT TESTED |
| CW-27 | CW | HOME → Spreadsheet | 5-column/45-row grid; test copy/cut/recalc/error cases | NOT TESTED |
| CW-28 | CW | HOME → Matrix / Vector | Register selection, editor navigation and result pagination | NOT TESTED |
| CW-29 | CW | HOME → Complex / Base-N / Ratio | App-specific menus, numerical results and errors | NOT TESTED |
| CW-30 | CW | HOME → Math Box | Dice and coin operation menus and results | NOT TESTED |
| CW-31 | CW | SHIFT → 7, SHIFT → 8, SHIFT → 9 | π, e, i insertions according to active app context | NOT TESTED |
| CW-32 | CW | SHIFT → sin/cos/tan | Inverse trig inputs and calculation results | NOT TESTED |
| CW-33 | CW | FORMAT after an exact result | Standard, Decimal and context-supported conversions | NOT TESTED |
| CW-34 | CW | Standard vs decimal expression input | Natural textbook fractions, nested roots, superscripts, exact/decimal results | NOT TESTED |
| ES-01 | ES | MODE → 1 through MODE → 8 | Original eight modes in original numeric order | NOT TESTED |
| ES-02 | ES | MODE → 5 (EQN) | Two/three unknowns, quadratic, cubic in original order | NOT TESTED |
| ES-03 | ES | MODE → 7 (TABLE) | f(x), Start?, End?, Step? and noneditable result rows | NOT TESTED |
| ES-04 | ES | SHIFT → MODE | Original SETUP options and digit keys | NOT TESTED |
| ES-05 | ES | 5 → SHIFT → × → 2 → = | nPr yields 20; SHIFT × not a power shortcut | NOT TESTED |
| ES-06 | ES | 5 → SHIFT → ÷ → 2 → = | nCr yields 10 | NOT TESTED |
| ES-07 | ES | SHIFT → 0, SHIFT → decimal point | Rnd and Ran# physical routes | NOT TESTED |
| ES-08 | ES | SHIFT → Ans | DRG▶ angle-unit tagging menu | NOT TESTED |
| ES-09 | ES | ALPHA → ) and ES STO/RCL letter keys | X variable and red-letter memory key paths | NOT TESTED |
| ES-10 | ES | Square, power, fraction, √, integral/derivative | Visual symbols and input/edit behavior vs original ES | NOT TESTED |
| ES-11 | ES | SHIFT/ALPHA all printed keys | Confirm each legend and resulting token/menu; record every discrepancy | NOT TESTED |
| BOTH-01 | Both | Press/hold and drag across nav keys | Touch target accuracy and response, including screen rotation | NOT TESTED |
| BOTH-02 | Both | Evaluate fraction/π/radical and convert result | Compare exact representation, 10-digit precision and errors | NOT TESTED |
| BOTH-03 | Both | Test editor with 3+ nested math templates | Move across slots, delete/undo/reinsert and compare cursor behavior | NOT TESTED |
| BOTH-04 | Both | Activate TalkBack and hardware keyboard | Each printed key reachable; correct focus and announcements | NOT TESTED |

Excluded by request: original QR service/handoff behavior.

## Exit criteria for future parity claims

Do not mark a test PASS without side-by-side evidence. Any discrepancy in operation, timing, deletion, root/precision, menu order, or displayed symbol remains a known gap. A passing JVM simulation, Android build, or screenshot alone does not establish complete physical parity.
