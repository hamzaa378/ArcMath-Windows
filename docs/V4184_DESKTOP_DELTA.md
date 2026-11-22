# Desktop-port handoff: Android v4.18.3 → v4.18.4

Use v4.18.4, not v4.18.3, as the upstream Android visual-controller baseline for the planned v4.19–v4.22 desktop port.

1. When presenting a menu, make it the only active visual and event layer; do not let a retained Statistics result, Distribution grid or paginated answer handle arrow/EXE. These are controller-level rules and should be shared on JavaFX desktop.
2. HOME and app transitions must clear transient presentation flags (old menu, result paging, grid, form, modal) without deleting stored variables or historical calculations.
3. Reserve a distinct LCD footer band and calculate visible menu rows from the available height. Test all font scale choices to prevent truncated last rows and output overlap.
4. Port all 13 redrawn CW HOME pictograms and VARIABLE arrow artwork as scale-independent geometry, not Unicode or emoji. The original assets are Canvas strokes and can be expressed as JavaFX Paths/shapes.
5. Preserve the distinct ES, CW, and CW Enhanced profiles and their existing behaviors; changes are presentation-layer only and the AST is unchanged.
6. Bring both v4.18.4 regression suites to the desktop source and add native font/DPI screenshot checks on Windows and Linux. Source tests are not a substitute for real builds.

Files affected: `CalculatorSkin.java`, `MainActivity.java`, `V4184LcdMenuOverlayUiTest.java`, `V4184PhysicalIconUiTest.java`, tests and Windows run scripts, project version/README.
