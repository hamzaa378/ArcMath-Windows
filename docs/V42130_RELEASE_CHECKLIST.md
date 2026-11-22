# ArcMath Studio 4.21.30 acceptance checklist

## Completed automatically in source validation (recheck on each changed build)
- [ ] Java 17-compatible maths and Advanced Android UI source compilation
- [ ] Correlated inputs: rho 0, +0.8, -0.8; analytic covariance; observed spread; nonlinear correction; invalid and domain cases
- [ ] Histogram bins sum to sample count; CDF monotonic; constant-output bounds; CSV and touch selection
- [ ] v4.21.29 uncertainty, import preview, CW QR and original-model source validations
- [ ] Historic advanced graph, CAS, phase portraits, commercial and ES/CW engines/source fidelity tests
- [ ] File SHA-256 inventory manifest verifies

## Must be checked by the Windows build / Android device owner
- [ ] Fresh Windows `build_windows.ps1 -IncludeInherited` PASS; APK generated
- [ ] Install the APK on an emulator or test Android phone
- [ ] Advanced graph `x^2` -> Sensitivity -> calculate -> histogram -> CDF -> inspect -> copy both CSVs
- [ ] Change a field after calculation: Copy buttons must refuse stale CSV
- [ ] New Correlated X/Y lab `x+2*y`, x=1,y=2,sigmaX=.1,sigmaY=.2,rho=.5,samples=1000 -> central 5 and linear sigma sqrt(.21)
- [ ] Change rho negative and confirm output spread decreases
- [ ] Save Advanced workspace, change graph/worksheet, import a different AWS snapshot; review confirmation still shown
- [ ] Confirm `Recovery Vault` shows previous workspace and a 64-hex SHA-256 fingerprint
- [ ] Restore vault backup via confirmation; confirm graph/worksheet replaced and can undo appropriately
- [ ] Tap chart at narrow/wide screen widths and check axis label legibility, controls, keyboard and scrolling
- [ ] Check offline-only operation and no altered ES/CW/commercial controls

These checks do not establish perfect parity with physical hardware and do not assert real-world statistical calibration of user-provided uncertainty models.
