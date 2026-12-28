# Historical test compatibility

## Why these tests are separate

The original, unchanged test class sources from v4.26.22 were compiled against
the previous release JAR, then run against both the old JAR and a new
checkpoint using the same JDK 17, input fixtures, working-directory context
and headless mode. This paired exercise deliberately preserves obsolete
Android-derived UI assertions and native GUI entry points; it is a diagnostic,
not the final physical-equivalence gate.

Final frozen v4.26.23 paired checkpoint (the earlier checkpoint produced the same counts):

| Measure | Result |
|---|---:|
| Historical programs paired | 93 |
| Previous release zero exit | 58 |
| New checkpoint zero exit, unchanged historical assertions | 42 |
| Previous pass → new nonzero exit with unchanged tests | 16 |
| Both versions nonzero exit | 35 |

All 16 previous-pass/new-nonzero programs were investigated individually.
They use pre-change behavior or compiled geometry expectations contradicted
by the current physical reference. The current source versions of the first
13 passed when compiled against the new code; the remaining three were
corrected only in their outdated expected behavior and then passed as well.
The unchanged historical matrix remains preserved; the raw counts were not
rewritten as a pass.

| Historical program | Reason the original assertion no longer applies |
|---|---|
| CoordinateContextAudit | Native exponent box/variable grid routes differ from the old generic catalog path. |
| CwStatInputContextAudit | CW variable grid uses actual two-column navigation/recall/store, not the older single-column route. |
| HF10ModelRegressionTest | ES BASE-N exposes its explicit result display state; width remains 16 bits. |
| HF10RenderedGeometryTest | Old compiled menu dimensions and left ES result placement were replaced by the manual geometry; recompiled current geometry test passes. |
| HF9KeyboardMenuTest | Owned power template, cursor inside exponent slot, auto-advance and two-column variables; original literals/route updated. |
| ModeInputOutputAudit | CW Distribution opens a selected resting parameter, not an already-active text caret. |
| PhysicalFollowupAudit | CW Spreadsheet external setting/function/variable changes require Recalculate per original manual. |
| PhysicalLcdParityAudit | User-required next-row advance, recoverable error screen, owned exponent source, and correct quadratic branch mapping replace older expectations. |
| RegisterLcdAudit | Numeric Norm result omits the legacy internal-storage-only .0. |
| ReleaseEquivalenceFixTest | Uppercase physical spreadsheet references and corrected Complex CATALOG item position. |
| ResponsiveDesktopRegression | Correct running grand-total overflow requires clearing GT before an independent 12-digit display check. |
| ShiftedQuadraticKeyProbe | The manual's x-hat1 is the plus-root branch, x-hat2 the minus-root branch, not always the sorted lower/upper roots. |
| StudioHardwareUseTest | History UP now moves to prior recorded calculation, preserving latest Ans; AC then UP recalls latest. |
| StudioSkinTest | ES PLUS 2nd edition's four-direction REPLAY pad has no invented central OK action. |
| V4267ExhaustiveCatalogAndMathIOAuditTest | Compare against actual mode-filtered, atomic-command CATALOG rather than old shared Android catalog actions. |
| V4269WindowsTableStateParityTest | User-observed EXE next-row advance replaces old no-advance assertion, and current recoverable error presentation is used. |

For the 35 programs nonzero on both baseline and new checkpoint, reasons
include native GUI/Robot operations unavailable headlessly and obsolete
historical menu/form/replay assumptions. One specifically rechecked example,
V4263Android42137ParityTest, passes all 39 assertions in the current version
after the original calorie constant and Table workflow expectations were
updated. V4276PhysicalInputParityTest's model checks pass with the corrected
original base-prefix and EXE-advance key sequence; its subsequent native
GUI phase cannot run in this headless environment.

The current extended suite, current supported main build/regression gates,
and targeted real-manual tests are reported separately. Passing a current
mathematical or simulated Swing test does not certify the physical hardware
or native Windows installation.

All 16 current-source equivalents passed again on frozen v4.26.23 (CURRENT_RECONCILIATION_EXIT:0), including the current 29,932-assertion catalog audit. The raw paired matrix and logs, updated assertion results and final-current
gate results remain distinct in the release evidence.
