# NovaCalc v2.4 — Verification Scope and Evidence

The **exact source project** provided in the v2.4 archive was tested with:

- Existing Java engine regressions: **1,921** assertions (the dynamic MathIO glyph tests now generate 14 extra checks when operators are correctly split into individual nodes).
- New `V24ParityRegressionTest.java`: **283** assertions for spreadsheet auto/manual recalculation, caches, copy/absolute references, original CW memory/precision, nested MathIO, cursor navigation and expression layout.
- **Total: 2,204 Java assertions passed** (not individual feature completeness proofs).
- Android UI `javac --release 17` compilation against **minimal API signature stubs**: passed, **not** a Gradle/SDK build.
- `check_v24_workflow.py`: **20 static source-integration contracts** passed.
- Existing static geometry across four layouts and 14 viewport sizes passed; launcher resources retained.
- Legacy key/menu/static workflow checks passed.

## Not performed

A native Android SDK `assembleDebug`, emulator launch, full pixel screenshot comparison, accessibility scanner/TalkBack run, Play Store signing, and real phone compatibility tests **were not performed in this environment**. The user's prior builds refer to earlier NovaCalc versions, not v2.4. Do not call v2.4 APK-verified until built and tested on Windows/Android hardware.

## Priority on-device checks

1. CW Spreadsheet: A1=10, B1=`=A1*2`; Auto Calc Off → edit A1 to 30 → B1 still shows 20 → Recalculate → B1 60.
2. CW Spreadsheet: choose Copy & Paste while B1 selected, arrow to B2, EXE; repeat paste; BACK cancels. Check Cut & Paste clears its source.
3. Enter `12` directly into a blank cell (not `1.02`).
4. Enter large 11-digit numeric constant and verify it rounds to ten significant digits.
5. CW TABLE: Table Type change clears rows; Table Range regenerates; changing to another app drops stored range while type remains.
6. MathIO: `1+2` → power → `3`, verify 3 appears above **2**, and `sqrt(9)` caret skips raw root command on entry/exit.
7. Check ES and CW both still fill the screen in portrait and landscape, with visible SHIFT/ALPHA labels and readable arrow hit targets.
