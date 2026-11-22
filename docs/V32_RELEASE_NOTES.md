# NovaCalc v3.2: interface reconciliation

Release type: **source-code update, not an Android-hardware-certified APK**. User request: improve physical-looking HOME menu icons, fraction/power/root key artwork, gold SHIFT legend readability, keypad placement and menu behavior; keep ES/CW physical-menu paths distinct; QR behavior excluded.

## Files changed

- `CalculatorSkin.java`: vector icon renderer for all thirteen CW HOME apps; drawn fraction and shifted fraction template, root/power/square/log, settings and controller symbols; separate yellow legend strip; raised keycaps; reworked CW portrait top controls; menu-size-aware rendering + taps; retained highlighted parent item API.
- `MainActivity.java`: 100/108/116% LCD/menu text preference, default Large SHIFT legend, persistent setting, submenu-selection restoration; original calculation actions retained.
- `PhysicalKeyMap.java`: CW mixed-fraction label communicates a dedicated shifted mixed-fraction pictogram; SHIFT action still invokes mixed-number template.
- `scripts/check_keypad_geometry.py`: updated CW portrait exact touch rectangles and central nav checks.
- `scripts/check_v32_ui_contract.py`: verifies new UI routes and icon coverage.
- Static contracts updated for intentional v3.2 changes to positions/shift legend text and version.
- Android versionCode 32 / versionName 3.2.0.

## Verification evidence

- 2,396 existing JVM regression assertions passed in 25 individual suites or grouped runs.
- Stub compilation of Android Java sources passed.
- Four layouts and 14 viewport geometry projections passed, with non-overlap and clipping checks.
- v3.2 UI static contracts: 12 passed; earlier v3.1, v3.0 and v1.7 compatibility contracts retained and passing.
- **Not verified:** full native Android Gradle build, emulator or real-device visuals, pixel-diff against both physical keyboards, TalkBack nodes, exact all-key/firmware navigation. The original CW firmware HOME glyphs have not been bundled; displayed artwork is independently drawn.
