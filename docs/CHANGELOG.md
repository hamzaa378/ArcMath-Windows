## v4.18.2 — Android source menu-parity cleanup (2026-11-07)
- Context-sensitive CW FORMAT options with a successful-result guard and new pure-Java format-menu policy.
- NovaCalc-only CATALOG/TOOLS/SETTINGS entries isolated from the simulated hardware menus; optional functionality retained under the long-press header app options.
- CW CATALOG key redrawn as a vector cube; physical ES SETUP has eight entries again.
- Updated source-level regression tests and separate desktop-port handoff delta document.
- Source-tested only; native APK/physical-glyph parity not verified.

# Changelog

## v1.5 — 2026-11-05

Color-coded SHIFT/ALPHA controls, CW number-key variable shortcuts, ES STO/RCL key prompts, mode-specific STAT LCD table and variable insertion, ES numeric SETUP routes, nested CW SETTINGS/BACK navigation and corrected CW primary scientific key order. 651 Java checks pass; native Android device verification is outstanding.


## v1.2 — 2026-11-05

Dual ES/CW calculator profiles, responsive viewport fitting and landscape reflow; all thirteen CW HOME app entries, Distribution, Ratio, numerical Inequality, Spreadsheet cell formulas, Math Box simulations, f(x)/g(x) functions, prime factors, accessible native keypad, full-result dialog, 134 new regression checks (436 total), 300-entry function inventory. Gradle and device compatibility are not verified here.

## v1.1 — 2026-11-05

Android 10 minimum (API 29). Gradle 8.9-compatible JDK auto-selection for Windows when Java 27 is on PATH. Added display settings, colon calculations, polar input, exact-form quadratic roots, numerical polynomials 5–8, persistent matrices/vectors, two-function tables, binomial/Poisson probabilities, direct base arithmetic, optional haptics/sound and scrollable landscape. 302 pure-Java assertions pass; see the audit with 264 entries. Android build/emulator verification remains outstanding.

## v1.0 — 2026-11-04

## 1.0.0 — initial source release (2026-11-04)

- Native Android Java app with a full physical-style calculator skin, tap targets, LCD and SHIFT/ALPHA controls.
- COMP, CMPLX, STAT, BASE-N, EQN, MATRIX, TABLE and VECTOR modes.
- Complex arithmetic, roots and specialized functions; linears with unique/inconsistent/dependent classification; degree 2–4 polynomial roots.
- Matrix and vector operations; scalar and matrix powers; numerical derivative/integral/summation and Newton SOLVE.
- Regression (linear, quadratic, logarithmic, exponential, power, inverse), frequency-weighted stats and normal P/Q/R.
- 40 modern scientific constants and 40 practical unit-conversion directions.
- Per-feature audit with 250 entries (v1.0); on-device user guide, function reference and audit.
- 212 plain-Java regression checks and UI source-signature compilation check.
- Full Android build/device UI verification remains outstanding.

## v1.7 — LCD grid and register workflows

- CW MatA–MatD up to 4×4 and ES MatA–MatC up to 3×3, with variable, size and matrix-cell LCD screens.
- CW VctA–VctD and ES VctA–VctC with vector component grid and direct `dot`, `cross`, `norm`, `unit`, `angle` expressions.
- Equation 2–4 unknown and polynomial degree 2–8 coefficient grids, horizontally scrolling for 5–9 coefficients.
- CW CATALOG exposes MatD/VctD and answer registers in context.
- AC/BACK grid controls no longer implicitly destroy entered values.
- 874 JVM assertions, Android source signature compile and static keypad geometry checks pass. No actual Android APK/device test in this environment.
- See `REAL_CALCULATOR_DIFFERENCES_v1_7.md` for remaining firmware parity gaps.
