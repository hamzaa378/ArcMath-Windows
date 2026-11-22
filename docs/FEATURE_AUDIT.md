# v1.7 coverage note

The inventory below was written for earlier releases. The v1.7 physical-editor/register additions are described in `USER_GUIDE_v1_7.md`; complete differences and current verification limits are in `REAL_CALCULATOR_DIFFERENCES_v1_7.md`. This inventory is not certification of a 100% fx-991ES/CW clone.

---

# v1.6 status note

The 312-entry v1.5 audit below is retained as a historical inventory, not a newly re-certified count. In v1.6, CATALOG navigation, FUNCTION registration/calls, contextual Statistics CATALOG and FORMAT were refactored and validated with 50 additional pure-Java assertions. Full 1:1 firmware, MathIO and UI parity remain unverified. See `CATALOG_FUNCTION_GUIDE_v1_6.md`.

---

# Feature coverage: fx-991ES reference vs NovaCalc 1.5

**Not full parity**. This is a non-affiliated original app that covers the eight main modes with important gaps noted below.

Inventory: 312 entries, 277 implemented, 17 partial, 4 missing, 14 extensions. Each of 40 physical constants and 40 unit conversion directions has an individual entry.

| Mode | Coverage | Limitations |
|---|---|---|
|COMP|Extensive|Persistent FIX/SCI/NORM1/2 and multi-statements; no full natural two-dimensional MathIO editing.|
|CMPLX|Core|Inline polar ∠ and pol()/rect() provided; complex arithmetic is floating-point.|
|STAT|Core + extras|Frequency-weighted stats, regression, z-score, normal P/Q/R and binomial/Poisson extensions.|
|BASE-N|Core|v2.1: live Base-N keypad editing, ES 16-bit BIN and CW 32-bit BIN, CW CATALOG groups, fixed-width radix output, logic functions. Exact original cursor/menu glyphs remain partial.|
|EQN|Core + extras|2/3/4 linear, polynomial degree 2–8 numerical, bounded exact quadratic mode.|
|MATRIX|Core + extras|Persistent MatA/B/C registers supported in keypad-driven LCD input fields.|
|TABLE|Core + extra|Optional second g(x), 100 row maximum.|
|VECTOR|Core + extras|Persistent VctA/B/C registers supported in keypad-driven LCD input fields.|

## CW app coverage (updated in 1.4)

All 13 HOME apps have an entry point. Distribution, Ratio and basic Inequality solving have dedicated numerical engines. Spreadsheet uses a navigable LCD grid, and Math Box draws unit-circle/number-line plots. Operation pickers and forms now use keypad-driven LCD screens; full firmware parity is not yet achieved. An Android 10 device test is still required.

## Missing or partial functionality

- **Replay history (Partial)**: History is session-only; lacks original multi-replay editing semantics.
- **S⇔D rational output (Partial)**: Shows best rational approximation with denominator ≤10000; not exact surd/fraction algebra.
- **Natural textbook fraction entry (Missing)**: Plain text expression LCD is implemented, not two-dimensional MathIO editing.
- **Equation exact symbolic result (Partial)**: Quadratic equations with bounded integer coefficients only. No general symbolic CAS.
- **Repeated roots (Partial)**: Numerical conditioning can still affect near-repeated roots.
- **Polynomial degree five and above (Partial)**: Numerical roots only through degree 8. Higher degrees and ill-conditioned roots remain unsupported.
- **Base-n word size (Partial)**: Physical fx-991ES original base-n behavior/digit limits may differ.
- **Same calculator layout (Partial)**: Distinct original branding/design; not a pixel-perfect fx-991ES replica.
- **Physical key sequence parity (Partial)**: Many original SHIFT legends and multi-step EQN/MATRIX/VECTOR workflows still differ.
- **Natural two-dimensional input (Missing)**: Stacked fractions, editable radical templates, integrals on LCD.
- **Accessibility with screen reader (Partial)**: A native-button fallback exists; the drawn Canvas keys themselves still lack individual accessibility focus.
- **Exact integer-coefficient quadratic (Partial)**: Exact for bounded integer-coefficient quadratics; not a general symbolic solver.
- **Android 10 minimum SDK configuration (Partial)**: Source-level configuration checked; actual Android 10 emulator/device installation not yet verified.
- **Spreadsheet visible cell grid (Partial)**: Grid and cursor are drawn in the calculator LCD; formulas use native forms, so this is not full physical keypad parity.
- **Number line (Partial)**: A numeric polynomial sign chart plot is implemented. Original CW gestures/visualization may differ.
- **Unit circle (Partial)**: Full-circle graphic is drawn inside the LCD. It is not yet a continuous finger-draggable widget.
- **QR graph handoff (Missing)**: Actual QR code handoff to Casio graph service is absent.
- **Full MathIO editor (Missing)**: No fully navigable two-dimensional fraction, integral or root editor is implemented.
- **CW LCD navigable grid (Partial)**: Five columns × 45 rows, with four rows visible at a time; full firmware clipboard/editor remains different.
- **Unit circle drawn on LCD (Partial)**: Plots axes, circle, radial line, point and sin/cos values; not finger-draggable.
- **Number line with solution bands (Partial)**: Graphical numerical sign chart for degree 1–4; not fully identical to commercial screen controls.

## Sources

- https://www.casio.com/content/dam/casio/global/support/manuals/calculators/pdf/004-en/f/fx-115ES_991ES_EN.pdf
- https://www.casio.com/content/dam/casio/global/support/manuals/calculators/pdf/004-en/f/fx-570_991ES_PLUS_EN.pdf
- https://support.casio.com/global/en/calc/manual/fx-570CW_991CW_en/
