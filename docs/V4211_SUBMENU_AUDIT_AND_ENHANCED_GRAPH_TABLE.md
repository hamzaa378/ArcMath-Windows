# NovaCalc Android v4.21.1 — submenu navigation audit and Enhanced graph value table

## Baseline and policy
- Source baseline: Android v4.21.0. Five top-level profiles remain: ES, CW, Enhanced, DJ-120D, MJ-12D.
- The original ES/CW calculation engines, menu item lists, physical key coordinates, graphics, and commercial model arithmetic are unchanged in this increment. `PhysicalMenus` only changes the CW submenu **child metadata** that enables physical RIGHT-arrow selection.
- Enhanced retains the fx-991CW application capabilities, with graph tools added only under Enhanced Tools > Graphing workbench.
- Not a certified 1:1 physical-hardware reproduction. The source evidence does not establish pixel-perfect menus or hardware behavior for every menu path.

## Confirmed and corrected physical-mode navigation inconsistency
CW hardware supports RIGHT as an alternative to EXE when a menu item leads to a child list. The v4.21.0 menu handler implemented that behavior, but the child metadata was incomplete. Consequently RIGHT did nothing on some legitimate child entries.

| Profile / screen | Children now marked correctly | Verified route |
| --- | --- | --- |
| fx-991CW: Spreadsheet > TOOLS | Delete All; Auto Calc; Show Cell | Auto Calc and Show Cell RIGHT/ BACK |
| fx-991CW: Statistics > TOOLS | Edit; Frequency; Sort | Frequency and Sort RIGHT/ BACK |
| fx-991CW: Statistics > Edit | Delete All confirmation | Metadata check |
| fx-991CW: Distribution type menu | Binomial PD/CD and Poisson PD/CD List/Variable; Normal choices are direct | Binomial PD RIGHT/ BACK |
| fx-991CW: Distribution > TOOLS | Edit | Existing dedicated child flags retained |
| fx-991CW: Inequality | Degree choices lead to inequality-type menu | RIGHT/ BACK |
| fx-991CW: Math Box | Dice Roll and Coin Toss parameter lists | Both RIGHT/ BACK |
| fx-991CW: Table > TOOLS | Define f/g, Table Type, Edit | Define f/g RIGHT/ BACK |
| fx-991CW: SETTINGS | Calc Settings / System Settings / Reset | Calc Settings RIGHT/ BACK |
| fx-991ES | Separate numbered MODE/SHIFT MODE key workflow | Existing key-path tests pass; no changes |
| DJ-120D and MJ-12D | Independent Options/Review UI; no CW menu tree | Existing keypad/chooser/held-review tests pass; no changes |

The fx-991CW's native Calculation, Equation, Table, Distribution, Spreadsheet, Statistics, Math Box, and Settings paths were checked against the *original fx-570CW/fx-991CW* online manual, not new CW+ editions. The manual documents the RIGHT-arrow submenu control as well as the app-specific menus; see links below.

## Enhanced graphical calculator: new graph-linked numerical table
1. Enter NovaCalc Enhanced, open Enhanced Tools > Graphing workbench.
2. In the graph, choose OPTIONS > **Graph value table (Enhanced)**. (Appended as option 19; older option positions 1–18 unchanged.)
3. Supply Start x, End x, and a row count from 2 to 21. The defaults follow the current x-window and use 11 rows.
4. Select a numerical row to move the graph cursor to that exact x-coordinate and inspect all ordinary function results. Domain failures show `undefined`, without losing other rows.
5. The linked table is read-only: it does not mutate Ans, user variables, fx-991CW Table state, or existing plotted functions. Parametric and polar curves continue to have their own parameter-trace tools; they are not misrepresented as ordinary y=f(x) table columns.
6. The new table reuses the existing AST calculation engine and graph session. It performs finite-range, max-row and invalid-domain checks rather than allocating unbounded samples.

## Source / build changes
- `app/src/main/java/com/novacalc/app/math/PhysicalMenus.java` — submenu child metadata.
- `app/src/main/java/com/novacalc/app/math/EnhancedGraphTable.java` — new read-only graph table model.
- `app/src/main/java/com/novacalc/app/MainActivity.java` — new Enhanced-only menu action and parameter/value-table workflow.
- `app/build.gradle` — 4.21.1 version stamp.
- Three new focused tests under `engine-tests/`; earlier graph-menu tests updated for one **appended** menu item.
- `scripts/test_v4211_focus.sh`, `test_engine.sh`, `test_ui_paths.sh`, and `build_windows.ps1` register those tests.

## Verification record (this environment)
| Check | Result |
| --- | --- |
| Android Java source compile against minimal API signatures | PASS (not native Android build) |
| v4.21.1 graph-to-table numerical assertions | PASS, 22 |
| v4.21.1 CW/ES/commercial submenu-key assertions | PASS, 35 |
| v4.21.1 graph-to-table interface assertions | PASS, 10 |
| v4.7 CW/ES menus and HOME navigation | PASS, 46 |
| v4.18.2 contextual menus | PASS, 24 |
| v4.13 physical keys, solver, catalog | PASS, 33 |
| v4.18.4 modal menu and long-value layout | PASS, 76 |
| v4.20.7 DJ/MJ layout | PASS, 53 |
| v4.20.9 artwork/theming/profile isolation | PASS, 810 |
| v4.20.6 held commercial review UI | PASS, 26 |
| v4.19.4 Ans continuation UI | PASS, 192 |
| v4.21 legacy curve trace, Distribution, graph isolation | PASS in targeted reruns |
| Menu crash safety | PASS, 44 probes and 10,960 randomized dispatch actions |
| Full inherited engine suite | INCOMPLETE: no failures seen before timeout (stopped during long legacy tests) |
| Full inherited UI suite | NOT RUN as a complete script; selected relevant suites passed |
| Native Gradle `assembleDebug` / Android phone tests | NOT RUN (no SDK/attached devices here) |

The injected renderer failures in the crash test are intentional; they do not represent newly observed device crashes.

## Remaining gaps and caveats
- A comprehensive audit of every menu and every numerical result on **physical hardware** remains open. Source-level menu reachability and regression suites are not equivalent to side-by-side physical verification.
- Original CW QR Code settings and QR behavior are outside this release (already noted as absent in older NovaCalc releases).
- Enhanced is **not** yet a full graphing/CAS product. Saved graph workspaces, inequality shading, scatter/regression overlays, exact axes after rotation, advanced CAS, implicit/3D plotting and cross-platform parity remain open.
- Do not infer native Android build or crash-free phones from JVM-stub compilation.

## Physical-reference manuals (original models)
- [Casio original fx-991CW guide](https://support.casio.com/global/en/calc/manual/fx-570CW_991CW_en/)
- [Casio CW menus and submenu controls](https://support.casio.com/global/en/calc/manual/fx-570CW_991CW_en/before_using_the_calculator/getting_started.html)
- [Casio CW Table menus, rows and data retention](https://support.casio.com/global/en/calc/manual/fx-570CW_991CW_en/using_calculator_apps/creating_a_number_table.html)
- [Casio CW Spreadsheet TOOLS](https://support.casio.com/global/en/calc/manual/fx-570CW_991CW_en/using_calculator_apps/using_spreadsheet.html)
- [Casio CW Distribution calculation types](https://support.casio.com/global/en/calc/manual/fx-570CW_991CW_en/using_calculator_apps/distribution_calculations.html)

## Windows APK build and acceptance
From a fresh extracted folder in PowerShell:

```powershell
powershell -NoProfile -ExecutionPolicy Bypass -File .\scripts\build_windows.ps1
```

The build script runs the new tests and inherited checks before Gradle. Test on Android phones across CW Spreadsheet > TOOLS > Auto Calc and Show Cell with RIGHT, Statistics > TOOLS > Frequency/Sort with RIGHT, Distribution type > Binomial PD > List, Math Box > Dice Roll, and the Enhanced graph-to-table flow. Verify BACK and HOME recovery after opening nested menus.
