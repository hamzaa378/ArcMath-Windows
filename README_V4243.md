# NovaCalc v4.24.3 — Android/Windows Statistics workflow parity

Android reference: **uploaded v4.21.1**. Desktop baseline: **v4.24.2**.

## Corrected

- On **fx-991CW and NovaCalc Enhanced**, `CATALOG` while a Statistics table cell is active now displays `STATISTICS • CATALOG` with the nine Android entries `A=`, `B=`, `C=`, `D=`, `E=`, `F=`, `x=`, `y=`, `z=`. `RIGHT` or `EXE` opens the chosen variable's `Store` child; `LEFT` goes back. The Android production `MainActivity` behavior and desktop key presses have been compared directly.
- Store evaluates the **current selected Statistics cell**, not the ordinary Calculate `Ans`. An untouched Frequency cell displays a default of 1 and can store 1. Empty/non-finite cells fail without overwriting the variable. Storing returns to the data grid, preserving the Statistics session.
- `BACK` from a CW or Enhanced Statistics grid opens the Statistics options menu rather than restarting Statistics type selection. The ES workflow remains separate.
- The Statistics result list uses `UP/DOWN` for a single row and `LEFT/RIGHT` for five rows, matching the Android result list. `EXE` does not unexpectedly close the result screen; `BACK/AC` returns to the table.
- ES `CATALOG` in the Statistics editor routes to the ES `SHIFT 1 • STAT` categories, rather than CW results/options.
- No Enhanced graph function has been added. Graph expansions continue to follow the established Android-first roadmap.

## Test evidence

- Java JDK-only Statistics regression: **44 assertions passed**.
- Direct Android production `MainActivity` vs desktop Statistics CATALOG: **28 assertions passed** (Android JVM stubs; not an emulator).
- Existing desktop regression groups passed up through the GUI profile selector and CW HOME/ES Statistics tests. One combined run timed out after these passes; the two new v4.24.3 test classes were rerun separately and passed.
- Inherited Android Java mathematical engine test script: **passed** (including v4.21.1 Enhanced graph-to-table regressions).
- Linux native `jpackage` app image, GUI startup, portable archive: **passed** in the Linux test environment.
- Debian package extraction and native-launcher self-test: **passed**, but target-distro installation is not verified.
- The original **96 Android app files** in the reference baseline are byte-for-byte preserved; Android project Java/R sources are unmodified.
- Windows `.exe` and NSIS current-user/all-users setup: **not built or executed on Windows** in this environment; source/build scripts provided for native Windows testing.

## Build

Windows with full JDK 17+:

```powershell
powershell -NoProfile -ExecutionPolicy Bypass -File .\scripts\build_desktop.ps1 -Test -Run
powershell -NoProfile -ExecutionPolicy Bypass -File .\scripts\package_windows.ps1 -JdkHome "C:\Program Files\Eclipse Adoptium\jdk-17.0.21.9-hotspot"
```

The installer additionally requires NSIS 3 and preserves **Current user** and **All users** choices. The 4.24.3 JDK Statistics test is included in `build_desktop.ps1 -Test` and the full Android differential test is included in `scripts/test_desktop.sh`.

Linux:

```bash
bash scripts/test_desktop.sh
bash scripts/package_linux.sh
bash scripts/package_linux_deb.sh
```

## Outstanding Android/Desktop parity gaps

Pixel-exact LCD glyph/face rendering, all secondary-key paths, state restoration in every mode, error recovery, and native Windows input/display validation are **not** certified. Retain v4.24.2 as the last previous release baseline. Do not mistake these focused fixes for full Android functional parity.
