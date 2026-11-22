# NovaCalc v2.3 — TABLE, powers and launcher icon

## Power entry on either calculator

The existing `xʸ` key is highlighted. To reach power without stretching to the upper scientific row, press **SHIFT then ×**, or **press and hold × for at least 480 ms**. A quick tap of × retains multiplication. Enter `2`, the power shortcut, `3`, then EXE (CW) or = (ES), for `8`. In natural-input mode, a superscript template opens; use arrows for cursor movement. Long-press and SHIFT + × are NovaCalc convenience shortcuts, not native physical-key pathways.

## ES TABLE: read-only table

1. Enter MODE → 7 (TABLE).
2. Enter f(x) using ALPHA X, then =. Example: `x^2+1`.
3. Enter Start?, End?, and Step? with = after each.
4. Scroll the generated x/f(x) values with the arrows. **AC** returns to the f(x) input. As on the original ES, the generated table is for viewing, not cell editing. Maximum 30 rows.

## CW TABLE: editable x column

1. Press HOME → Table → EXE. The x/f(x)/g(x) grid appears.
2. Press TOOLS → Define f(x)/g(x) to edit the formulas through the LCD keypad. In the function editor, EXE advances/saves.
3. Press TOOLS → Table Type → f(x)/g(x), f(x), or g(x). The max row count is 30 for two functions and 45 for a single function.
4. Press TOOLS → Table Range to set Start, End and Step. The table regenerates.
5. Navigate using arrows or tap an LCD cell. On an x cell, press EXE to edit it; f(x) and g(x) are calculated. You can also press a digit while on x to begin a new value, then press EXE to save. On x cells below the first row, +/− copies the preceding x value plus/minus Step.
6. Press TOOLS → Edit to insert/delete rows or delete all values. DEL directly deletes the selected row. TOOLS → Recalculate updates calculated values using the current formulas.

**Reminder:** The exact CW firmware's cell handling, font metrics and data retention on settings transitions are not yet fully replicated. See remaining-gaps report.

## Application icon

v2.3 provides a NovaCalc launcher icon in adaptive, round and bitmap variants. The icon is packaged by Android Gradle when you build the APK. After `adb install -r`, refresh or restart the launcher if an older cached icon still appears.

## How to check the build

In PowerShell in the extracted source folder:

```powershell
powershell.exe -ExecutionPolicy Bypass -File .\scripts\build_windows.ps1
```

Only consider Android compilation passed if `assembleDebug` exits successfully. The separate JVM and stub-compilation checks do not replace it.
