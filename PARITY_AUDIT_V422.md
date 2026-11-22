# NovaCalc v4.22.0 — mode-by-mode Android/Desktop feature parity audit

**Reference:** Original Android v4.18.3 code (`MainActivity`, `CalculatorSkin`, app math classes). **Desktop:** v4.22.0 derived from v4.21.3; ES, CW and Enhanced. **Meaning of test:** a passing menu comparison does not imply complete input/selection/validation/visual equivalence.

| Mode | Profiles | Reused from Android / verified in desktop | Remaining certification gap |
|---|---|---|---|
| Calculate / COMP | ES, CW, Enhanced | AST evaluator; MathIO session; physical modifiers; answer display; RCL/STO and M; HYP and MathIO calculus templates | Complete CALC substitute/SOLVE physical prompts, secondary key behaviors, exact LCD typography |
| Complex / CMPLX | ES, CW, Enhanced | Same `Expression` complex math; CW FORMAT action policies | All physical polar key paths and menu context states, symbolic/natural rendering |
| Statistics | ES, CW, Enhanced | Original `StatisticsTable`, `StatisticsResultLayout`, `StatisticsExpressions`; menu labels and detailed descriptive/regression results; frequency and sorting | All Android table cell editing/recovery and every ES SHIFT+1 contextual statistic action |
| Base-N | ES, CW, Enhanced | Android `BaseNPhysical` width-aware evaluator; CW FORMAT cycling; Android CATALOG hierarchy; ES base-key selection | Every physical hex/bitwise SHIFT key sequence; input-validation parity and post-result base switching |
| Equation | ES, CW, Enhanced | ES 4 type menus, CW Simul/Polynomial/Solver menu, original `CalculatorGrid`, `EquationMath`, exact formatting | Full CW Solver target/initial-value/error/continue/back state machine |
| Matrix | ES, CW, Enhanced | Register selection, `CalculatorGrid`, math, MatA–D session persistence | Original per-operation prompts and cross-process register recovery |
| Vector | ES, CW, Enhanced | Register edit, grids, angle units, original Vector TOOLS vs VARIABLE, vector mathematics | Saved register UI detail and automatic persistence across process restarts |
| Table | ES, CW, Enhanced | ES f(x) entry/range; CW editable `NumberTable`; original TOOLS & CATALOG Store; original ES/CW caps and Enhanced-only extra capacity | All Android cell interactions, scroll, persistence and AC/RETURN edge conditions |
| Distribution | CW, Enhanced | Seven original distributions, List/Variable paths, `DistributionList`, Store/TOOLS Edit, update Ans | Full parameter/cell retention and return-to-previous-step validation |
| Spreadsheet | CW, Enhanced | Android `SheetMath`, five-column/45-row sheet, modes/TOOLS options | Clipboard grab/paste focus/selection, formula editing, complete protected-range and undo behavior |
| Inequality | CW, Enhanced | Degree/sign menus, original coefficient editor and inequality math | Exact LCD inequality glyph/result paging on target hosts |
| Ratio | CW, Enhanced | Original menu options, `CalculatorGrid`, exact fractional solutions | Full natural UI notation and per-step physical editing behavior |
| Math Box | CW, Enhanced | Dice/coin selection, `CWMath.Simulation`, same fixed-seed options and `MathBoxTable` | Fine-grained result/back/row-navigation behavior and hardware artwork |

## Global differences that still prevent a claim of full parity

1. Android's production navigation is part of `MainActivity`, while desktop has platform-neutral `DeviceMenuController`, `HardwareModeSession` and `AndroidModeFlow`. These now reuse the same mathematical/state/layout models and some menu definitions, but **not one fully shared production mode state machine**.
2. Some Android physical key operations remain unsupported or simplified, including interactive CALC/SOLVE and special selection/editing actions across mode screens. A dialog/warning still exists for unfinished CALC workflow.
3. Full persistent app data equivalence, visual glyph-for-glyph accuracy (ES/CW LCD and keypad), overflow/scroll synchronization, keyboard remapping edge cases and target Windows/Linux runtime certification remain incomplete.
4. Windows native `.exe` and installer cannot be tested on the Linux CI host. The NSIS Current user / All users source and self-test scripts are provided for actual Windows execution.
5. Android on-device/Gradle APK test was unavailable. Android UI suite ran against explicit JVM stubs; original 205 Android baseline source files were unchanged.

## New cross-profile checks

`desktop/tests/AndroidDesktopDifferentialTest.java` instantiates Android's real `MainActivity` against stubs and replays mode selection/TOOLS and SETTINGS/CATALOG/EQUATION key sequences, comparing menu entries with desktop for ES, CW and Enhanced. **91 assertions passed**, including all 8 ES and 13 CW/Enhanced app entry points and their menu behavior when visible. This is stronger than copying Android menu names into independent tests, but only tests the covered menu paths, not full editing behavior.

`desktop/tests/V422PhysicalKeyParityTest.java` adds **23 assertions** for physical memory, HYP, AST calculus templates, menu/power transitions, Vector TOOLS and Base-N. Existing desktop suites: 27 controller, 59 mode-engine, 29 multi-profile, 45 LCD/Statistics and 340 three-profile mode-flow checks. Inherited Android engine and UI-path suites passed.

**Verdict:** v4.22.0 is buildable and runnable and improves Android-derived behavioral parity, but **complete Android parity remains not certified**. Treat Windows native installation and deeper mode workflows as acceptance gates before stable-signoff. If these cannot be completed in this version, use the user-approved v4.23 stabilization release.
