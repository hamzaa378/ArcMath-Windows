# Test plan and verification record — v1.2

## Automated checks executed on source

- `bash ./scripts/test_engine.sh` → **212 original mathematical assertions PASS**, **90 v1.1 regression assertions PASS**, **134 new CW/viewport assertions PASS**.
- `bash ./scripts/check_android_sources_with_stubs.sh` → Java code **compiles against minimal local Android signature stubs**. This catches Java syntax and type mistakes but is **not** a full Android SDK compile.
- `python scripts/build_docs.py` → generates 300 entries in CSV, HTML and Markdown; statuses denote source capabilities and gaps rather than individual device-validated functions.
- `minSdk=29` → **Android 10 minimum** in `app/build.gradle`; API 29 runtime installation not performed here.

## Not yet executed in this environment

- Real Android Gradle `assembleDebug` for v1.2, Kotlin/Java resource packaging and DEX build.
- Installation, app launch, rotation and tap tests on physical Android 10/11/12/13/14/15 devices or emulator.
- Screen reader/TalkBack, variable font scale, keyboard dismissal and system-bar inset evaluation.
- Automated Android instrumentation, UI screenshots and Play Store publication validation.

User confirmed that v1.1 compiled successfully on their Windows setup. This should help us validate v1.2 on that machine but does **not** prove v1.2 compiled or ran there.

## Windows acceptance

1. Run `powershell.exe -ExecutionPolicy Bypass -File .\scripts\build_windows.ps1` from the new extracted root.
2. Ensure all three Java test suites print PASS and `BUILD SUCCESSFUL` follows; check the output APK path.
3. Install on Android 10+ phone or emulator.
4. Follow [ANDROID_DEVICE_TEST_MATRIX.md](ANDROID_DEVICE_TEST_MATRIX.md) and [CW_UI_AND_APP_GUIDE.md](CW_UI_AND_APP_GUIDE.md).
5. Do not mark the release device-verified until physical key taps, all 13 app entry points and portrait/landscape modes work on actual devices.
