# NovaCalc v4.4 — verification record

| Check | Status | Evidence | Limitation |
|---|---|---|---|
| Existing Java engine regression suites | PASS | `scripts/test_engine.sh` | Source-level JVM |
| New v4.4 AST numeric/differential tests | PASS: 2,059 assertions | `V44AstNumericParityTest` | Selected expressions, not exhaustive hardware differences |
| New v4.4 exact symbolic/AST tests | PASS: 84 assertions | `V44SymbolicTreeExpansionTest` | Conservative subset of exact algebra |
| Inherited UI key replay | PASS: 3,649 assertions / 3,598 replayed paths | `UiPathReplayTest` | Simulated Android interfaces |
| New typography/legends/mode/touch tests | PASS: 465 assertions | `V44PhysicalVisualUiTest` | No pixels or physical phone |
| New actual-app AST/EXP input | PASS: 16 assertions | `V44AstMathUiTest` | Simulated key dispatch |
| Portrait/landscape geometry | PASS: 4 layouts × 14 mappings | `check_keypad_geometry.py` | Doesn't prove visual legibility |
| Source/integration contracts | PASS | `check_ui_flow.py`, `check_v30_integration.py`, `check_v31_display.py`, `check_v32_ui_contract.py`, `check_v33_catalog_table.py` | Static tests |
| Android Java API stub compilation | PASS | `check_android_sources_with_stubs.sh` | Not an Android Gradle build |
| Native APK, device touch, physical calculator comparison | **NOT RUN** | None | Still required |

A long combined UI command reached the execution limit after the older UI and v4.4 AST dispatcher checks passed. The additional new v4.4 visual suite was run independently and passed. Do not cite the timed-out combined invocation itself as successful.

QR and accessibility are excluded by request. Original firmware UI, fonts, numerical precision and error handling are **not fully certified**.
