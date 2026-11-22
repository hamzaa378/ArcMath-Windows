# NovaCalc v3.6 — Structured MathIO editing and rendering

**Baseline:** v3.5 source. **Targets:** original fx-991ES and original fx-991CW. **Scope:** independent offline Android app; proprietary QR handoff intentionally excluded. **Status:** JVM-tested source release, not yet certified physical calculator parity or native Android APK.

## Concrete changes in this release

1. **Structural template tree:** `MathTemplateTree` now tracks parent-child relations, immutable child views, exact serializer spans and independent editable slots. It covers normal and mixed fractions, powers, square/cube/indexed roots, logarithm with a base, absolute value, numerical integrals, derivatives and sums. It rebuilds its index on each edit rather than reusing stale cursor spans.
2. **Safe editing:** `NaturalMathEditor.insertText` keeps typed text out of a template's generated punctuation. `DEL` removes an empty complete template or a complete template when the cursor is immediately after it; at an interior separator it moves to the previous editable slot rather than deleting parentheses, commas or a fraction bar. Closing a completed template can move the cursor past its closing syntax without inserting a second close character.
3. **Natural key entry:** ES `log□` opens `logab(base,value)` fields; ES `SHIFT → xʸ` opens an indexed radical; CW `SHIFT → √` does the same. CW `SHIFT → (-)` opens editable `abs(value)` bars. Ordinary multiplication remains unchanged. Both calculator profiles retain their existing separate settings/key maps.
4. **MathIO CATALOG:** Commands for base logarithms, square/cube roots, indexed roots and absolute value now open the same editable on-LCD template as the matching physical key instead of inserting an incomplete textual function prefix. The old `root(value,index)` evaluator remains supported for saved expressions; new index-first entry uses `nroot(index,value)`.
5. **2D presentation:** Draws the logarithm's base in a lowered slot, the index beside a radical, and absolute-value vertical bars. The integral and summation lower/upper bounds are no longer reversed: the lower input appears **below** the symbol and upper input **above**.
6. **Argument capture:** CW MathI `SHIFT → DEL (INS)` now supports capturing the preceding complete atom for square root and sin/cos/tan/log/ln. An expression such as `2+3` becomes `2+sin(3)` on INS → sin; `1+(7)/(6)` can become `1+sqrt((7)/(6))` on INS → √.
7. **Regression integration:** Added `V36StructuredMathIOTest` with reproducible randomized editing and round-trip invariants, plus `V36PhysicalMathUiTest` that presses the real `MainActivity` key handler under Android API stubs. Both are included in Unix test scripts and the Windows source-and-APK build script.

### Source vs visual notation

The application stores a compatible serialized mathematical expression, such as `sqrt((1)/(2))`, `logab(2,8)`, or `nroot(3,8)`. The LCD visualizes each of these as a structured two-dimensional template. Internal names and delimiters are **not** meant to appear in the LCD's mathematical visualization.

## Scope boundaries, not completion claims

- Full parity has **not** been established for all cursor placements, function INS combinations, auto-parenthesis rules, input length and nesting limits, error-location feedback, per-app restrictions and two-screen LCD overflow.
- Some generic `sin(`, `ln(` and other function calls still use textual function-name insertion rather than original source-device field-by-field behavior. Arbitrary symbolic algebra and exact formatting remain outside this MathIO editor release.
- Source-level drawing geometry and renderer checks do not prove that LCD anti-aliasing, fonts, scroll timing, power-on state, SHIFT legends or touch targets match an original Casio calculator.
- No real original ES/CW hardware, Android SDK/Gradle build, Android device/emulator or accessibility/TalkBack test was available for this verification. Physical device comparison is **pending** and must not be marked passed.

## References

- Original CW MathI/CATALOG overview: https://support.casio.com/global/en/calc/manual/fx-570CW_991CW_en/inputting_expressions_and_values/
- Original CW user guide: https://support.casio.com/en/manual/004/fx-570CW_991CW_EN.pdf
- Original ES manual: https://www.casio.com/content/dam/casio/global/support/manuals/calculators/pdf/004-en/f/fx-115ES_991ES_EN.pdf

## Build

Extract the source ZIP into a fresh directory. On Windows with a compatible JDK and Android SDK Platform 35:

```powershell
powershell.exe -ExecutionPolicy Bypass -File .\scripts\build_windows.ps1
```

The script executes retained math/UI tests plus new v3.6 tests before calling Gradle. Only a successfully completed Android `assembleDebug` and phone installation can establish APK/device success.
