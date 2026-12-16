# Actual verification and reproducibility

Linux, OpenJDK 21 compiler with `--release 17`, Swing/Xvfb; no Windows native verification. Build and self-test exit 0. All 62 test/evidence sources (58 preserved historical, 4 additions) compiled. Logs in this directory are actual execution output, not example results.

| Program | Result |
|---|---|
| HF10ModelRegressionTest | 395 PASS |
| HF10RenderedGeometryTest | 163 PASS |
| HF10NativeFidelityTest | 26 PASS |
| HF10NativeFidelityTest, simulated 125% Java scaling | 26 PASS repeat |
| historical gate | 14/15 programs; 831 assertions in passing programs; exit 1 |
| CrossProfileAndroidFlowTest | exit 1, separate diagnostic |
| portable new runner (headless repeat) | 2/2 programs PASS |

Historical gate failure: V4278HardwareCoreTest.java:25 asserts error recovery after 9/0 using RIGHT, DEL, 3, EXE. HF9 RIGHT went to the expression end; localized recovery in HF10 places the caret before the offending zero. The retained test fails, not waived or edited. New model regression checks corrected sequence RIGHT, RIGHT, DEL, 3, EXE, and official-reference middle-of-expression example 14/0*2 -> 14/10*2 = 2.8; native test checks actual recovery and correction routes. This is a historical oracle conflict, with physical device follow-up outstanding. HF9KeyboardMenuTest's older five-row helper geometry still passes because that legacy geometry remains used for other profiles, not because CW painting uses it. HF10 tests exercise actual four-row CW drawing and hit-testing.

Legacy CrossProfileAndroidFlowTest stops at line 126 (via main:174), missing '2.000' in integer inequality boundaries. It does not reach its fifth Vector VARIABLE item expectation. New independent model tests check settings-specific inequality output and 4 vector registers with CATALOG Angle result 90 degrees and pi/2 radians. Not complete native/physical vector angle acceptance.

Native tests use Java Robot on an actual Swing window; the keyboard-only phase detects zero mouse presses, then mouse phase verifies one scrolled-menu selection. Offscreen geometry tests dispatch component-local mouse events and are not native input. Ans and stored A tested at model level; native test verifies Ans only. Domain expression 2+ln(0)*3 uses fallback caret 9, parserLocated=false. Missing-parentheses auto closure remains existing intentional behavior. The 28 proposed acceptance cases are not all fully implemented; see implementation_coverage.csv.

## Windows PowerShell (run separately; use active desktop)

```powershell
python scripts/verify_release_inventory.py
powershell.exe -NoProfile -ExecutionPolicy Bypass -File .\scripts\build_desktop.ps1
python scripts/test_desktop.py --compile-all --gui
# Expected exit 1: retained historical failure. Continue separately.
python scripts/test_hf10.py --gui --evidence-dir "$env:TEMP\HF10-native"
# Expected exit 0.
python scripts/test_hf10.py --legacy
# Expected exit 1: preserved diagnostic.
java "-Darcmath.userDataDir=$env:TEMP\arcmath-hf10-test-state" -jar .\desktop\dist\ArcMathStudio-Desktop-v4.26.19.jar
```

## Linux

```bash
python3 scripts/verify_release_inventory.py
bash scripts/build_desktop.sh
xvfb-run -a -s '-screen 0 1600x1000x24' python3 scripts/test_desktop.py --compile-all --gui
xvfb-run -a -s '-screen 0 1600x1000x24' python3 scripts/test_hf10.py --gui --evidence-dir /tmp/HF10-native
xvfb-run -a python3 scripts/test_hf10.py --legacy
JAVA_TOOL_OPTIONS=-Dsun.java2d.uiScale=1.25 xvfb-run -a -s '-screen 0 1600x1000x24' python3 scripts/test_hf10.py --gui --evidence-dir /tmp/HF10-native-125
```

Run separately, not chained with &&; expected historic nonzero statuses above. The new runner accepts --jdk-home or JAVA_HOME and compiles all tests. CI intentionally reports historical gate failure rather than masking it; new headless verification runs in a separate always step. Native Windows/installer and GitHub-hosted checks remain pending. Use isolated calculator state before running the application; do not replace HF9 installation.
