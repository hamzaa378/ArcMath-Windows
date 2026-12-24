# ArcMath Studio v4.26.22 — calculator parity, touch view and Advanced usability

This candidate extends v4.26.21. It is intended for Windows and Linux with Java 17+. The four device-inspired calculator profiles are independent: original fx-991CW, fx-991ES PLUS (2nd edition), DJ-120D and MJ-12D. ArcMath Advanced is not a physical calculator replica.

## Changes since v4.26.21

- ES PLUS: mixed-radix entry, atomic scientific command tokens, 2014 CODATA constants, signed unit-conversion and angle postfix precedence, physical memory keys in COMP/STAT and scalar Matrix/Vector calculation screens, coefficient recall and editor restrictions; inline Pol/Rec, ENG, error recovery and manual SOLVE label/value placement; active Table setup invalidation and Base-N Ans.
- CW: restored common CATALOG entries in scalar editors including Matrix/Vector, Ratio, Distribution and Table forms; contextual Stats and Spreadsheet insertion, draft-preserving recall / cancellation, Solver equals path, actual coordinate pair results, active Table setup invalidation and Base-N Ans.
- DJ/MJ: model-specific 150-step review capacity, trailing decimal and scaled overflow display, correction errors clear review memory, repeated constants replay correctly after correction, memory/GT recall and correction ledger accounting, cleared registers do not spontaneously reappear, correction field focus and flashing rendering on a showing window; DJ ADD2 applies currency decimals to addition/subtraction rather than scaling multiplications/divisions.
- Desktop: opt-in large keys / touch mode with scrollable replica dimensions, profile-specific minimum size, LCD/Keys/Panels/Fit navigation, viewport clipping fixed, ordinary fit mode remains default. Rotation resizing preserves calculation and graph state in offscreen tests.
- Advanced: dashboard shortcuts for task search/scientific calculation, task routing isolation, explicit readiness and availability filter. Unsupported Android tasks are not presented as working by sending the user to an unrelated generic screen.

- Physical scientific real-only apps reject imaginary expressions, complex intermediate values and complex registers without mutating Ans. CMPLX/Complex and Advanced retain complex math.

## Evidence and boundaries

Exact equivalence is not established. Current tests compare manual examples, mathematical oracles and live Swing controller behaviors. Windows monitor DPI, native installation/launch, physical digitizer events, rotation sensor and multi-touch need validation on hardware. No Casio protected manual artwork or firmware is included. Only original functional vector artwork and code are distributed.

See the accompanying consolidated audit report for the verification counts, model-by-model limitations, source links, screen captures and release checks.

## Run

Requires Java 17 or newer. From source on Linux, run `bash scripts/build_desktop.sh`, then `bash scripts/run_desktop.sh`. On Windows, run `scripts\build_desktop.ps1` in PowerShell then `scripts\run_desktop.bat`. The separate Windows portable ZIP contains the built JAR and launch scripts. It requires an installed compatible Java environment (no private JRE bundled).

Use **Display → Toggle large keys / touch view** or **Settings → Large keys / touch view** on cramped or touchscreen displays. Scroll, or jump to LCD / Keys / Panels. Fit restores normal scaling. 
