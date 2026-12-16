# ArcMath Studio: hardware layout and usability pass

This pass keeps the ArcMath desktop styling but uses the original devices as the reference for proportions, the position of keys, and how the keypad is operated. It does not use Casio artwork or logos in the app.

| Profile | Physical reference | Front footprint, width × depth | What changed |
| --- | --- | ---: | --- |
| Scientific Menu | fx-991CW | 77 × 162 mm | Uniform scaling, round keys, original HOME and settings cluster, page rocker and bottom-row FORMAT. Up/down recalls calculations, and the arrows let you edit a recalled expression. |
| Scientific Classic | fx-991ES PLUS, 2nd ed. | 77 × 161.5 mm | Uniform scaling, MODE number grid that you can click, original x⁻¹ key, SHIFT factorial and SHIFT-integral derivative shortcuts. The arrow keys handle replay. |
| Business Review | DJ-120D | 140 × 191 mm | Fixed proportions, original six-column control order, tall plus, separate GT/MRC and review cluster, physical-style rounding and decimal selectors. |
| Business Compact | MJ-12D | 123 × 140 mm | Shorter, wider case; its own six-column keypad; separate memory, DISP and CHECK controls. |
| Advanced | No physical equivalent | Not applicable | Graph and keypad resize together. All six graph input fields fit on the LCD and accept direct clicks. Plot remains visible when the window narrows, and Ctrl+Enter plots from the keyboard. |

## Use it on Windows

1. Extract the Windows ZIP into its own folder. Do not overwrite your earlier ZIP or state folder.
2. With Java 17 or later on PATH, run **Start_ArcMath.bat**. It uses an isolated **studio-user-data** folder. For source builds, run **scripts/build_desktop.ps1**.
3. The tabs switch profiles. F11 removes the desktop chrome, Ctrl+H opens or toggles history, and Ctrl+K gives keyboard access to the buttons. Narrow windows keep the keypad visible instead of forcing the history panel onto the screen.

On Scientific Menu, hold ON briefly after powering off, or press F5. The desktop profile history and physical replay are separate. Desktop history lists recent session calculations per profile; physical replay follows the calculator controls. Comparing a recalled result does not overwrite Ans. To edit a recalled expression, use the left/right cursor, then execute it again. On the commercial profiles, CHECK and AUTO REVIEW operate on the real calculation tape, not on the desktop history list.

## References

- Casio fx-991CW: [exact product and dimensions](https://www.casio.com/in/scientific-calculators/product.FX-991CW/), [keys and menus](https://support.casio.com/global/en/calc/manual/fx-570CW_991CW_en/before_using_the_calculator/getting_started.html), [history and replay](https://support.casio.com/global/en/calc/manual/fx-570CW_991CW_en/basic_calculations/calculation_history.html).
- Casio fx-991ES PLUS-2: [exact product and dimensions](https://www.casio.com/in/scientific-calculators/product.FX-991ESPLUS-2/), [keys and mode navigation](https://support.casio.com/global/en/calc/manual/fx-570ESPLUS_991ESPLUS_en/before_using_the_calculator/getting_started.html), [history and replay](https://support.casio.com/global/en/calc/manual/fx-570ESPLUS_991ESPLUS_en/basic_calculations/calculation_history.html).
- Casio DJ-120D: [exact product, front photo and size](https://www.casio.com/in/basic-calculators/product.DJ-120D/), [manufacturer's user guide, including check/correct and review](https://www.casio.com/content/dam/casio/global/support/manuals/calculators/pdf/004-en/d/DJ-120D_JJ-120D_MJ-100D_MJ-120D_WB_EN.pdf).
- Casio MJ-12D: [exact product, photo and size](https://www.casio.com/in/basic-calculators/product.MJ-12D/), [manufacturer's CHECK controls and 150-step tape](https://www.casio-intl.com/asia/en/calc/products/MJ-12D/).
- All four exact-model photos were inspected. The MJ-12D YouTube demo was found, but playback was not accessible in this environment; no claim is based on watched video frames. The original DJ-120D and MJ-12D layouts are not interchangeable with the Plus or GST variants. The modeled key sets do not show dedicated TAX switches.

## Verification scope

The verification report records tested window sizes and input paths. It distinguishes actual Swing click routing from native Windows input or a bench comparison with physical units. The existing program contains more tool and calculator functions than the representative walkthroughs cover. This edition does not claim complete firmware parity, exact LCD raster reproduction, identical physical timing, or support for every model variant. Base-N has its own editor and was checked through its mode tests, not through the new scalar replay list.
