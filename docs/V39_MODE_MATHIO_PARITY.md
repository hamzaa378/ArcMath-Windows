# NovaCalc v3.9 — MathIO and CW mode parity engineering report

## Scope and evidence

Baseline: v3.8. Target: original fx-991ES and original fx-991CW (not fx-991ES PLUS or newer CW+). The user excluded Casio QR handoff and accessibility work. This update covers the already-in-progress MathIO AST work and defects in the CW Ratio, Equation Solver, Simultaneous Equation, Inequality, Distribution, Vector, and Base-N paths.

**This is a source-tested project, not a complete real-calculator replica.** Manual-based paths were compared with Casio's official online fx-991CW guide. A JVM Android-stub harness exercises the `MainActivity.onKey()` handler, but cannot prove physical key feel, screenshot parity, on-device speed, or firmware numerical identity. No physical Casio device is attached, and the environment does not have an Android SDK/Gradle installation for APK assembly.

## Implemented and regression-covered in v3.9

| Area | Improvement | Source-level acceptance |
|---|---|---|
| MathIO AST evaluation | Supported arithmetic, fractions, roots, powers and function nodes evaluated from `MathIODocument` directly; advanced functions deliberately fall back to compatibility expression evaluation | Direct-AST test and inherited nested-edit/fuzz suite |
| Ratio (CW) | Two expressions `A:B=X:D` and `A:B=C:X`, coefficient grid initialized/reset to 1, zero-coefficient Math ERROR, BACK to type menu, distinct result page | Sample `3:8=X:12` gives 4.5; `1:2=10:X` gives 20; reset/error/navigation checks |
| Solver (CW) | Equation input, variable target, initial guess, Execute, Newton root and L−R residual, Continue/Exit on nonconvergence | `x²−2=0` and `x²−B/2=0`, result and return-key workflow tests |
| Simul Equation (CW) | `2/3/4 Unknowns`, row/column coefficient grid and one solution page per unknown; AC zeros all coefficients; BACK returns to unknown count | 2x2 example x=3, y=2; paginated UI tests |
| Inequality (CW) | Degree menu; full polynomial sign options `>`, `<`, `≥`, `≤`; coefficient editor; reset; return to same sign choice, then degree | `x²+2x−3≥0`, No Solution, All Real Numbers, result/back hierarchy |
| Distribution (CW) | Seven documented types; List vs Variable only for binomial/Poisson; retained named parameters; separate Variable result and BACK parameter return | Binomial CD, Normal PD, 45-entry list and shared μ retention |
| Vector (CW) | Begins at calculation screen; variable list reachable with VARIABLE or TOOLS; 2D/3D dimension selection and stored-vector edit choices | Launch → variable list → VctA 2D → edit/store; operations tests retained |
| Base-N (CW) | FORMAT cycles Dec → Hex → Bin → Oct, mixed-radix digit validation inside `h()`, `b()`, `o()`, `d()`; signed word checks retained | Binary 11 + hexadecimal `h(1F)` = 34; format cycle and range tests |
| Android source and integration | Source compiles against minimal Android API test doubles; original key-dispatch replays and geometry contracts | `scripts/test_engine.sh`, `scripts/test_ui_paths.sh`, `scripts/check_keypad_geometry.py` and older static integration checks |

## Representative original CW paths tested

- `HOME → Ratio → A:B=X:D → coefficients → EXE → X → BACK → coefficients`.
- `HOME → Equation → Simul Equation → 2 Unknowns → coefficient editor → individual x/y result pages → BACK`.
- `HOME → Equation → Solver → equation → Solve Target → initial value → Execute → result (X and L−R)`.
- `HOME → Inequality → degree → full inequality expression/sign → coefficient editor → result → BACK → expression/sign → BACK → degree`.
- `HOME → Distribution → Normal PD → Variable parameters → result → BACK to parameters`; `Binomial/Poisson → List or Variable`.
- `HOME → Vector → calculation screen → VARIABLE → VctA → Dimensions/Confirm → vector editor`; `TOOLS → Define Vector / Vector Calc`.
- `HOME → Base-N → FORMAT` cycles four radices and CATALOG holds hexadecimal, base-prefix and logic commands.

## Remaining non-QR differences

1. **MathIO is still hybrid**. Although supported calculations use direct AST evaluation, some edits and legacy features still use serialized-source reconstruction and fallback evaluation. It is not yet a pure AST-owned editor/evaluator for every input.
2. **Symbolic formatting is bounded**. General exact surd/π rationalization, all nontrivial complex forms and hardware rounding/error thresholds are not guaranteed equivalent.
3. **Solver convergence and errors vary**. Newton damping and tolerance are independent algorithms, not bit-for-bit Casio solver firmware. Numerical failure and initial-value retry should be checked on hardware.
4. **Inequality interval layout is original NovaCalc text**. It computes real intervals, but exact hardware interval glyphs, line wraps and extreme near-repeated root behavior are not certified.
5. **Distribution list and result formatting**. Shared parameter persistence and core list operations work; every invalid row, the six-significant-digit hardware precision, screen layout and TOOLS order still need device comparisons.
6. **Vector and Base-N menus remain partially generalized**. Some individual vector-store/copy shortcuts, bitword error boundaries, and rare nested prefix cases still need more paths and Casio screenshots.
7. **Other applications** (Statistics, Matrix, Spreadsheet, Math Box, CATALOG/FORMAT/SETTINGS) were regression-checked for preserved behavior, not fully verified against original firmware in this release.
8. **Android device validation pending**. Native `assembleDebug`, emulator/phone installation, screenshots, font sizes, LCD scroll/overflow, touch behavior and key feedback remain untested here. Accessibility is out of scope by request.

## Independent official references

- Original CW Equation, Solver, and Simul Equation: https://support.casio.com/global/en/calc/manual/fx-570CW_991CW_en/using_calculator_apps/equation_calculations.html
- Inequality: https://support.casio.com/global/en/calc/manual/fx-570CW_991CW_en/using_calculator_apps/inequality_calculations.html
- Distribution: https://support.casio.com/global/en/calc/manual/fx-570CW_991CW_en/using_calculator_apps/distribution_calculations.html
- Vector: https://support.casio.com/global/en/calc/manual/fx-570CW_991CW_en/using_calculator_apps/vector_calculations.html
- Base-N: https://support.casio.com/global/en/calc/manual/fx-570CW_991CW_en/using_calculator_apps/base-n_calculations.html
- Ratio: https://support.casio.com/global/en/calc/manual/fx-570MYCW_en/using_calculator_apps/ratio.html (same documented formula and workflow; original fx-991CW guide PDF also confirms it)

## Reproduce tests

On a Linux/Unix-like machine with JDK 17–22:

```bash
bash scripts/test_engine.sh
bash scripts/test_ui_paths.sh
python scripts/check_keypad_geometry.py
python scripts/check_v22_manual_paths.py
```

On Windows with JDK 17 and Android SDK Platform 35, run `powershell.exe -ExecutionPolicy Bypass -File .\scripts\build_windows.ps1`. The script includes v3.9 tests before calling Gradle `assembleDebug`. Do not treat Java stub compilation as a built APK.
