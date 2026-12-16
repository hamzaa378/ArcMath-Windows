# Responsive Desktop Update

On top of the v4.26.19 Equivalence Fix release. The JAR's internal
version is unchanged for launcher compatibility. No GitHub push was made.

## Fixed in this release

- Window sizing uses the current display's usable work area, including OS
  insets, rather than assuming a 590-pixel desktop. Auxiliary workspace
  paths cannot reimpose the old 620-pixel minimum. A monitor-configuration
  change rechecks the bounds. F11 remains an optional way to hide chrome.
- DJ-120D and MJ-12D distribute keypad space explicitly instead of allowing
  GridBag to collapse controls. The original case proportions, six-column
  layouts, double-height plus, check/review routing, and accessible key names
  are retained. Selectors, LCD, key labels and the tape adapt to available room.
- The profile chooser uses a real scrollable viewport when too short.
  Keyboard focus scrolls the selected card into view. Tabs choose labels
  that fit, keep the full names in tooltips, and their numbers match Ctrl+1–5.
- Scientific LCD type size is retained across profile switches and saved.
  Fractions, radicals and scientific notation now respond to the type scale
  within the available LCD area. Long numbers still fit their result regions.
- CW linear Calculate and Complex screens now use the Normal/Small Font
  setting, allowing four or six lines with replay context. The setting is not
  applied to natural textbook inputs. This is a manual-based implementation,
  not pixel equivalence across all CW app screens.
- CW Settings > System Settings > Contrast uses the left/right keys and
  previews the change. OK returns to System Settings; the level is persisted.
  Desktop LCD colors emulate the adjustment without changing system brightness.

## Additional issues found

| Finding | Reproduction and status |
| --- | --- |
| Advanced dashboard cramped at short heights | At a 764×379 logical client, open Advanced > HOME. Previously, Diagnostic was a 19-pixel-tall two-line tile. It now has a 46-pixel row and can be scrolled fully into view. **Fixed.** |
| Business display loses leading digits visually at small sizes | At an 895×442 logical client, enter twelve 9s on the DJ profile. The old display held all digits in the model, but the label required 240 logical pixels while the LCD offered 124. The new LCD fits the full number. **Fixed.** |
| CW Settings & Data reset changes Auto Power Off | Select 60 Min., then run Settings & Data reset. ArcMath goes back to 10 Min.; Casio documents this reset as preserving Auto Power Off and Contrast. **Documented, not changed in this update.** |
| CW QR preference has no complete output workflow | QR Version can be saved, but no matching calculator QR display route was found in the desktop source. ArcMath's setting defaults to Version 3; the original CW guide identifies Version 11 as default. **Documented, not changed.** |
| Very short clients are still cramped | Controls remain clickable in the stress sweep, but the 764×379 normal DJ keypad is small. F11 gives it more room. **Usability limitation, not a missing-key failure.** |

## Verification and limits

- Sample workflows: 80/80 passed, up from 77/80, across 16 viewport/scaling simulations × 5 profiles. The focused responsive suite passed 948 assertions. Each scientific mode
  was opened by a mouse click at each setting (336 route checks); both
  scientific profiles calculated 12×3 and Advanced plotted x².
- Commercial follow-up included both F11 states, actual mouse events,
  all 68 labelled business controls across the two profiles, use of the 7
  key, equals, review, long output, and tape off/on at compact sizes. The
  smallest normal DJ button is 13 logical pixels at 764×379, 21 at 895×442,
  and 33 at 1077×537. Passing mouse replay does not make 13 pixels comfortable.
- Regression sources and before/after logs are in the release deliverable.
  To run: full JDK 17+, build the JAR with `bash scripts/build_desktop.sh`,
  then `bash scripts/test_responsive_desktop.sh`. The optional argument to
  the test script is an absolute path for fresh captures and size logs.
- This is actual Swing layout, events and rendering in headless Linux with
  synthetic 100%–250% device-pixel scaling. No native Windows DPI or
  physical calculators were available. Work-area calculation was exercised
  with synthetic bounds; live per-monitor transitions remain unverified.

Official references: [CW settings, reset and MultiLine Font](https://support.casio.com/global/en/calc/manual/fx-570CW_991CW_en/calculator_apps_and_menus/using_the_settings_menu.html),
[CW contrast controls](https://support.casio.com/global/en/calc/manual/fx-570CW_991CW_en/before_using_the_calculator/getting_started.html),
[CW calculation replay](https://support.casio.com/global/en/calc/manual/fx-570CW_991CW_en/basic_calculations/calculation_history.html),
and [CW QR function](https://support.casio.com/global/en/calc/manual/fx-570CW_991CW_en/using_qr_code_functions/using_qr_code_functions.html).
