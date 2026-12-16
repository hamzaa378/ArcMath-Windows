# ArcMath Studio v4.26.20 — Statistics and Settings Correctness

A patch candidate for the desktop app. It keeps the prior responsive layout
and does not change the Android app. No GitHub release has been published.

## What's fixed

- **CW and ES PLUS Statistics:** quadratic predictions and estimated roots now
  use the centered fit directly instead of substituting into large expanded
  coefficients. On a test with consecutive x values starting at 100,000,000,
  the CW Catalog displayed ŷ values of 4, 4, 12, 20, 28 before the fix and now
  displays 3, 6, 11, 18, 27. For y=11 it now displays 99,999,996 and
  100,000,002 as estimated x values. Weighted data, small coefficients, double
  roots, and cases with no real roots were tested for both profiles.
- **CW settings:** Settings & Data keeps the selected Auto Power Off time as
  well as display contrast, Ans and ordinary variables. Supported settings
  submenus mark the active value separately from the row under the cursor.
  QR Version now defaults to 11 and the menu says that QR generation is not
  supported. Previously saved Version 3 selections are retained.
- **MJ-12D:** the idle callback now blanks the LCD, and AC wakes it without
  losing independent memory. This uses the same approximately six-minute
  timeout as the DJ profile. The exact MJ-12D specification confirms the
  feature; the interval is a family-based approximation, not a timing claim
  for a physical unit.

## Audit scope

The half-hour interval was a read-only audit window with manual and automated
checkpoints, not an uninterrupted run. The computer went offline between
checkpoints and the remaining scheduled reference batches were replayed against
the pinned, unmodified v4.26.19 baseline before release verification. Historical
Android-derived assertion failures were treated as investigation leads, not as
new confirmed calculator differences. The official CW error recovery example,
14÷0×2 followed by cancellation and insertion of 1, still gives 2.8.

Verification used real offscreen Swing components, headless Java, manual-based
input sequences and independent numerical oracles. This documents specific
workflows, not full hardware equivalence. Native Windows input/DPI and physical
calculators were not available. The application does not generate Casio QR
payloads. The bundled Windows launcher requires Java 17+.

## Run the checks

From the inner source ZIP, extract the source and run on Linux with a full JDK 17+:

```sh
bash scripts/build_desktop.sh
bash scripts/test_release_candidate.sh
bash scripts/test_responsive_desktop.sh
python3 scripts/test_mode_audit.py
python3 scripts/test_hf10.py
```

On Windows, extract the **separate portable ZIP** into a writable directory and
double-click `Start_ArcMath.bat`. Existing portable user data stays in its old
folder; the new package creates its own local state folder. Before publishing a
tag, run the native Windows smoke check at 125%, 150% and 200%, particularly
DJ 72 ÷ 2, equals and review, and try both scientific Statistics routes.

## Manufacturer references

- [Original CW Statistics](https://support.casio.com/global/en/calc/manual/fx-570CW_991CW_en/using_calculator_apps/statistical_calculations.html)
- [ES PLUS Statistics](https://support.casio.com/global/en/calc/manual/fx-570ESPLUS_991ESPLUS_en/using_calculation_modes/stat.html)
- [CW settings and reset](https://support.casio.com/global/en/calc/manual/fx-570CW_991CW_en/calculator_apps_and_menus/using_the_settings_menu.html)
- [CW radio indicators](https://support.casio.com/global/en/calc/manual/fx-570CW_991CW_en/before_using_the_calculator/getting_started.html)
- [MJ-12D specifications](https://www.casio.com/in/basic-calculators/product.MJ-12D/)
- [DJ-120D family guide](https://www.casio.com/content/dam/casio/global/support/manuals/calculators/pdf/004-en/d/DJ-120D_JJ-120D_MJ-100D_MJ-120D_WB_EN.pdf)
