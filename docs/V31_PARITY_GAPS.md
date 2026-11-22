# v3.1 known differences from original fx-991ES and fx-991CW

This is an independent calculator. The original models differ in menu and SHIFT-key paths. The Casio fx-991ES PLUS and CW+ regional variants are **not** interchangeable with the original fx-991ES and fx-991CW.

## Improved but not certified identical

- Physical-looking keycaps and CW SETTINGS key placement were improved. Exact housing, texture, typography, per-key offsets, button colors and spacing have **not** been measured or certified pixel-for-pixel against actual devices. No Casio logos/artwork are redistributed.
- CW SETTINGS now contains the original categories and ordered calculator settings; the app-specific NovaCalc Display & Controls entry is an additional branch. Some submenus, error prompts, option histories and settings persistence differ. ES SETUP still has additional NovaCalc-only entries.
- TABLE capacity respects the original limits by default; optional 100/250/500-row extension and 10-row view density are **NovaCalc extras**, not Casio firmware capabilities. Menu path and selection timing need physical differential tests.
- Simulated contrast and auto-off do not mimic physical battery/e-ink LCD and power circuitry. MultiLine Font changes linear expression/result glyph sizes; it does not fully reproduce original multiline paging.
- Engineer Symbol output is an SI-prefix approximation, not exact CW engineering glyph/rounding behavior.
- MathIO uses a partial string/template-backed editor; a full editable AST for arbitrary nested fractions, roots, powers, integrals, summations, log bases and exact cursor slot replacement is outstanding.
- General exact symbolic surd/π/fraction simplification and complete firmware-specific error order and precision are not complete.
- Full CW CATALOG/FUNCTION/FORMAT/TOOLS context-state machine, exact per-app menu pages, key-by-key SHIFT/ALPHA mappings, matrix/vector/statistics distribution screen formats and replay behavior remain partly different.
- Original CW QR behavior is excluded by the user's request. The offline plotting feature is explicitly a NovaCalc extension.
- Individual TalkBack virtual nodes for the drawn Canvas keycaps remain absent; the existing accessible native-keypad fallback is an alternative.

## Verification still required

Native Android Gradle build; installation and touch testing; screenshot diffs for ES/CW both orientations and densities; golden key traces for all modes; long calculations and numeric edge cases; accessibility and interruption/background/auto-off lifecycle checks.

Official original CW reference: https://support.casio.com/global/en/calc/manual/fx-570CW_991CW_en/
Original ES reference: https://www.casio.com/content/dam/casio/global/support/manuals/calculators/pdf/004-en/f/fx-115ES_991ES_EN.pdf
