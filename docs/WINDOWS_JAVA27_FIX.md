# Java 27 / Gradle 8.9: fix without uninstalling Java 27

## Why the previous build failed

Your log contained `Unsupported class file major version 71`. That means Java 27 was executing the Gradle 8.9 build scripts. Gradle 8.9 supports running with JDK 17 through 22; Java 27 needs a much newer Gradle release and is not suitable for this Android Gradle Plugin 8.7.3 project.

Java 27 may remain installed for unrelated work. Install an additional JDK 17 (Temurin recommended) or use Android Studio's compatible bundled JBR 17 or 21. **You do not need to uninstall Java 27 or change the system-wide PATH.**

## Step-by-step

1. Install JDK 17 from https://adoptium.net/temurin/releases/?version=17 or use your Android Studio JBR if it is 17–22.
2. Extract the updated NovaCalc source ZIP to a new folder. Do not copy new files selectively over the previous version.
3. Open PowerShell in the project directory.
4. Run `powershell.exe -ExecutionPolicy Bypass -File .\scripts\build_windows.ps1`.
5. The script searches for a JDK 17–22 and prints the selected version and path before running any Gradle commands.

If it cannot find a compatible JDK, set the path explicitly for this terminal only:

```powershell
$env:NOVACALC_JDK17='C:\Program Files\Android\Android Studio\jbr'
& "$env:NOVACALC_JDK17\bin\java.exe" -version
powershell.exe -ExecutionPolicy Bypass -File .\scripts\build_windows.ps1
```

Replace the example path with the actual JDK 17/21 directory on your PC. An alternative is `-JdkPath`:

```powershell
powershell.exe -ExecutionPolicy Bypass -File .\scripts\build_windows.ps1 -JdkPath 'C:\path\to\jdk-17'
```

The app also requires Android SDK Platform 35, Android SDK Build Tools, and network access for the first Gradle/Android Gradle Plugin download. Android 10/API 29 is the minimum **runtime** version; installing only SDK Platform 29 will not build this project because compileSdk is 35.

On success the output APK is `app\build\outputs\apk\debug\app-debug.apk`. Connect an Android 10+ device with USB debugging and install using `adb install -r app\build\outputs\apk\debug\app-debug.apk`.

## Reference

- Gradle runtime JVM compatibility: https://docs.gradle.org/current/userguide/compatibility.html
- Android Gradle Plugin JDK selection: https://developer.android.com/build/jdks
- Android Gradle Plugin and Gradle compatibility: https://developer.android.com/build/releases/about-agp

## Build verification note

The Linux source-only checks do **not** constitute a Windows/Android Gradle build. Run the build and report any failure log so we can correct it against real Android SDK artifacts, not just stub signatures.
