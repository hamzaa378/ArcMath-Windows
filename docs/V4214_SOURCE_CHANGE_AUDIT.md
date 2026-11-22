# v4.21.4 source change and physical-mode isolation audit

The source-only baseline is v4.21.3. SHA-256 hashes were compared against the original ZIP. All existing **production** Java files except `MainActivity.java`, `EnhancedGraphWorkspace.java` and `CalculatorSkin.java` are byte-identical. `MainActivity` and `CalculatorSkin` changes are confined to Enhanced graph functionality, with no edits to physical calculator source engines or keypad layout classes. This is **source-level isolation**, not hardware parity certification.

## Modified existing files

- `README.md`
- `app/build.gradle`
- `app/src/main/java/com/novacalc/app/MainActivity.java`
- `app/src/main/java/com/novacalc/app/math/EnhancedGraphWorkspace.java`
- `app/src/main/java/com/novacalc/app/ui/CalculatorSkin.java`
- `engine-tests/V4213EnhancedScatterUiTest.java`
- `engine-tests/android-stubs/android/content/Context.java`
- `scripts/build_windows.ps1`
- `scripts/test_engine.sh`
- `scripts/test_ui_paths.sh`

## Added files (excluding logs)

- `docs/V4214_DEVICE_ACCEPTANCE.md`
- `docs/V4214_RELEASE_AND_VERIFICATION.md`
- `engine-tests/V4214EnhancedAdvancedGraphTest.java`
- `engine-tests/V4214EnhancedAdvancedGraphUiTest.java`
- `engine-tests/android-stubs/android/content/ClipData.java`
- `engine-tests/android-stubs/android/content/ClipboardManager.java`
- `scripts/test_v4214_focus.sh`

## Deleted files

None

Physical-mode-related Java files that remain byte-identical: 72 existing production Java files (including all non-Enhanced mathematical and keypad classes). The exact original archive remains available as the rollback baseline.
