# v4.11 verification — 6 November 2026

## Work completed

1. Replaced the Spreadsheet Catalog Grab pseudo-dialog with an actual
   cursor-address picker using the existing real LCD grid. A suspended editor
   resumes at its original caret; its selected cell is restored when Grab
   confirms or cancels.
2. Added the documented context-sensitive cell Store path to Spreadsheet CATALOG,
   keeping formula functions in the formula editor's CATALOG.
3. Wired DEL to clear the selected spreadsheet cell directly.
4. Corrected CW HOME retention: f/g definitions survive HOME and switching
   apps, Table x rows survive HOME > Table, and switching to another app
   discards the Table rows. Table AC continues to reset f/g.
5. Fixed power-off behavior: SHIFT+AC from Spreadsheet and automatic
   power-off discard sheet data, ON refreshes the cleared display, and
   the keyboard cannot edit any app while powered off.
6. Added contextual errors for Table Range and Spreadsheet Fill.

## Verification commands

- `bash scripts/test_ui_paths.sh` (including `V411SpreadsheetGrabRetentionUiTest`): PASS.
- `bash scripts/test_engine.sh`: PASS on final source package.
- v4.11 new UI checks: 54 assertions passed (live Grab, Back cancel, formula
  result, contextual Store, DEL, HOME/Table retention, power-down/ON,
  and contextual errors).
- `bash scripts/check_android_sources_with_stubs.sh`: source compilation only.
- `python3 scripts/check_keypad_geometry.py`: geometry source checks.
- `python3 scripts/check_no_legacy_parser.py`: AST-only source contract.

## Known limitations and next priorities

- Java compilation against signature stubs does NOT verify native Android
  resources, actual Canvas rendering, lifecycle, Gradle packaging, touch
  scaling, or Android 8 runtime compatibility. A real Android SDK/API-26
  emulator and physical fx-991ES/fx-991CW are needed for that.
- Not every Calc, STAT, Distribution, Equation, Matrix, Vector, and Base-N
  workflow has been compared screen-by-screen to the physical firmware.
- The original fx-991CW function storage may have additional reset conditions;
  the verified changes focus on HOME / Table AC / Spreadsheet.
- Perform a visual comparison of the CW Spreadsheet cell highlight, "Set:[OK]"
  footer, parameter form font sizing, and off/on key timing on Android devices.

Documentation source: official original fx-570CW/fx-991CW user's guide,
Spreadsheet and Table chapters:
https://support.casio.com/en/manual/004/fx-570CW_991CW_EN.pdf
