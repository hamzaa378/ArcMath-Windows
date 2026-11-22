# NovaCalc Android v4.19.1 — Base-N crash, ES legend, four-radix arithmetic

## Source origin and scope
Based on the supplied Android v4.19.0 G1 pre-device source, **not** a Windows/Linux port. Keeps the Enhanced G1 graph and its regression tests. Preserves ES/CW physical menu inventories and keypad mappings; changes to physical modes are limited to crash recovery, Base-N screen transition/drawing fixes, and label layout. No new ES/CW apps or Enhanced tools were added in this patch.

## Reproduced root cause
`MainActivity.refresh()` intentionally sends empty angle-unit text while in Base-N. The older `CwLcdIndicators.visible()` rejected this with `IllegalArgumentException: Unknown angle unit: `. This propagated from the Canvas drawing path when selecting ClassWiz Base-N. `CwLcdIndicators` now accepts the *empty string* as a Base-N-specific, no-angle-indicator state, while rejecting unknown nonempty values. Note: this reproduces a source crash path, not yet either user's device log.

## Changes for entry/drawing protection
* Fresh Base-N model and clean transition via `CalculatorSkin.prepareBaseN()`; removes stale overlays before drawing.
* `CalculatorSkin.onDraw()` guards unexpected runtime renderer failures, logs the exception and attempts an actionable fallback screen. It is diagnostic safety, not proof that native crashes (OOM, JNI, OS process termination) cannot occur.
* MainActivity onKey/touch paths log useful stack traces with `NovaCalcCrash` tag, without logging formulas. Decimal/hex/binary/octal errors remain inside the Base-N LCD.
* fx-991ES gold SHIFT and pink ALPHA legends receive separately measured regions; no menu or physical key assignments changed. Additional size/style tests cover narrow portrait, large portrait, and landscape.
* Bumped Android version metadata to 4.19.1 (41901) so the phone's installed version can be distinguished from 4.18.4 and 4.19.0.

## Number system and addition coverage
`engine-tests/V4191BaseNConversionAdditionUiTest.java`: **1,452 assertions** at this revision, covering DEC/BIN/OCT/HEX every-to-every conversion, CW 32-bit and ES 16-bit binary, signed positive and negative values, zero, boundaries, positive overflow, division-by-zero, result retention and arithmetic continuation, hexadecimal SHIFT+3(F), mixed-radix prefixes, screen rendering across three resolutions, and real MainActivity dispatch for ES, CW, and Enhanced profiles.

Representative independent expected outputs:

| Calculation | Expected result |
| --- | --- |
| Binary `11 + 1` | `100` (fixed-width 16/32-bit display) |
| Hexadecimal `1F + 1` | `00000020` |
| Decimal `15 * 37` then HEX | `0000022B` |
| Decimal `15 * 37` then BIN | 555 as a 16- or 32-bit bitstring |
| Decimal `10 + h(10) + b(10) + o(10)` | `36` |
| Hex `FFFFFFFF + 1` (CW 32-bit) | `0` (two's-complement -1 + 1) |
| Decimal `2147483647 + 1` | Math ERROR, recoverable |
| ES BIN `32767 + 1` | Math ERROR, recoverable |
| `1 / 0` in any radix | Math ERROR, recoverable |

These tests use Java and a stub Canvas: no physical phone, real Android graphics driver, or APK installation was involved.

## Repro and acceptance on both phones
1. Uninstall previous test build if necessary, or install a correctly signed **new** 4.19.1 APK via Gradle on a machine with Android SDK 35 and JDK 17/21. This source ZIP does **not** include a compiled APK.
2. Launch -> select **fx-991CW** -> HOME -> **Base-N**. Verify the app does not close. Repeat using the touchscreen icon, not just physical-key navigation.
3. In Decimal input `15 × 37 EXE`, press FORMAT to Hex, then FORMAT to Bin, then FORMAT to Oct and then FORMAT back to Dec. Check that all four displays represent 555.
4. In Hex: `1 SHIFT 3 (F) + 1 EXE` -> `00000020`.
5. In Bin: `11 + 1 EXE` -> 32-bit `...0100`. In Dec: `2147483647 + 1 EXE` -> Math ERROR; AC; `1 + 1 EXE` -> 2.
6. Switch to ES -> MODE -> 4 (Base-N) -> test DEC/HEX/BIN/OCT keys, errors and normal arithmetic. Verify legends and icons at phone default and enlarged font scales; inspect both portrait and landscape.
7. Repeat entering and leaving each other mode, triggering BACK, HOME, AC, menus and multiple quick taps. Look for clipped labels, stale screens, wrong button artwork and touch target mismatch.
8. For a crash, while connected by USB with USB debugging enabled, run: `adb logcat -c`, reproduce, then `adb logcat -d -v time -b main -b crash > novacalc_crash_log.txt`. Filter by `NovaCalcCrash`, `FATAL EXCEPTION`, `AndroidRuntime` and `com.novacalc.app` if necessary. Save device model, Android version, screen size and any accessibility/display-size scaling settings. Redact private information before sharing logs.

## Verification classification
- Existing math/AST tests: expected to rerun locally using `bash scripts/test_engine.sh`.
- Existing UI/menu tests: `bash scripts/test_ui_paths.sh`.
- New Base-N, renderer, ES legend and G1 tests: `bash scripts/test_enhanced_crash_safety.sh`.
- A Java stub compilation and simulated Canvas event are **not** an Android SDK Gradle build, emulator run, or physical-phone signoff.
- The original fx-991ES/CW external manual and screenshot comparison remains pending.
