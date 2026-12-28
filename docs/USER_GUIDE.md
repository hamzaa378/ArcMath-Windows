# ArcMath Studio: quick-start guide

ArcMath is an independent Java desktop calculator for study and everyday calculations. It provides four hardware-inspired profiles and a separate Advanced workspace. It is not an official calculator firmware emulator or certified examination device.

## Run the application

**Windows 10/11 x64 (primary target):** download a Windows package from [Releases](https://github.com/hamzaa378/ArcMath-Windows/releases). For setup, open the EXE and select the desired installation scope. For portable use, extract the entire Windows ZIP and double-click `Start_ArcMath.cmd`. Both include a Java runtime; you do not need to install Java separately. The setup is unsigned; verify the published checksum and observe your system security policies. Native Windows installation and the hosted Windows regression gate are not yet verified.

**Linux:** choose the bundled Debian package on a compatible Debian-family x64 desktop, or extract the self-contained Linux archive and open its ArcMathStudio launcher. System-Java alternatives need a compatible Java 17+ graphical runtime. See [installer details and limitations](INSTALLERS.md).

## Choose a profile

Select the appropriate profile tab or use Ctrl+1 through Ctrl+5. Use the labels on the individual calculator face; the available functions and menus depend on the active profile.

- **Scientific Menu (CW):** HOME opens calculator applications including Calculate, Statistics, Spreadsheet, Table, Equation, Matrix and Vector. The screen-specific TOOLS and CATALOG menus expose supported operations.
- **Scientific Classic (ES PLUS):** MODE opens its numbered app list, and SHIFT plus keys exposes secondary functions. Use the REPLAY arrows for editing and history.
- **Business Review and Business Compact:** commercial arithmetic, rounding, correction and review, grand total and independent memory. Their key layouts and supported controls differ.
- **Advanced:** graph and numerical workflows, worksheet and data analysis. The task browser distinguishes ready, limited and not-ported tools; see [testing and limits](VALIDATION_4.26.23.md).

## Common interactions

- Click calculator keys or use the computer keyboard. Enter corresponds to EXE or equals, Escape to AC, and Backspace/Delete to DEL as appropriate. F1 opens HOME/MODE; F2 selects SHIFT; F11 toggles immersive layout. The [README](../README.md#desktop-keyboard-navigation) contains more shortcuts.
- Scientific Menu **FORMAT** or Scientific Classic **S⇔D** changes supported result representations. Exact fractions, radicals and complex values depend on the expression and profile.
- In the CW Spreadsheet, EXE commits the current cell and advances. Table supports row advancement after editing an input; scientific profile-specific Table behavior is intentionally different.
- For small screens and touch laptops, select **Touch** at the top or Settings → Large keys / touch view. Scroll to reach all controls and use LCD/Keys to jump. Choose **Fit** to return to the compact view. Actual touchscreen drivers and hardware rotation sensors have not been certified.
- Report a problem with the profile, application/mode, exact key sequence, expected and actual results, OS, screen scaling, and a screenshot if possible.

## Screenshot gallery

These are actual offscreen Swing captures from the v4.26.23 audit rather than photos of physical calculators.

| Profile | Screenshot |
|---|---|
| Scientific Menu | [HOME and keypad](screenshots/scientific-menu.png) |
| Scientific Classic | [Calculation and keypad](screenshots/scientific-classic.png) |
| Business Review | [Review keypad](screenshots/business-review.png) |
| Business Compact | [Compact keypad](screenshots/business-compact.png) |
| Advanced | [Task browser](screenshots/advanced.png) |
| Spreadsheet/fractions | [Spreadsheet editor](screenshots/spreadsheet.png) · [Natural fractions](screenshots/fractions.png) |
| Touch view | [Portrait large-key view](screenshots/touch-view.png) |
