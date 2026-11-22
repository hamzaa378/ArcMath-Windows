# ArcMath Studio Android v4.21.34 — ClassWiz/ClassPad interoperability foundation

This release adds a **controlled ClassWiz URL capture and official-site handoff** in Advanced mode plus a **separate offline-first web companion** (`web/classpad-bridge`). It does not synthesize Casio's undocumented mathematical QR payloads or guarantee that ClassPad Math accepts ArcMath-authored formulas. The original fx-991CW QR menu and all protected physical engines/keymaps remain unchanged.

**To build on Windows:** extract this release and run `powershell.exe -NoProfile -ExecutionPolicy Bypass -File .\scripts\build_windows.ps1 -IncludeInherited` from its root after setting Android SDK Platform 36, JDK 17 and `PYTHONUTF8=1` as in prior releases.

**To run web companion locally:** `cd web/classpad-bridge; python -m http.server 8765` and browse to `http://localhost:8765`.

See `docs/V42134_CLASSPAD_INTEROP_MASTERPLAN.md` and `web/classpad-bridge/README.md` for tested vs unverified features, legal/licensing considerations, release criteria, website deployment, and capture templates.

---

# ArcMath Studio Android v4.21.32 — Grouping, Statistics UI and Branding Fixes

# ArcMath Studio Android v4.21.31 — Table input and format fix

Android-first offline calculator with protected fx-991ES and fx-991CW models, DJ-120D and MJ-12D commercial models, and the independent ArcMath Advanced workspace.

## Previous update: v4.21.31

- CW Table `f(x)`/`g(x)` column-heading tap directly opens its formula input editor. The original `TOOLS > Define f(x)/g(x) > Define f(x)` menu route is preserved.
- Entering a new function in a prefilled field replaces the old formula rather than silently appending to it; users can still edit existing text by moving the cursor first.
- Corrects CW output-format semantics: `LineI/LineO` now supports linear exact fractions, while DecimalO forces decimal. MathO alone draws natural stacked results.
- Fixes ES MthIO > LineO handling to retain linear fraction output and ensures CW, ES and Advanced format preferences are independent.
- CW Table input/output changes invalidate saved rows and f/g equations according to documented data-retention behavior without resetting range/type.
- Extended source/UI regression tests and source-integrity checks. Protected calculator engines and original keymaps remain byte-for-byte unchanged.

## Build and validation

For Windows, extract this ZIP under Downloads and open a fresh PowerShell window in the source folder. Run:

```powershell
$env:ANDROID_HOME = "$env:LOCALAPPDATA\Android\Sdk"
$env:ANDROID_SDK_ROOT = $env:ANDROID_HOME
$env:PYTHONUTF8 = "1"
powershell.exe -NoProfile -ExecutionPolicy Bypass -File .\scripts\build_windows.ps1 -IncludeInherited
```

JDK 17 and Android SDK Platform 36 required. On Linux with JDK 17, run `bash scripts/test_v42131_focus.sh --inherited` for source, stub and regression checks only.

**Status:** Source checks and Java compilation against Android API test stubs can be run here. Native v4.21.31 APK and physical-device acceptance still require Windows/Android build and manual checks. The user previously reported v4.21.30 native build completed.

See `docs/V42131_TABLE_IO_AUDIT_AND_BUILD.md` for acceptance scenarios and reference-manual links.


## v4.21.32 changes

- Fixed insertion of new opening and closing brackets around completed expressions in the natural MathIO editor; already-typed suffix remains part of the new grouping.
- Editing an expression clears stale LCD result output while leaving the full-precision Ans register unchanged.
- Statistics rows now allocate label and value space without collision, scale row spacing with LCD text preference, and indicate clipped long values. Tapping a row displays the full value.
- Migrated active settings touch action to ARCMATH_SETTINGS while keeping the NOVACALC_SETTINGS compatibility alias; bundled help and app name remain ArcMath.
- Adds tests and a new v4.21.32 hash inventory. Original engines and keymaps remain protected.

See `docs/V42132_BRACKETS_STATISTICS_BRANDING.md` for workflow and device testing.
