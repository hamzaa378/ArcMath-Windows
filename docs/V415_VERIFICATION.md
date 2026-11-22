# NovaCalc 4.15 — Verification and outstanding parity

## Changes and source evidence

Manual reference: https://support.casio.com/global/en/calc/manual/fx-570CW_991CW_en/using_calculator_apps/using_math_box.html
Manual reference: https://support.casio.com/global/en/calc/manual/fx-570CW_991CW_en/using_calculator_apps/distribution_calculations.html
Manual reference: https://support.casio.com/global/en/calc/manual/fx-570CW_991CW_en/using_calculator_apps/statistical_calculations.html

| Area | Source-level correction | Direct regression |
|---|---|---|
| CW Distribution | Nested TOOLS/Edit, x/P column selection, selected-cell CATALOG Store | V415ContextMenusMathBoxUiTest |
| CW Statistics | Selected data-cell CATALOG Store rather than Ans | V415ContextMenusMathBoxUiTest |
| CW Math Box | Manufacturer-only two-item entry menu, four parameter rows, Off/#1/#2/#3 presets | V415ContextMenusMathBoxUiTest |
| CW Math Box | List/Relative Freq, nested Sum/Difference for two dice, BACK retention | V415ContextMenusMathBoxUiTest |
| CW Math Box | Store selected Rel Fr cell and return to the same result grid | V415ContextMenusMathBoxUiTest |
| NovaCalc extensions | Number Line and Unit Circle no longer presented as native 991CW Math Box items | V415ContextMenusMathBoxUiTest |

## Tests

Commands:

```
bash scripts/test_engine.sh
bash scripts/test_ui_paths.sh
python3 scripts/check_no_legacy_parser.py
python3 scripts/check_keypad_geometry.py
```

v4.15 assertions are integrated with the inherited scripts. These compile Android classes against *test stubs* on the local JVM; they do not build an APK, emulate an Android 8 device, or compare LCD pixels with real Casio hardware. See test logs delivered with the release notes where available.

## Known limitations

- Android 8/9 runtime UI and newer Android-target behavior require a native SDK build and device tests.
- `Same Result` seed presets are repeatable inside NovaCalc, not demonstrated Casio-equivalent bit-for-bit sequences.
- LCD typography, keypad secondary legends and all manufacturer menu paths are not yet exhaustively side-by-side verified.
- The original CW's remaining app-specific edge cases, error limits and numerical tolerances require independent manual-backed acceptance tests.
- NovaCalc-only enhancements are separated from physical CW menus but should not be claimed to be Casio-native functions.
