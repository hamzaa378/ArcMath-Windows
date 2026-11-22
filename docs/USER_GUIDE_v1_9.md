# NovaCalc v1.9 — On-device ES and CW input guide

NovaCalc is an independently implemented Android calculator inspired by the fx-991ES and fx-991CW, not Casio firmware. It stays full screen, has no footer, works offline, and requires Android 10 or later.

## Choose the calculator

On launch, select ES or CW. ES uses MODE to choose calculation modes; CW opens HOME and uses EXE for selection. Use the calculator's own keys for all functions. The interface scales to the available viewport.

## Powers and squared numbers

In a calculation screen, type `2`, tap the power (`xʸ`) key, type `3`, then press `=` (ES) or `EXE` (CW). The exponent is rendered as a small superscript rather than plain `^3`. Expected answer: `8`.

- For `2^(3+1)`, use power, enter `3+1` in the exponent, press RIGHT to exit, then EXE. Result: `16`.
- `x²` inserts a completed square exponent. For `(-2)^3` enclose the negative base in parentheses before raising to a power.
- If the power key is pressed before a base, the editor provides separate empty base and exponent slots. RIGHT moves from the base to the exponent.
- Long expressions and deeply nested MathIO are still not fully rendered as a two-dimensional expression tree. Calculation is based on a checked algebraic parser.

## Improper fraction input

Select a Math input mode in calculator settings. On ES or CW, tap the `a b/c` fraction key. Type numerator, press RIGHT, type denominator and press RIGHT to leave the template. Example: `13/4` gives `13/4` in the default improper-fraction result mode, represented by a stacked fraction on the LCD. In a linear input mode, the same key inserts a slash.

A number entered immediately before the fraction key becomes the numerator (for example, `3` then fraction key then `4`). UP and DOWN switch numerator and denominator in the editable fraction template.

## Mixed fraction input

In Math input mode tap **SHIFT → a b/c** (ES or CW). The display shows separate slots for whole part, numerator, and denominator. Type `2`, RIGHT, `1`, RIGHT, `3`, RIGHT, then EXE. Result corresponds to `2 1/3` (= 7/3). For a negative mixed number, enter a negative whole part such as `-2` in the first slot.

The internal expression form is `mixed(2,1,3)`, but the on-screen Math input shows the whole part alongside a vertically stacked fraction. Denominator must be positive; numerator must be less than the denominator.

## Convert displayed results

- **ES:** S⇔D switches the current real-valued result between decimal and fractional format. SHIFT → S⇔D switches improper/mixed result presentation. SETUP → More / Extensions → Fraction Result saves a preferred result type.
- **CW:** After calculating, tap FORMAT → Improper Fraction or Mixed Fraction. Alternatively, SETTINGS → Calc Settings → Fraction Result changes the default.

Examples: `13/4` becomes `3 1/4` in mixed form; `-0.5` becomes `−1/2` if you request a fraction. The mathematical engine uses bounded rational recognition; it will keep an irrational such as √2 as a decimal instead of falsely claiming an exact fraction. When the formatted fraction exceeds the Casio-like 10-character display budget, decimal fallback is used.

## Statistics — CW corrected EXE workflow

1. HOME → Statistics → 1-Variable (or 2-Variable).
2. Enter each x/y/frequency value in the LCD table, pressing EXE to store and advance after entering a value.
3. With no cell currently being typed, press **EXE again** to open the Statistics calculation menu.
4. Select **1-Var Results**, **2-Var Results**, **Reg Results**, or **Statistics Calc** as appropriate. Use UP/DOWN to scroll through mean, sums, variance, SD, sample size and (for 1-Var) Min, Q1, Med, Q3, Max.
5. TOOLS is reserved for data editing, sorting, frequency and settings. It is not required to reach the calculation menu.

ES retains its own SHIFT → 1 statistical command menu, reflecting the older model.

## Result format without spurious zeroes

NORM 1/2 suppress trailing zeroes: `-0.5`, not `-0.5000000`. FIX is different by design: FIX 4 produces `-0.5000`. SCI uses explicitly selected significant digits. The app's last calculation retains its numeric value when only the display format changes.

## Important limitations

Although common fractions, powers, roots and multiple statistics workflows have improved, nested mathematical expressions, cursor positioning within arbitrary nested templates, exact irrational expressions, all firmware error messages, the complete CW spreadsheet, original QR handoff and some advanced menu commands are not yet fully reproduced. See `REAL_CALCULATOR_GAPS_v1_9.md` for a feature-by-feature explanation.
