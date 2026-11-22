# v4.21.5 device acceptance checklist (NOT RUN)

1. Build with Android SDK Platform 36 and AGP 8.10.1; verify app ID `app.arcmath.studio`, minSdk26 targetSdk36, and install on Android 8.0 and latest Android 16 phone/emulator.
2. Rotate between portrait and landscape, test small/large fonts, cutouts, edge-to-edge, fullscreen buttons and navigation/back gestures.
3. Verify all five profile chooser labels (Scientific Classic, Scientific Menu, ArcMath Advanced, Business Review, Business Compact), independent mode switches, Home/Back behaviors and calculations against baseline.
4. Check three graph save slots; save/load every NCG1/NCG2/NCG3 test fixture and NCG4 with mixed contour, piecewise, regression, sequences and datasets; corrupt saves must not change active graph.
5. Graph math: circle x^2+y^2=25, contour clipping, poles, corner cases, large ranges; explicit n^2 and recursive a+2; quadratic fit y=x^2+1; exponential/logarithmic/power domain rejection; arc/area/tangent numeric accuracy.
6. Statistical Y histogram, box plot, residual plot, normal Q-Q, named dataset loading, CSV clipboard import/export, invalid data rollback and scaling.
7. Test all four preserved scientific/business profiles against reference workflows, input/memory isolation and device crash logs. Review inherited physical-style casing and screen artwork for legal/IP safety.
8. Native visual QA for icon, launcher, screen title, app help/audit pages, and every user-visible model label. Check no misleading manufacturer affiliation, then conduct an external trademark and app-ID availability review.
9. Release checks: network permissions, privacy/data-safety, accessibility, signed AAB, baseline profile, ANR/crash reports and Google Play Console upload diagnostics.

**Status: 0/9 acceptance groups performed.** Source unit test success is not a substitute.
