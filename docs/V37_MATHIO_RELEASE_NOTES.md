# NovaCalc Android v3.7 — Structured MathIO editing, visual fields and source-workflow parity

**Baseline:** v3.6. **Profiles:** original fx-991ES, original fx-991CW. **QR:** not implemented by user request. This is an independent original-UI app, not a Casio firmware clone.

## Implementation delivered

1. **Function-slot editing:** natural MathI keys for sin/cos/tan, asin/acos/atan, hyperbolic and inverse hyperbolic functions, log/ln and exp now create a complete protected argument slot. Key presses immediately edit that slot. DEL cannot erase only the hidden function name or opening parenthesis.
2. **More faithful display:** exponential `exp(x)` is drawn as eˣ; inverse sine/cosine/tangent as sin⁻¹/cos⁻¹/tan⁻¹; SHIFT log as 10ˣ. ES SHIFT square inserts a cubed exponent. CW SHIFT square retains the different original CW secondary-key route. Display glyphs expose whether their MathIO input field is active; inactive fields are visually lighter.
3. **Structural editing:** the immutable template index now projects raw cursor offsets away from hidden serializer syntax and exposes exact safe whole-subtree replacement. New editing operations can replace or wrap selected subexpressions and reject selections that split protected fraction bars, function prefixes or delimiters. Source indices are rebuilt after each edit.
4. **Caret and overflow:** the layout supplies a caret X/Y anchor instead of relying on a guessed character width inside a long string. Canvas scrolling follows that anchor. Nested 2D layout and cursor tests now accept sources up to 4,000 characters, rather than dropping back to linear text at 513 characters. Long-expression performance on real devices still needs measuring.
5. **Evaluation and errors:** unnecessary right parentheses immediately before EXE are completed for numerical evaluation without mutating the editable history. CW OK/BACK/AC and ES REPLAY arrows recover from calculation errors to the original expression. Error location comes from parser offsets where available and a targeted denominator-zero heuristic in the remaining case. This does not reproduce every firmware error's exact location.
6. **Testing:** v3.7 adds 36 focused engine-level scenarios (1,371 assertions) plus 44 production MainActivity key-dispatch assertions; retains the v3.6 randomized structural editor suite, core math regressions and menu replays. Linux scripts and Windows build script execute the new suites before any APK assembly.

## Accurate remaining limitations

- MathIO is **still partly serialized-string-backed**, even though it has a structural tree and validated editing slots. Full arbitrary expression-tree selection, replacement, rearrangement and undo semantics are not complete.
- This app is not a general computer-algebra system; exact symbolic radical, trig and π outputs remain limited and some rounding, precision and errors can differ from calculator firmware.
- Vertical cursor motion, auto-generated parentheses and parenthesized implicit multiplication need more edge-case reference-device comparisons. The user cannot yet drag-select an arbitrary 2D expression subtree on the LCD.
- The on-screen vector artwork, LCD font, active-slot contrast and 4,000-character scrolling were not visually compared with physical fx-991ES and fx-991CW units.
- Original calculator QR handoff is intentionally excluded.

## Build and tests

Windows: `powershell.exe -ExecutionPolicy Bypass -File .\scripts\build_windows.ps1` (JDK 17 and Android SDK Platform 35).
Linux source-level: `bash scripts/test_engine.sh && bash scripts/test_ui_paths.sh`.

The Android SDK build, emulator installation and device acceptance were not run here. **Do not call the v3.7 ZIP a validated APK.** See `V37_VERIFICATION.md` and `V37_MATHIO_ACCEPTANCE_MATRIX.md`.
