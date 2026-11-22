# NovaCalc v1.8 — Remaining Differences from Real fx-991ES / fx-991CW and Why

**Scope:** This is a traceable engineering gap report, not a claim of full Casio hardware/firmware compatibility. The original fx-991ES and fx-991CW are separate reference products. This project does not bundle Casio proprietary firmware or licensed branding.

| Area | Status in v1.8 | What remains and why | Suggested validation / engineering work |
|---|---|---|---|
| CW Q1, Med, Q3, variance, extended sums | **Implemented, source-tested** | Quartile convention and formatting need physical-device cross-check | Compare >20 representative data sets, odd/even, repeated and weighted |
| Original fx-991ES quartile entries | **Not a physical ES function** | Original ES manual lists minX/maxX in MinMax; adding quartile menu would misrepresent this model | Keep CW-only entries; optional clearly labeled modern extension separately |
| CW 1-/2-variable STAT menus | **Implemented with functional differences** | LCD row layout, menu order, per-function result screens and shortcuts are not fully identical | Compare step-by-step Casio screenshots, keypad presses and error behavior |
| ES STAT menus | **Implemented, approximate** | Type, Data, Edit, Sum, Var, MinMax, Distr/Reg categories mapped; internal formatting and legacy result sequences vary | Run original manual procedure examples on actual device |
| STAT median/quartile method | **Median-of-halves implemented** | Casio numerical edge-case conventions and alternative percentile definitions need a reference-oracle check | Compare tie-heavy/weighted odd/even datasets, especially small samples |
| Normal distribution P/Q/R | **Numerical engine present, UI partial** | In CW P/Q/R are selectable menu operations rather than exact in-expression token behavior | Add an in-expression statistics calculation state with dedicated normal tokens |
| STAT regression formulas | **Seven models + weighted predictions** | Regression coefficient algorithms may differ in conditioning and rounding; error screens not firmware-exact | Physical test fixtures and independent high-precision benchmark |
| Live statistics values in arbitrary expressions | **Partial** | CATALOG selection shows the value in an LCD info page; physical CW supports insertion into calculation expressions | Add typed STAT variable nodes to expression AST and evaluation context |
| CW Sort/Edit | **Working subset** | Sort and edit are navigable on LCD; original touch/key sequences differ | Implement exact Sort/Edit/TOOLS menu hierarchy and destructive-operation prompts |
| Full two-dimensional editable MathIO | **Missing** | Existing linear input / simple preview cannot represent an editable expression tree; large renderer/input-engine redesign needed | Add structured AST templates for fractions, powers, roots, integrals, cursor/selection |
| Exact symbolic output | **Partial** | Floating point numerical engine is not a general symbolic algebra system | Add rational/surd normalization and exact rendering for supported formulas |
| CW spreadsheet parity | **Partial** | Cell entry, formulas and grid navigation work but original edit/storage/clear shortcuts are not complete | Expand formula AST, references, error codes and full grid interaction |
| CW QR handoff | **Missing** | QR format, external graph service and privacy/network policy not implemented; offline calculator core has no connection | Implement an opt-in export to a verifiable supported URL or shareable plot, or explicitly omit QR |
| Matrix/vector editor parity | **Mostly implemented** | Register storage, size/cell grids and math engine work, but all context-specific commands and display sequences not cloned | Firmware comparison by app and all matrix/vector sizes |
| Precise keypad artwork | **Approximate** | Original devices' dimensions, printed keys and embedded legends vary across regional variants and screen sizes | Obtain user-provided photos for reference, create distinct responsive compositions, compare on phones |
| Calculation history and undo | **Partial** | History exists, but original multi-replay cursor/edit semantics aren't duplicated | Implement history/editor state-machine tests |
| Key accessibility | **Incomplete** | Drawn Canvas keys lack individual screen-reader virtual nodes, despite being touchable | Add ExploreByTouchHelper-style accessibility nodes, labels and focus order |
| Android 10–latest device parity | **Unverified across devices** | `minSdk 29` does not prove behavior on all phones, OEMs, foldables and screen dimensions | Real device test matrix, Android API 29 emulator, edge-to-edge checks |
| Absolute firmware equivalence | **Not claimed** | Proprietary rounding, edge cases, error messages and display algorithms require exhaustive oracle testing; copyrighted firmware is not reused | Differential test bench with documented Casio manual fixtures and physical hardware |

### Concrete remaining STAT work

1. Implement CW Statistics Calc as an actual expression-entry state with typed Σx/Q1/Med/Q3/σ/s values, rather than the existing CATALOG result display page.
2. Match every `TOOLS` / `CATALOG` submenu and key shortcut on the chosen reference hardware, including result paging and `BACK` handling.
3. Validate the quartile definition and boundary data using physical fx-991CW fixtures; compare expected numeric formatting and precision.
4. Improve numerical stability for near-constant regression data and very large/small observations.
5. Test the actual v1.8 APK on Android 10, 12, 14 and newer phones; mathematical JVM tests alone are insufficient.

### Why no claim of “all functions identical”?

The pure-Java engine exercises mathematical behavior, not every route through a touch-driven Android interface. The physical calculators also differ from each other. A feature can compute the correct value yet still navigate, format, round or error differently. These remain distinct acceptance criteria.
