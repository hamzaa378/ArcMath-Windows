# ArcMath Studio Android v4.21.32 — Grouping, Statistics LCD, and Branding

## Protected baseline and scope

Based on the v4.21.31 source archive. User reported the previous version's display could show incorrectly grouped expressions after adding brackets, and that the Statistics output sometimes renders a valid result in the wrong position or clipped. They also reported occasional older Nova branding. This release changes the ordinary MathIO edit/controller and Statistics drawing/touch code; mathematical evaluator, Statistics calculation, commercial calculator, original physical engines and physical keymaps remain protected. Old source/binary package `com.novacalc.app` is intentionally retained so an app update can preserve installed data; this is **not** an on-screen name. Likewise `NOVACALC_SETTINGS` is an internal backward-compatible input-action alias; on-screen touch events now use `ARCMATH_SETTINGS`.

## Behavior changes

1. Ordinary `(` and `)` edits re-associate a group's owned AST children with the existing expression suffix. Regression reproducer: type `2+3`, move caret to index 0, insert `(`, traverse right to the end, press `)`; source stays `(2+3)` rather than `()2+3`. Adding a nested bracket or inserting a closing bracket before a suffix is also tested. Existing owned fraction/root/power templates retain their original structural splice path.
2. Source editing now clears stale result text and resets error indication without altering the full-precision `Ans` register. Natural-input and linear-input modes both receive the same output cleanup.
3. Statistics LCD uses proportional column measurement, variable row spacing based on user-selected text size, scientific notation for long numeric values, and explicit ellipsis when a value cannot fit. This is a preview only. Tapping a Statistics result row opens a scrollable full-value detail screen; BACK returns to the results. Arrow scrolling remains available. The exact numeric strings and calculations are unmodified.
4. Runtime screens, app label, help assets, and header use ArcMath Studio / ArcMath. The old internal settings action remains an alias so older tests and source-driven integrations continue to work. Historical release documentation is retained as evidence; legacy code package names remain unchanged to support in-place upgrades. New settings touch action is `ARCMATH_SETTINGS`.

## Device acceptance / reported issues

- CW Calculate: `2+3`, add opening bracket before the `2`, move caret right and close the bracket, then EXE. Repeat with `(2+3)×2`, `((2+3))`, and `sin(30)+2` in DEG. Ensure no phantom `()` and correct results.
- ES Calculate: same grouping tests, use the `=` key. Test both MathI and LineI formats. Reopen an evaluated expression and ensure editing clears the old visible answer but does not clear Ans.
- CW Statistics: enter three values `2,4,6`; inspect `x̄`, `Σx`, `n`, `σx` and variance results. Increase LCD font preference to maximum. Check that labels and numbers do not overlap or bleed into the next row. Tap a row to reveal full value; BACK should return to the unchanged results list.
- CW regression statistics: inspect exponential coefficients, correlation and long exponent outputs; verify both mantissa and exponent are visible, or the row clearly indicates truncation with detail access.
- Inspect original physical mode labels, ArcMath Advanced home, app icon/launcher title, help screens, settings, and commercial calculator modes for stale visible branding. The developer package name is intentionally `com.novacalc.app` and is not a display bug.
- Check portrait and landscape on real Android devices. Automated stub UI replay does *not* guarantee actual font metrics or pixel-perfect hardware matching.

## Running checks

- Windows fresh-session build after extraction: `powershell.exe -NoProfile -ExecutionPolicy Bypass -File .\scripts\build_windows.ps1 -IncludeInherited`
- JDK 17 Linux source checks: `bash scripts/test_v42132_focus.sh --inherited`
- Both source commands run `check_v42128_fidelity.py` and `check_v2_ui_contracts.py` to protect the original calculators. `verify_v42132_manifest.py` checks the complete source inventory and hashes.

Status: Source/UI stub tests and source integrity are checked here. APK device testing and side-by-side physical hardware verification are separate, pending the user's Windows build/device run.
