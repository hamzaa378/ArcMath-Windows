# ArcMath Studio v4.21.18 — Development / continuation handover

## Proven baseline and release gates

- Based on complete v4.21.17 Five Labs source ZIP. Preserve that source and the user's last reported verified APK (v4.21.9). Do not treat this new source as an installed or native-verified release.
- Java 17, Gradle 8.11.1, Android Gradle Plugin 8.10.1; minSdk 26 (Android 8), compile/target 36, applicationId `app.arcmath.studio`; Java package remains `com.novacalc.app` internally.
- All additions live behind the Advanced-only profile guard. None of the historical six protected physical calculator source files was edited.

## New files and responsibilities

| File | Function |
|---|---|
| `math/AdvancedRegressionDiagnostics.java` | 1–5 degree polynomial regression diagnostics, stable orthonormal-design leverage, residuals, adjusted R2, SSE/RMSE, AIC/BIC, Cook's influence, analytical leave-one-out PRESS and conditional prediction intervals; row-level CSV |
| `math/AdvancedStatisticalExtensions.java` | Pearson and Spearman correlation, approximate tests/Fisher intervals, one-proportion z test and Wilson 95% confidence interval, seeded percentile-bootstrap median |
| `math/AdvancedSurfaceContours.java` | Top-down marching-squares level segments from the existing 3D grid, gap/discontinuity conservative exclusions, saddle decider, up to eight custom levels; CSV export |
| `math/AdvancedSurfaceMeasure.java` | Bounded numerical midpoint integrals of z, positive/negative/absolute volume, approximate surface area and domain coverage |
| `ui/AdvancedContourCanvas.java` | Top-down native 2D contour chart with touch coordinate inspection |
| `ui/AdvancedResidualCanvas.java` | Native residual-vs-fitted chart; touch row inspection, Cook's D threshold visualization |
| `math/AdvancedInferenceLab.java` | Appended lognormal and Weibull PDF/CDF/quantiles (existing nine enum ordinals unchanged) |
| `MainActivity.java` | Native Advanced-only one-screen forms for diagnostic, inference, 3D contour and integration tools. Existing Advanced workspace indices 0–22 and other four calculator profiles preserved |
| `engine-tests/V42118AdvancedDiagnosticsTest.java` | Numerical correctness, cross-check PRESS against independent leave-one-out refits, statistical known values, contour plane/ring/pole, 3D integral and invalid input |
| `engine-tests/V42118AdvancedUiTest.java` | Native stub Canvas rendering, Advanced-only navigation, guard and state isolation |

## Usage

- Advanced Studio → Integrated Advanced Workspace → Statistical Inference: Pearson, Spearman, one-proportion z/Wilson and bootstrap median appear after existing five tests.
- Advanced Studio → Integrated Advanced Workspace → Regression Models → Polynomial diagnostic lab: enter x,y, polynomial degree 1–5, target prediction coordinate and interval confidence, then view residual plot or copy CSV.
- Advanced Studio → 3D Surface → 3D contour map / level curves: five automatic levels or 1–8 custom heights; touch contour view or copy segment CSV.
- Advanced Studio → 3D Surface → 3D surface integral / area / volume: enter quadrature grid subdivisions 8–65 and review signed, positive, negative and absolute integrated volumes, approximate surface area, coverage and mean height.
- Advanced Studio → Distributions & Graphs: appended Lognormal and Weibull families; parameters in the forms are log mean/SD and shape/scale respectively.

## Verification / commands

- Source: `bash scripts/test_v42118_focus.sh --with-inherited` (Linux, Java 17, Python 3) or `powershell -NoProfile -ExecutionPolicy Bypass -File .\scripts\test_v42118_focus.ps1 -IncludeInherited` (Windows, Java 17; Python 3 advised).
- Native APK on Windows: `$env:ANDROID_HOME="$env:LOCALAPPDATA\Android\Sdk"; powershell -NoProfile -ExecutionPolicy Bypass -File .\scripts\run_gradle.ps1 assembleDebug` from extracted root with SDK Platform 36.
- Current archive verify `python scripts/verify_v42118_manifest.py` only. **Do not run old v4.21.17 archive manifest verification on v4.21.18 source**.

## Accuracy and domain constraints

- Statistical tests are inferential approximations and do not independently check study-design assumptions; bootstrap percentile intervals can be biased for small samples; correlation p-values require appropriate sampling and assumptions.
- Regression prediction intervals assume independent constant-variance Gaussian errors, fixed degree and a full-rank predictor design; leverage near one is rejected for unstable leave-one-out evaluation. Models do not imply causal relationships.
- 3D contour lines are marching-squares approximations sampled on the existing 3D grid. Invalid or disconnected grid cells are omitted; ambiguous saddle cells use a center sign choice. They do not establish exact topology or certified domains.
- 3D surface area and integral use bounded midpoint sampling and may undercount near unrepresented discontinuities. Compare increasingly fine grids; results are not precision guaranteed.
- No new symbolic CAS families, geometry constraint persistence, large-data statistical tests, or GPU 3D acceleration are claimed here.

## Remaining work

- Complete, separately verified native APK and phone tests, including tap/drag responsiveness, keyboard entry, rotation and Android 8/16 behavior.
- Full historical regression suite, not only selected inherited focused tests.
- Continuously enforced geometric constraints, full CAS assumptions/integration, robust adaptive surface integration and large-scale statistical modeling.
- Gradle/device release hardening, full manufacturer-artwork audit and intellectual property clearance before any Play Store publication.
