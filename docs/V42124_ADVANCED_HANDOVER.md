# v4.21.24 Advanced development handover

## Baseline

Base: v4.21.23 Graph UI CAS full source release. Preserve v4.21.23 as the source rollback and v4.21.19 as last reported successful native APK unless newer versions are confirmed by the user. Android 8+ (`minSdk 26`), compile/target API 36, JDK 17. No physical modes were edited. Physical hardware acceptance deferred by user.

## Changed files and responsibilities

- `math/AdvancedPhasePortrait.java` — deterministic phase-field sampling, RK4 bounded trajectories, equilibrium numerical solve/Jacobian local classification, CSV/XY CSV export.
- `ui/AdvancedPhaseCanvas.java` — Android Canvas arrow field, trajectories, color distinction, hit testing and tap seed interaction. Does not write memory/Ans.
- `MainActivity.java` — native Advanced Phase Portrait input screen, persisted editable fields, update button, equilibrium, clear, copy, confirmed notebook import, strict physical-mode guard. Original Advanced menu indices preserved by appending only. Advanced Lab and CSV editors reject stale result export after fields are edited.
- `engine-tests/V42124PhasePortraitTest.java` — deterministic accuracy, memory isolation, singularities, input bounds, local stability classification and linked notebook import.
- `engine-tests/V42124AdvancedUiTest.java` — Canvas touch dispatch, code routes, graphic state unchanged, and cross-profile isolation.
- `scripts/test_v42124_focus.ps1` and `.sh` — new mathematical, Android UI and selected historical regression gates.
- `scripts/verify_v42124_manifest.py` — current source manifest verification independent of older-release manifests.
- `app/build.gradle` — versionCode 421240, versionName 4.21.24 (min/target/compile SDK unchanged).

## New mathematical behavior

Use `P=-y`, `Q=x`, window `[-6,6]²`: tapping `(1,0)` produces a closed numerical orbit after approximately `2π`, with RK4 error bounded by the test tolerance for the chosen steps. `P=x, Q=-y` is locally a saddle, `P=-x-y, Q=x-y` a stable spiral, and `P=x,Q=2*y` an unstable node. `P=1/x` omits undefined vector samples and rejects an undefined seed. No claim of general stiff ODE solving, automatic saddle separatrices, arbitrary symbolic integration, or exhaustive global phase analysis.

## Acceptance gate

1. `bash scripts/test_v42124_focus.sh --inherited` (JDK 17) or Windows PowerShell runner: record full test output.
2. Verify 6 physical-mode historical hashes and SHA256 source inventory.
3. Windows native Gradle `assembleDebug`: mandatory to mark APK verified; no native SDK build was run in this source environment.
4. Device: test all 12 Advanced home tiles, then Advanced > Plots > Phase Portrait and Advanced > Tools > Phase Portrait; draw/update invalid and valid formulas, tap trajectories, export CSV, import with confirmation, check worksheet undo, rotate phone and verify no overlap or touch drift.
5. Recheck physical modes ES, CW, DJ, MJ with online-manual workflows; do not introduce non-original buttons or features. Full hardware comparison remains deferred.

## Known limitations / next steps

- Phase trajectories use fixed-step RK4 (bounded to 3000 steps/direction), not adaptive RK45 or symplectic solvers; error estimates and stiff-system warnings are not yet available.
- The new canvas shows directional arrows and solution trajectories, but not analytic integral curves or automatically detected nullclines/separatrices.
- Touch interactions, nested ScrollView gesture conflicts, soft keyboard, view layout in landscape, clipping, accessibility and phone GPU performance need native Android validation.
- The broader CAS, adaptive implicit 3D and cross-lab project history gaps from v4.21.23 remain open.
- Complete original-model hardware fidelity and full historical end-to-end Android acceptance remain unverified.
