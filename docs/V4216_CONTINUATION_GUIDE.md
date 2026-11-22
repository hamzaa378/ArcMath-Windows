# ArcMath Android v4.21.6 continuation and reproducibility

## Code provenance and release identity

This archive is an **incremental candidate from the v4.21.5 source preview**. It does not replace the separate original v4.21.5 ZIP. New Android build fields: `versionCode 42106`, `versionName 4.21.6`, minSdk 26, compile/target 36, applicationId `app.arcmath.studio`. Internal Java package `com.novacalc.app` was intentionally retained for code compatibility.

## Existing directories

- `app/src/main/java/com/novacalc/app/math/`: Java graph and calculation engines. New logic is in `EnhancedGraphWorkspace.java` and `EnhancedImplicitContour.java`. Existing scientific/commercial engine sources were not altered in this release.
- `app/src/main/java/com/novacalc/app/MainActivity.java`: Advanced graph menu options 43–48, native calculator forms, error handling, workspace snapshot save/load.
- `app/src/main/java/com/novacalc/app/ui/CalculatorSkin.java`: graph mask compositing and legend, drawing with precomputed regions.
- `engine-tests/V4216AdvancedRegionsGeometryTest.java`: numeric, NCG5 persistence/backwards compatibility, failure/rollback, contour and geometry.
- `engine-tests/V4216AdvancedRegionsGeometryUiTest.java`: production Android key dispatch and renderer using local Android signature stubs.
- `scripts/test_v4216_focus.sh` and `.ps1`: focused source regression entrypoints.
- `docs/test_evidence/`: terminal outputs for completed and incomplete test suites. The inherited-engine/UI logs are *partial*, not evidence of a full-suite PASS.

## Intentional minor legacy-test maintenance

- `V4214EnhancedAdvancedGraphUiTest.java`: changed a historical exactly-43-options assertion to at-least-43, while preserving all original positional checks. New menu items are appended, never inserted into the first 43 positions.
- `EnhancedGraphG1UiTest.java`: changed an obsolete `ENHANCED GRAPH` heading assertion to `ADVANCED GRAPH`, consistent with already-present provisional ArcMath v4.21.5 branding. No production code was changed to fake either test.

## Verification and build

Use the root `README.md` and `docs/V4216_ADVANCED_REGIONS_GEOMETRY_VERIFICATION.md` for platform-specific commands and the device acceptance gate. This ZIP includes source and local signature-test stubs; it **does not include a verified APK**. The `gradlew` script may require an available Gradle distribution and network access; native builds need the Android SDK API 36 installed. The initial Windows native build is best run with the existing `scripts/build_windows.ps1` under a fresh PowerShell session.

## Known limitations and next steps

1. Native build + Android 8–16 install/launch checks, portrait/landscape, small-screen menu scalability, responsiveness of two simultaneous 48×48 masks and contours.
2. More adaptive implicit contour geometry and mesh stitching, robustness at tangencies/islands, exact edge/boundary awareness for inequalities, richer boolean region trees and interactive geometry.
3. Improve graph/table synchronization, user-defined symbolic objects, in-app dataset CSV file picking (clipboard support exists), and numerical solver coverage.
4. Review the provisional public name, icon, distinctive calculator-style appearance, IP/trademark risks and Play policies before submission. The release is **not legally certified**.
5. Preserve the untouched v4.21.5 ZIP as the rollback before another large engineering update.

## Changed production sources

Exactly five production files were changed: `EnhancedGraphWorkspace.java`, `EnhancedImplicitContour.java`, `MainActivity.java`, `CalculatorSkin.java`, and `app/build.gradle`. Other calculator math engine implementations are identical to v4.21.5 by byte comparison. The original baseline had zero missing files in this candidate.
