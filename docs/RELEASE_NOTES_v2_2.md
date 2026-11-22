# NovaCalc v2.2 — Manual-parity workflow release

This update builds on the last v2.1 Android 10+ source. It is an incremental parity release, not an identical copy of physical calculator firmware or hardware.

## Changes

- CW Distribution now follows the seven-type menu; discrete binomial/Poisson calculations offer **List/Variable**. The List path uses an on-display 45-row `x/P` table, with arrow/EXE input and Edit tools. Normal types go straight to a variable parameter editor. Variable calculations store their result in Ans.
- CW Inequality uses **degree 2/3/4 → inequality sign → coefficient grid → result**, replacing the old CSV field. Official-style `No Solution` and `All Real Numbers` cases are handled explicitly.
- CW one-column menus hide number prefixes and use navigation/EXE; the ES profile retains numeric menu shortcuts.
- Matrix and Vector HOME entries now open variable-status menus instead of help text. Both lists label stored register dimensions or `None`.
- Regression expanded by `ManualParityV22Test.java`, testing 45-row lists, all four discrete distributions, per-row errors, x/P editing and several inequality edge cases.
- Android version updated to 2.2.0 with minimum API 29. The Windows build script now executes the new parity suite.

## Still not complete

Fully native input template editing, every CW and ES menu nesting/state transition, full physical Spreadsheet and Math Box UI, QR handoff, exact output/precision and device-level visual/accessibility parity. For specific evidence and next steps see `MANUAL_VIDEO_COMMUNITY_PARITY_AUDIT_v2_2.md`.

## Build

From a fresh extraction of this ZIP on Windows with JDK 17 and Android SDK:

```powershell
powershell.exe -ExecutionPolicy Bypass -File .\scripts\build_windows.ps1
```

Source validation and JVM tests were run in the authoring environment. A native Android Gradle build and on-device visual parity test have **not** been run there.
