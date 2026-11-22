# NovaCalc v1.4 — verification performed

**Generated from locally executed checks for this exact source revision.**

| Check | Result | Confidence boundary |
|---|---|---|
| EngineTest | 212 PASS | Pure Java engine |
| FeatureRegressionTest | 90 PASS | Pure Java engine |
| CWRegressionTest | 134 PASS | Pure Java CW modules |
| GraphRegressionTest | 44 PASS | Pure Java numerical plots |
| PhysicalKeysTest | 29 PASS | Shared ES/CW SHIFT maps and representative trig / hyperbolic functions |
| Total numerical & key assertions | **509 PASS** | Not 509 UI clicks or 509 unique functions |
| Android source signature compilation | PASS | Compiled with small local Android API stubs, **not** a real Android SDK build |
| Keypad geometry | PASS | Four layouts and six virtual screen sizes; static, not hardware |
| UI wiring tests | 23 PASS | Static source assertions only |
| Android Gradle `assembleDebug` | **NOT VERIFIED** | No Android SDK/Gradle build performed here |
| Android 10 phone/emulator test | **NOT VERIFIED** | Requires real device or emulator |
| TalkBack each drawn key | **NOT VERIFIED** | Native accessible fallback is a separate dialog |

The user previously reported an older release building, but that does not establish this version's native build success. Do not represent this as an APK or an Android device tested release.

The next acceptance run is to build v1.4 on Windows and test both ES and CW at startup, π and SHIFT inverse trig, portrait/landscape layout, matrices/equations/distributions via the LCD editor, saved state, and offline operation.
