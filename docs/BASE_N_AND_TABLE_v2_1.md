# NovaCalc v2.1 — Base-N and TABLE mode guide

This guide separates the **fx-991ES/ES PLUS-style** interaction and **fx-991CW-style** interaction. It documents the behavior of NovaCalc v2.1, not a claim that the app contains Casio firmware.

## Base-N in the ES profile

1. Press **MODE**, then **4 BASE-N**. The LCD displays **Dec** and **0**.
2. Change radix with **x² = DEC**, **xʸ = HEX**, **log = BIN**, or **ln = OCT**. In this app, the context labels appear in green on the keys.
3. Type a value or arithmetic expression using calculator keys, followed by **=**. For example, in BIN enter `11+1` and press `=` to obtain `0000000000000100`.
4. In HEX, use the original physical letter positions: **(-)=A**, **°′″=B**, **hyp=C**, **sin=D**, **cos=E**, and **tan=F**. Enter `1F+1` and press `=` to obtain `00000020`.
5. Press **SHIFT → 3 (BASE)** for logical operations and tagged base inputs. The v2.1 menu contains `and`, `or`, `xor`, `xnor`, `Not(`, `Neg(`, `d(`, `h(`, `b(`, and `o(`. The tagged-input parentheses in NovaCalc are an implementation difference from the originals.
6. **AC** clears the current entry. **DEL** removes its last character. Press a radix key after a result to display that result in another base.

**ES limits:** binary values are signed 16-bit; other bases use signed 32-bit representation. Binary answers show 16 digits, hexadecimal shows eight, octal shows 11. Hex/octal/binary negative values use two's-complement encoding.

## Base-N in the CW profile

1. Press **HOME**, select **Base-N**, then **EXE**. The app starts in Decimal.
2. In NovaCalc, press **FORMAT** to cycle **Decimal → Hexadecimal → Binary → Octal → Decimal**. This key is repurposed in the Base-N app; normal FORMAT result-conversion menus are not available there.
3. Enter your expression directly on the keypad and press **EXE**.
4. In HEX, use **SHIFT+4/5/6/1/2/3** for **A/B/C/D/E/F**, or **CATALOG → Hex Value**.
5. The Base-N CATALOG has three specific groups: **Hex Value**, **Base Prefix**, **Logic Operation**. It does not display the ordinary scientific CATALOG.
6. The base indicator and result stay on the LCD. Conversion of the current answer occurs when the base changes.

**CW limits:** 32-bit signed numbers for all four bases. Binary answers display 32 digits. The CW base value must be representable in the chosen radix.

## Calculator examples and expected results

| Example | Mode | Expected result |
|---|---|---|
| `11+1` | ES BIN | `0000000000000100` |
| `1F+1` | ES HEX | `00000020` |
| `7+1` | OCT | `00000000010` |
| `d(10)+h(10)+b(10)+o(10)` | DEC | `36` |
| `1010 AND 1100` | ES BIN | `0000000000001000` |
| `Not(1010)` | ES BIN | `1111111111110101` |
| `F/2` | HEX | `00000007` |

Fractions, decimal-point inputs and scientific exponents are not available in Base-N. A Base-N operation that exceeds the signed word width produces **Math ERROR**, rather than silently switching to floating-point arithmetic. The older extension parser remains available internally to avoid breaking previous regression tests, but is not the physical Base-N keypad interface.

## TABLE mode

**ES:** press **MODE → 7 TABLE**; enter `f(x)`, Start, End and Step, each followed by `=`. Only one function column appears.

**CW:** press **HOME → Table → EXE**, enter `f(x)`, optional `g(x)`, Start, End and Step, pressing EXE after each prompt. The results now appear as a navigable LCD grid with `x`, `f(x)`, and optional `g(x)` columns.

Use the four arrow controls to move the selected table cell and scroll between rows. **AC/BACK** exits the table. In CW, **TOOLS** reopens the table definition form; **HOME** returns to the application selector.

The maximum generated table size in this release is 100 rows. This is a NovaCalc application limit; it is **not a claim of original model capacity or all original editing features**.

## References for the physical calculator behaviors

- [Casio fx-991ES PLUS Base-n Calculations](https://support.casio.com/global/en/calc/manual/fx-570ESPLUS_991ESPLUS_en/using_calculation_modes/base-n_calculations.html)
- [Casio fx-991CW Base-n Calculations](https://support.casio.com/global/en/calc/manual/fx-570CW_991CW_en/using_calculator_apps/base-n_calculations.html)
- [Casio fx-991CW Installed Calculator Apps](https://support.casio.com/global/en/calc/manual/fx-570CW_991CW_en/calculator_apps_and_menus/calculator_apps.html)
