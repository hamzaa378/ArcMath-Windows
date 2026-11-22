# NovaCalc v4.21.2 — Release and parity boundaries

**Starting point:** v4.21.1 source. **Version in app/build.gradle:** 4.21.2, versionCode 42102. Android minSdk 26.

## Implemented in Enhanced

1. Equal-axis graph scaling. Menu: Enhanced > Graphing Workbench > OPTIONS > Equal-axis scale (1:1). The renderer uses the current plot panel dimensions so a unit in X consumes the same pixels as a unit in Y. Switching off restores the original auto/manual Y window without changing the underlying AST or curves. Circles retain physical proportions; visibility may crop due to the view change.
2. Three persistent workspace slots. Menu: OPTIONS > Save graph workspace / Load graph workspace / Delete saved workspace. Includes Cartesian formula list, parametric/polar formulas and domains, graph X/Y window, manual/auto Y, grid setting, equal-axis flag, saved angle unit, Cartesian trace and extra-curve parameter trace. Saves are versioned, size-bounded and restored transactionally. This is on-device Android Preferences, not cloud sync; clearing app data removes the slots.
3. Old graph actions remain at their former menu positions (0–18). New commands are 19–22.

## All four physical-calculator profiles

No unverified artwork or firmware behavior was introduced. The original fx-991ES and fx-991CW application key layouts, scientific calculation engines, physical mode inventories, and the DJ-120D / MJ-12D arithmetic/review/keypad code were preserved byte-for-byte relative to v4.21.1. Their inherited menu, key-dispatch, artwork, Base-N, statistics, commercial arithmetic, and stress tests were rerun. This is **regression protection**, not a claim of complete physical parity.

## Physical-mode gaps requiring actual Casio references and device screenshots

- **fx-991ES:** nested MathIO cursor/SHIFT legend parity, LCD scaling, exact numeric rounding/error screens and eight-mode end-to-end key traces.
- **fx-991CW:** physical context-dependent menus, spreadsheet and Table screen behavior, QR functionality (deliberately absent), LCD shading/fonts and calculation precision.
- **DJ-120D:** GO TO/correction at 150 steps, decimal/round switches with boundary values, physical digit/indicator positions and rapid touch input.
- **MJ-12D:** model-specific arrow/correction/GT behavior, grouping formats, exact screen/key geometry and rapid entry.

See official Casio original fx-991CW reference https://support.casio.com/global/en/calc/manual/fx-570CW_991CW_en/ and product manuals for DJ-120D/MJ-12D (not the Plus editions).

## Native device acceptance before claiming release

1. Build on Windows with `powershell -NoProfile -ExecutionPolicy Bypass -File .\scripts\build_windows.ps1`.
2. Enhanced: plot `x^2`, polar `3` over 0..360 in DEG, and parametric `(2*cos(t), 2*sin(t))` in RAD. Enable 1:1, rotate the phone, confirm circles remain round. Switch to auto aspect and check axes return to earlier behavior.
3. Save graph to slot 1, modify function/window, load slot 1, verify plots/trace/settings reappear. Close app, relaunch and reload. Test an empty slot and deletion confirmation.
4. Enter CW Table and Spreadsheet, Statistics/Distribution, Base-N, then ES Matrix/Statistics; check original menu/keys and no new Enhanced options. Test both commercial modes' 12-digit entry, memory, GT, 150-step review and physical key locations.
5. Test at minimum supported API 26 and on both previously crash-affected phones. Record any Android Logcat errors or visual differences.

## Scope caveats

The source-level Android stubs are not a native APK compiler or physical test device. The full inherited suites exercise many routes but cannot establish pixel-perfect artwork, tactile timings or hardware firmware equivalence. Windows and Linux desktop application code is not modified here.
