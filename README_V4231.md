# NovaCalc v4.23.1 — Windows/Linux Enhanced Parity & Regression Patch

Baseline: **v4.23.0 desktop**, with all **205 Android v4.18.3 files** preserved byte-for-byte. All mathematical calculations continue to use the Java AST engine from `app/src/main/java/com/novacalc/app/math` and Android 8.0 / API 26 source is unchanged.

## What is new

- The **NovaCalc Enhanced** header tool launcher now follows Android v4.18.3's **nine categories**, rather than the old seven-item desktop-only menu. These are outside the ES/CW physical CATALOG, TOOLS, and SETTINGS menus.
- Enhanced history holds **100** expression/result snapshots (formerly 64), survives HOME, and uses key-driven in-LCD history and entry selection. Profile switching clears history.
- Enhanced-only display preferences: **100/108/116% LCD font**, Table visible rows **Auto/4/6/8/10**, **compact/readable/large SHIFT legends**, and **CW/100/250/500 Table capacity**. They are stored per user and restored at restart; invalid saved visible-row values safely fall back to Auto.
- Enhanced Spreadsheet **Copy/Fill** uses the *existing* Android `SheetMath` instance with its own LCD menu and forms. Relative formulas are copied/fill-shifted; the ordinary CW Spreadsheet mode is untouched. The extras menu also supports deleting the selected cell and a help screen.
- Enhanced Calculate extras include on-LCD CALC/SOLVE, original CW prime factorization, and an **offline x=[-5,5] graph preview** sampled by the existing Android `GraphMath` AST evaluator.
- Enhanced Complex extras choose rectangular/polar result representation. Math Box extras provide Inequality entry and an on-LCD unit-circle preview using the current angle unit.
- Desktop Settings/menus and profile switching keep ES/CW isolated; Enhanced font choices do not affect ES/CW.

## Windows (JDK 17+ / NSIS 3)

From an extracted source folder:

```powershell
powershell -NoProfile -ExecutionPolicy Bypass -File .\scripts\build_desktop.ps1 -JdkHome "C:\Program Files\Eclipse Adoptium\jdk-17.0.21.9-hotspot" -Test -Run
```

For a native Windows executable and per-user/all-users **installer**:

```powershell
powershell -NoProfile -ExecutionPolicy Bypass -File .\scripts\package_windows.ps1 -JdkHome "C:\Program Files\Eclipse Adoptium\jdk-17.0.21.9-hotspot"
```

The full Windows build must run on Windows. It should create `desktop\native-packages\NovaCalc\NovaCalc.exe` and `desktop\dist\NovaCalc_v4.23.1_Windows_Setup.exe` (NSIS). Before calling them verified, run both installer-scope checks in a disposable Windows test environment:

```powershell
powershell -NoProfile -ExecutionPolicy Bypass -File .\scripts\test_windows_installer.ps1 -Scope CurrentUser
# Then elevate PowerShell for the all-users test:
powershell -NoProfile -ExecutionPolicy Bypass -File .\scripts\test_windows_installer.ps1 -Scope AllUsers
```

Alternatively run `java -jar desktop\dist\NovaCalc-Desktop-v4.23.1.jar` on Windows with Java 17+. The separate Windows portable ZIP includes this JAR and a `run-novacalc.bat` launcher.

## Linux

```bash
bash ./scripts/test_desktop.sh
bash ./scripts/package_linux.sh
bash ./scripts/package_linux_deb.sh
```

The Linux native portable archive has a bundled JRE. The `.deb` is built for Debian/Ubuntu/Mint family amd64; other distributions can run the JAR with JDK 17+, subject to target-host GUI/library verification.

## Test results and known differences

See `V4231_IMPLEMENTATION_AND_TEST_REPORT.md`. Linux Java compilation and desktop GUI tests passed; inherited Android engine tests passed and the targeted latest Android UI tests passed. Native Windows app-image and installer were **not** built/tested on this Linux host.

**Not complete parity:** Some Android production state transitions still have a separate desktop adapter; detailed LCD glyph art, all rare secondary keys, some cross-process Spreadsheet/Statistics state, and full workflow coverage across every mode are not certified. Enhanced graph currently uses fixed x range, and the desktop full-result inspector remains an optional Swing dialog. Android APK/emulator testing and native Windows installer tests are still required. Avoid claiming identical hardware or Android behavior until verified.
