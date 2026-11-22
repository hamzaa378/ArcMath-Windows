# v4.21.34 verification evidence — 2026-11-22

## Verified in source environment

- Java `CasioClassWizLink` compiled successfully with Java 17 language target.
- 35 targeted URL envelope, host validation, malformed query, field parsing, and unchanged native QR round-trip assertions PASS.
- Java Android sources compiled against the shipped lightweight Android API test stubs; this is **not** an Android SDK/Gradle build.
- Seven Node.js interoperability test groups passed for public Casio sample envelope, alternate routes, malicious URL rejection, partial capture labels, native ArcMath CRC32, safe graph parser and invalid content.
- The full inherited v4.21.33 math and UI source regression suite PASSED.
- Protected five physical engine/keymap files and model-specific fidelity gates PASSED without changes.
- All 769 v4.21.34 hashed source files passed checksum and complete inventory verification.

## Attempted but NOT VERIFIED

- Chromium/Playwright visual browser smoke test: **BLOCKED BY TEST ENVIRONMENT**, `Page.goto: net::ERR_BLOCKED_BY_ADMINISTRATOR at http://127.0.0.1:<localport>/`. Browser screenshots and UI acceptance cannot be marked PASS.
- Native Android SDK 36 / Gradle APK build: not run here. Build on user's Windows machine.
- Camera scanning on phone: not performed; BarcodeDetector support and permissions need manual acceptance.
- Any actual Casio ClassPad.net live mathematical interpretation of a *new ArcMath-generated* URL: **NOT IMPLEMENTED and NOT VERIFIED**.
- Hardware comparison with genuine fx-991CW: no genuine QR scan corpus supplied; all 49 cases in capture matrix are NOT_VERIFIED.

## Safety and compatibility

- `CasioClassWizLink` accepts exact official `wes.casio.com` host and known routes, then requires user confirmation before external browser launch. It does not decode mathematical opcodes, infer Casio model authenticity or generate Casio payloads.
- Web Companion uses browser-only inspection and native ArcMath graph CRC, with no remote script/network calls automatically. Remote Casio navigation requires a user click.
- Existing ArcMath standard QR and native graph-transfer formats are unchanged, as are the protected physical calculators.
- The web companion remains a static prototype, not a deployed public website.
