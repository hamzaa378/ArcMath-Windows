# NovaCalc v4.1 verification report

## Completed in this source environment

- `bash scripts/test_engine.sh`: **PASS**. Inherited Java math/model regressions through v4.0 passed.
- `V41AstAndSymbolicTest`: **12,645 assertions passed** for persistent AST, typed-digit normalization, direct evaluation, calculus and bounded exact results.
- `V41AstNestedEditorTest`: **1,404 assertions passed** for nested ordinary groups, function calls, tree-owned wrapping/deletion, randomized nested root expressions and undo.
- `bash scripts/test_ui_paths.sh`: **PASS**. Core UI replay: 3,649 assertions covering 3,598 `MainActivity.onKey` paths, with prior version-specific tests still passing.
- `V41MathUiTest`: **30 assertions passed** for ES/CW MathIO entry, selected structural templates and evaluation through production key dispatch.
- Android Java compilation against locally supplied minimal Android API stubs: **PASS**.
- `check_keypad_geometry.py`, `check_ui_flow.py`, `check_v22_manual_paths.py`, `check_v23_parity.py`, `check_v24_workflow.py`, `check_v30_integration.py`, `check_v31_display.py`, `check_v32_ui_contract.py`: **PASS**.

## Not completed / not claimed

- Android SDK/Gradle `assembleDebug`, an installable v4.1 APK, instrumented UI tests, real device input latency, or hardware screen parity.
- An exhaustive original physical-device differential test for every supported combination of mathematical templates, menus and errors.
- Complete AST-only semantics for all legacy modes, arbitrary symbolic mathematics, or bit-exact firmware rounding.

## Repeat on Windows

Run `powershell.exe -ExecutionPolicy Bypass -File .\\scripts\\build_windows.ps1` from the extracted project root with a compatible JDK and Android SDK. Only a successful Android Gradle build and device installation establish an APK-level result.
