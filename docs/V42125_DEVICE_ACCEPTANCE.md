# v4.21.25 Android device acceptance checklist

Use a real Android 8+ phone and a new v4.21.25 APK, with system touch haptics enabled. Keep v4.21.24 or the last working APK available for rollback.

- [ ] Fresh install: vibration active on tap in Scientific Classic, Scientific Menu, Business Review, Business Compact and Advanced; sound remains silent.
- [ ] Toggle vibration OFF in Scientific/Advanced; verify all five stop vibrating, including new native Advanced buttons and commercial keys.
- [ ] Toggle vibration ON in a commercial Options page; return to Scientific/Advanced and confirm restored preference.
- [ ] Toggle sound ON; verify one light click per key, no doubled/stacked sounds, and volume is controlled by system sound policy.
- [ ] Set phone to Silent; opt-in click must not sound. Repeat in Vibrate. Return to Normal; sound resumes if app option remains on.
- [ ] Try system touch-vibration disabled and Do Not Disturb; respect OS policy (device variations possible).
- [ ] Hold ▲/▼ review and DISP in Business Review/Compact; hold behavior must work and feedback must not repeat for every auto-review step.
- [ ] Press ON/AC/EXE, SHIFT/ALPHA, MENU/CATALOG, and 0-9 on both scientific profiles; no duplicate action/haptics or lost calculations.
- [ ] Advanced: tap keyboard, graph functions, statistics, CAS, geometry, notebook action buttons; verify click and accessiblity-activated behavior.
- [ ] Change calculator profiles and restart app; both preferences persist while calculations and stored data remain unchanged.
- [ ] Test physical phone, Android emulator, portrait/landscape and accessibility screen reader; verify no crashes or blocked input.
- [ ] Run selected historical calculator regression suite and compare any new issues with the native-build baseline.
