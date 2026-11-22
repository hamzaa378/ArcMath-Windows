# NovaCalc v3.7 — MathIO acceptance matrix

## How to interpret this matrix

This deliberately bounded **40-item engineering milestone** contains 36 source-level behaviors with passing test cases and four unresolved acceptance items. It is **not** proof that MathIO is 90% identical to the physical fx-991ES/fx-991CW, because test cases vary in difficulty, and the missing hardware evidence is significant. No source test can substitute for screen comparisons, device touch tests, or exhaustive calculator-firmware workflows.

The 36 rows marked PASS are executed by `engine-tests/V37MathIOAcceptanceTest.java`. They verify programmatic editor behavior or renderer geometry, rather than side-by-side commercial-calculator outputs. The key dispatcher additionally has its own `V37MathUiTest.java` suite.

| # | Acceptance behavior | Source status | Evidence |
|---|---|---|---|
| 1 | empty fraction | PASS | V37MathIOAcceptanceTest |
| 2 | numerator/denominator | PASS | V37MathIOAcceptanceTest |
| 3 | mixed number | PASS | V37MathIOAcceptanceTest |
| 4 | power | PASS | V37MathIOAcceptanceTest |
| 5 | log base | PASS | V37MathIOAcceptanceTest |
| 6 | indexed root | PASS | V37MathIOAcceptanceTest |
| 7 | square root | PASS | V37MathIOAcceptanceTest |
| 8 | cube root | PASS | V37MathIOAcceptanceTest |
| 9 | absolute value | PASS | V37MathIOAcceptanceTest |
| 10 | integral slots | PASS | V37MathIOAcceptanceTest |
| 11 | derivative slots | PASS | V37MathIOAcceptanceTest |
| 12 | sum slots | PASS | V37MathIOAcceptanceTest |
| 13 | nested tree | PASS | V37MathIOAcceptanceTest |
| 14 | source snap | PASS | V37MathIOAcceptanceTest |
| 15 | hidden source display cursor | PASS | V37MathIOAcceptanceTest |
| 16 | invisible internal indices | PASS | V37MathIOAcceptanceTest |
| 17 | active field contrast | PASS | V37MathIOAcceptanceTest |
| 18 | selection inside fraction | PASS | V37MathIOAcceptanceTest |
| 19 | atomic fraction replacement | PASS | V37MathIOAcceptanceTest |
| 20 | reject split of fraction bar | PASS | V37MathIOAcceptanceTest |
| 21 | reject split of function prefix | PASS | V37MathIOAcceptanceTest |
| 22 | replace entire nested root | PASS | V37MathIOAcceptanceTest |
| 23 | wrap selected numerator | PASS | V37MathIOAcceptanceTest |
| 24 | wrap entire fraction | PASS | V37MathIOAcceptanceTest |
| 25 | unmatched function close at EXE | PASS | V37MathIOAcceptanceTest |
| 26 | multi-level omitted close | PASS | V37MathIOAcceptanceTest |
| 27 | log incomplete at EXE | PASS | V37MathIOAcceptanceTest |
| 28 | incomplete operator stays invalid | PASS | V37MathIOAcceptanceTest |
| 29 | horizontal scrolling | PASS | V37MathIOAcceptanceTest |
| 30 | renderer length guard | PASS | V37MathIOAcceptanceTest |
| 31 | structural undo navigation | PASS | V37MathIOAcceptanceTest |
| 32 | 10 exponent natural key | PASS | V37MathIOAcceptanceTest |
| 33 | e exponent natural display | PASS | V37MathIOAcceptanceTest |
| 34 | inverse trig real glyph | PASS | V37MathIOAcceptanceTest |
| 35 | ordinary unary functions use protected slots | PASS | V37MathIOAcceptanceTest |
| 36 | selection fuzz | PASS | V37MathIOAcceptanceTest |
| 37 | Arbitrary multi-node text selection directly on the LCD, retaining true 2D visual selection | OPEN | Requires Android gesture and accessibility work |
| 38 | Full independent editable AST for *all* mathematical tokens, without the remaining serialized-string editing representation | OPEN | Core refactor still needed |
| 39 | Pixel/scroll/contrast/active-slot comparison at multiple phone resolutions versus both original physical calculators | UNVERIFIED | Device/screenshots unavailable |
| 40 | Exhaustive physical fx-991ES and fx-991CW key sequences, error boundaries, and display timing verified on real hardware | UNVERIFIED | Original devices unavailable |

**Counting:** 36/40 milestone criteria have source-level passing checks, but items 37–40 are material gaps. This bounded percentage must not be presented as overall MathIO or physical-calculator feature parity.

### Physical-device acceptance still needed

- Compare original ES and CW separately; they have different functions and secondary legends. Do not use ES PLUS or CW+ paths as substitutes.
- Compare key-by-key positions and visible caret/slot highlighting for numerator, denominator, exponent, index-root and mixed fields; include nested deletion.
- Verify long expressions near the LCD edges and compare scroll/focus behavior across supported portrait/landscape screen sizes.
- Verify MathI/MathO versus MathI/DecimalO, and LineI/LineO versus LineI/DecimalO, including parentheses, numeric precision and error recovery.
- Run an actual Android SDK Gradle `assembleDebug`, then install, test touch hitboxes and TalkBack.

### Manufacturer references

- Original CW natural-input guide: https://support.casio.com/global/en/calc/manual/fx-570CW_991CW_en/inputting_expressions_and_values/inputting_an_expression_using_natural_textbook_format.html
- Original CW basic rules: https://support.casio.com/global/en/calc/manual/fx-570CW_991CW_en/inputting_expressions_and_values/basic_input_rules.html
- Original CW manual, error recovery: https://support.casio.com/en/manual/004/fx-570CW_991CW_EN.pdf
- Original fx-991ES manual: https://www.casio.com/content/dam/casio/global/support/manuals/calculators/pdf/004-en/f/fx-115ES_991ES_EN.pdf
