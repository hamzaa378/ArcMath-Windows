# NovaCalc v4.18.1 — verified change log

## Fixed in source

1. CW LCD top status row now uses SHIFT `S`, a geometric MathIO symbol, angle unit `D`/`R`/`G`, FIX/SCI flags, `E` engineering-symbol flag, `i`/`∠` complex-result flag, and calculation-history arrows. The status is driven from MainActivity's persistent settings and refreshes across CW applications. Base-N displays its active radix below the status row.
2. CW artwork updates include filled fraction slots, filled mixed-fraction shift legend, root input slot, square/power template slots, a vector SHIFT arrow, two-piece CATALOG icon, the printed `FORMAT` cap label, and a revised Equation HOME icon. These are original Canvas vector primitives, not a copied or distributed manufacturer asset.
3. The CW FIX setting now rejects 10 places (0–9 accepted), while SCI still accepts up to 10 significant figures. Spreadsheet cell-address null input raises an IllegalArgumentException.
4. `V417PowerCombinatoricsModesUiTest` was updated to check the *correct* FORMAT word rather than the old, invented F/menu-bars pictogram.

## Executed checks (final source)

- `bash scripts/test_engine.sh` — PASS, including **36 new invalid/boundary assertions** in `V4181InvalidBoundaryTest`.
- `bash scripts/test_ui_paths.sh` — PASS, including **44 new status/art assertions** in `V4181CwStatusAndKeyArtworkUiTest` and **4,180 inherited onKey replays**.
- `bash scripts/check_android_sources_with_stubs.sh` — PASS. Not an Android SDK build.
- All 11 `scripts/check_*.py` source checks — PASS, including portrait/landscape keypad geometry and no-legacy-parser checks.
- `minSdk` 26, `compileSdk/targetSdk` 35. AST mathematical implementation preserved.

## Not tested; limitations

- No Android SDK installed: **native Gradle APK build and Android 8 device execution were not performed**.
- No pixel screenshot comparator, original Casio firmware, or physical CW device in this environment: vector icons may still differ in micro-alignment, contrast, precise glyph contours and key label positions. CW HOME/Equation/Spreadsheet glyphs still need side-by-side visual acceptance.
- The invalid/boundary suite covers representative constraints, not all mathematical domains, input sequences or possible error conditions.
- This is a targeted Android v4.18.1 update, not the Windows/Linux desktop port. The planned desktop milestones remain v4.19–v4.22.

## Physical-reference check

Use Casio's original fx-570CW/fx-991CW manual rather than the newer CW+ variant:
https://support.casio.com/global/en/calc/manual/fx-570CW_991CW_en/
Verify the status bar in DEG/RAD/GRAD, FIX/SCI, engineer symbol On/Off, Complex rectangular/polar, MathI/LineI and after SHIFT. Compare physical primary and shifted markings for fractions, mixed fractions, x², power templates, root, FORMAT, SHIFT and CATALOG. Then inspect initial and nested HOME app screens and their return/navigation paths in both portrait and landscape.
