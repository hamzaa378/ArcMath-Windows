# NovaCalc v4.21.3 — three-profile mode parity correction

**Base:** Original uploaded Android v4.18.3 source, unchanged (205 file hashes preserved). Desktop builds use the original Java mathematical AST engine. The source includes ES/CW physical-style UI, 8 ES modes, 13 CW apps and the Enhanced profile.

This is a corrective **v4.21.3**, not v4.22 parity certification. It addresses the mode differences found after v4.21.2, especially generic Table/Equation paths, register retention, Enhanced Table caps, Math Box result screens and exact CW coefficient output.

## Windows (JDK 17+ full JDK)

From the project root in PowerShell:

```powershell
powershell -NoProfile -ExecutionPolicy Bypass -File .\scripts\build_desktop.ps1 -JdkHome "C:\Program Files\Eclipse Adoptium\jdk-17.0.21.9-hotspot" -Test -Run
```

To build the Windows application image and the NSIS setup (NSIS 3 required):

```powershell
powershell -NoProfile -ExecutionPolicy Bypass -File .\scripts\package_windows.ps1 -JdkHome "C:\Program Files\Eclipse Adoptium\jdk-17.0.21.9-hotspot"
```

The NSIS script offers **Current user** and **All users** with administrator elevation for the second scope. The expected output is `desktop\dist\NovaCalc_v4.21.3_Windows_Setup.exe`. This installer has **not** been built or installed on a Windows host in this session; compile and test both scopes before trusting it.

## Linux

```bash
bash scripts/test_desktop.sh
java -jar desktop/dist/NovaCalc-Desktop-v4.21.3.jar
bash scripts/package_linux.sh
bash scripts/package_linux_deb.sh
```

Portable Linux x86-64 bundles a Java runtime. The .deb is for Debian-family systems only; Fedora/Arch should use the portable app or build from source. These options depend on distribution system libraries and should be tested on each target distro.

## Mode controls

Use ES MODE or CW/Enhanced HOME. Within modes use physical keys / on-screen pad, EXE or = as appropriate, TOOLS/CATALOG/VARIABLE and BACK. The mode's table, coefficient grid, list and result all appear in the main calculator LCD. F5 is an **optional** batch editor and is not used for the device-style workflow. Ctrl+1/2/3 changes profile, Ctrl+L shows complete results. Enhanced tools expose optional Table capacities 100/250/500 without changing CW and ES limits.

Read `PARITY_AUDIT_V4213.md` for precise per-mode coverage and unfinished behaviors. Keep v4.21.2 as the last previously released baseline until your own Windows and target-Linux tests pass.
