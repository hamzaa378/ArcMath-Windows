# v1.6 Key and Menu Guide — ES vs CW

This guide describes **implemented NovaCalc controls**, not a claim of exact Casio firmware behavior.

## Select a profile

When the app opens, choose **ES** or **CW** using the on-screen selection. Both fill the available app window. They remain distinct after selection. Use CW SETTINGS > System Settings or the equivalent ES SETUP extension to switch later.

## fx-991CW: CATALOG

1. On the CW HOME screen select **Calculate**, then EXE.
2. Press **CATALOG**.
3. Use ▲/▼ to highlight a category; press **EXE** to enter. In a submenu, press EXE again to select a function, then enter its value(s).
4. Press **BACK** to return to the previous page, or **HOME** to return to the app grid.

Main categories (the names and order follow the official CW English manual):

| Category | Implemented menu content | Current limitation |
| --- | --- | --- |
| Func Analysis | derivative, integral, summation, logarithms, ln | Numerical calculus is entered through LCD forms, not exact MathIO templates |
| Probability | %, factorial, nPr, nCr, random number, random integer | Permutation/combination currently use `npr(n,r)` / `ncr(n,r)` expressions rather than the physical infix template |
| Numeric Calc | Absolute Value, Round Off | Round Off uses a separate display-rounded form, not identical `Rnd(` internal precision semantics |
| Angle/Coord/Sexa | degrees, radians, gradians, rectangular/polar conversion, DMS | Some operations use a guided LCD form instead of an inline template |
| Hyperbolic/Trig | trig, inverse trig, hyperbolic and inverse hyperbolic | Function tokens are line-style rather than editable stacked textbook structures |
| Engineer Symbol | milli, micro, nano, pico, femto, kilo, mega, giga, tera, peta, exa | Numerical multipliers are inserted; original suffix typography is not yet drawn |
| Scientific Const | constant picker | Constants use modern reference values, not always those shipped in older Casio hardware |
| Unit Conversion | conversion picker | Uses a one-field calculator form |
| Other | Ans, π, e, roots, powers, parentheses, comma and negative sign | Some visual templates not yet reproduced |

Example: `CATALOG → Hyperbolic/Trig → sin⁻¹`, then enter `0.5)` and EXE in Degree mode; the expected value is 30.

In the **Complex**, **Matrix**, **Vector** and **Statistics** apps, additional app-specific pages appear. The general CATALOG is hidden in Base-N, as documented for the original CW.

## fx-991CW: FUNCTION

Press **FUNCTION** to see the four primary choices:

- `Define f(x)` — enter and save a defining expression, such as `x^2+1`.
- `Define g(x)` — enter and save a defining expression, such as `f(x)*2-x`.
- `f(x)` — insert `f(` into the calculator expression.
- `g(x)` — insert `g(` into the calculator expression.

Example: Define `f(x)=x^2+1`, then `f(5)` → `26`. Define `g(x)=f(x)*2-x`, then `g(5)` → `47`.

Function definitions survive app restarts via NovaCalc preferences. Circular function references generate an error, rather than causing indefinite recursion. FUNCTION is unavailable in some CW apps; use Calculate when testing.

## CW: FORMAT

After getting a result, press **FORMAT** to access: Standard, Decimal, Prime Factor, Rectangular Coord, Polar Coord, Improper Fraction, Mixed Fraction, ENG Notation and Sexagesimal. This replaces the earlier NovaCalc behavior that treated FORMAT as the ES S⇔D fraction toggle. The actual physical calculator may hide individual options depending on the current result; NovaCalc still shows some options that will return an error if inappropriate.

## CW: Statistics CATALOG

Open **HOME → Statistics → 1-Variable/2-Variable**. Enter observations into the on-LCD table using number keys and EXE. Press CATALOG for `Statistics → Summation`, `Mean/Var/Dev...`, `Min/Max/Quartile`, `Regression` or `Norm Dist`. Entries such as `Σx`, `x̄`, `σx`, `sx`, `n` calculate from the current table and display a result. Values that require two-variable data will be undefined for one-variable data.

## ES: distinct menu system

The ES profile deliberately **does not** receive the CW CATALOG or FUNCTION key. Use physical-style MODE for COMP/CMPLX/STAT/BASE-N/EQN/MATRIX/TABLE/VECTOR, SHIFT/ALPHA alternate legends, and the STO/RCL memory key workflows. ES S⇔D is still distinct from CW FORMAT.

## Unresolved parity

This app is a close approximation for selected math workflows, not a byte-for-byte hardware emulator. In particular, the original MathIO cursor and fraction editor, QR handoff, complete app-specific CATALOG filtering, all physical key locations and legends, exact TOOLS menus, and screen-reader accessibility remain incomplete. Verify with real devices before depending on parity in classroom or examination workflows.

### Source references

- [CW Advanced Calculations](https://support.casio.com/global/en/calc/manual/fx-570CW_991CW_en/advanced_calculations/)
- [CW f(x)/g(x) Function Memory](https://support.casio.com/global/en/calc/manual/fx-570CW_991CW_en/registering_and_using_defining_equations/registering_and_using_defining_equations.html)
- [CW FORMAT Menu](https://support.casio.com/global/en/calc/manual/fx-570CW_991CW_en/changing_calculation_result_format/using_the_format_menu.html)
