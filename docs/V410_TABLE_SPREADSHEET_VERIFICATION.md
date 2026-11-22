# v4.10 Table and Spreadsheet parity — source verification

## Reported issues and changes

| Area | Before | v4.10 behavior |
|---|---|---|
| CW Table initial state | Single editable row, misleading `1/1` | Four blank x rows at launch and after Delete All/AC |
| CW Table growth | Last x row not expanded | An additional blank row is appended when last x row is populated, up to the physical row limit (or explicit NovaCalc extension) |
| CW Table grid | Missing/fragmented boundaries | Solid continuous vertical/horizontal lines, including left edge |
| CW Table TOOLS | Define before Range | Table Range first; Define f/g, Table Type, Edit, Recalculate after |
| CW Table Range | Separate generic fields and Execute menu | One LCD with Start / End / Step / Execute |
| CW Table CATALOG | Unrelated Define f/g submenu | Contextual A= / Store / register |
| CW Spreadsheet grid | All five columns compressed together | Four columns A–D; scroll B–E when E becomes visible |
| CW Spreadsheet left scrolling | Window abruptly snaps to A–D on E→D | Holds B–E until cursor moves left to A |
| CW Spreadsheet cell editor | Remains at current row after EXE | Advances selected cell to next row |
| CW Spreadsheet selected value | Left-aligned cramped status text | Right-aligned LCD value line, separate from short cell value |
| CW Spreadsheet TOOLS | Edit/Copy before Fill | Fill Formula, Fill Value, Edit Cell, Available Memory first |
| CW Spreadsheet Fill | Sequential generic dialog with sample values | One LCD with Form/Value, Range and Confirm, starting with empty expression |
| Test packaging | Windows runner and static contracts stale | v4.10 tests wired into Linux/Windows runners and source contracts updated |

## Source verification completed on 2026-11-06

- `scripts/check_android_sources_with_stubs.sh`: PASS. This checks Java source against minimal Android API signatures only.
- `scripts/test_engine.sh`: PASS, including the earlier AST, DMS, Distribution, Table, Spreadsheet, numerical and symbolic regression families.
- `scripts/test_ui_paths.sh`: PASS, including 60 **new** `V410TableSpreadsheetUiTest` assertions on production-key paths and app state.
- `scripts/check_keypad_geometry.py`: PASS for ES/CW portrait/landscape layouts.
- `scripts/check_no_legacy_parser.py`: PASS; no scalar parser fallback detected.
- `scripts/check_ui_flow.py`, `check_v30_integration.py`, `check_v31_display.py`, `check_v32_ui_contract.py`, and `check_v33_catalog_table.py`: PASS (source contract checks only).

## Notes on verification scope

- No Android SDK/Gradle compilation, APK installation, emulator, or real-device display screenshots were available in this runtime. **Do not call this an Android-build-verified APK**.
- Java stub compilation cannot detect all Android runtime/layout issues. Exact Casio LCD font weight, cursor movement and contrast still need side-by-side physical comparison.
- Base-N, Distribution List/Variable, CW Solver, ES Statistics and key-legend changes inherited from earlier work were retained; this release did not claim newly exhaustive testing of every manufacturer workflow.
- Test fixtures use reflection to interrogate real Java `MainActivity` and `CalculatorSkin` state with an Android signature stub, not screenshots of Android Canvas.

## User device acceptance checklist

1. HOME > Table: confirm four blank rows, continuous horizontal/vertical borders, TOOLS > Table Range on one screen.
2. Enter x in fourth row, EXE: check fifth blank row appears and f(x)/g(x) are evaluated.
3. CATALOG on selected x value: `A=` > `Store` > `A`, verify saved value; BACK should return to original table.
4. HOME > Spreadsheet: confirm A–D/1–4 are visible, selected cell is A1.
5. Enter 35, EXE: verify A2 is selected; continue through A4 then verify A5 becomes visible.
6. Right to E1: B–E visible; left to D1 retains B–E; left to A1 restores A–D.
7. TOOLS: Fill Formula / Fill Value / Edit Cell / Available Memory appear first. Fill Value should show Value / Range / Confirm together.
8. Fill Value with `A1*2`, range `C1:C3` after A1:A3 have valid values; verify C1:C3 and selected-cell bottom line.
9. Check both fx-991ES and CW key labels in portrait and landscape against their actual calculators.

References:
- https://support.casio.com/en/manual/004/fx-570CW_991CW_EN.pdf — Table and Spreadsheet sections, original fx-991CW.
- https://www.casioeducation.com/_files/ugd/3cfc42_499df57811444a899c375a8f74d0492c.pdf — illustrated fx-991CW spreadsheet, including four-column viewport and TOOLS screen.
