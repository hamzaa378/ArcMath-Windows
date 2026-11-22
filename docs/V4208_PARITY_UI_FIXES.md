# NovaCalc v4.20.8 parity/UI corrections

Base: v4.20.7 commercial keypad UI release.

## Focus of this pass
- Use the v4.20.7 commercial keypad geometry/alignment as the current base for DJ-120D and MJ-12D.
- CW TABLE selected x-cell editing now uses the LCD-style parameter-entry flow instead of dropping into the older generic sub-entry screen.
- Distribution / selected-value LCD detail line no longer shrinks the font before paging. It prefers fixed-size physical scientific notation or paging.
- Small scientific key artwork pass: slightly refined CW FUNCTION slant and CATALOG spine.

## Verification limits
- This package was edited in source. No full Gradle APK build or real-device visual verification was run here.
- The commercial keypad-placement corrections originate from the v4.20.7 source baseline already staged in the environment.
- Remaining artwork differences in ES/CW may still require a further screenshot-based parity pass.
