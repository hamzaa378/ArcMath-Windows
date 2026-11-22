# NovaCalc v4.21 — Desktop physical-face UI source release

This release integrates the full **Android v4.18.3** AST engine/profile source with the previous v4.20 desktop workspaces. The Windows/Linux production desktop uses plain Java 17+ Swing/Java2D and reuses the same engine. The `desktop/javafx` subproject is an **optional, not-yet-verified JavaFX wrapper**, not a requirement for running NovaCalc.

## Downloads inside the source release

- `desktop/dist/NovaCalc-Desktop-v4.21.jar`: portable runnable JAR; Java 17+ required.
- `scripts/build_desktop.ps1`, `scripts/package_windows.ps1`: Windows full-JDK build and native NSIS multi-user installer recipe.
- `scripts/build_desktop.sh`, `scripts/test_desktop.sh`, `scripts/package_linux.sh`: Linux compilation, GUI regression and native portable packaging.
- `desktop/docs/V421_IMPLEMENTATION_SPEC.md`: **detailed ES/CW positions, key order, legends, LCD, menus, mode mapping, test matrix and known gaps**.
- `desktop/tests/V421DesktopParityTest.java`: v4.18.3 profile and cross-profile AST regression.

## Windows (PowerShell)

Install a **complete JDK 17 or newer**, and for the installer NSIS 3. Then in the source root:

```powershell
powershell -NoProfile -ExecutionPolicy Bypass -File .\scripts\build_desktop.ps1 -Test -Run
powershell -NoProfile -ExecutionPolicy Bypass -File .\scripts\package_windows.ps1 -JdkHome "C:\Program Files\Eclipse Adoptium\jdk-17.0.21.9-hotspot"
```

`-JdkHome` must point to your actual JDK installation. If necessary add `-NsIsPath "C:\Program Files (x86)\NSIS\makensis.exe"`. Installer is generated as `desktop\dist\NovaCalc_v4.21_Windows_Setup.exe` only **after successful native compilation**. Choose **current user** or **all users** during setup; all-users requires admin approval. Test both scopes with `scripts\test_windows_installer.ps1` on Windows. The Windows native build has NOT been performed by this release authoring environment.

## Linux

```bash
bash scripts/test_desktop.sh
bash scripts/package_linux.sh
tar -xJf desktop/dist/NovaCalc_v4.21_Linux_Portable.tar.xz
./NovaCalc/bin/NovaCalc
```

Debian/Ubuntu/Linux Mint can also use the separately built `desktop/dist/novacalc_4.21.0_amd64.deb`. To regenerate it from the Linux app image, run `bash scripts/package_linux_deb.sh`, or `PACKAGE_DEB=1 bash scripts/package_linux.sh`. The `.deb` was generated and extracted with `dpkg-deb`, but an installed system test was not performed.

Or run the JAR on Java 17+ (`java -jar desktop/dist/NovaCalc-Desktop-v4.21.jar`). The native tarball is x86-64/Linux and carries a runtime; **glibc/library compatibility differs across distros**, so the JAR is safer across Ubuntu, Debian, Fedora, Mint, openSUSE and Arch when Java is available. Desktop UI under Wayland may use XWayland. Building on each target distro or older glibc baseline is necessary for certification.

On normal GUI startup, choose ES, CW or NovaCalc Enhanced from the three-card profile dialog. You can switch profiles any time through the Profile menu or Ctrl+1/2/3.

## Key shortcuts

- F1 = HOME/MODE, F2 = SHIFT, F3 = ALPHA, F4 = SETTINGS, F5 = active mode workspace.
- Enter = EXE or equals, Backspace = DEL, Escape = AC/BACK, arrow keys = cursor/menu/page navigation.
- Ctrl+1 = fx-991ES, Ctrl+2 = fx-991CW, Ctrl+3 = NovaCalc Enhanced.
- Ctrl+L = complete result inspector (doesn't drop any digits); Ctrl+E = Enhanced tools.

## Verified here

JDK 21 compile, desktop tests, full inherited engine and Android-stub UI tests, Linux Java2D rendered/mouse smoke tests, Linux native launcher with GUI smoke. Android APK and Windows native installer were **not** built/tested here. The v4.21 visual overhaul is not a claim of 100% hardware/Android menu or MathIO editor parity; those remaining items are explicitly listed in the implementation spec for v4.22.
