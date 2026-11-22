# v4.0 verification and confidence boundaries

## Completed source-level tests

- `bash scripts/test_engine.sh`: **PASS**, all retained regression suites, including 24,279 v3.6 randomized MathIO assertions, 3,114 v3.8 AST/caret/touch checks, v3.9 mode tests, and **41 additional v4.0 mode/policy assertions**.
- `bash scripts/test_ui_paths.sh`: **PASS**, 3,649 UI navigation assertions and 3,598 production `MainActivity.onKey` key-path replays; plus retained focused UI suites and **56 new v4.0 production key/state assertions**.
- `bash scripts/check_android_sources_with_stubs.sh`: **PASS**, Java compilation with minimal Android signature stubs. These are not the Android SDK.
- Geometry: four ES/CW portrait/landscape layouts and 14 viewport mappings per layout pass non-overlap/clip tests.
- Legacy UI, TABLE, catalog, physical-key and source-integration contract scripts pass after updating outdated exact-string checks to the new v4.0 workflow, without removing the checks.
- The `V40_UI_SOURCE_PATH_REPLAY.csv` trace is regenerated from the application key dispatcher when running the UI suite.

## Evidence to keep with release

`engine-tests/V40ModeEngineTest.java`, `engine-tests/V40ModeUiTest.java`, `math/CwDistributionMenu.java`, `math/CwResetPolicy.java`, `scripts/test_engine.sh`, `scripts/test_ui_paths.sh`, `scripts/build_windows.ps1`, and `docs/V40_UI_SOURCE_PATH_REPLAY.csv`.

## Not completed here

Native Android Gradle `assembleDebug`, emulator installation, actual mobile-device touch testing, screenshot/pixel-accuracy comparison, original fx-991ES/fx-991CW manual key-by-key acceptance, real hardware numerical-differential tests, and TalkBack testing. Accessibility and proprietary QR features are outside the user-requested scope. Do **not** describe v4.0 as firmware-equivalent, installed, or APK-build verified on the strength of these JVM tests.
