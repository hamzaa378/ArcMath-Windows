# NovaCalc v4.2 — Source verification and limitations

## Results in the source development directory

- `bash scripts/test_engine.sh`: **PASS**, inherited mathematical and model tests from all previous versions passed, together with **853 v4.2 AST/symbolic assertions**.
- `bash scripts/test_ui_paths.sh`: **PASS**, **3,649 main UI-path assertions and 3,598 key-dispatch replays**, plus previous focused UI suites and **14 new v4.2 UI assertions**.
- `bash scripts/check_android_sources_with_stubs.sh`: **PASS**. This is Java compilation against test API signatures, not an SDK build.
- Four virtual keypad geometry configurations over 14 viewport mappings each: **PASS** static checks.
- Historical UI and menu integration source contracts: **PASS**.

## What the tests actually demonstrate

MathI key dispatch routes supported template insertion, wrapping, delete and cursor transitions into the persistent AST document. Exact results are derived from tree nodes, with extra rational/logarithmic/surd/reference-angle rules; unsupported forms retain numeric display. The 853 checks include 400 deterministic rational examples, structural edit tests, exact mathematical examples, negative-indexed-root handling and conservative failures.

## Still not verified or completed

- Native Android SDK/Gradle `assembleDebug`, APK installation, real phone rendering, touchscreen latency or OS-version compatibility.
- Side-by-side measurements against original fx-991ES and fx-991CW hardware or exhaustive documentation-level input/output equivalence.
- Complete general-purpose symbolic algebra, arbitrary complex algebraic expressions, exact symbolic integration/differentiation, exact original Casio rounding/error priority.
- All legacy-mode parser paths replaced by direct AST calculation; the dedicated compatibility evaluator intentionally remains for unsupported legacy input and non-MathI modes.
- QR and accessibility development (excluded at user request).

Run `powershell.exe -ExecutionPolicy Bypass -File .\scripts\build_windows.ps1` on a Windows machine with JDK 17–22 and the Android SDK to attempt a true Android APK build.
