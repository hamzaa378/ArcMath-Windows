> Historical notes for the first Reference UI build. For the current release, see [Hardware layout and usability](HARDWARE_USABILITY.md).

# Reference UI edition

The Java Swing desktop app now opens straight into the calculator workspace. The top strip switches among Scientific Menu, Scientific Classic, Business Review, Business Compact and Advanced. A wide window shows the profile description and the live History panel. F11 hides desktop chrome for calculator-only use. The existing Ctrl+1–5 assignments remain unchanged; the five tabs are ordered as in the reference.

- **Scientific:** charcoal housing, recessed LCD, round directional pad, lighter digit keys, and bronze power, clear and execute keys. Keys retain their existing action IDs and shifted functions.
- **Business:** separate review and compact layouts, both backed by the original commercial calculator. The real review, memory, rounding and display tools remain available. TAX buttons in the mockup were not added because this source does not implement them.
- **Advanced:** the existing graph workspace opens from the Advanced tab, with its graph to the left of the keypad. Enter or edit a function on the calculator LCD, then use **Plot curve**. The tool strip opens the existing matrix, equation, symbolic, engineering and data tools. No example graph or result is silently written into the user's state.
- **History:** the new desktop panel shows successful scientific calculations for the current session, separated by calculator profile. Business modes show their actual review tape. Separate Advanced tool outputs that do not use the scalar calculation engine are not copied into this log.

## Run on Windows

With Java 17 or newer available in PowerShell:

```powershell
java "-Darcmath.userDataDir=$PWD\studio-user-data" -jar .\ArcMathStudio-Reference-UI.jar
```

Use `--profile-chooser` after the JAR name to restore the original startup chooser. To rebuild from source, open this repository folder and run:

```powershell
powershell.exe -NoProfile -ExecutionPolicy Bypass -File .\scripts\build_desktop.ps1
```

The rebuilt JAR is `desktop\dist\ArcMathStudio-Desktop-v4.26.19.jar`.

## Verification and scope

This is a reference-inspired redesign, not a pixel-exact recreation or a change to the calculation engines. It was built and checked on Linux using offscreen Swing rendering. The new Studio skin test covers all visible scientific key hit targets at multiple sizes, profile switching controls, business key coverage and arithmetic, and graph rendering against real sampled values. The original HF10 headless tests also pass. The historical `V4278HardwareCoreTest` error-recovery assertion still fails and was reproduced on the unmodified source. Windows native display, installer and DPI behavior were not tested in this environment.
