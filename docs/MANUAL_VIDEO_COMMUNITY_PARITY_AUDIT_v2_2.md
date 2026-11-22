# NovaCalc v2.2 — ES/CW manual, video and community comparison

**Scope:** This document reviews the Android source and command paths against the named calculator references. It is not a pixel-comparison record, Casio firmware certification, or proof of the touchscreen behavior on any particular phone. Original fx-991ES, fx-991ES PLUS, fx-991ES PLUS 2nd edition, fx-991CW, fx-991CW+ UK and fx-9910CW are **not interchangeable**. This project has historically used the fx-991ES PLUS reference for its ES-style profile and the standard fx-991CW for its CW-style profile. Region/model-specific differences still require direct checking.

## Reference sources

1. **Casio:** [Original fx-570CW/fx-991CW official web manual](https://support.casio.com/global/en/calc/manual/fx-570CW_991CW_en/), especially [Getting Started / menus](https://support.casio.com/global/en/calc/manual/fx-570CW_991CW_en/before_using_the_calculator/getting_started.html), [Distribution](https://support.casio.com/global/en/calc/manual/fx-570CW_991CW_en/using_calculator_apps/distribution_calculations.html), [Inequality](https://support.casio.com/global/en/calc/manual/fx-570CW_991CW_en/using_calculator_apps/inequality_calculations.html), [Matrix](https://support.casio.com/global/en/calc/manual/fx-570CW_991CW_en/using_calculator_apps/matrix_calculations.html), and [Statistics](https://support.casio.com/global/en/calc/manual/fx-570CW_991CW_en/using_calculator_apps/statistical_calculations.html).
2. **Casio:** [fx-570ES PLUS/fx-991ES PLUS official mode documentation](https://support.casio.com/global/en/calc/manual/fx-570ESPLUS_991ESPLUS_en/calculation_calculator/calculation_modes.html) and [fx-991ES PLUS manual](https://support.casio.com/storage/en/manual/pdf/EN/004/fx-570_991ES_PLUS_EN.pdf). Used only for the ES-style profile, not to infer CW behavior.
3. **Walkthrough:** [Equaser fx-991CW full video tutorial and chapter links](https://www.equaser.com/en/casio-fx-991cw/video/). Relevant published chapters: menu keys 03:40, statistics 55:59, distribution/spreadsheet 1:05:10, equations/inequalities 1:15:09, Base-N 1:32:16, matrix/vector 1:39:34, Math Box 1:58:19. This comparison uses the published walkthrough/chapter material as a secondary guide; it does **not** claim a frame-by-frame visual video analysis.
4. **Casio Education:** [ClassWiz navigation video overview](https://education.casio.co.uk/resources/videos/classwiz-navigating-the-calculator/).
5. **User reports:** [r/calculators: menu differences, display formatting and workflow concerns](https://www.reddit.com/r/calculators/comments/19cvgk6/casio_fx_991_cw_is_shit_rant/) and [discussion of original CW vs later 9910CW numeric navigation](https://www.reddit.com/r/calculators/comments/1o7k6z4). These are user opinions/observations, not substitutes for the manuals.

## Findings and implementation status

| Mode or behavior | Physical reference | NovaCalc v2.2 | Parity / next work |
|---|---|---|---|
| CW HOME | 13 installed app icons, cursor/EXE navigation | Three columns × two rows per screen; 13 app targets | **Improved, partial.** Exact icon art and HOME history/exit states still differ. |
| CW navigation in menus | Cursor UP/DOWN, RIGHT enters nested menu, LEFT/BACK returns; original CW does not show ES-style digit shortcuts | **Changed in v2.2:** CW displays non-numbered menus; RIGHT enters selection, LEFT/BACK returns. | **Improved.** Multi-column submenus, radio buttons, scrolling indicators and screen-specific AC behavior remain partial. |
| ES numeric menus | MODE keys 1–8, number-key selection | **Preserved** for ES; no CW numeric-shortcut bleed-through | **Good core mapping.** Original fx-991ES vs PLUS variant still to be verified. |
| CW Distribution type menu | Normal PD/CD, Inverse Normal, Binomial PD/CD, Poisson PD/CD | All seven present | **Core complete.** Some parameter-retention behavior still differs. |
| CW Distribution, discrete entry | `List` or `Variable` selected after Binomial/Poisson, 45-row x editor and P results | **New in v2.2:** separate List/Variable, 45-row cursor-driven x/P table, per-row ERROR, tools for insert/delete and parameter reentry | **Major improvement.** Exact Execute selection, results precision, variable-store from cells and edit/back edge cases still differ. |
| CW Distribution, normal entry | Parameter input (Variable only) | **Corrected:** bypasses List/Variable chooser, uses LCD parameter fields | **Improved.** Result navigation remains approximate. |
| CW Inequality | Degree 2/3/4 → relation sign → coefficient editor → result | **New in v2.2:** full key-driven hierarchy and coefficient grid; result uses manual-style `No Solution` and `All Real Numbers` cases | **Major improvement.** Formatting of solution sets and return-to-previous-step navigation still require physical-device comparison. |
| CW Matrix | MatA–MatD list shows sizes/None; editor and operations | **Changed in v2.2:** launches variable list and displays stored sizes or None; 1–4 rows/cols and matrix operations remain | **Partial.** Copy/store hierarchy, precise editor, MatAns formatting differ. |
| CW Vector | VctA–VctD list shows size/None; editor and operations | **Changed in v2.2:** launches variable list and shows 2D/3D or None | **Partial.** Copy/store and per-result paging differ. |
| CW Statistics | List-based editor with one/two-variable calculations, frequency and quartiles | Per-cell entry, Q1/Med/Q3, 1-Var/2-Var, regression views and inline values | **Partial.** Some result row order, precision and context-specific prompts still differ; real-phone comparison needed. |
| ES STAT | MODE → STAT → regression type, SHIFT STAT submenus | Separate menu flow remains | **Partial.** Some per-model extras are not original ES functions. |
| CW Base-N | Dedicated app; base selection and logical ops | Live Base-N editor, radix indicators and CATALOG groups | **Partial.** Prefixed values use text tokens; glyph and replay differences remain. |
| ES Base-N | MODE → BASE-N with direct radix keys | Separate signed-width/keys and logic menu | **Partial.** Original variant formatting/width must be checked. |
| ES/CW TABLE | Different single/two function capacity and cursor table | On-screen navigable x/f/g grid; separate ES/CW modes | **Partial.** CW cell override and recalc rules differ. |
| CW Spreadsheet | 5×45 cells, max ~170 values, formula & batch operations | Navigable grid, copy/fill, mixed absolute references | **Partial.** Cell selection/editing hierarchy, direct formulas and memory-limit errors differ. |
| CW Math Box | Dice and coin simulation, list and relative-frequency screens | Implemented simulation and view switching | **Partial.** Real graphics and statistical presentation need visual device comparison. |
| CW Ratio | Two equation templates then parameter entry | Two equation variants + keypad parameter forms | **Partial.** Editing and result screen navigation differ. |
| CW Equation / polynomial | Type selection and coefficient grid, per-root pages | Coefficient grids and result paging implemented | **Partial.** Exact radical/surd results, error screens, root-order and cursor semantics differ. |
| CW Complex | Complex functions and coordinate forms | Numeric complex calculation, rectangular/polar formats | **Partial.** CATALOG submenus and exact symbolic answers differ. |
| MathIO / FORMAT | Structural fractions, roots and power templates; math/decimal conversions | Nested drawing and common templates | **Partial.** Fully general structured editing/cursor/deletion, exact surds/π and all firmware conversions remain missing. |
| Physical key geometry | Real moulded key positions, colored legends, LCD density | Four responsive vector-drawn layouts | **Partial.** 14 synthetic viewport mappings pass; no measured pixel parity or multi-device accessibility verification. |
| CW QR graph | QR to Casio visualization service | Not implemented; offline function plot is **NovaCalc extra** | **Missing original function.** Requires compatible supported QR generation/remote service behavior and acceptance checks. |
| Original firmware precision | Display rounding, integer limits, exact-form thresholds and error messages | Java math engine and formatting | **Unverified parity.** Requires a physical-device differential corpus (both models). |
| Accessibility | Tactile hardware, physical display | Touchscreen rocker, swipes and partial accessibility | **Incomplete.** Per-key TalkBack semantics and screen-reader navigation need development/testing. |

## New workflow walkthroughs (v2.2)

**CW Distribution, Binomial CD (List):** HOME → Distribution → Binomial CD → List → enter x=2 EXE, 3 EXE, 4 EXE, 5 EXE → EXE on blank row → N=5 EXE → p=0.5 EXE. The x/P columns appear. P should be 0.5, 0.8125, 0.96875, 1. Editing x clears calculated P values; EXE after results reopens parameter entry. TOOLS offers row insert/delete and Delete All.

**CW Inequality:** HOME → Inequality → degree 2 → ≥0 → enter coefficients 1, 0, −1 using EXE to advance. Verify x ≤ −1 OR x ≥ 1. For x²+1 < 0 expect `No Solution`; for x²+1 ≥ 0 expect `All Real Numbers`.

**CW menu behavior:** HOME or an app-specific menu → UP/DOWN highlights; RIGHT or EXE enters; LEFT or BACK returns to parent. The original fx-991CW uses cursor selection, while ES continues to use numbered menus. **Do not confuse it with fx-9910CW or fx-991CW+ UK.**

## Why unresolved gaps remain

The remaining issues are not just math formulas: many require an app-specific multi-screen state machine, symbolic expression-tree editing, exact numerical rules, original LCD icon shapes, or external service interoperability. The project must not mark these as complete until both source-level and real-device tests pass. A video chapter listing, published manual, or user post is background evidence, not an actual screenshot comparison of this APK.

## Device acceptance checklist

- CW Distribution List and Variable routes and 45-row limit; check portrait and landscape.
- CW statistics 1-Var and 2-Var data input, Q1/Med/Q3, EXE result menu, short NORM output.
- CW Inequality degree/sign/grid and return paths, including No Solution and All Real Numbers.
- CW Matrix and Vector now open variable status lists; edit one saved register and revisit it.
- CW CATALOG/TOOLS/SETTINGS navigation with arrows, no numbered shortkeys; ES numbered MODE still works.
- Base-N radix switching and hexadecimal entry; TABLE cursor movement.
- Screen cutoff, nav-touch targets and readability on at least a compact Android 10 phone, a tall modern phone and a landscape tablet.

**Verification boundary:** JVM mathematical/interaction assertions, source-compiled Android API signature stubs and static viewport checks do not verify a real Gradle build, runtime touch behavior, visual matching or Casio firmware compatibility. Run `scripts/build_windows.ps1` in an SDK-equipped Windows installation and record the APK installation and mode-by-mode observations.
