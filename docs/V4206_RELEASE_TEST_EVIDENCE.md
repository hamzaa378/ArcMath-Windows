# NovaCalc Android 4.20.6 — Engineering release notes

## Source and profile boundaries

Based on `NovaCalc_Android_v4_20_5_MultiMode_Parity_Enhanced_Analysis_Source_PREDEVICE.zip`.
Android minSdk remains 26. New Android versionCode: `42006`, versionName: `4.20.6`.
Five top-level choices remain: fx-991ES, fx-991CW, Enhanced, DJ-120D, MJ-12D.
The ES, CW, and all shared numerical arithmetic production classes are **unmodified**.

## Implemented: Enhanced-only polar and parametric curves

- Added `addParametric(x(t), y(t), start, end)` and `addPolar(r(theta), start, end)` to the existing shared-Java graph workspace.
- Graph OPTIONS contains three new entries, appended after the original 14 actions: Add parametric curve, Add polar curve, Manage parametric/polar curves.
- Both curve types share the existing four-simultaneous-curve cap with ordinary `y=f(x)` functions.
- Entries require finite, increasing parameter domains; invalid/non-real or off-window inputs reject without retaining a broken curve.
- For parametric curves, sample x(t), y(t) using a scoped `t` variable. For polar curves, accept `theta` or `θ` and apply degrees, radians or grads consistently to coordinate conversion.
- The existing graph Canvas renderer plots the resulting x-y points, with conservative midpoint checks, non-finite gaps, and clipping.
- The existing root, derivative, numerical integration and extrema actions continue to apply **only to ordinary y=f(x) functions**; they are not incorrectly applied to parametric/polar coordinates.
- Variables and `Ans` are never changed by graph sampling. ES/CW do not expose the graph menu.

## Implemented: DJ-120D and MJ-12D long-press review

- ▲ and ▼ buttons support hold-to-scroll using a bounded repeat callback.
- A short tap still moves by one step. An arrow held before finalization does nothing.
- Touch release or cancellation ends repetition. Leaving the mode and any new key press cancel outstanding callbacks.
- The model-specific 150-step ledger, correction, LCD indicator logic, rounding, memory and GT engine are unmodified.
- Android test stubs now model `View.OnTouchListener`; they do not simulate genuine Android event timing.

## Validation criteria and limitations

- Full inherited mathematical suite: **PASS** (exit code 0; `docs/evidence-v4206/engine.log`).
- Full inherited UI suite: **PASS** (exit code 0; `docs/evidence-v4206/ui.log`).
- Combined Enhanced/Base-N crash-safety suite: **PASS** (exit code 0; `docs/evidence-v4206/crash-safety.log`); log includes intentionally injected renderer failures that the recovery test catches.
- New pure-Java geometry assertions: 39 passed.
- New graph Android-stub UI assertions: 22 passed.
- New commercial held-review Android-stub UI assertions: 26 passed.
- Native Android SDK/Gradle APK compile: **not verified in this environment**.
- Physical-phone long-press timing and keypad rendering: **not verified**.
- Physical Casio model-by-model equivalence: **not certified**.
- Only a bounded number of graph samples is evaluated. Curves with high frequency, tight cusps, and poles may need a narrower window or more adaptive sampling.
- Parametric/polar graph types are rendered and removable; graph-specific polar coordinate tracing, saved sessions, and exact CAS are not implemented.
- Android first. Windows and Linux remain on their existing desktop baseline until accepted Android behavior can be ported and verified separately.

## Regression commands

```bash
bash scripts/test_engine.sh
bash scripts/test_ui_paths.sh
bash scripts/test_enhanced_crash_safety.sh
bash scripts/check_android_sources_with_stubs.sh
```

Windows native Android build:

```powershell
powershell -NoProfile -ExecutionPolicy Bypass -File .\scripts\build_windows.ps1
```

Do not infer successful Android SDK build from JVM stub compilation. The Gradle build and two-phone acceptance checks must pass before changing the PREDEVICE designation.

## Manual checks on physical devices

1. Launch ES then CW; verify HOME layouts, Base-N, fixed LCD symbols, and Stats regression remain unchanged.
2. Launch Enhanced > Enhanced Tools > Graph > OPTIONS, add parametric circle with `x(t)=3*cos(t)`, `y(t)=3*sin(t)`, `t=0..360` in DEG mode; confirm circle on the plot, zoom, pan, and no visual clipping.
3. Add polar `r(theta)=3*sin(2*theta)` with `theta=0..360` DEG; verify radial petals and gaps. Repeat in RAD with `0..2π`.
4. Test undefined inputs `sqrt(-1)` and `x(t)=1/0`; verify no failed curve is retained.
5. Switch to CW and ensure graph objects/menus do not appear.
6. Enter `20 + 10 =` on DJ-120D, hold ▼ and release; steps should advance and stop on release, then hold ▲ and cancel by navigating away.
7. Repeat held review on MJ-12D, including auto review, CORRECT and 150-step boundary.
8. Compare portrait/landscape, font scaling, rapid key presses and both phones with the physical models.
