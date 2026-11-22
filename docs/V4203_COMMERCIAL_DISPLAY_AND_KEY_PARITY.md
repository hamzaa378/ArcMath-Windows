# NovaCalc Android v4.20.3 — DJ-120D / MJ-12D display and key parity

Status: **Android source preview; real Android SDK build and physical-device acceptance outstanding.**

## Source version

- Based on the v4.20.2 standalone commercial modes.
- `versionCode 42003`, `versionName 4.20.3`, `minSdk 26`.
- No functional changes to fx-991ES, fx-991CW or NovaCalc Enhanced. Their original menu, keyboard, parser and graph implementations remain unchanged.
- DJ-120D and MJ-12D remain standalone modes on the **five-choice main calculator selector**, not Enhanced Tools apps.

## Functional changes

1. **Physical DISP programming:** After pressing `AC`, hold `DISP` on either commercial keypad to enter the `SET` interface. Use `▲` and `▼` to cycle the available group formats and `DISP` to save the first and then the second format. `C` cancels; `AC` resets the current calculation. Pressing ordinary `DISP` toggles the saved formats. The existing accessible `GROUP / DISP` dialog remains available as a mobile convenience.
2. **LCD indicators:** While reviewing an entry, preserve the `M` and `GT` indicators when their registers are nonzero; retain `REV`, `CRT`, and `ANS` as appropriate. An in-progress DISP format setup displays a `SET` indicator and a sample grouping preview.
3. **MJ keypad geometry:** Align the top four review keys over the rightmost four columns of the physical six-column layout, rather than stretching those keys across the full width. Preserve the single tall `+` button and all original keys.
4. **Input limit:** Bound physical entry by 12 keyed digits, counting fractional zeros. Additional digits and multi-zero presses are rejected atomically when the display is full. Existing higher-precision internal calculation values are not truncated by this input change.
5. **Auto Review:** Restart from the first recorded step for both DJ-120D and MJ-12D, even when the user previously inspected a later step. Review remains cancelable by the existing controls.
6. **Android API-stub contract:** Add the platform-equivalent public `View.setOnLongClickListener` and `View.performLongClick` signatures to the test stub, then exercise the actual DISP long-click callback.

## Manual grounding

- Casio DJ-120D / JJ-120D / MJ-100D / MJ-120D English guide: https://www.casio.com/content/dam/casio/global/support/manuals/calculators/pdf/004-en/d/DJ-120D_JJ-120D_MJ-100D_MJ-120D_WB_EN.pdf
- Casio MJ-12D English / Hindi guide reproduced online: https://5.imimg.com/data5/SELLER/Doc/2025/12/570042945/YR/NP/SP/116455108/casio-mj12d.pdf
- Official product specifications: https://www.casio.com/in/basic-calculators/product.DJ-120D/ and https://www.casio.com/in/basic-calculators/product.MJ-12D/1000/

## Acceptance tests

- `V4203CommercialDisplayAndKeyTest`: 76 deterministic assertions covering both models, the DISP state machine, number-grouping preview, 12-digit capacity, review display indicators, AUTO REVIEW rewind, alternate formats, model separation and valid session restore.
- `V4203CommercialDisplayUiTest`: 26 Android API-stub UI assertions covering real Java `Button.performLongClick` dispatch, SET navigation, restored normal entry, and AUTO REVIEW starting from step one.
- Both tests are registered in the Java shell regression scripts and the Windows build script.
- Inherited mathematical, UI and crash-safety suites should also pass for acceptance. See test logs when included in the ZIP.

## Remaining limitations: not 100% physical parity

- Physical-device APK build, screenshots, fonts, physical key feel, fast tap/key rollover and viewport clipping have **not** been verified by this source-level package.
- Numeric format preview labels A/B/C/Indian are software representations; exact regional separators and font geometry still need side-by-side verification on physical examples.
- The optional `TAPE`, `GROUP / DISP`, and `REAR RESET` utility controls are app conveniences rather than front-panel keys.
- Auto Review timing is software-defined (500 ms per step) and not calibrated to physical models.
- Advanced CORRECT sequences, post-overflow recovery, model-specific rounding at all boundaries and the physical response to editing invalid history still require exhaustive hardware differential tests.
- Neither calculator includes DJ-120D Plus / MJ-120D Plus-specific 300-step behavior.

## Windows build

Extract to a new directory and run:

```powershell
powershell -NoProfile -ExecutionPolicy Bypass -File .\scripts\build_windows.ps1
```

The script will run the source-level regressions and attempt to produce `app\build\outputs\apk\debug\app-debug.apk`. Android SDK / Gradle compilation and device tests remain outside the verification of this package.
