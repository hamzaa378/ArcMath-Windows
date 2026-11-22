# NovaCalc v2.0 — Differences from physical fx-991ES and fx-991CW

**Scope:** Independent Android application, original artwork, Android 10+ (API 29), no Casio firmware. This is an **engineering source audit**, not certification that the application exactly reproduces either model. Functions listed as implemented have representative source-level checks, not exhaustive physical-calculator differential tests. Where regional/PLUS variants differ, original fx-991ES and fx-991CW must not be conflated.

## Changes in the v2.0 source

- **Navigation:** ES four-way REPLAY region enlarged from 92×65 to 126×78 virtual units; CW enlarged from 98×65 to 132×77. Four visibly differentiated sectors, directional gesture support, and CW center OK. ES center is intentionally inactive instead of triggering an arbitrary arrow. Haptics and key sound follow user settings. Arrows and their hit targets share the same normalized coordinates.
- **Adaptive screens:** Four original native virtual layouts still fill the Android viewport. New checks cover 14 size/aspect combinations from 280×500 up to 2208×1840, including compact phones, large phones, landscape tablets and foldable-sized windows. Key rectangles and nav regions are checked for overlap and clipping. **Touch comfort and text readability are not established by geometry tests.** Extreme aspect ratios can still stretch the vector artwork.
- **CW HOME:** Three columns × two rows per page with separate icon/caption rows and corrected arrow/touch mapping; 13 apps on three pages.
- **CW Math Box:** Actual on-LCD dice/coin results in **List** and **Relative Freq** views; a two-dice **Diff** frequency view; selection and scrolling with the calculator's keys. Results use 1–250 trials and can be switched via TOOLS/EXE. This is a meaningful improvement over v1.x's text summary, but not an exact firmware replica.
- **v2.0 display/math features:** Nested fractions, superscripts and radicals through a shared 2D layout layer, cursor-following scrolling, left-anchored input, compact statistics `label = value`, independent Math input/output settings, decimal comma and digit separator, CW polar/rectangular complex-result settings.

## Remaining differences, ordered by impact

| Priority | Physical calculator behavior | v2.0 status | Why a gap remains / acceptance target |
|---|---|---|---|
| Critical | **Complete MathIO editing** of arbitrary nested fractions, log-base, powers, radicals, integrals, derivatives and sums | **Partial** | The 2D layout handles many nested displays, but the editor remains partly string/template-based. Complete MathIO needs an AST, template-aware cursor, slot traversal, subtree replacement/deletion, and exact undo semantics. |
| High | **Full ES and CW physical keypad parity**, right down to every SHIFT/ALPHA legend, shortcut and regional variant | **Partial** | Many keys are mapped, but a full key-by-key matrix and reference-device tests are unfinished. UI artwork is original, not pixel-identical. |
| High | **CATALOG / FUNCTION / FORMAT / SETTINGS / TOOLS complete per-app state machines** | **Partial** | Popular menu branches work, but command availability, nested selection history, key semantics and errors vary by app and real firmware context. |
| High | **CW Statistics Editor, Statistics Calc and all result screens** | **Substantial, not identical** | Q1/Med/Q3, weighted data, regression, and EXE results are implemented. Some result order for paired/regression screens, individual glyphs, error sequences and precision need differential tests. |
| High | **CW spreadsheet's full interactive screen and TOOLS commands** | **Partial** | Supports 5 columns, formulas, relative/absolute refs, fill/copy/cut, memory bounds and undo; screen layout, formula/value display modes, exact Auto Calc/recalculate behavior and every contextual menu require more work. |
| High | **CW Math Box simulations** | **Improved, partial** | v2.0 has List/Relative Freq tables; Same Result seed modes and original rendering of ●/○ with exact firmware trial sequences are not reproduced. Number Line and Circle graphical interaction still differs. |
| High | **Exact fraction/surd/π output** | **Partial** | Rational and mixed conversion works; general symbolic simplification and canonical surd/π results need a symbolic algebra engine. |
| High | **CW QR handoff** | **Not implemented** | The physical calculator's QR workflow depends on its encoding/remote graph service. NovaCalc's offline plot is an **additional feature**, not a QR implementation. |
| Medium | **Equation and inequality coefficient, input and result pages** | **Substantial, partial** | Cell editing and scrolling implemented; original solver screen order, explanatory arrows, result conditions, and firmware error details need verification. |
| Medium | **Matrix / Vector app display, state and commands** | **Substantial, partial** | ES MatA–C, CW MatA–D, VctA–D, math and registers work; exact screen transitions, dimension changes and row/column copy behavior differ. |
| Medium | **Distribution probability/parameter/result/list screens** | **Functional subset** | Normal/binomial/Poisson computations exist, but certain list editor paths, probability variations, and display symbols differ. |
| Medium | **Complex and Base-N behavior** | **Functional subset** | Core computations work; exact format conversions, per-app limits, 2's-complement bit widths and error order require comparison. |
| Medium | **Table app f(x), g(x) data editor, retention and row limits** | **Partial** | Generated tables work; exact firmware cache, regeneration and editing behavior have not been exhaustively reproduced. |
| Medium | **Ratio calculations and Math Box Number Line/Circle** | **Partial** | Calculations/screens work; physical-specific cursor selection and diagrams are approximate. |
| Medium | **History, replay, Ans and independent variable memory** | **Partial** | Core memory, STO/RCL, CW VARIABLE and history exist, but clearing rules and historical expression restoration differ in some contexts. |
| Medium | **Errors and precision** | **Not guaranteed equivalent** | Java double precision, rounding and display formatting are not bit-for-bit equivalent to the calculators' internal numeric engine. Domain/Math/Syntax errors and evaluation order need reference tests. |
| Medium | **Android screen compatibility** | **Statically tested only** | Source supports portrait/landscape and multiple aspect ratios, but extremely short/wide screens may compress legends and hit targets; notch/cutout, gesture bars, font scaling, foldable resizing and physical density require device tests. |
| High | **Accessibility / keyboard input** | **Incomplete** | This Canvas keypad does not expose every drawn key as an independent accessible virtual node. Full TalkBack focus/announcements and hardware key mapping remain a significant release requirement. |
| Cosmetic | **Physical casings, colors, pixel-perfect fonts and LCD grayscale** | **Intentionally approximate** | Original independent artwork avoids relying on Casio assets and varies with Android font/display density; an exact visual clone is neither validated nor represented. |
| Extra | **Graphing of f(x) on the device** | **NovaCalc extra** | The fx-991CW is a non-graphing scientific calculator. The offline graph should remain labeled as an extra rather than a supposed stock app. |

## Physical device-specific differences

- **ES vs CW:** ES has different MODE/SETUP routes and distinct STO/RCL behavior. CW uses HOME, VARIABLE, FUNCTION and context-specific CATALOG/TOOLS. V2.0 deliberately keeps these separate rather than assuming identical UI.
- **Screen format:** CW uses a higher-resolution four-gradation LCD. Reproducing exact anti-aliasing, typeface, screen transitions, mathematical glyph spacing and gray levels on Android remains unfinished.
- **Visual placement:** Statistics now draws compact inline label/value rows and natural input stays left-anchored. Pixel-accurate line heights, result pagination and current selection shades are not verified against a real device.

## Why there is still a gap

Most mathematical formulas can be evaluated independently of the UI. Exact parity means matching a **state machine**: which screen opens, what every physical key does at each point, how the cursor navigates slots, which results can be converted and how errors/history/variables evolve. A feature having a testable Java function does not prove that its real-world workflow, visual output, limits or errors are identical. A large multi-device screenshot and key-sequence golden test suite is still needed.

## What would establish 'complete'

1. Official manual test case for every documented operation on the ES and CW separately; in-app result and actual reference-device output captured and compared.
2. Complete editable MathIO expression-tree with cursor and round-trip serialization tests.
3. Exhaustive menu-state tests, including BACK, AC, DEL, HOME/MODE, SETTINGS, TOOLS and contextual CATALOG for every app.
4. Android 10, 12, 14, 15+ device/emulator matrix; multiple DPIs, aspect ratios, tablets/foldables, rotation, inset/cutout, TalkBack and hardware navigation tests.
5. Native Android Gradle `assembleDebug`, APK installation, smoke tests and crash/logcat review, in addition to JVM and static geometry tests.

## Reference material

- Casio fx-991CW / fx-570CW User's Guide: https://support.casio.com/en/manual/004/fx-570CW_991CW_EN.pdf
- Casio fx-991ES PLUS User's Guide: https://support.casio.com/pdf/004/fx-115_991ES_PLUS_C_E.pdf
- Casio fx-991CW product characteristics: https://www.casio.com/in/scientific-calculators/product.FX-991CW/

**Parity claim:** v2.0 closes specific visible and interaction gaps but **is not an exact, complete reproduction** of either physical device.
