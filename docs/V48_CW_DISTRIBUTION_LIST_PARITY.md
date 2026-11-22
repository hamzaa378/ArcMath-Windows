# v4.8 — Original fx-991CW Distribution List screens

## Why this change was necessary

The original Casio manual shows one on-screen parameter list for List
calculations: `Binomial CD`, `N`, `p`, and `Execute` all visible at once
(fx-570CW/991CW manual, page 84, or fx-991CW+ UK manual, page 108).
NovaCalc v4.7 instead called the generic calculator form, which displayed
only one parameter at a time and had no on-screen Execute selection.

## Corrections

- Dedicated CW LCD drawing for Binomial PD/CD List parameters: title, `N`,
  `p`, and `Execute` on one page with highlighted cursor.
- Poisson PD/CD List parameters use the same LCD layout with `λ`, `Execute`.
- Physical cursor UP/DOWN moves over every parameter and Execute;
  EXE/OK commits a field or executes when Execute is highlighted.
- LCD row taps can select a parameter or Execute. Press BACK to return to
  the retained List data; OK from a computed P table returns to parameters.
- Editing an x entry invalidates old P values and allows re-computation.
- Invalid probability `p` produces a visible LCD error above the retained
  table and restores editable N/p on BACK, without losing the x data.
- Original-looking x/P display: narrow x/P columns on the left and
  distribution type on the right, instead of the former three-column table.
- Existing parameter retention shared between Binomial PD and Binomial CD
  remains unchanged. Scalar AST evaluation is untouched.

## Verification 2026-11-06

- `bash scripts/check_android_sources_with_stubs.sh`: passed.
- `bash scripts/test_ui_paths.sh`: passed; 3,649 inherited UI path
  assertions and all historical UI suites, plus 50 direct v4.8 assertions.
- `bash scripts/test_engine.sh`: passed, including AST/DMS regression.
- `python3 scripts/check_keypad_geometry.py`: run separately during final
  packaging.

## Open parity work

- The Variable-only parameter flow, including Normal PD/CD/Inverse Normal,
  still uses the generic field-at-a-time editor and should be converted to
  a shared dedicated CW distribution renderer in a future release.
- Native Android layout, font rasterization, LCD contrast and real physical
  calculator side-by-side interaction are **not verified** by JVM stubs.
- Menus and runtime calculations beyond the tested examples should be
  independently checked against original fx-991CW hardware.

## References

- Original 991CW manual: https://support.casio.com/en/manual/004/fx-570CW_991CW_EN.pdf
- Official ClassWiz distribution workflow:
  https://support.casio.com/global/en/calc/manual/fx-9910CW_en/using_calculator_apps/distribution_calculations.html
