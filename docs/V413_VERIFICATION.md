# NovaCalc v4.13 verification and known limits

## Scope and corrections

- Fixed physical CW SHIFT + DEL -> INS, including MathIO one-shot insertion and LineIO overwrite, and removed the erroneous INS shortcut from CW SHIFT + multiplication. CW multiplication still works normally. The ES SHIFT + multiplication (nPr) remains available.
- Fixed Equation Solver's shifted left parenthesis (`=`) input and prevented unsupported shifted operations from falling through to ordinary input in forms/Statistics.
- Fixed SHIFT + AC power-off dispatch while nested in CATALOG, Solver parameter forms and Statistics data tables.
- Fixed MathIO rendering of `E`-notation so values such as `1.25E-3` appear as `1.25 × 10` with an exponent drawn as superscript, with calculator expression and AST computation preserved.
- Added *explicit NovaCalc extras* for 10ˣ and eˣ in Function Analysis CATALOG. These are source-app conveniences, not claims of firmware-identical CW menu entries. 10ˣ builds a MathIO AST power template, not an exponential e^x.

## Verified 2026-11-06 in local Java/JVM environment

| Verification | Outcome |
|---|---|
| `bash scripts/test_engine.sh` | PASS, including **165 v4.13** scientific-notation LCD and AST checks |
| `bash scripts/test_ui_paths.sh` | PASS, including **33 v4.13** UI key/menu assertions |
| Production UI replay under Android stubs | PASS, **3,634 key replays**, **1,248 menu screens**, **121 distinct menu signatures** (3,671 main replay assertions) |
| `python3 scripts/check_keypad_geometry.py` | PASS, ES/CW portrait and landscape |
| `python3 scripts/check_no_legacy_parser.py` | PASS, authoritative AST scalar path |
| `python3 scripts/check_ui_flow.py` | PASS, static contracts |
| `python3 scripts/check_v30_integration.py` | PASS, static contracts |
| `python3 scripts/check_v31_display.py` | PASS, static contracts |
| Gradle config inspection | `minSdk=26`, `targetSdk=35`, `compileSdk=35`, `versionName=4.13.0` |

These are **source/JVM checks** that compile Android-facing Java code against stub classes, not an Android SDK/Gradle build. The test matrix does not demonstrate literal exhaustiveness for every physical button permutation or every submenu state.

## Not verified here

1. Native Android APK compilation and installation, including runtime on an Android 8.0 device. This environment lacks a configured Android SDK and emulator.
2. Pixel-level, physical-key, font, spacing, and LCD glyph parity on real fx-991ES/fx-991CW hardware.
3. Every possible numeric boundary case, every emulator interaction, every persistent-app state, or all CATALOG/tool variations. Source regressions cover many sampled paths but do not mathematically exhaust the state machine.

## Reproduce

```sh
bash scripts/test_engine.sh
bash scripts/test_ui_paths.sh
python3 scripts/check_keypad_geometry.py
python3 scripts/check_no_legacy_parser.py
```

Windows verification entry point: `scripts/build_windows.ps1` (requires an installed compatible JDK, Gradle, and Android SDK for native Android build). Do not report a successful Windows build until it has been executed on Windows.
