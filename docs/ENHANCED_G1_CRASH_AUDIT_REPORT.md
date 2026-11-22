# NovaCalc Android v4.19.0 — Enhanced G1 + cross-menu crash-safety source preview

**Status:** SOURCE PREVIEW. NOT an APK. Android native build, emulator/physical-device runtime and physical Casio differential acceptance are still outstanding. Inherited fx-991ES and fx-991CW artwork, menu inventories and user-facing layouts are not redesigned. Their crash-recovery infrastructure and Base-N input atomicity receive narrowly scoped stability changes.

## Base and scope

- Starting source: user-provided Android v4.18.4 (2026-11-07). Windows and Linux remain on their independently maintained v4.18.3-derived baseline; neither desktop port was changed here.
- New Enhanced profile only: multi-curve offline 2D graph workspace, full-screen plot, X/Y range controls, automatic fitting, zoom, pan, trace, hide/show grid, function add/edit/remove, numerical root, two-curve intersection, local derivative. Four series maximum; fixed bounded sample count.
- Enhanced Graph uses the existing Expression AST and scoped variable bindings. It does **not** write Ans or user variables as a side effect of sampling.
- Graph add/edit validates there is at least one real sample in the current X window and rolls back invalid changes. Failed X-window changes restore the previous window.
- New graphing extensions are not added to the physical fx-991CW app inventory or original fx-991ES menu.

## Crash hardening

- `MainActivity.onKey` now handles unexpected `RuntimeException` from touch/key menu dispatch without exiting Android activity; it sends a safe, dismissible error notice or Base-N Math ERROR, and reports exception *type* plus current mode in stderr/Logcat. It does not log formulas or typed key contents.
- `BaseNCalculator.insert`: rejects overlong token before modifying the previous result/input. Integer overflow, invalid digits, division by zero, and failed conversion are recoverable errors; no wrap-around is introduced.
- `onBackPressed`: Enhanced graph overlay is closed by Android hardware/software Back rather than unintentionally exiting the activity.
- This boundary is a defense against **uncaught input-handler exceptions**, not proof that every possible Android crash (view drawing, OS lifecycle, native library, heap exhaustion) is fixed.

## Reproducible verification completed on the supplied container

| Test | Outcome |
|---|---|
| `bash scripts/check_android_sources_with_stubs.sh` | PASS, Java UI sources compile with minimal Android signature stubs (NOT native APK build) |
| `bash scripts/test_engine.sh` | PASS, full inherited engine regression suite |
| `bash scripts/test_ui_paths.sh` | PASS, full inherited UI/state/menu regression suite incl. v4.18.4 key artwork & display |
| `EnhancedGraphG1Test` | PASS, 50 graph engine/analysis assertions |
| `EnhancedGraphG1UiTest` | PASS, 41 graph screen/dispatcher/rollback/profile assertions |
| `BaseNCrashEdgeTest` | PASS, 35 Base-N boundary/atomic-input assertions |
| `MenuCrashSafetyTest` | PASS, 44 assertions plus 3-profile/13-app deterministic key walks |
| `MenuDispatchFuzzTest` | PASS, 10,960 direct production-dispatch randomized actions, no uncaught RuntimeException |

**Important caveat:** The new crash-safety suite is source/JVM-stub based, not an Android instrumentation test. Reported real-device crashes in Base-N and other menus cannot be declared fully eliminated without the original stack traces and Android physical-device/ADB reproduction. The fallback improves survivability, and specific Base-N input-state corruption was repaired.

## Feature limitations / deferred

- 2D functions `y=f(x)` only: no parametric/polar/implicit graph rendering yet.
- Roots, intersections and derivatives are **numerical**, not symbolic, and are only smoke-tested on analytic references. Tangent lines, integrals, area shading, scatter, regression, exports, session persistence and advanced UI redesign are later increments.
- Four simultaneous functions and 241 samples each; discontinuities are conservatively segmented, but oscillatory or near-pole plots still need native graphics and quantitative validation.
- No native Android Gradle SDK build was possible in this environment (Android SDK/Gradle wrapper binary unavailable); no release APK is supplied.

## Desktop roadmap

Keep original v4.18.3-based Windows and Linux ports unchanged until Android Enhanced graphing is natively built and device-accepted. Then move accepted graph model and UI workflows to Windows/Linux and compare actions, values, plots and error messages with an explicit parity matrix. The two physical profiles remain unchanged except legitimate shared crash fixes.

## Running dedicated tests (Linux/macOS shell with JDK 17+)

`bash scripts/test_enhanced_crash_safety.sh` compiles and runs the dedicated graph, Base-N, menu hardening and fuzzing suites using the existing Android signature stubs. Full inherited verification remains available in the two original scripts. Windows may run these scripts via an appropriate Bash environment.
