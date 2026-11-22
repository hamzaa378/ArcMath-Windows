# NovaCalc v3.0 consolidated source release

**Starting point:** User-provided v2.5 source. The source and tests were preserved; prior v2.5 `app-debug.apk` is intentionally excluded because it is not a v3.0 binary.

## Integrated v3.0 changes

1. **Bigger usable LCD** on both ES and CW portrait profiles: the top bezel/header was condensed; the LCD's virtual height increased from 133 (132..265) to 182 (80..262) units, or about **37%**. Navigation pad and physical keypad rectangles remain in the original app positions.
2. **More live rows:** a portrait LCD now shows **6 rows instead of 4** in the TABLE, statistics, spreadsheet, distribution and Math Box editors when enough data exists. Equation/matrix grids scroll within their LCD viewport rather than drawing their entire contents across the bottom. Menus and multi-result screens use dynamic row capacities as well.
3. **Touch parity within the app:** tap mapping and first-visible-row logic share the same row dimensions as the renderer. The spreadsheet preview now generates the exact visible-row count. This fixes the common situation where a drawn row did not correspond to a tappable row.
4. **More readable UI:** result text and general expression text enlarged; HOME icon and caption rows enlarged; table and statistics values increased where width permits.
5. **Original-device key routes take precedence:** ES SHIFT+× inserts nPr; ES SHIFT+÷ inserts nCr; `xʸ` remains the physical power key; long-press × and SHIFT+× power shortcuts have been retired. The fictional CW STYLE top-key legend has been removed; switch calculator profiles via NovaCalc system options.
6. **Preserved the v2.5 implementations** of numerical/symbolic-limited MathIO, real/complex calculations, polynomial extrema, Statistics, Spreadsheet, TABLE, Base-N, Distribution, Equation, Matrix, Vector, Ratio and Math Box.
7. **New checks:** v3.0 physical-route Java regression tests and static source contracts for multi-row rendering, selection, physical-key mappings, native app navigation and APK version.

## Remaining limitations and what they mean

- A *complete* editable two-dimensional MathIO AST with identical natural input cursor behavior is not implemented. Some nested templates remain string-backed.
- Casio's original QR graph handoff and proprietary encoding are not implemented; the offline plot is a separate NovaCalc extension.
- Exact firmware output for π/surds/irrational expressions, rounding, error precedence, menus and internal numerical precision is not guaranteed. Numerical methods use Java and may produce different intermediate values.
- Many SHIFT/ALPHA legends, context menus, SETTINGS/TOOLS submenus and keys remain insufficiently verified against a physical fx-991ES and original fx-991CW. Physical parity requires comprehensive golden traces and device screenshots.
- The visual artwork is an original reinterpretation rather than identical product artwork. Enlarged LCD area is intentionally not the real hardware's literal proportions.
- The implementation has no full native TalkBack virtual key nodes in the Canvas. The pre-existing accessible keypad fallback remains available.
- This release preserves additional NovaCalc mathematical operations that are not physically present on the original ES/CW. Do not misidentify an extension path as a real calculator path.

## Verification boundary

In the current source environment, 2,290 Java assertions passed (the 2,261 retained checks plus 29 physical-route assertions). Android UI Java compilation against Android API stubs passed, along with static layout/path scripts. A successful Android Gradle `assembleDebug`, APK installation, device interaction and pixel-by-pixel comparison were not established here. Read `docs/V30_DEVICE_ACCEPTANCE.md` for the stop-ship checklist.
