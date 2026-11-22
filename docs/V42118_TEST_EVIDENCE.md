# v4.21.18 test evidence

- Executed on Linux with OpenJDK 21 using `javac --release 17`; Java source compiled against minimal Android API stubs.
- New v4.21.18 numerical suite: **1,477 PASS** before final tests; includes analytic PRESS independently cross-checked with explicit leave-one-out polynomial refits, known probability values, symmetric contour and plane integration checks, UI test source compilation.
- New v4.21.18 Android-stub UI suite: **15 PASS** (contour and residual Canvas, navigation guards, physical profile isolation).
- Inherited v4.21.17 mathematical suites: **13,761 PASS**; inherited v4.21.16 mathematical tests: **1,053 PASS**; inherited v4.21.17 UI **41 PASS** and v4.21.16 UI **13 PASS**. The archived v4.21.17 file-manifest gate necessarily FAILED because its source files have changed; use the new v4.21.18 manifest.
- Physical source gate verifies **six protected files byte-identical to the historical hardware-mode baseline**.
- Native APK: NOT BUILT here. Physical device: NOT TESTED here. Full multi-version historical regression: NOT COMPLETED here.
