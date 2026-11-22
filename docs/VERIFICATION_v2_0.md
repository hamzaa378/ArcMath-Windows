# NovaCalc v2.0 — Verification evidence and unverified boundaries

## Completed in source environment

- Original 1,105 Java calculation/workflow assertions: PASS.
- v2.0 nested MathIO and number-formatting assertions: 310 PASS.
- v2.0 navigation, simulated viewports and Math Box List/Relative Freq assertions: 281 PASS.
- **Total: 1,696 passing JVM assertions.**
- Android Java source signature compilation against bundled minimal API stubs: PASS. This is **not** Android SDK/Gradle compilation.
- Four keypad layouts statically checked with no key/nav overlap or out-of-bounds geometry; 14 synthetic viewport mappings each: PASS.
- Updated v2.0 static source UI/navigation contracts: 24 PASS.

## Not performed here

- Android SDK/Gradle `assembleDebug` or `bundleRelease` of v2.0.
- APK installation, launch, touchscreen taps, long-press, gestures, rotation or crash logs on a device/emulator.
- Pixel-level comparison with physical fx-991ES and fx-991CW hardware.
- Accessibility/TalkBack and external keyboard navigation.
- Usability validation of the pad on the smallest screens (for example 280×500 or 320×568), or all physical DPIs and Android releases.

The user reported that the earlier v1.7 APK runs, which is not evidence of a successful v2.0 build.

## Required Windows build

From project root:

```powershell
powershell.exe -ExecutionPolicy Bypass -File .\scripts\build_windows.ps1
```

A successful build places the APK at `app\build\outputs\apk\debug\app-debug.apk`.

## Manual acceptance matrix

| Device class | Representative viewport | Minimum acceptance checks |
|---|---:|---|
| Compact phone | 320×568 | No offscreen keys; each of four arrows selectable without adjacent key; swipe navigation works |
| Tall phone | 390×844 | Stats labels/values together; fractions start from left; HOME 3×2 tiles |
| Large phone | 412×915 | Key labels legible; CW center OK; rotate without losing selection |
| Landscape phone | 900×600 | Left-side nav pad and LCD work, no key/hitbox mismatch |
| Tablet portrait | 800×1280 | Full viewport; no clipped formula or key; no stretched tap mistakes |
| Tablet landscape | 1280×800 | Four-way pad, HOME, spreadsheet, Math Box table usable |
| Foldable near-square | 2208×1840 | Resize/reflow; taps still map to the drawn glyphs and sectors |

Test physical Android 10/API 29 and modern Android versions, multiple DPIs, display font scaling, system navigation, cutouts, animations, and focus changes. Verify `Settings`/`TOOLS` BACK paths and that a Math Box table can reopen its result-type menu.
