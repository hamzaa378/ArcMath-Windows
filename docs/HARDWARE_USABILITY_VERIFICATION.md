# Hardware usability verification

## Delivery gate

Built the desktop JAR with OpenJDK 21 targeting Java 17 using the actual JDK release signature data. The packaged JAR's command-line self-test passed.

The default headless gate, **python scripts/test_hf10.py**, passed five programs and **1,497 assertions**:

| Program | Assertions | Scope |
| --- | ---: | --- |
| HF10ModelRegressionTest | 395 | HF10 scalar behavior, reference-derived LCD rules and mode/model checks |
| HF10RenderedGeometryTest | 163 | The existing viewport, LCD rendering, and hit-testing across different scales |
| StudioSkinTest | 493 | Painted scientific keys and transformed hit targets for multiple shapes, profile controls, original business key inventory, commercial arithmetic and graph samples |
| StudioHardwareUseTest | 226 | The production Swing shell and command routing; all 13 CW apps and all 8 ES modes at 540×590, 920×720 and 1450×900; both business profiles at the same sizes; held CW ON, CW/ES replay, ES reciprocal/factorial, and Advanced LCD and plot controls. Seventeen non-diagnostic Advanced dashboard entries reached their intended screen |
| CommercialStateParityNormalized | 220 | Real Swing timers, review and key routing on both profiles, display/setup and persistence. The state comparison ignores only the timestamp comment emitted by Java Properties.store |

A successful mode-opening check means the correct calculator screen was reached using the rendered controls. It is not an exhaustive check of every mathematical function in that mode. Representative calculation coverage also includes Statistics, Matrix, Vector, Spreadsheet, Table, simultaneous/polynomial equations, inequality and Advanced graph/sample workflows in the supporting suites.

## Baseline differences and limitations

- The older standard headless gate reported **11/12**. The same legacy error-recovery assertion in **V4278HardwareCoreTest** failed on the original upload. The newer HF10 recovery checks pass. No legacy assertions were changed to hide it.
- **CrossProfileAndroidFlowTest** retains its original interval-text discrepancy. The older **V4244ModeParityTest**, **V4251TableMenuParityTest**, **V4263Android42137ParityTest**, **V426Android42134ParityTest**, **V4270WindowsFormParityTest**, and **V4274WindowsInvalidOperationsAndCatalogTest** also reported their same original-baseline expectations. These are not counted in the passing gate.
- **V4271WindowsStatisticsViewportTest** passes, including the scrolled result-row click and display. The plain Java DesktopModel, DesktopModeService, HardwareModeSession and V421 cross-profile regressions also pass.
- Tests sent component-level mouse events through the real Swing surfaces and used actual EDT timers for commercial playback. No native Windows keyboard, display, installer, or DPI setup was tested. An attempted Linux virtual display could not start in the environment, so native Robot acceptance is still open. The Advanced diagnostic popup was not exercised.
- Four exact-model Casio product photos and the cited manuals informed dimensions and placement. Physical devices were not available for side-by-side timing and firmware tests. Replay added here covers scalar Calculate/COMP and Complex/CMPLX. Some older device-specific functions remain approximate.
