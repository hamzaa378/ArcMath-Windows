# NovaCalc Android v4.20.5 — multi-mode parity & Enhanced numerical graph analysis

**Delivery:** complete Android source candidate, **not** a device-verified APK.

## Starting point

Based on v4.20.4 and preserves five independent top-level profiles: fx-991ES Classic, fx-991CW ClassWiz, NovaCalc Enhanced, Casio DJ-120D and Casio MJ-12D. The two commercial calculators remain independent modes, never Enhanced submenus. Windows and Linux are not updated by this package.

## Production changes

### NovaCalc Enhanced only

Three new entries are appended to the existing Graph Workspace options. All existing option indices, including `Return to plot` at index 10, are unchanged:

- **Definite integral** — enter two finite, increasing X bounds. Integrates the *selected* `y=f(x)` numerically with Simpson estimates at 256 and 1,024 intervals and a refinement convergence check. Reports unsupported domains, nonconvergence and overflow instead of silently using invalid samples. Values are estimates; not symbolic antiderivatives.
- **Nearest local minimum / maximum** — scans the visible X window for an isolated interior local extremum nearest the current trace position. Golden-section refinement estimates the coordinates and moves the graph cursor. Flat and monotonic functions return a clear no-extremum result.
- The existing AST continues to own evaluation, including angle units. These tools do not modify `Ans`, caller variable bindings, or the physical calculator menus.

**Known numerical limitations:** fixed-grid Simpson integration can miss some narrow singularities, cancellation and highly oscillatory integrands; golden-section refinement assumes the selected sampled bracket contains a locally unimodal extremum. Results must not be treated as certified high-precision computations. The tools reject many invalid cases but not every pathological function.

### DJ-120D & MJ-12D

- Correction entry now respects the physical **12 entered digits** even when the user inserts leading zeros; the previous correction API counted significant digits and could accept a longer keypad input.
- Incremental correction key entry uses the same entered-digit limit. A rejected edit must not change the original calculation, review record or Grand Total.
- Existing model-dependent features remain: DJ `000`, `GO TO`, decimal and rounding selectors; MJ has no fictitious matching keys. Both retain isolated M/GT and 150-step review workflows.

### fx-991ES Classic and fx-991CW ClassWiz

No change to their calculator-specific mathematical engine, rendering classes, key map, HOME menus or physical models. Existing regression suites re-run to protect Base-N entry, Ans continuation, displays, statistics and physical UI menu behavior. The parent `MainActivity` gains only guarded Enhanced graph handlers; ES/CW cannot expose them.

## Testing and evidence

| Verification | Result |
|---|---|
| Complete `scripts/test_engine.sh` | PASS — exit code 0 |
| Complete `scripts/test_ui_paths.sh` | PASS — exit code 0 |
| Java Android API-stub compile (`scripts/check_android_sources_with_stubs.sh`) | PASS |
| New `V4205EnhancedCommercialBoundaryTest` | 46 assertions passed |
| New `V4205EnhancedGraphUiAndProfileTest` | 19 assertions passed |
| Inherited commercial mixed-key deterministic stress | 25,000 actions passed |
| Native Android Gradle/SDK debug APK build | **Not run** — SDK not present in this environment |
| Real handset crash, layout and keypad tests | **Not run** |
| Comparison against physical DJ-120D / MJ-12D / ES / CW units | **Not run** |

Logs: `v4205_engine.log`, `v4205_ui.log`; `.exit` files record success codes. Both new tests are wired into the shell and Windows PowerShell build scripts.

## Manual references used for model rules

- DJ-120D (with MJ-120D family) official user guide: https://www.casio.com/content/dam/casio/global/support/manuals/calculators/pdf/004-en/d/DJ-120D_JJ-120D_MJ-100D_MJ-120D_WB_EN.pdf
- DJ-120D original product information: https://www.casio-intl.com/asia/en/calc/products/DJ-120D/
- MJ-12D original product information: https://www.casio-intl.com/asia/en/calc/products/MJ-12D/
- MJ-12D original manual transcription: https://www.manualslib.com/manual/2237129/Casio-Mj-12d.html

Do not substitute later `Plus`, `Da`, or MJ-120D hardware as the exact MJ-12D physical test baseline; similarly DJ-120D Plus has different capacities and should not be treated as identical.

## Windows build and hands-on acceptance

1. Extract the ZIP to a fresh folder rather than overwriting the last verified source.
2. Run `powershell -NoProfile -ExecutionPolicy Bypass -File .\scripts\build_windows.ps1` from the extracted folder.
3. Confirm Gradle `assembleDebug` success and install `app\build\outputs\apk\debug\app-debug.apk`.
4. For each DJ/MJ model: test leading-zero correction, 12-digit entry, `AC` vs rear reset, GT/MRC, two-format DISP switching, 150-step review and error recovery.
5. In Enhanced graph: plot `x^2`, request integral from `0` to `3` (expect `≈9`) and minimum near `x=0`; test invalid bounds, an interval crossing the pole of `1/x`, and a monotonic graph with no interior minimum.
6. In both physical scientific profiles: re-test the original Base-N entry (CW), statistics result scrolling, scientific exponent notation, Ans continuation and launcher/profile return. Compare actual pixel geometry against the target hardware before claiming parity.

## Remaining priorities

- More physical LCD/keyboard comparisons for both desk calculators and review/correction edge cases with actual units.
- Real phone builds, orientation/readability, rapid touchscreen entry, lifecycle restoration and Android 8–current testing.
- Enhanced graph discontinuity diagnostics, extrema near roots, numerical error estimates, polar/parametric plots, persistence and future desktop ports after Android acceptance.
- ES/CW should receive narrowly targeted repairs only when physical-hardware discrepancies are reproduced, not feature additions.
