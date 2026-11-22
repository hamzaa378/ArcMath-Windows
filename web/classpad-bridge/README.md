# ArcMath Web Companion — ClassWiz QR Interoperability Lab

**Status: inspection / capture foundation, not proprietary Casio-format compatibility.**

Run locally from this folder with `python -m http.server 8765` and open `http://localhost:8765`. For hosting, upload the four static files (index.html, styles.css, bridge.mjs, interop-core.mjs) to a HTTPS static hosting service; no API keys, external scripts, accounts, trackers, or back end are required. Camera scanning uses the browser `BarcodeDetector` API when available; HTTPS or localhost and camera permission are required. Otherwise paste a QR reader's decoded text.

User actions:

1. Paste or capture a genuine ClassWiz QR URL from a trusted source. The inspector verifies exact host/path/field envelope only. Model version, calculated expression, ClassPad acceptance, and checksum are **not verified**.
2. Optionally open the original official `wes.casio.com` link in a separate tab. This sends the complete QR URL to Casio; user confirmation is required. Legacy links may be HTTP and therefore not encrypted during the initial request.
3. Collect multiple raw QR payloads in order. Export JSON for reproducibility, including an exact raw payload record. The app does not assemble proprietary multi-symbol sequences yet.
4. Paste a native `ARCMATH-GRAPH-1|...` QR payload: CRC32 and angle are verified locally, and a limited offline graph preview is shown. This is **not** a ClassPad-compatible QR.

## Test

`node --test tests/interop.test.mjs`

Browser smoke tests must also be performed, including permission-denied camera, unsupported BarcodeDetector, narrow phone layout, and export/import review. Do not infer those from the Node tests.

## Third-party parser licensing

The open-source ClassWizQR parser (https://github.com/CalcWorld/ClassWizQR) uses AGPL-3.0-or-later. This prototype **does not copy or dynamically load** the parser; an optional integration should require a deliberate license review and documented consent for any remote API requests. Another community decoder exists under GPL-3.0. Neither project establishes an official manufacturer encoding specification.

## Scope

This companion is an independent mathematical interop experiment, not affiliated with or authorized by Casio. Casio's website cannot be modified by ArcMath. Full one-way and two-way compatibility needs captured genuine CW data, documented field decoding/encoding, multi-QR assembly, and Casio service acceptance tests (or an official API agreement).
