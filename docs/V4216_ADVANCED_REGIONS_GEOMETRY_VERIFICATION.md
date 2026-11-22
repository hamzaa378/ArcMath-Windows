# v4.21.6 Advanced regions and geometry (source preview)

## Baseline and scope

Built incrementally from `ArcMath_Studio_Android_v4_21_5_Source_PREDEVICE.zip`, not from a reconstructed application. Preserve the v4.21.5 source as rollback. `app/build.gradle` has `versionCode 42106`, `versionName 4.21.6`, `minSdk 26`, `targetSdk 36`, `compileSdk 36`, and provisional `app.arcmath.studio` application ID. These are **source settings**, not a verified Play submission. All changes are limited to Advanced graphing, display of its result and graph menus; existing four physical-style profiles retain independent calculation paths.

## Added implementation

1. **Arbitrary two-variable inequality regions.** Two independent sampled masks (48×48 cells each), each with `F(x,y) < 0`, `<= 0`, `> 0`, or `>= 0`, or a two-predicate combination using **AND / OR**. Comparator selection is a native calculator menu; expressions use the existing AST input form. The graph renderer draws region masks using merged horizontal rectangles, without expression evaluation on the Android Canvas drawing thread. The mask is sampled at cell centers; the visible edge is approximate, NOT pixel-perfect or exact symbolic boundary geometry. Undefined complex/non-finite values are excluded, not filled.
2. **Versioned NCG5 snapshots.** Persist region expressions, comparisons and combinations. NCG1–NCG4 still restore. Loading is transactional in MainActivity. v4.21.6 maps region pixels to the mathematical Y coordinates even when equal-axis display changes the vertical viewport; areas outside the sampled Y window remain unshaded until the workspace Y window is changed.
3. **Parametric/polar arc length.** Two-resolution polygonal midpoint-integrated length with finite-domain and discontinuity safeguards. Default input range is now the selected curve's real parameter domain, not a hard-coded 0..1.
4. **Parametric/polar tangent.** Reports (x,y), dx/dt, dy/dt, and slope dy/dx; a vertical tangent is shown as x=constant. Rejects stationary or undefined tangent estimates. Default parameter is the curve midpoint.
5. **Implicit contour topology correction.** Marching squares checks the four-edge saddle ambiguity, choosing paired branches based on the bilinear center rather than connecting arbitrary edge order. It excludes zero-length segments and the constant-zero plateau. Contours remain bounded 2D grid approximations; tangent contour contacts without a sign change can still be missed.
6. **Touching roots.** Root/intersection analysis now additionally refines local |F| minima to detect many even-multiplicity zeros (e.g., `(x-.317)^2`) while rejecting nonzero minima. This is numeric convergence, not an exact proof of roots smaller than rounding tolerance.
7. **Compiled AST cache (Advanced graph only).** Scans and region samples reuse up to 24 parsed expressions in memory. Formulas still use the existing `MathIODocument`/`MathIOEvaluator` grammar; no independent calculator parser was introduced.

The six new graph options **43–48 (zero-indexed)** are appended after the previous 43 options. No existing option index was repurposed. The Advanced UI offers 2D inequality, AND, OR, region management, parametric/polar length, and parametric/polar tangent.

## Results verified in this workspace

- `bash scripts/test_v4216_focus.sh`: full v4.21.4/v4.21.5 focused chain plus 373 new math/region/geometry/contour/root assertions and 25 new production graph UI/dispatch assertions. Exact stdout can be regenerated. Source UI compiled with Android Java signature stubs, **not** Android SDK.
- Previously completed `scripts/test_enhanced_crash_safety.sh` source suite passed including 10,960 randomized real key dispatch actions, Base-N tests and commercial review tests. The printed `injected rendering fault` exceptions belong to intentional safety-test fault injection and are expected.
- A broader `scripts/test_engine.sh` run passed many historical suites through the v4.5 AST checks but did **not** complete within the execution time limit. A separate `scripts/test_ui_paths.sh` run passed recorded suites through the v4.21.4 focused UI audit, but also did **not** complete before the execution time limit. Therefore **neither full historical suite is claimed complete**.

## Reproduction

In a clean terminal, extract the ZIP to any directory. On Linux/macOS with Java 17+ installed:

```bash
cd ArcMath_Studio_Android_v4_21_6_Advanced_Regions_Geometry_Source_PREDEVICE
bash scripts/test_v4216_focus.sh
bash scripts/test_enhanced_crash_safety.sh
```

On Windows in a fresh PowerShell terminal (requires installed JDK 17 and Android SDK for the *native* build, if requested):

```powershell
Set-Location "$env:USERPROFILE\Downloads"
Expand-Archive -LiteralPath '.\ArcMath_Studio_Android_v4_21_6_Advanced_Regions_Geometry_Source_PREDEVICE.zip' -DestinationPath '.\ArcMath_4216' -Force
Set-Location '.\ArcMath_4216\ArcMath_Studio_Android_v4_21_6_Advanced_Regions_Geometry_Source_PREDEVICE'
powershell -NoProfile -ExecutionPolicy Bypass -File '.\scripts\test_v4216_focus.ps1'
powershell -NoProfile -ExecutionPolicy Bypass -File '.\scripts\build_windows.ps1'
```

**Pre-device gate:** Native APK Gradle build NOT performed in this environment (Android SDK API 36 unavailable). No Android emulator, physical device acceptance, Google Play review, commercial-grade UX proof, or trademark clearance has occurred. Run landscape/portrait, low-memory, accessibility, graphics performance and Android 8–16 tests, plus external Play/store/IP clearance before publishing.

## Remaining advanced graphing gaps

Fully adaptive/stitch-connected implicit contours, symbolic inequality boundary rendering, exact boundary openness visualization, multi-region boolean nesting, 3D surfaces, interactive geometry constructions, deeper linked table/graph editing, CAS, and physical-device graph responsiveness remain unfinished. Do not mark them complete merely because menu paths or numerical primitives exist.

## Compatibility change

The *public-facing app identity* remains the provisional ArcMath Studio, with Android `applicationId app.arcmath.studio`. Existing installations under `com.novacalc.app` cannot be directly updated with this ID, so plan install/migration accordingly. Manufacturer model name and proprietary artwork clearance has not been certified.
