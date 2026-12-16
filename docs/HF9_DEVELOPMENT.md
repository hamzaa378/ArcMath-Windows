# HF9 keyboard and physical-menu correction candidate

Baseline: HF8 desktop GitHub source ZIP, SHA-256 `ce1f6b94dd63c82740b5ed344a5c9adf929f1b611ee0df3acc18a78059bd4e52`. HF8 Windows targeted gate is user-confirmed: 10/10 programs, 489 assertions. HF5 remains the complete audit baseline. No original source or acceptance program was deleted or weakened.

## Implemented
- Added F6 BACK, F7 TOOLS, F8 CATALOG, F9 FUNCTION, F10 VARIABLE (RCL in ES), F12 FORMAT, Alt+Left BACK and Delete DEL, preserving existing Escape AC and Enter profile-specific execution.
- Commercial shortcut mapping for CORRECT, DISP, AUTO REVIEW, GT, MRC. Ctrl+K desktop-only chooser exposes existing physical keys. Native menu bar mnemonics and dispatch guard; profile chooser arrow/tab/Enter/number navigation and visible selection, and removal of disposed-window dispatcher.
- CW structured LCD menu reverse-video selection, visible submenu arrows, scroll indicator and matching row hit-test. Fixed contrast of regular overlay highlights.
- Dedicated CW f/g registration LCD presentation using the existing NaturalMathLayout renderer with simple superscript adaptation; cursor shown at its actual source offset. Both TOOLS and FUNCTION registration return directly to the previous Table after a valid commit. Opposite-function menu supported within TOOLS-based editor. SHIFT/physical fraction token input supported in the FUNCTION-based definition. Existing generic form editing preserved elsewhere.
- Clear stale Table menu ancestors when reopening TOOLS/CATALOG; set selection before direct mouse selection; restore selected parent on BACK.
- VAR > variable > Store for Table cell. Nine registers shown with Norm 1 values. The legacy CATALOG Store path remains for compatibility and is not claimed to be hardware-exact.

## Reference evidence
Casio official original fx-570CW/fx-991CW manual (not the CW+ or second edition):
- https://support.casio.com/global/en/calc/manual/fx-570CW_991CW_en/using_calculator_apps/creating_a_number_table.html
- https://support.casio.com/global/en/calc/manual/fx-570CW_991CW_en/registering_and_using_defining_equations/registering_and_using_defining_equations.html
- https://support.casio.com/global/en/calc/manual/fx-570CW_991CW_en/basic_calculations/using_memory_functions.html
- The user-supplied HF8 Table screenshot shows generic Expression row and footer in a function registration editor. The official manual shows a dedicated f(x)= equation line, including natural mathematical notation, and return to the original screen on registration.

## Limitations
Local Java 17-targeted compilation and tests on Linux. Native Windows HF9 execution pending. This is not a complete audit of all menus or pixel-perfect LCD/body artwork; nested MathIO templates in all forms, some contextual command lists, calculator-specific result formats and commercial settings may still differ. The desktop Ctrl+K chooser is intentionally an accessibility aid, not part of the hardware menu. The old cross-profile test is still excluded from the targeted gate and unresolved. No Android application source or build tooling; the relocated platform-independent Java core is required for desktop compilation. No third-party license selected on owner's behalf. No new recording or full 179-scenario audit requested.
