# NovaCalc 1.1 release notes (source package)

- Android `minSdk` is now 29 (Android 10), `compileSdk` and `targetSdk` remain 35.
- Windows launch script now selects Gradle 8.9-compatible JDK 17–22, ignoring Java 27 without changing system configuration.
- 302 pure Java regression assertions pass: 212 previous and 90 new checks.
- New math engine: angle postfix and polar notation, 1–20 colon-chained statements, persistent FIX/SCI/NORM1/NORM2 formatting, direct 32-bit BIN/OCT/DEC/HEX expression calculations, binomial/Poisson PMF and CDF, numerical degree 5–8 polynomial roots, bounded exact quadratic roots.
- Android menus: persistent MatA/MatB/MatC and VctA/VctB/VctC, optional g(x) column in TABLE, STAT z-score tools, distributions, SHIFT+7 constants, SHIFT+8 unit conversions, SHIFT+ENG polar and SHIFT+Ans statements.
- Device feedback: optional key vibration/sound; landscape orientation enabled with centered scrollable keypad.
- Documentation: 264-function inventory; 237 implemented, 11 partial, 3 missing and 13 extras. These are source-audit statuses, not 264 independently device-tested functions.
- Still missing: fully editable MathIO textbook fractions/roots/integrals, natural two-dimensional input, and per-key TalkBack focus on the custom Canvas keypad. Full physical layout/key-sequence parity remains partial, as do unlimited symbolic solving and exact rational simplification.
- Full native Android SDK/Gradle compilation, installation, visual appearance and runtime on API 29 devices were not available in this environment and are **unverified**.
