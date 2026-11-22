# ArcMath Studio Android v4.21.9 — Development and verification handover

Date: 2026-11-16. Base: corrected v4.21.8.1 pre-device source. This is a complete *source* candidate, not a device-verified APK. Last user-reported native APK build success remains v4.21.6. v4.21.9 has NOT been native-built on this host.

## Non-negotiable calculator separation
- **Scientific Classic (original fx-991ES, not PLUS):** ONLY functions, menus and key behavior of its original reference hardware; no practical tools, graph studio, modern conveniences or app-specific shortcut panels on its calculator surface.
- **Scientific Menu (original fx-991CW):** same strict behavior, including CW HOME, SETTINGS, CATALOG, menus and scientific apps, *no Advanced graphing or financial tools*.
- **Business Review (DJ-120D):** separate commercial engine; 12-digit arithmetic, 150-step check, review/correct, independent GT/memory; no financial/planning toolboxes added.
- **Business Compact (MJ-12D):** independent 12-digit commercial model; review/correct, key geometry and memory preserved; no Advanced toolboxes added.
- **Advanced (ArcMath Studio):** exclusively owns graphing, datasets, practical tools, native multi-field forms and modern expression workbench.

This release leaves the following source files BYTE-IDENTICAL to v4.21.8.1: CalculatorProfile.java, CommercialCalculator.java, PhysicalKeyMap.java, PhysicalMenus.java, CommercialCalculatorScreen.java, CommercialKeypadLayout.java. Their SHA-256 baselines are in `docs/V4219_PHYSICAL_MODE_HASHES.sha256` and enforced in Windows/Linux test scripts. `CalculatorSkin.java` contains Advanced-only redraw and blocks the v4.21.7 all-fields form header shortcut in the four physical profiles. `MainActivity.java` guards that event and the tool menu.

Official hardware sources for later visual/manual parity checks:
- fx-991ES original: https://support.casio.com/pdf/004/fx-115ES_991ES_Eng.pdf
- fx-991CW: https://support.casio.com/global/en/calc/manual/fx-570CW_991CW_en/index.html
- DJ-120D: https://www.casio-intl.com/asia/en/calc/products/DJ-120D/
- MJ-12D: https://www.casio-intl.com/asia/en/calc/products/MJ-12D/
These reference materials do not authorize copying manufacturer brand names or decorative art into a publishable product. The Advanced app's public-facing identity is provisional and needs a trademark/design review.

## Implemented Advanced improvements

1. **Eight-tile Studio dashboard**, sized for portrait (2×4) and landscape (4×2): Graph, Examples, Functions, Analyze, Data, Tools, Files, Scientific. Tools and Examples are now visible from the dashboard. The older ADV_CALC event remains a legacy dispatcher compatibility path only; visible Scientific opens a separate native workbench rather than the CW HOME screen.
2. **Native scientific input sheet** uses the existing AST `MathIOEvaluator` to evaluate direct phone-keyboard expressions. It validates the complete input before changing the expression/Ans/history, shows results on the same sheet, and offers a Plot action that opens a new graph transactionally. Physical calculator AST and UI files are not modified.
3. **13 original graph starters** (`AdvancedPlotRecipes.java`): parabola, sine, damped wave, rational pole, Gaussian, projectile, implicit circle/ellipse, parametric ellipse, polar rose, parabola shading, exterior disk, half-disk intersection. Every recipe is runnable in degrees/radians/gradians, can be added to an existing plot if within the graph limit, or opened as a fresh graph, with a description first.
4. **Single-session graph undo** reverses the last sample replacement/addition from the Files menu, without rewriting a saved manual workspace. It is intentionally not a full multi-operation history. A failed recipe leaves the original graph unchanged.
5. **Crash-safe automatic Advanced graph recovery**: saves only on pause, mode switch, Studio return or explicit example action. Reopens the saved NCG5 snapshot on reentering Advanced; corrupted recovery data is ignored without deleting manually saved slots. Manual Workspace 1–3 Save/Load remain unchanged and compatible with NCG1–NCG5. Existing workspace angle units are retained when adding recipes.
6. **Cross-mode fix**: physical LCD form-header taps are no longer allowed to open the additional all-fields Android editor; Advanced-only forms retain it. The physical keypad/touch maps otherwise remain unchanged.

## Main source responsibilities
- `app/src/main/java/com/novacalc/app/MainActivity.java`: Advanced Studio dispatch, native scientific workbench, graph recipes, session recovery, physical-mode feature guards.
- `app/src/main/java/com/novacalc/app/ui/CalculatorSkin.java`: 8-tile Advanced home, responsive touch targets, Advanced-only form-header event.
- `app/src/main/java/com/novacalc/app/math/AdvancedPlotRecipes.java`: independently testable graph examples and transactional candidate creation.
- `app/src/main/java/com/novacalc/app/math/EnhancedGraphWorkspace.java`: retained NCG5 math/geometry/persistence engine; new angle-unit accessor.
- `app/src/main/java/com/novacalc/app/ui/PracticalToolsPanel.java`: Advanced-only everyday-tool native form.
- `engine-tests/V4219AdvancedPlotRecipesTest.java`: 319 source-level plot/angle-unit/serialization assertions.
- `engine-tests/V4219AdvancedRecoveryUiTest.java`: 33 UI dispatch, AST, recovery, undo, and isolation assertions.
- `scripts/check_v4219_physical_fidelity.py`: verifies original-mode immutable sources and Advanced-only guards; no hardware behavior altered.

## Test results and evidence
- **319 / 319** new Java mathematical recipe, scene, and NCG5 round-trip assertions PASSED (three angle units plus edge cases).
- **33 / 33** new Advanced source/UI integration assertions PASSED under Android signature stubs.
- **26 / 26** inherited v4.21.8.1 physical-mode isolation assertions PASSED.
- **6 / 6** static physical engine/key-layout hashes match the v4.21.8.1 baseline; verified from this archive.
- **4,079 / 4,079** inherited practical mathematics assertions PASSED in the focused run before the environment timed out.
- Inherited v4.21.4, 4.21.5, 4.21.6 and 4.21.7 focused suites passed before the v4.21.8 stage; the combined v4.21.9 shell command timed out after the practical math test. The v4.21.8 UI portion was subsequently run separately and PASSED. No full end-to-end re-run is claimed.
- Android Java application compiles against signature stubs. This is NOT a native Android SDK build.
- **NOT RUN:** v4.21.9 Gradle assembleDebug, phone APK install, portrait/landscape visual acceptance, and all historical engine regression cases end-to-end in one execution.

## Windows commands (fresh PowerShell)
```powershell
Set-Location "$env:USERPROFILE\Downloads"
Expand-Archive -Path '.\ArcMath_Studio_Android_v4_21_9_Advanced_Recipes_Recovery_Fidelity_Source_PREDEVICE.zip' -DestinationPath '.' -Force
Set-Location '.\ArcMath_Studio_Android_v4_21_9_Advanced_Recipes_Recovery_Fidelity_Source_PREDEVICE'
$env:ANDROID_HOME = "$env:LOCALAPPDATA\Android\Sdk"
$env:ANDROID_SDK_ROOT = $env:ANDROID_HOME
Test-Path "$env:ANDROID_HOME\platforms\android-36\android.jar"
powershell -NoProfile -ExecutionPolicy Bypass -File '.\scripts\test_v4219_focus.ps1'
powershell -NoProfile -ExecutionPolicy Bypass -File '.\scripts\run_gradle.ps1' assembleDebug
```
For the extended full Windows historical suites AND build, run `powershell -NoProfile -ExecutionPolicy Bypass -File '.\scripts\build_windows.ps1'`. Do not describe a candidate as APK-verified until Gradle succeeds on user's machine. VersionCode `421090`; versionName `4.21.9`; minSdk `26`; compile/target `36`.

## Phone acceptance checklist / open gaps
1. Test all eight Studio cards and graph toolbar in portrait and landscape on at least Android 8 and a recent Android 16 device. Check card text truncation and accessible touch targets.
2. Enter an equation in the new Scientific workbench, evaluate, correct malformed input without losing valid input, then plot. Test actual system IME/back navigation (stubs cannot).
3. Add two examples, undo, switch to CW and DJ, reenter Advanced and verify restored plot. Ensure physical modes cannot view or alter Advanced data.
4. Test parametric and polar examples in DEG/RAD/GRAD and after session restore; verify NCG1–NCG5 manual workspaces can load.
5. Compare original physical keypad photographs/manuals versus four emulator screen captures, including SHIFT/ALPHA legends, spacing and LCD indicators; existing software tests alone do not establish pixel-perfect art or full hardware fidelity.
6. Run native build, install, exercise memory and life-cycle handling. Audit brand/trademark and Play Store compliance separately.

Do not claim CAS, unrestricted 3D plotting, geometry-CAD, hardware-exact art, or a completed high-end graphing-calculator replacement. These remain separate future workstreams.
