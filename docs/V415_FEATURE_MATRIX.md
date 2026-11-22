# NovaCalc 4.15 — feature and parity matrix

The distinction is crucial: **implemented** does not mean **physically parity-verified**.

| Original fx-991CW app | Implemented core | New v4.15 work | Physical parity |
|---|---|---|---|
| Calculate | AST, MathIO/LineIO, scientific functions | Preserved | Not fully checked |
| Statistics | 1/2-variable data and results | Selected-cell CATALOG Store | Partial; deeper menus remain |
| Distribution | 7 distribution types, List and Variable editors | TOOLS Edit; x/P selection; Store selected cell | Partial; rounding/precision remain |
| Spreadsheet | 4-column viewport, formulas and fill/grab | Regression preservation | Partial |
| Table | f(x)/g(x), range, scroll/edit | Regression preservation | Partial |
| Equation | Simultaneous, polynomial, Solver | Regression preservation | Solver edge cases remain |
| Inequality | Inequality roots and signs | Regression preservation | Partial |
| Complex | Complex calculations, forms | Regression preservation | Partial |
| Base-N | BIN/OCT/DEC/HEX and logic | Regression preservation | Partial |
| Matrix | Matrix calculations and MatAns | Regression preservation | Partial |
| Vector | Vector calculations and VctAns | Regression preservation | Partial |
| Ratio | Ratio equations and results | Regression preservation | Partial |
| Math Box | Dice Roll and Coin Toss | Rebuilt original menus and BACK; retained trial data and Rel Fr Store | Original seeded sequences unverified |

| fx-991ES subsystem | Implemented core | Physical parity |
|---|---|---|
| COMP scientific and MathIO/LineIO | Yes | Partial |
| CMPLX | Yes | Partial |
| STAT | Yes | Partial |
| BASE-N | Yes | Partial |
| EQN | Yes | Partial |
| MATRIX | Yes | Partial |
| TABLE | Yes | Partial |
| VECTOR | Yes | Partial |

Shared constraints: **AST-only scalar engine**, no old recursive-descent parser, API 26 minimum, SDK 35 compile/target, Java 17 toolchain. Android 8 device run, installable APK, UI glyph and layout parity **not verified**.
