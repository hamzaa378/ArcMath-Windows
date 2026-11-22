# v4.21.21 Engineering Handover — C then D then B

## Baseline and version gate

Unpacked directly from `ArcMath_Studio_Android_v4_21_20_Symbolic_Geometry_3D_LiveData_Source_PREDEVICE.zip`. Android minSdk 26, compile/targetSdk 36, Gradle 8.11.1 / AGP 8.10.1, Java 17, application ID `app.arcmath.studio`, versionCode 421210, versionName 4.21.21. Source-only candidate pending Windows native APK and device verification. Prior owner-reported native-build-successful source is v4.21.19.

## Workstream C — mathematics (implemented FIRST)

- `AdvancedMultipleRegression.java` is a bounded two-predictor OLS fit with centered and scaled columns, reorthogonalized QR, explicit rank-deficiency refusal, coefficient SE/t/p, adjusted R², PRESS, leverage, and 95% Student-t mean/prediction intervals. CSV rows `x1,x2,y`, n 5..2048, no missing values, no causal interpretation. Prediction and CSV diagnostics are public engine outputs. The workspace native form shows fit, intervals, and predictions; clipboard can copy the report.
- `AdvancedCasExpansion.exactMatrixInverse`: exact rational 2..6 square matrix inverse by Gauss-Jordan with determinant and explicit singular refusal; Android CAS menu item appended, old CAS operations unchanged.
- `AdvancedGeometryConstraints.diagnose`: local numerical Jacobian rank estimate and degrees of freedom for existing constraints, included in the solved geometry report. Not a global CAD constraint solver; does not certify global rigidity.

## Workstream D — performance/workspaces (implemented SECOND)

- `AdvancedWorkspaceHistory`: at most 12 complete AWS1/AWS2 archives, AWH1/base64 SHA-256 integrity, bounded encoded storage and old-checkpoint pruning. Undo/redo applied only AFTER `advancedWorkspaceImport` accepts the candidate; new checkpoints after undo discard the previous redo branch. Preferences key `advancedWorkspaceHistoryAWH1`; missing key loads empty. Huge or corrupted snapshots are rejected rather than imported. Existing worksheet undo and one-operation import undo remain independently supported.
- `EnhancedGraphWorkspace.compiledExpressions` upgraded to access-order bounded 64-entry LRU. This avoids clearing all compiled expressions upon reaching the old 24-entry threshold; sampling still occurs on the UI thread and no phone FPS target is claimed.

## Workstream B — graph interaction (implemented THIRD)

- `EnhancedGraphWorkspace.MAX_CURVES=10` across rectangular, polar, parametric, implicit, piecewise and sequence curves (subtype caps remain). Older NCG snapshots still load. `engine-tests/V42121ProgressiveTest` checks ten curves, the eleventh rejection and round-trip persistence.
- Added Advanced Workspace native function manager (add/edit/remove/trace), preserving physical menu entries. All edits validate a cloned graph before committing and reattach the live workbook to the new instance.
- Parameter slider uses `AdvancedParameterSweep` for token-safe `a` substitution and 100 steps, with Cancel restore/Keep commit. Android `SeekBar` is production Android SDK; the project Android stub adds a minimal SeekBar for source/UI verification. Parameter stepping currently reevaluates on the UI thread; actual animation speed must be measured on devices.

## Changed production files

- math: `AdvancedMultipleRegression.java`, `AdvancedWorkspaceHistory.java`, `AdvancedParameterSweep.java` (new); `AdvancedCasExpansion.java`, `AdvancedGeometryConstraints.java`, `EnhancedGraphWorkspace.java` (modified).
- Android: `MainActivity.java` (all new entry points guarded to ENHANCED), `app/build.gradle` version metadata.
- tests: `V42121ProgressiveTest.java`, `V42121AdvancedUiTest.java`, `V42121OnlineReferenceTest.java`, Android SeekBar/DialogInterface/AlertDialog stub updates.
- scripts: `test_v42121_focus.ps1`, `.sh`, `verify_v42121_manifest.py`, updated `build_windows.ps1`. No physical-mode engine/keypad source changes.

## Validation and known gaps

Test direct numerical/geometry/graph/history assertions, stubbed Android UI, selected inherited suites from v4.21.13–20, online original-manufacturer published constants, six protected physical-mode source hashes, and current manifest. Python 3.14 Windows CP1252 issue is addressed with `PYTHONUTF8=1` plus explicit UTF-8 reads in source verifiers.

Open risks: app preference storage quotas on very large archives, Android UI jank during 10-curve redraw or slider dragging, real touch/rotation behavior, very ill-conditioned multivariate regression and small-sample inference assumptions, geometric Jacobian rank near singular points, full general-purpose CAS still unavailable. Original hardware physical acceptance and Play Store readiness are explicitly deferred.

## Next developer actions

1. From a fresh Windows PowerShell session, unpack release, validate `ANDROID_HOME` SDK 36 and JDK 17, run `test_v42121_focus.ps1 -IncludeInherited`, then native `run_gradle.ps1 assembleDebug`.
2. Install on Android 8+ and test: 10 curves with multiple types, saved workspace round-trip, slider cancel/keep and workbook live formula, 12 checkpoints across restart/undo/redo, exact inverse of singular/non-singular matrices, multivariate predictive confidence intervals, geometry free-DOF report.
3. Time repeated graph redraw and slider drag on real phone (do not infer FPS from source tests). Keep user-confirmed v4.21.19 working APK rollback.
4. Improve graph/table split viewing, cas exact simplification, statistical multi-reg diagnostic plots, and geometry constraint robustness only after native/device acceptance.
5. Original physical-mode validation continues via online official manual reference cases only until hardware is available; do not modify physical features to match forum anecdotes.
