# v3.2 Android device acceptance checklist

After building with the real Android SDK and installing, compare **original fx-991ES (not ES PLUS)** and **original fx-991CW (not CW+)** separately. Photograph the physical device and capture the corresponding Android screen at matching scale.

1. **CW HOME:** Verify 13 icons in the correct order over three pages (six, six, one), visible selection inversion, left/right/up/down, EXE, tap, BACK and app changes. Icons must be legible without missing-glyph boxes.
2. **Physical keys:** Check dedicated original CW SETTING icon at the top left, HOME/BACK around the central navigation pad; SHIFT, VARIABLE, FUNCTION, CATALOG, TOOLS; all touch areas. Check fraction/numerator-denominator, shifted mixed number, root, xʸ, x² and log-base keys on both profiles.
3. **Legends:** Verify yellow printed legends are visible without touching adjacent caps on 360×640, 390×844, 412×915, tablets and landscape. Change sizes Compact/Readable/Large, restart and confirm persistence.
4. **LCD fonts:** At 100%, 108%, 116%, open long SETTINGS menus, CATALOG, TABLE, coefficient editor, three-line fraction, nested power; confirm caret, selected menu row and tap target are aligned. Return to parent submenu using LEFT/BACK; selection should remain highlighted. Confirm no clipped rows.
5. **CW fraction:** In MathI/MathO use fraction key then numerator 1, RIGHT, denominator 2, EXE. SHIFT + fraction should open the mixed-fraction template. Compare input cursor movement with original CW.
6. **ES fraction:** MODE 1 COMP, enter 1/2 using the pictogram and verify S⇔D. Exercise SHIFT and ALPHA legends against the **original ES**. Keep original 30 row TABLE limit; evaluate `x²+1` from x=0 to 3, step 1.
7. **CW TABLE:** HOME → Table; TOOLS → Table Type / Table Range; check single-function max 45 and dual max 30 in Physical mode. NovaCalc Extended 100/250/500 must be clearly marked an extension and must never be confused with hardware.
8. **Other routes:** CW SETTINGS → Calc Settings / System Settings / Reset; restore defaults; test CATALOG in permitted apps, FUNCTION f/g, FORMAT and TOOLS in Calculate/Statistics/Table/Matrix/Vector/Spreadsheet/Distribution.
9. **Android:** Check safe insets, gesture bars, taps, portrait/landscape, app restart and accessibility. Run `adb logcat` after each workflow.

Never claim exact firmware-level UI fidelity based solely on Java source tests. QR handoff intentionally omitted.
