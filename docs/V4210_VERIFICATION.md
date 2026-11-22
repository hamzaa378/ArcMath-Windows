# v4.21.0 verification evidence (2026-11-09)

| Check | Observed outcome |
|---|---|
| Java UI source compilation against Android API signatures | PASS |
| Full `scripts/test_engine.sh` run | PASS, exit code 0 |
| Full `scripts/test_ui_paths.sh` run | PASS, exit code 0 |
| `scripts/test_enhanced_crash_safety.sh` | PASS, exit code 0 |
| New Enhanced parameter trace model | 30 assertions PASS |
| New Enhanced parameter trace UI | 15 assertions PASS |
| New fixed-size Distribution cell rendering | 9 assertions PASS |
| ES/CW long selected-value paging | 78 legacy assertions PASS |
| Original physical mode UI/art theme isolation | 810 inherited assertions PASS |
| Commercial rapid key and arithmetic engine | 25,000 deterministic actions PASS |
| Base-N conversion/addition | 1,452 inherited assertions PASS |
| Native Gradle assembleDebug with Android SDK | NOT RUN — Android SDK unavailable in this environment |
| On-device acceptance and four-model physical artwork pixel comparison | NOT RUN |

A prior complete UI attempt uncovered a preexisting v4.20.9 defect: raw long numeric selected-cell data reset its horizontal page when the renderer tried scientific notation. The renderer now preserves raw long-cell paging. Its v4.16 long-value regression passes again. Two older tests that expected exactly 17 graph options were updated to expect 18; all existing action indexes remain identical, with only the new extra-curve trace action appended.

The crash-safety test **deliberately injects a renderer exception** to verify safe recovery. Stack traces in that log for an `injected rendering fault` are expected, not actual test failures.

Logs included in this package: `docs/testlogs/v4210_engine.log`, `docs/testlogs/v4210_ui.log`, `docs/testlogs/v4210_safety.log`, `docs/testlogs/v4210_compile.log`.
