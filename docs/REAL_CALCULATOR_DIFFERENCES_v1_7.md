# NovaCalc v1.7 compared with physical fx-991ES PLUS and fx-991CW

**Scope:** This comparison applies to the bundled v1.7 source as inspected and tested through the JVM regression suite and Android API signature compilation. It does not claim firmware equivalence, hardware-level identical results, or Android-device verification.

Casio and ClassWiz are Casio trademarks. NovaCalc is independent; it does not redistribute Casio firmware, assets, or product branding.

## Verified source behaviors closer to the original machines

| Area | Physical calculator | NovaCalc v1.7 | Assessment |
|---|---|---|---|
| Screen and buttons | Physical full-height face with LCD/keypad | Fullscreen, footer-free ES/CW original drawn calculator faces; distinct portrait/landscape key maps | Close in workflow, not artwork/geometry |
| Main app choice | ES uses MODE; CW uses HOME app icons | MODE/keyboard vs HOME with interactive app grid | Broadly equivalent navigation |
| CATALOG and FUNCTION | CW groups CATALOG by active app; FUNCTION defines/calls f(x), g(x) | Nine general groups, contextual STAT/Complex/Matrix/Vector; FUNCTION has four core choices | Partial menu and option parity |
| SHIFT / variables | ES SHIFT/ALPHA + STO/RCL; CW dedicated VARIABLE A–F, x/y/z | Colored legends, modifier actions, STO/RCL, CW variables list; editing through calculator keys | Partial physical sequence parity |
| Statistics editor | Real tables with cursor and optional Freq | x, x/Freq, x/y, x/y/Freq LCD table with arrows, row insert/delete and weighted statistics | Functional core; some key routes differ |
| Statistics capacity | ES: 80/40/26 rows depending on columns; CW: 160/80/53 | Same profile-specific maximum row rules in `StatisticsTable` | Source-verified count rules |
| Equation coefficients | Successive coefficient entry on LCD and result pages | 2–4 unknown equation grid and degree 2–8 polynomial coefficient grid, arrows/EXE, paginated results | Similar workflow; degree 5–8 are NovaCalc extras |
| Matrix registers | ES MatA–C up to 3×3; CW MatA–D up to 4×4 | Correct A–C vs A–D profile limits; LCD size grid, element editor, persistence, MatAns | Substantial match; menu details differ |
| Matrix calculation | Matrix expression with registered matrices and result matrix | `MatA+MatB`, `MatA*MatB`, `det(MatA)`, `transpose(MatA)`, `MatA^2`, inverse and more | Selected expressions implemented and JVM-tested |
| Vector registers | ES VctA–C; CW VctA–D, 2/3 dimensions | Correct registers, dimension picker, cell editor, VctAns, direct arithmetic/functions | Selected expressions implemented and JVM-tested |
| Vector operations | Vector magnitude, dot/cross, angle and vectors | `VctA+VctB`, `2*VctA`, `dot`, `cross`, `norm`, `unit`, `angle` | Supported subset, not exact original syntax |
| Spreadsheet | CW 5×45 sheet with formulas | 5×45, relative copy/fill, navigable four-row LCD viewport, formula engine | Partial editor/TOOLS parity |
| Math Box | CW number line, unit circle, dice and coin | Original LCD-rendered graphs + simulations | Numeric/visual subset |
| Display format | FORMAT result menu on CW; S⇔D on ES | Separate FORMAT and S⇔D paths | Some rounding and exact-form rules differ |
| Android support | Physical devices only | Android 10/API 29 minimum configured | Android 10 installation NOT device-verified |

## Remaining differences (must not be described as finished)

**1. True two-dimensional MathIO** — The biggest remaining gap. A genuine on-screen, fully editable tree of stacked fractions, powers, roots, integral/summation templates, matrices and cursor movement is **not implemented**. The current LCD uses linear strings, small previews for simple fractions/powers and separate numeric grids.

**2. Exact physical keypad and firmware navigation** — The drawn keypad is not an exact reproduction of each physical layout. The secondary legends, position of some keys, long-press behavior, cursor semantics, menu wrap, shortcut numbering, confirmation/cancellation sequences and specific TOOLS/SETTINGS paths may differ. Some controls still use a NovaCalc extension menu.

**3. Full CW CATALOG per-app restrictions** — Nine general categories and selected context-sensitive groups exist, but not every command appears/vanishes in precisely the same place as in the fx-991CW firmware, and some catalog actions open a calculator LCD form instead of inserting the same natural-display template.

**4. Matrix/vector advanced screens** — The major register counts and grid editors match the profile limits, but the physical CW has additional matrix copy/store and result navigation routes; a full step-for-step implementation is not present. The CW matrix size screen currently accepts numeric rows/columns directly rather than the exact Rows → numbered menu → Columns → numbered menu → Confirm interaction.

**5. Result formatting and exact arithmetic** — NovaCalc's numeric engine is Java double/complex floating-point. It does not have Casio's entire exact surd/fraction canonicalizer, root ordering, Math ERROR/Stack ERROR distinctions, or identical rounding and underflow/overflow behavior. Bounded exact-form quadratic output is separate from the main numeric solver.

**6. QR graph handoff** — The fx-991CW provides QR-code services for graph/data visualization. NovaCalc substitutes its own offline function plot, not a genuine Casio QR flow.

**7. Spreadsheet and STAT command details** — Although tables and core calculations work, row operations, scrolling shortcuts, clipboard logic, original spreadsheet visual format, some advanced distribution/regression outputs, and displayed result order are not fully firmware-identical.

**8. Full historical replay/UNDO and persistence** — Basic expression history and stored registers exist, but every physical replay edit, per-app history retention rule and UNDO action is not replicated.

**9. CW system settings** — The phone app cannot precisely reproduce hardware contrast, MultiLine Font, physical auto power-off, LCD QR settings and key scan. NovaCalc has its own sound, vibration and style settings.

**10. Accessibility and ergonomics** — The drawn Canvas keys do not have individual native accessibility focus. There is a separate native-button accessibility surface. Static keypad layout checks do not establish legibility or comfortable touch sizes on all phones and foldables.

**11. CASIO's physical 10+2-character and dot-matrix behavior** — NovaCalc uses smartphone rendering and Java evaluation, so display digit widths, small-size line breaking, key bounce, display ghosting and specific performance constraints differ.

**12. Non-original extensions** — Degree 5–8 polynomial roots, 4-unknown systems in the ES profile, offline graphing, certain additional matrix operations, and general app styling are NovaCalc additions and are intentionally not physical calculator parity features.

## Manual references

- Casio fx-991CW / fx-570CW manual: https://support.casio.com/global/en/calc/manual/fx-570CW_991CW_en/
- CW Matrix app: https://support.casio.com/global/en/calc/manual/fx-570CW_991CW_en/using_calculator_apps/matrix_calculations.html
- CW Vector app: https://support.casio.com/global/en/calc/manual/fx-570CW_991CW_en/using_calculator_apps/vector_calculations.html
- CW SETTINGS: https://support.casio.com/global/en/calc/manual/fx-570CW_991CW_en/calculator_apps_and_menus/using_the_settings_menu.html
- Casio fx-991ES PLUS Matrix: https://support.casio.com/global/en/calc/manual/fx-570ESPLUS_991ESPLUS_en/using_calculation_modes/matrix.html
- Casio fx-991ES PLUS Statistics: https://support.casio.com/global/en/calc/manual/fx-570ESPLUS_991ESPLUS_en/using_calculation_modes/stat.html

## Evidence limits

JVM tests verify pure Java engine methods, coefficient-grid state and catalog data. Android signatures compiled against minimal API stubs and virtual keypad bounds were inspected. A full Gradle/Android SDK build, device installation, screenshot comparison and automated touchscreen test were not run in this environment. Don't report v1.7 as a build-verified or pixel-perfect replica until those checks pass.
