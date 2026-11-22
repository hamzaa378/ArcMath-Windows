# ArcMath Studio v4.21.27 — Model parity and naming handover

## Source of truth
Cumulative baseline `ArcMath_Studio_Android_v4_21_26_Physical_Parity_Input_Output_Source_PREDEVICE.zip`. This version branches independently; do not overwrite previous candidate or the last user-confirmed APK. API 26 minimum, API 36 compile/target, Gradle 8.11.1, Java 17. `app/build.gradle` versionCode 421270 / versionName 4.21.27.

## Public model identities
App name: ArcMath Studio, Android application ID `app.arcmath.studio`. Original-model descriptive names: `fx-991ES`, `fx-991CW`, `DJ-120D`, `MJ-12D`, plus `ArcMath Advanced`. Original model labels always accompanied by an independent-app disclaimer at the mode chooser. Java package `com.novacalc.app`, old profile IDs and saved preferences intentionally remain stable to avoid breaking existing Android upgrades, existing serialized data and historical regression harnesses. This is an explicit internal-code compatibility exception to public-brand consistency.

## Changes and files
- `MainActivity.java`: restore true original second SETUP page for ES, with fraction, complex result, STAT Freq, decimal mark and contrast; return from contrast editor to ES page, not CW; apply ES polar formatting in CMPLX; correct no-op external TABLE row setting; ensure visible strings use public app name.
- `CalculatorSkin.java`: source labels changed to four original model names and original-form factor; visible model header; independent app name on casing; unofficial disclaimer; existing drawn-key and hitbox locations unchanged.
- `CommercialCalculatorScreen.java`: pure textual model-name restoration for DJ/MJ in title, options, guide and display; arithmetic/review/key logic unchanged. New audit normalizes label-only differences and historical approved haptic settings against the protected commercial-screen SHA.
- `OriginalModelIdentity.java`: pure mapping for public labels and disclaimer. Existing `CalculatorProfile.java` byte-identical to protected source; no migration needed.
- `assets/*.html`, `README.md`: public-facing history labels normalized to a single app name and model references, historical archive handovers preserved.
- `engine-tests/V42127OriginalModelSetupUiTest.java`, `scripts/check_v42127_fidelity.py`, `scripts/test_v42127_focus.*`, `scripts/verify_v42127_manifest.py`: version-specific regression and integrity audit.

## Reference guidance
- Original fx-991ES (non-PLUS) manual: https://support.casio.com/pdf/004/fx-115ES_991ES_Eng.pdf . Manual SETUP page 2: 1 ab/c, 2 d/c, 3 CMPLX, 4 STAT, 5 Disp, 6 CONT. This is not the ES PLUS guide.
- Original fx-991CW manual: https://support.casio.com/storage/en/manual/pdf/EN/004/fx-570CW_991CW_EN.pdf . Hierarchical menu and QR transfer remain model-specific; CW+ newer shortcuts are not reference behavior.
- DJ-120D official specifications: https://www.casio.com/in/basic-calculators/product.DJ-120D/ .
- MJ-12D official specifications: https://www.casio.com/in/basic-calculators/product.MJ-12D/ .
- Forum/Reddit reports can inform exploration but are not firmware correctness or parity proof. All tests here are source-level unless the user supplies native build/device logs.

## Verification limits
- JDK 17-compatible Java source compiled with Linux JDK 21 `--release 17` + Android stubs. This establishes source compilation only.
- New original-mode test, original v4.21.26 parity tests, selected CW, DJ/MJ, source-UI, legacy Advanced and feedback regressions. Run version-specific Windows/Linux scripts.
- Native Android build and actual device layout/UX acceptance are **not** established for this version in the development environment.
- QR handoff is still not implemented; full screen-by-screen firmware parity is unverified; original physical-device acceptance intentionally deferred because the user lacks the original calculators.

## Next engineering gates
1. Native APK compile on user's Windows SDK 36 toolchain and run installation/upgrade to check preference preservation.
2. Screen-record each model selector, ES SHIFT MODE first/second pages, ES polar/rectangular result, CW FORMAT/back, DJ/MJ correction and Haptic Sound toggles. Confirm no CW app navigation appears in Advanced.
3. Add remaining manufacturer-manual golden-input/output cases; do not add extra physical functions. Pursue QR interoperability only if documented official transfer format can be reproduced accurately without misleading affiliation.
4. Check portrait/landscape hitboxes, display clipping, font scaling, color and touch accessibility; use online photos and videos for a comparison audit where hardware unavailable.
5. Complete trademark/design review before any public Play Store submission.
