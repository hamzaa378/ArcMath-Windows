# NovaCalc Android v4.19.4 — Ans continuation and new-calculation entry

## Behavior corrected

In v4.19.3, pressing a binary operator after EXE appended it to the original formula. v4.19.4 stores a completed scalar result in the existing full-precision `Ans` register, then starts a new expression from `Ans` on a binary/postfix operator. A digit/decimal/prefix-function input starts a fresh expression. The old expression remains in calculation history.

Examples:

| Keys pressed | New entry after operation | Expected answer |
|---|---|---|
| `2 + 3 =` then `× 4 =` | `Ans × 4` | 20 |
| `3 × 4 =` then `÷ 30 =` | `Ans ÷ 30` | 0.4 |
| `27 =` then `− 2 =` | `Ans − 2` | 25 |
| `4 + 5 =` then `7 =` | `7` (old formula cleared) | 7 |
| `8 =` then `x² =` | `Ans²` | 64 |
| `1 ÷ 3 =` then `× 3 =` | `Ans × 3` | approximately 1 |

- The LCD displays the token as **Ans** while the internal evaluator retains canonical lowercase `ans`. No floating-point value is converted to a formatted display string before reuse.
- `AC` clears the entered expression but does not clear the existing Ans register.
- Result errors do not update Ans or enable post-result continuation.
- The CW first-AC error-recovery workflow is retained; the first AC after an error exposes the formula for correction, and a later AC clears it.
- Replaying an earlier expression via cursor/history navigation remains editable.
- Base-N retains its separate base-integer continuation implementation. Matrix/vector answer registers remain separate from scalar Ans.
- Existing ES/CW layouts, key art, and menu maps were not changed; only the calculation-input flow and an Ans display label were modified.

## Regression coverage

`engine-tests/V4194AnsContinuationUiTest.java` contains **192 passing assertions** across ES, CW, Enhanced and MathI/LineI, covering chained addition/subtraction/multiplication/division, fresh entry after EXE, manual example, square/postfix use, full-precision Ans, error recovery, AC and physical LCD spelling. It is executed by both `scripts/test_ui_paths.sh` and `scripts/build_windows.ps1`.

Separate targeted regressions executed successfully against this source:
- v4.0 profile/mode logic (56 assertions)
- v4.18.3 profile isolation (37)
- v4.18.4 LCD/overlay paths (76)
- v4.19.1 Base-N conversion/addition paths (1,452)
- v4.19.1 rendering/ES legends and injected renderer-fault recovery (500)
- v4.19.2 Android touch dispatch contract (8)
- v4.19.3 display, statistics, CATALOG artwork (68)
- Enhanced graph UI routes (41)

The **entire long-running inherited test scripts were started but did not finish** within execution limits; their incomplete runs must not be reported as complete suite passes. The new focused suite and source compilation against Android API stubs passed. No native Android Gradle build or physical-device test was performed in this environment.

## Build on Windows

Extract the source ZIP to a new folder and run:

```powershell
powershell -ExecutionPolicy Bypass -File scripts/build_windows.ps1
```

Test the EXE/Ans examples above in both fx-991CW Calculate and fx-991ES COMP, first with MathI then LineI. Check that the preview reads `Ans × …`, rather than `2+3×…`. This is a source-only PREDEVICE candidate until a native APK build and real-device acceptance have passed.
