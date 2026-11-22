# NovaCalc desktop handoff: changes since the v4.18 Android baseline

This is the authoritative delta to be applied when v4.19 extracts a platform-independent core for Windows and Linux. It covers **v4.18.1 + v4.18.2**. Do not begin the desktop port from an earlier snapshot or silently omit these fixes.

## Keep unchanged from v4.18

- AST-only evaluation (`MathIODocument`, `MathIOEvaluator`, `MathIOEditingSession` and related pure-Java classes); no separate desktop string parser.
- Both fx-991ES and fx-991CW profiles; all implemented calculator modes, input-history state, memory and error handling.
- Readable Distribution probabilities: compact scientific grid preview and lossless long-value horizontal paging; selected values in Table, Statistics, Spreadsheet and Distribution can be paged without changing stored numbers.
- The Android build baseline stays minSdk 26, compile/target 35.

## Changes introduced by v4.18.1

1. `math/CwLcdIndicators.java` is a pure Java model for the CW LCD status strip. Include Shift, MathIO, D/R/G, FIX/SCI, engineer symbol and rectangular/polar `i/∠`, plus history markers in the desktop LCD view model.
2. `ui/CalculatorSkin.java` uses custom vector keycap drawings (fraction, mixed fraction, root, square/general power, SHIFT, CATALOG, FORMAT and more). Recreate geometry in JavaFX vector drawing, not by copying Android Canvas calls or substituting arbitrary Unicode glyphs. Verify at different font scales.
3. `math/DisplayFormat.java` enforces FIX 0–9 and SCI 1–10; `math/SheetMath.java` treats a null cell address as a calculator-friendly invalid argument rather than letting a NullPointerException escape.
4. Retain `V4181CwStatusAndKeyArtworkUiTest` and `V4181InvalidBoundaryTest` (port rendering assertions to the desktop canvas adapter).

## Changes introduced by v4.18.2

1. **New pure Java `math/CwFormatMenu.java`:** context-dependent FORMAT entries use numeric result type and mode. It excludes impossible choices and must be used by the desktop controller; do not present the old constant nine-item list.
2. **`MainActivity.formatResultReady`:** FORMAT is available only after a successful evaluated result, not during unfinished editing, after an error, or on a mode/HOME label. Move this boolean into the common calculator state/controller in v4.19.
3. **`math/CatalogModel.java`:** remove NovaCalc-only powers from the physical Func Analysis category. Their AST tokens `10^(` and `exp(` remain supported and can be inserted using the separate Extras UI.
4. **`math/PhysicalMenus.java`:** CW System Settings now has only `Contrast`, `Auto Power Off`, and `MultiLine Font`. CW SETTINGS retains its documented four top-level entries. ES SHIFT-MODE also has its physical eight choices only.
5. **`MainActivity.cwTools()/spreadsheet()`:** keep NovaCalc-only CALC/graph, Complex setting shortcuts, and Spreadsheet copy/fill/help out of physical menus. Expose those extras as standalone desktop commands; no feature is intentionally removed.
6. **`CalculatorSkin`:** CATALOG icon is an outlined vector cube. Android long-press on the unmarked top brand/header bar (>=750 ms) sends `NOVACALC_SETTINGS`. Desktop should offer **View → NovaCalc Options**, with keyboard accelerator such as `Ctrl+,`, rather than simulating a non-existent physical key.
7. **New `V4182MenuAndFormatParityUiTest`:** covers availability of FORMAT, result-based menu filtering, physical-vs-app menu separation, CATALOG placement, Spreadsheet 10-item TOOLS, ES SETUP 8 items, and the Android-only header gesture. Carry these tests forward and add JavaFX tests of the equivalent desktop command.

## Desktop acceptance gates for v4.19-v4.22

- Do not duplicate `CwFormatMenu`, `CwLcdIndicators`, `CatalogModel`, `PhysicalMenus`, key actions or AST implementation in desktop-specific modules; adapt through one cross-platform controller.
- Physical CW/ES menus must stay separate from optional NovaCalc tools. No special extension option added to a physical menu merely for convenience.
- Preserve the ability to access original `10ˣ`, `eˣ`, offline graph, extra CALC/SOLVE and Spreadsheet actions through an *application-level* command.
- Test `1÷2` → FORMAT for fraction and decimal; `60` → FORMAT for prime factor; and a non-real Complex result for polar/rectangular. Also test FORMAT on a blank initial page and during incomplete input.
- Verify Windows and Linux installers by actually building and launching them on the respective platforms. Android UI stub tests alone are not enough.

## Known uncertainties and intentionally unclaimed parity

- The pure-Java FORMAT filter is a conservative improvement, **not** a measured reproduction of every Casio input/answer type. Exact conversion eligibility, restoration after EXE, fraction/surd renderings and complex result permutations still need real-device comparisons.
- App-mode CATALOG and TOOLS hierarchies have extensive automated tests but have **not** all been exhaustively compared with physical hardware, especially Equation, Matrix, Vector, Ratio, and error-state screens.
- The CATALOG vector cube and all remaining key glyphs are not certified pixel-identical; official or owner-supplied calculator screenshots are needed to check stroke weight/placement.
- CW Math Box preset sequences remain NovaCalc-repeatable, not verified as Casio-exact.
- v4.18.2 is a source build, **not** a native Android APK-verified release.
