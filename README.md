# ArcMath Studio — Desktop HF8

ArcMath Studio (formerly NovaCalc) is a Java desktop calculator with four hardware-inspired profiles and a separate Advanced workspace. This repository is the Windows/Linux source-only desktop edition, v4.26.18 HF8. It does not ship the mobile app or depend on a mobile SDK.

**Development status:** HF8 is a locally tested candidate. HF7 passed targeted Windows tests; HF5 remains the last comprehensive UI audit baseline. Full physical equivalence is not claimed. This is an independent calculator project, not an official Casio product or endorsement.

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
powershell.exe -NoProfile -ExecutionPolicy Bypass -File .\scripts\verify_hf8_targeted.ps1
```

For the optional GUI tests, add `-Gui` when an active desktop is available. The script discovers a full JDK; use `-JdkHome 'C:\path\to\jdk-17'` if necessary.

On **Linux**:

```bash
bash scripts/verify_hf8_targeted.sh
# Optional GUI regressions (requires xvfb-run)
xvfb-run -a python3 scripts/test_desktop.py --compile-all --gui
```

The targeted gate currently runs 10 test programs (489 checks). The optional UI programs add 278 checks, for 767 checks in 12 programs. Test counts are reported by the test programs; this is not a code coverage percentage. All 56 desktop test source files compile. The historical `CrossProfileAndroidFlowTest` is preserved unchanged and is not part of the targeted gate because its expected inequality formatting and Vector menu path remain unresolved. To run it as a separate diagnostic (requires a graphical desktop): `python scripts/test_desktop.py --legacy-cross-profile`. This option is expected to return a nonzero status until the issue is reconciled.

## Launch

After building, launch with an isolated state directory to avoid modifying an existing installation's calculator state:

Windows:

```powershell
java "-Darcmath.userDataDir=$PWD\hf8-user-data" -jar .\desktop\dist\ArcMathStudio-Desktop-v4.26.18.jar
```

Linux:

```bash
java "-Darcmath.userDataDir=$PWD/hf8-user-data" -jar desktop/dist/ArcMathStudio-Desktop-v4.26.18.jar
```

The convenience launch scripts `scripts/run_desktop.bat` and `scripts/run_desktop.sh` use the normal installed application's state location unless an isolated JVM property is supplied by a direct Java invocation.

## Packaging (optional)

- Windows app image: `powershell.exe -NoProfile -ExecutionPolicy Bypass -File .\scripts\package_windows.ps1 -ImageOnly`. Omit `-ImageOnly` to build the NSIS installer (requires NSIS 3). Installation can replace an existing installation; keep a verified backup first. The installer has not been rebuilt or installed on Windows for HF8.
- Linux self-contained portable archive: `bash scripts/package_linux.sh`. Requires `jpackage` and `xz`. Optional Debian package: `bash scripts/package_linux_deb.sh` (amd64, requires `dpkg-deb`). Native package generation is separate from the tested JAR build.
- Optional JavaFX adapter: set `JAVAFX_SDK_LIB` to a JavaFX SDK's `lib` directory and run `bash scripts/build_javafx.sh`. The adapter is not required for the default build and was not separately tested in HF8.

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
 docs/                             HF8 changes, test results and scope
```

The desktop core contains platform-independent Java classes that were historically maintained in a common mobile/desktop source tree. Their existing Java namespace (`com.novacalc.app.math`, and two Java-only keypad/palette classes) is retained for compatibility. These are the desktop calculator's dependencies, not a mobile application. There is no mobile activity, manifest, resource tree, Gradle wrapper, APK or mobile SDK dependency in this repository. See `docs/HF8_DEVELOPMENT.md` and `docs/EXCLUDED_MOBILE_TESTS.md`.

## GitHub

Extract the ZIP, open the inner `ArcMathStudio-Desktop-HF8` folder and commit its contents, including `.github`, `.gitignore`, and `.gitattributes`. The CI workflow is configured to compile/test on Windows and Linux using JDK 17 and upload the built JAR as a workflow artifact. It has not yet executed on GitHub-hosted runners. The repository intentionally excludes generated JARs, native packages, test evidence recordings and local calculator data. A source inventory is provided for the original ZIP; after editing files or Git newline conversion, regenerate or use it only as release evidence.

## License and trademarks

No license has been selected on the owner's behalf. Before publishing publicly or granting redistribution rights, choose a license that you are authorized to apply and review third-party rights and branding. Product model names are used descriptively; this project is not affiliated with their manufacturer.
