# NovaCalc v4.20 Windows JDK path fix

This is the complete v4.20 source release with **only the Windows build scripts updated**.
It does not change the calculator engine, Android project or user-facing calculator code.

## Why the original installer command failed

`C:\Program Files\Common Files\Oracle\Java\javapath\javac.exe`
is an Oracle command shim. It does not mean the JDK packaging tools are in PATH.
A full JDK has `bin\java.exe`, `bin\javac.exe`, `bin\jar.exe` and
`bin\jpackage.exe`.

## Build

Open PowerShell in the extracted NovaCalc_v4.20 directory and run:

```powershell
powershell -NoProfile -ExecutionPolicy Bypass -File .\scripts\package_windows.ps1
```

The scripts now search installed JDKs, including Oracle, Temurin, Microsoft, Corretto
and IntelliJ-installed JDKs. They invoke the compiler/packager using absolute
paths, not PATH shims.

If the search fails, find your JDK folder and pass it directly:

```powershell
Get-ChildItem 'C:\Program Files\Java' -Directory
powershell -NoProfile -ExecutionPolicy Bypass -File .\scripts\package_windows.ps1 -JdkHome 'C:\Program Files\Java\jdk-27'
```

Change `jdk-27` to the folder actually installed. JDK 17 or 21 is preferred;
JDK 27 can also compile with `--release 17` if it includes `jpackage`.

NSIS 3 must also be installed for producing the setup executable. If `makensis`
is not on PATH and cannot be located automatically, run with `-NsIsPath`.

## Expected output

`desktop\dist\NovaCalc_v4.20_Windows_Setup.exe`

## Verification boundary

Script syntax and original Java desktop regression tests were reviewed under
Linux; PowerShell execution and Windows installer building and installation
must still be tested on Windows. Do not describe the Windows Setup as verified
until it has actually been built and installed in both scopes.
