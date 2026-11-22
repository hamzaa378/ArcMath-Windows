# v4.21.2 test evidence

- **v4212_focus:** PASS: 22 Enhanced graph slot UI/profile-isolation assertions
- **old_focus:** PASS: 10 v4.21.1 Enhanced value-table UI assertions
- **engine_full:** PASS: 28 Enhanced graph persistence and aspect-ratio engine assertions
- **ui_full:** PASS: 22 Enhanced graph slot UI/profile-isolation assertions
- **crash_full:** PASS: 30 v4.21 Enhanced extra-curve trace assertions

All three inherited scripts were run and their process status files recorded exit code 0. The v4.21.2 focused tests were rerun after the final enhanced snapshot change. Crash-safety log includes deliberately injected renderer errors, which are expected recovery tests. Android SDK native build and real-device parity were **not** executed.
