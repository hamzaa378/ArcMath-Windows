# NovaCalc v2.1 — Remaining UI and workflow differences

These gaps are not counted as complete until actual Android-device tests and checks against representative physical calculator workflows pass. Items not changed in v2.1 are listed rather than silently described as solved.

| Area | v2.1 status | Why it still differs | Next action |
|---|---|---|---|
| BASE-N direct arithmetic | Improved | Live direct keypad entry, two's-complement output, radix indicators and logical operations are implemented, but some cursor/replay rules and the exact ES BASE submenu pagination differ. | Compare original key-by-key recordings and error screens. |
| BASE-N mixed-radix prefix | Partial | NovaCalc uses visible typed prefixes `d(…)`, `h(…)`, `b(…)`, `o(…)`; real calculators use specialized prefix glyphs. | Add prefix glyphs to the MathIO tokenizer and LCD renderer. |
| BASE-N on-screen formatting | Improved | Fixed-width outputs and input positions are close, but glyph spacing, segmentation and exact history display are not identical. | Pixel-compare on devices. |
| ES/CW TABLE | Improved | Navigable `x`/`f(x)`/`g(x)` grid is present, but direct cell override, recalculation rules, range prompts and exact display pagination do not fully match. | Build a dedicated editable number-table state machine. |
| CW Distribution | Partial | Many computations work but PD/CD list versus single-item entry, result table editors and precise TOOLS paths differ. | Add distribution list UI with original key flows. |
| ES/CW Equation and Polynomial | Partial | Coefficient grids work, but precise equation-type menus, solutions and per-root navigation are not identical. | Differential test all menu flows. |
| Statistics | Partial | Quartiles, weighted data, regression, and result screens work; some sort/delete commands, page ordering, rounding and editing states still differ. | Compare full STAT workflows on physical CW. |
| Matrix/Vector | Partial | Physical-like grids and register limits work; context-sensitive CATALOG, exact result paging and copy/edit commands differ. | Add per-app command maps. |
| MathIO | Partial | Nested layout for fractions, roots and exponents exists; full structural editing, placeholder deletion and cursor semantics remain incomplete. | Expand structured expression tree editor. |
| Spreadsheet | Partial | Cell references and copy/fill engine work; full original list editor and command hierarchy differ. | Complete spreadsheet-specific UI states. |
| QR handoff | Missing | Proprietary/reference-specific QR handoff is not implemented. | Investigate a documented, compatible QR content format or show this explicitly as unavailable. |
| Physics-style numerical output | Partial | Float accuracy, symbolic surds, decimal rounding and over/underflow can differ from the originals. | Run differential calculation corpus. |
| Key dimensions/appearance | Partial | Drawn original artwork approximates physical faces, but is not dimensionally or pixel identical. | Adjust with measured photos and device screenshots. |
| Screen size/gestures | Static checks only | Geometry tests cannot prove good finger hitboxes on all devices or screen-reader access. | Verify on Android 10–current with narrow/large/foldable screens. |

## Scope of v2.1

This release deliberately concentrates on Base-N and TABLE, two concrete UI differences reported after v2.0. It does **not** claim to finish every remaining calculator mode, replace Casio firmware, or guarantee identical results on every numerical edge case.
