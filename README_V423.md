# NovaCalc 4.23.0 — Windows/Linux stabilization, Android v4.18.3 parity improvements

## Release status

**Runnable Java desktop build verified on Linux. Windows-ready complete source, NOT a Windows-native installer built or run by this release host.** Do not claim complete Android behavioral or pixel parity until real Windows testing and remaining mode workflows pass.

This release starts from NovaCalc desktop 4.22.0, retains the **205 byte-identical Android v4.18.3 baseline files**, the original single AST evaluator, Android 8.0/API 26 source compatibility, all **8 fx-991ES modes**, all **13 fx-991CW applications**, and **Enhanced** as a separate optional profile.

## Main v4.23 corrections

- **Spreadsheet**: COPY/CUT opens a destination-cell selection on the calculator LCD. Arrow keys move the live selection; EXE pastes, repeated COPY retains standby; BACK cancels. Spreadsheet CATALOG Store and cell-reference Grab suspend/reopen the original formula editor without opening a generic desktop prompt. DEL/AC behavior and cell commit were made consistent with Android.
- **CW and Enhanced Equation Solver**: blank equation entry; variables are detected by Android `EquationSolver.variables`, not from a fixed target list; target selection, stored initial guess, in-LCD Execute, results with L−R residual and Ans update; BACK/continue/error flows.
- **ES CALC / SOLVE**: removed the placeholder dialog; added the same-window calculator LCD flow calling original Android `Expression` and `EquationSolver`, with complex CALC output and variable-store behavior.
- **CW coefficient editors**: AC resets the whole coefficient table; final coefficient requires commit before calculate. Fixed generic form navigation and caret editing.
- **State recovery**: user-specific save/load for profile, display options, complex Ans, memory variables, Matrix/Vector registers, and Table values. Windows `%LOCALAPPDATA%\NovaCalc\desktop-state.properties`; Linux `$XDG_CONFIG_HOME/novacalc/desktop-state.properties` or `~/.config/novacalc/desktop-state.properties`. Each account has its own state, including with an all-users installation.
- **New comparisons**: 42 direct Android MainActivity-vs-desktop Spreadsheet/Solver checks, in addition to 91 menu-differential checks and all existing desktop/Android regressions.

## Windows instructions (JDK 17+ and NSIS 3)

To compile, test, and run the cross-platform JAR:

```powershell
powershell -NoProfile -ExecutionPolicy Bypass -File .\scripts\build_desktop.ps1 -JdkHome "C:\Program Files\Eclipse Adoptium\jdk-17.0.21.9-hotspot" -Test -Run
```

To build the **native Windows app image and NSIS setup** (includes user account vs all users selection):

```powershell
powershell -NoProfile -ExecutionPolicy Bypass -File .\scripts\package_windows.ps1 -JdkHome "C:\Program Files\Eclipse Adoptium\jdk-17.0.21.9-hotspot"
```

Expected outputs, if the Windows steps succeed:

- `desktop\native-packages\NovaCalc\NovaCalc.exe` (keep bundled `app` and `runtime` folders next to it).
- `desktop\dist\NovaCalc_v4.23.0_Windows_Setup.exe` (requires installed NSIS 3).

The setup offers **Install for current user** (normally no admin) and **Install for all users** (admin required), and an uninstall option.

After compiling setup, validate each scope on actual Windows in an appropriate test environment:

```powershell
powershell -NoProfile -ExecutionPolicy Bypass -File .\scripts\test_windows_installer.ps1 -Scope CurrentUser
```

Then from an **elevated** PowerShell:

```powershell
powershell -NoProfile -ExecutionPolicy Bypass -File .\scripts\test_windows_installer.ps1 -Scope AllUsers
```

These installer checks have **not been run on Windows by the release host**. Test on a machine where no important existing NovaCalc installation is present.

## Linux

Run the cross-platform JAR with `java -jar NovaCalc-Desktop-v4.23.0.jar` (Java 17+). The portable Linux tarball bundles a JVM and runs on compatible Linux x86-64 systems. A Debian-family `.deb` package is also available. Other distro distributions need host testing.

## Verification and limits

See `V423_PARITY_AND_TEST_REPORT.md` for the complete verification breakdown. This release **does not establish complete parity across every key, every mode submenu, all Android screen typography, or native Windows installation**; it implements and verifies specific major parity corrections without replacing the math engine or removing Android functionality.
