# ArcMath Studio v4.26.0 — verified scope and remaining Android parity gaps

**Android reference:** supplied ArcMath Studio 4.21.34 PREDEVICE source, not an APK/device test. **Desktop baseline:** verified earlier 4.25.1 Java source. **New integration:** Android 4.21.34 app, 123 math Java files, Android tests/docs, ClassPad web companion. All Android application source and resource files were copied byte-for-byte; no physical engine or keymap modifications.

## Newly corrected and tested

1. Exact per-profile Input/Output choices now delegate to Android's `PhysicalInputOutput`: CW MathI/MathO, MathI/DecimalO, LineI/LineO, LineI/DecimalO; ES MthIO/MathO, MthIO/LineO, LineIO; Advanced retains its own choice. These preserve exact linear fractions separately from stacked MathO and decimal-only results, and use Android's `MathIOEvaluator`/`SymbolicMath` for scalar output.
2. CW Table clears its stored rows and f/g definitions when changing Input/Output modes, including MathO ↔ DecimalO, without resetting its Table Type or range. Same-setting selection retains the table. Independent profile preferences and CW QR version 3/11 and automatic-off 10/60-minute choices persist between launches.
3. Android-style direct mouse/touch selection of `f(x)` or `g(x)` from the CW Table heading opens the existing LCD formula editor. Values entered with the calculator keys are stored in the existing `NumberTable` workflow; ES Table retains its own input/range sequence.
4. CW System Settings now offers QR Code (Version 3/Version 11) and the two Auto Power Off choices instead of missing actions. No undocumented Casio payload encoding was added.
5. All new Android math classes (`PhysicalInputOutput`, `CasioClassWizLink`, `AdvancedQrTransfer`, new higher mathematics and uncertainty classes) are compiled unchanged into the shared desktop Java engine. The optional standalone web companion files are included in the complete source archive.

## Executed verification

- Android v4.21.34 source reference `test_v42134_focus.sh` PASS (includes URL envelope tests, protected keymap checks, Java source compilation against stubs, and 7 Node.js web companion cases). This is **not** an APK/device test.
- Compiled merged Android app Java sources against Android API stubs PASS.
- Desktop `javac --release 17`, runnable JAR `--self-test` PASS.
- Targeted v4.26 controller tests 64 assertions PASS; direct Java2D Table heading mouse hitboxes 4 checks PASS.
- Re-executed 11 inherited desktop controller/mode test classes: all PASS (27 model + 59 mode + 37 profile + 48 LCD + 342 mode-flow + 120 Solver/Spreadsheet + 18 persistence + 284 mode parity + 38 old source + 36 tables + 64 new). Separate GUI hitbox test PASS.
- The longer legacy desktop aggregate script printed PASS through its final listed group, but **exceeded the tool execution limit** and does not count as a clean complete run.
- Linux x86-64 `jpackage` app image and GUI startup PASS, and Debian `.deb` extraction / launcher self-test PASS. Actual Debian installation not tested.

## IMPORTANT: remaining differences — no 100% parity claim

| Product area | Remaining gap / acceptance requirement |
|---|---|
| CW HOME / ES MODE / calculators | Full APK/device-level visual, touch and D-pad comparison, fonts, alignment and exact key legends |
| Calculate, Complex, Base-N | Every modifier/physical key and editing/recovery path, exact natural notation and result display, boundary rounding |
| Statistics | Per-cell touch/table details and full result scroll/selection, ES SHIFT+1 menus and all CW regression actions |
| Table / Spreadsheet | Remaining selection, undo, full-cell edit, formula/selection/clipboard behaviors and Table input/output edge cases |
| Equation / Solver, Matrix / Vector | Detailed prompts, cursor and return paths, register persistence, exact coefficient/editor artwork |
| Distribution / Inequality / Ratio / Math Box | Parameter retention, invalid-input recovery, all physical return paths and LCD glyphs |
| ArcMath Advanced | Desktop currently implements selected mathematical workbench/graph tools, but its **Gallery, Symbolic, Analyze, 3D Surface, Data, Notebook, Examples and Files** dashboards are not fully ported; the Java math source alone does not make those UI workflows usable |
| ClassWiz / ClassPad interop | Android's Advanced QR capture and static ClassPad web companion are present in source, but complete desktop equivalent interaction and real live Casio acceptance remain unverified; no proprietary QR encoder exists |
| Windows | Native jpackage `.exe`, NSIS installer, both Current user / All users install & uninstall, Windows actual GUI and clean-profile acceptance **NOT VERIFIED** |
| Linux | Some Linux startup checks passed, but GNOME/KDE/Cinnamon/X11/Wayland packaging, fonts, keyboard layouts and scaling need target-device testing |

## Release gate

The last previously distributed v4.25.1 source remains a protected rollback baseline. Do not replace it on a live Windows installation until the new Windows package and actual functional acceptance pass. `v4.26.0` is an improved parity candidate, **not** a fully equivalent production release. To reach exact use-equivalence, prioritize extracting Android's production mode controller into a shared Java module and running differential state/screenshot/key-sequence tests across all five profiles, not adding desktop-only shortcuts or a new parser.
