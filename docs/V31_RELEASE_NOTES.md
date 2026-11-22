# NovaCalc v3.1 — source release notes

**Baseline:** user-provided and previously consolidated NovaCalc v3.0 source. No underlying file was silently removed. This release adds editable display preferences and a substantially larger optional generated TABLE. Original ES and CW must continue to be tested separately.

## Implemented

1. Portrait LCD grows from 182 virtual pixels (`80..262`) to 193 (`68..261`). Display-only title geometry and cell touch coordinates are updated together.
2. Number table shows **Auto (usually 8)**, 4, 6, 8 or 10 rows. Selected-row highlighting, selection and scrolling use the same `TableDisplayOptions` layout dimensions; no fixed four-row hit testing remains in TABLE.
3. Physical TABLE caps stay at ES 30, CW 45 single and 30 paired by default. NovaCalc-specific 100/250/500-row mode requires explicit opt-in in settings. Inclusive range generation enforces the selected cap; buffer storage supports up to 500 rows.
4. Numeric CW keys have more rounded physical-looking keycaps, borders and shadows. The other keycaps have raised edges. CW SETTINGS has its own labelled key, and its official menu order is preserved before the NovaCalc extension branch.
5. Yellow SHIFT labels increase from around 9 to 11.5 logical units by default. Compact and Large modes provide +/- 1.3 units. Long legends compress horizontally to fit the key rather than reducing the height.
6. CW Calc Settings order follows the original: Input/Output, Angle Unit, Number Format, Engineer Symbol, Fraction Result, Complex Result, Decimal Mark, Digit Separator. CW System Settings has Contrast, Auto Power Off, MultiLine Font, and an explicitly labelled NovaCalc-only extension entry. No QR behavior is attempted.
7. SETTINGS is accessible while viewing the CW TABLE and other applicable calculator app screens. HOME → SETTINGS intentionally opens Get Started as on the original device.
8. Reset branches now require confirmation and differentiate Settings & Data from Variable Memory and Initialize All. Active v3.1 Android settings and key feedback persist using SharedPreferences.
9. A 10/60-minute inactivity off checker is implemented using Android main-thread view scheduling. Contrast changes the simulated LCD background, normal/small line font changes linear input and result fonts. SI engineering output is a partial independent approximation.

## Verification and release discipline

- Original 2,290 Java regression assertions retained, plus the new v3.1 table/settings regression suite (reported in the check output).
- Android Java UI source compilation against minimal, source-maintained Android signature stubs.
- Source geometry checks and menu/table integration checks (static; touch/display screenshots not proven).
- **Not confirmed:** native Android Gradle build, emulator installation, APK runtime smoke tests, pixel-by-pixel comparisons with original fx-991ES/fx-991CW or TalkBack focus on drawn keys.

A source compile against API stubs is **not** an Android build. Do not call this release APK-verified or physical-calculator identical before completing `V31_DEVICE_ACCEPTANCE.md`.
