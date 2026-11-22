# Verification — NovaCalc Android v4.18.3

## Tests completed

- `scripts/test_engine.sh`: passed, full inherited mathematical/AST suite. Saved log: `novacalc_v4183_engine_final.log` (the complete engine stage of the combined run passed before the later UI stage timed out).
- `scripts/test_ui_paths.sh`: passed separately in the final run (exit 0); **3,639 path assertions**, **3,243 production onKey replays**, 1,279 menu screens and 116 unique menu signatures in its replay harness. These are source harness metrics, not a count of confirmed original Casio workflows.
- `V4183EnhancedProfileUiTest`: passed **37 direct assertions**, including both touch orientation paths, separate profiles, preserved CW/ES tool menus, history, quick app switching, result inspector, Table capacity selection, state cleanup, old long-press options, and original CW short-tap isolation.
- `scripts/check_android_sources_with_stubs.sh`: passed. All production Java/Android UI sources compile against the bundled minimal Android API 26-compatible stubs with Java 17.
- `scripts/check_no_legacy_parser.py`: passed. The old scalar string parser has not been reintroduced.
- `scripts/check_keypad_geometry.py`: passed for ES/CW portrait and landscape layouts. Enhanced uses the same CW geometry.
- Static integration/check scripts: all 11 passed after updating outdated version assertions and strengthening the Table-extension invariant.
- `app/build.gradle`: `versionCode 41803`, `versionName '4.18.3'`, `minSdk 26`, `compileSdk 35`, `targetSdk 35`.
- The combined final regression command exceeded its execution limit after its completed engine stage, so the UI stage was rerun independently to completion. Do not treat that timed-out combined command itself as a pass.

## Checks not performed

- **No native Gradle APK build** against a real Android SDK, no emulator/device execution, and no physical fx-991CW/fx-991ES visual screenshot comparison. These remain open acceptance gates.
- No Windows or Linux JavaFX application was compiled or run. This is a pre-v4.19 Android source patch.
- No claim of exact parity for all symbols, menu branches, error and precision edge cases.
