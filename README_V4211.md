# NovaCalc v4.21.1 — in-window mode navigation hotfix

**Release scope:** Desktop navigation correction to v4.21. The source is based on the Android v4.18.3 AST engine; no Android engine or UI implementation files were changed. This is a maintenance build, not the v4.22 parity release.

## Fixed in v4.21.1

The v4.21 desktop `ModeWorkspace` constructed a modal `JDialog` and waited for F5/Tools before accepting structured mode input. As a result, Table/Statistics/Matrix/Distribution/other mode operations appeared in separate pop-up windows instead of the main calculator.

v4.21.1 replaces the modal editor with a `JPanel` embedded in the **same `JFrame` as the physical-style calculator**. The face stays visible on the left, and an in-window editor opens to the right when a supported structured mode is selected from the physical HOME/MODE menu. The LCD shows the active operation and a preview of its result; the complete calculation output remains accessible in the inline editor. No new top-level window is created by a mode-selection action.

- **fx-991ES:** MODE selects all 8 physical modes. COMP and CMPLX continue directly in the calculator LCD; STAT, BASE-N, EQN, MATRIX, TABLE, and VECTOR open their respective in-window editors.
- **fx-991CW / NovaCalc Enhanced:** HOME selects all 13 apps. Calculate and Complex use scalar expression entry; the other eleven apps open inline editors.
- **Interaction:** Up/down/OK/EXE selects the mode. Calculator number/scientific keys insert into the currently selected editor field. EXE/equals runs the selected operation. DEL erases from the focused input; AC clears its contents. BACK closes the editor without losing that editor's entries, and F5 reopens it. HOME/MODE can switch modes directly. Clicking a text field allows unrestricted PC keyboard entry, and Ctrl+Enter evaluates. Esc from a focused editor closes it.
- **No second engine:** All computations still use `DesktopModeService` and the original `com.novacalc.app.math` Java AST engine. The existing 27 shared-controller, 59 mode-engine and 29 v4.21 profile/parity assertions continue to pass.
- **Regression:** New GUI regression tests select all 8 ES modes and all 13 CW apps, confirm the editor is a descendant of the original window, assert no additional owned windows are opened for mode selection, run Table/Statistics/Matrix/Distribution calculations, and exercise physical input/deletion/clearing. Both Linux test scripts and Windows `build_desktop.ps1 -Test` now include the GUI tests (Windows execution remains pending).

## Windows — build and run

Requires a complete **JDK 17 or newer** (your Temurin JDK 17 is suitable). Extract the source ZIP, open PowerShell in the extracted project root, then:

```powershell
powershell -NoProfile -ExecutionPolicy Bypass -File .\scripts\build_desktop.ps1 -Test -Run
```

For the Windows native executable and NSIS installer, use:

```powershell
powershell -NoProfile -ExecutionPolicy Bypass -File .\scripts\package_windows.ps1 -JdkHome "C:\Program Files\Eclipse Adoptium\jdk-17.0.21.9-hotspot"
```

The expected installer filename is `desktop\dist\NovaCalc_v4.21.1_Windows_Setup.exe`. NSIS 3 must be installed (`makensis.exe`); the setup project retains the choice **Current user** or **All users** (administrator elevation for the latter). Windows binary compilation, installation and uninstallation are **not verified in this Linux environment**.

The runnable JAR can be used immediately with:

```powershell
java -jar .\desktop\dist\NovaCalc-Desktop-v4.21.1.jar
```

## Linux

A JDK/JRE 17+ with Java Desktop support can run the same JAR:

```bash
java -jar desktop/dist/NovaCalc-Desktop-v4.21.1.jar
```

A portable Linux x86-64 application image with a bundled runtime can be installed without a system JDK:

```bash
tar -xJf NovaCalc_v4.21.1_Linux_Portable.tar.xz
./NovaCalc/bin/NovaCalc
```

For Debian-family x86-64 distributions, the `novacalc_4.21.1_amd64.deb` package is also provided. Native launch was tested under Linux Xvfb; installation on actual target distros (Ubuntu, Mint, Fedora, Arch, etc.) remains for manual testing. Other architectures may build from source if a compatible JDK is present.

## Other constraints and verification

- Android v4.18.3 source (205 files) is byte-identical to the supplied baseline. API 26 compatibility and all 3 profiles (ES, CW, Enhanced) were preserved.
- Default production desktop interface: Swing/Java2D. The optional JavaFX wrapper was updated to host the same shared surface, but JavaFX SDK was not available for its compilation or execution here.
- The editor is in the same *application window*, docked alongside the calculator face rather than packed into the physical LCD. This improves structured-data entry without reducing the LCD's readable area. Pixel-perfect hardware workflow parity and remaining CATALOG/TOOLS/FORMAT submenus are still for v4.22.
- Full-result inspector and profile chooser are separate optional dialogs; **mode navigation and mode calculations no longer use pop-up dialogs**.

## Test commands

```bash
bash scripts/test_desktop.sh
python3 scripts/check_v4183_source_integrity.py
bash scripts/package_linux.sh
bash scripts/package_linux_deb.sh
```

To test Windows install and uninstall scope on Windows (after building the NSIS installer):

```powershell
powershell -NoProfile -ExecutionPolicy Bypass -File .\scripts\test_windows_installer.ps1 -Scope CurrentUser
# Run the following from an elevated PowerShell:
powershell -NoProfile -ExecutionPolicy Bypass -File .\scripts\test_windows_installer.ps1 -Scope AllUsers
```
