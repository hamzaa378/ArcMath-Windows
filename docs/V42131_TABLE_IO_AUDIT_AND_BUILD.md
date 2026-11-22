# ArcMath Studio Android v4.21.31 — Table entry and input/output format correction

## Scope and baseline

Base: v4.21.30 source release. User reports v4.21.30 built on Windows; the current v4.21.31 APK has **not** been built or run on Android hardware in this environment. Changes are limited to Android source UI/controller handling, a new pure Java model, regression tests, release scripts and docs. Protected math engines and physical keymaps are byte-for-byte unchanged. Android SDK 36 and JDK 17 are needed for native verification.

## User-reported behavior and corrections

- **Table function input:** The original CW hardware menu deliberately has `TOOLS > Define f(x)/g(x) > Define f(x)` or `Define g(x)`. This one submenu is supported by the original manual and remains intact. Selecting a concrete function now has a regression asserting it opens an editable expression field **directly**, not another menu.
- **Touch shortcut:** On the Android screen, tapping the **f(x)** or **g(x)** column heading opens its exact expression editor without navigating through TOOLS. Headers that are absent in `f(x)`-only or `g(x)`-only tables cannot open hidden editors. The physical TOOLS menu and key mapping are unaffected.
- **Replace vs append:** The first typed symbol on a prefilled `Define f(x)` or `Define g(x)` editor replaces the previous formula. Moving the cursor before typing preserves editing-in-place. BACK cancels without saving.
- **CW Input/Output:** Earlier code conflated `LineI/LineO` with a MathO-like output toggle. There are now four distinct semantically checked choices: `MathI/MathO` (natural input, exact stacked output), `MathI/DecimalO` (natural input, decimal), `LineI/LineO` (linear input, exact linear fraction or decimal), `LineI/DecimalO` (linear input, decimal). The choice is persistent and restored across CW apps. `1 ÷ 2` respectively shows `1/2`, `0.5`, `1/2`, `0.5` in source-level UI tests.
- **ES Input/Output:** `MthIO > MathO`, `MthIO > LineO`, and `LineIO` have separately checked output styles. `MthIO > LineO` is an exact but one-line result, not forced decimal.
- **State separation:** CW, ES and ArcMath Advanced remember separate input/output choices. Changing Advanced choice does not overwrite CW's setting. Commercial profiles still have independent calculator engines.
- **TABLE retention:** Changing any CW input/output selection (including MathO-to-DecimalO with unchanged input family) discards Table rows and function definitions while retaining Table Range and Table Type. Re-selecting the current choice does not discard rows.

## Device acceptance checklist

1. On CW Calculate, use SETTINGS > Calc Settings > Input/Output, select each of four modes, enter `1 ÷ 2`, and compare both LCD layout and result with the original manual.
2. On CW Table, tap `f(x)` and `g(x)` headers; both should open exactly one expression editor. Input `x^2`, confirm, then set `Start=1`, `End=3`, `Step=1` to compare output rows `1,4,9`.
3. Also enter through physical `TOOLS > Define f(x)/g(x) > Define f(x)` and check no additional menu after final selection.
4. Test Table `f(x)`-only and `g(x)`-only views: only the visible header launches its editor. Test `BACK`, editing a prefilled expression, and `EXE` validation failure/retry.
5. Change CW Input/Output while Table data exists; check calculated rows and f/g definitions are cleared but Type and Range remain.
6. On ES, check MthIO MathO vs LineO and LineIO for `1 ÷ 2`, decimal/fraction display and editing behavior.
7. Switch CW -> ES -> Advanced -> CW and confirm each original option remains selected, then smoke-test DJ-120D and MJ-12D keys, display and review.
8. Rotate/resume the app and relaunch; confirm profile-specific preferences persist and no incorrect submenu opens on repeat taps.

## Source-level evidence and limits

Run `bash scripts/test_v42131_focus.sh --inherited` on a JDK 17 Linux environment or `powershell.exe -NoProfile -ExecutionPolicy Bypass -File .\scripts\build_windows.ps1 -IncludeInherited` in a fresh Windows PowerShell session with Android SDK Platform 36. Source-level replay uses lightweight Android API signature stubs, not a device. No claim is made that all original LCD glyphs and full physical hardware behavior are pixel-for-pixel identical. The original manuals remain the fidelity authority.

Reference: https://support.casio.com/global/en/calc/manual/fx-570CW_991CW_en/calculator_apps_and_menus/using_the_settings_menu.html and https://support.casio.com/global/en/calc/manual/fx-570CW_991CW_en/using_calculator_apps/creating_a_number_table.html
