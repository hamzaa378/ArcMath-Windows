# NovaCalc v4.23.3 — Android menu and mode parity corrections

## Summary

This release corrects the key-driven menu navigation and selected Statistics submenus of the Windows/Linux calculator against the supplied Android v4.18.3 source. It uses the existing Java AST mathematical engine. The 205 original Android baseline files are byte-for-byte unchanged.

### Corrected and tested

- **CW and Enhanced numeric keys in menus:** physical digits no longer act as numbered menu shortcuts. An explicit `MENU_PICK:n` synthetic action is retained for regression tests and UI taps, not for physical digit keys.
- **CW RIGHT and LEFT:** RIGHT opens only an entry with a nested child marker (e.g. Equation > Simultaneous/Polynomial, Table > Define f/g, Base-N > Hex Value). LEFT returns to the parent, preserving selection. Non-child RIGHT does not move the highlighted row.
- **AC / BACK:** AC dismisses the menu stack; BACK and LEFT return to a previous menu or mode screen. HOME in CW mode navigates the app list by directional controls.
- **Menu cursor:** statistics menus use bounded selection rather than wrapping past the end.
- **Statistics (ES):** original SHIFT+1 Editor category names (`Type`, `Data`, `Edit`, `Sum`, `Var`, `MinMax`, `Distr` or `Reg`) and `Ins` / `Del-A` choices.
- **Statistics (CW/Enhanced):** two-variable `Statistics Calc` opens Android's seven-option Regression Type submenu before entering its expression editor; `Reg Results` has distinct original labels. Frequency selection highlights the current setting.
- **Graphical controller:** CW/Enhanced physical menu behavior is applied consistently to the illustrated desktop face as well as headless mode controllers.

### Verified (Linux build environment)

- `bash scripts/test_desktop.sh`: all existing desktop controller, mode, persistence, GUI, differential, and parser-negative regression suites pass.
- Additional **59** Windows-compatible submenu/key assertions and **169** cross-runtime checks against Android production `MainActivity` on JVM stubs.
- `bash scripts/test_engine.sh`: inherited numerical/AST engine suites pass.
- `bash scripts/test_ui_paths.sh`: inherited Android UI-path suites pass against JVM Android stubs (including 3,639 UI-path assertions). This **is not** an Android emulator or device test.
- Linux native `jpackage` executable builds, starts under Xvfb and passes its self-test. Debian `.deb` extracts and launcher passes self-test. **Actual installation on multiple distros is not certified.**
- All **205** Android v4.18.3 baseline files byte-identical (`python3 scripts/check_v4183_source_integrity.py`).

### Known outstanding work

This is **not a claim of 100% Android parity**. Deep editing/return/validation workflows have not been exhaustively compared in every ES, CW and Enhanced mode. Exact physical artwork and font metrics may differ; the Windows NSIS setup, current-user and all-users installation/uninstallation, actual Windows native GUI execution, Android SDK device build and full cross-process mode-state recovery require native verification. Preserve the last passing release before installing over it.

### Windows build (JDK 17+ and NSIS 3)

Run in the extracted source root:

```powershell
powershell -NoProfile -ExecutionPolicy Bypass -File .\scripts\build_desktop.ps1 -JdkHome "C:\Program Files\Eclipse Adoptium\jdk-17.0.21.9-hotspot" -Test -Run
powershell -NoProfile -ExecutionPolicy Bypass -File .\scripts\package_windows.ps1 -JdkHome "C:\Program Files\Eclipse Adoptium\jdk-17.0.21.9-hotspot"
```

The installer script is designed to generate `desktop\dist\NovaCalc_v4.23.3_Windows_Setup.exe` with Current user / All users selection (administrator privileges for All users). Installer binary is not included because it cannot be built or verified in the Linux environment.

### Linux

```bash
bash scripts/test_desktop.sh
bash scripts/package_linux.sh
PACKAGE_DEB=1 bash scripts/package_linux.sh
```

Run a JDK desktop JAR:

```bash
java -jar desktop/dist/NovaCalc-Desktop-v4.23.3.jar
```
