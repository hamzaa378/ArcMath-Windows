# NovaCalc v4.18.1 on-device acceptance checklist (not yet executed)

For each item, record Phone/Android version, NovaCalc profile, expected physical view, observed app view, and a photo/screenshot if different.

| ID | Procedure | Expected |
|---|---|---|
| CW-V01 | Open Calculate (MathIO) | MathIO indicator, D, i visible in status row; no generic CW-mode breadcrumb |
| CW-V02 | SHIFT then release | S appears until the shifted action, then clears |
| CW-V03 | SETTINGS > Angle Unit: Rad and Grad | Status angle changes to R then G |
| CW-V04 | SETTINGS > Number Format > Fix 3 and Sci 4 | Status shows FIX then SCI; 10 is not a FIX choice |
| CW-V05 | SETTINGS > Engineer Symbol On | E appears; Off removes it |
| CW-V06 | SETTINGS > Complex Result > r∠θ | i switches to ∠; rectangular setting restores i |
| CW-V07 | SETTINGS > Input/Output > LineI | Structured MathIO symbol disappears; MathI restores it |
| CW-V08 | Compare physical top buttons | CATALOG twin tiles, outlined SHIFT arrow, literal FORMAT text |
| CW-V09 | Compare fraction and power keys | Fraction, mixed SHIFT, radical, x², general power slots fit inside caps |
| CW-V10 | HOME > Equation / Spreadsheet / Table / Calculate | Icons, captions, selected-state highlight, key navigation do not collide |
| CW-V11 | Enter very long fraction/power expression | No symbol overlaps LCD bezel; cursor remains accessible |
| CW-V12 | Distribution small probabilities | Non-zero significant digits and exponent shown; full value paged |
| CW-V13 | Enter Binomial p outside 0–1, inverse Normal area >1 | Appropriate error with retained inputs |
| CW-V14 | Spreadsheet illegal address / too-long cell | Controlled error; earlier cell value unaffected |
| CW-V15 | Matrix singular inverse / Solver x²+1=0 | Error/failure behavior without fabricated finite answer |
| ES-V01 | Profile ES > SHIFT × and SHIFT ÷ | nPr/nCr are entered infix, not as a two-input form |
| ES-V02 | Statistics 1-Var data: press AC | STAT calculation entry follows ES physical behavior |
| BOTH-V01 | Repeat at 320 px and 420+ px screen width | Labels, keys and status remain readable, including landscape |

**Note:** These steps are acceptance criteria, not recorded passes. Device rendering, fonts and full parity remain pending.
