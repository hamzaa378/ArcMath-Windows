# NovaCalc Android v4.20.1 — DJ-120D / MJ-12D behavioral upgrade

## Compatibility promise

Both commercial models remain **separate top-level modes** in the five-choice
startup selector. They are not part of Enhanced Tools. The original fx-991ES,
fx-991CW and Enhanced calculation code, menus, keypad skin and graphing code
are unchanged from v4.20.0. `MainActivity` has only commercial-state persistence
and its lifecycle hook added.

This is an Android **source release candidate**, not a real-device-certified
Casio clone. The Gradle/native APK build and Android phone acceptance tests
still have to be done on a machine with Android SDK Platform 35.

## Features implemented in this increment

1. **Casio's MU price-to-profit continuation**: `120 MU 25 %` displays 160;
   pressing `=` displays 40 profit without double-adding 40 to GT. The prior
   `MU` profit-inspection shortcut is also retained for compatibility.
2. **A real two-press DJ GO TO sequence**: press GO TO, enter a step number,
   then GO TO again. `C` cancels, invalid inputs are bounded, and MJ-12D
   cannot enter GO TO. Step count remains limited to the first 150 steps.
3. **Independent memory/GT two-key behavior**: only consecutive `MRC` or `GT`
   presses clear their corresponding register; unrelated keys break the
   second-press sequence. `AC` preserves independent memory and GT.
4. **DJ-120D final-value rounding**: CUT/UP/5/4 with the DJ physical decimal
   selector affects calculated values reused in subsequent operations; F
   remains floating. DJ ADD2 input is preserved. MJ does not acquire DJ
   rounding switches or a 000 key.
5. **Review/CORRECT fixes**: the first operand can be changed, as can later
   values and supported operators. Percentage and square-root replays are
   handled, and invalid edits are rejected transactionally rather than
   corrupting the recorded calculation. Markup cost and margin are now
   represented in the recorded steps for correction.
6. **Grand Total consistency after correction**: when the result of a
   reviewed calculation changes, only the difference in the sale amount is
   reflected in GT. MU profit inspection is not counted as a second sale.
7. **Session restoration**: each commercial engine has a distinct, bounded
   serialized state. After an Android lifecycle pause, both states are saved
   to private preferences and restored on next activity creation. The saved
   values include memory, GT, ongoing calculation, history, grouping and DJ
   rounding selectors. A snapshot for one model cannot be loaded by the other.
8. **Keypad/layout improvements**: on each commercial keypad the oversized
   `+` is a single tall key spanning the two bottom rows, matching its
   physical location. The DJ subtraction key is restored to the correct
   position. GO TO and AUTO REVIEW have legible two-line labels and accessible
   names; LCD numeric values are right-aligned. The MJ mode no longer shows a
   non-existent ROUND/DEC selector.

The optional software review tape and preset-setting dialogs are NovaCalc
conveniences, not physical Casio buttons. No tax keys were added to the
MJ-12D: the distinct **MJ-120D** has a different keyboard and tax features.

## Regression verification in this environment

| Suite | Result |
|---|---|
| Java source compilation against Android 8+ API signature stubs | PASS |
| `scripts/test_engine.sh` (entire inherited mathematical suite) | PASS |
| v4.20 commercial manual/edge tests | 102 PASS |
| New v4.20.1 commercial parity, correction and snapshot tests | 79 PASS |
| Commercial deterministic mixed-key randomized actions | 25,000 PASS |
| `scripts/test_ui_paths.sh` (entire inherited UI suite) | PASS |
| New commercial lifecycle / GO TO / isolation assertions | 13 PASS |
| `scripts/test_enhanced_crash_safety.sh` | PASS |
| Native Gradle assembleDebug | NOT RUN: no Android SDK here |
| Android devices and physical Casio comparisons | NOT RUN |

**Build on Windows:** from this directory, run
`powershell -ExecutionPolicy Bypass -File scripts/build_windows.ps1`.
The script now automatically includes the new v4.20.1 test classes.

### Real-device acceptance to perform next

- Confirm a five-mode selector, DJ and MJ model isolation, and correct
  key order/legibility in portrait and landscape on both phones.
- DJ: `120 MU 25 % =` should show 160 then 40, and GT should count only 160.
- MJ: identical markup behavior but without DJ-only rounding, GO TO or 000.
- DJ: calculate `200 + 5 %`, use ▼ to select the first 200 step, press
  CORRECT and enter 300, press CORRECT to finish; the total should be 315.
- DJ: `5 ÷ 3 =` with fixed 2/CUT displays 1.66; with 2/UP or 2/5/4
  displays 1.67. Test subsequent calculations using the shown amount.
- DJ: calculate `120 + 30 =`; GO TO → `2` → GO TO should navigate to step 2.
- Verify MRC/GT behavior with and without intervening keys, and AC retention.
- Switch to MJ, perform a different transaction, exit the app, relaunch and
  verify both models' independent memory, GT, display and recorded steps.
- Check long 12-digit values, localized separators, auto review, rapid key
  presses, keyboard labels, landscape scaling, screen rotation and system
  text scaling against physical key behavior.
- Ensure fx-991CW Base-N, fx-991ES legend artwork/Ans, and Enhanced graphing
  continue to operate as before.

## Manufacturer and user references

- Casio DJ-120D product: https://www.casio.com/in/basic-calculators/product.DJ-120D/
- Casio MJ-12D product: https://www.casio.com/in/basic-calculators/product.MJ-12D/1000/
- Casio DJ-120D manual: https://www.casio.com/content/dam/casio/global/support/manuals/calculators/pdf/004-en/d/DJ-120D_JJ-120D_MJ-100D_MJ-120D_WB_EN.pdf
- Casio MU semantics FAQ: https://www.casio.com/intl/support/calculators/faq/article/00/06/83/26/
- Casio MJ-12D product overview: https://www.casio-intl.com/asia/en/calc/products/MJ-12D/
- Owner comments (key size/comfort): https://www.reddit.com/r/CharteredAccountants/comments/1kkworb

The public DJ manual describes GO TO, 150-step review, correction and
number-format presets. The cited Casio MU FAQ specifies the selling-price
then profit sequence. Owner posts help prioritize readable, responsive keys,
but are not used as authoritative evidence of calculation semantics.

## Remaining limitations

- Android-native build/installation, real screen rendering and physical
  keyboard parity have not yet been tested.
- Fixed decimal rounding and correction behavior should be compared to
  actual DJ/MJ hardware for long mixed-operation chains and GT boundaries.
- Review of some memory-key and special multi-operation corrections is not
  fully Casio-certified; failed unsupported edits should leave state intact.
- The two commercial layouts use Android-native controls, not a pixel-perfect
  Casio LCD/font reproduction.
- Saved active sessions use Android private preferences, not a shared file
  that can be read by the Windows/Linux desktop ports.
