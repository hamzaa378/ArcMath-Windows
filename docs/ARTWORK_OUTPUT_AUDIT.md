# ArcMath Studio: artwork, buttons, output and formatting audit

Compared the previously delivered Hardware Usability JAR with this revision using the same production Swing surfaces and test inputs.

| Area | Verified behavior |
| --- | --- |
| Artwork | All five profiles render at 540 × 590 and 1100 × 790; the compact render also uses a 150% raster scale. Scientific faces retain uniform scaling. CHECK/CORRECT/AUTO REVIEW caps fit on both business models, and Advanced lays out its mode buttons without clipping their labels. |
| Scientific Menu (CW) | `1 ÷ 8` switches between `1/8` and `0.125`; `√2` returns from `1.414213562` to the exact radical. FORMAT uses the displayed recalled calculation without changing Ans. Fix 2 shows `0.67` for `2 ÷ 3`; Sci 4 paints `1.235 × 10⁴`. In degrees, `sin(30)` shows `1/2` in natural mode and `0.5` in decimal. |
| Scientific Classic (ES) | The physical S⇔D key switches fractions and decimals in both directions. SHIFT+S⇔D switches mixed and improper fractions. With Fix 2, the physical reciprocal and factorial sequences return `0.25` and `120.00`. |
| Business Review (DJ) and Compact (MJ) | Both switch from `1,234,567.89` to `12,34,567.89` with DISP, show all 12 digits of a fitting number, and show `E` for overflow. On DJ, setting 5/4 and two decimal places using the case selectors displays `0.13` for `1 ÷ 8`. |
| Advanced | Responsive mode and tool rows keep their labels legible. Graph tables show column headers and render `0.30000000000000004` as `0.3` while retaining the numeric sample. Tooltips expose the full value. For `y = 2` over `[-10, 10]`, Derivative shows `0` and Integral shows `40` without being overwritten by the graph status line. |

The previous JAR passed 10 of the 19 audit cases. This revision passes all 19, plus the five existing headless test programs (1,497 assertions). The legacy error-recovery expectation that failed on the original project remains unchanged.

The screenshots and targeted mouse events use the real Swing components on Linux; the 150% test is raster scaling, not native Windows DPI validation. The checks cover the listed cases and the existing regression programs, not every calculator function or exact hardware parity.

## Reproduce

1. Build with `scripts/build_desktop.ps1` on Windows or `scripts/build_desktop.sh` on Linux, using a JDK 17 or later.
2. Run `python scripts/test_hf10.py`. This now includes **DisplayAndArtworkAudit**.
3. In the Windows ZIP, run **Start_ArcMath.bat** with Java 17+ to try the same sequences. The launcher uses a separate local state directory.
