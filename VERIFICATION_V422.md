# v4.22.0 verification record (2026-11-07)

## Verified on this Linux build host

- Desktop JDK Java 17-compatible compilation, runnable JAR self-test: PASS.
- JDK desktop tests: 27 + 59 + 29 + 45 + 340 + 23 assertions PASS.
- Production Android `MainActivity` vs desktop differential menus: 91 assertions PASS.
- JVM source inspection confirms no legacy secondary scalar parser was introduced.
- Java2D ES/CW desktop GUI and mode routes under Xvfb: PASS.
- Inherited full Android mathematical engine test suite: PASS.
- Inherited Android UI-path suite under JVM Android stubs: PASS (not a device/emulator build).
- Android v4.18.3 source integrity: 205 files identical.
- Linux `jpackage` application image: built, launcher self-test PASS; Xvfb GUI startup PASS.
- Linux portable `.tar.xz`: built with bundled runtime.
- Debian `amd64` `.deb`: built, metadata and extracted native launcher self-test PASS. **Not installed on an actual Debian host.**

## Not verified

- Windows Java/GUI build, NSIS installer compilation, per-user/all-users installations and uninstallation for **v4.22**: requires a native Windows host.
- Actual Android APK build / Android 8 emulator or hardware runtime.
- Fedora, Arch, Mint, Ubuntu, Debian native installation on each individual distro.
- Every one of the original mobile UI's physical key flows, menus, state retention, exact rendering, and error-recovery edge cases.
- Optional JavaFX adapter compilation/runtime with an installed OpenJFX SDK. The verified production desktop runtime uses Swing/Java2D.

The complete differential and mode-by-mode limitations are documented in `PARITY_AUDIT_V422.md`.
