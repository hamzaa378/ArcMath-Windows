# NovaCalc Desktop v4.21 — Detailed implementation and acceptance specification

**Status:** v4.21 Java/Swing desktop face implemented and tested on Linux (Java 21); all original Android v4.18.3 Java math sources retained. Windows native setup and the optional JavaFX wrapper need validation on their respective hosts. This is a NovaCalc calculator, not a Casio-branded emulator or pixel-exact replica.

## 1. Source-of-truth hierarchy and development constraints

1. The user-supplied Android **v4.18.3** `app/` and `engine-tests/` trees are the mathematical, physical-legend and recent profile baseline. They supersede the older v4.18.0 engine from the v4.20 desktop source. The historical desktop sources, mode workspaces, packaging scripts and inherited tests come from the last v4.20 Windows PowerShell-fix release.
2. `CalculatorProfile` in `com.novacalc.app.math` has **exactly ES, CW and ENHANCED**. `ES.cwLayout=false`, `CW.cwLayout=true`, and `ENHANCED.cwLayout=true`, `ENHANCED.extendedFeatures=true`. DesktopController uses this source enum; its compatibility `DesktopModel.Profile` delegates to it. `restore()` remains in the Android source.
3. All expression evaluation is delegated to **`Expression.eval(...)`** in the original Java AST engine. Other modes call existing `CWMath`, `ProbabilityMath`, `StatisticsMath`, `MatrixMath`, `VectorMath`, `EquationMath`, `EquationSolver`, `BaseNPhysical`, `SheetMath`, and other existing math classes. No second grammar/parser or reimplementation of statistical functions is permitted.
4. The Android project must remain API 26 compatible (`app/build.gradle: minSdk 26`). This release does not change the Android source, manifests, Gradle files, or native Android UI. Android-stub JVM tests are **not** equivalent to building/running an Android APK.
5. The production, supported, dependency-free desktop uses **Swing + Java2D** with JDK 17+. A JavaFX SwingNode wrapper exists as an **experimental optional adapter**; it requires separate OpenJFX libraries and is not a verified distribution. This distinction ensures users can compile/run the Windows and Linux desktop without an additional JavaFX SDK.
6. All previous v4.20 mode workspaces remain accessible; users can open them from Tools, F5, or the appropriate physical-style menu. They are not claimed to be exact device editor equivalents.

## 2. Global desktop window and coordinate system

| Item | Contract / v4.21 implementation |
| --- | --- |
| Logical calculator face | 420 × 875 units, adapted directly from Android `CalculatorSkin.esPortrait()` and `.cwPortrait()` |
| Resize strategy | Uniform scaling, centered letterboxing, no distorted key proportions |
| Initial desktop window | Height up to 950 px, reduced to fit the detected screen; resizable, minimum 350 × 700 |
| Standard desktop chrome | Native title bar + small menus (Profile, Modes/Apps, Display, Tools, Help); these **do not** replace physical key navigation |
| Face painting | Custom `JPanel` subclass `PhysicalFacePanel`; Java2D antialiasing and native font fallback; no external images or font files |
| Input | Mouse on exact painted key rectangles, keyboard event dispatch, and menus; the central 4-way cursor pad is a separate hit region |
| Profiles | ES, CW, and NovaCalc Enhanced (CW hardware visual layout with explicitly labeled optional enhancements). A three-card chooser appears at normal startup and is available from the Profile menu. |
| Separate mode form | `ModeWorkspace`, reusing the original `DesktopModeService`; full-length, non-wrapped scrolling text output |

Coordinates in the following sections are **logical (x,y,width,height)**. They are transformed by `scale=min(componentWidth/420,componentHeight/875)`, with centered offsets. All `PhysicalKey` hit areas use the same stored coordinates as their drawn caps.

## 3. fx-991ES / ES PLUS physical-style desktop layout

### 3.1 Upper body

- Satin slate shell with dark upper bezel, compact green monochrome-style LCD and NovaCalc branding (not the proprietary CASIO logo).
- Header shows `fx-991ES PLUS` and `NATURAL DISPLAY` to differentiate the chosen hardware profile.
- LCD logical area begins near `(27,68)` and ends at `(393,261)`. Actual bordered display uses `(28,78,364,178)`.
- Four-way **REPLAY** pad is centred near `(151,270,132,94)`, with visible up, down, left, right and central command zone.
- Four upper control keys: `SHIFT` `(22,286,58,46)`, `ALPHA` `(90,286,58,46)`, `MODE` `(284,286,54,46)`, and `ON` `(349,286,48,46)`.
- `SHIFT + MODE` opens desktop SETTINGS rather than the regular MODE overlay.

### 3.2 ES exact *Android-derived* key order and geometry

| Row | y / height | Key order from left to right | Additional notes |
| --- | --- | --- | --- |
| Upper scientific | 353 / 43 | `CALC`, `∫`, **central replay pad**, `d/dx`, `log□` | Four caps occupy columns 1, 2, 5, 6 of a six-column grid; their X positions derive from start x=25, span 370, gap 6 |
| Scientific 2 | 411 / 45 | `a b/c`, `√`, `x²`, `xʸ`, `log`, `ln` | Six equal columns, start x=25, span 370, gap 6 |
| Scientific 3 | 470 / 45 | `(-)`, `°′″`, `hyp`, `sin`, `cos`, `tan` | Same six-column geometry |
| Scientific 4 | 529 / 45 | `RCL`, `ENG`, `(`, `)`, `S⇔D`, `M+` | Same six-column geometry |
| Numeric 1 | 591 / 56 | `7`, `8`, `9`, `DEL`, `AC` | Five columns, x=25, span 370, gap 8 |
| Numeric 2 | 657 / 56 | `4`, `5`, `6`, `×`, `÷` | Five columns |
| Numeric 3 | 723 / 56 | `1`, `2`, `3`, `+`, `−` | Five columns |
| Numeric 4 | 789 / 56 | `0`, `.`, `×10ˣ`, `Ans`, `=` | Five columns |

Total: **46 painted physical keys, plus the directional/replay control zone**. The number of buttons, row sizes and order are from the actual uploaded v4.18.3 Android `CalculatorSkin`, not guessed from a marketing photo. Android-specific label overrides are separately documented below.

### 3.3 ES colors and legends

- Outer body: RGB(102,111,127); dark keycap RGB(54,64,83); light scientific keycap RGB(219,226,226).
- `SHIFT` is a dark key with gold/yellow text; `ALPHA` is a dark key with pink text. `DEL` and `AC` are dark pink/red; `=` is blue. This supersedes v4.20's huge flat yellow and red buttons.
- SHIFT legend examples: `MODE→SETUP`, `CALC→SOLVE`, `∫→Σ`, `a b/c→d/c`, `√→∛`, `x²→x³`, `xʸ→ˣ√`, `log→10ˣ`, `ln→eˣ`, `sin→sin⁻¹`, `cos→cos⁻¹`, `tan→tan⁻¹`, `RCL→STO`, `M+→M−`, `7→CONST`, `8→CONV`, `9→CLR`, `×→nPr`, `÷→nCr`, `AC→OFF`, `DEL→INS`, `Ans→DRG▶`, `0→Rnd`, `.→Ran#`, `×10ˣ→π`.
- ALPHA examples from the shared `PhysicalKeyMap`: `(-)→A`, `°′″→B`, `hyp→C`, `sin→D`, `cos→E`, `tan→F`, `)→X`, `S⇔D→Y`, `M+→M`. **Some keys display a printed legend but still need a complete desktop handler; artwork is not proof of functional parity.**
- The desktop model preserves implemented AST key semantics (including ES SHIFT× = nPr and SHIFT÷ = nCr). Any unsupported secondary function must be reported as a pending physical workflow; it must not silently evaluate a different operation.

### 3.4 ES MODE navigation

- `MODE` displays the 8 supported subjects in this exact order: **COMP, CMPLX, STAT, BASE-N, EQN, MATRIX, TABLE, VECTOR**.
- Arrow keys navigate, EXE/`=` or OK selects, and digits 1–8 act as a direct mode shortcut. `AC` closes a menu.
- Entry to complex/scalar app uses the AST input; other modes open their established desktop workspace on F5 / Tools. Exact onboard device wizard/menu transitions beyond those implemented must be part of v4.22 parity work.

## 4. fx-991CW physical-style desktop layout

### 4.1 Upper body and navigation hierarchy

- Matte charcoal shell with near-black bezel, green-gray high-definition LCD treatment, small simulated solar window, CW-specific status row, and `CLASSWIZ-STYLE` title.
- LCD logical rectangle and scale share the ES base geometry. `CW` LCD color RGB(207,216,206).
- Independent control keys (rather than v4.20's generic row of buttons) are positioned around the directional pad:

| Key | Exact logical `(x,y,w,h)` | Intended role |
| --- | --- | --- |
| ON | (24,277,49,37) | Power on |
| HOME | (86,277,50,37) | Thirteen-app launcher |
| SETTINGS | (24,326,49,38) | Settings menu |
| BACK | (86,326,50,38) | Close the active overlay |
| SHIFT | (22,380,51,43) | Gold shifted physical functions |
| VARIABLE | (83,380,53,43) | Variables menu |
| FUNCTION | (145,380,54,43) | Registered-function entry subset |
| CATALOG | (281,380,57,43) | Token catalog subset; complete nested catalogs pending |
| TOOLS | (347,380,52,43) | App actions / workspace and result inspector |

- The four-way cursor pad occupies approximately `(151,270)-(281,364)`. `OK` is center, with separate left/right/up/down touch targets.

### 4.2 CW exact *Android-derived* key order and geometry

| Row | y / height | Left-to-right labels | Layout |
| --- | --- | --- | --- |
| Scientific 1 | 438 / 49 | `x`, `a b/c`, `√`, `xʸ`, `x²`, `log□` | Six equal columns: x=23, span 374, gap 6 |
| Scientific 2 | 500 / 49 | `Ans`, `sin`, `cos`, `tan`, `(`, `)` | Six equal columns |
| Numeric 1 | 564 / 59 | `7`, `8`, `9`, `DEL`, `AC` | Five equal columns: x=25, span 370, gap 8 |
| Numeric 2 | 632 / 59 | `4`, `5`, `6`, `×`, `÷` | Five equal columns |
| Numeric 3 | 700 / 59 | `1`, `2`, `3`, `+`, `−` | Five equal columns |
| Numeric 4 | 768 / 59 | `0`, `.`, `×10ˣ`, `FORMAT`, `EXE` | Five equal columns |

Total: **41 physical keys, plus the directional/OK zone**. The CW face intentionally does **not** get an invented ES ALPHA key. `VARIABLE`, `FUNCTION`, `CATALOG`, `TOOLS`, `FORMAT` and `SETTINGS` are independent controls. The original Android `CwFormatMenu` and related code remain in the engine; this desktop release implements the clearly identified subset of top-level workflows.

### 4.3 CW SHIFT key print and tokens

- Most CW number key top legends are obtained from `PhysicalKeyMap`: `7→π`, `8→e`, `9→i`, `4→A`, `5→B`, `6→C`, `1→D`, `2→E`, `3→F`, `0→x`, `.→y`, `×10ˣ→z`.
- Trig keys: `sin→sin⁻¹`, `cos→cos⁻¹`, `tan→tan⁻¹`.
- Template keys: `√→ˣ√`, `xʸ→x⁻¹`, `x²→log`, `a b/c→mixed`, `log□→ln`.
- Parentheses: `(`→=`, `)`→comma. `+→°′″`. CW `FORMAT` remains a dedicated key.
- Gold secondary glyphs appear at the physical key's top edge, and the primary printed function is centered on the face. The `SHIFT` key itself has a gold cap and white arrow. Do not add Enhanced options into any official physical SHIFT/FORMAT/CATALOG/TOOLS menu.

### 4.4 CW HOME/13 app launcher

The supported app order is exactly:

1. Calculate
2. Statistics
3. Distribution
4. Spreadsheet
5. Table
6. Equation
7. Inequality
8. Complex
9. Base-N
10. Matrix
11. Vector
12. Ratio
13. Math Box

The HOME menu displays six rows at a time, with a moving selection; arrow keys move through all thirteen options. `OK`, `EXE`, Enter or corresponding numeric shortcut selects a visible app. The shared `DesktopModel.quickSwitch()` resets the active transient entry, then switches the selected app. The Enhanced history ring survives HOME and app switches but is cleared when changing profile.

The CW/ENHANCED profile uses the same mathematical engine, same key artwork and 13-app array. Enhanced is marked with a separate desktop profile and supplementary menu, not presented as a Casio physical device.

## 5. LCD layout, math symbols, status and long digits

| Region | Logical placement | Meaning |
| --- | --- | --- |
| Simulated display inset | x=28, y=78, w=364, h=178 | ES pale green and CW gray-green LCD surface |
| Fixed status | baseline y≈100, top clip | ES `Math`, angle and selected mode; CW uses `CwLcdIndicators.visible(...)` values including shift, natural input, D/R/G, FIX/SCI and complex `i` |
| Separator | y=106 | Separates persistent indicators from expression/menu |
| Expression line | y≈145 | Current AST-backed expression, `◀` indicates horizontal overflow |
| Answer line(s) | y≈187, 213 | Up to two lines of one paged result |
| Page hint | y≈242 | `result p / N`, available whenever the result spans multiple pages |
| Mode name | bottom right | Context, independent of the CW status strip |
| Menu overlay | y≈126–250 | Scrolling six-row menu, selected row shading, instructions |

- Source of numerical truth: `DesktopModel.result()` / `DesktopModel.fullResult()`. Rendered LCD strings **must not change or round off the stored value** merely to fit pixels. Formatting uses original `DisplayFormat` and `Expression` numerical values.
- Paging uses `LcdTextViewport.page(value,20,2,index)`, which handles Unicode codepoints without splitting characters. LEFT/RIGHT when a result is active changes result pages; arrow keys navigate the input cursor otherwise.
- Full result inspector: **Ctrl+L**, Display > Full result, or click the displayed LCD result. Uses a horizontally scrolling read-only text area that retains the full `String`, with no ellipsis or digit dropping. Mode workspaces also have horizontal scrollbars.
- Font strategy: system sans-serif for keypad labels; bundled-JDK monospaced font fallback for LCD. No Casio or redistributable proprietary fonts are embedded. True pixel-perfect glyph metrics on every Linux distribution require additional visual validation.
- The high-contrast style and top legends are hardware-inspired, but v4.21 has **not** been validated against every original device legend/submenu combination. Compare with the manufacturer manual and Android assets before asserting exact parity.

## 6. Desktop keyboard and mouse acceptance

| Action | Desktop key / control |
| --- | --- |
| Digits, `+ - * / . ( ) ^` | Keyboard equivalent; `*` maps multiplication and `/` division |
| Evaluate | Enter or mouse `=` / `EXE` |
| DEL | Backspace |
| AC / close overlay | Escape |
| Cursor, menu or result pages | Arrow keys; PageUp/PageDown as result page shortcuts |
| HOME / MODE | F1, Ctrl+M or actual painted key |
| SHIFT / ALPHA | F2 / F3 (ES has a physical ALPHA key; CW remains model-specific) |
| SETTINGS | F4 |
| Open active mode's desktop workspace | F5 or Tools > Mode workspace |
| ES/CW/Enhanced profile | Ctrl+1 / Ctrl+2 / Ctrl+3, or Profile menu |
| Full unabridged result | Ctrl+L |
| Enhanced tools | Ctrl+E (Enhanced profile only) |
| Resize on high-DPI display | Resizable Swing window; uniform logical-face scale |
| Fraction / power / radical | Physical key shortcuts; full natural textbook AST editor remains a v4.22 parity item |

All physical key hits are dispatched from the very same key data that renders the key. The desktop test draws the panel into a PNG and dispatches actual AWT mouse events to key centers.

## 7. Complete mode-workspace coverage (Java API adapters)

The retained `DesktopModeService` exposes working calculator adapters for the inherited modes:

- **COMP / Calculate, CMPLX / Complex**: expression keypad via original AST, angle units and formatted results.
- **STAT / Statistics**: summary and linear regression using original `StatisticsMath`.
- **Distribution**: Normal PDF/CDF/inverse, Binomial PD/CD, Poisson PD/CD via `CWMath` / `ProbabilityMath`.
- **TABLE / Table**: f(x) output with configurable start/end/step evaluated by the original `Expression.eval` AST. Hardware profile cap 45 rows, and NovaCalc Enhanced extends to 500 rows.
- **Spreadsheet**: set, read, calculate, show, clear via `SheetMath`.
- **EQN / Equation**: linear system, polynomial roots and numeric solve via existing source functions.
- **Inequality**: polynomial comparison / interval representation via `CWMath`.
- **BASE-N / Base-N**: DEC/BIN/OCT/HEX, Boolean operators via `BaseNPhysical` and `BaseNMath`.
- **MATRIX / Matrix**: determinant, inverse, rank, trace, transpose, add, multiply.
- **VECTOR / Vector**: magnitude, unit, dot, cross, add and angle.
- **Ratio**: two proportionality directions via original `CWMath`.
- **Math Box**: coin and dice simulation via original `CWMath`.

These adapters are usable and regression-tested but still use desktop forms for multi-step input. They are **not** claims that each physical device CATALOG / TOOLS hierarchy and original cell editor has been recreated.

## 8. Enhanced profile and menu isolation

- `CalculatorProfile.ENHANCED` uses CW artwork but is branded as a **NovaCalc extension**.
- Enhanced extras appear in `Tools > Enhanced tools…`, Ctrl+E, or the top heading. They never appear as fake keys in the hardware model.
- Current Enhanced actions: Quick app switch, historical expression/result snapshots (64-item ring), untruncated full-result inspector, adjustable LCD text size, and profile picker. The Android enhanced source remains included unchanged.
- The Enhanced-only 500-row desktop Table limit is a UI/workflow extension. Switching back to ES/CW immediately restores 45 rows, independent of the number of rows generated while Enhanced was active.
- Changing profiles clears the Enhanced desktop history. Calling HOME and switching apps does not. A non-Enhanced profile does not accumulate a hidden history.

## 9. Windows build and installation scope

Prerequisites: Windows 10/11 x64; Temurin or other complete **JDK 17+**, including `javac`, `jar` and `jpackage`; **NSIS 3** for the installer. Use PowerShell from the project root:

```powershell
powershell -NoProfile -ExecutionPolicy Bypass -File .\scripts\build_desktop.ps1 -Test
powershell -NoProfile -ExecutionPolicy Bypass -File .\scripts\package_windows.ps1 -JdkHome "C:\Program Files\Eclipse Adoptium\jdk-17.0.21.9-hotspot"
```

If NSIS is not on PATH, add `-NsIsPath "C:\Program Files (x86)\NSIS\makensis.exe"`. The expected installer output is `desktop\dist\NovaCalc_v4.21_Windows_Setup.exe`. `jpackage` creates the native Windows executable in `desktop\native-packages\NovaCalc\NovaCalc.exe`. The NSIS setup includes a scope-selection page: **Current user** (HKCU + per-user install directory) or **All users** (HKLM + Program Files + administrator approval). The uninstaller records the install scope.

On a Windows test machine, check `scripts\test_windows_installer.ps1 -Scope CurrentUser`, then elevate PowerShell and check `-Scope AllUsers`, and manually verify the GUI and uninstaller in each mode. **None of these Windows native packaging or UAC checks were run in this Linux environment.**

## 10. Linux build and distro reach

Use Java 17+ (`javac`, `jar`, `jpackage`):

```bash
bash scripts/test_desktop.sh
bash scripts/package_linux.sh
# Runs a bundled-runtime native Linux image after extraction:
tar -xJf desktop/dist/NovaCalc_v4.21_Linux_Portable.tar.xz
./NovaCalc/bin/NovaCalc
# Or use the portable Java archive with a local JDK/JRE:
java -jar desktop/dist/NovaCalc-Desktop-v4.21.jar
```

Tested in the current **Linux x86-64** environment: JVM compilation, self-test, headless display-server GUI smoke test, bundled-runtime native app image startup. The bundled native launcher is not automatically universal on every Linux distro: it requires a compatible glibc and desktop libraries, and some Wayland sessions use XWayland. For Ubuntu/Debian, Fedora/RHEL, openSUSE, Arch/Manjaro and Mint, the most broadly portable path is the JAR with a compatible system Java runtime. Build native images separately on the oldest Linux baseline you intend to support; A rootless `.deb` is produced by `bash scripts/package_linux_deb.sh` (or `PACKAGE_DEB=1 bash scripts/package_linux.sh`) using `dpkg-deb`. The generated .deb was successfully extracted and its launcher self-tested, but package-manager install/desktop integration on target distros was not executed. RPM packages require `rpmbuild`/a native RPM host and remain untested.

## 11. Required acceptance tests and current evidence

| Test | Status | Meaning |
| --- | --- | --- |
| v4.18.3 math/source merged and no legacy parser | Passed | Desktop uses original AST and updated Android math sources |
| Inherited `scripts/test_engine.sh` | Passed | Full inherited pure Java engine suite |
| `scripts/test_ui_paths.sh` | Passed | Android UI and v4.18.3 tests against stub Android API signatures |
| `scripts/test_desktop.sh` | Passed | Shared desktop model, 59 mode checks, 29 new profile checks, GUI smoke |
| `V421DesktopParityTest` | Passed | Same scalar results across ES/CW/Enhanced; history; Table row limits; paging |
| ES/CW face images & actual AWT mouse clicks | Passed under Linux/Xvfb | Face drawing, hit geometry and arithmetic |
| Linux `jpackage` app-image | Built and launched on Linux | Native Linux launcher self-test and GUI startup |
| Debian-family `.deb` | Built and extracted | `dpkg-deb` metadata/package extraction and contained launcher self-test; system installation unverified |
| JavaFX optional adapter | **Not compiled here** | OpenJFX runtime unavailable |
| Windows x64 JAR / .exe / installer | **Not compiled/tested here** | Requires Windows JDK, native GUI test, NSIS and UAC scope tests |
| Android APK / emulator | **Not built/tested here** | Requires Android SDK/Gradle environment |
| Pixel-perfect real Casio replicas / complete firmware menu parity | **Not verified** | v4.22 acceptance work |

## 12. Known remaining gaps and v4.22 stabilization plan

- Some keys visible in the physical artwork (`CALC`, `∫`, `d/dx`, `RCL`, `M+`, `hyp`) still rely on Android-native editor workflows and show an explicit desktop parity notice if pressed. Other secondary and complex templates need exact operational verification. The key map and art are not proof that all submenus work.
- Current desktop CATALOG, SETTINGS, FORMAT, VARIABLE and TOOLS are **top-level functional subsets**. Real device submenu depth, nested MathIO editing, physical distribution parameter editor, full Statistics table editor and Spreadsheet table UI need precise reproduction.
- The LCD is a compact visual adaptation, not a Casio pixel-metric reproduction. ES/CW key legends and CW icons must be compared at multiple Windows scaling factors, Linux desktop environments and real hardware reference pages.
- JDK Swing production app works without OpenJFX; the optional JavaFX bridge is unverified and is not used by the packaged binaries.
- Windows installer two-scope selection/uninstall is source-coded and test-scripted, **not native verified**. Linux tests ran on one distro/architecture, so an all-distros certification is not justified.
- Finish end-to-end desktop workflows in v4.22, run Windows actual installer installation/uninstallation in both scopes, run Linux on supported oldest baseline, test Android APK separately, and retain v4.20/v4.18.3 last passing baselines until successful acceptance.
