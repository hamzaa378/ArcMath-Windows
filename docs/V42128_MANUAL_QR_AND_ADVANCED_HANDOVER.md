# ArcMath Studio v4.21.28 — Four original manuals and workflow audit

## Reference sources and model specificity

1. **Original fx-991ES, not fx-991ES PLUS:** https://www.casio.com/content/dam/casio/global/support/manuals/calculators/pdf/004-en/f/fx-115ES_991ES_EN.pdf — original User's Guide, including eight modes, SHIFT+MODE two-page setup, MathIO, replay/history, statistics and matrix/vector workflows.
2. **Original fx-991CW, not CW+ or fx-9910CW:** https://support.casio.com/global/en/calc/manual/fx-570CW_991CW_en/index.html — manufacturer HTML reference, 13 main apps, SETTINGS, FORMAT, QR and mode-specific input/editor behavior. Specific QR instructions: https://support.casio.com/global/en/calc/manual/fx-570CW_991CW_en/using_qr_code_functions/using_qr_code_functions.html and settings: https://support.casio.com/global/en/calc/manual/fx-570CW_991CW_en/calculator_apps_and_menus/using_the_settings_menu.html.
3. **Original DJ-120D (not Plus):** https://www.casio.com/content/dam/casio/global/support/manuals/calculators/pdf/004-en/d/DJ-120D_JJ-120D_MJ-100D_MJ-120D_WB_EN.pdf — manufacturer instructions with 150-step record/review, correction, GO TO, digit groupings and model-specific rounding.
4. **Original MJ-12D (not MJ-12Da/MJ-120D):** https://manualzz.com/doc/html/57827629/casio-mj-12d-calculator — a 2014 manual mirror, 150-step review and correction, no DJ-only GO TO/000/rounding controls. The mirror is secondary hosting of the original-model guide, rather than manufacturer-hosted evidence.

## Coverage matrix

`V42128_FOUR_MANUAL_WORKFLOW_MATRIX.csv` contains **235 individual workflow entries**: fx-991ES: 66, fx-991CW: 102, DJ-120D: 34, MJ-12D: 33. It distinguishes entry-point coverage, targeted or historical regression, partial verification, and unsupported proprietary behavior. **These are source evidence classifications, not 100% manual acceptance.** Entries grouped by mode should still be compared against the exact manual sequence before marking each as fully accepted.

## Corrections delivered in this release

- Restored the **fx-991CW QR key** to its QR function, replacing the incorrectly borrowed offline plotting shortcut. The event can be processed before HOME, error, menu and spreadsheet owners swallow it.
- Restored **System Settings → QR Code → Version 3 / Version 11**, with 11 default and settings persistence, consistent with Casio's documentation. This setting chooses QR symbol versions, not proprietary Casio data encodings.
- Added an **offline standard QR generator** with byte mode, BCH format/version bits and Reed–Solomon L error correction; sample symbols were successfully decoded independently.
- Created **ArcMath-identified QR calculation text** and an official-user-guide URL option. The on-screen label expressly disclaims ClassPad compatibility and genuine Casio device authentication.
- Added Advanced-only **graph QR export**, formula selection, checksum-protected transfer text, clipboard import with preview, graph/angle validation and atomic graph updates. No original physical mode receives Advanced graphing.
- Corrected original fx-991ES **calculation mode switching**: now clears expression/replay history while preserving Ans and variable memory, with a direct UI regression test.
- Protected the original five engine/keymap source components and commercial-screen approved differences; only the documented CW settings list is intentionally extended.

## QR compatibility boundary (critical)

The manufacturer manual says CW can show one or more QR symbols, which when scanned access the manufacturer website/ClassPad math. It supports QR **Version 3** and **Version 11** settings, with some apps restricted in Version 3. An ordinary QR picture is **not** sufficient to recreate the proprietary ClassPad data interchange or manufacturer authenticity token.

ArcMath currently generates *standard, independently scannable QR symbols* holding either an official manual URL or clearly branded ArcMath plain text. It **does not** claim that ClassPad.net can import these calculations. Do not use an ArcMath QR to verify authenticity of a Casio calculator. The missing interoperability remains explicitly OPEN.

## Known remaining physical parity gaps

- fx-991ES: complete natural textbook editor transitions and exact display/error detail still need item-by-item acceptance against the guide. Mode-switch history clearing now has a targeted regression test, but related setup/input-output transitions need further coverage.
- fx-991CW: fully documented QR trigger contexts, original multiple QR symbol pagination, original ClassPad encoding, all menu/format cases, 45×5 spreadsheet error behaviors and Math Box result screens need complete checks.
- DJ-120D: all review/correction transitions, display format switching and hardware-specific LCD/rounding presentation need manual-driven screen verification.
- MJ-12D: 150-step timing and correction presentation, negative indicators and exact printed legends remain unverified against an actual unit.

## Community evidence versus manufacturer authority

Owner reports about the CW's menu-heavy entry, scientific notation and QR behavior can help select regression cases, but are not authoritative parity definitions. Do not turn reported mistakes or counterfeit-unit behavior into implementation requirements without confirmation in the original manual.

## Device and build baseline

User-confirmed **v4.21.27 native Android debug build successful** with JDK 17 / SDK 36. This v4.21.28 candidate uses `minSdk 26`, `targetSdk 36` and retains `applicationId app.arcmath.studio`, but its native APK has not been compiled or tested on a phone in this environment. Four-model hardware comparison stays deferred at the user's request.
