# NovaCalc v1.9 verification scope

**Source-level results:** 1,105 JVM assertions pass, across 13 independent Java regression classes. This includes 46 new fraction/power/editor tests, 28 new statistics-flow/format tests and the previous 1,031 checks. These cover mathematical operations and pure-Java state models; they are not all separate physical-key scenarios.

The app source compiles against **minimal Android API signature stubs**. ES/CW portrait and landscape geometry passes authored-viewport static checks (6 viewports per profile/orientation), and the source UI-flow guard checks pass. These tests do not run the Android UI.

**NOT YET VERIFIED:** a real Android Gradle `assembleDebug` build of v1.9; installing the new APK on physical Android 10/11/12/13/14/15/16 devices; screenshot-based layout parity; gesture/hitbox behavior under real insets, fonts and accessibility; the complete Casio physical-calculator parity matrix.

## Local Windows procedure

1. Open PowerShell in the extracted `NovaCalc_Android_v1_9` directory.
2. Run `powershell.exe -ExecutionPolicy Bypass -File .\scripts\build_windows.ps1`.
3. Confirm the mathematical assertions and Gradle `assembleDebug` both pass.
4. Confirm `app\build\outputs\apk\debug\app-debug.apk` exists.
5. On Android 10+ test ES `2 xʸ 3 =`, `2 x² =`, `13 a b/c 4 =`, SHIFT fraction input, S⇔D, SHIFT S⇔D; then CW equivalents with EXE and FORMAT.
6. In CW Statistics, enter 1–5, press EXE again (with an inactive cell editor), select 1-Var Results, verify mean 3, Q1 1.5, Med 3, Q3 4.5 and formatted values without redundant zeroes.
7. Capture any differences from the hardware calculator and record the exact keys pressed, profile, mode and screenshots.

Do not call this release build-verified until `assembleDebug` and actual device acceptance tests pass.
