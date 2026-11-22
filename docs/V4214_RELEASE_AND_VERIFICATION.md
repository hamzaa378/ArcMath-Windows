# NovaCalc Android v4.21.4 — release and verification

## Baseline and scope

Based on `NovaCalc_Android_v4_21_3_Enhanced_Scatter_FourMode_Audit_Source_PREDEVICE.zip`. This is a **source candidate, not an APK or a physical-device-certified release**. Only the Enhanced graph workspace, Enhanced graph UI, and JVM Android test stubs were changed in production/test code. The original fx-991ES, fx-991CW, DJ-120D, and MJ-12D physical engine/key-layout classes remain byte-for-byte unchanged; see `V4214_SOURCE_CHANGE_AUDIT.md`.

### 1. Inequality shading

- Two independent shaded regions maximum: `y > f(x)`, `y >= f(x)`, `y < f(x)`, `y <= f(x)`.
- Uses the original `Expression.eval` and `MathIODocument.parse` AST. No second expression parser or changes to calculator variables.
- Boundary is solid for inclusive relations and dashed for strict relations. A continuous, real boundary is required; midpoint checks prevent filling across sampled poles or undefined intervals.
- A shaded inequality does not consume one of the four curve slots. Two simultaneous inequalities are independent overlays, **not** a general Boolean intersection/union solver.
- The shade rendering uses translucent strip approximation between graph samples. Very narrow regions, tangencies and steep boundaries may require zooming; this is not a mathematically exact filled-region renderer.

### 2. Piecewise plotting

- Two- or three-branch piecewise functions with finite, strictly increasing cut points; up to two piecewise functions, sharing the original four-curve cap with ordinary/polar/parametric curves.
- Production form defaults to right-closed cuts (`x < a` and `x >= a`; for three branches `x < a`, `a <= x < b`, `x >= b`). The core can represent left-closed cuts but this release's form does not expose that choice.
- Each branch is sampled independently and adjacent branches are never joined across a cut. Open/filled endpoint circles show inclusion. Undefined endpoints have no marker.
- Existing root, derivative and integral tools remain for ordinary `f(x)` curves only; piecewise-specific numerical analysis is not included yet.

### 3. XY dataset management

- One active XY dataset, 2–64 points. View/edit/delete individual rows, sort by x while keeping y paired, replace or append pairs.
- Enter pairs as `0,1;1,3;2,5` in the native graph form, or paste clipboard CSV with optional `x,y` header and one `x,y` pair per line.
- Copy to Android clipboard as standard `x,y` CSV with header. Clipboard import replaces the dataset; append is available through the form.
- Edits, deletes, sorts and imports validate a complete candidate before replacing the live dataset. With regression enabled, degenerate fits are rejected without losing previous data. To import a vertical dataset, turn regression off first.
- CSV import maximum 4096 characters. Does not implement quoted cells, tab-separated values, locale comma decimals, multi-dataset collections, or file-provider integration.

### 4. Persistence and compatibility

- Save format `NCG3` adds piecewise definitions and inequalities after the existing `NCG2` scatter payload.
- Existing `NCG1` and `NCG2` payloads are restored. If a graph uses no new features it still saves in `NCG2`, preserving v4.21.3 test expectations.
- Save and restore remain bounded and transactional. The three existing Enhanced workspace slots are unchanged. Neither graph evaluation nor save/load writes to Ans, memory or physical calculator modes.

## Verification results (this container)

| Check | Status | Evidence |
| --- | --- | --- |
| New v4.21.4 mathematical graph tests | **PASS** | 74 assertions, `scripts/test_v4214_focus.sh` |
| New production Enhanced menu/form/clipboard/render path | **PASS** | 25 assertions, Android API stubs |
| v4.21.3 scatter math regression | **PASS** | 44 assertions |
| v4.21.3 scatter production UI regression | **PASS** | 18 assertions |
| Four physical mode source/keypath audit | **PASS** | 114 assertions; not real hardware acceptance |
| Android Java source compile | **PASS** | Android signature stubs, not Gradle/SDK |
| Inherited engine suite | **PASS in segments** | Full runner reached v4.20.3 before command timeout; remaining eight suites each passed independently |
| Inherited UI suite | **PASS in segments** | Full runner reached v4.19.3 before command timeout; remaining 19 suites each passed independently |
| Enhanced crash-safety regression | **PASS** | `scripts/test_enhanced_crash_safety.sh`; log includes expected injected-fault stack traces |
| Native Android Gradle APK | **NOT RUN** | Android SDK/Gradle unavailable in this container |
| Device / physical Casio acceptance | **NOT RUN** | Requires Android phones and original model comparison |

All command logs are in `docs/v4214_logs/`. A timeout in the monolithic scripts is **not** reported as a completed uninterrupted run. The segmented remainder is recorded separately.

## Reproduce on Windows

1. Extract the ZIP to a new folder (do not overwrite v4.21.3).
2. Install JDK 17 and Android Studio SDK with Android API 35. Set the Android SDK path through `ANDROID_HOME`, `local.properties`, or Android Studio's default path.
3. Open PowerShell in the extracted project root and run:

   ```powershell
   powershell -NoProfile -ExecutionPolicy Bypass -File .\scripts\build_windows.ps1
   ```

4. After `assembleDebug` succeeds, find `app\build\outputs\apk\debug\app-debug.apk`. Install on test phones and follow `docs/V4214_DEVICE_ACCEPTANCE.md`.
5. Keep v4.21.3 available for rollback. Do not claim physical parity until device evidence is collected.

## Remaining work

- Verify graph fills, dashed boundaries and cut markers visually on portrait/landscape and different DPIs.
- Test clipboard CSV on Android 8/13/15 (permissions, paste from spreadsheet, background/foreground behavior).
- Add piecewise endpoint ownership selection in the UI and precise numerical piecewise analysis if requested.
- Consider named/multiple datasets and direct file import/export in a later version.
- Repeat complete native Gradle build, real-device smoke and four physical calculator manual checks before declaring a final release.
