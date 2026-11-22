# NovaCalc v4.7 — DMS / key legends / AST / Android 8 source verification

## Scope

This source update continues the unshipped v4.6 work and verified v4.5
baseline. MathIO and LineIO still use `MathIODocument` and `MathIOEvaluator`.
No second scalar expression parser was introduced. Dedicated mode grammars
(Matrix/Vector/Base-N) are not removed.

### Defects fixed

1. CW gold `°′″` legend was absent over `+`; `SHIFT` + `+` performed no action.
   It now inserts a native degree separator and AST recognizes sexagesimal
   groups: `2°20°30°` = 2 + 20/60 + 30/3600. The result screen displays
   `2°20′30″`. The underlying Ans is a double. The source-level tests also
   cover RAD and GRAD and malformed minute/second fields.
2. CW gold comma legend was absent above `)`; it is now drawn and mapped to
   the real `SHIFT` + `)` key sequence.
3. Physical-key maps already contained many accurate ES/CW legends, but the
   skin still had hard-coded inaccurate aliases. CW number legends now come
   from the common map (π/e/i, A-F, x/y/z), ES nPr/nCr markings are preserved,
   and the spurious CW `SHIFT` + `×` power legend is removed.
4. The CW VARIABLE symbol has an outlined register with an arrow. Gold label
   baselines were lifted to avoid visually colliding with keycaps and adjacent
   math symbols at narrow key widths. Hitboxes and input semantics remain
   unchanged for ordinary plus and power operations.
5. The earlier v4.6 changes remain: ES casing contrast, compact MODE LCD,
   Statistics handling, CW Solver guess/result BACK, Android 8 minimum, and
   bounded STAT vs circular general menus/HOME/variable picker.
6. Windows build notes, version-dependent static test scripts, and automated
   runners now identify v4.7 and API 26 correctly. Additional tests are
   included in both Linux and Windows runners.

## Reproduction example

CW: `HOME` > Calculate, `AC`, `2`, `SHIFT`, `+`, `2`, `0`, `SHIFT`, `+`,
`3`, `0`, `SHIFT`, `+`, `EXE`. Expected result: `2°20′30″`.

CW comma: `SHIFT` + `)` inserts `,` in a function such as logab(a,b).

ES: type the same degrees/minutes/seconds values using its dedicated DMS
key (`°′″`) and use `=` to evaluate.

## Environment and remaining risks

- Java engine regression: PASS including the v4.7 AST DMS/legend test.
- UI source compile with Android stubs: PASS; production key dispatch/menu
  replays and v4.7 physical-key assertions PASS.
- Keypad geometry: PASS for ES/CW portrait and landscape virtual screens.
- Original scalar parser absence and AST-only entry: PASS.
- `minSdk 26`, `compileSdk 35`, `targetSdk 35` inspected in Gradle source.
- **NOT RUN:** Android SDK/Gradle APK assembly, Android 8 emulator, native
  rendering on Android devices, and side-by-side physical LCD comparisons.
- **NOT CLAIMED:** exhaustive Casio function/firmware parity, pixel-identical
  labels/menus, the manufacturer-specific rounding and time-sensitive modes.

The official CW manual documents SHIFT-key labels, the sexagesimal input
sequence, and conversion examples:
https://support.casio.com/global/en/calc/manual/fx-570CW_991CW_en/changing_calculation_result_format/sexagesimal_conversion.html
