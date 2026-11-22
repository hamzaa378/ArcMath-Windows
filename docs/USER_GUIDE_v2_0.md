# NovaCalc v2.0 — Touch navigation, mathematical display and CW Math Box

NovaCalc is an original, offline ES/CW-style calculator for Android 10 and later. Select **ES** or **CW** on launch. No extra bottom navigation strip is used.

## Directional keys: easier to use

The enlarged control now has four separately drawn arrow sectors. Tap the **visible arrow sector** to move UP, DOWN, LEFT or RIGHT. **CW only:** the center **OK** button selects the highlighted item. **ES:** the center is inactive; use the REPLAY arrows to navigate and `=` when selection is needed.

You can also **swipe directly on the arrow pad** to move in the swipe direction. On CW HOME, menu pages, stat tables, spreadsheet, matrix/vector grids, Math Box list and other LCD tables, you can **swipe on the LCD** to move the selection without aiming for the arrow pad. A small tap on an LCD row still selects the appropriate cell/item.

For best accuracy, start a swipe inside the pad or LCD and drag in one direction. SHIFT and ALPHA buttons remain separate; they do not change what the four arrow sectors mean.

## HOME page (CW)

Press HOME. Each page shows **3 columns × 2 rows** of app icons with labels. UP/DOWN moves by one row (3 items); LEFT/RIGHT moves by one item within the page. Press **OK** or **EXE** to open the highlighted app. Touching an icon opens it directly. The 13 app choices span three pages.

## Statistics formatting

In CW: HOME → Statistics → 1-Variable/2-Variable. Enter values in individual table cells and press EXE to commit. With no active value being typed, EXE opens the calculation choice. Results use a compact layout with the label and numerical value together instead of on opposite sides of the LCD. Ordinary NORM values omit unnecessary zeros, e.g. `-0.5`; FIX explicitly preserves the requested number of decimal digits.

## Mixed fractions, radicals, powers

The v2.0 renderer now supports nested visual placement of common powers, roots and fractions rather than centering a fraction independently. Fraction input starts on the left and cursor-following scrolling keeps the active part visible. Complex arbitrary MathIO edit-tree behavior is not yet complete; see the differences report.

## CW Math Box — dice and coin simulation

Press HOME → Math Box → Dice roll / Coin toss. Enter 1–3 dice or coins and 1–250 trials using the calculator keypad. When finished, choose a result type:

- **List:** Inspect each trial's dice face(s) or H/T values and sum/difference where appropriate.
- **Relative Freq:** Browse frequencies and relative frequencies of each total, or each head count.
- **Diff** (two dice only): View how often each absolute difference 0–5 occurred.

Use the cursor pad or LCD swipes to scroll rows and columns. Press TOOLS/EXE for the result-type menu, BACK to leave, or HOME to return to apps. The actual Casio **Same Result** seed setting and exact screen typography remain unimplemented.

## Aspect ratios and smaller phones

The calculator fills the available window in portrait and landscape. The viewport is remeasured after rotation. The four directional pads and keys are hit-tested in the same virtual coordinate system in which they are drawn. The project includes static coverage for 14 viewport sizes, from 280×500 through 2208×1840, but the smallest screens may have dense labels and should be tested on hardware before being treated as fully supported. Large font-size preferences and TalkBack virtual keys are not yet complete.

## Build and install

Open PowerShell inside the extracted project and run:

```powershell
powershell.exe -ExecutionPolicy Bypass -File .\scripts\build_windows.ps1
```

The script runs JVM regressions and launches `assembleDebug` with JDK 17 and your Android SDK. A successful build produces `app\build\outputs\apk\debug\app-debug.apk`. A successful JVM test is **not** an APK build. Use the included device checklist to test touch comfort, responsiveness, accuracy and real-calculator workflow differences.
