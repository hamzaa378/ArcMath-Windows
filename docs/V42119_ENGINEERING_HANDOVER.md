# v4.21.19 Engineering Handover

## Source and baseline
The release is based on v4.21.18 Diagnostics/Contours/Statistics. Do not replace the latest user-confirmed working APK before verifying this candidate. The project uses JDK 17, AGP 8.10.1, Gradle wrapper 8.11.1, Android SDK API 36, minSdk 26.

## Files and ownership
- `app/src/main/java/com/novacalc/app/math/AdvancedPersistentConstraints.java` — immutable project results for saved constraint specifications, transaction-safe move, CRC AGCP1 and mutation detection/rollback.
- `AdvancedGeometryConstraints.java`, `AdvancedGeometryScene.java` — inherited local solver and dependent geometry; not modified this release.
- `app/src/main/java/com/novacalc/app/ui/AdvancedGeometryCanvas.java` — optional PointMover callback used exclusively by Advanced to enforce constraints during drag.
- `app/src/main/java/com/novacalc/app/math/AdvancedCasExpansion.java` — exact 2–6-variable linear equation solving, linear-denominator rational polynomial primitives.
- `AdvancedAdaptiveSurface.java` — cached adaptive triangle geometry for explicit z=f(x,y), bounded 9000 triangles and roughly 4200 sampled coordinates.
- `AdvancedSurface3D.java` — safe height evaluation via existing AST.
- `app/src/main/java/com/novacalc/app/ui/AdvancedSurfaceCanvas.java` — adaptive shaded/wireframe drawing and toggle, cached while rotating.
- `AdvancedLinkedWorkbook.java` — six live statistical range functions using the existing circular-reference detection and undo logic.
- `AdvancedWorkspaceArchive.java` — backward-compatible AWS1 and optional AWS2 with saved geometry rules.
- `app/src/main/java/com/novacalc/app/MainActivity.java` — Advanced-only settings, forms, reusable constraint UI and worksheet statistics insertion.
- `engine-tests/V42119AdvancedDepthTest.java` — core numerical, rollback, corruption, legacy saves and distribution of input tests.
- `engine-tests/V42119AdvancedUiTest.java` — source-level Android stub rendering, touch events, Advanced-only UI and profile isolation.
- `scripts/test_v42119_focus.ps1`, `.sh`, and `verify_v42119_manifest.py` — reproducible source gates.

## Verified in this execution environment
- New numerical math assertions and UI stub tests PASS.
- Selected inherited v4.21.13, 15, 16, 17 and 18 numerical/UI suites PASS.
- Android Java production source compilation against the project Android API stubs PASS.
- Six physical calculator engine/keymap source hash checks PASS.
- Full historical test suite has not been rerun to completion, and no Android SDK-native APK compilation or on-device acceptance was performed here.

## Compatibility and project formats
- `AWS1` remains the original 5-section portable workspace. On projects with persistent geometric constraints, `AWS2` stores the same 5 sections plus an optional CRC-validated `AGCP1` rules/geometry record. Invalid imports are rejected before changing live workspace; old AWS1 imports clear rules.
- MainActivity stores the constraint project in `ADVANCED_CONSTRAINTS_PREF`, separate from the original AGG geometry preference, and keeps the two in sync before saving.
- Legacy 3D project format and graph formulas are unchanged. Adaptive mesh selection is a display option and is *not* currently saved with the 3D camera project.
- Worksheet statistical formulas persist as ordinary cells under the existing ALW1 format. No new physical-calculator features were added.

## Numerical guardrails
- Constraint solve is local Gauss–Newton with 1–10 independent points, 32 rules and bounded iterations; nonconvergent/incompatible changes are rejected. It does not guarantee a globally unique solution, especially at singular configurations.
- Adaptive 3D triangulation uses finite midpoint sampling to avoid joining common poles/holes. It is a bounded numerical preview, not mathematical proof of continuity or watertight triangulation.
- CAS exact arithmetic is bounded by polynomial degree and 80-digit rational numerator/denominator limits. General symbolic antiderivatives, assumptions, transcendental systems and symbolic geometry remain out of scope.
- Live statistical ranges are single-column, increasing A1–L64 ranges and reject blanks/circular dependencies. Slope/intercept require nonconstant predictor; correlation requires variation in both series.

## Acceptance still needed
Native Windows/Android SDK 36 debug build, install on Android 8 and modern Android, manual point dragging with conflicting rules, adaptive 3D rotation and stress test on low-end devices, worksheet range inputs and undo, background/resume/rotation persistence, and Play Store final branding/design review.

## Continuation priorities
1. Device acceptance and optimization first; avoid more menu sprawl.
2. Constraint solver performance and continuous drag constraints; richer user feedback for rejected drags.
3. Adaptive implicit surfaces with better topology/watertight seams and GPU-backed rendering.
4. More CAS exact integration classes and symbolic-system solving, with transparent unsupported cases.
5. Worksheet statistical inference functions, graphical output links and project-level undo.
