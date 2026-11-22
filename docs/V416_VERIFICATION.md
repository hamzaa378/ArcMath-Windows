# v4.16 verification and parity limitations

## Implemented

| Scope | Correction | Validation |
|---|---|---|
| ES and CW ordinary LCD | Readable two-row, multi-page value rendering, with horizontal swipe and indicators | `V416LongValuesEsUiTest` and inherited UI suite |
| Statistics, Distribution, Table, Spreadsheet, matrix/equation grids | Cell width fitting and bottom selected-value paging, preserving underlying data | Source compile + overflow utility tests |
| CW/ES natural output | Fractions/surds too wide for visual layout use the readable text path | Source compile, inherited AST tests |
| ES keypad | Four buttons below REPLAY have normal function-key width, regular cap heights within rows | Geometry checker, reflection geometry assertions |
| ES nPr/nCr | Full gold n/P/r and n/C/r symbols, same central SHIFT dispatch | Visual source checks; keymap assertions |
| ES STAT navigation | Keep hardware `AC` workflow; additional `=` on empty trailing row opens Calc | Production `onKey` tests |
| Error LCD | Previously skipped normal error-output branch corrected | Source check; physical confirmation pending |

## Source verification

- Full inherited UI suite and 74 dedicated v4.16 assertions passed after the first implementation; a further four selected-detail paging assertions were added prior to final verification.
- Complete numerical/AST suite passed after the first implementation.
- All four keypad geometries passed and every `check_*.py` static source check passed after the initial patch.
- Java sources compiled against local Android **stubs**; no Android SDK, emulator or physical calculator used.

## Known differences / remaining tests

- ES second-`=` Statistics shortcut is explicitly NovaCalc-only. Physical fx-991ES uses `AC` to leave Statistics Editor.
- LCD typefaces, actual physical key spacing, color and secondary legend locations still require hardware and multiple screen-size screenshots.
- Some very long cell edit expressions use a caret-centered editable view or paged detail rather than manufacturer-identical scrolling.
- Exact result formatting, all submenu variants, and actual Android 8–15+ runtime behavior remain unverified against original hardware.
- Source test passes do not guarantee APK build success. Build with a configured Android SDK and then run side-by-side tests.

Casio fx-991ES PLUS reference: https://www.casio.com/content/dam/casio/global/support/manuals/calculators/pdf/004-en/f/fx-570ESPLUS_991ESPLUS_EN.pdf
