# v4.21.22 engineering handover — C → D → B

## Source and acceptance baseline

Release developed from v4.21.21, preserving all pre-existing calculators and UI workflows. v4.21.19 is the latest owner-reported native-build-successful APK. This package is source-verified only, not yet native-build- or phone-verified. minSdk 26 (Android 8), target/compile API 36, JDK 17, Gradle 8.11.1. Application ID `app.arcmath.studio`, new versionCode 421220, versionName 4.21.22. Four hardware-fidelity profiles remain unchanged; all new functionality is gated to Advanced.

## Checkpoint C — exact rational-function limit analysis

- `AdvancedRationalLimits.java` implements finite point and ±infinity limits for quotients of exact rational-coefficient univariate polynomials (degree ≤12, parser-supported polynomial grammar). This class does not claim arbitrary symbolic limits.
- For finite points, exact repeated factor cancellation gives the vanishing orders. Distinguishes ordinary finite limits, removable singularities, finite zero, opposite-sign poles with non-existent two-sided limits, and same-sign infinite limits; reports left/right signs. Infinity uses exact leading coefficients and degree comparison. Zero denominator rejected and undefined original-domain points explicitly disclosed.
- Advanced → Workspace → CAS Extended → Exact rational-function limits opens a one-screen form. Tests use rational holes, repeated zeros, one-sided poles, infinity, randomized cancellations, and invalid inputs.

## Checkpoint D — six named Advanced projects

- `AdvancedProjectCatalog.java` stores at most 6 named *complete AWS1/AWS2 snapshots*, each individually validated before accepting. An APC1 serialized catalog contains a whole-catalog SHA-256 integrity check. A prospective save is built and size-checked before mutating live catalog state. Names allow 1..40 limited characters; each snapshot under 200k chars; total store under 1.8M chars.
- UI adds Advanced Workspace → Named Advanced Projects with save/overwrite, open (confirm), rename, delete (confirm), list, and snapshot copy. Preferences key `advancedNamedProjectsAPC1`. Import uses the pre-existing validated, atomic `advancedWorkspaceImport` path, preserving the rollback snapshot. The history timeline is separate and unchanged.
- The size cap is a source-level safeguard, not proof that large SharedPreferences writes are fast or reliable on every Android device. Do not treat it as a complete file-based project manager.

## Checkpoint B — live graph/table view

- `AdvancedGraphTableInspector.java` samples 2–81 rows over a finite interval, all rectangular formulas (up to ten), preserving undefined gaps and producing CSV. Sampling never writes calculator memory or changes graph state.
- `AdvancedSplitGraphCanvas.java` draws a compact multi-curve chart alongside a numerical table on the **same Android dialog**; dragging selects nearest table X, highlights the trace marker, and updates the current Advanced trace. CSV can be copied. It intentionally uses bounded sampling, not real-time 3D or complex implicit meshes.
- Advanced Workspace → Linked Graph + Table opens the split view using current X window and 41 rows. Changing the graph in the normal editor and reopening regenerates linked data. The dialog is synchronized for trace selection; full simultaneous editing in both panels remains outstanding.

## Exact changed production scope

New: `app/src/main/java/com/novacalc/app/math/AdvancedRationalLimits.java`, `AdvancedProjectCatalog.java`, `AdvancedGraphTableInspector.java`, `app/src/main/java/com/novacalc/app/ui/AdvancedSplitGraphCanvas.java`.
Modified: `app/src/main/java/com/novacalc/app/MainActivity.java`, `app/build.gradle` (version metadata only).
Tests: `engine-tests/V42122EngineeringTest.java`, `V42122AdvancedUiTest.java`. New runners, manifest, feature coverage and documentation.
Six protected physical-key/engine source files are unchanged and hash-verified against v4.21.8.1, but original-hardware tests are expressly deferred.

## Reproduction

Windows PowerShell fresh session: set `ANDROID_HOME=$env:LOCALAPPDATA\Android\Sdk`, `ANDROID_SDK_ROOT`, `PYTHONUTF8=1`. Run `powershell -NoProfile -ExecutionPolicy Bypass -File .\scripts\test_v42122_focus.ps1 -IncludeInherited`; check exit code; then `powershell -NoProfile -ExecutionPolicy Bypass -File .\scripts\run_gradle.ps1 assembleDebug` (or `build_windows.ps1 -IncludeInherited` for both). Build output should be under `app\build\outputs\apk\debug\app-debug.apk` after a successful native build. The source tests also run on Linux as `bash scripts/test_v42122_focus.sh --inherited` with JDK >=17.

## Verified / incomplete

- New numerical tests (3,510 assertions) and UI-stub tests (16 assertions) passed in local development.
- v4.21.13–21 selected inherited numerical and UI suites passed against changed source.
- Source-only Java API stub compilation passed; native APK compilation and phone acceptance remain unverified for v4.21.22.
- Physical-key/engine source hashes match the historical protected baseline; real-world hardware comparison remains deferred by user.
- Release manifests verify every distributed source file and integrity metadata after fresh ZIP extraction.

## Follow-up roadmap C → D → B

C: extend bounded symbolic solving and geometry constraint robustness with independent test oracles. D: profile named-project persistence on-device and move larger projects to storage with safe migration; measure rendering FPS and memory use. B: add configurable split-screen panel sizes, editable table cells with graph live updates, and parameter slider performance/coalescing. Native Android device acceptance is the next release gate. These are outstanding, not implemented.
