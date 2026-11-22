# ArcMath Studio Desktop v4.25.0 — Windows port from Android v4.21.27

## Release scope

This is an **Android v4.21.27 engine integration and Windows-ready Java desktop source candidate**, building on desktop v4.24.4. It is not a claim of complete UI parity, verified Windows executable, or a verified native Windows installer. The original uploaded Android source is preserved verbatim at `reference/ArcMath_Studio_Android_v4_21_27_Source_Original.zip`.

- Native package ID remains `app.arcmath.studio` for Android. Historical Java package `com.novacalc.app` and stable profile IDs remain compatible with old states.
- Minimum Android API 26 is retained, targeting/compiling API 36 in the supplied upstream Android project. Windows uses Java 17+.
- Every new `app/src/main/java/com/novacalc/app/math` Java class from Android v4.21.27 is compiled into the desktop JAR, without a second AST parser.
- Five profiles: **fx-991ES** (original non-PLUS), **fx-991CW** (original), **ArcMath Advanced**, **DJ-120D**, **MJ-12D**. Separate commercial state and menu scopes are maintained.

## Ported interaction changes

1. Model identities, in-window five-card chooser and independent-app disclaimer updated to ArcMath Studio.
2. fx-991ES SHIFT+MODE first page, DOWN from Norm to original six-choice second page; UP/BACK to first page. Includes mixed/improper fractions, CMPLX a+bi / r∠θ, STAT frequency defaults, decimal dot/comma; contrast entry is a desktop-specific placeholder (not a simulated original LCD contrast controller).
3. ES CMPLX polar output uses Android's magnitude/angle formula with Deg/Rad/Gra. Numeric evaluation still goes through the original Java AST.
4. ArcMath Advanced's own Studio dashboard has twelve Android-identical tile titles, in two columns. It no longer masquerades as the CW HOME app launcher. BACK/HOME returns to calculator chooser.
5. Android's `AdvancedMathWorkbench` operations (seven groups, 29 operations) are available through Studio > TOOLS using LCD/keypad editing, and execute through the Android class, not duplicate desktop calculations.
6. Studio > GRAPH and FUNCTIONS enter the existing physical-key graph workbench. Studio > SCIENTIFIC opens Advanced scientific expression entry. Other Studio tiles are visible but explicitly report not yet ported to a desktop UI.
7. Old NovaCalc desktop state is read as a one-time fallback if there is no ArcMath state; all new writes go into the ArcMath directory. Existing NovaCalc data is never overwritten by ArcMath.

### Known parity gaps

**Do not certify full Android v4.21.27 parity.** The Android source includes considerably more than this Windows UI port currently exposes: Graph Gallery, SYMBOLIC, ANALYZE, 3D SURFACE, DATA, NOTEBOOK, EXAMPLES, FILES, advanced projects, geometry canvases, mathematical scripting, Graph Table inspector and additional research labs. Their original Java classes are present and compiled in the desktop JAR; full UI controls, lifecycle, exact input/back behaviors, and visual layouts remain outstanding. Some legacy desktop/CW/ES submenu and output-format paths also lack exhaustive Android-versus-Windows acceptance. LCD contrast is not equivalent. The new Android source is itself pre-device validation; original hardware parity is not certified.

### Verification performed on Linux development host

- `javac --release 17` clean builds shared Android v4.21.27 math classes and desktop code, runnable JAR `--self-test` passed.
- v4.21.27 upstream focused+inherited math/UI test gate passed, including 44 original-model/ES setup assertions, 255 physical calculation assertions and earlier mathematical/Advanced groups. Its tests use Android JVM stubs, not physical Android hardware.
- New Windows-JDK-only `V425Android42127PortTest` passed 38 checks, covering ES page 2, complex polar output, all five identities, 29 Advanced operations, profile isolation and in-LCD calculations.
- `V425StudioGuiTest` passed 13 actual Swing GUI assertions on Linux with Xvfb.
- Earlier desktop regression groups passed individually (see release log); a combined wrapper exceeded the execution limit after all individual groups reported success, so the wrapper is not counted as a clean overall pass.
- Linux jpackage native launcher and Debian package extracted launcher passed `--self-test`; GUI startup under Xvfb passed.
- **Windows native `.exe`/NSIS installer has NOT been built or run on Windows.** Current/All Users install and uninstall need separate Windows acceptance.

## Run immediately on Windows: portable version

Extract the separately provided `ArcMathStudio_v4.25.0_Windows_Portable_Java17.zip` in Downloads. You already have Temurin Java 17 in your environment. Double-click `run-arcmath.bat` or open a fresh PowerShell session and run:

```powershell
Set-Location "$env:USERPROFILE\Downloads"
Set-Location '.\ArcMathStudio_v4.25.0_Windows_Portable_Java17'
& '.\run-arcmath.bat'
```

The portable version runs the JAR through Java; it is not a native `.exe` or installer.

## Build native Windows application + installer (fresh PowerShell)

Requirements: full JDK 17+ with `java`, `javac`, `jar`, `jpackage`; NSIS 3 with `makensis.exe`. The installer's All Users option requires administrator rights.

```powershell
Set-Location "$env:USERPROFILE\Downloads"
$zip = '.\ArcMathStudio_v4.25.0_Complete_Android_Windows_Linux_Source.zip'
$dir = '.\ArcMathStudio_v4.25.0_Build'
if (!(Test-Path $zip)) { throw "Source ZIP not found: $zip" }
if (Test-Path $dir) { throw "Build folder already exists; use a fresh folder: $dir" }
Expand-Archive -LiteralPath $zip -DestinationPath $dir
Set-Location '.\ArcMathStudio_v4.25.0_Build\ArcMath_Studio_Desktop_v4.25.0_Source'
$jdk = 'C:\Program Files\Eclipse Adoptium\jdk-17.0.21.9-hotspot'
if (!(Test-Path "$jdk\bin\jpackage.exe")) { throw "Complete JDK missing: $jdk" }
powershell -NoProfile -ExecutionPolicy Bypass -File '.\scripts\package_windows.ps1' -JdkHome $jdk
if ($LASTEXITCODE -ne 0) { throw 'Windows packaging failed' }
Get-Item '.\desktop\dist\ArcMathStudio_v4.25.0_Windows_Setup.exe'
```

The packaging script runs desktop tests, builds the runtime-bundled `desktop\native-packages\ArcMathStudio\ArcMathStudio.exe`, self-tests the EXE, and uses NSIS to produce `desktop\dist\ArcMathStudio_v4.25.0_Windows_Setup.exe`. If NSIS is unavailable it stops after the app-image build with an explicit error. Do not label the setup verified merely because file creation succeeds; test GUI and install/uninstall for each scope.

For scoped acceptance **after** generating setup:

```powershell
# Run once in an ordinary user PowerShell for CurrentUser.
powershell -NoProfile -ExecutionPolicy Bypass -File '.\scripts\test_windows_installer.ps1' -Scope CurrentUser
# Run separately from an elevated PowerShell for AllUsers.
powershell -NoProfile -ExecutionPolicy Bypass -File '.\scripts\test_windows_installer.ps1' -Scope AllUsers
```

## Developer build checks

- Linux: `bash scripts/build_desktop.sh`, then `bash scripts/test_desktop.sh` and the `V425Android42127PortTest` Java test directly.
- Windows: `powershell -NoProfile -ExecutionPolicy Bypass -File .\scripts\build_desktop.ps1 -JdkHome 'C:\Program Files\Eclipse Adoptium\jdk-17.0.21.9-hotspot' -Test -Run`.
- Run the latest Android source's own `scripts/test_v42127_focus.sh --inherited` from the extracted **original** Android archive for its checksum and source-fidelity gate; do not run its hash script against the merged desktop folder because the desktop adds new files.
