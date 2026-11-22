# NovaCalc v4.2 — MathIO structural editing and exact output

## Architecture changes

- `MathIOEditingSession` owns an immutable `MathIODocument` tree, cursor, selection, and undo/redo snapshots. Normal MathI insertion and deletion mutate retained nodes and publish a serialized view only to the legacy UI/history boundary.
- Direct AST paths now cover square/cube, ten-power, square root, cube root, indexed root, base logarithm, ordinary functions, INS capture, integral, derivative, summation, and nested template deletion. Remaining special cases use compatibility adapters, not silent removal of established features.
- Empty denominator DEL moves to the previous editable field; deleting an entirely empty nested function removes that complete subtree. These details are regression-tested through `MainActivity.onKey`.
- The exact-result evaluator accepts the document tree, not a guessed interpretation of an approximate floating result. Text-based LineI entry is a boundary adapter through the same exact engine.

## Added exact symbolic forms

- BigInteger rational arithmetic, fractional powers with proved integer roots, nested square roots of selected exact two-term surds.
- Rationalization of a sum of two radicals or a rational-plus-radical denominator.
- Rational base/argument logarithms with prime-factor proof (e.g. log base 4 of 2 = 1/2).
- Selected inverse trigonometry results at verified 15-degree reference angles in DEG, RAD and GRAD modes.
- Exact non-approximate integer permutations, combinations and factorials; elementary rational floor/ceil/trunc/round/frac/sign and min/max.
- Real odd-indexed roots for negative real radicands.

Unsupported symbolic forms return null and the normal numeric display is used. There is no generic algebraic simplifier and no invented exact surd inferred from a double.

## Remaining limitations

1. The primary MathI editor is tree-owned, but `MathIODocument` still maintains serialized compatibility data for history, legacy modes, and uncommon incomplete expressions. Certain advanced mode calculations can still use the legacy `Expression` parser.
2. The exact engine is bounded and is **not a complete symbolic algebra system**. Complex-valued symbolic expressions, general algebraic-number fields, symbolic integration/derivatives and unrestricted polynomial factoring are not provided.
3. Floating-point engine limits, exact physical error priority, display glyph metrics, auto-parentheses cases and all hardware key sequences require differential testing with the original ES/CW.
4. Native Gradle assembly, device installation, touchscreen/rotation acceptance and exact physical display comparison were not performed by the source-level test environment.
5. QR and accessibility work remain excluded at user request.
