# NovaCalc v4.14 — Verification and remaining gaps

## Baseline and design

Based on the full v4.13 source, keeping the AST-only MathIODocument/MathIOEvaluator calculation path. Separate ES and CW physical key maps remain, with Android 8.0 API 26 minimum, compile SDK 35 and target SDK 35.

## Source-level changes

1. CW Statistics: DEL deletes the selected row; TOOLS presents Edit/Frequency/Sort. Edit has Insert Row and Delete All; Frequency presents On/Off and only clears data when the setting changes. The inherited regression calculations, single-variable results and data retention rules are unchanged.
2. Distribution Variable/List: whole-number expression inputs accepted for integer parameters (N and x), with no floating-point truncation; list x accepts decimal whole-number spelling (2.0). Invalid negative x in a List produces per-row ERROR, not a global failure. Inverse Normal result uses xInv label.
3. CW Solver: separate typed initial guess and continued iteration value; Exit returns to the typed guess; normal convergence behavior is unchanged.
4. LCD MathIO: Euler constant `exp(1)` draws as `e` when not editing its internal exponent. Nonconstant exponentials and ten-powers remain math-layout nodes, with no alternate scalar evaluator.

## Tests and expected environment

- `V414StatsDistributionSolverSymbolsUiTest.java`: 31 UI assertions (production onKey sequences and source-level rendering models).
- `V414EquationDistributionStatisticsEngineTest.java`: 33 deterministic engine checks (Solver, probability, Statistics and glyphs).
- `scripts/test_engine.sh`: PASSED (inherited numerical/AST suite and 33 new v4.14 assertions).
- `scripts/test_ui_paths.sh`: PASSED (inherited source-level UI suite, including 3,634 key replays, and 31 new v4.14 assertions).
- `scripts/check_keypad_geometry.py`: PASSED all four layouts and 14 viewport mappings per layout.
- All 12 `scripts/check*.py` static/source verifiers: PASSED.
- Java UI sources compiled against Android API stubs: PASSED; this is not a Gradle/SDK compilation.
- `scripts/build_windows.ps1` includes the new tests but needs a Windows host with a correctly configured JDK 17+ and Android SDK to build an APK.

## Unverified / known limitations

- No physical fx-991CW / fx-991ES side-by-side screenshots or tactile key verification in this environment.
- No native Android SDK Gradle APK compilation or runtime/emulator verification here.
- No claim that every submenu in all thirteen CW apps has been exhaustively compared. This pass focuses on the four specified areas.
- Real LCD bitmap fonts, glyph kerning, housing artwork, and key art may still differ on real screen sizes despite passing source-level geometry checks.
- Equation Solver is approximate Newton iteration, and its exact convergence limits/rounding can differ from Casio hardware.
- Distribution calculations use the existing floating-point probability engine; their rounding may differ from the physical calculator.
