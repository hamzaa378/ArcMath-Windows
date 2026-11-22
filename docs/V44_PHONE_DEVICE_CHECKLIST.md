# NovaCalc v4.4 — device comparison (NOT YET EXECUTED)

For source-level tests, use `bash scripts/test_engine.sh`, `bash scripts/test_ui_paths.sh`, and `python scripts/check_keypad_geometry.py`. Neither Java stubs nor geometry proofs establish real phone UI behavior.

## Test devices

Record resolution, Android version, display scaling, orientation, app style and screenshot at each step. Suggested device classes: 6.1–6.3-inch, 6.4–6.5-inch, 6.6–6.7-inch portrait phones, plus one landscape test. Test with LCD font Normal/Larger/Largest, yellow legend Compact/Readable/Large.

## ES model

1. Check physical key positions, blue keycap silhouettes, gold secondary legends, red ALPHA labels A–F/X/Y/M, S⇔D, fraction key and natural root/log-base keys.
2. Compare MODE/SHIFT+MODE/SHIFT+CALC flow against the **original ES** manual, not newer ES PLUS variants. Check history, operator input and cursor movement.
3. Enter `1E−3`, `6÷2(1+2)`, nested fractions and roots and photograph both input and result pages.
4. Verify that SHIFT labels do not overlap printed primary key symbols at the smallest target handset size.

## CW model

1. HOME must show all 13 apps in the original order; compare icon shapes, size and readability to an actual original CW.
2. SETTINGS > Calc Settings and System Settings should remain distinct; NovaCalc-only display controls must stay labelled as extras.
3. Ratio: HOME > Ratio > A:B=X:D, enter 3,8,12, verify X=9/2 as natural stacked fraction. Tapping colons, `=`, and `X` must not change the active editable value.
4. Equation > Simul Equation > 2 Unknowns, enter rows (1,1,5) and (1,-1,1), verify individual x and y pages and BACK/AC behavior. Repeat 3/4 unknown cases.
5. Equation > Polynomial and Inequality: verify the `=0`, `>0`, `<0`, `≥0`, `≤0` symbols share a baseline with the coefficients and aren't touch-editable.
6. Matrix and Vector: verify bracketed numeric entry, variable menu, editor dimension choices, register persistence and result pagination. Cross-check against CW manual.
7. Distribution, Base-N, TABLE, Statistics, Spreadsheet, Math Box: compare all menus, transitions, glyphs, list length and error screens with an original CW; mark every untested sequence **pending**.
8. Test Font Normal/Larger/Largest and yellow legend size presets; photograph screens without camera or OS zoom. Inspect the full key face for clipping.

## Acceptance evidence

Record original ES/CW photograph, NovaCalc screenshot, complete key sequence and observed differences. A failed or unexecuted physical-device case cannot be marked passed solely from JVM tests. QR and accessibility remain out of scope.
