# NovaCalc v4.21.3 — ES / CW / Enhanced Android-to-desktop parity audit

**Reference:** uploaded NovaCalc Android v4.18.3, 2026-11-07, using its existing Java AST engine and math models. **Last stable baseline:** v4.21.2 ZIP, left unchanged. **Scope:** this report distinguishes *mode available*, *tested math / key sequence*, and *full Android workflow parity*. Passing a Java math test does not imply screen, navigation or install parity.

## Profile inventories

- **fx-991ES:** exactly eight main modes: `COMP`, `CMPLX`, `STAT`, `BASE-N`, `EQN`, `MATRIX`, `TABLE`, `VECTOR`.
- **fx-991CW:** exactly thirteen apps: `Calculate`, `Statistics`, `Distribution`, `Spreadsheet`, `Table`, `Equation`, `Inequality`, `Complex`, `Base-N`, `Matrix`, `Vector`, `Ratio`, `Math Box`.
- **NovaCalc Enhanced:** the same thirteen CW-layout apps, **not** a third Casio model. Its optional extensions (history, quick switching, complete result, readable LCD, extended Table rows) must remain separate from the original CW CATALOG/TOOLS/SETTINGS/FUNCTION menus.

## Mode-by-mode cross-profile findings

| Function / mode | ES | CW | Enhanced | Verified desktop behavior and remaining gap |
|---|---|---|---|---|
| Standard calculation | COMP | Calculate | Calculate | Shared `Expression` AST and numerical results verified across profiles. Structured MathIO editing/caret/template UI is not yet fully Android-equivalent. |
| Complex | CMPLX | Complex | Complex | Existing AST complex arithmetic and result output; complete polar, formatting and physical-menu workflows still require UI parity work. |
| Statistics | STAT | Statistics | Statistics | One/two-variable `StatisticsTable`, regression families, frequency, sort, detailed results, STAT Calc verified. Exact ES SHIFT+1 category navigation and all CW contextual menus not yet identical. |
| Base-N | BASE-N | Base-N | Base-N | Binary/hex/oct/decimal selection and AST-independent original `BaseNPhysical` evaluation checked. Bitwise physical-key sequences, full base rules and status/glyph parity remain incomplete. |
| Equation | EQN | Equation | Equation | ES four TYPE options; CW Simul/Polynomial/Solver menu; Android `CalculatorGrid`, `EquationMath`, `PolynomialMath`, and exact-rational CW simultaneous results checked. CW Solver target/initial-value/validation/result-back behavior needs further UI validation. |
| Matrix | MATRIX | Matrix | Matrix | Register selection, ES 1–3 and CW 1–4 dimensions, `CalculatorGrid`, per-session retention of MatA–D across app switching checked. Original Android operation-specific input prompts, cross-launch persistent storage and some TOOLS return paths need completion. |
| Table | TABLE | Table | Table | ES f(x)/Start/End/Step then read-only table; CW first opens a four-row editable `NumberTable`, TOOLS Range / Define f,g / Type / Edit. `TableDisplayOptions` physical limits apply to ES/CW; Enhanced can opt into 100/250/500 rows. Original CW CATALOG storage, step editing and all reset/retention details still need work. |
| Vector | VECTOR | Vector | Vector | Register selection, 2D/3D `CalculatorGrid`, arithmetic and correct DEG/RAD/GRAD angle handling. Original Android operation menus, persisted registers across process restarts and exact key placement need more verification. |
| Distribution | Not an ES main mode | Distribution | Distribution | Seven original `CwDistributionMenu` choices, Variable/List split, `DistributionList`, normal/binomial/Poisson calculations; variable result now updates `Ans`. List edit errors and all Android return/parameter-retention cases require more testing. |
| Spreadsheet | Not an ES main mode | Spreadsheet | Spreadsheet | `SheetMath` A1–E45 grid (170 used-cell cap), selected-cell editing, Fill/Copy/Cut/Auto Calc/Show/Erase tools routed in LCD. Full Android key-level formula editing, CATALOG and selection/paste gestures remain incomplete. |
| Inequality | Not an ES main mode | Inequality | Inequality | Degree → sign → coefficient grid → existing `CWMath.inequality` result checked; printed math notation / result paging requires visual comparison. |
| Ratio | Not an ES main mode | Ratio | Ratio | A:B=X:D and A:B=C:X choices, Android `CalculatorGrid`, Android `CwCoefficientScreen.exactRatio` (for supported literal coefficients) verified. Full physical editor geometry and natural-expression output still need manual target-host tests. |
| Math Box | Not an ES main mode | Math Box | Math Box | Dice/Coin choice, attempts, Same Result fixed seeds, original `MathBoxTable` for per-trial and relative-frequency Sum/Difference. Every Android result/back/row navigation step and hardware display sizing still need verification. |

**Audit verdict:** all 8 ES mode entry points and all 13 CW and Enhanced app entry points have test coverage. Key-operation sequences and representative math are exercised in each profile. **This is NOT full Android feature parity**: several mode submenus, secondary key actions, native rendering and state persistence paths remain unported or not validated.

## Fixes implemented in v4.21.3

1. Stop using the v4.21.2 generic desktop input form as the default path for Table, Equation, Matrix, Vector and other structured apps. Their LCD state is driven by `AndroidModeFlow` and the **existing Android Java editor/math classes** (`NumberTable`, `CalculatorGrid`, `DistributionList`, `SheetMath`, etc.). The optional F5 batch tool remains separate.
2. Preserve matrices and vectors in `DesktopModel` across desktop app/mode selection, matching Android's application-level registry. Do not confuse this with cross-process persistence, which is **not** yet implemented.
3. Persist Table f(x), g(x), type, range and current table within a desktop application session; leaving Table for another app discards the transient generated table and range, retaining function definitions and type. ES and normal CW caps remain unchanged.
4. Implement Enhanced-only opt-in Table-capacity selection of 0/100/250/500 in the Enhanced tools menu; the ES/CW profiles cannot activate it. The legacy desktop batch calculator now applies the same capacity policy.
5. Restore the Android order for all seven Distribution choices, negative coefficient entry and mode-local `=` handling; Variable distribution results update shared `Ans`.
6. Use Android `CwCoefficientScreen` exact-rational formatting for CW simultaneous equations and Ratio with literal decimal coefficients.
7. Replace Math Box's simplified text list with the original `MathBoxTable` views. Model Android Same Result options and allow repeatable #1/#2/#3 simulations, with an unfixed seed when Off.
8. Use the active angle unit for Vector angle results rather than always converting to degrees; scalar vector results update the existing `Ans` state.
9. Replace stale desktop tests that expected CSV / batch forms. The 340-assertion cross-profile regression suite exercises app entry, menu order, editable tables, coefficient grids, result values, history and Extended settings for each relevant profile.

## Still necessary for v4.22 parity certification

- **Shared Android/desktop navigation implementation:** current `AndroidModeFlow` is a UI-neutral desktop adapter derived from Android `MainActivity`, not yet the same reusable production mode-controller class called by *both* frontends. This is the central remaining architecture gap. Refactor the mode state machine into a shared module and use it on Android and desktop before certifying full behavioral parity.
- **All physical keys and menus:** model-specific SHIFT/ALPHA, SETTINGS, FORMAT, CATALOG, FUNCTION, SOLVE and ES/ CW-specific back behavior; every function-argument template and long natural equation editor. Not all handlers are ported.
- **Cell-based modes:** every Matrix, Vector, Table, Spreadsheet, Distribution and Statistics edge case, including session resets, tabular scrolling, invalid input recovery and persistence to disk.
- **Enhanced-only tools:** original full history navigation, alternate LCD layouts, touch long-press equivalents, and extension isolation across app switches.
- **Actual device/host tests:** full Android Gradle build, Android 8 device/emulator, real Windows native GUI + NSIS Current user / All users install/uninstall, Linux native installs on representative Ubuntu/Mint/Debian plus portable launches on Fedora/Arch, pixel/artwork and keyboard testing. The optional JavaFX wrapper is not part of the verified runtime.

## Verification reproducibility

Run inside the extracted source project:

```bash
bash scripts/test_desktop.sh
bash scripts/test_engine.sh
bash scripts/check_android_sources_with_stubs.sh
bash scripts/test_ui_paths.sh
python3 scripts/check_v4183_source_integrity.py
```

The tests performed here used Java 17-compatible source on Linux. GUI checks used Xvfb. Android UI tests were compiled/run using **Android stubs**, not an APK; Linux `jpackage` app image and .deb were built, with executable startup/self-tests, but not installed on every target distribution. Windows installers cannot be verified on a Linux host.
