# NovaCalc v4.18.2 verification record

## Verified in the current source snapshot

- `bash scripts/test_engine.sh` — PASS; inherited math/AST suite (exit 0).
- `bash scripts/test_ui_paths.sh` — PASS; inherited production UI key replay and targeted UI suites (exit 0).
- The production replay reported **3,639 UI-path assertions, 3,243 `onKey` replays, 1,279 menu screens**, and 116 unique menu signatures. This is a *test harness count*, not the number of physical Casio operations verified.
- `V4182MenuAndFormatParityUiTest` — **24 assertions passed**, including Android Canvas-stub header-touch gesture.
- `V413KeyAndMenuParityUiTest` — 33 passed, updated to validate powers in app extras instead of the hardware CATALOG.
- `V415ContextMenusMathBoxUiTest` — 51 passed; physical Math Box and app extra paths preserved.
- `V417PowerCombinatoricsModesUiTest` — 51 passed with Complex mode preferences moved to app extras.
- `scripts/check_android_sources_with_stubs.sh` — PASS, Java 17 sources compiled against test-only Android signatures (not SDK).
- `python3 scripts/check_no_legacy_parser.py` — PASS.
- `python3 scripts/check_keypad_geometry.py` — PASS, both profiles in portrait and landscape; source geometry only.
- Existing static integration scripts — PASS after removing outdated version/menu expectations.

## Not performed

- No Gradle build with a genuine Android SDK; no APK or installed application was validated.
- No physical fx-991ES/fx-991CW screenshot, pixel-diff or human side-by-side testing.
- No native Windows/Linux binary, installer or desktop runtime produced in this source patch.
- Complete all-submenu exhaustive enumeration against manufacturer hardware was not performed.

## Scope notes

This targeted patch does not claim that the conservative FORMAT option filter is manufacturer-exact for every result type, nor that all icons, symbols and menus are exact. It fixes demonstrated structural inconsistencies without modifying core numerical evaluation.
