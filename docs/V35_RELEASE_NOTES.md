# NovaCalc v3.5 — CW MathIO, Undo and display-control parity

This is an incremental **source-code** update to v3.4, targeting the **original** fx-991CW and original fx-991ES profiles. The official QR handoff remains deliberately excluded. The app is independently implemented, not affiliated with Casio, and no claim of exact firmware, UI, or feature parity is made.

## Verified source changes

1. **MathI template escape:** For the CW profile, `SHIFT → LEFT/RIGHT` now jumps before/after the innermost mixed-number, integral or summation template, rather than accidentally executing an unrelated unshifted key. Ordinary arrows still traverse the template's slots. The structural index is rebuilt after each edit, so nested templates are handled without retaining stale offsets.
2. **MathI INS vs LineI overwrite:** In MathI, `SHIFT → DEL (INS)` now flags an argument-insertion operation; pressing the square-root key wraps the immediately preceding complete argument, including stacked fractions. Example: `1+(7)/(6)` becomes `1+sqrt((7)/(6))` if INS and √ are pressed at the end. An empty argument opens the usual root template. In *LineI*, `SHIFT → DEL` continues to toggle overwrite/insert; switching back to MathI clears overwrite. General MathI INS for arbitrary function templates and selection boundaries remains **partial**.
3. **Calculate TOOLS Undo/Redo:** The CW Calculate screen offers one `TOOLS → Undo` entry. Selecting it again directly after Undo performs Redo, as documented. Previous experimental CALC/SOLVE/plot commands are still available under a clearly labelled `NovaCalc extensions` child menu, not incorrectly presented as native tools.
4. **Contrast editor:** The CW route `SETTINGS → System Settings → Contrast` now opens an LCD arrow-adjustment screen. LEFT/RIGHT change contrast in one-step increments, EXE/OK confirms and persists; BACK/AC/HOME cancels and restores the previous value. This replaces a fabricated menu of five contrast presets. The visual contrast graphic is NovaCalc's own, not an exact Casio pixel rendering.
5. **SHIFT safety:** A key with no mapped shifted operation no longer silently executes its ordinary function. SHIFT state is cleared and calculation input remains unchanged. The separately verified ES SHIFT mappings, e.g., nPr/nCr, remain intact.
6. **Excluded QR:** SHIFT QR no longer presents a nonfunctional "real QR handoff" menu. It displays the optional offline-plot extension explicitly as a NovaCalc feature.

## Verification performed

- 2,772 retained Java math assertions: **passed**.
- 15 new structural MathIO tests: **passed**.
- 3,187 production key-path UI assertions, including 2,982 replayed actual `MainActivity.onKey` traces: **passed**.
- 17 new direct MainActivity SHIFT, Undo/Redo, MathI/LineI, contrast tests: **passed**.
- Android UI source compilation against **minimal Android API test stubs: passed**.
- Four keypad layouts tested against 14 modeled viewport sizes, static collision/hitbox checks: **passed**.
- Earlier integration contracts (v3.0–v3.3) refreshed only for the incremented version number and explicit QR exclusion; substantive checks retained: **passed**.
- Original physical device, actual Android APK build/install, touch/gestures, TalkBack and screen-by-screen firmware comparison: **NOT performed**. No v3.5 APK is included.

The UI route enumeration is **bounded by depth and app-state seeds**, not all possible numeric inputs, OS events or real calculator key sequences. Assertions are not a guarantee of 1:1 behavior.

## Selected original-CW source references

- https://support.casio.com/global/en/calc/manual/fx-570CW_991CW_en/inputting_expressions_and_values/inputting_an_expression_using_natural_textbook_format.html
- https://support.casio.com/global/en/calc/manual/fx-570CW_991CW_en/calculator_apps_and_menus/using_the_tools_menu.html
- https://support.casio.com/global/en/calc/manual/fx-570CW_991CW_en/before_using_the_calculator/getting_started.html
- https://support.casio.com/global/en/calc/manual/fx-570CW_991CW_en/calculator_apps_and_menus/using_the_settings_menu.html
- Original ES: https://www.casio.com/content/dam/casio/global/support/manuals/calculators/pdf/004-en/f/fx-115ES_991ES_EN.pdf

## Outstanding high-impact non-QR gaps

- Full MathI AST/slot/subtree editing and generic INS argument capture for every built-in mathematical template.
- More exhaustive physical reference-device comparison of menu entries, labels and key timing across both original profiles and calculation contexts.
- Full symbolic normalization, exact surd/π rules, numerical error/rounding equivalence and physical error-position navigation.
- Accessible focus nodes for independently drawn keypad keys, haptic and multi-touch behavior, visual pixel comparison of symbols and HOME icons, landscape/tablet font tuning.
- Some app-specific CATALOG/FORMAT/TOOLS transitions, statistics and matrix/vector result screens, and physical state-retention edge cases.

## Build

Extract this ZIP into a new directory on Windows. Install JDK 17 (17–22 compatible) and Android SDK Platform 35. Run:

```powershell
powershell.exe -ExecutionPolicy Bypass -File .\scripts\build_windows.ps1
```

This script runs the math and UI source tests before attempting Android Gradle `assembleDebug`. Only describe an APK as build-verified after actual native Gradle success, and as device-verified after installation and interaction tests.
