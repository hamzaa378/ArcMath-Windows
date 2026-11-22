# NovaCalc Android v1.4 — Release notes

## New

- A mandatory, full-screen ES / CW selection screen on application launch.
- A full-screen style chooser accessible later through the physical-style calculator controls.
- Gold SHIFT and pink ALPHA key legends moved *inside* key boundaries instead of above keys, where they were obscured or overlapped by adjacent controls.
- Shared `PhysicalKeyMap` contains visible SHIFT legends and their token actions; test coverage specifically includes π and inverse trigonometric functions in both ES and CW profiles.
- ES SHIFT + ×10ˣ enters π. CW SHIFT + 7 enters π, SHIFT + 8 enters e, SHIFT + 9 enters i.
- HYP+sin/cos/tan now enters the correct `sinh(`/`cosh(`/`tanh(` spelling; HYP+SHIFT+trig enters the inverse hyperbolic spelling.
- 19 operation menus migrated from Android modal selection menus to LCD menus. Spreadsheet TOOLS was migrated separately. The operation picker is operated using the calculator arrows and EXE or =.
- Calculation forms for matrices, polynomial coefficients, equations, probabilities, tables, etc. now use an LCD field editor operated through the scientific keypad instead of the Android soft keyboard. Token names can be inserted through a CATALOG menu inside the calculator.
- Long answer/detail view, saved matrices/vectors, variables, and spreadsheet help have LCD-based screens.
- Existing fullscreen ES/CW portrait and landscape surface and Android 10 minimum are retained.
- Windows build no longer invokes the wrapper task that previously failed on Gradle distribution URL checking. `run_gradle.ps1` detects the Android SDK from environment/local.properties/Android Studio default and saves `sdk.dir`.

## Checks performed

- **509** pure Java assertions (480 existing + 29 new physical-key and math checks): pass.
- UI source compiled against minimal Android Java signature stubs: pass.
- Static keypad hitbox geometry, four layouts × six viewports: pass.
- Static launcher/SHIFT/menu/editor wiring assertions: pass.
- No real Android 10 device, emulator, or Gradle Android SDK `assembleDebug` build available in this environment: **not verified**.

## Known limitations

- Fully editable two-dimensional MathIO, exact hardware key-by-key parity, actual CW QR graph handoff, screen-reader focus on every drawn key, and full visual replication remain incomplete.
- The custom Canvas display is stretched to cover the Android viewport. Tiny devices can have small keys. The result cannot be certified to fit comfortably on every Android 10+ phone without testing physical devices.
- Specialized native Android screens still exist for the accessibility fallback and the offline HTML help reference. Routine scientific operation menus and input forms now remain inside the calculator UI.
- The documented 307-entry inventory is broad and includes implementation statuses, not proof of exhaustive numerical equivalence to the commercial calculators.
