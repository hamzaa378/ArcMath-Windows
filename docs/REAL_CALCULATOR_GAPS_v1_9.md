# NovaCalc v1.9 — Physical-calculator differences, status and reasons

Scope: fx-991ES / fx-991ES PLUS style and fx-991CW ClassWiz style. Both profiles share the NovaCalc calculation engine, but the original models have different menus, keys, capacities, modes and workflows. This is an engineering audit, **not a certification of exact firmware equivalence**.

| Area | v1.9 status | What differs / why it is not fully identical |
|---|---|---|
| CW Statistics EXE → results/calc menu | **Implemented, source-tested** | EXE without active typing opens calculation menu; EXE during input stores/advances. Actual touch-key transitions still need device comparison. |
| CW statistical result ordering | **Improved, source-tested** | Mean, sums, variance, SD, n, min/Q1/Med/Q3/max are in a manual-guided scrollable order. Pixel-accurate glyphs, scrolling and all paired-result sequences not fully verified on hardware. |
| CW Statistics Calc expressions | **Implemented for documented variables, source-tested** | Q1, Med, Q3, sums, means, variances and distribution P/Q/R can participate in calculations. Some original per-context command restrictions and errors differ. |
| NORM display trailing zeroes | **Implemented, source-tested** | `-0.5` instead of `-0.5000000`. FIX intentionally retains requested trailing decimal places. Boundaries and tie-rounding against the original firmware are not exhaustively tested. |
| Power key editing | **Improved** | Visible superscript, exponent slot, editable power and square template, plus cursor motion and tests. Nested 2D expressions and complete operand selection are not firmware-equivalent. |
| Improper fraction input/output | **Improved** | Editable stacked numerator/denominator, evaluated rational result and stacked fraction output. Automatic result type selection is heuristic instead of a complete symbolic arithmetic type system. |
| Mixed-number input/output | **Improved** | Three-slot input, key navigation, negative mixed values, reduced improper/mixed conversion and saved preference. Complex/nested expressions with mixed templates can still appear linearly. |
| ES S⇔D and SHIFT conversion | **Improved** | Decimal/fraction and mixed/improper operations are separated; some historic firmware key variants and indicators are still different. |
| CW FORMAT fraction conversion | **Improved** | FORMAT → Mixed / Improper converts the last answer. Other FORMAT entries, especially exact surds and engineering notation details, remain partial. |
| Original exact rational and surd results | **Partial** | Bounded fraction recognition avoids claiming irrational numbers are exact. General symbolic simplification, π terms and radical canonicalization require a full symbolic expression layer. |
| MathIO expression-tree editing | **Partial** | Some stacked fractions, roots and superscripts are drawn; entire editable trees with arbitrary nesting, operator-specific cursor focus, reflow, insertion and deletion are not done. This requires a structured tree model and layout/caret engine. |
| CW Spreadsheet | **Substantial subset** | Absolute/mixed cell references, copy/cut/paste, value/formula fill, rollback and memory limits implemented. Exact visual grid, full TOOLS routes, formatting and formula errors remain different. |
| CW CATALOG / FUNCTION / TOOLS | **Partial** | Key top-level categories and most common branches exist, but entire firmware-specific context menus, disabled entries and shortcuts have not been validated branch-by-branch. |
| fx-991ES STAT command structure | **Partial** | Separate older-style menus and regression functions exist; not all physical result glyphs and error screens are identical. CW-only quartiles are not incorrectly placed in original ES MinMax. |
| Matrix, Vector, Equation, Complex, Base-N, Table, Distribution, Inequality, Ratio, Math Box | **Functional subsets** | Mathematical operations and many LCD grids are present, but original app-specific key routes, precision, result formatting and all corner-case limits are not fully reproduced. |
| QR-based graph handoff | **Missing** | Casio's external QR service encoding and device handoff are not implemented. NovaCalc offers an offline plot extension rather than pretending to reproduce QR. |
| Numerical precision / error wording | **Partial** | Double-based computations are tested, but exact firmware precision, rounding behavior, symbolic retention, error boundaries and special-case messages differ. |
| Pixel-perfect calculator shells | **Partial** | Fullscreen keys and separate ES/CW drawings exist; dimensions and labels are original artwork and not necessarily identical to a particular physical regional version. |
| Accessibility | **Partial** | Drawn keys are touchable, but independently navigable screen-reader virtual nodes and hardware-key equivalents are unfinished. |
| Android 10 through newest Android | **Configured, device matrix incomplete** | minSdk=29 enables installation on Android 10+. The user confirmed an earlier APK runs, but v1.9 has not been compiled on Android SDK or evaluated on multiple screen sizes in this environment. |

## Why these gaps remain

The mathematical engine and the visual input/editor are separate systems. Computing `2^(3+1)` correctly does not, by itself, imply the superscript is editable and visually identical to the hardware device. Exact fractional/surd results need symbolic arithmetic, not just floating-point conversions. Device appearance depends on Android window insets, font rendering and screen proportions. Reproducing every unique Casio firmware menu requires an explicit state-machine specification and a physical-key reference test suite for both machines.

## Recommended completion order

1. Structured MathIO AST and renderer: nested fractions, powers, radicals, log-base, sum, integral and derivatives with full selection/caret/undo semantics.
2. Exhaustive menu-state fixtures from official manuals, individually for ES and CW.
3. Statistical differential tests including quartile conventions, frequency ties, coefficient/regression rounding and error cases.
4. Complete original CW spreadsheet commands and input/output formats.
5. Per-key accessibility, device viewport and lifecycle tests across Android 10+.
6. Clearly separate optional offline QR/graph alternatives from genuine firmware integrations.

### Reference manuals

- fx-991CW: https://support.casio.com/global/en/calc/manual/fx-570CW_991CW_en/
- fx-991ES (original): https://support.casio.com/pdf/004/fx-115ES_991ES_E.pdf
- fx-991ES PLUS: https://support.casio.com/global/en/calc/manual/fx-570ESPLUS_991ESPLUS_en/
