# NovaCalc v3.8 — Verification and release boundary

**Baseline:** extracted v3.7 MathIO source archive. The v3.8 changes are isolated to the MathIO document, renderer, `MainActivity` key handling, `CalculatorSkin` LCD touch routing, Android JVM test stubs, new regression suites and release scripts; the original ES/CW mode implementations remain in place.

## Executed in the source environment

- `bash scripts/test_engine.sh`: all prior mathematical, structured MathIO, CATALOG, TABLE, SHIFT/ALPHA, fraction, polynomial and statistics checks passed, plus **3,114 new v3.8 AST/selection/hit-testing assertions**, including 900 randomized structural-replacement round trips.
- `bash scripts/test_ui_paths.sh`: 3,187 existing UI-path assertions, 2,982 bounded production key replays, 38 new `MainActivity` selection assertions, and 10 new `CalculatorSkin.onTouchEvent` assertions passed. These use local Android API signature doubles; they are not emulator/instrumented tests.
- `bash scripts/check_android_sources_with_stubs.sh`: passed.
- `scripts/check_keypad_geometry.py`: all four key layouts across 14 modeled viewports passed overlap, bounds and mapping checks.
- Additional legacy integration contracts: all 10 retained Python static check scripts passed.
- ZIP integrity and an extracted-source rerun: recorded as part of final packaging validation, not an APK build.

## Not performed

No Android SDK Platform 35 / Gradle APK compilation in this container. No installation on Android 10 or newer, gesture/DPI rendering check, font and cutout comparison, TalkBack scanner, physical fx-991ES/fx-991CW test, or Casio internal precision/error boundary audit. Original QR remains intentionally excluded.

**Do not treat passing test counts as a quantified percentage of firmware parity.** For real-world acceptance, run `powershell.exe -ExecutionPolicy Bypass -File .\scripts\build_windows.ps1` with Android SDK Platform 35 and JDK 17, install the resulting APK, then compare MathI/MathO and LineI/LineO scenarios on both physical calculator models.
