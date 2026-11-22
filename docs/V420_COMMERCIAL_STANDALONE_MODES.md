# v4.20.0 — DJ-120D and MJ-12D as independent NovaCalc modes

## Scope

Following the user’s placement correction, the two commercial calculators are
**top-level launch choices**, on the same selector as fx-991ES, fx-991CW, and
NovaCalc Enhanced. They are not sub-applications, HOME modes, or menu entries
within Enhanced. All five options have explicitly named profile identifiers.

| Profile choice | Identifier | Own UI | Scientific engine |
|---|---|---|---|
| fx-991ES Classic | `ES` | ES scientific skin | Existing AST |
| fx-991CW ClassWiz | `CW` | CW scientific skin | Existing AST |
| NovaCalc Enhanced | `ENHANCED` | Enhanced CW scientific skin + graph | Existing AST |
| Casio DJ-120D | `DJ-120D` | DJ commercial keypad | Independent `BigDecimal` engine |
| Casio MJ-12D | `MJ-12D` | MJ commercial keypad | Independent `BigDecimal` engine |

The scientific `CalculatorProfile` enum stores all five choices for session
identity and persistent mode selection. `CalculatorSkin` draws and dispatches
five matching touch targets, including a five-column landscape layout.
`MainActivity` opens the proper commercial view when its standalone profile is
selected. A profile-model guard prevents cross-launch from other profiles.
Commercial `BACK` returns to the five-mode selector. Both commercial engines
preserve distinct in-memory states as the user changes modes during an activity.
They are not yet persisted across process termination.

## Exclusions and compatibility

- Existing fx-991ES and fx-991CW computational paths, CATALOG, TOOLS, apps and
  key artwork were not modified by this placement change.
- Enhanced retains the graph workbench, scientific tools and existing UI.
- No direct `Switch DJ / MJ` button and no commercial entry inside Enhanced Tools.
- Virtual history tape and Android option dialogs are optional software
  conveniences; they are not claimed to be original model functions.
- The DJ/MJ key layouts are approximations, not certified visual replicas.
- Physical-model comparison, native APK build, and real-device testing remain
  outstanding. Do not claim complete feature or artwork parity.

## Verification in this container

- Java 17-compatible source compiled against Android API stubs: PASS.
- `scripts/test_engine.sh`: PASS, including 102 commercial manual/edge assertions
  and 25,000 deterministic mixed-key fuzz actions.
- `scripts/test_ui_paths.sh`: PASS, including legacy source UI workflow and the
  17 standalone-mode and 25 five-choice portrait/landscape touch assertions.
- `scripts/test_enhanced_crash_safety.sh`: PASS. An intentionally injected Canvas
  exception prints a diagnostic during this suite; this is expected by its test.
- Android Gradle `assembleDebug`: NOT RUN (Android SDK/Gradle wrapper unavailable
  in this environment); phone/device verification: NOT RUN.

## User acceptance sequence

1. Launch the app; confirm all five choices are visible without overlap in
   portrait and landscape.
2. Tap `Casio DJ-120D`; test `6 ÷ 3 × 5 + 2.4 − 1 =` → `11.4`.
3. Verify `000`, `GO TO`, the 150-step review and DJ-only rounding selectors.
4. Press `‹ Calculator modes`, select `Casio MJ-12D`; verify separate keypad,
   `00`, correct/review/MU/memory, and no DJ `000` or GO TO key.
5. Switch back to DJ-120D; verify the model’s calculation state is retained.
6. Select `NovaCalc Enhanced`; confirm commercial calculators are absent from
   Enhanced Tools and graphing still opens.
7. Select fx-991CW; test Base-N conversion and addition. Select fx-991ES; test
   icon readability and Ans continuation after `=`.
8. Repeat on both previously affected Android phones and check crash logs.

## Primary manufacturer references

- Casio DJ-120D official product overview:
  https://www.casio-intl.com/asia/en/calc/products/DJ-120D/
- Casio MJ-12D official product overview:
  https://www.casio-intl.com/asia/en/calc/products/MJ-12D/
- Casio DJ-120D user guide (with MJ-100D/120D variants; not MJ-12D):
  https://www.casio.com/content/dam/casio/global/support/manuals/calculators/pdf/004-en/d/DJ-120D_JJ-120D_MJ-100D_MJ-120D_WB_EN.pdf

The official DJ-120D manual documents that the final `=`/`%` is a recorded
step and only the first 150 review steps are accessible. The MJ-12D model is
kept distinct from MJ-120D/12Da and newer 300-step variants. Device and
manual-to-behavior differential verification is still needed.
