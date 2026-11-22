# v4.21.8.1 fidelity correction and verification

## Scope requested
Keep the four real-world calculator modes faithful to features available on the corresponding original physical calculator. All practical, shopping, finance, travel, engineering and otherwise non-native functionality must exist exclusively in ArcMath Advanced/Enhanced.

## Source changes
- `CalculatorSkin.java` and `CommercialCalculatorScreen.java` **restored exactly from v4.21.7**. Removed the scientific-header quick launch, the commercial Everyday button, practical Options actions and copy-tape/copy-display commands.
- `MainActivity.java`: removed the physical header quick-key event, removed the Practical Tools entry from the app-wide settings (available in ES/CW); split physical-profile settings into display/accessibility only, with non-native maths extras left in Advanced, and added a runtime guard checking both `enhancedProfile` and `CalculatorProfile.ENHANCED` before opening Practical Tools. The Advanced Tools entry stays.
- Deleted unused `CommercialAuditExport.java` because exporting a physical-style tape was a newly added non-native feature.
- `PracticalMath.java` and `PracticalToolsPanel.java` remain intact and accessible from Advanced Tools; the mathematical workflows themselves are not lost.
- Updated `V4218FourModeUsabilityTest.java` to assert *absence* of the unwanted physical-mode actions, guard behavior and preservation of separate states.
- Incremented metadata to v4.21.8.1 so it is distinct from the incorrect v4.21.8 archive.

## Verification
Run `bash scripts/test_v4218_focus.sh` on Linux/macOS or `powershell -NoProfile -ExecutionPolicy Bypass -File .\scripts\test_v4218_focus.ps1` from project root on Windows with JDK 17. For APK: `powershell -NoProfile -ExecutionPolicy Bypass -File .\scripts\run_gradle.ps1 assembleDebug` with Android SDK 36 installed. A success in JVM Android stubs is not native APK or device acceptance.

## Limits
Previous art/layout parity work still needs actual-model reference comparisons and Android device screenshots. Full historical engine regression and native build remain separate gates. Do not add app-only shortcuts to the four physical calculator modes in any subsequent version.
