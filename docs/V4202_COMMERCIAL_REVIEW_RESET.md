# NovaCalc v4.20.2 — Commercial review and memory reset

## Intent and scope

Builds on v4.20.1 without touching existing ES/CW/Enhanced math or UI, and without
changing how DJ-120D and MJ-12D are selected from the main five-mode chooser.
Both commercial models remain independent from each other and from scientific `Ans`.

## What changed

1. **REV ANS indicator:** Reviewing a finalized `=` or `%` result now shows `REV ANS`.
   Ordinary operands show `REV`. `CORRECT` retains its `CRT` indicator.
2. **Rear Memory Clear:** `REAR RESET` is a clearly labeled utility above the
   commercial keypad, not a new physical front key. A confirmation is required.
   It clears the selected model's current transaction, 150-step ledger, M/GT
   registers, and model-specific software display presets. Ordinary `AC` remains
   non-destructive to independent memory and grand total.
3. **Review readiness:** The commercial Android `AUTO REVIEW` cannot start when
   the user is midway through a calculation. The existing runner remains
   stoppable with key input, and is cancelled when leaving the commercial screen.
4. **Saved-state defense:** Unrecognized step operations, nonnumeric history,
   overlong history elements, and invalid pending/constant operators are rejected
   without partly replacing an active calculator session.
5. **Release metadata and Windows hooks:** `versionCode=42002`,
   `versionName=4.20.2`; both new test classes are in the included Windows build
   script and Linux-shell test runners.

## References and separation

- DJ-120D manufacturer guide (includes finalization step, 150-step review,
  `REV ANS`, and recessed Memory Clear):
  https://www.casio.com/content/dam/casio/global/support/manuals/calculators/pdf/004-en/d/DJ-120D_JJ-120D_MJ-100D_MJ-120D_WB_EN.pdf
- DJ product: https://www.casio.com/in/basic-calculators/product.DJ-120D/
- MJ product: https://www.casio.com/in/basic-calculators/product.MJ-12D/1000/
- MJ review background: https://www.casio-intl.com/asia/en/calc/products/MJ-12D/

Manufacturer documentation establishes the general model behavior, but does
not verify that this software has pixel-perfect parity or identical behavior
for every error/recheck case. The `REAR RESET` button is a **software control**
representing the hardware rear switch; it must not be interpreted as a
front-face Casio key. Session-reset display preset defaults are NovaCalc
conventions until independently verified on physical models.

## Test evidence

- `V4202CommercialRearResetReviewTest`: 66 new engine assertions, PASS.
- `V4202CommercialReviewUiTest`: 14 Android-stub UI assertions, PASS.
- Inherited v4.20.1 commercial parity tests, 25,000 deterministic key actions,
  full mathematical and UI tests must pass before the ZIP is delivered.

**Android native build:** not performed in this environment (Android SDK not
installed). **Real device:** not tested. **Real hardware parity:** not certified.

## Windows build

Extract all files into a *new folder* to avoid stale compiled sources. In PowerShell:

```powershell
powershell -NoProfile -ExecutionPolicy Bypass -File .\scripts\build_windows.ps1
```

After building, try:

- DJ and MJ: `20 + 10 =`, press `▼` repeatedly, and verify `REV ANS`
  appears on the last answer step; press `C` to exit review.
- Check `AUTO REVIEW` does not run midway through `20 + 10` before `=`.
- Store `20 + 10 =` with `M+`, then press `AC`: M and GT should remain.
  Choose `REAR RESET` and confirm: M, GT, review history and result reset.
- Set DJ fixed decimal selector and Indian grouping, reset the DJ, and ensure
  the DJ presets revert; confirm MJ's independent session is unchanged.
- Verify ES Base-N/Ans and CW graphics still behave as before.

## Remaining work

A native Gradle build, installation on both Android phones, physical screenshot
comparisons, LCD indicator and exact key artwork parity, 150-step review/correction
corner cases, auto-recheck sounds, key rollover and display scaling tests are
still required. Do not claim total DJ/MJ emulation until those tests pass.
