# fx-991ES vs original fx-991CW physical workflows

Use original manuals, not fx-991ES PLUS/PLUS-2 nor fx-991CW+UK variants, when evaluating strict model parity. This table is an audit of known key routes, not a certification of all functions.

| Operation | Original fx-991ES | Original fx-991CW | v3.0 status |
|---|---|---|---|
| General calculations | MODE → 1 COMP | HOME → Calculate → OK | Works; per-device screen details partial |
| Statistics | MODE → 3 STAT, select type | HOME → Statistics → OK, select type | Implemented; some result menu orders differ |
| TABLE | MODE → 7 TABLE; f(x) → Start → End → Step | HOME → Table → OK, TOOLS → Define f(x)/g(x), Table Range, Table Type | Implemented; exact individual screens/retention incomplete |
| Equation | MODE → 5 EQN, select form | HOME → Equation → OK, Simul Equation / Polynomial / Solver | Implemented; ES extra types separately labeled, some outputs approximate |
| Complex | MODE → 2 CMPLX | HOME → Complex → OK | Core implemented |
| Matrix | MODE → 6 MATRIX | HOME → Matrix → OK | Core implemented, menu differences remain |
| Vector | MODE → 8 VECTOR | HOME → Vector → OK | Core implemented, menu differences remain |
| Base-N | MODE → 4 BASE-N | HOME → Base-N → OK | Core implemented; signed output edge differences remain |
| Display setup | SHIFT → MODE (SETUP) | SETTINGS → Calc Settings | Supported primary options; second-page details partial |
| Trigonometric inverse | SHIFT → sin/cos/tan | SHIFT → sin/cos/tan | Correct key maps in both |
| Pi | SHIFT → ×10ˣ | SHIFT → 7 | Correct key maps in both |
| Permutations | SHIFT → × (nPr) | CATALOG → Probability → Permutation | ES key corrected; CW CATALOG implementation approximates firmware |
| Combinations | SHIFT → ÷ (nCr) | CATALOG → Probability → Combination | ES key corrected; CW CATALOG implementation approximates firmware |
| Power | `xʸ` key | `xʸ` key | Original key route only; NovaCalc shortcuts removed |
| CW Spreadsheet | Not present | HOME → Spreadsheet → OK | 5×45 model; 6 visible rows on portrait app |
| Function catalog | Physical function keys/SHIFT labels | CATALOG menus, context-specific | Category coverage partial; original ES has no CW-style catalog key |
| QR | Not applicable to original ES | QR key workflow | Proprietary Casio handoff not implemented; offline graph is a NovaCalc extension |

## Accepted native path vs extra function

If a feature exists only in NovaCalc, its menu must clearly say *NovaCalc extra*. Never claim the following are native ES/CW firmware paths: polynomial degrees 5–8, full offline graph plot, extra matrix dimensions, in-app profile-switching. Older docs that describe SHIFT+× as power or long-press × as power refer to an **obsolete v2.3 behavior**, which was retired here to respect physical paths.

## Sources

- Original fx-991ES manual: https://www.casio.com/content/dam/casio/global/support/manuals/calculators/pdf/004-en/f/fx-115ES_991ES_EN.pdf
- Original fx-991CW manual: https://support.casio.com/global/en/calc/manual/fx-570CW_991CW_en/

**Open issues:** exact key-by-key and submenu-by-submenu parity for all profiles requires physical reference-device traces, automated menu-state recording and on-device UI screenshot comparison. Internal source checks cannot certify it.
