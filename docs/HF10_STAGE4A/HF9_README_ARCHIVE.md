# ArcMath Studio — Desktop HF9

ArcMath Studio (formerly NovaCalc) is a Java desktop calculator with four hardware-inspired profiles and a separate Advanced workspace. This repository is the Windows/Linux source-only desktop edition, v4.26.18 HF9. It does not ship the mobile app or depend on a mobile SDK.

**Development status:** HF9 is a locally tested keyboard/menu candidate. HF8 passed targeted Windows tests; HF5 remains the last comprehensive UI audit baseline. Full physical equivalence is not claimed. This is an independent calculator project, not an official Casio product or endorsement.

## Profiles

- Scientific Menu — fx-991CW-inspired scientific workflows
- Scientific Classic — fx-991ES PLUS-inspired scientific workflows
- Business Review — DJ-120D-inspired commercial calculator
- Business Compact — MJ-12D-inspired commercial calculator
- Advanced — distinct graphing, numerical, symbolic, engineering and data-analysis workspace

## Requirements

- JDK 17 or later (full JDK, including `javac` and `jar`). The compilation target is Java 17.
- Python 3 for the regression runner and release inventory verification; no pip packages required.
- Windows PowerShell on Windows, Bash on Linux. The default Swing desktop build does not need JavaFX, Gradle or an internet connection.
- A graphical desktop is required to run the optional native input/UI checks; use Xvfb on Linux if desired.

## Build and test

From the repository root on **Windows PowerShell**:

```powershell
powershell.exe -NoProfile -ExecutionPolicy Bypass -File .\scripts\verify_hf9_targeted.ps1
```

For the optional GUI tests, add `-Gui` when an active desktop is available. The script discovers a full JDK; use `-JdkHome 'C:\path\to\jdk-17'` if necessary.

On **Linux**:

```bash
bash scripts/verify_hf9_targeted.sh
# Optional GUI regressions (requires xvfb-run)
xvfb-run -a python3 scripts/test_desktop.py --compile-all --gui
```

The targeted gate runs 12 headless programs (582 passing assertions), including the original HF8 gate, the HF9 keyboard/menu test, and the older independent menu regression. The optional `--gui` / `-Gui` mode adds the inherited graphical tests and the HF9 native keyboard-only test. All 58 retained desktop test source files compile. The historical `CrossProfileAndroidFlowTest` remains unchanged and outside the gate because its expected inequality formatting and Vector menu path remain unresolved. To run it as a separate diagnostic (requires a graphical desktop): `python scripts/test_desktop.py --legacy-cross-profile`. This option is expected to return a nonzero status until the issue is reconciled.

## Desktop keyboard navigation

- Enter: CW EXE or ES/business `=`; arrows: physical cursor/review; Backspace/Delete: DEL; Escape: AC; F6/Alt+Left: BACK.
- F1 HOME/MODE, F2 SHIFT, F3 ALPHA, F4 SETTINGS, F7 TOOLS, F8 CATALOG, F9 FUNCTION, F10 VAR (ES RCL), F11 immersive view, F12 FORMAT. Keys only act where implemented for the selected profile and active screen.
- Commercial F7 CORRECT, F8 DISP, F9 AUTO REVIEW, F10 GT, F12 MRC. Ctrl+K opens a desktop-only physical key chooser, useful for keys without individual shortcuts (including DISP HOLD); it does not add a physical calculator feature.
- Ctrl+1 through Ctrl+5 switch profiles. The startup/profile chooser supports Up/Down, Tab/Shift+Tab, Enter, Space and 1–5. Native menu bar access uses Alt+P/M/D/T/H.
- The Table function definition now uses a dedicated equation screen and visible cursor; successful definition returns to Table without an extra result page. Table VAR can store the selected cell into any of the nine registers. The pre-existing CATALOG Store path has been retained for compatibility, not established as exact hardware behavior.

See `docs/HF9_DEVELOPMENT.md` for scope and known gaps.

## Launch

After building, launch with an isolated state directory to avoid modifying an existing installation's calculator state:

Windows:

```powershell
java "-Darcmath.userDataDir=$PWD\hf9-user-data" -jar .\desktop\dist\ArcMathStudio-Desktop-v4.26.18.jar
```

Linux:

```bash
java "-Darcmath.userDataDir=$PWD/hf9-user-data" -jar desktop/dist/ArcMathStudio-Desktop-v4.26.18.jar
```

The convenience launch scripts `scripts/run_desktop.bat` and `scripts/run_desktop.sh` use the normal installed application's state location unless an isolated JVM property is supplied by a direct Java invocation.

## Packaging (optional)

- Windows app image: `powershell.exe -NoProfile -ExecutionPolicy Bypass -File .\scripts\package_windows.ps1 -ImageOnly`. Omit `-ImageOnly` to build the NSIS installer (requires NSIS 3). Installation can replace an existing installation; keep a verified backup first. The installer has not been rebuilt or installed on Windows for HF9.
- Linux self-contained portable archive: `bash scripts/package_linux.sh`. Requires `jpackage` and `xz`. Optional Debian package: `bash scripts/package_linux_deb.sh` (amd64, requires `dpkg-deb`). Native package generation is separate from the tested JAR build.
- Optional JavaFX adapter: set `JAVAFX_SDK_LIB` to a JavaFX SDK's `lib` directory and run `bash scripts/build_javafx.sh`. The adapter is not required for the default build and was not separately tested in HF9.

## Repository layout

```text
.github/workflows/desktop-ci.yml   Windows and Linux build/test CI
 desktop/core/src/main/java/       Java-only calculation and profile dependencies
 desktop/src/main/java/            Desktop UI, workflow controllers and commercial engine
 desktop/tests/                    Independent desktop regressions
 desktop/installer/windows/        NSIS installer source
 desktop/portable/                 Portable launcher helpers
 desktop/javafx/                   Optional JavaFX adapter
 scripts/                          Build, test and packaging scripts
 docs/                             HF8/HF9 changes, test results and scope
```

The desktop core contains platform-independent Java classes that were historically maintained in a common mobile/desktop source tree. Their existing Java namespace (`com.novacalc.app.math`, and two Java-only keypad/palette classes) is retained for compatibility. These are the desktop calculator's dependencies, not a mobile application. There is no mobile activity, manifest, resource tree, Gradle wrapper, APK or mobile SDK dependency in this repository. See `docs/HF8_DEVELOPMENT.md` and `docs/EXCLUDED_MOBILE_TESTS.md`.

## GitHub

Extract the ZIP, open the inner `ArcMathStudio-Desktop-HF9` folder and commit its contents, including `.github`, `.gitignore`, and `.gitattributes`. The CI workflow is configured to compile/test on Windows and Linux using JDK 17 and upload the built JAR as a workflow artifact. It has not yet executed on GitHub-hosted runners. The repository intentionally excludes generated JARs, native packages, test evidence recordings and local calculator data. A source inventory is provided for the original ZIP; after editing files or Git newline conversion, regenerate or use it only as release evidence.

## License and trademarks

No license has been selected on the owner's behalf. Before publishing publicly or granting redistribution rights, choose a license that you are authorized to apply and review third-party rights and branding. Product model names are used descriptively; this project is not affiliated with their manufacturer.
