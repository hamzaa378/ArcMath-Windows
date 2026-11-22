# v4.21.26 Four Original-Calculator Parity — Technical Handover

## Scope and independent identities
- Scientific Classic targets **original fx-991ES**, not ES PLUS.
- Scientific Menu targets **original fx-991CW**, not later CW+ revisions.
- Business Review targets **DJ-120D**, Business Compact targets **MJ-12D**, not their Plus/Da/120D successors.
- Advanced/Enhanced is the **only** mode permitted extra mathematics, graphs, finance, scripts and practical tools. App-level accessibility (haptics/sound/font sizing) is allowed on all five modes.
- Do **not** claim a feature is verified on original hardware. User does not currently have all four original devices; hardware acceptance intentionally deferred.

## Changed source, purpose, and tests
1. `math/CwFormatMenu.java`: context-aware FORMAT choices, Prime Factor restricted to Calculate and 2..9,999,999,999 integer results. Historical boolean overload preserved for old source tests.
2. `math/CWMath.java`: 10-digit input cap; supports physical partial-factor display when large factors must stay enclosed in parentheses. Example 2×1009² displays as `2 × (1018081)`.
3. `math/FractionMath.java`: prevent 1E-12, -1E-13 and similar nonzero answers from being misrepresented as exact 0/1.
4. `math/PhysicalSexagesimalDisplay.java` (new): a pure-Java DMS normalizer; seconds rounded for the display, carry across seconds and minutes, negative sign support, nonfinite-range rejection.
5. `MainActivity.java`: use app-context FORMAT menu, retain the original result for BACK conversion cancellation, send DMS through the new physical display utility, retain invalid physical form values and return to them through BACK. No new physical key mappings.
6. `engine-tests/V42126PhysicalParityMathTest.java` (new) and `V42126PhysicalInputOutputUiTest.java` (new): deterministic exact results, invalid inputs, submenu and activity navigation, all four profile smoke tests.
7. Release-specific Windows/Linux regressions, SHA256 inventory, verification and Android build helpers.

## Source verification
- New mathematical/display tests: **255 assertions PASS**.
- New source-level UI/input tests: **30 assertions PASS**.
- Previously established inherited v4.21.13–25 focused numerical, Advanced UI and haptic checks: PASS when run as v4.21.25 source gate before regenerating the manifest; legacy final manifest naturally fails on the newly changed source.
- Older targeted source-level passes: CWRegressionTest 135; CommercialCalculator manual/edge 102; commercial display/input 76; 150-step correction 94; physical submenu 35; old menu overlay 76; commercial display UI 26; commercial keypad UI 53; full four-profile acceptance audit 114.
- Six historical physical sources in V4219 hash records retain their prescribed relationship: five match byte-for-byte, while the commercial screen contains only the previously approved feedback/settings additions. Neither the commercial engine nor the physical key maps changed.
- Native v4.21.26 APK and physical-device acceptance: NOT TESTED here.

## Known limitations and priority next steps
1. Complete handwritten official-manual golden examples for every mode/app and submenu, including output layout and error-caret placement; test original fx-991ES separately from ES PLUS.
2. CW's proprietary QR handoff is not implemented. Full original-firmware parity cannot be claimed.
3. CW's precise results, total 10-digit fraction-layout constraints, all FORMAT conversions and ENG conversion controls require more full-screen checks.
4. ES/CW MathIO tree selection, all SHIFT/ALPHA combinations, HOME/SETTINGS/CATALOG and equation/inequality distribution flows must be tested at every submenu and result screen.
5. DJ/MJ number-display indicators, DISP layout, 150-step playback timing, correction semantics and key artwork need annotated photo/video comparison and phone acceptance.
6. Manual screenshots/videos/reports from Reddit and forums are **secondary usability evidence**, not proof of original-hardware behavior. Prefer official manuals for expected key sequences and calculation outputs.
7. Test actual Android 8/modern Android, portrait/landscape, accessibility, and persistent haptic defaults. Preserve last user-verified APK until the new APK builds and passes runtime acceptance.

## Release preservation
- Source rollback: `ArcMath_Studio_Android_v4_21_25_Universal_Key_Feedback_Source_PREDEVICE.zip`.
- User-confirmed native build fallback remains v4.21.19 until a newer version is reported successful.
- Do not modify the original V4219 hardware-source SHA file or historical v4.21.25 test evidence. New changes are narrowly documented and new v4.21.26 source hashes are generated independently.
