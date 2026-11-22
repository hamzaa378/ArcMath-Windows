# NovaCalc v4.23.4 — CW HOME and ES Statistics corrective release

This release repairs two independently reproduced Windows-vs-Android state/navigation defects without changing the 205-file Android v4.18.3 baseline or adding a second parser.

## Implemented corrections

1. **CW/Enhanced HOME**: HOME now presents three columns × two rows of app icons, six per page, over three pages for thirteen apps. CW HOME > SETTINGS displays its Get Started LCD information page rather than launching global Calc Settings. RIGHT/LEFT move one app, DOWN/UP move by three and follow the exact final-row wrap rules in Android `CalculatorSkin.homeMove`. HOME resets selection to the first app, EXE launches the selected app, BACK/AC exits the selector, and tapping a HOME icon launches it. Numeric keys are not CW app shortcuts. The physical calculator face and 13 app inventory remain intact.
2. **ES MODE**: Original numbered `1` through `8` selection. EXE and arrow keys no longer behave as alternate mode-selection shortcuts. MODE dismisses the open selector, as on Android.
3. **ES Statistics**: AC from the observation grid enters STAT Calc directly; a second EXE on a blank trailing row also enters Calc. The ES STAT Calc SHIFT+1 menu has six categories and the Editor version has seven. Selecting a live statistic from Sum/Var/MinMax now inserts the AST-supported statistics token into STAT Calc rather than opening a standalone desktop results page. Expression evaluation uses the original Java `StatisticsExpressions` and AST evaluator.
4. **CW Statistics**: CW EXE continues to open its own results/options menu, separate from ES behavior. CW and Enhanced still use the same key and mode rules.
5. **Enhanced history**: Ordinary CW history clears on HOME; Enhanced extended history remains across HOME. Existing standard ES behavior is preserved.
6. **Regression tests**: 24 plain-JDK physical controller checks, 116 Android `MainActivity`/`CalculatorSkin` differential checks, and 13 Swing GUI checks. Earlier tests were updated where they explicitly asserted the old incorrect ES/ CW flows.

## Deliberately NOT included

New Enhanced graphical-calculator functions are not implemented. The file `ENHANCED_GRAPHICAL_CALCULATOR_ANDROID_FIRST_PLAN.md` defines Android-first development and acceptance gates, then Windows and Linux parity ports. iOS/macOS development remains postponed.

## Build from source

Windows (Temurin 17+, NSIS 3 required only for Setup):

```powershell
powershell -NoProfile -ExecutionPolicy Bypass -File .\scripts\build_desktop.ps1 -JdkHome 'C:\Program Files\Eclipse Adoptium\jdk-17.0.21.9-hotspot' -Test -Run
powershell -NoProfile -ExecutionPolicy Bypass -File .\scripts\package_windows.ps1 -JdkHome 'C:\Program Files\Eclipse Adoptium\jdk-17.0.21.9-hotspot'
```

Linux:

```bash
bash scripts/test_desktop.sh
bash scripts/test_engine.sh
bash scripts/test_ui_paths.sh
bash scripts/package_linux.sh
```

Windows package builder is intended to generate `desktop\dist\NovaCalc_v4.23.4_Windows_Setup.exe` with **Current user** and **All users** scopes. The Windows EXE/installer must be created and tested on Windows. It has **not** been produced here. The packaged JAR is a portable option that requires Java 17+.

## Verification summary / release gate

- Verified on Linux: Java 17-compatible desktop compilation, JAR self-test, complete desktop regression suite, Android stub UI suite, inherited math/AST suite, actual Xvfb Swing interaction, Linux native app-image, Debian extracted executable self-test.
- The reference Android v4.18.3 205 source files remain byte-for-byte unchanged. Android tests use JVM stubs and do not constitute Android APK/device verification.
- **Still unverified**: native Windows installer scopes, Windows runtime/HiDPI visuals, exhaustive mode-by-mode physical editing parity, Android device rendering, and native installation on additional Linux distributions.
- This is a targeted corrective release, **not** a blanket claim of 100% Android parity. Retain the last v4.23.3 passing build for rollback until Windows acceptance passes.
