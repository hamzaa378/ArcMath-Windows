# NovaCalc v2.4 — Differences That Still Remain

The criteria below describe comparison to **the original fx-991ES PLUS and original fx-991CW**, not later CW+ variants. A supported mathematical answer is not sufficient to claim original-calculator UI parity.

| Area | v2.4 status | Why it remains different | Next validation needed |
|---|---|---|---|
| Structured MathIO | **Partial** | Input is string-backed with two-dimensional layout; not a complete editable expression tree. The v2.4 superscript placement fix covers a real bug, not all math templates. | Recursive AST/editor, baseline layout tests, phone screenshot diffs. |
| Exact symbolic display | **Partial** | Numerical and bounded rational output cannot reproduce every surd, irrational fraction, π-form, or hardware error boundary. | Dedicated exact arithmetic rules and golden Casio outputs. |
| ES/CW key-legend parity | **Partial** | NovaCalc has convenience shortcuts (power long press, SHIFT + ×) not found on physical products; some secondary legends still differ. | Physical key-by-key matrix with both original manuals and phone checks. |
| CATALOG, FUNCTION, FORMAT, SETTINGS | **Partial** | Generic menu renderer serves several app modes; some options appear in different places or contexts. | App × menu × key transition snapshots on actual devices. |
| Statistics display | **Partial** | Important formulas, quartiles, results and EXE navigation exist, but some formatting, scrolling and regression result layouts differ. | Manual screenshot comparison with 1-/2-var datasets and all regression types. |
| Spreadsheet Auto Calc, Show Cell, Recalculate | **Improved** | These controls now execute, and cached results are retained with Auto Calc Off. Exact firmware recalculation triggers and error persistence can still differ. | Cycle/reference errors and source-device timing tests. |
| Spreadsheet copy/cut | **Improved** | Cursor → EXE workflow exists. Physical UI highlights/paste-standby feedback may still differ. | Test copying formulas, deleting source, repeated paste, BOUNDARY references. |
| Spreadsheet memory and digit precision | **Improved** | Original CW's 1,700-byte limit and ten-digit constant normalization are modeled. Command byte-count recognition covers common functions, not every proprietary token. | Exhaustive 49-byte token examples and memory-limit tests. |
| Spreadsheet out-of-bounds copy | **Not exact** | NovaCalc rejects a copy whose relative reference goes outside A1:E45; the original may retain a `?` reference and display ERROR. | Add editable error-token retention, compare screens. |
| TABLE | **Improved** | Table Type and range retention rules are closer. Some original timing behavior for composite f/g definitions and variables still differs. | Change functions, variables and angle settings with table open. |
| Equation/Matrix/Vector | **Partial** | Grids and registers work, but not all edit shortcuts, status icons and data retention rules match. | Original screen-by-screen key logs and screenshot comparisons. |
| Distribution, Math Box | **Partial** | List results and graphics are original implementations with different details. | Golden screenshot comparisons across all modes. |
| Base-N | **Partial** | Direct conversion and mode-specific controls work; some hexadecimal editing and word-limit UI differs. | Negative limits and signed conversion parity. |
| Original CW QR handoff | **Not implemented** | Casio's QR payload and web service handoff are proprietary; the offline NovaCalc plot is a distinct extension. | Evaluate an explicitly non-Casio export alternative, not false original compatibility. |
| TalkBack virtual nodes | **Not implemented** | The main calculator is a custom Canvas drawing; separate accessibility nodes for every key are not exposed. | Android accessibility provider and TalkBack Explore-by-Touch tests. |
| All screen sizes and cutouts | **Not device-verified** | Static coordinates pass representative viewport checks, but touch size and visual comfort need real hardware/emulators. | Android 10–16, compact/tall phone, tablets, landscape, foldable, large font. |
| Full Android build | **Unverified here** | Android SDK/Gradle and device are unavailable in this container. | Build with `scripts/build_windows.ps1`, CTest-style test logs, install/relaunch. |

## Distinguishing original CW from CW+

Casio's **original fx-991CW** documents a **1,700-byte** spreadsheet limit. The newer **fx-991CW+ UK** documents **2,380 bytes**. NovaCalc's CW profile deliberately uses the original limit. Avoid mixing original firmware paths with later CW+ features or shortcut keys.

Official sources: [original CW spreadsheet](https://support.casio.com/global/en/calc/manual/fx-570CW_991CW_en/using_calculator_apps/using_spreadsheet.html), [original CW Table](https://support.casio.com/global/en/calc/manual/fx-570CW_991CW_en/using_calculator_apps/creating_a_number_table.html), [ES PLUS reference](https://support.casio.com/global/en/calc/manual/fx-570ESPLUS_991ESPLUS_en/).
