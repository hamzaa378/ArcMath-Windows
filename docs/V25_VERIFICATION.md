# NovaCalc v2.5 — Verification record

**Scope:** Source and math regression checks, not installed APK testing.

- **2,261 passing JVM assertions** across the retained engine test suite and three new v2.5 test classes. No Java mathematical regression failures in the final run.
- v2.5 new classes: `V25PolynomialParityTest`, `V25MathIOEntryTest`, `V25SpreadsheetReferenceTest`.
- **Android Java source compilation against minimal API stubs:** PASS. These stubs do not reproduce the Android SDK or emulator.
- **Static keypad geometry:** PASS for ES/CW portrait and landscape across 14 synthetic viewport sizes.
- **Source workflow contracts:** PASS: `check_v24_workflow.py`, `check_v23_parity.py`, `check_ui_flow.py`, `check_v22_manual_paths.py`, `check_v2_ui_contracts.py`.
- **Native Android Gradle build:** NOT RUN: complete Android SDK/build environment unavailable here.
- **APK installation / actual touchscreen testing:** NOT RUN.
- **Pixel/behavior comparisons to physical hardware:** PARTIAL. Manufacturer manuals informed the changes, but no exhaustive side-by-side hardware acceptance run was performed.

For actual Android compatibility, build using `scripts/build_windows.ps1` with JDK 17 and Android SDK Platform 35, then run the steps in `docs/V25_USER_PHONE_TESTS.md` on your phone (Android 10 or later).
