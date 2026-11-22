# NovaCalc v4.4 — AST, exact arithmetic, ES/CW UI refinement

**Baseline:** the last v4.3 source release. The v4.3 source is preserved separately. NovaCalc is an original Android scientific calculator; it does not bundle the manufacturers' fonts, bitmaps, or firmware.

## 1. Calculation and AST

- Normalized scientific-number nodes created one key at a time, e.g. `1` `EXP` `(-)` `3`, without treating the digits as implicit multiplication.
- Aligned source-level priority handling for explicit division followed by implicit multiplication. In this implementation `6÷2(1+2)` evaluates to `1` in both direct AST and the compatibility evaluator.
- Fixed incremental parentheses: input inside an unfinished group stays in the group's AST node and can be evaluated after a closing parenthesis is completed.
- Bounded structural edits reject inputs beyond the editor limit atomically without corrupting undo history.
- Added conservative exact algebraic sign evaluation for supported radical sums, allowing provable `abs`, `floor`, `ceil`, `trunc`, `frac`, `round`, `sign`, `min` and `max`. Ambiguous results do not use a rounded double to invent an exact answer.
- Direct structural template insertion for powers, ten-to-the-x, derivative, integral, and summation fields.

## 2. Original-model layout corrections

- ES and CW primary and secondary keycap legends are now tied to the **same** `PhysicalKeyMap` as key actions. This corrects absent CW gold text and inaccurate ES red ALPHA positions.
- Enlarged yellow SHIFT printing without changing key hit targets. The phone-portrait default is approximately 16 logical units at the Large setting; wider or narrower phone ratios are adjusted within a small bounded range. The user's label-size setting remains available.
- Retained 108% default LCD text-size setting. LCD text now uses a monospace bitmap-like fallback where supported; mathematical templates remain geometric vector symbols.
- Corrected the base-log symbol (subscript base box), the power and square glyphs, and Equation/Ratio HOME pictograms.
- Ratio only accepts taps inside its three actual editable coefficient fields, not taps on the colons, equals sign, or X.
- Polynomial and Inequality editor comparison symbols are now on the *same baseline* as the coefficients, with a reserved uneditable symbol area.
- MathO Ratio, Simul Equation, and polynomial result pages render eligible exact rational answers as stacked fractions.
- Removed invented bottom-of-screen instruction banners from the corrected coefficient/register editors, keeping minimal page-position indicators instead.
- Kept the original ES and CW key/menu state machines separate. TABLE custom capacity remains clearly opt-in rather than masquerading as a physical setting.

## 3. Verification and limitations

The complete inherited engine regression suite passed, including v4.4 scientific-number, precedence, AST and exact-symbolic tests. Source-level UI replay reported 3,649 assertions and 3,598 key replays passing; the v4.4 UI/geometry suite passed 465 assertions. Four keypad layouts passed non-overlap checks across 14 viewport mappings. The Android Java sources compiled against **minimal API signature stubs**.

**Not verified:** Gradle `assembleDebug`, APK install, physical touch behavior, screenshot/pixel matching, proprietary font metrics, 100% of original menu and key paths, or exact hardware rounding/error timing. QR and accessibility are excluded as requested. Despite the broad improvements, this is **not a complete original-calculator replica**.

See `V44_VERIFICATION.md` and `V44_PHONE_DEVICE_CHECKLIST.md`. For original behavior reference, see:
- Original CW manual: https://support.casio.com/global/en/calc/manual/fx-570CW_991CW_en/
- fx-991ES manual: https://www.casio.com/content/dam/casio/global/support/manuals/calculators/pdf/004-en/f/fx-115ES_991ES_EN.pdf
