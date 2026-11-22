# NovaCalc v4.19.3 — Changes and acceptance plan

## Scope
This update starts from the supplied v4.19.2 source. Android Enhanced G1,
Base-N crash protection, touch-dispatch fix, and all original ES/CW modes are
retained. The only physical-mode changes are graphical result formatting,
Statistics/Regression list presentation and FUNCTION/CATALOG key artwork.

## Verified source-level changes
1. `CasioDisplayNotation` generates 10-significant-digit mantissa/exponent
   pairs using BigDecimal for *display only*. MainActivity calculation outputs,
   Ans, history and stored variables are not modified.
2. CW/ES/Enhanced numeric results render mantissa `×10` and smaller raised
   signed exponent, including 1E-16. Long numeric strings no longer induce
   a tiny answer font. The full underlying result is retained.
3. CW statistics results no longer have the floating, changing bottom detail
   line. All rows scroll in their documented order; 1/2 variable lists have
   no redundant full-screen title. Regression lists show the selected y=
   model as their heading and keep the original coefficient order.
4. The authentic `Reg Results` choice remains on the 2-variable Statistics
   menu. Replacing the menu item would be contrary to the Casio manual.
5. Exponential regression names use `y=a·e^(bx)` rather than `exp(bx)`.
6. Distribution selected-value bottom strip omits the artificial `P=` prefix;
   the real P-column heading and binomial parameter p remain unchanged.
7. CATALOG button artwork is now an open-book glyph. FUNCTION is a larger
   slanted serif f(x) glyph. Key targets and dispatch are unchanged.
8. Bumped Android versionCode and versionName to v4.19.3.

## Acceptance cases to replay on physical Android phones

| Area | Steps | Expected |
|---|---|---|
| Small science | Calculate `1 ÷ 10^16` | `1 × 10` with raised `−16`, not `1E-16` |
| Positive science | Calculate `1 × 10^16` | `1 × 10` raised `16` |
| Negative | Calculate `−3 × 10^−16` | Negative mantissa, raised `−16` |
| Norm 1/2 | Calculate `1 ÷ 200` in Norm1 and Norm2 | Physical mode thresholds; no raw `E` glyph |
| SCI setting | Evaluate `1 ÷ 6` at SCI 3 | Ten power display, no machine notation |
| Long answer | Evaluate a large numeric value | Readable initial mantissa and power, no shrunken digits |
| Ordinary result | Calculate `1 ÷ 4` | Normal decimal or exact form as selected |
| Statistics 1 var | Enter 1,2,3,4,5; choose 1-Var Results | No bottom duplicate mean; rows scroll only |
| Statistics 2 var | Enter paired data; choose 2-Var Results | No dynamically changing footer |
| Regression linear | Choose Reg Results then y=a+bx | Reg Results remains a menu choice; y=a+bx heads coefficients |
| Regression exponential | Choose Reg Results then y=a·e^(bx) | Actual selected equation, not exp(bx) / REG RESULTS |
| Regression quadratic | Choose y=a+bx+cx² | Correct heading and a,b,c rows |
| Distribution | Open distribution list, select P probability column | P column remains, selected detail has no added P= |
| CATALOG/FUNCTION | Check in portrait/landscape on both phones | Open-book symbol and large slanted f(x), no overlap |
| Modes | Switch ES, CW, Enhanced; Base-N | Existing navigation and no regression/crash |
| Android runtime | Build/launch on both phones and watch Logcat | No native renderer exception, correct touch regions |

## Reference interpretation
Original fx-991CW manual (Statistical Calculations) documents `Reg Results`
as the *menu option*. Its result screen uses the selected equation `y=a+bx`
above the coefficient list. The user-reported discrepancy concerns the result
screen's artificial `REG RESULTS` banner, not the legitimate menu option.
Original Casio product photographs show the CATALOG key's open-book symbol
and a slanted f(x) FUNCTION legend.

## Release gate
Java regression tests and stub compilation can validate source/dispatch only.
Native Windows Android SDK Gradle build, two-phone execution, actual font
measurements and real calculator side-by-side screenshots have not yet been
performed in this environment. Do not label the ZIP device-verified.
