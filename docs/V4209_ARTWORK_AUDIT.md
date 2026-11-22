# NovaCalc Android v4.20.9 — hardware artwork audit and Enhanced workbench redesign

## Scope and reference models
This update starts from **v4.20.8**, retaining its v4.20.7 commercial keypad geometry. Four hardware-style modes were compared with product photographs and original-model manuals. The fifth mode, NovaCalc Enhanced, gets a separate visual identity and retains its existing scientific and graphing functionality. **This is not a claim of pixel-perfect Casio equivalence.** App logo and software chrome intentionally remain NovaCalc.

**Reference models, not Plus editions:**
* Casio original fx-991ES (not fx-991ES PLUS): https://www.casio.com/content/dam/casio/global/support/manuals/calculators/pdf/004-en/f/fx-115ES_991ES_EN.pdf
* Casio fx-991CW: https://www.casio.com/in/scientific-calculators/product.FX-991CW/ and https://support.casio.com/en/manual/004/fx-570CW_991CW_EN.pdf
* Casio DJ-120D: https://www.casio.com/in/basic-calculators/product.DJ-120D/ ; product photo https://www.casio-intl.com/asia/en/calc/products/DJ-120D/
* Casio MJ-12D: https://www.casio.com/in/basic-calculators/product.MJ-12D/1000/

The product photographs ground **nominal key placement and distinct cap colors**. Exact point measurements and device rendering have not been performed.

## Work completed (changes made in this revision)
| Profile | Source-level changes | What remains unverified |
|---|---|---|
| fx-991ES Classic | Key map retained; SHIFT/ALPHA modifier caps made more pill-shaped; REPLAY navigation redrawn as the original round rocker; ES mixed-fraction symbol uses a compact fraction bar rather than three loose text tokens | 2005 original-model key legends, printed gold/pink alignment, cap widths, case/solar panel texture, LCD segment typography and colors on both phones |
| fx-991CW ClassWiz | Existing key geometry, 13 HOME pictograms and original menus retained; FUNCTION pictogram kept large and slanted; CATALOG remains a drawn open book | Exact font-weight, shadow depth, pictogram geometry, navigation wheel, SHIFT legends and actual 4-gray LCD comparisons |
| DJ-120D | Existing six-column grid with GO TO and 000 retained; equals changed from teal to hardware-style dark charcoal; model-specific C/AC and digit colors refined | LCD seven-segment face, physical rounding sliders, top review border, cap dimensions, 150-step indicators, screenshot/layout comparison |
| MJ-12D | Existing grid with no GO TO/000 and 4th-column double-height + retained; equals darkened, C/AC made violet, numeric key color separated from DJ | Actual reviewed LCD flags, dark-key surface/spacing, solar panel, last key-row height and phone-size optical spacing |
| NovaCalc Enhanced | New own navy/teal workbench: bezel, title header, readable tinted LCD, rounded grouped keycaps, distinct digits/operators/execution/clear keys, teal navigation controls; no new physical-only functions or changed key actions | Final typography/screen-reader review, screenshot and large-font/HiDPI acceptance on Android, graph and calculator transitions |

## Fixes inherited from v4.20.8, verified and repaired here
The v4.20.8 source referenced an undeclared `FormSession.tableCellParameters` flag and the minimal Android `Paint` test stub omitted `setTextSkewX()`. These were corrected, allowing production Java sources to compile against the project Android API stubs.

A new inherited-UI regression was then detected: TABLE x-cell editing required two EXE keypresses because it inadvertently used the Distribution's Execute-row logic. This release restores immediate x-cell commit on the first EXE while retaining the LCD-style entry screen. `V410TableSpreadsheetUiTest` now passes.

## Artifact inventory
`docs/V4209_KEY_INVENTORY.csv` contains 330 individual key records, spanning ES/CW portrait and landscape, Enhanced portrait and landscape, and DJ/MJ six-column physical grids. For each key it records action, printed face, SHIFT/ALPHA text, glyph type and logical geometry. **It is a source inventory, not photographic validation**.

## Verification evidence from this environment
- PASS — Java production sources compiled against Android API stubs, including corrected `Paint` method.
- PASS — 810 new Enhanced-theme and physical key-map isolation assertions in portrait and landscape.
- PASS — 53 existing DJ/MJ keypad geometry checks.
- PASS — 58 fx-991CW HOME icon and key artwork checks, 44 CW status/art checks, 68 v4.19.3 scientific display and artwork checks.
- PASS — 500 Base-N renderer/ES legend checks; logged injected rendering exceptions are intentional negative tests.
- PASS — 63 TABLE/Spreadsheet navigation/input checks, including single-EXE commit.
- PASS — 192 ES/CW/Enhanced Ans-continuation assertions, 19 Enhanced graph UI checks, 22 curve UI checks, and 26 commercial held-review checks.
- PASS — commercial 102 manual/edge assertions, 79 parity assertions, 66 review/reset assertions, 76 DISP/input assertions, 94 continuation assertions, 25,000 deterministic key actions, and 39 Enhanced curve geometry assertions.
- INCOMPLETE — full inherited mathematical and UI scripts; both ran through substantial earlier checks but exceeded the local execution time limit. The UI suite had initially exposed the TABLE regression, then its focused test passed after repair. No full-suite pass is claimed for v4.20.9.
- NOT VERIFIED — Android Gradle assembleDebug, Android emulator/phone launch, actual Casio hardware screen and key comparison, and pixel-level image differences.

## Device acceptance checklist (mandatory before claiming hardware artwork accuracy)
1. Build `app-debug.apk` through `scripts/build_windows.ps1` using JDK 17 and Android SDK 35. Record the complete Gradle output and installed versionName 4.20.9.
2. On each of the two phones, open all five modes at normal and enlarged display/font scale, in portrait and landscape.
3. Compare physical fx-991ES (not PLUS), fx-991CW, DJ-120D and MJ-12D against originals or straight-on photographs with identical angle, showing every key and SHIFT legend. Capture side-by-side images.
4. For ES/CW, inspect every row, mixed fractions, power/root symbols, CATALOG/FUNCTION, mode-specific key legends, cursor pad, HOME icons and edge touch targets.
5. For DJ, check the `000`, `GO TO`, double-height `+`, review arrow cluster, clear key colors, review display and rounding selectors. For MJ, check the four-key review row, no DJ-only keys, and fourth-column tall `+`.
6. In TABLE, edit the last x cell with a number and press EXE once. Confirm that a new row is appended and that BACK exits without changing the table.
7. In Distribution, enter small probabilities and confirm selected-value detail never shrinks across scrolling; ensure the readable first digits and horizontal page arrows remain accessible.
8. In Enhanced, inspect the distinct dark-blue title and grouped keys, open Enhanced Tools from the header, launch 2D/polar/parametric plots, switch to CW and ES and verify theme/keys do not leak.
9. Record any remaining glyph/spacing difference as a new failure with device resolution, Android display scale and screenshot; do not mark PASS based only on Java tests.
