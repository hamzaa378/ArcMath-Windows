# NovaCalc Android v1.2 — Dual-profile scientific calculator

**Purpose:** Complete more of the fx-991ES-inspired feature gaps and add an independent fx-991CW-inspired profile, without sacrificing the successfully built v1.1 baseline or Android 10 support.

## What's new

- **Separate display and keypad profiles:** `STYLE → ES` or `STYLE → CW`. The selected profile is remembered. No official Casio images or firmware are bundled.
- **Whole screen fit:** one measured Android View receives the remaining viewport below the five-button footer. Portrait draws the entire calculator; landscape reflows the LCD and keypad into two panels. No scroll-to-reach-key behavior.
- **CW HOME app launcher:** 13 apps: Calculate, Statistics, Distribution, Spreadsheet, Table, Equation, Inequality, Complex, Base-N, Matrix, Vector, Ratio and Math Box. A native three-column app grid allows TalkBack to navigate choices.
- **CW-style keypad** with HOME, SETTINGS, VARIABLE, FUNCTION, CATALOG, TOOLS, FORMAT, EXE. Existing ES SHIFT/ALPHA layout retained when switched back.
- **Distribution:** normal density, interval CDF, inverse normal, binomial PMF/CDF, Poisson PMF/CDF.
- **Polynomial inequalities** of degree 1–4 against zero, in interval notation. Near-repeated and ill-conditioned roots are approximate.
- **Ratio:** solve A:B=X:D and A:B=C:X.
- **Spreadsheet:** edit cells A1–E45, 170 populated-cell cap, cell formula references, SUM, MEAN, MIN, MAX over rectangular ranges, cycle detection, view rows and clear. Relative fill/copy and the complete 2-D grid cursor UI remain incomplete.
- **Math Box:** simulate 1–3 dice/coins for 1–250 trials, report frequency distribution. Numeric number-line/angle helpers are provided; the original graphical diagrams are not yet replicated.
- **Function memory:** define and persist `f(x)`, `g(x)`, evaluate them, insert their expressions and use them as table defaults.
- **Prime factorization:** integers in the range 2 through 10^12.
- **Variable Z** alongside existing named memories.
- **Full expression/result dialog:** tap LCD to see and select long answers.
- **Accessible alternative keypad:** SETUP → Accessible native-keypad mode uses screen-reader-friendly Android Buttons. The Canvas keys themselves still need virtual accessibility nodes.
- **Original 302 checks preserved**. A new CW suite adds 134 checks across distributions, inequalities, ratios, factorization, spreadsheet and responsive viewport geometry, for **436 Java checks** in total.

## Limits that are still open

- Full editable two-dimensional natural MathIO (stacked fractions, template navigation, integrals) is **not** implemented.
- Pixel-for-pixel physical key parity and every proprietary SHIFT sequence are **not** promised.
- Full physical LCD cell-grid navigation, system clipboard cut/paste and spreadsheet persistence after restart are **not** implemented; basic relative copy and rectangular fill are implemented.
- CW QR-to-external-online-graph is **not** implemented.
- Math Box number line and unit circle are **numeric helpers**, not interactive diagrams.
- Individual Canvas-key TalkBack nodes are missing, although a native-button alternative is available.
- `minSdk 29` configures Android 10 minimum, but this version has not been run here on Android 10 or every device size.

## Build verification

- Original 212 engine checks: **PASS**.
- v1.1 additional 90 checks: **PASS**.
- v1.2 CW and layout 134 checks: **PASS**.
- Java main/UI source compilation against API-signature stubs: **PASS**. This validates syntax and the stubbed API signatures, **not** a complete Android build.
- Full Gradle `assembleDebug` and APK installation for v1.2: **NOT VERIFIED here**. User confirmed v1.1 builds successfully on their Windows computer.

## Authoritative reference

- [Casio fx-991CW official reference](https://support.casio.com/global/en/calc/manual/fx-570CW_991CW_en/)
- [Casio fx-991CW app and functions](https://edu.casio.com/intl/calculators/scientific/fx991cw/)

NovaCalc is an independent software application; it is not affiliated with or endorsed by Casio.
