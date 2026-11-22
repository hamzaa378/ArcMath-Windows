# v4.21.25 feedback handover

## Scope and decisions

Implement consistent physical-key feel through Android's native haptic and optional click-sound mechanisms in all five profiles. Vibration is enabled by default, sound disabled by default. Both use existing `MainActivity.getPreferences(0)` keys (`haptic`, `keySound`), preserving upgrades and user choices from older versions. No user consent prompt or VIBRATE permission is needed for `View.performHapticFeedback`.

## Files and responsibilities

- `ui/KeyFeedback.java`: consolidated system haptic/sound behavior, checked against ringer profile (normal only for optional sound). OS may still suppress effects due to DND or system settings.
- `ui/FeedbackButton.java`: native button subclass emits exactly one optional feedback event on actual `performClick` including accessibility/keyboard interactions, while disabling Android's extra default button sound.
- `ui/CalculatorSkin.java`: existing key `send` now calls shared feedback without modifying keypad mappings or dispatch semantics.
- `ui/CommercialCalculatorScreen.java`: only approved changes to use feedback buttons and app-level vibration/sound toggles at end of Options. Original keypad specification and `CommercialCalculator` engine are unchanged.
- `MainActivity.java`: 62 native app action buttons now use `FeedbackButton`. App preferences are reloaded into CalculatorSkin when closing a commercial profile. No mathematical engine, graph model, or keypad map changed.
- `engine-tests/android-stubs`: adds audio context service and testable haptic/audio counts for JVM source tests only; not shipped in production APK.
- `engine-tests/V42125UniversalFeedbackTest.java`: verifies defaults, opt-in sound, silent/vibrate suppression, single press, all five mode key paths, and source contracts.
- `scripts/check_v42125_physical_fidelity.py`: compares five protected original sources exactly to v4.21.8.1 and reverse-verifies that the sixth (commercial UI) contains only approved feedback additions; original historical gate retained intact.
- `scripts/test_v42125_focus.{ps1,sh}`: current source test runner; `scripts/build_windows.ps1` now calls it. Legacy scripts remain for historical evidence.

## Device acceptance

See `V42125_DEVICE_ACCEPTANCE.md`. Device-specific haptic strength/availability, OS settings, silent/DND behavior, accessibility and vendor effects cannot be inferred from JVM stubs. Never certify sound/vibration without a real device.

## Compatibility and release gate

Android 8.0/API 26 minimum, API 36 compile/target, JDK 17 and Gradle 8.11.1 unchanged. Native package ID unchanged. Preserve the last user-reported native-build baseline until this release passes installation and device testing. Historical physical calculator functions are not extended. All advanced extra math stays in Advanced.
