# Android device acceptance plan — v1.4

**Not execution evidence.** These checks require a real Android emulator or handset and must be completed before saying the release is Android-10-and-above device verified.

| Test environment | Important manual checks | Current status |
|---|---|---|
| Android 10 / API 29 phone, 360×640 dp | Install, launch, fullscreen, system gesture exit, all keys in bounds, ES↔CW switch | Not executed |
| Android 11 / API 30 phone | Rotation, physical-style keypad taps, dialogs, system back | Not executed |
| Android 13 / API 33 phone | Preference persistence, HOME selection, long-answer LCD dialog | Not executed |
| Android 14 / API 34 phone | Immersive bars reappear/re-hide, all keys respond, matrix/complex tests | Not executed |
| Android 15 / API 35 phone | Camera-cutout/window inset, gesture nav, portrait/landscape | Not executed |
| Small phone, 320×568 dp | No clipping; minimum practical touch size; readable labels | Not executed |
| Large phone, 412×915 dp | All screen space used, no bottom tab strip | Not executed |
| Tablet landscape 1024×768 dp | LCD on left, keys on right, no overflow | Not executed |
| Foldable resize/multi-window | Recompute geometry; no offscreen controls; touch mapped correctly | Not executed |
| Text scale 150%, TalkBack | Native accessible-keypad path, dialogs, announcement behavior | Not executed |
| Airplane mode | All calculations, documentation and offline graph remain operational | Not executed |

## Acceptance workflow

1. Start the app, confirm the **full-screen ES/CW chooser**, select ES, and verify there is **no bottom toolbar**, Android action bar, or blank letterboxed area. Swipe Android system navigation once, then tap to check the bars hide again.
2. Enter `2+3×4=` → 14. Check the gold SHIFT labels **inside** the keys: ES SHIFT + ×10ˣ enters π, ES SHIFT + tan inserts atan(, and DEG atan(1)=45. Check ALPHA and replay keys.
3. ES `SHIFT`+`MODE` → Change calculator style → CW; return via CW SHIFT+HOME or CW SETTINGS. On CW, SHIFT+7 enters π and SHIFT+tan inserts atan(. Expression and saved variable must persist.
4. CW HOME: use arrows then `OK` to open Calculate, Distribution, Spreadsheet, Math Box; tap an app tile too. Verify 13 apps across three LCD pages.
5. Spreadsheet: enter A1=2, A2=`=A1*3`; verify grid shows 2, 6 and arrows scroll all 45 rows; copy/fill through TOOLS.
6. Unit circle: enter 30 degrees and visually check cosine/sine and angle radius. Number line: `1,0,-1`, `>=`, check two outside solution regions and endpoints.
7. Offline f(x) graph: `x^2` over x∈[-3,3], verify a visible U-shaped plot; `BACK` closes plot.
8. Regression examples: DEG sin(30)=0.5, complex abs(3+4i)=5, det([[1,2],[3,4]])=-2, normal inverse(0.975)≈1.959964.
9. Rotate in each profile and verify 4 distinct layouts and no overlap with the nav pad.
10. Test long answers with LCD scrolling; exercise native LCD form editing and CATALOG semicolon/token insertion; test invalid input errors, back gesture and power OFF/ON.
11. Enable TalkBack. Verify accessibility fallback: ES SHIFT MODE or CW SETTINGS → Accessible native-keypad mode. The drawn Canvas is not individually accessible.

**The 480 Java checks, geometry checks and Android-source stub compilation do not substitute for this manual acceptance plan.**
