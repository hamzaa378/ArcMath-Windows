# NovaCalc Android v4.19.2 — native compiler error correction

## Reproduced error

The previous source declared `private boolean CalculatorSkin.dispatchTouchEvent(MotionEvent)`. Android `View` already declares `public boolean dispatchTouchEvent(MotionEvent)`, so native `javac` correctly reports weaker access privileges. The original JVM Android stub lacked this inherited method and failed to expose the error.

## Exact changes

1. Renamed the custom private touch handler to `handleCalculatorTouchEvent` and retained the existing guarded `onTouchEvent` override and key/gesture logic. The public framework `dispatchTouchEvent` remains inherited.
2. Updated the Android `View` test stub to include the correct public dispatch method, forwarding events to `onTouchEvent` for basic test routing. This is a simplified stub and does not reproduce all Android event-dispatch rules.
3. Added `V4192AndroidTouchDispatchContractUiTest` to the shell and Windows source regression runners, and connected the v4.19.0/4.19.1 graphing, Base-N conversion, crash and renderer tests to the Windows build preflight. The test checks the inherited public API and CW Home-icon touch opening Base-N, followed by a renderer call.
4. Updated `app/build.gradle` versionCode/versionName to 41902/4.19.2 and Windows build script version banner.

The fx-991ES and fx-991CW profiles, math, artwork and menus are unchanged from v4.19.1. Enhanced G1 remains intact.

## Windows build

From the extracted project directory:

```powershell
powershell -ExecutionPolicy Bypass -File scripts/build_windows.ps1
```

The expected output APK on success is `app\build\outputs\apk\debug\app-debug.apk`. The Gradle task must compile and run on Windows to establish native build success; a JVM stub compilation cannot prove this. If it fails, share the output beginning at `:app:compileDebugJavaWithJavac`.

## After installation

On both test phones, open CW > Base-N via touchscreen; switch DEC, HEX, BIN and OCT; compute 1F + 1 in HEX; check converted decimal 32; return HOME; open ES and inspect SHIFT/ALPHA labels. Collect Logcat if any device still crashes.
