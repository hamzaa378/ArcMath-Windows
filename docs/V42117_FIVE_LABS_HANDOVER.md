# ArcMath Studio Android v4.21.17 — Development and Continuation Handover

## Baseline and release status

- Input: `ArcMath_Studio_Android_v4_21_16_Advanced_3D_CAS_Geometry_Sync_Source_PREDEVICE.zip` (561 archive entries).
- Output: full source ZIP v4.21.17, source candidate only. Keep prior sources; **do not overwrite the last user-verified APK**, currently reported as v4.21.9.
- Java 17, Gradle 8.11.1, AGP 8.10.1, minSdk 26, compileSdk/targetSdk 36. Existing Android namespace `com.novacalc.app` is an internal package; public applicationId remains `app.arcmath.studio`.
- No modifications to protected physical calculator engines or their source keymaps; the protected six historical hashes are checked by `scripts/check_v4219_physical_fidelity.py`.

## Feature architecture and source responsibilities

| Source | Role |
|---|---|
| `math/AdvancedImplicit3D.java` | Deterministic grid sampler, marching tetrahedral iso-surface triangles, invalid-domain cell skipping, conservative triangle cap and CSV vertex export |
| `math/AdvancedImplicitProject.java` | Checksum-validated implicit surface project format AIMP1, including expression, window, original variable snapshot and saved camera; three slots in Advanced user preferences |
| `ui/AdvancedImplicitCanvas.java` | Touch-rotatable/tileable 3D shaded triangle rendering, with zoom controls; painter sorting approximates occlusion |
| `ui/AdvancedSurfaceCanvas.java` | Existing explicit 3D projector extended with shaded triangle rendering and three selectable display styles (shading/wire/combined) |
| `math/AdvancedGeometryConstraints.java` | Batch multi-constraint nonlinear solve using finite-difference Gauss-Newton/Levenberg-Marquardt, cloned scene validation, and transactional failure semantics |
| `math/AdvancedCasExpansion.java` | Bounded symbolic antiderivatives, exact rational 2x2 linear equations, and stationary-point analysis |
| `math/AdvancedInferenceLab.java` | Regularized incomplete gamma and beta, PDFs/CDFs/quantiles for nine families, t/Welch/paired, chi-square, ANOVA, confidence intervals |
| `math/AdvancedRegressionLab.java` | Centered/scaled degree 1–5 polynomial least squares with reorthogonalized QR, regularized binary logistic fit |
| `ui/AdvancedDistributionCanvas.java` | Touch-probe density and CDF curve plotting |
| `MainActivity.java` | Advanced-only native form entry points and appended Advanced workspace routes 16–21; shaded 3D toggle |
| `engine-tests/V42117FiveLabsTest.java` | Deterministic and randomized numerical correctness/domain/rollback tests |
| `engine-tests/V42117FiveLabsUiTest.java` | Android-stub production UI routing, Canvas drawing and physical-mode boundary tests |

## Access paths in the app

Launch **Advanced Studio → Integrated Advanced Workspace**. The additional buttons appear after the established 16 actions: **3D Implicit Mesh**, **Geometry Constraint Solver**, **CAS Extended**, **Statistical Inference**, **Distributions & Graphs**, **Regression Models** and **Open saved implicit 3D**. Older workspace option indices 0–15 are unchanged. For explicit 3D shading, open the existing **3D Surface** and use **Surface shading** to cycle display styles.

The constraint solver operates on points already created through Geometry Canvas. A valid rule sequence is:

```text
FIX A 0 0
HORIZ A B
DIST A B 5
```

The solver modifies a **copy** of the scene and commits only when all rule residuals are sufficiently small. Reopen Geometry Canvas after accepting the result; the older canvas instance is not silently rebound. Constraints are presently batch rules, not persistent geometric drivers. Incompatible rules leave the original scene intact.

The inference lab expects simple numeric lists separated by commas/whitespace. Correct interpretation requires appropriate independence, distribution, and variance assumptions. It does not replace professional statistical software for high-stakes analysis.

## Limitations / open work

1. **General CAS is not complete**: arbitrary symbolic integration, assumption management, trigonometric identities, Gröbner methods, and general multivariate symbolic elimination remain out of scope. Unsupported expressions yield an error.
2. **Geometry is not a fully persistent parametric constraint system**: batch solve limited to ten free points; solutions can be local, over- or underdetermined, and fail without modifying the scene.
3. **3D implicit meshes are sampled approximations**: no guaranteed watertightness, reliable topological classification, collision model, or precise differential geometry. Drawing is CPU Canvas-based, not GPU-accelerated. Implicit scene slots store mathematical definitions and re-mesh on load rather than persisting triangles. Complex surfaces may exceed the mobile triangle cap.
4. **Statistics**: no full mixed-effects, survival analysis, MANOVA, Bayesian inference, cross-validation UI, or general multivariable logistic regression. Regression models are uni-predictor. Chi-square expected counts and other test assumptions are displayed for user review, not automatically proven.
5. **Device acceptance**: run a real Gradle debug build, test portrait/landscape gestures, keyboard entry, long statistical displays, slow devices and Android 8.0. Instrumentation and whole-app historical regression completion are not yet verified.
6. **Publishing**: provisional brand is not a trademark clearance, and visual artwork/model UI requires an independent IP/policy review before distribution.

## Regression and build commands

PowerShell (fresh terminal):

```powershell
Set-Location "$env:USERPROFILE\Downloads"
$release = 'ArcMath_Studio_Android_v4_21_17_Advanced_Five_Labs_Source_PREDEVICE'
Expand-Archive -LiteralPath ".\$release.zip" -DestinationPath '.\ArcMath42117_Review'
Set-Location ".\ArcMath42117_Review\$release"
$env:ANDROID_HOME = "$env:LOCALAPPDATA\Android\Sdk"
$env:ANDROID_SDK_ROOT = $env:ANDROID_HOME
if (-not (Test-Path "$env:ANDROID_HOME\platforms\android-36\android.jar")) { throw 'Install Android SDK API 36' }
powershell -NoProfile -ExecutionPolicy Bypass -File '.\scripts\test_v42117_focus.ps1'
powershell -NoProfile -ExecutionPolicy Bypass -File '.\scripts\run_gradle.ps1' assembleDebug
Get-Item '.\app\build\outputs\apk\debug\app-debug.apk'
```

For more historical checks, use `-IncludeInherited` on the test script or run the previous focused runners separately. Archived `verify_v42116_manifest.py` is specific to **unchanged v4.21.16** and must not be used to audit this modified tree; `verify_v42117_manifest.py` is authoritative for this ZIP.

## Next high-value work

- Cross-view integrated statistical charts and live regression parameter sliders.
- Persisted constraints with reversible edit history and continuous constraint re-solving while dragging.
- 3D rendering performance profiling, GPU or tile-based rendering for large meshes, improved mesh normals and surface export.
- Broader exact linear algebra and symbolic equation/integration families, with independently validated solver rules.
- Device-regression automation with screenshot comparisons of all five modes and strict protection of the four physical calculators.
