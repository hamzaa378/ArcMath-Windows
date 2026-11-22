# v4.21.16 verification evidence (source level)

- New direct numerical/integration suite: `PASS: 1053 v4.21.16 ... assertions`.
- New UI/Canvas stub suite: `PASS: 13 v4.21.16 ... assertions`.
- v4.21.15 exact CAS/geometry: 906 assertions PASS; 3D Canvas: 44 PASS; v4.21.15 UI: 8 PASS.
- Inherited v4.21.11: 3,127 math assertions PASS + 25 UI; v4.21.12: 3,092 math + 55 UI; v4.21.13: 174 integrated + 26 dynamic geometry + 23 UI; v4.21.14: 30 graph explorer + 18 solvers + 24 linked calculus + 9 script + 11 UI + 21 3D. The one chained run timed out after v4.21.14; v4.21.15 was run independently thereafter.
- Android Java API stub compile: PASS. Physical-mode hash audit: six historical hash matches PASS. This does NOT prove actual Android packaging or device compatibility.
- Native Android Gradle assembleDebug: **NOT RUN** in this environment. Real device: **NOT TESTED**. Full historical suite: **NOT COMPLETED**.
