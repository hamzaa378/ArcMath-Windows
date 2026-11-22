# ArcMath Studio v4.21.17 — Test evidence (source environment)

| Gate | Result | Scope |
|---|---|---|
| `V42117FiveLabsTest` | **PASS: 13,761 assertions** | t/F/chi-square/beta/normal/binomial/Poisson distribution identities, quantile values, 1,000 normal PDF/CDF fuzz points and monotonic checks, t/Welch/chi-square/ANOVA, invalid-input checks, regression, CAS, atomic geometry constraint solve, sphere implicit marching-tetrahedra vertices, AIMP1 save/restore/corruption handling, explicit 3D continuity |
| `V42117FiveLabsUiTest` | **PASS: 41 assertions** | Actual MainActivity Advanced route methods under Android API stubs, 2D distribution graph, shaded explicit 3D modes, implicit surface Canvas/draw/camera reset, physical-profile no-access guards |
| `scripts/check_android_sources_with_stubs.sh` | PASS | All production Java UI/math classes compile against minimal Android stubs with Java 17 source setting; not real Android build |
| `V42116AdvancedIntegrationTest` | PASS: 1,053 prior assertions | Existing roots, geometry, 3D probe/project, and graph/table sync |
| `V42116SurfaceUiTest` | PASS: 13 assertions | Prior 3D Canvas and Advanced guard checks |
| `scripts/test_v42115_focus.sh` | PASS | 906 prior CAS/geometry, 44 surface/camera, 8 UI and protected 6-file audit |
| `scripts/check_v4219_physical_fidelity.py` | PASS | Six physical key/engine hashes match original corrected v4.21.8.1 baseline |
| `scripts/verify_v42117_manifest.py` | Run after final package generation | Full package integrity, exact file inventory, hashes |
| Native Gradle `assembleDebug` | **NOT RUN** | Windows JDK 17 + Android SDK API 36 required |
| Android on-device physical modes and Advanced UI acceptance | **NOT RUN** | Test through Android device/ADB, rotate, keyboard, limits and performance |
| Full historical regression suite | **NOT RUN END TO END** | Earlier focused suites are not full historic proof |

**Important:** The archived `verify_v42116_manifest.py` reports mismatches against new v4.21.17 code by design; run `verify_v42117_manifest.py` on this release. Earlier functional tests were run separately without asserting old source hashes.

## Reproduction

`bash scripts/test_v42117_focus.sh` or `bash scripts/test_v42117_focus.sh --with-inherited` on Linux/WSL; Windows PowerShell counterpart `scripts/test_v42117_focus.ps1` supports `-IncludeInherited`. For a native APK on Windows, use `scripts/run_gradle.ps1 assembleDebug` after installing Android SDK Platform 36. See README for the full sequence and handover for unverified claims.
