# NovaCalc v4.19 — build, verification, scope, and remaining gaps

## Build and launch

The included JAR is produced with the stock JDK 17 toolchain; OpenJFX is not required for this runnable compatibility shell. The final desktop GUI for v4.20–v4.22 is intended to use JavaFX, with the v4.19 JavaFX adapter as its starting point. Both UIs share `DesktopModel`, `DisplayFormat`, `LcdTextViewport`, `PhysicalKeyMap`, `Expression`, `MathIODocument`, `MathIOEvaluator`, and existing numerical implementations.

**Windows / PowerShell (JDK 17+, Java and javac on PATH):**

```powershell
powershell -NoProfile -ExecutionPolicy Bypass -File .\scripts\build_desktop.ps1 -Test -Run
```

Or use `scripts\run_desktop.bat`. `-Test` compiles and runs the controller suite. The `.bat` launches the prebuilt cross-platform JAR. Windows `.exe` packaging must be built and tested on Windows; `scripts/package_windows.ps1` provides an unverified starting recipe, not a certified release.

**Linux (JDK 17+):**

```bash
bash scripts/test_desktop.sh
bash scripts/run_desktop.sh
```

Native Linux app image (requires JDK `jpackage`):

```bash
bash scripts/package_linux.sh
./desktop/native-packages/NovaCalc/bin/NovaCalc
```

**JavaFX adapter (OpenJFX SDK 17+, not built in the verification environment):**

```bash
export JAVAFX_SDK_LIB=/path/to/javafx-sdk/lib
bash scripts/build_javafx.sh
bash scripts/run_javafx.sh
```

## Verification matrix

| Check | Result | Limits |
|---|---|---|
| Java math + original AST compile, `bash scripts/test_engine.sh` | PASS | Java 21 compiler with `--release 17`; extensive inherited JVM engine assertions |
| Android UI Java stub tests, `bash scripts/test_ui_paths.sh` | PASS | All inherited tests including v4.18; Android framework *stubs*, not APK/real phone |
| New `DesktopModelTest` | PASS (27 assertions) | Arithmetic, trig, complex, both profile lists, long-value paging, state, angle, power, SHIFT nPr |
| `scripts/check_no_legacy_parser.py` | PASS | No second recursive-descent mathematical grammar |
| Desktop JAR `--self-test` | PASS | Java launcher + linked core and profile count |
| Desktop Swing GUI under Xvfb | PASS | GUI launches and remains running, no logged startup exceptions |
| Actual Swing button action regression | PASS | ES key calculations, visible LCD, CW profile/13 apps, SHIFT+9 complex, mode warning, power control |
| Linux jpackage app-image native launcher | PASS | JDK-bundled Linux executable created and self-tested; GUI launch under Xvfb |
| JavaFX module compile/launch | NOT TESTED | OpenJFX SDK and network package download unavailable |
| Windows `.exe` / `.msi` and installer | NOT TESTED | Requires actual Windows build and installation test |
| Android APK / API 26 runtime | NOT TESTED | Android SDK, emulator/device not available; minSdk remains 26 |

## Implemented desktop functionality in v4.19

Shared, Android-independent `DesktopModel` stores profile, mode, angle, number format, complex answer, variable map, expression entry and caret, shift/alpha state, power and LCD paging. `Expression.eval` routes through the existing AST evaluator. Swing GUI implements a usable initial physical-style keypad, dropdown app navigation, keyboard arithmetic entry, scrollable input/result views and mode guards. JavaFX source adapter uses the same controller and is isolated so a missing JavaFX SDK does not prevent building a runnable desktop application.

No compiled Android `.class` files or Android-only APIs are needed by the desktop build. The Android application and math source remain intact for regression and back-porting.

## Explicit gaps before claiming desktop parity

1. Most mode-specific workflows are not yet wired on desktop: Statistics and Distribution editors, Table, Spreadsheet, Equation/Inequality/Solver, Base-N, Matrix, Vector, Ratio and Math Box. A mode's presence in the dropdown **does not** imply an implemented workflow.
2. Desktop keypad is functional but not yet a manufacturer-exact rendering; advanced SHIFT/ALPHA actions and editor cursor positions are partial. The Android v4.18 keypad has not been rewritten.
3. Advanced MathIO AST editing on desktop, menu hierarchy, physical LCD line/scroll semantics, accessibility and screen scaling need integration and comparison.
4. The JavaFX module has not been compiled against OpenJFX. A JavaFX-enabled build host is required. The Swing runnable shell is a JDK-only working reference, not a replacement for planned JavaFX parity.
5. User must validate Windows packaging, Windows keyboard/HiDPI, real JavaFX runtime and Android device tests. Do not mark the Windows or complete Linux port verified on the basis of the JAR running on Linux.
6. Source ZIP includes the original Android source and all original tests; the uploaded v4.18 ZIP's SHA256 is stored in `desktop/docs/V418_UPLOADED_BASELINE_SHA256.txt` so the baseline is identifiable.

**Release decision:** v4.19 JDK desktop runnable smoke build: PASS. Complete Windows/Linux fx-991ES/fx-991CW parity: NOT YET VERIFIED.
