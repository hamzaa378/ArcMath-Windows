# NovaCalc v4.21.1 verification, 2026-11-07

Verified on this Linux x86-64 build host:

- JDK 17-targeted `javac` compilation and runnable JAR self-test: PASS.
- DesktopModelTest: 27 assertions PASS.
- DesktopModeServiceTest: 59 mode-engine assertions PASS.
- V421DesktopParityTest: 29 assertions PASS.
- Legacy parser exclusion checks: PASS.
- Swing desktop window startup under Xvfb: PASS.
- SwingUiSmokeTest physical-face mouse/key flows: PASS.
- ModeWorkspaceSmokeTest: 8 ES + 13 CW app selections, no new top-level windows on mode navigation, 4 live calculations, in-place field edits via drawn keypad, BACK/F5 editor reuse: PASS.
- Linux native `jpackage` app-image build, executable `--self-test`, Xvfb GUI startup: PASS.
- Debian package build, extraction and extracted native launcher self-test: PASS.
- Original Android v4.18.3 source SHA256 manifest: 205 files identical.

Not executed here:

- Windows `jpackage` native executable and NSIS installer build, Windows GUI smoke test, per-user/all-users elevation/uninstall tests.
- Installation on actual Debian-based distributions or other Linux distributions, and full cross-distro/high-DPI checks.
- JavaFX SDK compile and runtime checks.
- Android Gradle/SDK emulator APK testing (Android source unchanged).
- Complete device-perfect hardware/UI/menu parity (v4.22 scope).
