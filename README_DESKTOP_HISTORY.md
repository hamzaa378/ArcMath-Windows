# NovaCalc v4.22.0 source: see README_V422.md and PARITY_AUDIT_V422.md for the verified desktop release and remaining gaps.

# Current desktop corrective release: NovaCalc v4.21.2

See [README_V4212.md](README_V4212.md) for the in-LCD mode repair, new tests, build commands and remaining parity gaps. The Android baseline is v4.18.3.

---

# NovaCalc v4.21 Desktop source update

**Start with [README_V421.md](README_V421.md) and [the detailed v4.21 implementation spec](desktop/docs/V421_IMPLEMENTATION_SPEC.md).**
The Android tree is preserved from the supplied v4.18.3 source, while the production Windows/Linux UI now uses a responsive, hardware-inspired Swing face. The sections below are historical baseline documentation.

---

# NovaCalc v4.19 — runnable shared-core desktop foundation

**v4.19 is an incremental desktop-development release, not a parity release.** The v4.18 Android application remains present. Only the Android version number has changed; all its math and UI code is retained. The desktop compiles the *same* `app/src/main/java/com/novacalc/app/math/*.java` classes, including `MathIODocument`, `MathIOEvaluator` and `Expression`. There is **no second mathematical parser**.

**Quick start with JDK 17 or newer:** On Windows run `scripts\build_desktop.ps1 -Test -Run` in PowerShell, or launch `scripts\run_desktop.bat` (precompiled JAR included). On Linux run `bash scripts/test_desktop.sh` and `bash scripts/run_desktop.sh`. To run the included JAR directly on either desktop OS: `java -jar desktop/dist/NovaCalc-Desktop-v4.19.jar`.

- **Verified:** native JVM desktop JAR compiled on Linux with JDK 21 targeting Java 17; controller tests, Android inherited tests, interactive Swing button/UI tests, Xvfb GUI launch, and Linux `jpackage` app-image launcher self-test. See `desktop/docs/V419_VERIFICATION.md` for details.
- **JavaFX foundation:** source-only optional JavaFX 17+ adapter in `desktop/javafx/`. It shares `DesktopModel` with the runnable Swing shell, but is **not JavaFX-compiled or runtime-tested here** because OpenJFX SDK libraries are absent. Run `scripts/build_javafx.sh` with `JAVAFX_SDK_LIB` once installed.
- **Working desktop entry:** fx-991ES COMP/CMPLX and fx-991CW Calculate/Complex use the existing AST engine, with basic keys, SHIFT/ALPHA mappings, input cursor, numeric answer, DEG/RAD/GRAD, FIX/SCI/NORM, and lossless horizontal text scrolling.
- **Navigation only:** All eight ES modes and all 13 CW apps can be selected. Table, Spreadsheet, Statistics, Distribution, Equation/Solver, Matrix, Vector, Base-N and other mode-specific screens are **not yet operational on desktop**; those workflows remain implemented in the Android source. They do not silently fall back to scalar calculations.
- **Not verified:** native Windows executable/installer, real Windows execution, real JavaFX UI, Android Gradle APK build or real Android-device behavior. Those tests require their respective toolchains and platforms.

Next milestones remain v4.20 (Windows workflows and packaging), v4.21 (Linux platform parity), v4.22 (remaining modes and parity audit). See `desktop/docs/V419_VERIFICATION.md`.

---

# NovaCalc Android v4.18 — readable long probabilities and Distribution result paging

**Base:** v4.17. **Compatibility:** Android 8.0+ (minSdk 26); compile/target SDK 35. **Architecture:** existing AST-only scalar engine unchanged. **Release type:** source, not a native-build-verified APK.

## v4.18 corrections

- **Distribution list P column:** a long decimal is no longer abbreviated to only its trailing digits. The grid uses an explicitly shortened scientific-notation preview, preserving the order of magnitude. The calculated probability is not rounded or replaced in storage.
- **Selected values in Distribution, Table, Statistics and Spreadsheet:** long numeric values open with a readable, marked approximation (e.g. `P≈1.23E-14`). Horizontal swipes then show the original formatted value starting from its first character and continuing through every remaining digit. Unicode and non-numeric text retain standard lossless paging.
- **Distribution Variable results:** long results can be paged horizontally on their dedicated result screen; ordinary short-result navigation is not intercepted. The first page and paging index reset when a new result is displayed.
- **Result overlays:** a newly opened result page now clears stale Distribution/Table grids that could otherwise draw over the result and make digits invisible.
- **LCD text fitting:** selected-value pages are drawn at measured detail-line size, rather than using the generic 13pt minimum that could reintroduce clipping. The two-line result clip allows glyph ascenders to remain visible.
- **Regression tests:** `V418NumericPreviewTest` checks small, negative and scientific numbers, ensures full string reconstruction via paging, and checks that stored distribution probabilities are untouched. `V418DistributionDecimalUiTest` checks the production LCD code path, visible P labels, detail swipes, result-page swipes and navigation resets.

## How to verify

On Linux/macOS with JDK 17+: `bash scripts/test_engine.sh`, `bash scripts/test_ui_paths.sh`, `python3 scripts/check_keypad_geometry.py` and `python3 scripts/check_no_legacy_parser.py`. On Windows: `powershell -ExecutionPolicy Bypass -File scripts/build_windows.ps1` (requires JDK + Android SDK for APK build); use `-SkipTests` only if tests were run separately.

**Verification limit:** Android Java source compilation uses local test API stubs. It is not a Gradle/Android SDK build or physical-device screenshot test. Test the Distribution List and Variable editors on an actual phone before declaring full pixel parity.

See `docs/V418_VERIFICATION.md` and `docs/DESKTOP_PORT_4_RELEASE_PLAN.md`.

---

# NovaCalc Android v4.17 — ON reliability, combinatorics notation, key artwork and Complex parity

**Base:** v4.16. **Android:** minSdk 26 (Android 8.0), targetSdk/compileSdk 35. **Math:** single AST-based scalar engine, unchanged. **Artifact:** source ZIP only, not an APK.

## v4.17 fixes

- **ES nPr/nCr:** `10 → SHIFT + × → 4 → =` now places an infix operator. The LCD displays `10P4` (or `10C4`), with no extra `n` and `r` placeholders and no two-field form. The underlying AST still stores `10nPr4` or `10nCr4`. Direct accessible nPr/nCr actions share this behavior; MathIO and LineIO are both supported.
- **ON key:** power-state check runs before profile and mode overlays. When off, only ON wakes the calculator; the LCD remains blank. Touch handling follows the key pressed at touch-down, accepts a small finger drift, and safely cancels interrupted touches. A tap is sufficient on a phone (physical CW uses a long press).
- **Key symbols:** added vector-drawn artwork for the EXP/×10ˣ key, S⇔D conversion, CW FORMAT, and BACK, avoiding device-dependent font glyph substitutes. The physical ES SHIFT legends still contain the complete gold nPr/nCr notation.
- **CW Complex:** TOOLS > Set polar form / Set rectangular form now actually sets and persists the result format. Earlier code only displayed a message without changing the setting.
- **Cross-mode audit:** added direct key-path checks for Table initial rows, Spreadsheet data entry, Equation Solver equals input, and Calculate's scientific notation. No regressions found in these sampled paths; all other paths are not claimed exhaustive.

## Verify on a PC

Run `bash scripts/test_engine.sh`, `bash scripts/test_ui_paths.sh`, `python3 scripts/check_keypad_geometry.py`, and `python3 scripts/check_no_legacy_parser.py`. The Windows `scripts/build_windows.ps1` also runs `V417PowerCombinatoricsModesUiTest` by default; `-SkipTests` skips it as expected.

See `docs/V417_VERIFICATION.md` for checks and limitations. **JVM stub compilation is not an Android SDK build**. Exact physical calculator icons, LCD pixels, and runtime touch on Android 8 still need on-device screenshots and comparison.

---

# NovaCalc Android v4.16 — long LCD values and fx-991ES usability

**Base:** v4.15 source. **Android:** minimum API 26 (Android 8.0); compile/target SDK 35. **Core:** preserved AST-only evaluation and original ES/CW app separation. **Verification:** source compiled against Android test stubs, not native APK/device tested.

### Corrections

- Both profiles: full numeric answers longer than one LCD line now remain available as two readable rows. Swipe horizontally across the lower LCD to page long output, with left/right indicators; underlying numeric values remain unchanged. Long signed, scientific and Unicode result strings are not silently discarded.
- Both profiles: fit/clip table, Statistics, Distribution, Spreadsheet and grid cell values to their own bounds, with a selected-cell detail preview. Very long selected values can be paged by swiping horizontally along the bottom detail line. This also corrects truncated text in Statistics results.
- Both profiles: very large fractions and surds fall back to readable text instead of drawing beyond the LCD or shrinking to microscopic symbols. Corrected a calculation error branch that previously skipped rendering the error string in the normal LCD view.
- ES: the four scientific buttons directly under the REPLAY rocker now use the same width as the standard six-column scientific keys, arranged as two pairs; functional and numeric key caps stay consistent in height within rows.
- ES: the gold SHIFT legends above × and ÷ now draw complete `nPr`/`nCr` glyphs, not lone P/C. Functions remain `SHIFT + ×` and `SHIFT + ÷`.
- ES Statistics: `AC` continues to enter STAT Calc, per the real fx-991ES manual. As a **NovaCalc convenience**, after saving data with `=`, an additional `=` on the *empty trailing row* also enters STAT Calc. This shortcut is not asserted to be Casio firmware behavior; it preserves the physical `AC` route.

### Verification

Run `bash scripts/test_engine.sh`, `bash scripts/test_ui_paths.sh`, `python3 scripts/check_keypad_geometry.py` and `python3 scripts/check_no_legacy_parser.py`. The Windows build script includes the new `V416LongValuesEsUiTest` key-sequence and overflow checks.

See `docs/V416_VERIFICATION.md` for exact results and known gaps. Real device visual comparisons, touch accuracy, Android 8 compatibility at runtime, and manufacturer-exact glyphs are not certified by source tests.

---

# NovaCalc Android v4.15 — physical CW submenu and data-table parity

**Baseline:** v4.14. **Minimum Android:** 8.0 (API 26); **compile/target SDK:** 35. **Calculator engine:** AST-only, no legacy expression parser. **Release type:** source verified against Java Android API stubs, **not** native APK/device verified.

### High-impact corrections

- **Distribution:** `TOOLS → Edit → Insert Row / Delete All` replaces the old flat, inaccurate menu. List output now has independent x and P selections (arrows and LCD taps); `CATALOG → A=…z= → Store` stores whichever numerical cell is highlighted. Editing invalidates the previous P column; invalid probabilities are rejected from memory rather than saved as numbers.
- **Statistics:** In a data editor, `CATALOG → A=…z= → Store` now saves the selected observation, including the selected x/y/Freq column, rather than a generic Ans value. Blank selected data is not stored.
- **Math Box:** Physical fx-991CW's Math Box menu includes only **Dice Roll** and **Coin Toss**. Additional NovaCalc-only Number Line/Unit Circle features remain available under `SETTINGS → System Settings → NovaCalc Display & Controls → Math Box extras`. Both simulations provide **Dice/Coins (1, 2, 3)**, **Attempts (1–250)**, **Same Result (Off, #1, #2, #3)** and **Execute**. The Result Type menu is now **List / Relative Freq**, with a nested **Sum / Difference** submenu for two-dice frequency results. BACK returns from a result to Result Type, then to the input settings. Frequency-cell `CATALOG → Store` preserves both the highlighted cell and the trial outcomes.
- **Regression coverage:** v4.15 adds direct MainActivity key-sequence tests and retains every inherited v4.14 engine/UI test. Windows and shell runners now include the new suite.

**Limitations:** Casio's exact `Same Result #1/#2/#3` random sequences have not been replicated; each NovaCalc preset instead uses a distinct repeatable sequence. Visual glyphs, touch sizing and every manufacturer submenu still require physical-calculator and Android-device checks. Other modes retain their v4.14 implementations; a passing smoke test does not certify complete functional parity.

See `docs/V415_VERIFICATION.md` for verification and `docs/V415_FEATURE_MATRIX.md` for coverage and known limitations.

---

# NovaCalc v4.14 — Equation, Statistics, Distribution and LCD-symbol parity

**Release baseline:** v4.13 source. **Minimum Android:** API 26 (Android 8.0).

v4.14 changes:

- CW Statistics: DEL removes the selected observation row; TOOLS opens **Edit**, **Frequency** and **Sort**. Edit contains **Insert Row** and **Delete All**. Frequency explicitly offers **On** or **Off**, and selecting the existing value does not erase data. Changing it clears the data, matching the manual.
- CW Distribution: integer-valued N/x accepts exact numeric expressions such as `5.0` and `2+3`, but rejects fractional values. Invalid List x values still show `ERROR` in their own result row. Inverse Normal now labels the result `xInv` rather than probability `P`.
- CW Solver: a failed Newton attempt can Continue from the last iterate without replacing the entered initial guess. Exit restores the guess the user entered.
- MathIO glyph: the AST token `exp(1)` displays as Euler's constant `e` rather than `e¹` when not editing inside the exponent. `exp(x)` and `10^(x)` remain structurally rendered powers. ES/CW secondary labels retain their existing hardware-specific mappings.

**Verification:** `bash scripts/test_engine.sh`; `bash scripts/test_ui_paths.sh`; `python3 scripts/check_keypad_geometry.py`. Windows runner includes the v4.14 regression tests. Source-level testing does **not** establish a native Android APK build or physical-display parity.

See `docs/V414_VERIFICATION.md` for new tests, retained behavior and known gaps.

---

# NovaCalc Android v4.13 — physical SHIFT, scientific notation and menu workflow fixes

This release continues the supplied v4.12 working tree and preserves the Java 17
AST-only scalar engine, original ES/CW profiles, and Android 8.0 (API 26) minimum.
It is a source release, not an Android SDK-built APK.

## Changes

- Restored **SHIFT+DEL (INS)** on the CW. A prior v4.12 change had incorrectly
  moved the INS secondary legend and handler onto multiplication. The CW's
  multiplication key has no INS secondary legend. ES SHIFT+DEL is unchanged.
- CW **SHIFT+(`(`)** enters the `=` token **within Equation > Solver**, where
  the physical key supports it, without silently inserting equals in
  unrelated apps. Shifted but unassigned keys no longer fall through to
  the unshifted form-editor operation.
- Made SHIFT work in all LCD contexts; **SHIFT+AC (OFF)** now works inside
  nested CATALOG menus, Solver forms, Statistics, and normal calculation.
- MathIO scientific literals (e.g. underlying `1.25E-3`) now draw **×10 with
  a true superscript** instead of exposing the internal ASCII `E` on the LCD.
  Source offsets and touch hit positions stay available for editing.
- The CATALOG supplies clearly labelled **NovaCalc: 10ˣ** and **NovaCalc: eˣ**
  shortcuts, after the existing mathematical functions. These are **extras**, not
  claimed to be original Casio menu items. `10ˣ` uses the same MathIO AST power
  template; `eˣ` uses the existing exponential command.
- Added v4.13 regression checks to the Linux/macOS test scripts and Windows
  source verification runner. Bumped version metadata and legacy static checks.

## Test commands

```sh
bash scripts/test_engine.sh
bash scripts/test_ui_paths.sh
python3 scripts/check_keypad_geometry.py
python3 scripts/check_no_legacy_parser.py
```

See `docs/V413_VERIFICATION.md` for results and remaining gaps. Do not treat
JVM source compilation against Android stubs as a native APK build or a
physical fx-991ES/fx-991CW pixel-by-pixel comparison.

---

# NovaCalc Android v4.11 — Spreadsheet Grab, physical CATALOG and power-state parity (source release)

This release continues v4.10 without replacing the **AST-only scalar calculation engine**.
The fx-991ES and original fx-991CW profiles remain separate, and minimum Android
is still **8.0 (API 26)**, with `compileSdk`/`targetSdk` 35 and Java 17.

### New v4.11 fixes

- **CW Spreadsheet Grab:** CATALOG > Spreadsheet > Grab during cell editing
  temporarily displays the real sheet. Arrow keys or touch select a reference;
  **OK/EXE** inserts the selected cell name into the formula at its original
  caret position; **BACK/AC** cancels without modifying the expression.
  The selected cell is restored to the *original edited cell*, not left on
  the Grab target, and the on-LCD hint says `Set:[OK]`.
- **Contextual CATALOG:** the Spreadsheet **grid** has `A=` > `Store` >
  A/B/C/D/E/F/x/y/z, storing the selected cell's **displayed numeric result**.
  Inside a **formula editor**, the Spreadsheet commands Min/Max/Mean/Sum/:/Grab
  remain available. Empty/invalid results cannot be stored.
- **DEL:** when the spreadsheet grid is selected, DEL deletes the current cell
  immediately without showing a phone-style confirmation dialog.
- **Table retention:** f(x)/g(x) definitions survive CW HOME and app
  switching. Returning from HOME directly to Table also preserves its x rows;
  launching a different app discards Table rows but retains f(x)/g(x).
  Table AC still clears defining functions. Spreadsheet clears on HOME.
- **Power state:** Spreadsheet cells clear when the calculator powers off,
  SHIFT+AC works from Spreadsheet, keys cannot edit when powered off, and
  ON refreshes the cleared grid rather than showing cached values.
- **Error context:** invalid Table Range and Spreadsheet Fill now show
  operation-specific error titles, rather than the unrelated Distribution ERROR.

### Verification

The inherited numerical/AST and production UI suites pass, plus **54 new v4.11
real-key UI assertions**. These checks compile Java Android sources against
minimal Android **stubs**, not against the real Android SDK. No APK was built or
installed, and exact LCD font, physical-key hardware or device behavior is not
certified. Read `docs/V411_SPREADSHEET_TABLE_VERIFICATION.md` for details.

```sh
bash scripts/test_engine.sh
bash scripts/test_ui_paths.sh
python3 scripts/check_keypad_geometry.py
python3 scripts/check_no_legacy_parser.py
```

Manual reference: https://support.casio.com/en/manual/004/fx-570CW_991CW_EN.pdf

---

# NovaCalc Android v4.10 — fx-991CW Table and Spreadsheet parity corrections (source release)

v4.10 retains the **AST-only calculation engine** and separate fx-991ES/fx-991CW
keypads from the earlier releases, with minimum Android **8.0 (API 26)**,
`compileSdk`/`targetSdk` **35**, and Java **17**.

**Changes to Table**

- The editable CW table starts with **four empty x rows**, rather than a
  misleading 1/1 row count, and grows when its final row receives an x value.
- LCD grid has continuous solid row/column boundaries and a closed left border.
- TOOLS begins with **Table Range**. Start / End / Step and **Execute** now
  appear together on the LCD, instead of a succession of generic forms and
  a separate Execute/Cancel menu.
- Table CATALOG exposes the documented **A= → Store → variable** path without
  an unrelated Define f/g item. `FUNCTION` / `TOOLS` still provide definitions.

**Changes to Spreadsheet**

- Displays **four rows and four columns** at a time, with selected-cell value
  in the **bottom-right LCD edit line**. Scrolling right shows **B–E** when E
  is selected. Returning to D/B retains B–E until A is selected.
- Entering a cell value with EXE/OK commits the value and advances down a row.
- TOOLS starts with **Fill Formula**, **Fill Value**, **Edit Cell**, and
  **Available Memory**, matching the original CW menu. Other functions remain
  accessible below these entries and NovaCalc-only functions are marked.
- Fill Formula/Fill Value show the **Form/Value, Range, and Confirm** rows on
  one LCD. Blank input is the default instead of an invented sample formula;
  range defaults to the selected cell. Invalid inputs restore the editor.
- Existing spreadsheet arithmetic, relative-reference fills, spreadsheet
  CATALOG, and data-retention behavior are retained.

**Verification:** The complete Java/JVM engine suite, production-key UI suite,
60 new v4.10 UI assertions, four keypad geometry checks, AST-only parser checks,
source compilation against Android API-signature stubs, and legacy static
contract checks passed. This does **not** establish exact pixel-level parity:
original-calculator screenshots and native Android renderings still need a
side-by-side physical device check. There is no Android SDK/Gradle
`assembleDebug`/APK verification in this runtime.

To run source checks from the project root:

```sh
bash scripts/test_engine.sh
bash scripts/test_ui_paths.sh
python3 scripts/check_keypad_geometry.py
python3 scripts/check_no_legacy_parser.py
```

On Windows with Android SDK 35 and a compatible JDK, run
`scripts/build_windows.ps1`. Read `docs/V410_TABLE_SPREADSHEET_VERIFICATION.md`
for evidence and remaining limitations.

Official reference for the original fx-991CW:
https://support.casio.com/en/manual/004/fx-570CW_991CW_EN.pdf

Casio's illustrated Spreadsheet example:
https://www.casioeducation.com/_files/ugd/3cfc42_499df57811444a899c375a8f74d0492c.pdf

---

# NovaCalc Android v4.8 — CW Distribution List/parameter-screen parity (source release)

v4.8 fixes the **Binomial/Poisson List -> parameter editor** on the original
fx-991CW. After entering x-data, press OK to show N, p and Execute on **one
LCD screen**, not the v4.7 generic one-field-at-a-time screen. Poisson List
shows λ and Execute. Physical up/down navigation, selected-row highlighting,
EXE field transitions, LCD touch selection, retained parameter values, BACK,
and returning from x/P results are covered by new tests. An invalid parameter
shows an error without discarding the input table or editor. The x/P list was
also restyled into the original two-column-left / distribution-name-right LCD.

**Reproduction:** CW HOME > Distribution > Binomial CD > List; input
`2 EXE 3 EXE 4 EXE 5 EXE`; press `OK`, enter `N=5` and `p=0.5`,
select Execute and press `EXE`. The P column should display 0.5, 0.8125,
0.96875, and 1. `OK` from the result list returns to N/p/Execute;
`BACK` from that editor returns to the preserved x/P list.

**Limitations:** The single-value Variable distribution path still uses the
prior generic form editor. This is a source-verified fix for the reported List
screens, not a claim of complete screen-by-screen manufacturer parity.
No Android SDK build, original device test, or APK verification was performed.

Official reference: https://support.casio.com/en/manual/004/fx-570CW_991CW_EN.pdf
(Distribution Calculations, pages 83–87).

See `docs/V48_CW_DISTRIBUTION_LIST_PARITY.md` for test evidence and remaining
work. The project still requires Java 17 for compilation and supports Android
8.0 (API 26) and newer, targeting API 35; MathIO/LineIO remain AST-only.

---

# NovaCalc Android v4.7 — physical DMS input, legible ES/CW keys, menu parity (source release)

This release continues the tested v4.5 AST-only engine and unshipped v4.6
ES/Statistics and CW/Solver corrections. Android **8.0 (API 26)** is the
minimum OS; `compileSdk` and `targetSdk` remain API 35.

**What was corrected**

- CW: `SHIFT` then `+` inputs the `°` part of a degrees/minutes/seconds value,
  matching the printed gold `°′″` key legend. Example: `2 SHIFT + 20 SHIFT +
  30 SHIFT + EXE` gives `2°20′30″`. The AST evaluates the value numerically
  without reintroducing a legacy expression parser. DMS is also available on
  the ES dedicated `°′″` key.
- CW: `SHIFT` then `)` inserts comma; its gold comma marking now appears above
  the key. Corrected gold labels for numeric variable, logarithm and power keys.
- ES: `SHIFT`+`×` and `SHIFT`+`÷` are marked nPr/nCr instead of unrelated
  secondary actions. Unverified printed pseudo-legends have been removed.
- The CW VARIABLE key has more faithful boxed-register artwork; gold legends
  sit farther above their raised caps, avoiding log/power-key text clashes.
- Inherited fixes: darker ES body, 2-column MODE LCD, ES Statistics editor
  navigation, CW Solver initial-value/result BACK behavior, circular non-STAT
  menus and HOME; Statistics tables and selectors remain bounded.

**Verification:** Java/JVM engine tests and Android source/UI tests pass with
Android API signature stubs. The original v4.5 AST migration remains intact.
Full Android SDK/Gradle `assembleDebug` and real fx-991ES/fx-991CW side-by-side
hardware comparisons **were not run in this environment**. This is source code,
not a build-verified APK or claim of exact physical-firmware parity.

On Linux/macOS with JDK 17 or later:

```sh
bash scripts/test_engine.sh
bash scripts/test_ui_paths.sh
python3 scripts/check_keypad_geometry.py
python3 scripts/check_no_legacy_parser.py
```

To build an APK on Windows with Android SDK 35 and a compatible JDK:

```powershell
powershell.exe -ExecutionPolicy Bypass -File .\scripts\build_windows.ps1
```

See `docs/V47_DMS_AND_UI_PARITY.md` for new tests and limitations.

---

# NovaCalc Android v4.5 — AST-only scalar calculation and ES/CW parity regression

The legacy recursive-descent scalar parser has been removed. All normal
MathIO, LineIO, function and multi-statement calculations now use the same
`MathIODocument` AST evaluator. Both physical calculator interfaces and their
mode-specific workflows are retained, with newly added engine and UI tests.
The migration was checked against 4,019 original-v4.4 numerical examples with
zero mismatches and complete inherited source-level suites.

See `docs/V45_AST_ONLY_AND_UI_PARITY.md` and `docs/V45_VERIFICATION.md`.
**Complete original-calculator pixel/function parity remains unverified:** an
Android SDK/Gradle build and original fx-991ES/fx-991CW device comparison have
not been run here. The archive contains Java/Android source, not an APK.

```sh
bash scripts/test_engine.sh
bash scripts/test_ui_paths.sh
python scripts/check_keypad_geometry.py
```

For a Windows Android APK build with a configured JDK and SDK:

```powershell
powershell.exe -ExecutionPolicy Bypass -File .\scripts\build_windows.ps1
```

---

# NovaCalc Android v4.4 — AST, Symbolic, and Physical UI corrections

This is a source-tested continuation of v4.3. It strengthens tree-owned MathIO
and exact symbolic output, corrects incremental scientific-notation input and
operator precedence, and reworks ES/CW SHIFT/ALPHA artwork, MathO solution
fractions, Ratio touches, and polynomial/inequality expression alignment.
Secondary legends are more legible on typical 6.1–6.7-inch-class phone
viewports; an in-app preference still controls their size. The underlying
button actions and tap rectangles are unchanged.

See `docs/V44_RELEASE_NOTES.md`, `docs/V44_VERIFICATION.md` and
`docs/V44_PHONE_DEVICE_CHECKLIST.md`. QR and accessibility are outside scope.
Passing Java/stub tests does not certify an Android APK or physical hardware
accuracy. Build on a Windows machine with JDK 17 and Android SDK 35 using:

```powershell
powershell.exe -ExecutionPolicy Bypass -File .\scripts\build_windows.ps1
```

---

# NovaCalc Android v4.3 — AST and CW Mode UI Development

This source release continues the tested v4.2 baseline and the v4.3 Ratio/Equation work. It improves incomplete-parenthesis AST ownership, exact fractional Simul Equation output, expression-style Inequality entry, and bracketed CW Matrix/Vector LCD editors. It also expands automated entry-path coverage across all 13 CW apps. **This is not a certified physical-calculator replica or an Android-APK-verified release.**

- Full feature and verification summary: `docs/V43_AST_AND_MODE_UI_RELEASE.md`
- On-device comparison checklist (not performed): `docs/V43_PHYSICAL_DEVICE_ACCEPTANCE.md`
- Java math suite: `bash scripts/test_engine.sh`
- Java UI/key-path suite: `bash scripts/test_ui_paths.sh`
- Windows Android build: `powershell.exe -ExecutionPolicy Bypass -File .\scripts\build_windows.ps1`

QR and accessibility work remain excluded at user request. Android minimum is API 29. The original fx-991ES and fx-991CW profiles remain separate.

---

# NovaCalc Android v4.2 — AST editing and exact-result expansion

NovaCalc is an independent offline Android scientific calculator with separate
fx-991ES- and fx-991CW-inspired key maps. It is not Casio firmware. QR support
and accessibility enhancements are intentionally excluded from this project.

## v4.2 changes

- Main MathI keys (INS wrapping, fractions, squares/cubes, powers of ten,
  roots, indexed roots, logarithms, integral/derivative/summation templates,
  and DEL) now use retained `MathIODocument` tree transactions rather than
  reconstructing the entire input expression as text after each edit.
- Nested empty-function deletion and empty coefficient/denominator slot
  navigation maintain structural boundaries and undo/redo.
- The exact-output path takes the MathIO document tree as input, with no
  full-expression string-parser retry. A separate LineI compatibility adapter
  still exists, but delegates into that tree evaluator.
- Conservative exact output added for fractional exponents, algebraic
  square-root simplifications, two-surd rationalization, rational logarithms,
  reference-angle inverse trigonometry, factorials, permutations and
  combinations, and selected rational rounding functions.
- Negative real odd-indexed roots now evaluate as real numbers rather than
  selecting a complex branch incorrectly.

## Verification

Run `bash scripts/test_engine.sh` and `bash scripts/test_ui_paths.sh` in a
compatible Linux/macOS Java 17+ environment. On Windows use:

```powershell
powershell.exe -ExecutionPolicy Bypass -File .\scripts\build_windows.ps1
```

The Windows script also attempts an Android Gradle `assembleDebug` with the
installed SDK. A JVM stub-compilation pass does **not** verify an Android APK.

See `docs/V42_AST_SYMBOLIC_RELEASE.md` and `docs/V42_VERIFICATION.md` for the
scope, remaining dependencies, and acceptance results. Complete general CAS,
all legacy-mode expression parsing, exact original firmware rounding,
physical-key differential testing, and native Android device verification
remain open. This release does not claim complete firmware parity.


## Desktop major release v4.24.0

See `README_V4240.md`. This release integrates Android v4.21.1 PREDEVICE and replaces secondary mode/graph text entry with physical-LCD keypad entry.
