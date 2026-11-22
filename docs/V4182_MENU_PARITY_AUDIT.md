# v4.18.2 source audit — fx-991CW and fx-991ES interface comparison

Audit references: Casio original fx-570CW/fx-991CW online User's Guide, especially *Using FORMAT*, *Using CATALOG*, *Using TOOLS*, *Using Spreadsheet*, *Creating a Number Table*; original fx-991ES documentation for MODE/SETUP. This audit distinguishes source-confirmed changes from complete hardware fidelity.

| UI surface | Source finding in v4.18.1 | v4.18.2 disposition | Verification scope |
|---|---|---|---|
| CW FORMAT | Nine entries always opened | Result-state guard; filtered conversions | 24 focused UI assertions plus existing suites; exact manufacturer conversion matrix not proven |
| CW Calculate CATALOG | Two NovaCalc power shortcuts intermixed | Both removed from physical menu, retained in app options | Direct catalog key sequence |
| CW Calculate TOOLS | Extra NovaCalc commands alongside Undo | Physical Undo only; extras retained outside keypad menus | Direct key sequence |
| CW Complex TOOLS | Output preference shortcuts in physical menu | Moves shortcuts to app extras; physical menu uses Undo; normal setting available under SETTINGS | Regression exercises both complex result modes via app extras |
| CW Spreadsheet TOOLS | Thirteen choices, three NovaCalc-specific | Ten physical choices; three extras retained separately | Direct menu count/order checks |
| CW System Settings | Extra NovaCalc entry in hardware menu | Restored three choices; extras available outside hardware menu | Direct settings hierarchy check |
| ES SHIFT-MODE | Ninth NovaCalc menu entry | Physical first eight options only; extra preferences stay reachable | Direct ES SETUP key sequence |
| CW CATALOG key drawing | Joined open-tile icon | Geometric cube icon using vector strokes | Source/stub draw path only; pixel parity pending |
| Table TOOLS | Range, Define f/g, Table Type, Edit, Recalculate | Retained (matches documented ordering) | Previously tested key paths |
| Distribution TOOLS | Edit nested menu implemented in earlier versions | Retained | Previously tested PD/CD List key paths |
| CW Statistics TOOLS | Edit/Frequency/Sort nested menus | Retained | Previously tested selected-row and frequency paths |
| Equation/Solver | Some model-specific forms | No broad redesign in this patch | Prior smoke tests, not exhaustive |
| Matrix/Vector/Base-N/Ratio | Core operations with individual mode menus | No changes to their calculation logic | Prior smoke tests, not exhaustive |
| ES icons, SHIFT/ALPHA and all secondary legends | Some hand-drawn or approximate artwork | No universal glyph rewrite claimed | Device-level artwork comparison still needed |

## Actions for physical-device audit

1. Capture reference images of every original CW physical key, including gold legends and the current LCD status line.
2. For all 13 CW apps, record the initial screen, every CATALOG/TOOLS submenu, selected data/form editor, and settings screen. Repeat for all eight ES modes.
3. Compare menu order, submenus, visibility and screen transitions key-by-key. List each mismatch separately; **do not** interpret smoke-test coverage as proof that every submenu matches.
4. Test mathematical output after invalid, high-precision and boundary input. Verify that results remain visible and that FORMAT conversion lists/EXE restoration match original hardware.
5. Build the Android APK with the actual Android SDK and test on Android 8 and one recent Android version. Document any rendering differences and hitbox failures.

Official CW references:
- https://support.casio.com/global/en/calc/manual/fx-570CW_991CW_en/changing_calculation_result_format/using_the_format_menu.html
- https://support.casio.com/global/en/calc/manual/fx-570CW_991CW_en/calculator_apps_and_menus/using_the_catalog_menu.html
- https://support.casio.com/global/en/calc/manual/fx-570CW_991CW_en/calculator_apps_and_menus/using_the_tools_menu.html
- https://support.casio.com/global/en/calc/manual/fx-570CW_991CW_en/using_calculator_apps/using_spreadsheet.html
- https://support.casio.com/global/en/calc/manual/fx-570CW_991CW_en/using_calculator_apps/creating_a_number_table.html
