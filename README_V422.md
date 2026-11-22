# NovaCalc Desktop v4.22.0 — three-profile Android parity candidate

**Release scope:** Windows/Linux Java 17+ desktop, original Android API 26 project, ES/CW/Enhanced profiles. **Status:** builds and works on the tested Linux runtime; *full Android parity is NOT certified*. See `PARITY_AUDIT_V422.md` and `VERIFICATION_V422.md`.

## Main changes relative to v4.21.3

- Uses Android's original `MathIOEditingSession` for scalar AST editing and the existing Android `Expression` evaluator for calculations. No second scalar grammar was added.
- New `DeviceMenuController` calls the Android definitions in `PhysicalMenus`, `CatalogModel`, and `CwFormatMenu`; key-selected SETTINGS, CATALOG, FORMAT, FUNCTION, and VARIABLE share menu data with Android. ES FIX/SCI/NORM choices now consume the next numeric key as on Android.
- CW/ES Statistics have updated real-device Type/TOOLS lists, isolated Statistics grid and results, and frequency-change clearing rules.
- CW Table selected-cell CATALOG Store and Distribution CATALOG/TOOLS/Edit paths operate inside the calculator LCD.
- CW Vector TOOL opens the same three-choice menu as Android, distinct from VARIABLE. CW Base-N FORMAT cycles DEC→HEX→BIN→OCT via the original `BaseNPhysical` evaluation; Base-N TOOLS/FUNCTION/VARIABLE do not open unrelated desktop dialogs.
- Original physical RCL/STO and M+/M− memory actions are available in the desktop model. HYP trig and integral/derivative MathIO templates use the shared AST machinery. SHIFT+AC is a global OFF chord, including while menus are visible.
- Enhanced profile remains NovaCalc-only: 13 CW apps with extra history/tools/table capacity, without changing Casio physical menus.
- The earlier optional F5 batch editor is still available for desktop convenience, separate from default on-LCD mode workflows.
- Replaced stale desktop-specific expectations with source-derived tests: 91 real `MainActivity`-vs-desktop menu comparisons (across ES/CW/Enhanced) and 23 new physical-key regression assertions. All previous desktop mode/controller tests remain enabled.

## Windows: build and native installer

1. Install full Temurin JDK 17 or later (JDK with `javac.exe`, `jar.exe`, `jpackage.exe`).
2. Install NSIS 3 for `makensis.exe`.
3. Open PowerShell in the extracted release folder:

```powershell
powershell -NoProfile -ExecutionPolicy Bypass -File .\scripts\build_desktop.ps1 -JdkHome "C:\Program Files\Eclipse Adoptium\jdk-17.0.21.9-hotspot" -Test -Run
powershell -NoProfile -ExecutionPolicy Bypass -File .\scripts\package_windows.ps1 -JdkHome "C:\Program Files\Eclipse Adoptium\jdk-17.0.21.9-hotspot"
```

`desktop\native-packages\NovaCalc\NovaCalc.exe` is the bundled-JDK app image. If NSIS succeeds, `desktop\dist\NovaCalc_v4.22.0_Windows_Setup.exe` is the setup program. The installer source offers **Current user** and **All users** with admin rights for all-users installs. It is intentionally not called verified until real Windows installation and removal succeed.

**Run install tests in Windows**, after building the setup and removing any previous installation of the same scope:

```powershell
powershell -NoProfile -ExecutionPolicy Bypass -File .\scripts\test_windows_installer.ps1 -Scope CurrentUser
# From an elevated PowerShell only:
powershell -NoProfile -ExecutionPolicy Bypass -File .\scripts\test_windows_installer.ps1 -Scope AllUsers
```

## Linux: build, launch, package

```bash
bash scripts/test_desktop.sh
bash scripts/test_engine.sh
bash scripts/test_ui_paths.sh
PACKAGE_DEB=1 bash scripts/package_linux.sh
```

Run on a Java 17+ desktop with `java -jar desktop/dist/NovaCalc-Desktop-v4.22.0.jar`. Portable `NovaCalc_v4.22.0_Linux_Portable.tar.xz` contains `NovaCalc/bin/NovaCalc` and its Java runtime. Debian `.deb` is `novacalc_4.22.0_amd64.deb` for Debian/Ubuntu/Mint family. The portable Linux x86_64 app image may work on Fedora, Arch and other glibc-based distributions with required desktop libraries, **but those distro installations are not yet tested**. The `.deb` was checked by extraction, not real host installation.

## Safety and correctness

- Android application source files were preserved without modification from v4.18.3; test checks confirmed 205 identical files.
- The desktop scalar evaluator uses the same AST implementation as Android; special Base-N uses Android's original dedicated `BaseNPhysical` implementation.
- Do not infer complete feature parity from mathematical or menu unit tests: Solver result/back workflows, Spreadsheet clipboard editing and paste gestures, persistent storage/recovery, font/glyph metrics, display line-break rules, some physical secondary keys and native Windows tests remain incomplete.
- The latest previously tested baseline, v4.21.3, is preserved separately. v4.22 is a **parity candidate**, not a guaranteed final replacement for every Android workflow.
