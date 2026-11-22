# NovaCalc v4.20.7: DJ-120D / MJ-12D interface and alignment redesign

This release is Android SOURCE ONLY and is NOT an APK or device-verified release.
Base: v4.20.6. Original fx-991ES, fx-991CW and Enhanced source files were not changed.

## Changes

* Physical layout keys match each individual model: DJ review row has six controls, MJ review row has four controls in columns 3–6; tall + occupies exactly one cell across lower two rows; DJ retains GO TO and 000, MJ does not.
* New central `CommercialKeypadLayout` maps all 6x6 key positions to avoid duplicate/displaced buttons; the hardware keys remain separate standalone modes.
* Bounded keypad and LCD width, density-aware sizing (typical 320dp portrait -> 300dp keypad; 360dp -> 340dp; tablet/landscape max 480dp). Short screen height selects shorter key rows. One/density-independent layout.
* Replaced plain rectangular colored keys with distinct rounded key caps, consistent gaps, bold larger digits, clear/equals differentiation, smaller two-line AUTO REVIEW, and accessible content descriptions.
* The model title is now short and readable; the LCD/status/keypad share a centered width. Keeps the six hardware columns aligned.
* Replaced intrusive GROUP/DISP, ROUND/DEC, TAPE, REAR RESET top bar with one clearly labeled Options menu. The Options menu contains only the model's supported settings. TAPE and REAR RESET remain optional on-screen aids, not physical keycaps.
* Added an on-screen key guide explaining review arrows, CORRECT, AC/C, memory/GT, MU, and DISP long press. Screen reader labels describe these functions.
* LCD indicator and arithmetic/display engine unchanged, including 12-digit capacity, 150-step review, hold-to-review, rounding, and correction behavior.

## Physical-model key rows (left to right)
DJ top to bottom:
DISP | GO TO | AUTO REVIEW | CORRECT | ▲ | ▼
+/- | M+ | M- | MRC | MU | GT
AC | 7 | 8 | 9 | % | √
▶ | 4 | 5 | 6 | × | ÷
C | 1 | 2 | 3 | + (double height) | −
0 | 00 | 000 | . | [same + above] | =

MJ top to bottom:
[spacer] | [spacer] | AUTO REVIEW | CORRECT | ▲ | ▼
DISP | ▶ | +/- | √ | MU | GT
7 | 8 | 9 | % | C | AC
4 | 5 | 6 | × | ÷ | MRC
1 | 2 | 3 | + (double height) | − | M−
0 | 00 | . | [same + above] | = | M+

## Verification evidence
PASS: javac compilation of ALL production Java sources against the project's minimal Android API signature stubs, after adding Android-correct stub signatures for Drawable/background, Typeface, and display metrics.
PASS: 53 new model-specific key geometry and UI assertions.
PASS: 102 commercial manual/edge checks, 79 commercial parity/persistence checks, 94 continuation/correction checks.
PASS: 17 commercial mode isolation, 25 five-profile touchscreen checks, 13 commercial lifecycle, 14 review/reset, 26 physical long-press/display, 26 held-review UI, and 19 Enhanced graph/profile isolation checks.
INCOMPLETE: Parallel full inherited engine, UI, and crash-safety rerun hit this environment's execution timeout, so this is NOT claimed as a full-suite pass. Full suites must run on Windows.
NOT RUN: Gradle/Android SDK assembleDebug, emulator/real-phone visual inspection and tap hitbox instrumentation.

## Windows build
Open PowerShell inside extracted project folder:
`powershell -NoProfile -ExecutionPolicy Bypass -File .\scripts\build_windows.ps1`
Do not install before a clean Gradle APK build. Run on both phones where v4.19.1 crashed in Base-N.

## Manual UI inspection
1. On a narrow Android phone (~320dp), open DJ-120D then MJ-12D. Verify every column aligns; no overlapping keys, clipped `CORRECT`/`AUTO REVIEW`, or gap in the tall + column.
2. Test at default and large font/display scaling, in portrait and landscape. Check scroll access to bottom keys, LCD digits, and the history tape.
3. Check DJ positions (GO TO, 000, tall + in fifth column) and MJ positions (no GO TO/000, four-key top row, tall + fourth column).
4. Enter `12 + 3 =` -> 15. Use arrows, long-press an arrow/release, AUTO REVIEW, CORRECT, GT/MRC, DISP/long-DISP, and Options > Key guide.
5. Use Options > display presets, DJ-only rounding selectors, history tape, and confirmation-protected rear memory clear. Verify no fake physical keys were added.
6. Go back to all five top-level modes and run ES/CW Base-N, stats, Ans, and Enhanced graph regression flows; no key/menu changes intended there.
7. Save screenshots of both models in portrait and landscape for comparison with original Casio DJ-120D and MJ-12D photographs. Do not compare to Plus editions.

Reference product pages:
https://www.casio.com/in/basic-calculators/product.DJ-120D/
https://www.casio.com/in/basic-calculators/product.MJ-12D/1000/
