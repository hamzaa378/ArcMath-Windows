# NovaCalc Desktop v4.24.0 — Android 4.21.1 major-source integration

## Baselines and scope

- Android reference: **NovaCalc Android v4.21.1 PREDEVICE**, supplied by the user.
- Previous desktop baseline: v4.23.4.
- All 96 Android `app/` source/resource files and 150 Android `engine-tests/` source files from the reference are preserved byte-for-byte in this archive. Desktop-specific build scripts intentionally differ.
- Five independent top-level profiles are supported by the supplied Java model: fx-991ES, fx-991CW, NovaCalc Enhanced, DJ-120D, MJ-12D. The commercial calculators are not Enhanced sub-tools.
- Mathematical calculations still use the Android Java AST engine; no alternative parser or rewritten numerical core was introduced.

## Input correction in this update

**Device-style LCD entry is the default across the scientific modes.** Table, Equation/Solver, Statistics, Matrix, Vector, Distribution, Spreadsheet and other app input flows stay inside the calculator LCD/keypad controller.

**Enhanced graph workbench:** editable Swing `JTextField` widgets were removed. When Graph Workbench is opened, the physical calculator LCD shows the graph type, expression(s), X range and table-row count. The drawn calculator keypad and normal desktop keyboard edit those values. Use UP/DOWN to select fields; LEFT/RIGHT moves the caret (or changes graph type); DEL deletes; AC clears a field; EXE advances or executes on the last field; TOOLS opens graph actions. BACK closes the graph workbench. The adjacent desktop graph is an output/visualization surface, **not a second mathematical input editor**. Plotting/sampling uses original Android `EnhancedGraphWorkspace` / `EnhancedGraphTable` classes.

**DJ-120D settings:** rounding and decimal precision are selected in the commercial calculator display with its keypad; secondary input dialogs have been removed. MJ-12D remains independent.

The old optional desktop batch editor source remains in the project for backwards compatibility with earlier tests, but the menu entries and F5 shortcut that exposed it have been retired. DISPLAY decimal precision is chosen on LCD menus rather than `showInputDialog`. Dialogs for profile selection, read-only full-result inspection and destructive-action confirmation remain, as they are not entry fields.

## Build Windows using installed Temurin JDK 17

From the extracted source ZIP in PowerShell:

```powershell
powershell -NoProfile -ExecutionPolicy Bypass -File .\scripts\build_desktop.ps1 -JdkHome "C:\Program Files\Eclipse Adoptium\jdk-17.0.21.9-hotspot" -Test -Run
```

To build a native runtime-bundled executable and NSIS installer:

```powershell
powershell -NoProfile -ExecutionPolicy Bypass -File .\scripts\package_windows.ps1 -JdkHome "C:\Program Files\Eclipse Adoptium\jdk-17.0.21.9-hotspot"
```

NSIS 3 is required. The project preserves **Current user** versus **All users** installer selection. The Windows installer has not been compiled or installed on a Windows machine in the current build environment; native Windows verification is still required.

## Linux

- Build a runnable JAR: `bash scripts/build_desktop.sh`
- Build a bundled-JRE portable app: `bash scripts/package_linux.sh`
- Create an AMD64 Debian/Ubuntu/Mint package: `bash scripts/package_linux_deb.sh`

The portable app launcher and extracted Debian launcher pass Linux self-tests. Linux GUI startup passes Xvfb. Installation on target distributions has not been tested.

## Tests and certification limits

- v4.24 controller/GUI regression: 32 new checks for physical graph input, chart table, CW Table/Equation input and DJ/MJ setting isolation.
- Previous desktop controllers/modes and direct Android menu differential suites: PASS after updating obsolete test expectations to the v4.21.1 Android menu strings.
- Inherited Android mathematical engine tests (including commercial and graph-to-table cases): PASS.
- Android UI-path suites: older groups passed in a combined run, and the remaining v4.20.6–v4.21.1 groups passed separately after the combined command exceeded the execution limit.
- The Android reference itself is labeled PREDEVICE: there is no claim of a hardware Android/emulator validation or of total Windows/Android feature parity.
- macOS and iOS are not targets of this update.

Known remaining needs: native Windows JDK 17 installer build/install/uninstall checks; detailed hardware artwork and key-position comparisons; full cross-profile replay for all new Android v4.21.1 transitions, commercial physical-key fidelity, and actual Linux distribution installation checks.
