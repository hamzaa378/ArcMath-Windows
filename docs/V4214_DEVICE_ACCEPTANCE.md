# NovaCalc v4.21.4 — on-device acceptance checklist

**Precondition:** Build the debug APK on Windows with the real Android SDK. Do not mark these items passed based on the JVM Android stubs.

## Enhanced graph

- [ ] Open Enhanced → Graph Workspace → OPTIONS; confirm all 33 entries can be scrolled and tapped, including entries 27–32.
- [ ] Add `y > x^2` and `y <= x+1`. Confirm two differently shaded overlays, a dashed strict boundary and a solid inclusive boundary. Confirm axes and ordinary curves remain visible.
- [ ] Add `y > 1/x`. Confirm no shaded bridge across x=0 and no crash at a pole. Pan and zoom.
- [ ] Add two-branch piecewise `x+2` for x<0, `x^2` for x>=0. Confirm open circle at (0,2), closed circle at (0,0), and no false line connecting them.
- [ ] Add three-branch piecewise with cuts -1 and 2. Confirm all four open/closed markers and no false joins.
- [ ] Save workspace to slot 1, close/reopen, load. Confirm both inequalities, piecewise plots and XY data are retained.
- [ ] Switch to CW, ES, DJ-120D, MJ-12D and back; verify Enhanced-only graph actions do not appear in physical modes.

## Dataset management

- [ ] Import `0,1;1,3;2,5`; verify three points, linear regression slope 2, intercept 1 and R² 1 when enabled.
- [ ] Edit a row, delete a row, sort by x. Confirm every x remains paired with its original y.
- [ ] Copy CSV to clipboard; paste into a spreadsheet app and confirm header `x,y` plus rows.
- [ ] Copy CSV from spreadsheet; paste into Enhanced dataset manager and confirm data matches.
- [ ] Paste malformed CSV; confirm previous dataset remains unchanged and an error appears.
- [ ] Try 65 observations, nonfinite coordinates, a vertical dataset with regression enabled, and a dataset outside the X window. Confirm errors without data loss.

## Physical model regression

- [ ] fx-991ES: physical key legends, SHIFT/ALPHA, TABLE, STAT, equation/inequality, BASE-N, long-result display.
- [ ] fx-991CW: HOME and nested submenus, BASE-N conversion/addition, Distribution, statistics editor, scientific notation.
- [ ] DJ-120D: original model (not Plus) key layout, 000, tall +, DISP, GO TO, 150-step review, memory and GT.
- [ ] MJ-12D: original model (not MJ-120D) key layout, no 000 or GO TO, 150-step review, memory and GT.
- [ ] Test portrait and landscape, touchscreen and physical Android back, background/foreground, reset and power-off/on.

Record phone model, Android version, APK SHA-256, screenshots, actual vs expected, and pass/fail for every item.
