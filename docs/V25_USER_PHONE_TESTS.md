# NovaCalc v2.5 — Phone acceptance tests

Build and install the v2.5 APK on Android 10+ before calling this release device-verified. Keep the earlier working APK as a rollback copy.

1. Choose **fx-991CW** on launch. Open `HOME > Equation > Polynomial > ax²+bx+c`. Enter `1`, `2`, `-2` as coefficients; solve. Keep pressing EXE beyond the two roots. Verify screens labelled **Min of y** show x = `-1` followed by y = `-3`. Press EXE again and confirm the coefficient editor returns.
2. Switch to ES style. In EQN quadratic enter `-2, 4, 30`. After roots, check **X-Value Maximum = 1**, then **Y-Value Maximum = 32**.
3. CW cubic `1,0,-3,0`: after roots verify local max `(-1,2)` then local min `(1,-2)`. CW cubic `1,0,3,1`: verify `No Local Max/Min` after roots. CW quartic must have no added max/min pages.
4. CW Statistics > 2-Variable: enter `(x,y)=(1,-7),(2,8)`; EXE > 2-Var Results; scroll down to **min(y) = -7**. This is separate from polynomial turning-point values.
5. In Calculate, press `xʸ` with no base. Verify both base and exponent boxes appear. Enter `2`, move to the exponent, enter `3`, and calculate `8`. Try `intg(x²,0,3)` and check the numerical result `9`.
6. CW Spreadsheet: enter `=A1+7` in B2, copy B2 to A2. Confirm its formula contains `?` for the invalid column and the selected cell shows `ERROR`. Confirm valid absolute references such as `$A$1` continue to work.
7. On a narrow phone and in landscape, check that LCD text, stats rows, menu labels and the four arrow controls are readable and not clipped. Test scrolling long expressions and returning to previous menus.

**Stop-ship conditions:** app crash, wrong quadratic vertex sign or values, clipped controls on target devices, unusable cursor navigation, broken existing modes, or incorrect spreadsheet content after paste.
