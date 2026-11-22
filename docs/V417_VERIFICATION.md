# NovaCalc v4.17 verification and outstanding gaps

## Scope and code changes

| Area | Source file | Verified action |
|---|---|---|
| Permutations/combinations | `MainActivity.java`, `CombinatoricsNotation.java`, `NaturalMathLayout.java`, `CalculatorSkin.java` | `nPr`/`nCr` input operates infix; MathIO/LineIO show P/C without duplicated n/r; AST remains unchanged |
| ON/off handling | `MainActivity.java`, `CalculatorSkin.java` | OFF intercepts the current mode and profile overlay; ON responds to small touch drift and is independent of overlays |
| Pictograms | `CalculatorSkin.java` | BACK, ×10ˣ, S⇔D and FORMAT drawn with Canvas primitives |
| CW Complex | `MainActivity.java` | TOOLS selection changes and persists polar/rectangular result setting |
| Cross-mode sample flows | `V417PowerCombinatoricsModesUiTest.java` | Table, Spreadsheet, Equation Solver and ordinary Calculate key sequences |

## Source-level checks

- `scripts/check_android_sources_with_stubs.sh` compiles Java against minimal test stubs, including the Android `ACTION_CANCEL` constant.
- `scripts/test_engine.sh` runs inherited Java math and AST regressions.
- `scripts/test_ui_paths.sh` runs inherited UI regressions plus the v4.17 test.
- `scripts/check_keypad_geometry.py` and `scripts/check_no_legacy_parser.py` check geometry/AST architecture.

## Important limitations

- Casio's fx-991CW requires a long press on its physical ON key. NovaCalc uses a single tap because it is a touchscreen application; this is an intentional usability difference.
- Exact pixel-for-pixel key artwork requires user screenshots of actual physical calculator or comparison captures and a native Android renderer. Current source-level Canvas checks prove only that drawing paths exist.
- Android SDK, Gradle APK compilation, actual Android 8 compatibility, and on-device touch behavior were not verified in this environment.
- Table, Spreadsheet, Complex, Equation and Calculate have broad inherited coverage, but no suite tests every key sequence, numerical limit or firmware-specific edge case.

## Results from the v4.17 source snapshot

| Verification | Result |
|---|---|
| `bash scripts/test_engine.sh` | PASS (run independently after changes) |
| `bash scripts/test_ui_paths.sh` | PASS (independent run on final source snapshot) |
| `V417PowerCombinatoricsModesUiTest` | PASS: 51 assertions |
| Production UI replay | PASS: 4,180 onKey replay events (4,227 UI-path assertions) |
| Keypad geometry | PASS: ES and CW, portrait and landscape |
| Source-level Android stub Java compilation | PASS |
| `scripts/check_no_legacy_parser.py` | PASS |
| All `scripts/check_*.py` static checks | PASS: 11 scripts |
| `minSdk` | 26 retained |
| Native Gradle + Android SDK APK build | NOT RUN: Android SDK not available in this environment |

A combined engine-plus-UI invocation hit the execution timeout. Its engine component passed; the full UI suite was subsequently run separately and passed. Treat this as two independent test passes, not a completed combined run.
