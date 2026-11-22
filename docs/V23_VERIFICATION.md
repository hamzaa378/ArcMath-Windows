# NovaCalc 2.3 verification report

## Passed locally

- 1,907 Java math / regression assertions: all 1,874 inherited checks and 33 new TABLE model/range tests.
- Android Java UI source compiles with the project's minimal API signature stubs. Not a full Android SDK build.
- Static geometry: ES portrait 46 keys, CW portrait 41, ES landscape 46, CW landscape 44; 14 virtual viewport transformations checked for each layout.
- Launcher resource checks: manifest `@mipmap/ic_launcher`, adaptive/round XML, monochrome layer, five density bitmaps, transparent adaptive foreground.
- Existing v2.2 manual-route and v2.0 LCD source checks.

## Requires Windows / Android device

1. Run `powershell.exe -ExecutionPolicy Bypass -File .\scripts\build_windows.ps1` from extracted project. Confirm `BUILD SUCCESSFUL` and `app\build\outputs\apk\debug\app-debug.apk` exists.
2. Install APK and check home screen and app drawer for the new icon. Clear launcher icon cache if needed.
3. Select ES profile: `2`, long-press `×`, `3`, `=` should give `8`. Repeat with SHIFT then × and ordinary short-press multiplication.
4. Select CW profile and test the same three power paths, ending with EXE.
5. CW Table: change f(x), g(x), Table Type, range; edit x with EXE; tap cell; insert/delete row; recalculate; check 30/45 row limits.
6. ES TABLE: check Start/End/Step and read-only table; AC returns to function entry; reject more than 30 rows.
7. Test at least one small-screen phone, one tall phone, landscape, and a tablet. Verify directional pad, tap hitboxes and bottom-row keys remain usable.
8. Repeat calculations after screen rotation and app relaunch, and compare expected numerical formatting to the chosen physical model.

**Not verified locally:** Gradle assembleDebug, APK installation, adaptive launcher clipping, physical touch latency, TalkBack, firmware-level numeric parity.
