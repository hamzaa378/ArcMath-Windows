# v3.6 verification — 2026-11-06

This is a **source-level** verification report. Do not use it as evidence that the native Android APK has compiled or that either original Casio physical calculator has been tested.

## Tests executed successfully in the supplied source tree

- `bash scripts/test_engine.sh`: 2,787 retained JVM mathematical assertions plus 24,419 new v3.6 structured editing assertions (including 100 deterministic 22-step edit sequences, with multiple invariants checked per step).
- `bash scripts/test_ui_paths.sh`: 3,187 source UI menu-route assertions over 2,982 `MainActivity.onKey` replays; 17 v3.5 key-dispatcher assertions plus 18 additional v3.6 MathIO dispatcher assertions.
- `bash scripts/check_android_sources_with_stubs.sh`: production Android Java sources compiled with `javac --release 17` against **local minimal Android API signature stubs**.
- Existing static source-contract checks: `check_v30_integration.py`, `check_v31_display.py`, `check_ui_flow.py`, `check_v32_ui_contract.py`, `check_v33_catalog_table.py` all passed.
- `python scripts/check_keypad_geometry.py`: ES/CW portrait/landscape keypad rectangles fit at 14 simulated viewport sizes; overlapping/clipped key hitboxes not found.

## Specific new regression cases

- `logab(2,8) = 3`, `nroot(3,8) = 2`, `abs(-7) = 7` through the same `Expression` evaluator as the app.
- Fraction insertion *inside* square-root slot and 2D rendering of both fraction and radical bars.
- Structure-preserving DEL within an existing numerator/denominator; complete-template deletion at a template's end.
- Source round-trip, immutable parent/child nesting, caret within bounds, 2D layout that remains drawable after random edits.
- Mathematical upper/lower layout for both integral and summation templates.
- CW and ES real `MainActivity.onKey` routes for the fraction, base logarithm, index-root, absolute-value and INS function capture.

## Not performed, therefore NOT passed

- Android SDK/Gradle `assembleDebug`: Android SDK and Gradle tooling are absent in this verification container.
- APK installation/emulator runtime and device crash/logcat testing.
- Real fx-991ES/fx-991CW key-sequence and screenshot differential verification.
- Full per-key TalkBack accessibility, screen-reader focus, gesture/haptic timing, memory/precision/overflow differential tests.
- Exhaustive completeness proof of every MathIO expression, cursor position or model-specific error screen.

## Build on Windows

From the extracted project root, on JDK 17 and Android SDK Platform 35:

```powershell
powershell.exe -ExecutionPolicy Bypass -File .\scripts\build_windows.ps1
```

Do not report APK build success until Gradle exits with code zero and the built APK is installed and verified.
