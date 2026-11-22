# ArcMath Studio v4.21.7 — Advanced Studio redesign / continuation guide

## Release and rollback
- Source candidate produced from the user's `ArcMath_Studio_Android_v4_21_6_Advanced_Regions_Geometry_Source_PREDEVICE.zip` (not from a regenerated project).
- The previous v4.21.6 source is unchanged and remains a rollback package. User reported a successful native debug APK build of v4.21.6 after installing Android SDK Platform 36. **That success does not validate the new v4.21.7 changes.**
- Package: `app.arcmath.studio`; `minSdk=26`, `compileSdk=targetSdk=36`, versionCode 42107, versionName 4.21.7.
- AST math engines, existing four physical-style calculator behaviors, NCG1–NCG5 workspace encoding, and three graph save slots are retained.

## Improvements included
1. Independent **Advanced Studio** six-tile home: Graph, Functions, Analyze, Data, Files, Scientific. Enhanced no longer automatically opens the physical CW HOME on selection.
2. Advanced graph footer switches to **Plots, Analyze, Data, Files, View, Zoom +, Zoom −, Studio**, instead of a one-tap flat list of 49 items. Legacy GRAPH_OPTIONS and All tools remain to preserve regression routes.
3. Contextual Plots (18), Analyze (14), Data (8), Files (3) and View (7) groups. 2D regions and y inequalities use a one-sheet form with the comparison operator in the same editor, removing two intermediate comparator menus from normal Studio use.
4. Android native multi-field forms for `ENHANCED •` / `ADVANCED •` graph work, displaying every entry in one scrollable editor. On validation failure inputs stay editable and the confirmation button does not dismiss the editor. The old calculator form is used only in headless Android-stub tests.
5. Physical-mode LCD forms retain their original button navigation; tapping a form's value field (or parameter-page header) explicitly opens the same all-fields Android editor. This is optional, not an override of EXE/arrow hardware behavior.
6. Advanced no longer displays CW-style HOME in its primary navigation; CW-labelled menu titles become Advanced titles in the enhanced profile. Physical CW's own HOME and menu behavior are retained.
7. Button-art adjustments: non-Plus Classic receives a silver-blue housing and navy keys; Business Review receives a light AC and DISP cap with dark ink; Compact DISP uses a lighter surface. Functional key maps unchanged. Review of original ES/CW and business keypad arrangement was used as a reference, without reusing external logos/assets.
8. Graph toolbar hit-test now accounts for drawn sequence/2D-region legend lines, reducing incorrect graph-coordinate touches when many overlays are plotted.
9. Versioned test `V4217AdvancedStudioUiTest.java` covers navigation, menu grouping, single-sheet fallback dispatch and four-mode isolation.

## Key code files
- `app/src/main/java/com/novacalc/app/MainActivity.java`: Studio routing, category menus, native multi-field form, new inequality editors.
- `app/src/main/java/com/novacalc/app/ui/CalculatorSkin.java`: Studio dashboard rendering/touch, graph footer, independent header, basic key artwork.
- `app/src/main/java/com/novacalc/app/ui/CommercialCalculatorScreen.java`: Business keypad cap colors, layout retained.
- `app/src/main/java/com/novacalc/app/math/EnhancedGraphWorkspace.java`: **Unmodified** numerical engine and NCG1–NCG5 persistence.
- `engine-tests/V4217AdvancedStudioUiTest.java`: new regression assertions.

## Verification caveats
- Java source compiles using local Android API signature stubs. This is not the same as an Android Gradle build.
- New v4.21.7 Studio UI assertions passed; inherited v4.21.4 and v4.21.5 production UI tests passed during this work. Full historical script exceeded local execution limit and is **not** claimed passed here.
- Actual Android native `AlertDialog` field rendering, keyboard focus, accessibility, scaling in landscape, manufacturer-specific artwork and touch behavior require manual device acceptance.
- No changes to mathematical algorithms; no new graph engine capability is claimed for v4.21.7.
- Legal/IP review is still required before publishing. Brand/model artwork is not formally cleared.

## Windows fresh-session verification
Open PowerShell and adapt the project folder path if necessary:
```powershell
$env:ANDROID_HOME = "$env:LOCALAPPDATA\Android\Sdk"
$env:ANDROID_SDK_ROOT = $env:ANDROID_HOME
Set-Location "$env:USERPROFILE\Downloads\ArcMath_Studio_Android_v4_21_7_Advanced_Studio_Redesign_Source_PREDEVICE"
Test-Path "$env:ANDROID_HOME\platforms\android-36\android.jar"
powershell -NoProfile -ExecutionPolicy Bypass -File .\scripts\test_v4217_focus.ps1
powershell -NoProfile -ExecutionPolicy Bypass -File .\scripts\run_gradle.ps1 assembleDebug
```
Run the unskipped `build_windows.ps1` to execute the long historical suite, new v4.21.7 UI source test, and Android build together.

## Device acceptance priorities (must record PASS/FAIL)
1. Startup selector → Advanced displays Studio dashboard, *not* CW HOME. Tap all six tiles portrait and landscape; confirm correct screen.
2. Graph footer actions: each tap selects its intended category on portrait/landscape. Panning and tracing at different legend counts; functions and regions overlap.
3. Add functions, 2D region AND/OR, inequalities, parametric/polar plots through one-sheet forms; use hardware/software keyboard, rotate mid-entry, test invalid expressions and retry without data loss.
4. From Scientific Classic and Scientific Menu, open function and multi-parameter LCD forms; tap the editable value or header to edit fields in one screen; verify original keypad/EXE flow still works.
5. Compare Classic/Menu/Business Review/Business Compact button art against photos of each **correct original non-Plus model**, on two phone DPIs. Check legends, colors, key size, no clipping, no overlapping or unresponsive touch targets.
6. Save and load workspaces made in v4.21.4/5/6 (NCG3/4/5), then save v4.21.7, reopen after process death. Keep physical modes' data independent.
7. Test Android 8 (API 26), Android 16 (API 36), font scaling, screen readers, IME behavior; report device model and test logs.

## Remaining work
- True native Compose/Material multi-pane graphs and full TalkBack semantics for canvas tiles are not done.
- No new adaptive implicit contours, integrated editable graph/table view or CAS added in this release.
- More systematic manufacturer-model art verification and native touch screenshot tests are needed.
- Physical device, emulator and Play pre-launch results are still outstanding.
