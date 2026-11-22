# ArcMath Studio Android v4.21.5 — implementation and verification

## Provenance
Derived from the user-provided `NovaCalc_Android_v4_21_4_Enhanced_Inequality_Piecewise_Dataset_Source_PREDEVICE(1).zip`. The v4.21.4 source was not edited in-place. This archive is the v4.21.5 **source-only / pre-device candidate**. No signed APK, Android App Bundle, Android SDK compile, or device acceptance is included.

## Android build and branding
- Provisional storefront identity: **ArcMath Studio**; internal Java package remains `com.novacalc.app` for source, API and preference compatibility. Launch application ID changes to `app.arcmath.studio`, so this is a *separate installation*. Do not assume old app preferences or saved workspaces migrate to it.
- Five visible modes: Scientific Classic, Scientific Menu, ArcMath Advanced, Business Review, Business Compact. Legacy internal mode IDs (`ES`,`CW`,`ENHANCED`,`DJ-120D`,`MJ-12D`) are intentionally unchanged to retain routing/persistence/test contracts.
- New original geometric launcher icon replaces old launcher PNGs. Some inherited physical-style keypad artwork and interactions still require an independent lookalike/IP compliance audit, even though visible brand text changed. No trademark clearance has been performed for ArcMath Studio.
- `minSdk 26`, `targetSdk 36`, `compileSdk 36`; AGP 8.10.1, Gradle 8.11.1, JDK 17. Install Android SDK Platform 36. API 26 compatibility is a declared minimum, **not** an acceptance proof.

## Added Advanced-only functionality
1. `EnhancedRegression`: linear, quadratic, cubic, exponential, logarithmic, power least-squares models with domain/conditioning guards, R² and prediction. Original linear-series display behavior retained for v4.21.3 test compatibility. The user selects the new regression model through Advanced Graph OPTIONS. A selected non-linear model appears as an overlay.
2. Numerical arc length, unsigned area between two ordinary y=f(x) functions, tangent and normal equations at the trace point; guarded Simpson convergence/domain testing.
3. Implicit zero contour `F(x,y)=0`, using marching squares with bounded 52×52 grid through the existing `Expression` AST, no duplicate parser. Undefined cells leave gaps. At most two such plots within the four-plot ceiling. This contouring does not include adaptive topology resolution at singularities.
4. Explicit and first-order recursive sequence plots: expressions in `n` and, for recurrence, `a` (previous term). Up to two series/100 terms each; table and Canvas markers. Expression evaluation uses the original AST and a private variable binding scope.
5. Four named immutable active-XY dataset snapshots, including save, activate and delete. Maximum 64 observations per dataset, inherited from v4.21.4.
6. Distinct histogram, box-and-whisker, regression-residual and normal-Q-Q views of the active Y dataset, with a return-to-XY option. These are plot views, not a complete statistical inference environment.
7. NCG4 saved-workspace encoding persists regression choice, implicit expressions, sequence settings, named datasets and selected statistical plot mode. NCG1/NCG2/NCG3 load paths are preserved. Snapshot restore is transactional (build candidate first, validate, swap only on success); invalid input is rejected.

## Verification run
- `bash scripts/test_v4214_focus.sh`: PASS, 74 graph + 44 scatter + 25 inherited production graph UI + 18 scatter UI + 114 physical-mode acceptance assertions, and Android-source Java compilation against test stubs.
- `V4215AdvancedNumericalTest`: PASS, **277** numerical and NCG4 assertions including comparisons against analytic functions.
- `V4215AdvancedUiTest`: PASS, **16** production UI dispatch, menu, graph-save and cross-mode isolation assertions under Android stubs.
- `bash scripts/test_engine.sh`: broad historical test run began and passed numerous suites through v4.20.6, but **did not complete** in this environment. Do not label full historical engine regression PASS.
- `bash scripts/test_ui_paths.sh`: the broad UI run reached historical v4.15 tests and stopped at a branding-dependent assertion after the earlier name changed. The corresponding test expectations were updated, but full historical UI suite was **not rerun to completion**. Do not label full historical UI regression PASS.
- No Android SDK / native Gradle APK built here; no emulator, Android 8 device, Android 16 device, portrait/landscape or physical-key parity acceptance.

## Remaining work / publishing gate
- The user-requested complete graphing-calculator scope is **NOT finished**: adaptive implicit contour robustness, multi-condition 2-variable inequality logic, generalized arbitrary piecewise predicates, advanced polar/parametric intersections, interactive geometry, graph/table synchronized editing, and full numerical analysis UX still need engineering and acceptance testing. Do not advertise complete physical-graphing-calculator parity or CAS.
- Four physical-style modes retain their code and algorithm dispatch, but require independent visual/design review. Manufacturer brand removal alone does not establish freedom from infringement.
- Native `assembleDebug`, `assembleRelease` / Android App Bundle, runtime permission/edge-to-edge tests, app-not-responding profiling, device screenshots, accessibility, resource checks, Play Data safety, trademark clearance, Play listing and signing readiness must be completed before Google Play submission.

## File responsibilities
- `EnhancedGraphWorkspace.java`: real graph, numeric calculus, implicit contours, sequences, datasets, NCG1–4 state.
- `EnhancedRegression.java`: independent regression least-squares engine.
- `EnhancedImplicitContour.java`: deterministic marching-squares sampling.
- `MainActivity.java`: Graph OPTIONS additions and Android UI navigation.
- `CalculatorSkin.java`: Canvas contour, sequence and regression rendering, independent visible profiles.
- `engine-tests/V4215AdvancedNumericalTest.java`: math and persistence checks.
- `engine-tests/V4215AdvancedUiTest.java`: actual MainActivity UI and routing checks via stubs.
- `scripts/test_v4215_focus.sh` / `.ps1`: source test runners; `scripts/build_windows.ps1`: preexisting full native Windows build entry.

## Windows clean-room commands (PowerShell)
```powershell
Set-Location "$env:USERPROFILE\Downloads"
Expand-Archive -LiteralPath '.\ArcMath_Studio_Android_v4_21_5_Source_PREDEVICE.zip' -DestinationPath '.\ArcMath_v4215' -Force
Set-Location '.\ArcMath_v4215\ArcMath_Studio_Android_v4_21_5_Source_PREDEVICE'
powershell -NoProfile -ExecutionPolicy Bypass -File '.\scripts\test_v4215_focus.ps1'
# Install Android Studio SDK Platform 36 first; JDK 17 and network required.
powershell -NoProfile -ExecutionPolicy Bypass -File '.\scripts\build_windows.ps1'
```
Archive root and extraction path must match exactly; Windows native build may take additional setup. Save the complete build log, plus phone-specific test evidence, before promoting this candidate.
