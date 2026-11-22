# v3.9 Verification summary

Run against the v3.9 source project in this environment:

- `bash scripts/test_engine.sh` — **PASS**, retained math suites (including 24,279 structural MathIO assertions, 3,114 v3.8 AST/touch geometry assertions and 1,371 v3.7 acceptance assertions) plus **26** new v3.9 numerical assertions.
- `bash scripts/test_ui_paths.sh` — **PASS**, 3,347 inherited menu-path assertions and 3,274 production `MainActivity.onKey` replays, plus **57** new v3.9 documented mode/key workflow assertions. Inherited specific UI tests also passed.
- `bash scripts/check_android_sources_with_stubs.sh` — **PASS**, production Java source compiles using minimal Android API stubs, which are not the Android SDK.
- Nine legacy integration/manual/geometry scripts — **PASS** (source/geometry contracts only, no Android runtime).
- New UI replay CSV: `docs/V39_UI_SOURCE_PATH_REPLAY.csv`.

**Verification boundary:** These tests cannot establish full firmware parity, pixel-level matching, physical keys, numerical behavior in every extreme input, Android installation, or actual handheld calculator comparison. This environment has JDK 21 but no configured Android SDK/Gradle build installation. No `assembleDebug` build or emulator/phone test was completed. QR functionality and accessibility are outside this release's requested scope.

**Relevant source changes:** `MainActivity.java`, `CWMath.java`, `EquationSolver.java`, `CalculatorGrid.java`, `BaseNCalculator.java`, `MathIOEvaluator.java`, `MathIODocument.java`, updated tests and build scripts. See `V39_MODE_MATHIO_PARITY.md` for details and remaining gaps.
