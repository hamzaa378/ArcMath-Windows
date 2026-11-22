# NovaCalc Android v4.18.4 — Verification record

- Source baseline: v4.18.3 Enhanced CW.
- Full UI source-level regression runner: PASS (`bash scripts/test_ui_paths.sh`).
- Full numerical/AST regression runner: PASS (`bash scripts/test_engine.sh`).
- New v4.18.4 LCD and menu-state assertions: 78 PASS.
- New v4.18.4 physical CW HOME/key artwork assertions: 58 PASS.
- Static source/geometry checks: 11/11 scripts PASS.
- Android Java source compilation against project API stubs: PASS.
- Minimum SDK: Android 8.0, API 26 (unchanged).
- Preserved features: three profiles (ES, CW, Enhanced), AST-only scalar evaluation, existing modes/history.

**Not tested:** Native Gradle/Android SDK APK build, device runtime on Android 8, screenshot pixel parity, physical fx-991CW or ES key-by-key hardware comparison. These are separate release gates.

Reference used for icon concepts: fx-991CW/fx-570CW original English Casio User’s Guide, HOME and installed app icon pages (13, 17-19). All code artwork was reconstructed as original Canvas vector geometry.
