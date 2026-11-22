# NovaCalc v2.4 — Quick Guide to New Calculator Behaviors

## CW Spreadsheet: entering data

1. Choose **fx-991CW** at the calculator chooser. Press **HOME** and select **Spreadsheet** with the arrows and EXE.
2. Select **A1** with the arrow controls and press **1**, then **2**. The value `12` is assembled in the LCD entry editor. Press **EXE** to commit.
3. Move to **B1** and type `=A1*2`, then **EXE**. The evaluated value is `24`.
4. Press **TOOLS → Show Cell → Formula** to see formula text in the selected-cell line, or **Value** for the calculated value.

## CW Spreadsheet: Auto Calc and Recalculate

1. Put `10` in A1 and `=A1*2` in B1. B1 displays `20`.
2. Choose **TOOLS → Auto Calc → Off**.
3. Change A1 to `30`. B1 will still *display* the cached `20` until recalculation.
4. Choose **TOOLS → Recalculate**. B1 now displays `60`.
5. Set Auto Calc back **On** to refresh formula values automatically after changes.

## CW Spreadsheet: Copy & Paste / Cut & Paste

1. Select a populated source (such as **B1**) and choose **TOOLS → Copy & Paste**.
2. Move to **B2** using arrows, press **EXE**. Relative references shift, while `$`-fixed row and column references remain fixed.
3. You can move to B3 and press **EXE** again; **BACK** or **AC** exits copy mode.
4. **TOOLS → Cut & Paste** works similarly, but clears the original source on paste and exits cut mode.

The original CW uses A1–E45, a limit of 170 populated cells *and* a separate 1,700-byte input memory limit; one can be reached before the other. The later CW+ uses a larger memory limit and must not be confused with this original profile.

## CW TABLE data retention

Selecting **TOOLS → Table Type** to change f(x)/g(x), f(x), or g(x) clears the current generated rows. Use **TOOLS → Table Range** to generate a fresh table. Leaving the Table app and opening another app discards its prior table range and data, but keeps the Table Type choice.

## MathIO input

Use the power key after the base, and enter the exponent in the superscript slot. For `1+2³`, start with `1+2`, press `xʸ`, then `3`, then the right arrow to leave the exponent. The exponent now appears above **2 only**. √ and power templates can be entered and exited more directly using left/right arrows. Fractions, mixed fractions and root templates retain the existing numerator/denominator and slot behavior.

**Known limitation:** nested MathIO is still a hybrid string-backed editor, not the same editing engine as Casio's firmware. Complex cursor sequences, exact symbolic simplification and some menu paths can differ.
