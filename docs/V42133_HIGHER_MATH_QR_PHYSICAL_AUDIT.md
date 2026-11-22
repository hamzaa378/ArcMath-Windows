# ArcMath Studio Android v4.21.33 — Higher Mathematics, QR Audit and Physical Coverage

## Baseline / scope

Built on the exact v4.21.32 source release; v4.21.32 remains unchanged for rollback. Android application ID `app.arcmath.studio` and internal Java package `com.novacalc.app` remain unchanged. The packaged v4.21.32 source declared versionName 4.21.31; this release corrects it to `versionCode 421330`, `versionName 4.21.33` to ensure an identifiable in-place update.

All new mathematical operations are gated by `CalculatorProfile.ENHANCED`; existing fx-991ES, fx-991CW, DJ-120D and MJ-12D calculation engines, keypad layouts, and hardware-profile mathematical functions are unchanged. Neither an Advanced-only feature nor its UI is intended as a physical calculator feature.

## Added higher mathematics

Open **Advanced → Labs & Tools → Higher Mathematics** or **Advanced → Integrated Workspace → Multivariable Calculus & Linear Algebra**.

1. **Gradient / Hessian:** user-entered `f(x,y)` and evaluation `(x,y)`; reports scalar output, partial derivatives, numerical Hessian (xx, xy, yy), determinant, and second-derivative stationary classification. The function is compiled into a local MathIO document and evaluated with scoped x and y variables. Smoothness checks reject common cusp behavior. Numerical local tests only, not proof of global behavior.
2. **Damped Newton local minimum:** starting from `(x,y)`, performs a bounded two-dimensional Newton iteration with positive-definite Hessian requirement, step limiting and backtracking line search. Reports solution, gradient/Hessian and iteration count; rejects saddles, maximizers, nonfinite points and nonconvergence. No promise of global minima.
3. **Householder QR least squares:** accepts row-separated design matrix and target vector. Solves a full-column-rank system via Householder reflectors instead of squaring condition error with normal equations. Reports regression coefficients, residual norm and R² (undefined if target values are constant). Supports 2–50 rows and 1–6 columns, with rows >= columns. Rejects rank deficiency/invalid entries and does not silently apply regularization.
4. **Jacobi symmetric eigensystem:** accepts real symmetric 2×2 through 6×6 matrices. Returns sorted eigenvalues, normalized eigenvectors and maximum residual norm. Rejects nonsymmetric, invalid and unsupported-size matrices; eigenvector sign/degeneracy ambiguity disclosed.

All four forms provide a selectable on-screen report and CSV copy with input-change protection. The new mathematical engines use no Android APIs and can be regression tested separately on JDK 17.

## QR verification: correct boundaries

The app's `ArcMathQr.encode` implements standard QR byte-mode level-L symbols, versions 3 and 11, 4-module white quiet zone in the Android `ArcMathQrView`. `AdvancedQrTransfer` packages expression/angle unit and CRC32 to detect accidental alteration; the import workflow validates the payload and previews a new graph before replacing any live graph state.

An **independent OpenCV QRCodeDetector** decoded **6 of 6** symbols back to their exact original UTF-8 payload: official guide link; ordinary ASCII; version 3 maximum 53 bytes; version 11 maximum 321 bytes; UTF-8 math/Asian symbols; and Advanced graph-transfer text. Run the optional reproducible test with `python scripts/verify_qr_with_opencv.py` after installing `opencv-python` and NumPy (the APK build does not depend on them).

These scans establish standards-compliant symbol encoding **for these fixtures only**. They do not establish camera focus/contrast across every real phone, real-screen responsiveness, production APK functionality, manufacturer-issued QR content, Casio ClassPad interoperability, or Casio-hosted graph transfer. The app clearly labels its QR payload as an ArcMath standard QR and its CW guide as an official URL. The original fx-991CW's proprietary online QR handoff remains **not implemented**; do not claim otherwise.

## Four physical-style models: not 100% mathematically complete or hardware-certified

No defensible exact percentage is currently known. The source-based acceptance inventory contains 98 items, which are not all functions and are not weighted by difficulty. They cannot support a completion percentage. Its current statuses are:

| Model | Inventory items | Source-level verified / pending device | Manual/hardware comparison pending | Known missing |
| --- | ---: | ---: | ---: | ---: |
| fx-991ES | 23 | 2 | 21 | 0 |
| fx-991CW | 31 | 8 | 22 | 1 (original proprietary QR) |
| DJ-120D | 23 | 15 | 8 | 0 recorded |
| MJ-12D | 21 | 14 | 7 | 0 recorded |

These counts describe the deliberately chosen acceptance cases in `docs/V4213_FOUR_MODE_ACCEPTANCE_MATRIX.csv`; they do NOT mean that only those many functions have been implemented, nor that remaining items are mathematically broken. A source-level check can validate calculations or keypaths without validating the original physical LCD or hardware timing.

- **fx-991ES PLUS:** COMP, CMPLX, STAT, BASE-N, EQN, MATRIX, TABLE, VECTOR present. Exact symbolic forms, all shift/alpha/SETUP paths, statistical presentation, error timing/precision and every original UI behavior are not fully certified. Do not mistake implementation of principal modes for every original function.
- **fx-991CW:** Calculate, Complex, Statistics, Distribution, Equation/Solver/Inequality, Matrix, Vector, Table, Spreadsheet, Base-N and Math Box have source modules. Exact per-app menu ordering, composite function persistence, spreadsheet reference errors, token byte accounting, Statistics layout, and QR handoff are outstanding. The original CW differs from CW+ variants and should not be conflated.
- **DJ-120D:** four operations, percent/markup, memory/GT, 12-digit display, 150-step review, correction, GO TO, selectors and model-specific keymap have code/tests; hardware LCD/rounding, correction timing and rapid input remain unverified.
- **MJ-12D:** four operations, percent/markup, memory/GT, 12-digit display, review/correction and model-specific keymap have code/tests; display, error handling, rapid input, and physical key sequences remain unverified.

Up-to-date official reference links:
- fx-991CW manual: https://support.casio.com/global/en/calc/manual/fx-570CW_991CW_en/
- fx-991ES PLUS-2: https://www.casio.com/in/scientific-calculators/product.FX-991ESPLUS-2/
- DJ-120D: https://www.casio-intl.com/asia/en/calc/products/DJ-120D/
- MJ-12D: https://www.casio-intl.com/asia/en/calc/products/MJ-12D/

## Source tests and user acceptance

- Linux: `bash scripts/test_v42133_focus.sh --inherited`
- Windows PowerShell (JDK 17 selected by helper): `powershell.exe -NoProfile -ExecutionPolicy Bypass -File .\scripts\test_v42133_focus.ps1 -IncludeInherited`
- Windows native APK: `powershell.exe -NoProfile -ExecutionPolicy Bypass -File .\scripts\build_windows.ps1 -IncludeInherited`
- Independent QR decoder (optional OpenCV): `python scripts/verify_qr_with_opencv.py`
- Hash integrity: `python scripts/verify_v42133_manifest.py`

On real Android hardware: inspect all four Advanced form dialogs with long matrices, copy result CSV, verify screen does not overlap, scan a QR from the screen with an external scanner, import a graph QR from clipboard, then verify unaffected Statistics/Table/brackets and all four original calculators. Compare physical source keypaths and outputs against each original model where possible. Do not treat source-level Java UI stubs or OpenCV offline images as device acceptance.
