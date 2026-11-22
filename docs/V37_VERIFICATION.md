# NovaCalc v3.7 — Verification boundary

## Completed in the source environment

- Retained mathematical regression suites through v3.6: PASS.
- Retained v3.6 randomized structured MathIO test: **24,279 assertions passed** on this updated source (its dynamic count differs from the previous release because the cursor-snapping implementation changes the number of loop-level balance assertions).
- New `V37MathIOAcceptanceTest`: **36 scenarios, 1,371 assertions PASS**.
- Retained bounded `UiPathReplayTest`: **3,187 menu assertions; 2,982 production key replays; 1,098 menu screens PASS**.
- New `V37MathUiTest`: **44 production key-dispatch assertions PASS**.
- Android Java source `javac --release 17` against local *minimal stub signatures*: PASS.
- Existing static layout/contract scripts: see full command logs in the source checks; these are not Android instrumented tests.
- Clean ZIP integrity: checked at packaging time.

## Not verified

- Android SDK Gradle `assembleDebug` or installable v3.7 APK (SDK/toolchain absent).
- Original fx-991ES and original fx-991CW hardware comparison, photographs, screenshots, menu timing, precision at boundaries.
- Touch comfort at all screen sizes, TalkBack, display density, platform font metrics and performance of extreme 4,000-character input on Android.

## Run locally

```bash
bash scripts/test_engine.sh
bash scripts/test_ui_paths.sh
python3 scripts/check_keypad_geometry.py
python3 scripts/check_v33_catalog_table.py
```

On Windows (JDK 17 and Android SDK installed):

```powershell
powershell.exe -ExecutionPolicy Bypass -File .\scripts\build_windows.ps1
```

Only a successful Gradle build and actual installation warrant a claim that the APK builds and runs on a real device.
