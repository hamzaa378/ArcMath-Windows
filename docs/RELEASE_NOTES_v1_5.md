# Release notes — v1.5

Source baseline: NovaCalc v1.4. Main improvements: statistics table instead of CSV input, mode-specific ES/CW variable controls, color-coded SHIFT/ALPHA keys, CW yellow variable shortcuts, CW keypad order correction, nested CW SETTINGS with BACK, first-page ES SETUP numeric routes, physical ES STO/RCL prompt, and in-stat variable insertion.

### Verification performed

651 pure-Java regression checks passed, Android UI compiled against minimal signature stubs, static menu/wiring and keypad geometry checks passed. **Not** verified: real Android Gradle assembleDebug build, APK installation, accessibility with TalkBack, Android 10/11/12/13/14/15+ runtime behavior, actual physical-screen tap comfort.

### Known gaps

No full edit-in-place two-dimensional MathIO; no genuine QR handoff; no claim of identical proprietary calculator firmware/menu parity; not every LCD operation matches the physical device; some mathematical modes use generic coefficient-entry fields. The CW QR-labelled key supplies a clearly labeled offline plot alternative. Native key fallback still uses Android controls rather than the drawn keypad. See FEATURE_AUDIT.md.
