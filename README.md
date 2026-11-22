# ArcMath Studio Desktop v4.26.0 — Android 4.21.34 integration candidate

This **source candidate** builds for Windows/Linux with the original Java 17 AST engine. Its Android reference is `ArcMath Studio Android v4.21.34` (ClassWiz/ClassPad interoperability foundation, PREDEVICE). It does **not** certify exact Android UI/workflow equivalence. See `V4260_PARITY_AND_BUILD_REPORT.md` before release or deployment.

## Windows — start from a fresh PowerShell session

```powershell
$ErrorActionPreference = 'Stop'
Set-Location "$env:USERPROFILE\Downloads\ArcMathStudio_v4.26.0_Source"
$jdk = 'C:\Program Files\Eclipse Adoptium\jdk-17.0.21.9-hotspot'
powershell.exe -NoProfile -ExecutionPolicy Bypass -File .\scripts\build_desktop.ps1 -JdkHome $jdk -Test
if ($LASTEXITCODE -ne 0) { throw 'Build or regression tests failed' }
& "$jdk\bin\java.exe" -jar .\desktop\dist\ArcMathStudio-Desktop-v4.26.0.jar
```

Or extract the `ArcMathStudio_v4.26.0_Windows_Portable_Java17.zip` package and double-click `run-arcmath.bat` (Java 17+ required). To build an `.exe` installer with Current user / All users options, install NSIS 3 and run:

```powershell
Set-Location "$env:USERPROFILE\Downloads\ArcMathStudio_v4.26.0_Source"
powershell.exe -NoProfile -ExecutionPolicy Bypass -File .\scripts\package_windows.ps1 -JdkHome 'C:\Program Files\Eclipse Adoptium\jdk-17.0.21.9-hotspot'
```

That installer **has not been built/tested on a Windows host in this release session**. Run both installation/uninstallation scopes and all screen acceptance sequences before treating it as stable.

## Linux

Requires JDK 17+ to compile (`javac`, `jar`, `java`, `jpackage`). Run `bash scripts/build_desktop.sh` then `java -jar desktop/dist/ArcMathStudio-Desktop-v4.26.0.jar`. To create a bundled runtime: `bash scripts/package_linux.sh`. Debian-family `.deb`: `bash scripts/package_linux_deb.sh`. x86-64 Linux packages have been built and startup-tested in the release environment; distro-wide compatibility is not certified.

## Android source and development boundaries

- Original uploaded Android `app/`, `engine-tests/`, documentation and web companion are included without modifying the app sources. The original Android scripts are retained in `android-v42134-reference-scripts/` for reference; the root `scripts/` is the consolidated desktop/Android workspace script set.
- The original Java math AST remains authoritative. There is no second calculation parser.
- Android device/APK testing requires the Android SDK 36, Gradle and a device/emulator. No native Android APK was built in the release environment.
- ArcMath Advanced remains an independent profile. The ES/CW physical calculator profiles do not receive Advanced-only items.
- CasioClassWizLink recognizes trusted Casio URL envelopes only. It is **not** an official Casio QR mathematical encoder/decoder or proof of ClassPad acceptance.

## Parity acceptance

Do not mark 100% Android parity until an actual full mode-by-mode behavioral replay, visual review, state-retention checks and native Windows/Linux package acceptance have all passed. v4.26.0 focuses on current Android code integration, restored I/O semantics, and one direct CW Table heading behavior; it leaves substantial Advanced desktop UI and remaining LCD/controller gaps open.
