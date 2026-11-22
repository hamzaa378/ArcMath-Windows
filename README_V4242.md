# NovaCalc Desktop v4.24.2 — Android mode-selector fidelity

Reference: uploaded **NovaCalc Android v4.21.1 PREDEVICE** source, specifically `app/src/main/java/com/novacalc/app/ui/CalculatorSkin.java`.

## Fixed in this desktop release

- **Five-profile selector:** replaced the desktop two-column grid with the Android portrait screen's **five vertically stacked cards**. Title, subtitles, order, and card colors follow `CalculatorSkin.drawChooser`: `fx-991ES • CLASSIC`, `fx-991CW • CLASSWIZ`, `NOVACALC • ENHANCED`, `CASIO • DJ-120D`, `CASIO • MJ-12D`. The chooser remains inside the main application window, not a separate dialog.
- **CW / Enhanced HOME:** preserved the Android 13-app order, 3 columns × 2 visible rows, three pages, arrow navigation and EXE selection, and replaced desktop placeholder symbols with Java2D adaptations of all **13 Android vector app pictograms** from `drawHomeIcon`. Mouse hitboxes match the rendered tile positions, including page three.
- **ES MODE:** replaced the generic scrolling list with the Android 4-row × 2-column numbered MODE display (`1:COMP` through `8:VECTOR`). Selection remains numeric 1–8, not cursor + EXE.
- **Independent commercial modes:** DJ-120D and MJ-12D remain independent top-level profiles, not tools inside Enhanced.

## What was not changed

- No replacement parser or new mathematical engine. Original Java AST engine, calculations, all scientific modes, existing Enhanced features, Windows/Linux build scripts and Android API 26 source are preserved.
- No Android Java or Android resource file was edited. The uploaded Android app's **96 files** were byte-for-byte unchanged in the packaged source before the release build.
- Physical calculator labels and third-party trademarks are represented for identifying profile compatibility; icons are drawn as original vectors adapted from the supplied Android source, not copied screenshots or bitmap sprites.

## Build from source

Windows (JDK 17+, NSIS 3 required only for the installer):

```powershell
powershell -NoProfile -ExecutionPolicy Bypass -File .\scripts\build_desktop.ps1 -Test -Run
powershell -NoProfile -ExecutionPolicy Bypass -File .\scripts\package_windows.ps1 -JdkHome "C:\Program Files\Eclipse Adoptium\jdk-17.0.21.9-hotspot"
```

Linux:

```bash
bash scripts/test_desktop.sh
bash scripts/package_linux.sh
```

## Verification and limitations

- JDK 17-compatible Java desktop source compiled and self-tested on Linux with JDK 21 `--release 17`.
- Full inherited desktop regression suite passed; new selector GUI test passed **32 assertions**, including all five card identities, CW HOME mouse selection, CW wrap, ES MODE numeric selection, and the two commercial profiles.
- Linux native app-image launcher and GUI startup passed; Debian package extracted and its native launcher passed self-test.
- **Windows native executable, current-user/all-users NSIS installation, and native Windows display scaling are not verified here**. Run the supplied scripts and acceptance checks on Windows.
- Pixel-level equivalence to an actual APK running on a phone has **not** been certified; rendering retains Java2D text/font/OS differences and other mode-specific Android parity gaps may remain.
