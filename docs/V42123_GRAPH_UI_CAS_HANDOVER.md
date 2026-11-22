# ArcMath Studio v4.21.23 — Advanced Graph/CAS/UI handover

## Baseline and preservation

Base archive: `ArcMath_Studio_Android_v4_21_22_C_D_B_Advanced_Engineering_Source_PREDEVICE.zip`.
Last user-confirmed native build: v4.21.19. v4.21.22 native/phone verification was not reported.
Four real-life physical calculator modes: no new functions. Their six protected key/engine components remain byte-identical to v4.21.8.1. Manufacturer-hardware acceptance is deferred by user; consult official manuals and documented examples, then forum anecdotes only as supplemental information.

## Important changes

1. `AdvancedGraphGallery.java`: 32 original graph recipes across Cartesian, implicit conics, polar, parametric, piecewise, 2D inequalities and sequences. Uses existing AST and graph scene pipeline. Add/Replace is transactional and bounded by the 10-plot engine limit. Separate implicit and region limits still apply.
2. `AdvancedSymbolicPlot.java`: exact rational polynomial derivative and antiderivative curves; elementary function derivative graphs through existing symbolic expression-tree code, RAD only. Results are re-evaluated through the production graph AST; no general symbolic integrations or CAS claims.
3. `CalculatorSkin.java`: 12-tile Advanced landing screen with matching portrait and landscape touch geometry; fixed-height graph legend to keep the plot viewport usable when many curves/regions are active, with omitted-legend count; Advanced-specific renderer recovery wording.
4. `MainActivity.java`: native gallery and symbolic plot routes, optional Add vs Replace, error handling that retains previous session, direct Notebook and 3D home actions; correct single-line vs multiline input fields in Advanced lab and CSV editors. Previous Advanced actions and menu indices retained (new items appended).
5. `app/build.gradle`: `versionCode 421230` / `versionName 4.21.23`; minSdk 26, target/compile SDK 36 unchanged.

## Known bounds (not finished)

- This is not "all" possible plots. Vector fields/phase portraits, adaptive implicit surface triangulation, rich 3D material effects, full CAS integration and symbolic equation families are NOT completed by this release.
- 32 examples are independent presets, not 32 new rendering engines; existing graph families are reused.
- Symbolic graph integration is exact only for bounded polynomials (degrees supported by `AdvancedPolynomialCas`). General elementary differentiation works only in radians; reject DEG/GRAD instead of silently providing wrong derivatives.
- The release contains no Android phone screenshots or native APK. Real keyboard, accessibility, soft-input height, landscape density, rendering performance and Graph Gallery dialogs need native phone testing.
- Input/output errors not reproducible from supplied screenshots or log cannot be claimed fixed; tested concrete problems are graph legend crowding, form field line types, source-routed dialog validation and screen hit geometry.

## Verification

Run `bash scripts/test_v42123_focus.sh --inherited` on Linux with JDK 17+ or `powershell -NoProfile -ExecutionPolicy Bypass -File .\scripts\test_v42123_focus.ps1 -IncludeInherited` on Windows.
New tests are `V42123GraphMathTest` and `V42123AdvancedUiTest`. Other selected inherited mathematical, UI and physical-mode integrity tests are included. Manifest verification uses `verify_v42123_manifest.py`; never run `verify_v42122_manifest.py` against changed v4.21.23 source (it is historical evidence).
Run `scripts/build_windows.ps1 -IncludeInherited` with JDK 17 and Android SDK Platform 36 for an owner native APK build.

## Acceptance to run on Android

- Portrait/landscape Advanced home: tap all 12 tiles; verify useful readable labels, no overlap, scroll and back behavior.
- Native gallery: apply each family, test Add/Replace, 10-function capacity failure, restore original after Cancel or error; verify implicit/region limits.
- Symbolic: `x^3-3*x` derivative values at x=2 and `2*x` antiderivative at x=3, and `sin(x)` derivative in RAD; DEG must reject this derivative plot.
- 10-plot graph canvas: toolbar stays visible and trace/pan hit areas align with visible chart. Check plot legend overflow count and curve colors.
- Graph/Data/CAS/3D input dialogs: invalid expressions retain editable inputs and original workspace; multiline CSV input is not crushed to one line; Copy Result only after calculation.
- Load old NCG and AWS workspace versions; verify recoverability, statistics live formulas, and all four real-world calculator modes have unchanged functions.
- Performance on Android 8, current Android, small portrait and landscape phones is unverified; measure rather than infer.

## Next release priorities

Responsive Android-native layout beyond Canvas, split view resizing, better gesture zoom, editable graph row inventory and accessible input/error fields, symbolic algebra beyond polynomials and more expressive 3D.
