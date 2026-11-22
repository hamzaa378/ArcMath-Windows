# ArcMath Studio Android v4.21.11 — Unified Advanced Math Workbench

**Status:** SOURCE CANDIDATE, NOT DEVICE-VERIFIED. Based on the complete v4.21.10 source ZIP. The user reported a functioning v4.21.9 APK. There is no claim of a successful v4.21.10 or v4.21.11 native build. Preserve the user's last working installed APK/source until v4.21.11 is built and accepted.

## 1. Objective and non-negotiable boundary

Advanced Studio is the **only** environment for ArcMath's extra mathematical, graphing, financial, shopping, travel and engineering features. Scientific Classic, Scientific Menu, Business Review and Business Compact may implement only functions supported by their corresponding original real-world calculator models. Never add unsupported key functions, shortcuts, tool buttons or manufacturer artwork to those four profiles. Android display/accessibility settings are app-level exceptions, not additional calculator mathematics.

This release introduces a phone-first Advanced mathematical workbench. The old 13 specialist scientific-app compatibility route is retained behind a separate optional launcher; **normal Advanced Tools no longer require moving to a CW-like screen**. This is not full symbolic CAS or full emulation of all physical calculators.

## 2. Feature inventory and access

On the Advanced Studio dashboard, tap **Tools**. A native Android category picker offers:

| Category | Implemented native operations |
|---|---|
| Matrices | determinant, inverse, multiplication, rank, transpose, solve A×x=b (up to 5×5) |
| Vectors | dot, cross, angle, unit, projection and resultant (2D/3D) |
| Complex | add, multiply, divide, rectangular ↔ polar information, principal square root |
| Equations | quadratic (real/complex) roots, numerical equation solver with initial guess |
| Statistics | descriptive summary, linear and quadratic regression |
| Number systems | decimal ↔ bases 2–36, signed large integers |
| Probability | normal CDF/tail, binomial PMF/CDF, Poisson PMF/CDF, exact combinations and permutations |
| Everyday | previously implemented shopping, tax, bills, loans, savings, travel, units, electrical workflows |
| Graphs | existing plotting, curve analysis, 2D regions, sequences, scatter, Graph Analysis Lab |
| Scientific | independent AST expression editor and plotting link |

Seven native math categories contain **29 operations** (6+6+5+2+3+2+5 = 29). The workbench shows **all inputs in one scrollable native Android dialog**, calculates in place, provides copy-result functionality, and describes constraints/errors without changing calculation history or physical registers. It uses the Android keyboard, not a physical-device-specific keypad. Scalar fields accept AST expressions such as `sqrt(2)` and `pi/2`; vector entries use commas or spaces; matrices use semicolons between rows. Limits for matrices are 5×5; no implicit unlimited-size linear algebra is claimed.

The previous Advanced LCD menu and its established indices remain accessible through the legacy enhanced header tools; a new final option opens the unified workbench. Original ES/CW/commercial modes do not get an Advanced Tools entry point.

## 3. Modified source and responsibilities

- `app/src/main/java/com/novacalc/app/math/AdvancedMathWorkbench.java`: NEW pure-Java operation definitions, validated inputs, engine delegation, result formatting and error handling. Uses `MatrixMath`, `VectorMath`, `EquationMath`, `EquationSolver`, `StatisticsMath`, `ProbabilityMath`, `Expression` and `Complex` without altering them.
- `app/src/main/java/com/novacalc/app/MainActivity.java`: Advanced-only tool category dispatcher; native operation chooser and one-screen editors; compatibility fallback menu, and copy-result action. All paths check `enhancedProfile` + `calculatorProfile == ENHANCED`.
- `app/build.gradle`: Android `versionName 4.21.11`, `versionCode 421110`; `minSdk 26`, `compileSdk 36`, `targetSdk 36`, Java 17 remain unchanged.
- `engine-tests/V42111AdvancedMathWorkbenchTest.java`: NEW deterministic and randomized mathematical/invalid-input checks, 3,127 assertions.
- `engine-tests/V42111UnifiedWorkbenchUiTest.java`: NEW 25 Android-stub UI/menu/physical-isolation assertions.
- `engine-tests/V4218FourModeUsabilityTest.java`: test-only stability correction: compare parsed saved properties rather than base64 strings containing a generated timestamp. No modification to the commercial calculator engine, serial format or key behavior.
- `scripts/test_v42111_focus.ps1` and `.sh`: repeatable focused tests; optional `-IncludeInherited` (PowerShell) / `--with-inherited` (Bash) to run the full previous focused chain first.
- `scripts/build_windows.ps1`: version heading and new v4.21.11 tests incorporated into full regression/build runner.

Six protected physical-mode key/engine sources are checked against `docs/V4219_PHYSICAL_MODE_HASHES.sha256` and are byte-identical to v4.21.8.1. Do not edit these sources without a model-specific correction and an independent hardware acceptance test.

## 4. Verification performed here

- **PASS**: 3,127 new workbench mathematical, randomized and invalid-input assertions.
- **PASS**: 25 new Advanced workbench Android-stub UI, menu and physical-mode isolation assertions.
- **PASS**: 319 inherited v4.21.9 graph recipe numerical assertions; 33 UI/recovery assertions.
- **PASS**: 226 inherited v4.21.10 numerical Analysis Lab assertions; 19 UI assertions.
- **PASS**: 26 inherited physical-mode/extra-tool-isolation UI assertions (test-only timestamp nondeterminism fixed).
- **PASS**: production Android Java source compiles against Android signature stubs.
- **PASS**: six protected physical-mode source hashes and extra-feature runtime guards.
- **PARTIAL**: the entire chained v4.21.10 focused runner timed out after the v4.21.9 recipe test; remaining v4.21.9/10 UI and math tests were then run separately and passed. The legacy v4.21.4–v4.21.8 focused stages had passed in the chain before the timeout.
- **NOT RUN**: full historical multi-hour engine/UI suite to completion; native Gradle APK on real SDK API 36; Android 8 device checks; real touchscreen, keyboard, accessibility and landscape acceptance.

Do not count stub compilation as a native APK build. Do not claim that all prior features or all physical models are fully implemented without on-device acceptance.

## 5. Windows 10/11 — self-contained setup and build

1. Have Android Studio / Android SDK Platform **36** installed, with JDK **17**. Keep v4.21.9 as the working rollback.
2. Put `ArcMath_Studio_Android_v4_21_11_Unified_Math_Workbench_Source_PREDEVICE.zip` in Downloads.
3. Open a **new Windows PowerShell** window and paste the commands below; no previous shell environment is assumed.

```powershell
Set-Location "$env:USERPROFILE\Downloads"
$release = 'ArcMath_Studio_Android_v4_21_11_Unified_Math_Workbench_Source_PREDEVICE'
Expand-Archive -LiteralPath ".\$release.zip" -DestinationPath '.' -Force
Set-Location ".\$release"
$env:ANDROID_HOME = "$env:LOCALAPPDATA\Android\Sdk"
$env:ANDROID_SDK_ROOT = $env:ANDROID_HOME
if (-not (Test-Path "$env:ANDROID_HOME\platforms\android-36\android.jar")) { throw 'Install Android SDK Platform 36 or correct ANDROID_HOME' }

# Independent new and selected-inherited tests
powershell -NoProfile -ExecutionPolicy Bypass -File '.\scripts\test_v42111_focus.ps1'

# Full chained focused tests, when needed (longer)
powershell -NoProfile -ExecutionPolicy Bypass -File '.\scripts\test_v42111_focus.ps1' -IncludeInherited

# Native debug build, without repeating source tests
powershell -NoProfile -ExecutionPolicy Bypass -File '.\scripts\run_gradle.ps1' assembleDebug
Get-Item '.\app\build\outputs\apk\debug\app-debug.apk'
```

For the complete historical suite plus debug APK, use `powershell -NoProfile -ExecutionPolicy Bypass -File '.\scripts\build_windows.ps1'`. Do not confuse `.ps1` with Bash syntax or `%ANDROID_HOME%` from CMD. On Linux or macOS, use JDK17 and `bash scripts/test_v42111_focus.sh` for the source test subset.

## 6. Android device acceptance checklist

- Profile chooser opens all five profile options. Advanced opens its **own** eight-tile home.
- Advanced → Tools opens Android-native category list, not the CW HOME app grid.
- Matrix solve, inverse singular-matrix error, dot/cross products, rectangular/polar complex output, quadratic roots, negative hexadecimal, binomial probabilities and number format are correct.
- Edit every field in one dialog, calculate multiple times without closing, copy result, cancel and reopen. Check small phone, landscape, long text, TalkBack, and hardware/software keyboards.
- Switch to each of the four physical profiles. No Advanced tools, extra buttons, copy-tape actions, or non-original mathematical shortcuts appear. Their memory/review/state remains unchanged.
- Existing Advanced graph Analysis Lab, graph table, saved graph sessions, starter recipes, and everyday tools continue working.
- Exit/relaunch and change orientation. Confirm no stale popup, accidental modal dismissal or profile-state leakage.
- Repeat on Android 8 (API26) or suitable device/emulator and recent Android version, testing system back behavior, clipboard permissions and SDK36 edge-to-edge layouts.

## 7. Remaining gaps (not implemented in v4.21.11)

- A fully symbolic computer algebra system (CAS), exact algebraic polynomial/radical transformations and programmable calculator runtime.
- Fully interactive geometry, adaptive implicit contour refinement, deeply linked spreadsheet/table/graph editing and high-capacity matrix decomposition beyond 5×5.
- Fully native Advanced equivalents for every specialty physical app, including all Distribution and Math Box variants; legacy compatibility tools remain accessible, but this is not equivalent to converting every CW tool to native Advanced UI.
- Pixel-level comparison of all original physical calculator key artwork and dimensions against authorized references.
- Native APK build and real-device verification of this version.

The architectural next step should be shared Advanced models for all datasets/results so plots, tables, equation-solving and statistics can exchange values without manually re-entering them; preserve current NCG1–NCG5 saved graph formats and physical-mode separation.
