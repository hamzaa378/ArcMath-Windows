# v3.0 device acceptance and stop-ship checklist

1. Build with JDK 17 and SDK Platform 35 using `scripts/build_windows.ps1`. Verify the installed app version is **3.0.0** before comparing screenshots. Do not reuse the prior v2.5 APK.
2. ES: MODE→7 TABLE, enter x²+1, Start 0, End 7, Step 1; verify values 1,2,5,10,17,26,37,50; portrait shows six rows at a time, including correct touches on rows five and six. Test scrolling across all eight entries.
3. CW: HOME→Table→OK; define f(x)=x²+1, g(x)=x³; verify both columns and x-column editor. Confirm top, fifth and sixth row tap selection updates the correct cell, then scroll to last row.
4. CW Spreadsheet: enter A1=2, A2=5, B1=`=A1*3`; check B1=6. Move to row 6 and tap; confirm target remains correct. Scroll near row 45. Test TOOLS→Auto Calc Off, edit A1=4 (B1 stays 6), TOOLS→Recalculate (B1 becomes 12).
5. CW Statistics, Distribution and Math Box: scroll beyond row 6, tap every visible row, enter values; verify selection highlights and results match.
6. Both: input `2 xʸ 3 =/EXE`→8; blank-base `xʸ` opens editable base and exponent slots. Verify SHIFT+× is **nPr** and SHIFT+÷ is **nCr** on ES; multiplication long-press does not insert power.
7. Both: check menu selection and touchscreen first/last visible rows; check long text wrapping, settings menus, back/up/down navigation and horizontal coefficient scrolling.
8. ES: quadratic `x²+2x-2=0` shows min x=-1 and min y=-3 following roots. CW: cubic `x³-3x=0` shows max(-1,2) and min(1,-2), correct page order.
9. Rotate between portrait and landscape and test compact phones, notch areas, tablets and Android 10/12/14+. Verify no clipped keys, unreadable text, overlap or untappable LCD cells.
10. Run Android TalkBack, inspect keypad fallback, and record differences against each *original* calculator's official manual/hardware screenshots.

**Stop shipping if:** Android Gradle build fails; app crashes; new rows cannot be selected; any basic calculations differ; table output wrong; highlighted row differs from tapped row; critical controls clip; ES/CW native path misroutes; or the version name is wrong.

This is a test plan, not a claim these device tests passed.
