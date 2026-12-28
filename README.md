# ArcMath Studio: Desktop v4.26.23

An independent Java Swing desktop calculator for Windows and Linux, with four physical-calculator-inspired profiles and a separate Advanced workspace for graphing and numerical analysis.

[Download packages / view releases](https://github.com/hamzaa378/ArcMath-Windows/releases) · [Quick-start guide](docs/USER_GUIDE.md) · [Version 4.26.23 release notes](docs/RELEASE_4.26.23.md) · [Validation and known limitations](docs/VALIDATION_4.26.23.md)

![Scientific Menu profile, actual v4.26.23 Swing capture](docs/screenshots/scientific-menu.png)

## Quick start (no build required)

- **Windows x64:** choose the bundled setup executable or the bundled portable ZIP. Extract the whole portable archive and double-click `Start_ArcMath.cmd`. Java is bundled.
- **Linux:** choose the bundled Debian package or portable archive, or a system-Java alternative. Read [installation and compatibility](docs/INSTALLERS.md).
- **Java desktop JAR:** use a compatible Java 17+ desktop runtime. See the standalone artifact in Releases.
- **Source developers:** build/test instructions are below. The project requires no Android SDK.

The official release assets are published separately from the source repository. If Releases has not yet been populated, the source alone is not a ready-to-install download.

**Verification status:** The original v4.26.23 Linux audit passed its current regression gates and package checks. A subsequent hosted Ubuntu job passed, but the Windows HF10 headless job failed; its native cause remains to be diagnosed. Physical hardware equivalence, Windows-native installation, touchscreen and sensor rotation are not certified. See [validation](docs/VALIDATION_4.26.23.md).

## Profiles

- Scientific Menu — fx-991CW-inspired scientific workflows
- Scientific Classic — fx-991ES PLUS-inspired scientific workflows
- Business Review — DJ-120D-inspired commercial calculator
- Business Compact — MJ-12D-inspired commercial calculator
- Advanced — distinct graphing, numerical, symbolic, engineering and data-analysis workspace

## Screenshot gallery

| Scientific Classic | Business Review |
|---|---|
| ![ES PLUS style](docs/screenshots/scientific-classic.png) | ![DJ-120D style](docs/screenshots/business-review.png) |

| Business Compact | Advanced |
|---|---|
| ![MJ-12D style](docs/screenshots/business-compact.png) | ![Advanced task browser](docs/screenshots/advanced.png) |

[More actual UI captures and operating instructions](docs/USER_GUIDE.md#screenshot-gallery).

## Build requirements (developers)

- JDK 17 or later (full JDK, including `javac` and `jar`). The compilation target is Java 17.
- Python 3 for the regression runner and release inventory verification; no pip packages required.
- Windows PowerShell on Windows, Bash on Linux. The default Swing desktop build does not need JavaFX, Gradle or an internet connection.
- A graphical desktop is required to run the optional native input/UI checks; use Xvfb on Linux if desired.

## Build and test

Run from the repository root. On **Windows PowerShell**:

```powershell
powershell.exe -NoProfile -ExecutionPolicy Bypass -File .\scripts\build_desktop.ps1
python scripts/test_mode_audit.py
python scripts/test_hf10.py
```

On **Linux**:

```bash
bash scripts/build_desktop.sh
python3 scripts/test_mode_audit.py
python3 scripts/test_hf10.py
```

The build runs the packaged JAR self-test. The two Python runners then check the current calculator workflows and HF10 model/offscreen UI. For optional native GUI diagnostics, use `python scripts/test_hf10.py --gui` on a graphical desktop. The historical runners remain available in `scripts/`; some assertions describe older behavior and are not part of the current CI gate. See [the historical verification report](docs/HF10_STAGE4A/VERIFICATION.md).

## Desktop keyboard navigation

- Enter: CW EXE or ES/business `=`; arrows: physical cursor/review; Backspace/Delete: DEL; Escape: AC; F6/Alt+Left: BACK.
- F1 HOME/MODE, F2 SHIFT, F3 ALPHA, F4 SETTINGS, F7 TOOLS, F8 CATALOG, F9 FUNCTION, F10 VAR (ES RCL), F11 immersive view, F12 FORMAT. Keys only act where implemented for the selected profile and active screen.
- Commercial F7 CORRECT, F8 DISP, F9 AUTO REVIEW, F10 GT, F12 MRC. Ctrl+K opens a desktop-only physical key chooser, useful for keys without individual shortcuts (including DISP HOLD); it does not add a physical calculator feature.
- Ctrl+1 through Ctrl+5 switch profiles. The startup/profile chooser supports Up/Down, Tab/Shift+Tab, Enter, Space and 1–5. Native menu bar access uses Alt+P/M/D/T/H.
- In Scientific Menu Table, open function definitions from FUNCTION or the Table tools; use VARIABLE to store numeric cells. Table, Statistics and register workflows differ between the CW and Classic profiles.

See `docs/HF10_STAGE4A/CHANGELOG.md` for scope and known gaps.

## Launch

After building, launch with an isolated state directory to avoid modifying an existing installation's calculator state:

Windows:

```powershell
java "-Darcmath.userDataDir=$PWD\hf10-user-data" -jar .\desktop\dist\ArcMathStudio-Desktop-v4.26.23.jar
```

Linux:

```bash
java "-Darcmath.userDataDir=$PWD/hf10-user-data" -jar desktop/dist/ArcMathStudio-Desktop-v4.26.23.jar
```

The convenience launch scripts `scripts/run_desktop.bat` and `scripts/run_desktop.sh` use the normal installed application's state location unless an isolated JVM property is supplied by a direct Java invocation.

## Packaging (optional)

- Windows app image: `powershell.exe -NoProfile -ExecutionPolicy Bypass -File .\scripts\package_windows.ps1 -ImageOnly`. Omit `-ImageOnly` to build the NSIS installer (requires NSIS 3). Installation can replace an existing installation; keep a verified backup first. The v4.26.23 Windows installer was cross-built and payload-verified; native Windows installation remains untested.
- Linux self-contained portable archive: `bash scripts/package_linux.sh`. Requires `jpackage` and `xz`. Optional Debian package: `bash scripts/package_linux_deb.sh` (amd64, requires `dpkg-deb`). The release includes bundled and system-Java Linux alternatives. See [installer instructions](docs/INSTALLERS.md) and [runtime notices](docs/THIRD_PARTY_RUNTIME_NOTICES.md).
- Optional JavaFX adapter: set `JAVAFX_SDK_LIB` to a JavaFX SDK's `lib` directory and run `bash scripts/build_javafx.sh`. The adapter is not required for the default build and was not separately tested in Stage 4A.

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

## Repository and release files

Commit the contents of the extracted folder, including `.github`, `.gitignore`, and `.gitattributes`. Generated JARs, installers, local calculator data and raw diagnostic logs do not belong in the source repository. GitHub Actions builds and tests with JDK 17 on Linux and Windows. See the latest [Actions runs](https://github.com/hamzaa378/ArcMath-Windows/actions) and the [recorded validation status](docs/VALIDATION_4.26.23.md). For the graphical GitHub Desktop / File Explorer publishing workflow, see [publishing instructions](docs/GITHUB_PUBLISHING.md). To verify an untouched extraction of the release ZIP, run `python scripts/verify_release_inventory.py` before editing or checking out via Git.

## License and trademarks

No project license has been selected by the owner. Public source visibility does not itself grant an open-source license. The third-party runtime notices remain separate; the owner should confirm redistribution rights and choose a project license if desired. Product model names are used descriptively; this project is not affiliated with their manufacturer.

## Large keys / touch view

Choose **Settings → Large keys / touch view** or **Display → Toggle large keys / touch view**. The replica keeps its proportions; scroll to reach each key. LCD and Keys jump to their regions, Panels jumps to an Advanced side panel, and Fit returns to the ordinary window-fitting layout. OS single-pointer touch promoted to mouse input follows the same Swing event route. Physical touchscreen hardware and sensor-driven auto-rotation still require a real Windows device test.

For the expanded regression suite, run `bash scripts/test_extended_parity_audit.sh /absolute/path/to/captures` after building with Java 17+.

### Desktop installation

See [Desktop installers and compatibility](docs/INSTALLERS.md) for packaged
Windows and Linux builds, portable alternatives, and the native verification
limits. Windows 10/11 x64 are the primary targets; older Windows support is
best-effort, not a native compatibility certification.
