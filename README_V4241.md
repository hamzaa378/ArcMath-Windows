# NovaCalc v4.24.1 — APK-style Desktop UI update

Reference: the supplied Android v4.21.1 PREDEVICE source. No Android Java sources, engine implementation or Android assets were edited.

## Implemented

- An Android-inspired, five-profile calculator chooser over the main application window, replacing the separate modal JDialog. It supports ES, CW, Enhanced, DJ-120D, and MJ-12D without mixing their model state.
- Softly shaded calculator housing and bevel, LCD bezel, LCD gradient, and keycap highlights in the original Android-derived 420×875 drawing coordinate system. The original key actions and mouse hitboxes remain unchanged.
- CW HOME grid redrawn as selectable rounded 3×2 app cards; cursor and EXE selections use the existing Android-derived mode navigation.
- Optional Android-style immersive desktop view (F11 or Display menu): hides the ordinary desktop menu and footer, while still allowing F11 to restore them. It does not remove any calculator functionality.
- All regular mode entry remains on the calculator LCD; no secondary desktop input editor was introduced.

## Verified in the build environment

- JDK 21 compiling with Java 17 language/API target; desktop JAR self-test passed.
- Existing desktop regression suite passed before the final F11 enhancement, with 12 additional APK-style GUI assertions passing afterward.
- Native Linux application image startup and Debian extracted-launcher self-tests passed in the preceding UI build. An additional full native rebuild after the F11 change may be required for its inclusion in Linux packages.
- Windows NSIS scripts and version numbers updated, but a native Windows .exe installer, its two installation scopes, and Windows rendering are not verified in this environment.

## Build from source

Windows: `powershell -NoProfile -ExecutionPolicy Bypass -File .\scripts\build_desktop.ps1 -Test -Run`

Windows native installer: `powershell -NoProfile -ExecutionPolicy Bypass -File .\scripts\package_windows.ps1 -JdkHome "C:\Program Files\Eclipse Adoptium\jdk-17.0.21.9-hotspot"` (NSIS 3 required).

Linux: `bash scripts/test_desktop.sh` or `bash scripts/package_linux.sh`; optional `bash scripts/package_linux_deb.sh`.

## Limitations

This is an artwork/desktop-shell improvement, **not** pixel-perfect reproduction of Android. All modes and numerical operations still require device-level visual parity acceptance. Native Windows and cross-distribution packaging need execution on their respective hosts. Do not represent the release as Android feature parity certified.
