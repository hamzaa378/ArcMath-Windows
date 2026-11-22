# NovaCalc v4.21.3 verification evidence

Source: v4.21.2 plus Enhanced XY scatter. Tests were rerun after the final scatter numerical-range validation adjustment.

| Suite | Result |
|---|---|
| `bash scripts/test_engine.sh` | PASS, exit 0 |
| `bash scripts/test_ui_paths.sh` | PASS, exit 0 |
| `bash scripts/test_enhanced_crash_safety.sh` | PASS, exit 0 (earlier run; new patch retested with focused suite) |
| `bash scripts/test_v4213_focus.sh` | PASS |
| Enhanced scatter statistical/serialization tests | 44 assertions PASS |
| Production Enhanced scatter UI/isolation tests | 18 assertions PASS |
| Four-mode physical-source audit | 114 assertions PASS |
| Android Java compile against API signature stubs | PASS |
| Native Android SDK / Gradle APK build | NOT RUN: Android SDK unavailable here |
| Phone/physical Casio key-by-key and pixel tests | NOT RUN |

The crash suite intentionally logs a simulated rendering exception to test error recovery. This is expected test output, not a runtime failure. A small final Enhanced-only range validation amendment was source/stub-compiled and focused retested after the earlier crash suite completed. The full math/UI suites were rerun afterwards.

**Physical certification boundary:** source-level regressions do not prove firmware-equivalent numeric precision, pixel-perfect key artwork, production Android hitbox sizes, audio/solar/power behavior, 150-step hardware timing, or rapid key rollover.

Test logs are included below `docs/V4213_test_logs/`.
