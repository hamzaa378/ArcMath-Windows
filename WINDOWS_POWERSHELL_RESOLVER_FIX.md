# NovaCalc v4.20 — Windows PowerShell JDK resolver correction (2026-11-07)

The previous `resolve_jdk.ps1` used `$home` for a function parameter and a
`foreach` variable. Windows PowerShell treats `$home` as `$HOME`, a protected
automatic variable, and fails with:

    Cannot overwrite variable home because it is read-only or constant.

This update renames both variables to `$candidatePath`. It also retains the
previous fix that resolves Java tools from a complete JDK rather than from
Oracle's incomplete javapath shims. No calculator engine, Android, or mode
code was modified.

## Install the script-only patch

Extract `NovaCalc_v4.20_Windows_Resolver_Home_Fix.zip` into your existing
NovaCalc source folder. Select **Replace the file** for
`scripts/resolve_jdk.ps1`. The fix ZIP has the correct `scripts/` layout.

You confirmed Temurin 17.0.21 at:

    C:\Program Files\Eclipse Adoptium\jdk-17.0.21.9-hotspot

In a PowerShell terminal at the project root, run:

    powershell -NoProfile -ExecutionPolicy Bypass -File .\scripts\package_windows.ps1 -JdkHome 'C:\Program Files\Eclipse Adoptium\jdk-17.0.21.9-hotspot'

Or omit `-JdkHome` to let the corrected resolver detect the JDK.

To produce a setup `.exe`, NSIS 3 with `makensis.exe` is also required.
The build first makes and self-tests the native Windows `NovaCalc.exe`, then
builds the NSIS installer. The two installation modes (current user and all
users) are in the existing NSIS installer source. Run the installer and
uninstaller on Windows for real verification before describing them as tested.

## Verification scope

The corrected PowerShell resolver has been statically inspected, and the Java
desktop project can be rebuilt and tested on Linux. Native Windows PowerShell,
`jpackage` and NSIS execution remain untested in this Linux environment.
