# v4.18.4 LCD and artwork parity audit

## Confirmed faults from v4.18.3
- A Statistics or result-page surface could draw ahead of a newly opened CATALOG/TOOLS menu. In that condition arrow/EXE events could be consumed by the retained result page, leaving an old output in the menu display.
- Some HOME and app-entry paths kept stale result flags and would resurrect an older LCD screen.
- Menu rows and long selected results could cross the fixed bottom footer at enlarged LCD type scale.
- CW HOME app icons used substitute expressions, including x²+1 instead of the original Calculate operation cluster, x²=0/x²>0 instead of xy=0/xy>0, and text stand-ins for Ratio/Math Box. The VARIABLE artwork depended on Unicode double arrow rendering.

## Corrections
- Modal menu and entry render before retained grids/results, with matching dispatcher guards.
- Screens clear inactive presentation flags on HOME and app transitions without touching saved variables or histories.
- Bottom text placement and menu visible-row calculation leave the footer band separate from results.
- Rebuilt the 13 HOME pictograms using Canvas vector strokes following the 991CW user guide: Calculate, Statistics, Distribution, Spreadsheet, Table, Equation, Inequality, Complex, Base-N, Matrix, Vector, Ratio, Math Box.
- VARIABLE icon's bidirectional arrows now use vector strokes rather than font-dependent ↔. Existing physical key behavior is unchanged.

## Test evidence and limits
- `V4184LcdMenuOverlayUiTest`: checks modal/menu result isolation, state/arrow dispatch, HOME transitions and footer clearances at three font sizes for all three profiles.
- `V4184PhysicalIconUiTest`: checks that all 13 HOME icons are rendered, five known wrong glyphs are replaced, key icon strokes are present and VARIABLE no longer uses Unicode fallback.
- Tests observe Java Canvas calls under Android API stubs; **they are not device screenshots**. Physical Casio icons and Android on-device pixels still require side-by-side visual review.
- A native Gradle/Android build and execution on Android 8+ are separate acceptance gates.

Reference: Casio fx-570CW / fx-991CW original English User’s Guide, pages 13 and 17–19.
