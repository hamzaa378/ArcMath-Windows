# ArcMath Studio desktop installers

## Choose a package

Read the root `VERSION` file for the actual release version; replace VERSION
below with that number.

| Package | Intended platforms | Java needed separately? |
|---|---|---|
| `ArcMathStudio_vVERSION_Windows_Setup.exe` | 64-bit Windows 10/11; older Windows best-effort | No |
| `ArcMathStudio_vVERSION_Windows_x64_Bundled_Portable.zip` | Same Windows targets, without installation | No |
| `arcmathstudio_VERSION_amd64.deb` | 64-bit Debian/Ubuntu and derivatives with required GUI libraries | No |
| `ArcMathStudio_vVERSION_Linux_x86_64_Portable.tar.xz` | 64-bit Linux desktop, compatible glibc and GUI libraries | No |
| `arcmathstudio_VERSION_all_SystemJava.deb` | Debian-family desktop with its own Java 17+ | Yes (package dependency) |
| `ArcMathStudio_vVERSION_Linux_SystemJava_Portable.tar.xz` | Other Linux architectures or distributions with a compatible Java desktop runtime | Yes |
| `ArcMathStudio-Desktop-vVERSION.jar` | Any OS with a Java 17+ desktop runtime | Yes |

### Windows

Double-click the setup executable, select per-user or all-users installation,
and use the ArcMath Studio Start menu shortcut. All-users installation
requires administrator privileges. Windows 7 without Service Pack 1 and
32-bit Windows are explicitly rejected by the bundled x64 setup. The setup is unsigned; use the supplied
SHA-256 manifest to check the file, and do not override enterprise policies
or install from an untrusted source.

For the portable build, extract the complete archive and double-click
`Start_ArcMath.cmd`. `RUN_SELF_TEST.cmd` runs the embedded JVM and application
self-test. The portable build stores preferences in its own `data` directory;
the installed app uses your normal per-user application data. Close the app
before upgrading or removing it. Uninstall via Windows Settings or its Start
menu uninstaller. The uninstaller does not intentionally remove normal
per-user app preferences.

| OS | Compatibility status |
|---|---|
| Windows 11 x64 | Primary target, native consumer OS test still required |
| Windows 10 x64 | Primary target, native consumer OS test still required |
| Windows 8.1 x64 | Best-effort only; not independently verified, Microsoft support ended |
| Windows 7 SP1 x64 | Best-effort only; vendor lists runtime support, app not independently verified, Microsoft support ended |
| Windows 32-bit, ARM-native | No bundled installer in this release; suitable Java 17 desktop JAR may work, unverified |

The bundled Windows runtime is pinned patched BellSoft Liberica Java
17.0.21.1+5. Its vendor lists Java 17 desktop support for Windows 7 SP1+,
Windows 8, Windows 10 and Windows 11:
https://bell-sw.com/pages/supported-configurations/ .
Windows 8.1 is not separately identified in that configuration table.
Runtime vendor support is **not** proof ArcMath Studio executes on an OS;
old Windows installations can require OS updates or missing runtime libraries.
Use a supported OS for normal use. See
https://learn.microsoft.com/en-us/lifecycle/products/windows-7 and
https://learn.microsoft.com/en-us/lifecycle/products/windows-81 .

### Linux

For the bundled Debian/Ubuntu application installer, from a terminal in the
directory containing the package:

```sh
sudo apt install ./arcmathstudio_VERSION_amd64.deb
arcmathstudio
```

The other Debian package uses the distribution's Java 17+ desktop runtime
rather than a bundled runtime. Install only one alternative (they intentionally
share the same package name). To uninstall: `sudo apt remove arcmathstudio`.

To use the Linux portable archive without installation, extract it then run
`./ArcMathStudio/bin/ArcMathStudio`. To install just for your account, execute
`./ArcMathStudio/install-user.sh` from the extracted folder. Its desktop
menu entry and user-local launcher require no administrator rights. The
installed app includes `uninstall-user.sh`; by default it is located at
`~/.local/share/arcmathstudio/app/uninstall-user.sh`. Existing preferences
are retained. For another distro or architecture, use the system-Java
archive or run the JAR with `java -jar ArcMathStudio-Desktop-vVERSION.jar`.
A headless-only JVM is insufficient for the GUI.

The bundled Linux image uses Temurin full desktop Java 17, with the
package's `libc6` minimum and GUI libraries declared in Debian metadata.
The ELF symbol scan is not a guarantee that every Linux distro is supported.

## Rebuild

* `bash scripts/build_desktop.sh` (full JDK 17+, Linux).
* `scripts/build_desktop.ps1` (Windows PowerShell, JDK 17+).
* `SKIP_BUILD=1 PACKAGE_DEB=1 bash scripts/package_linux.sh` (native Linux
  app image and .deb, full desktop JDK with jpackage).
* `SKIP_BUILD=1 bash scripts/package_linux_system.sh` (system-Java fallback).
* `export WINDOWS_RUNTIME="$(bash scripts/prepare_windows_runtime.sh /path/to/cache)"`
  then `SKIP_BUILD=1 bash scripts/package_windows_cross.sh` (Linux NSIS).
  The prep script pins the verified official Windows runtime archive. For
  alternative vendor versions, download a supported desktop JRE and independently
  verify its published manifest before setting WINDOWS_RUNTIME.
* `scripts/package_windows.ps1` is the native jpackage alternative.

The GitHub Actions workflow `desktop-installers.yml` builds the packages,
runs headless verification and a Linux Xvfb GUI launch, verifies installer
payloads, then tests the two installation scopes on a hosted Windows runner.
A hosted Windows Server is not a test of a particular consumer Windows release,
touchscreen, or rotation sensor; do not claim otherwise.

## Test evidence and release limits

The Linux package and native launcher were self-tested on the audit Linux
environment. Extracted Debian package metadata, user-local installation,
upgrade, uninstall, preferences and unmanaged-directory safeguards were
tested. Windows installer compilation, PE architecture inspection and full
extraction/hash checks were performed on Linux. Actual Windows install,
launch, DPI, touchscreen, orientation-sensor and uninstall tests are pending
until the corresponding Windows environments are available. See [validation and known limitations](VALIDATION_4.26.23.md) for the original local evidence and subsequent hosted Windows CI failure. Verify downloads using the [release asset checksums](RELEASE_ASSETS_SHA256SUMS.txt). The bundled runtime licenses
and notices remain in the packages.

## Third-party runtime source and notices

See [runtime notices](THIRD_PARTY_RUNTIME_NOTICES.md) for exact vendor
versions, corresponding source links and published checksums, plus the
[NSIS notice inventory](THIRD_PARTY_NSIS_NOTICE.txt).
