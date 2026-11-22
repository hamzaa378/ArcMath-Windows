# v3.2 remaining differences from physical calculators

The improved HOME icons are independently drawn monochrome approximations, **not** pixel-exact official CW LCD bitmaps. Button shape/color/legend placements also need physical side-by-side comparison on actual Android phones. User-visible paths must be verified separately against **original** fx-991ES and fx-991CW versions; ES PLUS and CW+ are different models.

## Functional gaps beyond the UI

1. **Structured MathIO:** Partial text-backed template editor, not fully editable recursive expression tree for every nested fraction, surd, log-base, integral, differential and summation.
2. **Exact symbolic answers:** General exact radical simplification, π fractions, mixed/rational canonicalization, complex expression equivalence and edge-case display formatting remain incomplete.
3. **Firmware menus:** Some per-app CATALOG, FUNCTION, TOOLS and FORMAT transitions and submenus differ; Android extensions are purposely isolated under separate NovaCalc settings.
4. **Input and output:** Matrix/vector/statistics/distribution editors have useful working parts, but not exact every cursor, error prompt, formatting and memory persistence behavior of original hardware.
5. **Key coverage:** Individual SHIFT/ALPHA functions and firmware restrictions not yet exhaustive. QR handoff is out of scope by user request.
6. **Accessible keys:** Drawn Canvas controls are not yet native separate TalkBack virtual nodes. Accessible keypad dialog remains the supported fallback.
7. **Verification:** No real Android Gradle build or live touchscreen/screenshot differential test was completed in this environment. Performance and insets need actual device validation.

The 2,396 JVM checks and 12 new static UI checks are regression evidence, not a 100% feature certification.
