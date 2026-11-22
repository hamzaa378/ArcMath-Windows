# NovaCalc v2.1 verification boundary

The source-level and Java verification in this release checks:

- All 1,696 previous JVM assertions remain passing.
- 77 new Base-N and TABLE mathematical/navigation assertions pass.
- Base-N 16-bit ES vs 32-bit CW limits, 2's-complement padding, radix changes, logic functions, invalid-digit rejection and arithmetic boundary behavior are tested.
- Hexadecimal A–F input (including E), radix-prefix examples and number-table selection/scroll behavior are tested.
- Android UI Java sources compile against local Android API signature stubs.
- The source archive can be extracted and retested with the source-level procedure.

**Not verified in this environment:** Android SDK/Gradle assembly of the v2.1 APK, touchscreen comfort/legibility, UI pixel match or calculations on an actual handset.

## Windows build

1. Extract the ZIP into a fresh directory.
2. Install JDK 17 and Android SDK Platform 35.
3. In the extracted project folder run:

```powershell
powershell.exe -ExecutionPolicy Bypass -File .\scripts\build_windows.ps1
```

4. The built APK should be at `app\build\outputs\apk\debug\app-debug.apk` if Gradle succeeds.

## Physical-device acceptance sequence

1. Launch ES, MODE→4, verify `Dec`, press `log` and verify `Bin`; enter `11+1=` → sixteen-bit binary 4.
2. Press `xʸ` (HEX), then AC, `1`, `tan` (F), `+`, `1`, `=` → `00000020`.
3. SHIFT→3 (BASE)→and; enter `1010 AND 1100` in binary and confirm binary 8.
4. Switch to CW and HOME→Base-N; confirm FORMAT cycles all four bases and HEX A–F can be entered with SHIFT-number keys.
5. In ES TABLE enter f(x)=x²+1, range 0..3, step 1, then move through the 2-column grid.
6. In CW TABLE enter optional g(x) and check the 3-column grid. Ensure four-direction navigation and Back/Home behavior work on your phone.
7. Confirm other app modes remain accessible after leaving Base-N and TABLE.
