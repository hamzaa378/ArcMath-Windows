# NovaCalc v4.23.1 — implementation and verification record

Source baseline: v4.23.0 desktop and original Android v4.18.3. No Android mathematical or UI source file was modified. All three profiles remain available; ES has eight modes, CW thirteen apps, Enhanced thirteen CW apps plus isolated tools.

## Differential findings addressed

| Finding | Corrective change | Regression |
|---|---|---|
| Enhanced Android history 100 vs Windows 64 | Desktop history raised to 100; on-LCD history selection and restore | Retention, chronology, HOME, profile swap, GUI keys |
| Android nine Enhanced tool categories vs desktop seven | Introduced `EnhancedTools` contract and in-LCD menus | Count/labels and GUI header route |
| Android Enhanced display choices absent on desktop | LCD %, Table density, SHIFT legend sizes, capacity choices; persisted per user | Round-trip, invalid-value recovery, GUI setting and profile isolation |
| Spreadsheet Enhanced Copy/Fill missing | Reused existing `AndroidModeFlow` form + same `SheetMath.copy` / `fill` | Source→destination copy; B1→B5 relative fill; returns to same sheet |
| Enhanced offline graph and unit-circle tools missing | In-LCD Java2D previews; shared `GraphMath.sample` / real-angle trig | GUI preview/close; original Android engine regression |
| Enhanced CALC/SOLVE and Complex options not in tool launcher | Routed CALC/SOLVE into `ScalarWorkflow`; Complex rectangular/polar and prime-factor output | Legacy scalar, solver, key and AST tests |

## Tests executed on Linux build host

- Desktop controller: 27; mode engine: 59; v4.21 profile/AST: 29; Statistics/LCD: 45; three-profile mode-flow: 340; physical-key suite: 23; v4.23 Spreadsheet/Solver: 120; state persistence: 18; ES CALC/SOLVE: 15.
- Android production vs desktop differential: 91 menu comparisons and 42 Spreadsheet/Solver key-flow comparisons (compiled against Android JVM stubs).
- Added v4.23.1: **34 Enhanced core/state/persistence/isolation checks**, **14 physical GUI key/LCD/preview checks**. (Counts can be rechecked from the test output.)
- All desktop checks passed, including Linux GUI smoke tests under Xvfb.
- Inherited Android Java mathematical engine suite passed, including AST, symbolic, Statistics, plotting, long-number and numerical edge-case suites.
- Latest Android UI-path suites run independently, from v4.10, v4.11, v4.13–v4.18.3, passed. The single combined UI-path run exceeded the execution limit after its early groups; not labelled one uninterrupted full pass.
- Source integrity: **205 baseline Android v4.18.3 files unchanged**, confirmed via SHA-256 manifest.
- Linux JDK application compiled and self-tested; Linux `jpackage` launcher GUI and self-test passed; Debian `.deb` extracted with launcher self-test passed. Actual installation on external distributions not tested.
- Native Windows `.exe` creation, UAC prompts, all-users/current-user installer and uninstaller: **not executed on Windows here**. Windows scripts and source are included for host-side validation.

## Outstanding work before full Android parity signoff

1. Desktop remains an Android-derived adapter rather than sharing Android's entire production `MainActivity` navigation state machine.
2. Detailed every-key/every-submenu acceptance coverage is incomplete, including some Statistics Table and Matrix/Vector/Spreadsheet persistence and rare error workflows.
3. Enhanced Graph accepts a fixed -5 to +5 range in desktop, unlike Android's editable range form; unit circle preview is simplified. These extras are labelled supplemental, not original Casio functions.
4. Visual font metrics, artwork, scrollbar behavior, accessibility, all DPI scales and keyboard layouts require Windows/Linux screenshot and input testing.
5. Windows NSIS installation per-user and all-users, including privilege elevation, shortcuts, uninstall and retained per-user data, must be tested on Windows.
6. Android SDK/emulator run was not available; JVM UI stubs and unchanged source are not Android APK certification.

**Status:** v4.23.1 is a runnable, tested desktop source patch with Enhanced expansion and specific Android parity repairs. It is **not certified complete Android/Windows hardware parity**.
