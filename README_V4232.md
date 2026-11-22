# NovaCalc v4.23.2 — Android/Desktop Parity Correction

**Release status:** Working Java desktop release and Windows build-source candidate, **NOT certified full Android parity**. Android v4.18.3 source and engine stay unchanged. Previous v4.23.1 remains a recoverable baseline.

## Fixed in this release

- Enhanced > CALC Extras > Offline graph now uses the original Android form: **f(x) expression, Minimum x, Maximum x**, starting with Android's saved f(x) function and -5/+5 bounds. Edit values with AC/DEL/arrows, EXE advances and samples using the original GraphMath and Expression AST. Validation remains in the LCD; BACK closes it. Physical SHIFT+0 inserts x, matching Android CW.
- Enhanced Table screen now actually uses its stored 4/6/8/10 data-row density in the **mode controller and LCD drawing**, not just a visual setting. Original CW/ES limits and Enhanced-only extensions are isolated.
- Windows version references updated, preserving the NSIS Current-user / All-users installer project and test scripts.
- Regression tests include a direct MainActivity-versus-desktop graph form and sampled-X comparison, headless input/limits, and GUI click/key flows.

## Build and run on Windows

Prerequisites: Windows, complete JDK 17 or newer. Use Temurin 17 as previously tested for this project. From the extracted ZIP root:

```powershell
powershell -NoProfile -ExecutionPolicy Bypass -File .\scripts\build_desktop.ps1 -JdkHome "C:\Program Files\Eclipse Adoptium\jdk-17.0.21.9-hotspot" -Test -Run
```

To create the bundled-runtime Windows app image and NSIS installer (requires NSIS 3):

```powershell
powershell -NoProfile -ExecutionPolicy Bypass -File .\scripts\package_windows.ps1 -JdkHome "C:\Program Files\Eclipse Adoptium\jdk-17.0.21.9-hotspot"
```

Expected: `desktop\dist\NovaCalc_v4.23.2_Windows_Setup.exe` **only after** successful native Windows compilation. All-users setup requires administrative approval. Native Windows `.exe` build, both installation scopes, and uninstall remain **untested** here; do not claim otherwise.

## Linux

```bash
bash scripts/test_desktop.sh
bash scripts/package_linux.sh
bash scripts/package_linux_deb.sh
```

Portable Linux x86-64 app image and Debian AMD64 package were built and their launchers self-tested on the Linux build environment. Installation on other distributions remains unverified.

## Evidence

- `bash scripts/test_desktop.sh`: all legacy/new desktop suites passed, including Linux Xvfb UI tests.
- `bash scripts/test_engine.sh`: inherited Android mathematical suite passed.
- `bash scripts/test_ui_paths.sh`: entire inherited Android UI-path suite passed under JVM Android stubs. **Not an actual Android APK/emulator run.**
- `python3 scripts/check_v4183_source_integrity.py`: 205 Android v4.18.3 files byte-identical.
- New 22 Enhanced controller assertions, 7 actual-Android differential assertions, 7 GUI assertions.

## Unresolved parity gates

- Desktop still adapts Android's MainActivity navigation rather than sharing the entire production state machine. Exhaustive every-key, every-submenu, error-recovery, and field-navigation parity for all 8 ES and 13 CW/Enhanced modes remains unproven.
- Detailed LCD typography, icons, DPI/scaling, native keyboard layouts and accessibility require side-by-side verification on Windows and real Android devices.
- Advanced Spreadsheet/Matrix/Vector persistence and state transitions need broader end-to-end validation.
- Native Windows jpackage .exe and NSIS installer have not been built/tested in this Linux environment. Use the included PowerShell scripts on Windows, followed by `scripts/test_windows_installer.ps1` for both installation scopes. Test the scope options in separate, controlled runs.

Therefore v4.23.2 is a verified corrective source release, not a declaration of 100% Android equivalence.
