# NovaCalc 4.23.0 — Windows/Android parity and verification record

Reference: original Android **4.18.3**. Desktop base: **4.22.0**. Desktop v4.23 improvements have been compiled and executed in Linux JDK 17 bytecode mode, and a Linux native launcher was built; Windows native app-image/NSIS installer execution **not performed here**.

| Profile | Scope | Evidence | Remaining gaps |
|---|---|---|---|
| fx-991ES | All 8 modes preserved; CALC/SOLVE in LCD | Desktop mode-flow tests, ES CALC/SOLVE AST tests | All ES SHIFT+1 statistical actions, CALC input templates and physical LCD visual matching not fully covered |
| fx-991CW | All 13 apps preserved | 91 direct Android menu checks, 42 real Spreadsheet/Solver flow checks, 120 v4.23 workflow tests | Not every Spreadsheet undo/formula/protected-range or advanced mode submenu has end-to-end parity coverage |
| NovaCalc Enhanced | 13 CW apps plus separately gated extras | 340 three-profile tests, additional CW/Enhanced Spreadsheet/Solver tests, state round-trip checks | Enhanced desktop tools and history styling/retention not exhaustively compared with Android |
| Windows installation | `jpackage` app-image + NSIS per-user/all-users setup source | Source present and Linux JVM/JAR verified | Actual Windows compilation, setup dialogs, UAC, both install/uninstall paths still require a Windows run |
| Linux | Portable `jpackage` x86-64 image and `.deb` | Runtime launcher self-test, Xvfb startup, Debian extracted launcher | Ubuntu/Mint/Fedora/OpenSUSE host installations not all tested; non-x86-64 builds not provided |

## Newly tested v4.23 workflows

- CW/Enhanced Spreadsheet source→destination Copy and Cut via directional keypad, repeated Copy, BACK cancellation, contextual CATALOG Store, formula Grab, invalid source, cell editing.
- CW/Enhanced Equation Solver equation syntax, discovered variables, selected target, guess, result, `Ans`/variable storage, BACK into editable input, CW coefficient-grid AC semantics.
- ES CALC and SHIFT+CALC SOLVE inside the calculator LCD; shared AST evaluator and original numerical solver, no second parser.
- Restart persistence (round-trip) of display settings, variables, complex Ans, MatA/Vector registers, Table and Enhanced settings; missing/future schema handled safely.
- Direct differential test replays production Android `MainActivity.onKey` vs desktop stage transitions for Spreadsheet and Solver, **42 checks**; previous Android mode/menu differential suite **91 checks**.

## Observed regression results on build host

- Desktop: 27 controller, 59 mode-engine, 29 profile/AST, 45 LCD/Statistics, 340 three-profile, 23 physical-key, 120 v4.23 workflow, 18 state persistence and 15 scalar workflow assertions passed.
- Direct Android-vs-desktop: 91 menu + 42 v4.23 Spreadsheet/Solver checks passed. Android UI compiled against **JVM API stubs**, not Android Studio/emulator.
- Inherited Android math engine suite (`scripts/test_engine.sh`) passed, including AST, symbolic, Statistics, numerical edge-case and overflow scenarios.
- Inherited Android UI path suite (`scripts/test_ui_paths.sh`) passed, including the v4.18.3 Enhanced-profile group; tests exercise Android production dispatcher with stubs.
- Android source integrity: 205 v4.18.3 files byte-identical (`scripts/check_v4183_source_integrity.py`).
- Linux JAR test and GUI/Xvfb smoke passed, Linux `jpackage` native application-image self-test and GUI startup passed; Debian package extracted and launcher self-test passed.
- Source ZIP clean-extraction rebuild must also pass before final release. Windows native binaries cannot be certified on this host.

## Incomplete parity (NOT claimed fully implemented)

1. Desktop UI still has a cross-platform adaptation of Android `MainActivity` state rather than one fully shared production navigation controller. Some key-specific and secondary menu sequences may differ.
2. Complete Android-style editing for every Statistics, Table, Spreadsheet, Distribution, Matrix, Vector, Inequality, Base-N, Math Box and Equation sub-screen is not yet certified, despite broad regression coverage.
3. Pixel-for-pixel hardware/Android key art, LCD font metrics, long-number rendering at every DPI, native keyboard layouts and screen readers require comparison on real Windows machines.
4. Actual Windows installer `.exe` and all-users/current-user installation and uninstall scenarios must be verified on Windows. This release host cannot run Windows binaries.
5. Native Android APK build/emulator validation of the preserved Android 8 source still requires Android SDK/Gradle.

Do not label a mode as fully Android-equivalent merely because its engine calculations or entry menu tests pass.
