# v4.21.19 Source-level test evidence

The automated source tests were run in this environment. All totals refer to assertions from JVM/source-level suites, not an Android APK.

- V42119AdvancedDepthTest: 4,874 passed (exact rational CAS, geometric constraint persistence and rollback, adaptive 3D, statistical worksheets, AWS2 integrity)
- V42119AdvancedUiTest: 20 passed (adaptive Canvas draw, constrained touch drag, Advanced UI route, physical-mode isolation)
- V42118AdvancedDiagnosticsTest: 1,477 passed
- V42117FiveLabsTest: 13,761 passed
- V42116AdvancedIntegrationTest: 1,053 passed
- V42113IntegratedAdvancedCoreTest: 174 passed
- V42113DynamicGeometryTest: 26 passed
- V42115ExactCasGeometryTest: 906 passed
- V42115SurfaceIntegrityTest: 44 passed
- V42118AdvancedUiTest: 15 passed
- V42117FiveLabsUiTest: 41 passed
- V42116SurfaceUiTest: 13 passed
- V42113IntegratedUiTest: 23 passed
- V42115AdvancedUiIsolationTest: 8 passed
- Enhanced crash-safety suite: PASS, including 10,960 randomized production key-dispatch actions and Canvas fault injection/recovery (the deliberately injected exception is expected test output).
- Physical mode hash audit: 6/6 protected source files unchanged.
- Production Java Android API stub compilation: PASS.

Not performed: full historical run through all older tests; Android SDK native compile; emulator/phone acceptance and performance profiling.
