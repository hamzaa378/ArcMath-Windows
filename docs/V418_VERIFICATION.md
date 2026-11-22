# NovaCalc v4.18 — source-level verification record

## Scope

- Original v4.17 AST engine, mode features, and ES/CW keypad paths retained.
- Distribution list P values now use a compact scientific grid preview rather than a misleading trailing-digit abbreviation.
- Long selected values in Distribution, Statistics, Table and Spreadsheet expose a short approximate preview and unabridged subsequent pages.
- Long Distribution result pages respond to horizontal paging and reset on new results.
- Result screens clear stale Distribution/Table overlays so the new result is not obscured.
- LCD selected-detail line uses exact 12pt rendering rather than calling a function that enforces a 13pt minimum.

## Executed checks (this release)

- `bash scripts/test_engine.sh`: completed, exit **0**, includes **101 new v4.18 numeric/page assertions**.
- `bash scripts/test_ui_paths.sh`: completed, exit **0**, includes **12 new v4.18 renderer/gesture integration assertions** and inherited key-sequence suites.
- Java source compilation against Android API signature stubs: **passed**.
- All 11 `scripts/check_*.py` source checks: **passed**.
- ES/CW keypad portrait/landscape geometry check: **passed**.
- AST-only/legacy parser removal: **passed**.
- Android minSdk: **26**. targetSdk / compileSdk: **35**.

## Not performed

Native Android SDK/Gradle APK build, Android 8 device runtime, hardware Casio LCD screenshot comparison, and native Windows/Linux desktop builds. The test stubs are not evidence of native Android parity.
