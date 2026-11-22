# NovaCalc v4.21 verification record (2026-11-07)

## Actual checks executed on Linux x86-64

- `bash scripts/test_engine.sh`: **PASS**, inherited pure-Java engine suite, including v4.18 numeric-preview, AST, complex arithmetic, legacy parser rejection, symbolic processing, math editor, geometry and spreadsheet tests. Full stdout saved while building; this release does not claim that arbitrary edge cases were exhausted.
- `bash scripts/test_ui_paths.sh`: **PASS**, inherited source/UI test suite against **minimal Android API stubs**. Includes **44 v4.18.1**, **24 v4.18.2**, **37 v4.18.3** newer UI/profile assertions, in addition to previous UI tests. This is not a real Android SDK build/emulator test.
- `bash scripts/test_desktop.sh`: **PASS**, 27 shared state assertions, 59 desktop mode-engine checks, 29 new v4.21 profile/AST/history/display/Table-limit checks; headless desktop window launch; actual Java2D mouse/key geometry and CW HOME->Complex->SHIFT9 tests; four real Swing mode-workspace calculations.
- `bash scripts/package_linux.sh`: **PASS** on current Linux x86-64. JDK 21 `jpackage` produced a bundled-runtime app-image; its `NovaCalc/bin/NovaCalc --self-test` passed; native window remained active under Xvfb without logged errors.
- `bash scripts/package_linux_deb.sh`: **PASS** for package construction, `dpkg-deb` extraction and the extracted launcher self-test. Systemwide `.deb` installation (APT/dpkg and desktop launcher/upgrade/remove) was NOT performed.
- `scripts/check_v4183_source_integrity.py`: **PASS**, the complete unchanged Android baseline including `app/`, `engine-tests/`, Gradle/source files: **205 files byte-identical** to the uploaded v4.18.3 source ZIP.
- Displayed Java2D screenshot previews are in `desktop/docs/screenshots/`. This is not a pixel comparison to manufacturer hardware.

## Checks not executed and claims withheld

- Windows-native `jpackage` `.exe` compilation; Windows UI tests, MSI, NSIS setup output, UAC per-user/all-users installation, start-menu registration and uninstall tests. The PowerShell and NSIS scripts are part of the source, but Windows itself must execute these tests.
- Android real Gradle APK assembly/install/emulator tests; source has retained `minSdk 26`.
- JavaFX adapter build/run (no OpenJFX jars installed); production desktop is Java Swing and requires only the JDK to compile.
- Multi-distro native Linux tests on Ubuntu, Debian, Mint, Fedora, Arch, openSUSE, older glibc, Wayland-only environments and high-DPI displays. A portable `java -jar` option with Java 17+ is included.
- Complete exact physical firmware parity for every settings/catalog/tools/format submenu and all advanced natural textbook edit controls. Those items remain tracked for v4.22.

## Release contents

- Android v4.18.3 source and existing engine/UI regression sources.
- v4.21 desktop controller, physical-face renderer, existing mode engines and mode workspace.
- Cross-platform Java 17 compatible runnable JAR; Linux bundled-runtime app image packed as `.tar.xz`; Debian-family `.deb`.
- Windows JDK/NSIS build scripts with a two-scope (`CurrentUser`/`AllUsers`) setup project; no claim of a Windows `.exe` in the release archive.
- Detailed UI specification including dimensions, key placements, secondary legends, indicators and LCD paging.
