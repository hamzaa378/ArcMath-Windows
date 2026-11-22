# NovaCalc Desktop Port — four-release plan (v4.19–v4.22)

**Updated Android handoff:** The desktop baseline is now v4.18.2 rather than v4.18. Read `V4182_DESKTOP_PORT_DELTA.md` before extracting the shared core. In particular, use the new pure-Java `CwFormatMenu`, updated CATALOG/SETTINGS definitions, and a separate application-only extras menu. Keep v4.18.1 status-strip and key-artwork changes as well.


## Goal and boundaries

Deliver one shared Windows/Linux desktop application matching the existing NovaCalc fx-991ES and fx-991CW calculator functions, AST-only evaluator, key workflows, menus, long-number paging and error handling, while continuing to support Android 8.0+. Use a shared Java core, not independent Windows and Linux parsers.

**What is already reusable:** At the v4.18 baseline the `app/src/main/java/com/novacalc/app/math` folder contained 61 plain-Java source files (63 by v4.18.2) and no Android imports. The Android `MainActivity` contains controller/state logic; `CalculatorSkin` contains Android Canvas-specific drawing. These cannot just be copied into a Windows executable unchanged.

**Proposed desktop UI:** JavaFX using drawn/scalable vector keycaps and an LCD canvas or nodes, providing ES/CW profile switching. Package self-contained runtimes using `jpackage` on **each native target OS**. Windows targets EXE/MSI; Linux targets DEB/RPM; portable app images are an optional extra. Do not claim an MSI or DEB was produced before verifying installation and launch on that OS.

## v4.19 — shared architecture (1–2 weeks estimate)

- Move only Java-independent calculation, formatting, function menus, key mapping and persistent state into a `core` module.
- Introduce `CalculatorController`, `CalculatorState`, a `KeyAction` abstraction and a rendering-neutral LCD view model. Android Activity and Canvas should adapt to this API, avoiding duplicate evaluation.
- Preserve input/cursor state, AST templates, mode-specific forms, history, AC/SHIFT/ALPHA and key navigation.
- Run all prior engine tests in the shared core; compile Android against SDK stubs after extraction.
- Acceptance: calculation and menu state tests match v4.18 with no duplicate calculator parser.

## v4.20 — Windows desktop beta (2–3 weeks estimate)

- Implement JavaFX ES/CW physical keypad and LCD, mouse, keyboard equivalents, resizable/scaled layout and readable paging.
- Connect all core apps/modes, including Distribution, Table, Spreadsheet, Matrix, Vector, Complex, Base-N, Statistics, Equation/Solver, Inequality, Ratio, Math Box.
- Create self-contained Windows app image and installer; test install, launch, input, save settings, exit/uninstall.
- Acceptance: end-to-end key-sequence regression on Windows including distribution high-precision results.

## v4.21 — Linux desktop beta (1–2 weeks estimate)

- Run the same JavaFX UI + shared core on Linux; do not fork features or calculation logic.
- Fix font fallback, HiDPI scaling, mouse-wheel/keyboard focus, paths and packaging; produce DEB/RPM on matching Linux builders.
- Confirm both profiles, all app modes, edge cases and persistence behave equivalently on Windows/Linux.
- Acceptance: successful install, launch, computation and uninstall on supported Linux reference machines.

## v4.22 — hardening and desktop parity release (2–3 weeks estimate)

- Re-run the entire numerical and UI workflow matrix on Android, Windows and Linux; investigate any cross-platform difference.
- Correct desktop visual symbols, keypad geometry and scrolling, including long decimals and result paging.
- Test cold starts, power ON/OFF, persistence, error recovery, incorrect formulas, screen resizing and keyboard-only navigation.
- Publish versioned ZIP source, release notes, Windows installer/app image and Linux packages only when the corresponding build actually succeeds.
- Acceptance: mandatory engine tests, all 13 CW and eight ES app smoke tests, key/SHIFT paths, native smoke testing, no known P0/P1 failures.

## Estimate and schedule risk

Total estimated full-time engineering effort: **6–10 weeks**, for one experienced developer familiar with Java/JavaFX and access to Windows and Linux test machines. The four-version plan is a scope cap/goal, **not a verified delivery commitment**. If parity deficits require major rewriting or design changes, prioritize function preservation and ship an accurate partial beta rather than claim 100% parity.

## Cross-platform acceptance checklist

- [ ] Shared AST and math core is the only calculation implementation.
- [ ] No feature intentionally dropped from the v4.18 Android baseline.
- [ ] Complete inherited engine tests pass under JDK 17+.
- [ ] Both ES and CW UI modes and all their supported submenus operate from keyboard and pointer.
- [ ] Long decimals remain readable and every digit can be accessed without mutation.
- [ ] Windows installation and smoke tests actually run on Windows.
- [ ] Linux installation and smoke tests actually run on Linux.
- [ ] Android 8+ build and key regression paths remain intact.
- [ ] Packaging and device/browser/OS gaps are explicitly listed rather than concealed.
