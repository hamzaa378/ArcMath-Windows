# NovaCalc v3.4 — Physical UI routing and coefficient-editor parity

## Baseline and supported models

Source baseline: v3.3. Profiles reference the **original fx-991ES** and **original fx-991CW**, not ES PLUS/CW+ models. The application remains an independent, offline Android calculator. Original QR handoff is excluded by request. This is **NOT** a pixel-perfect firmware replica, complete feature certification, or device-tested APK.

## Implemented in v3.4

1. **Data-driven CW menu hierarchy**: Each menu page owns its own submenu-availability flags. RIGHT now enters a real nested CATALOG group, TABLE TOOLS subpage, or Equation choice; it no longer works only for a handful of hardcoded SETTINGS pages. The LCD paints a submenu chevron only on entries with child pages, and strips the nonphysical `CW •` prefix from display titles.
2. **SETTINGS radio-option return**: After selecting an Input/Output, Angle Unit, Fix/Sci/Norm, fraction, complex, decimal mark, digit separator, Engineer Symbol, Auto Power Off or MultiLine Font choice, CW returns to its parent setting screen with the original row highlighted. BACK and LEFT restore parent-page selection.
3. **CW HOME idempotence**: Pressing HOME while the HOME screen is already visible keeps HOME visible rather than dropping into a previous app.
4. **Original CW coefficient-editor keys**: Within Equation and Inequality coefficient editors, AC now clears all coefficients to zero while remaining in the grid. BACK restores the immediately preceding unknown-count, polynomial-degree, or inequality-type selection screen; BACK again moves to the parent menu. ES, Matrix and Vector editors retain their distinct behavior.
5. **Production UI-path replay**: The new JVM `UiPathReplayTest.java` calls the actual `MainActivity.onKey` handler with lightweight Android test doubles. It covers every selectable menu item in the discovered trees up to six choices deep across all 13 CW HOME apps and eight ES modes, including CATALOG, FUNCTION, TOOLS, SETTINGS, BACK/LEFT, and representative key sequences. This is much stronger than a static source string check. The generated `docs/V34_UI_SOURCE_PATH_REPLAY.csv` records the observed source-screen trace for subsequent manual comparison.
6. **Windows regression integration**: `scripts/build_windows.ps1` runs the JVM UI-path suite before Gradle assembleDebug, alongside previous mathematical tests; `scripts/test_ui_paths.sh` offers a Linux/macOS source-only command.

## Verification performed in source environment

- **2,772 retained mathematical assertions passed** (including prior CATALOG/FUNCTION/TABLE/MathIO regressions).
- **3,235 UI-path assertions passed**, including golden manually documented route cases.
- **3,071 production key-handler replays** across 13 CW apps, eight ES modes and supplemental BACK/LEFT checks.
- **1,110 traversed menu screens, 104 unique menu signatures**. The emitted CSV contains the 2,196 BFS trace outcomes; separate BACK/LEFT replay probes are included in the 3,071 count.
- Android Java source compilation **against minimal test-only API signature stubs** passed.
- Static keypad geometry checks and source-integration checks passed.
- A clean ZIP was checked for archive integrity. No prior APK is included.

## Limits and important warnings

These are **JVM simulated key paths**, NOT actual taps on Android phones or physical Casio devices. The bounded enumeration covers recognized menu actions only, not all numeric inputs, arbitrary expression strings, rendered pixels, real-touch timing, haptic feedback, every MathIO cursor position, context-dependent error, visual font parity, or accessibility/ TalkBack. Some path actions correctly require user input and end in forms. An exploratory path reaching an error message is not itself a completed functional parity check.

**Not performed here**: full Android SDK/Gradle build, install/run on Android, pixel-level reference screenshots, side-by-side tests on actual original fx-991ES/fx-991CW units, hardware-backed numerical differential verification, or accessibility scanner. As a result, NovaCalc v3.4 must not be described as feature- or hardware-parity certified. For human testing, use `V34_REAL_DEVICE_COMPARISON.md` and the source path CSV.

Outstanding parity areas include complete structured MathIO subtree editing and undo, complete exact-symbolic and numerical boundary/rounding equivalence, app-sensitive TOOLS/CATALOG/FORMAT/error sequences, all SHIFT/ALPHA legends, exact HOME icon artwork, keyboard touch/gesture fidelity, and full TalkBack on the drawn keys. The non-QR gaps remain open and need additional engineering.

## Build on Windows

Use a compatible JDK (17 recommended), Android SDK Platform 35 and Build Tools. Extract into a new folder, then run:

```powershell
powershell.exe -ExecutionPolicy Bypass -File .\scripts\build_windows.ps1
```

The script now runs both engine and real-key-dispatcher source tests first, then invokes Android Gradle `assembleDebug`. Only a successful Gradle run produces a build-verified APK; installing and running it on a phone is a separate step.

## References (original models)

- Original CW manual: https://support.casio.com/global/en/calc/manual/fx-570CW_991CW_en/
- CW Getting Started / menu navigation: https://support.casio.com/global/en/calc/manual/fx-570CW_991CW_en/before_using_the_calculator/getting_started.html
- CW SETTINGS: https://support.casio.com/global/en/calc/manual/fx-570CW_991CW_en/calculator_apps_and_menus/using_the_settings_menu.html
- CW TABLE: https://support.casio.com/global/en/calc/manual/fx-570CW_991CW_en/using_calculator_apps/creating_a_number_table.html
- CW Equation (AC/BACK behavior): https://support.casio.com/global/en/calc/manual/fx-570CW_991CW_en/using_calculator_apps/equation_calculations.html
- CW Inequality (AC/BACK behavior): https://support.casio.com/global/en/calc/manual/fx-570CW_991CW_en/using_calculator_apps/inequality_calculations.html
- Original fx-991ES manual: https://www.casio.com/content/dam/casio/global/support/manuals/calculators/pdf/004-en/f/fx-115ES_991ES_EN.pdf
