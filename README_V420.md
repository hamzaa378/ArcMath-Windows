# NovaCalc v4.20 · Windows/Desktop workspaces and installer source

Run the prebuilt JAR using Java 17+:

    java -jar desktop/dist/NovaCalc-Desktop-v4.20.jar

Build and test on Windows:

    powershell -NoProfile -ExecutionPolicy Bypass -File .\scripts\build_desktop.ps1 -Test -Run

Build bundled Windows app-image and NSIS installer with install choice:

    powershell -NoProfile -ExecutionPolicy Bypass -File .\scripts\package_windows.ps1

Requires JDK 17+ and NSIS 3 on **Windows**. The resulting `NovaCalc_v4.20_Windows_Setup.exe` prompts for Current user vs All users. All users requires elevation. See `desktop/docs/V420_RELEASE_AND_VERIFICATION.md` for Windows install validation and precise parity limitations.

Linux:

    bash scripts/test_desktop.sh
    bash scripts/package_linux.sh

The original v4.18 Android source and the single AST math engine are preserved.
