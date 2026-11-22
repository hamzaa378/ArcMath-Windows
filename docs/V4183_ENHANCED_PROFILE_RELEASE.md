# NovaCalc Android v4.18.3 — Enhanced CW profile

## Purpose

Optional third profile **fx-991CW Enhanced**, reusing the 991CW virtual face, menus, input controller and AST evaluator without altering the original ES or CW hardware-style paths. This is a pre-desktop Android patch; the v4.19–v4.22 Windows/Linux port sequence is unchanged.

## Profiles

| Profile | LCD/key layout | Standard calculator menus | Extra access |
| --- | --- | --- | --- |
| fx-991ES Classic | ES | ES | NovaCalc app-options long press |
| fx-991CW ClassWiz | CW | Original CW | NovaCalc app-options long press |
| fx-991CW Enhanced | CW | Original CW plus a separate launcher | Visible short-tap of top brand/header |

The Enhanced profile **does not claim to reproduce a real Casio model**. It is explicitly a NovaCalc feature set built on the CW UX.

## Enhanced tools

Tap the branded header to open `NOVACALC ENHANCED • TOOLS`:

1. **Quick switch** between the 13 CW apps. Uses HOME-style cleanup; the current Spreadsheet data is discarded as with a regular app change.
2. **History** shows up to 20 most recent expression/result snapshots with options to reopen an expression for editing or view its entire prior result. Calculation history persists across HOME in Enhanced only; original CW keeps its documented reset behavior.
3. **Result inspector** shows the full current expression, formatted result, and underlying real/imaginary Ans components without truncation.
4. **Display controls** for LCD font size, visible Table rows, Shift legend size, and optional 100/250/500-row Table limits.
5. **Extras**: previously available graph/CALC and power shortcuts, Spreadsheet extras, Complex output shortcuts, and Math Box visualizations.
6. **Change calculator profile** returns to a three-way chooser. The chooser also works in landscape.

The generic app options long-press remains available to all profiles. Physical CATALOG/TOOLS/FORMAT/SETTINGS lists are not changed to advertise Enhanced extras.

## Additional inconsistencies fixed

- Full-screen profile selector previously let the underlying D-pad/keyboard consume touches; its hit testing now owns the screen first.
- Switching profiles could leave an active form, grid, menu, or result overlay from the previous mode. All transient editors and overlays are closed on switching.
- Quick app switching originally risked leaving the underlying CW HOME overlay visible and blocking number keys; it now closes HOME before launching the next app.
- Full-result INFO overlays could intercept key selections in a newly opened Enhanced menu. The launcher now dismisses INFO first.
- Extended Table capacity was available as a global setting and could affect physical ES/CW row caps. It now only changes numerical limits inside the Enhanced profile. Original physical caps are enforced in the other two profiles.
- Profile selection clears transient calculation history when switching styles so edited expressions do not leak between profiles. The former `cwProfile` preference is still recognized for older installations.

## Verification and limits

- Production Java source compiled against the project's Android API signature stubs.
- Full inherited engine/AST tests: PASSED.
- Full inherited UI regression suite: PASSED (3,639 UI paths and 3,243 production key replays in its replay harness).
- 37 new direct UI assertions: PASSED for profile contracts, touch selection (portrait/landscape), menu isolation, result/history, app switching, extended row selection and state clearing.
- 11 static/check scripts: PASSED. Portrait/landscape keypad geometry checks: PASSED.
- Native Android Gradle build and physical device testing: **NOT RUN**. The code remains configured for API 26 minimum / target and compile SDK 35. A passing stub compilation does not prove runtime or pixel parity.
- The original fx-991CW CATALOG and TOOLS branches are not all individually hardware-verified. The changes in this patch do not establish exact Casio icon/menu parity.

## Suggested manual acceptance

1. Start NovaCalc; inspect three profile cards in portrait and landscape, select each and check its keypad layout.
2. Select CW Enhanced; tap top header (short press), choose Quick switch, and enter a result in Calculate. Check number keys remain responsive.
3. Use HOME, open Enhanced History, restore and recompute the last expression.
4. Use Result Inspector for an output longer than the LCD. Compare all retained digits and precision with a known numerical reference.
5. Enable 500-row Table extension in Enhanced; switch to physical CW and verify physical table limit remains enforced. Switch back and confirm Enhanced setting remains available.
6. In original CW check CATALOG, TOOLS and FORMAT lists; verify Enhanced-only items do not appear there.
7. Switch profiles while an Equation coefficient grid or Spreadsheet editor is open; ensure no stale overlay or cell data remains.
8. Test SHIFT+AC OFF and ON from each profile and run long-number paging checks on real Android 8 and newer devices.
