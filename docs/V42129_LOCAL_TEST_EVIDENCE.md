# v4.21.29 verification record

Environment: Linux container, OpenJDK 21 with `javac --release 17` and Android test stubs. No Android SDK Gradle APK output or phone acceptance in this environment.

New isolated tests:
- `V42129SensitivityTest`: 27 pass, known function derivatives, deterministic Monte Carlo, sample quantiles, input/model bounds, invalid domains, immutable report outputs.
- `V42129SafeImportUiTest`: 19 pass, clipboard fast path, validation before preview and explicit commit, graph/geometry/workbook checks, original undo and mode isolation.

All inherited suites from `scripts/test_v42128_focus.sh --inherited` passed in the same source run, including numerical, physical calculator, UI source, and prior Advanced tests. The historical protected physical-source hash/normalized-commercial-screen audit passed unchanged.

The full release script rerun including the new source SHA manifest appears in the final packaging validation. Status: SOURCE CHECKS PASS, NATIVE APK BUILD NOT RUN, DEVICE ACCEPTANCE NOT RUN.
