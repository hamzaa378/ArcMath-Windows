# NovaCalc v1.3 — Fullscreen physical-key release

## Changed

- Removed the fixed footer of STYLE, APPS, CATALOG, GUIDE, SETUP. All navigation is through the drawn calculator keys.
- Added immersive fullscreen. Replaced aspect-ratio letterboxing with x/y viewport-fill scaling, including hitbox mapping.
- Authored four profile/rotation-specific keypad geometries. ES and CW now use more faithful physical key positions and labels, with distinct backplates and key palettes.
- Moved CW HOME into the LCD with 13 apps across three selectable pages. Arrow/OK/EXE keys and tile taps interact with it.
- Added in-LCD spreadsheet grid with physical-key navigation over 5 columns × 45 rows, plus per-cell edit and TOOLS access to Copy/Fill.
- Added visual Math Box unit circle and sign-chart number line with marked roots/solutions.
- Added an optional **offline** function graph from CW TOOLS. This is an original extension, not a QR handoff.
- Added 44 tests for the graph sampler, bringing math/graph regression checks from 436 to **480**.
- Added geometry collision and viewport-fit checks for ES/CW portrait/landscape across six screen sizes.
- Retained Android 10 API 29 minimum; package ID unchanged; build script still selects JDK 17–22.

## Verified in source environment

- 212 original engine checks, 90 feature checks, 134 CW checks and 44 graph checks passed.
- Java source compilation against Android API signature stubs passed.
- Four keypad geometry configurations and touch mapping invariants passed static checks.
- Full Gradle Android build, emulator installation, actual touch interactions and TalkBack on Android 10+ were **not run** in this environment.

## Known incomplete areas (not claimed complete)

The full textbook-style 2D editable expression editor is missing. The original CW QR-to-graph handoff is not implemented, although an offline graph is. Exact Casio firmware key sequences remain partial; most matrix/vector/equation work still invokes input forms. Spreadsheet cell entry uses a form, and sheet content is session-local. The Canvas keypad lacks independent TalkBack virtual nodes. Some keys may become physically small on very compact displays, even though none are clipped in the geometry checks. The design is an original close **style reference**, not a literal device-branded replica.
