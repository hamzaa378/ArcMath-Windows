# NovaCalc v1.8 — Verification and release checklist

- Base: v1.7 working APK reported by the user, code retained in source tree.
- Updated: quartile/median/rank-based frequency summaries, population and sample variances, extended sums, two-variable extrema, CW CATALOG filtering, ES STAT seven-category hierarchy, CW sort/edit, seven-regression predicted x/y forms.
- Tests run during source preparation: original 874 Java assertions and 89 new quartile/frequency/regression/catalog assertions. Total: **963 passing assertions**.
- Compiler: Java 17 `--release 17` for engine and Android source using API-signature stubs.
- No actual Android SDK/Gradle build or APK run was performed in this preparation environment; no new APK is bundled.
- The Android 10+ minimum remains API level 29, subject to actual multi-device verification.
- On Windows run: `powershell.exe -ExecutionPolicy Bypass -File .\scripts\build_windows.ps1`.
- Device acceptance: CW 1-var input `1,2,3,4,5` as individual x rows, `TOOLS > 1-Var Results` → Q1=1.5, Med=3, Q3=4.5; CW CATALOG > Statistics > Min/Max/Quartile; CW 2-var CATALOG must omit quartiles; ES SHIFT 1 STAT > MinMax must show only minX/maxX; weighted frequency samples, sorting preserved paired rows, regression estimates and BACK/EXE workflow.
- Compare numeric results and precision with the physical models before declaring behavior identical.
