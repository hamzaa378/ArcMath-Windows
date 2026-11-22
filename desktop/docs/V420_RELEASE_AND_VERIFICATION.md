# NovaCalc v4.20 Windows desktop release — scope and verification

## Release objective

Source baseline: NovaCalc v4.19, preserving all uploaded v4.18 Android source and the original Java AST engine. `app/src/main/java/com/novacalc/app/math` and Android application files are byte-for-byte unchanged relative to the last v4.19 release. `app/build.gradle` still declares `minSdk 26` (Android 8.0).

The actual runnable desktop UI in this release is a JDK-only Swing application. It compiles to Java 17 bytecode and runs with JRE/JDK 17+. JavaFX *adapter source* remains included as an unverified foundation; this release **does not** claim JavaFX runtime verification or JavaFX functional parity. The production Windows image made by `jpackage` uses the bundled Java runtime to avoid requiring a separate user JDK.

## How to run a compiled release now

Windows with Java 17+ on PATH:

```powershell
java -jar .\NovaCalc_Desktop_v4.20_Runnable.jar
```

Windows source build and run (JDK 17+):

```powershell
powershell -NoProfile -ExecutionPolicy Bypass -File .\scripts\build_desktop.ps1 -Test -Run
```

Linux:

```bash
bash scripts/test_desktop.sh
java -jar desktop/dist/NovaCalc-Desktop-v4.20.jar
```

## Build a Windows .exe installer with install scope choice

**Must run on real Windows 10/11, preferably 64-bit** with JDK 17+ (including `jpackage`) and NSIS 3 (with `MultiUser.nsh`) installed. JavaFX is NOT required for the Swing native image.

1. Extract the complete v4.20 source ZIP to a normal writeable Windows folder.
2. Install a JDK 17–21 and ensure `javac`, `java`, `jar`, and `jpackage` are on PATH.
3. Install NSIS 3 and ensure `makensis.exe` is on PATH, or pass `-NsIsPath "C:\Program Files (x86)\NSIS\makensis.exe"`.
4. In a Windows PowerShell prompt at the extracted project root, run:

```powershell
powershell -NoProfile -ExecutionPolicy Bypass -File .\scripts\package_windows.ps1
```

This first compiles the Java source, runs 86 desktop model/mode assertions, invokes `jpackage --type app-image` to create `desktop\native-packages\NovaCalc\NovaCalc.exe` with its own runtime, tests the native executable with `--self-test`, then compiles `desktop\dist\NovaCalc_v4.20_Windows_Setup.exe` using `makensis`.

The NSIS wizard has a dedicated **Current user / All users** install-scope page. Current-user installs use the user's application directory and HKCU. All-users installs use Program Files and HKLM, require administrator permission, and create a Start Menu shortcut visible to everyone. Windows uninstall registers in Settings > Apps. Both modes write a scope marker to their own app directory to distinguish their uninstallers. The installer can also be launched with `/CurrentUser` or `/AllUsers` (and `/S` for a silent install).

To validate on Windows, run each test **separately** in a disposable Windows test VM (because the test installs and uninstalls the app):

```powershell
powershell -NoProfile -ExecutionPolicy Bypass -File .\scripts\test_windows_installer.ps1 -Scope CurrentUser
```

Open an elevated PowerShell prompt before the all-users test:

```powershell
powershell -NoProfile -ExecutionPolicy Bypass -File .\scripts\test_windows_installer.ps1 -Scope AllUsers
```

The test checks the correct uninstall registry hive, native launcher existence, native `--self-test`, and uninstall registration removal.

**Status of Windows binaries:** Windows native launcher and NSIS installer cannot be compiled or executed in the Linux-based verification environment for this release. `NovaCalc_v4.20_Windows_Setup.exe` is therefore **not included** in the distributed outputs, and no Windows install/uninstall behavior is claimed verified. The NSIS `.nsi` is provided as a build-ready candidate, not as a native-tested installation package.

## Desktop functionality added in v4.20

The `Open workspace` control offers windowed inputs/results routed through existing Java math modules for:

- Statistics: univariate summary and linear regression.
- Distribution: Normal PDF/CDF/inverse normal, binomial PD/CD, Poisson PD/CD.
- Table: f(x) with bounded range/step, up to 45 rows, evaluated by the original AST.
- Spreadsheet: persistent single-cell set/read/evaluate, 10-row overview, and clear (existing `SheetMath` engine).
- Equation: linear systems, polynomial roots, Newton-style numeric SOLVE.
- Inequality: original polynomial interval solver.
- Matrix: determinant, inverse, rank, trace, transpose, add/multiply.
- Vector: dot, cross, magnitude, unit vector, add, angle.
- Base-N: DEC/BIN/OCT/HEX arithmetic and conversion via existing `BaseNPhysical`.
- Ratio: A:B=X:D and A:B=C:X via original `CWMath`.
- Math Box: source-controlled coin/dice simulation.

The original physical-key scalar entry with SHIFT/ALPHA, angle settings, calculation profiles, and long-number scrolling remains. The 8 ES mode names and all 13 CW app names remain present. There is **no new expression grammar**: `Expression.eval` remains backed by the existing AST and mode functions dispatch directly to existing engine classes.

These *mode workspaces* are simplified desktop front-ends, not full copies of Android's extensive contextual menus. They intentionally do not imply complete editing, registration, copy/selection, or submenu parity for Statistics/Distribution/Spreadsheet etc. Windows GUI visual parity, exact physical artwork, and JavaFX feature parity remain outstanding for v4.21–v4.22.

## Verification (Linux host, JDK 21 compiling --release 17)

| Test | Result |
| --- | --- |
| JDK compile and runnable JAR `--self-test` | PASS |
| `DesktopModelTest` | PASS, 27 assertions |
| `DesktopModeServiceTest` | PASS, 59 assertions |
| `check_no_legacy_parser.py` | PASS |
| Main Swing GUI under Xvfb | PASS |
| Physical button GUI smoke test | PASS |
| New 4-mode actual Swing-workspace GUI test | PASS |
| Linux native `jpackage` app-image build, self-test, GUI launch | PASS |
| Original Android engine test suite | PARTIAL RUN: passed through v4.6, then runner hit tool time limit; later v4.7, v4.13, v4.14, v4.18 were run independently and passed |
| Original Android UI stub suite | PARTIAL RUN: passed through v4.15, then runner hit tool time limit; v4.16–v4.18 were run independently and passed |
| Android APK build / actual Android device | NOT TESTED; Android SDK not available |
| Windows native EXE, NSIS setup and scope install tests | NOT TESTED; requires Windows |
| JavaFX compile/runtime | NOT TESTED; OpenJFX SDK not available |

## Explicitly unfinished

Full keyboard-to-menu parity, editable coefficient/Statistics/Distribution grids, cross-app snapshot retention, registered variable handling for every mode, original Casio layout matching, JavaFX app integration, native Windows installer scope smoke tests, and systematic desktop input/output parity across all Android workflows. Complete parity should not be claimed until these have been tested on both operating systems.
