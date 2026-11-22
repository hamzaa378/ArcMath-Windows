# v4.3 physical device acceptance checklist — NOT RUN

This file is a **manual test plan**, not evidence of successful physical-device verification. Compare the original fx-991CW / original fx-991ES (not ES PLUS/CW+ variants) against a built NovaCalc APK on at least Android 10 and a current Android version. Record screenshots, key sequence, expected screen and observed differences for each failure.

## CW key paths

1. HOME → Ratio → A:B=X:D. Confirm A/B/D fields are embedded in the equation display; enter A=3, B=8, D=12. EXE → exact 9/2 if MathO. Check result BACK and AC, and editor AC resetting coefficients to 1.
2. HOME → Ratio → A:B=C:X, 3, 8, 12 → X=32. Confirm zero coefficient produces Math ERROR and returns to editable values.
3. HOME → Equation → Simul Equation → 2 Unknowns. Enter (2,3,1) and (1,-1,0). Verify displayed rows, typed negative term, EXE result x=1/5 then y=1/5, BACK, and editor AC reset.
4. Repeat Simul Equation for 3 and 4 unknowns; check horizontal fit, text sizes, cursor and touch target alignment, as well as singular/inconsistent systems.
5. HOME → Equation → Polynomial → degree 2,3,4. Compare expression-style coefficient screen, roots and vertex results, result navigation, AC/BACK.
6. HOME → Equation → Solver. Compare equation entry → target variable → initial estimate → Execute → solution + residual → BACK.
7. HOME → Inequality → degree 2,3,4 → each of >,<,≥,≤. Confirm sign is visible beside the mathematical expression; test no-solution/all-real cases, BACK and AC.
8. HOME → Matrix → VARIABLE → MatA → size selection → 2×2 and 4×4. Compare the bracketed editor, highlight and touch coordinates, element edits, result MatAns, HOME retention.
9. HOME → Vector → VARIABLE → VctA → 2D / 3D. Compare bracketed component editor, arrow movement, VctAns, HOME retention.
10. HOME → Distribution → Binomial PD → List → x rows → parameter screen → results; repeat Variable, Normal PD, Normal CD and Poisson CD. Verify error rows and parameter retention.
11. HOME → Base-N, press FORMAT repeatedly: Dec → Hex → Bin → Oct → Dec. Test signed negative boundary conversions, A–F entry and logic operations.
12. HOME → Statistics → 1-/2-variable, with/without frequency; compare editable grid and result menus.
13. HOME → Table → f(x) then f/g, edit range, scroll, re-enter and retain documented settings. Keep NovaCalc 100+/row extensions clearly labelled.
14. HOME → Spreadsheet → A1=2, A2=A1*3; test Auto Calc Off, manual recalc, cut/copy/paste and relative references.
15. HOME → Complex → rectangular/polar formatting; compare result keys and history retention.
16. HOME → Math Box → dice, coins, circle and number line; compare outputs and controls. QR intentionally excluded.
17. HOME → SETTINGS / CATALOG / FUNCTION / FORMAT / TOOLS in each context. Check labels, return stack, disabled options and SHIFT legends.

## MathIO key paths (both models, with model-specific keys)

- Enter `sin(30` without `)` and evaluate. Confirm 0.5 in DEG; return to expression and ensure no literal `)` was introduced into stored input.
- Enter `(1+2`, `2(3+4`, `pow(2,3` using available key routes; compare AST result against physical calculator where applicable.
- Edit a numerator, denominator, log base, root index, integral limit and summation bound. Check DEL at slot boundary and Undo/Redo where supported.
- Enter long expressions, scroll, correct errors using documented navigation; compare cursor placement, result formatting and original limits.

## Build requirements

Run `powershell.exe -ExecutionPolicy Bypass -File .\scripts\build_windows.ps1` from the extracted source with supported JDK 17–22 and Android SDK. Only a successful `assembleDebug` and installation validate the Android APK. A Java stub compilation is **not** the same as an APK build.
