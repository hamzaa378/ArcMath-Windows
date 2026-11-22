# NovaCalc v4.23.3 — Android-to-desktop submenu differential audit

Reference: uploaded Android v4.18.3 MainActivity/CalculatorSkin and shared math definitions. Desktop target: v4.23.3, tested in Linux JVM Java 17 target (JDK 21 host). Real Android APK/UI and real Windows native installer not executed here.

| Interaction | v4.23.2 discrepancy | v4.23.3 status |
|---|---|---|
| CW/Enhanced numbered-menu keys | Desktop activated highlighted menu entries by number | Corrected; only cursor/EXE activates entries; 59 headless + differential coverage |
| CW/Enhanced RIGHT / LEFT | Desktop moved selection rather than entering/up one submenu level | Corrected for menu hierarchies with Android child markers; SETTINGS, Equation, Table, Base-N tested |
| CW/Enhanced AC from menu | Desktop sometimes treated AC as one-level BACK or did nothing | Menu stack dismissed; direct comparisons pass |
| Desktop graphical HOME/tools overlays | CW number shortcuts were accepted | Number shortcuts suppressed, HOME cursor movement retained; GUI tests pass |
| CW two-variable Statistics Calc | Regression family selection was skipped | Android seven-option Regression Type menu added, checked against production MainActivity |
| CW Reg Results | Showed enum names (LINEAR etc.) instead of the Android equation labels | Original seven labeled regression forms restored |
| ES Statistics SHIFT+1 | Dynamic `Distr / Reg` placeholder and wrong Edit item labels | Original context-sensitive `Distr` / `Reg` and `Ins` / `Del-A` labels restored |
| CW Statistics Frequency submenu | Selected first item regardless of stored frequency setting | Highlights current On/Off state, preserves existing observations if unchanged |
| Table and Spreadsheet TOOLS | RIGHT entered selections even without children | RIGHT only enters known child submenu; original menu arrays reused |
| Base-N CATALOG | RIGHT/LEFT action diverged | Nested category open/back key sequence compared directly with Android |

## How to reproduce differential tests

```bash
bash scripts/test_desktop.sh
```

`V4233SubmenuDifferentialTest` runs **169** actual Android `MainActivity.onKey` versus desktop menu assertions, for CW and Enhanced SETTINGS, Equation, Table, Base-N, Spreadsheet, Statistics, plus ES Statistics. `V4233WindowsMenuTest` provides **59** Windows-JDK-compatible assertions without Android stubs, and is wired to `scripts/build_desktop.ps1 -Test`.

The Android dispatcher is compiled against API signature stubs; this checks menu/state behavior but not rendering, touch coordinate fidelity, or Android runtime conditions.

## Unverified / unfinished parity

Exact key artwork, some mode-specific nested menus and edge-case editing/return/error workflows in Matrix, Vector, Spreadsheet, Distribution, Complex, and Equation, live Windows installation and uninstall scopes, and Android device rendering. Passing mode-launch or menu-label checks does not prove full Android equivalence. Preserve the prior v4.23.2 release as the rollback baseline.
