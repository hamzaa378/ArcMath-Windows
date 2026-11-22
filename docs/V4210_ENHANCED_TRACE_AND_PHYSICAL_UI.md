# NovaCalc Android v4.21.0 — Enhanced graph trace and physical-mode readability

## Scope and baseline
Source-only update from Android v4.20.9. Top-level profiles remain **fx-991ES Classic**, **fx-991CW ClassWiz**, **NovaCalc Enhanced**, **Casio DJ-120D**, and **Casio MJ-12D**. Android 8 (API 26) remains the minimum. The original ES/CW key actions and model inventories, and DJ/MJ six-column keypad layouts and commercial calculation engines, are unchanged.

## Implemented

### Enhanced-only graph parameter tracing
- Extra parametric `x(t), y(t)` and polar `r(theta)` curves can be selected with **Graph Options → Trace parametric/polar curve** (new option appended at position 18, so existing positions remain unchanged).
- Trace starts at a finite, visible point near the middle of that curve's specified parameter domain.
- Left/right move the active parameter; with no extra curve selected they retain the usual ordinary-function x tracing.
- The graph draws a two-tone point marker and a bottom-line readout of `t` or `θ` and `(x, y)`. TRACE/EXE displays the full-precision numeric coordinates through the existing information page.
- Undefined parameter values, out-of-range input and invalid curve indices are rejected without replacing the last valid selection.
- Touching the graph to choose x or resetting clears the extra-curve trace. Removing an extra curve also invalidates that selection.
- No second parser, Ans mutation, or change to stored variables; curves are evaluated by the existing scoped AST evaluator.

### fx-991CW / physical LCD rendering
- Distribution x/P cells use a consistent 12-point LCD text size; long values are compacted in a clipped cell instead of shrinking their digits.
- The unabridged selected value is available through the existing horizontal inspection/paging path. The v4.20.9 baseline had a conflict here: scientific preview of a *raw long value* would unexpectedly reset the page. This is fixed. Explicit exponent-formatted values can still use the raised scientific exponent rendering.
- No changes to the statistical calculations or probabilities.

### Other physical modes
- ES, CW and DJ/MJ key maps and semantics were kept unchanged. The inherited regression suites cover ES and CW modes, Base-N, TABLE, statistics, commercial arithmetic, 150-step review, and key geometry. The four physical models are not being claimed pixel-perfect without image/device comparison.

## Test coverage
- `V4210ExtraCurveTraceTest` (pure Java engine): curve coordinates in radians/degrees, isolation from Ans and variable memory, limits, undefined parameters and failure recovery.
- `V4210EnhancedTraceUiTest` (Android API stubs): graph menu workflow, info/marker state, parameter stepping, touch-to-x transition and physical profile gating.
- `V4210DistributionTypographyUiTest` (Android canvas stub): verifies long probabilities retain the same text size as short probabilities.
- Legacy `V416LongValuesEsUiTest` and two earlier graph menu tests retained with their updated menu-count expectation; legacy option indices remain fixed.
- The new test cases are included in `scripts/test_engine.sh`, `scripts/test_ui_paths.sh` and `scripts/build_windows.ps1`.

## Build and verification boundaries
Run on Windows with Android SDK and JDK 17:

```powershell
powershell -NoProfile -ExecutionPolicy Bypass -File .\scripts\build_windows.ps1
```

Only the native Android SDK/Gradle build, Android emulator/real device execution, and side-by-side Casio physical-key/LCD comparison can confirm actual hardware parity. This package must not be called device-verified before those checks.

### Manual acceptance actions
1. Open Enhanced → Graph, add `x(t)=3*cos(t)`, `y(t)=3*sin(t)` over `0..6.283185307179586`; open Graph Options → Trace parametric/polar curve. Select the curve. Verify the graph marker and t/x/y readout; step both ways with arrows.
2. Add a polar `r(θ)=2` over `0..360` in degrees. Verify a selected point has radius 2, not a Cartesian x coordinate of 2 everywhere.
3. In Enhanced Graph, touch a point on the x axis; verify normal x trace resumes. Switch to fx-991CW and verify all Enhanced graph state disappears.
4. In ClassWiz Distribution, show a tiny nonzero probability in a narrow list cell. Its font should not shrink; the full value should still be inspectable.
5. In fx-991ES and fx-991CW, verify ordinary Ans continuation, Base-N and scientific notation. In DJ-120D and MJ-12D, compare each standalone keypad and calculation review with the original physical model, not Plus versions.
