# v3.1 phone acceptance checklist — must run on a real Android device

Before testing: `assembleDebug` must succeed and the installed app must show **3.1.0**. Keep the previous functioning APK for rollback.

1. Portrait CW HOME shows calculator apps. Touch SETTINGS on HOME → Get Started. Enter Calculate → press SETTINGS → Calc Settings / System Settings / Reset / Get Started. Test SETTINGS → System Settings → NovaCalc Display & Controls. BACK should return one menu level. Verify all options are selectable with the drawn arrow pad and EXE.
2. Enter CW Table and set `f(x)=x²+1`, Start=0, End=19, Step=1. Select Auto visible rows; confirm **8** rows if the portrait geometry permits. Select 4, 6, 8, 10 using settings, return to Table, verify the number of visible rows changes and the bottom row is selectable by finger. Verify scrolling and that selections match highlights.
3. In CW Table choose physical cap then generate 46 rows for f only; confirm rejected. Select Extended 100, then generate 100 rows, scroll to row 100, verify x=99 and f(x)=9802; 101 rows must be rejected. Repeat with 250 and 500. Return to Physical cap and check it rejects over-limit generation.
4. Check CW dual function TABLE still has 30 physical rows; f-only/g-only have 45. Confirm deleting/inserting rows and editing x still work. Use CW TOOLS → Table Type, Table Range, Define f(x)/g(x).
5. ES `MODE → 7 TABLE` with `x²+1`, Start=0, End=7, Step=1: expected 1,2,5,10,17,26,37,50. Return from table using AC and confirm editing prompts, then ES SHIFT → MODE → More → NovaCalc Display & Controls.
6. Compare both drawn keypads with original hardware reference photos for shape, position, selected color and yellow shifted legends. Check Compact, Readable and Large legends in portrait and landscape for overlap with primary, red ALPHA legends and adjacent keys.
7. CW System Settings: choose Contrast 1/10; verify LCD tint changes. Choose MultiLine Font normal/small in linear input and check size changes. Choose Auto Power Off 10 min (then optionally 60) and verify actual inactivity behavior with a clock; ON wakes from software off.
8. Verify CW Reset > Settings & Data preserves stored variable values, while Reset > Variable Memory clears them and Reset > Initialize All clears settings and data. Confirm prompts prevent accidental deletion.
9. Test unaffected math functions: `2^3=8`, a blank-base power template, nested fractions/radicals, `sin(30)=0.5` DEG, polynomial min(y), statistics paired min(y), matrix determinant, Base-N, spreadsheet copy/fill, distribution list, and CW HOME app transitions.
10. Test on Android 10/12/14/16 if available, multiple densities, rotation and a small screen. Verify touchscreen calibration (not just geometry). Run TalkBack and note missing virtual nodes in drawn Canvas keys.

**Stop shipping if:** the APK does not build; a keyboard hitbox triggers the wrong function; a selected TABLE cell differs from the touched row; the 10-row viewport overlaps the footer; physical limits are silently overridden; settings cannot be reached; or retained calculations regress. A live on-device pass is mandatory before claiming UI/firmware parity.
