# v3.6 MathIO acceptance checklist — **PENDING physical-device verification**

Do not tick PASS until each test has been performed on the **original fx-991ES or original fx-991CW** and a newly compiled NovaCalc v3.6 APK. Compare the exact button path, cursor position, expression drawing, output, and error/return state; take original-device and Android screenshots for every row. Physical models differ; record ES and CW separately. QR is excluded.

| Test | Target | Key sequence / entry | Required comparison | Physical status |
| --- | --- | --- | --- | --- |
| Simple fraction | ES and CW | fraction, 1, RIGHT, 2, evaluate | numerator/denominator positions and 1/2 | NOT TESTED |
| Nested fractions | ES and CW | square root → fraction → 1 → RIGHT → 2 | radicand and two stacked fields, caret | NOT TESTED |
| Fraction deletion | ES and CW | edit denominator, DEL, DEL, RIGHT | punctuation remains intact; compare movement | NOT TESTED |
| Base logarithm | ES | log-base key → 2 → RIGHT → 8 → = | lowered base and result 3 | NOT TESTED |
| Indexed root | ES | SHIFT → xʸ → 3 → RIGHT → 8 → = | index position and result 2 | NOT TESTED |
| Indexed root | CW | SHIFT → √ → 3 → RIGHT → 8 → EXE | index position and result 2 | NOT TESTED |
| Mixed fraction | ES and CW | original mixed-fraction route, fill 2,1,3 | three slots and result | NOT TESTED |
| Calculus | ES and CW | enter an integral/sigma with 0 lower, 3 upper | **lower below, upper above** | NOT TESTED |
| Absolute value | CW | SHIFT → (-) → 7 → EXE | two vertical bars and result 7 | NOT TESTED |
| Argument capture | CW | 2+3, SHIFT → DEL, √ | sqrt(3) becomes the captured argument | NOT TESTED |
| Undo/Redo | CW | edit nested template, TOOLS → Undo twice | text, caret and template restored correctly | NOT TESTED |
| Scrolling | ES and CW | long nested MathI expression beyond LCD width | caret-follow scroll, visual clipping, overflow | NOT TESTED |
| LineI isolation | ES and CW | change Input/Output to LineI, use DEL/INS | linear overwrite/insert differs from MathI | NOT TESTED |
| Error feedback | ES and CW | evaluate missing fraction denominator, invalid root | error type, screen, recovery, position | NOT TESTED |

Known code-level deviations remain. This checklist is not a completed comparative test report.
