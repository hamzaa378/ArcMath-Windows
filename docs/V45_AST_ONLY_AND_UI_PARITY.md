# NovaCalc Android v4.5 — one AST-based scalar engine, preserved ES/CW interfaces

## What changed

* Removed the old recursive-descent expression parser from `Expression.java`. It is now an API adapter for `MathIOEvaluator` plus the pre-existing elementary numerical functions. No source expression is evaluated by the removed parser.
* Unified scalar LineIO, MathIO, single-expression dialogs and colon-separated statement calculations through `MathIODocument` and `MathIOEvaluator`. Statements are split only at the top level. Each statement evaluates from its own syntax tree with the previous answer available as `Ans`.
* Removed the `MathIOEvaluator.calculate` fallback to the old expression parser. Unsupported tokens now cause a clear syntax error rather than unexpectedly switching evaluation engines.
* Kept the AST tree as the owner of structural MathIO editing, template fields, grouped function arguments, cursor navigation, selection and undo/redo.
* Supported both AST-native calculus and ordinary function-call calculus, mixed numbers, and registered `f(x)` / `g(x)` nested expressions. A single unclosed trailing input expression may be evaluated using virtual parenthesis closure, without rewriting the entered text.
* Preserved implicit multiplication precedence and signed scientific notation in both model profiles. Added syntax-error mapping for unsupported tokens.
* Retained v4.4 CW HOME app ordering, Ratio, Simul Equation, Polynomial, Inequality, Distribution, Matrix, Vector, Base-N, and the separate fx-991ES MODE/SHIFT routes. Regressions were checked through the actual `MainActivity.onKey` method and Android stub controls.
* Advanced Android version metadata to 4.5.0 and added tests to Windows build script. Corrected Windows `-SkipTests` scope so it skips the test groups consistently.

## Verification in this environment

| Check | Evidence | Result |
|---|---|---|
| Inherited mathematical and AST suites | `bash scripts/test_engine.sh` | PASS |
| New AST-only, calculus, function and statement checks | `V45UnifiedAstTest` | PASS, 146 assertions |
| New physical ES/CW and MathIO/LineIO key checks | `V45UnifiedUiTest` | PASS, 53 assertions |
| Inherited simulated UI replay | `UiPathReplayTest` | PASS, 3,649 assertions and 3,598 key replays |
| Visual typography, mode menus and hit geometry | `V44PhysicalVisualUiTest` | PASS, 465 assertions |
| Keycap overlap/layout across viewports | `python scripts/check_keypad_geometry.py` | PASS, 4 layouts × 14 viewport mappings |
| All Java Android application sources | `bash scripts/check_android_sources_with_stubs.sh` | PASS, against minimal Android API signatures |
| Static UI integration audits | `scripts/check_ui_flow.py`, `scripts/check_v30_integration.py`, `scripts/check_v31_display.py`, `scripts/check_v32_ui_contract.py`, `scripts/check_v33_catalog_table.py` | PASS |
| Removal of old scalar parser | `python scripts/check_no_legacy_parser.py` | PASS, 10 guards |
| Separate differential comparison against original v4.4 expression evaluator | 4,019 seeded calculations, including exponent, trig, root, ratio arithmetic, power, combinatorial and logarithmic formulas | PASS, zero numerical or error-status differences (1e-11 relative / 1e-10 absolute tolerance) |
| Full Android Gradle `assembleDebug`, APK and actual device | Android SDK/Gradle not available here | NOT RUN |
| Side-by-side original fx-991CW/fx-991ES pixel and hardware workflow comparison | Original hardware/photographs not supplied | NOT RUN |

## Remaining parity work

Removing the legacy scalar parser is complete for the code paths described above, but **full physical calculator feature parity is not established**. The Matrix/Vector/Base-N/Spreadsheet modes keep their dedicated, domain-specific grammars, which are not the deleted scalar parser. MathIO still has a lexical tokenizer inside its AST evaluator, as required to evaluate plain number/operator leaves. Unsupported symbolic expressions are deliberately displayed numerically rather than invented as exact forms. Hardware precision and rounding, full menus and all secondary keys, physical LCD font metrics, touch accuracy on 6.1–6.7-inch phones, and full native Android operation still need original-calculator/device validation. QR and accessibility extras remain excluded from the requested scope.

## Build and test

On Linux/macOS with JDK 17+:

```sh
bash scripts/test_engine.sh
bash scripts/test_ui_paths.sh
python scripts/check_keypad_geometry.py
```

On a Windows host with a supported JDK and Android SDK 35, run:

```powershell
powershell.exe -ExecutionPolicy Bypass -File .\scripts\build_windows.ps1
```

The Windows script calls Gradle for `assembleDebug`; its successful completion must be verified locally. This source archive is **not** an APK.

## Behavioral reference

Original fx-991CW installed-app ordering: https://support.casio.com/global/en/calc/manual/fx-570CW_991CW_en/calculator_apps_and_menus/calculator_apps.html

The model and firmware revisions must be matched exactly during hardware verification; later CW variants do not necessarily have the same HOME order or supported features.
