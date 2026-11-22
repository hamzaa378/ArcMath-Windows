# NovaCalc Enhanced — graphical-calculator expansion plan (not implemented)

**Decision:** Defer all new graphical-calculator functionality until an Android Enhanced implementation has passed acceptance tests. Then port the accepted *same workflows* to Windows and Linux. The authentic fx-991ES and fx-991CW profiles retain their existing hardware-style menus and limits. iOS/macOS are postponed.

**Current stable basis:** Android v4.18.3 (reference), desktop v4.23.4 (corrective parity work). This document is a design/acceptance plan, **not a feature delivery**. No graphing engine, new parser, plotting feature, or Enhanced graphics code was added under this plan.

## 1. Architecture and isolation

- **Math:** Continue using NovaCalc's existing AST expression evaluator. Do not create a second parser or silently change its formula semantics. Graph sampling calls a pure read-only evaluator with scoped x/y/t/θ bindings; do not mutate user memory or `Ans` until the user explicitly stores a result.
- **Feature gate:** Only `CalculatorProfile.ENHANCED` may display the added graph application and its submenus. ES remains 8 modes and CW remains 13 apps. A graph extension must appear under `Enhanced Tools`, not as a fourteenth authentic CW app.
- **Core interfaces:** Plan a pure-Java `GraphRequest` (expression(s), coordinate system, variable bindings, domains, sampling policy), `GraphSeries`/`GraphScene` result model, and `GraphAnalysis` (roots, intersections, extrema, derivatives, integrals). Reuse existing GraphMath where possible, extending it only in the Android-first phase after separate regression snapshots.
- **View:** Android renderer and touch/key controller are the reference. Later Windows and Linux draw the same scene state with Java2D/JavaFX; screens do not directly compute values or invent separate formulas.
- **Context:** Maintain profile-isolated graph session history, precision controls, angle units, domain failures and numerical warnings. Saving graphs is an Enhanced-specific option, never a physical calculator menu mutation.

## 2. Android-first feature increments

| Increment | Proposed Enhanced functions | Required on Android before desktop work |
|---|---|---|
| G0: Product contract | Screens, key bindings, accessible descriptions, input/return behavior and menu map | Approved key-sequence specification, state chart and test fixtures |
| G1: 2D plots | Multiple y=f(x) curves, x/y windows, auto-fit, pan, zoom, show/hide axes, grid and legends | Real Android touch and physical-key control; discontinuity-safe renderer; golden graphs |
| G2: Trace and analysis | Crosshair/trace, numerical roots, intersections, y-intercepts, extrema, tangent/slope, derivative at a point, area under curve | Correct bracketing, convergence, domain/error messaging; numerical tolerance and units tests |
| G3: Extended plot types | Parametric x(t),y(t); polar r(θ); scatter/statistical regression overlay; piecewise functions via supported AST constructs | Per-type screen workflows, undefined-domain handling, graph rendering and saved-session tests |
| G4: Optional advanced visualizations | Inequality shading, coordinate probes, vector arrows, matrix transformations, enhanced function table/graph linkage | Performance and UI review; must not degrade existing statistics/matrix/table modes |
| G5: Stability | Session save/restore, export as image/CSV where useful, accessible navigation, display scaling and memory ceilings | Android device/emulator acceptance across portrait and landscape; package size and regression gates |

These increments are **proposals**, not commitments or implemented functions. G4 items can be deferred without compromising the foundational graph workflow.

## 3. Cross-platform rollout sequence and gates

1. **Freeze baseline:** Preserve the last passing Android v4.18.3 source and the last passing Windows/Linux desktop ZIP. Keep exact hashes and replayable test data.
2. **Android G0–G1:** Implement only in Android Enhanced. Test physical key sequences as well as tap actions; no desktop implementation yet.
3. **Android G2–G5:** Extend with analysis and optional graph types incrementally. Each Android function requires a named command/state path, expected image/series data, numerical tolerance, and failure cases.
4. **Android acceptance gate:** Physical Android / emulator tests, full inherited math/UI suite, graph-specific tests, API 26 compatibility and memory/performance validation must pass. Only *accepted* increments are exported into shared-Java interfaces.
5. **Windows port:** Reuse the accepted shared Java AST and graph models. Port the UI transitions and renderers, then run Android-vs-Windows differential key traces and numeric/scene comparisons. Build/test native Windows executable and both NSIS installation scopes on Windows.
6. **Linux port:** Use exactly the same desktop core and UI workflow, with Linux-specific font/render/packaging checks. Validate portable app and actual installation on supported distro families rather than treating extraction as installation.
7. **Parity sign-off:** Compare each implemented graph command across Android/Windows/Linux: menu hierarchy, cursor movement, settings, traces, numerical results, error handling, long labels, scaled display and persistence. No platform is described as equivalent until all required acceptance criteria have passed.

## 4. Graph-specific tests that must exist before implementation completion

- Analytic reference functions: `x^2`, `sin(x)`, `1/x`, `sqrt(x)`, `log(x)`, high-curvature polynomials, constant/vertical-looking curves, and piecewise inputs supported by the AST.
- Domain and discontinuities: poles, undefined intervals, NaN/Infinity samples, overflow/underflow, removable discontinuities, high oscillation and interpolation gaps **without drawing false connecting lines**.
- Numerical analysis: bracketed vs unbracketed roots, near-tangent roots, multiple intersections, stationary points, flat derivatives, integration bounds and convergence tolerance. Report confidence/accuracy limitations; do not claim symbolic exactness for numeric estimates.
- Plot settings: invalid/reversed X ranges, extreme zoom, repeatable sampling, polar angle-unit changes, user variable isolation, stale-result protection and safe maximum sample/curve counts.
- UX: no modal windows for calculator modes, all operations reachable by physical keys, LCD focus/selection readability, touch hitboxes, return/cancel/undo, screen-reader labels where supported, Android rotation/restoration, Windows HiDPI and Linux font fallback.
- Performance limits: bounded CPU, heap and sampled-point counts; UI remains responsive and cancellable. Set concrete budget thresholds only after Android reference measurements.

## 5. Initial acceptance matrix template

Each feature is tracked with columns: Android action trace, Android numerical fixture, Android rendered reference, shared Java fixture, Windows action trace, Linux action trace, error case, font/scale case, persistence case, build/test evidence, and final parity status. A green unit-test alone is insufficient. Full parity is never inferred from identical menu labels.

## 6. Explicit exclusions for the current v4.23.4 corrective release

- Do not add any new graphical calculation or graph-analysis functions now.
- Do not change the ES/CW physical model inventories.
- Do not modify Android Java source in this Windows/Linux navigation correction.
- Do not start macOS or iOS ports.
