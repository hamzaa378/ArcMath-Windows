# NovaCalc v1.6 — Native Windows and Android Device Acceptance

## Required environment

- [ ] JDK 17 selected by `scripts/build_windows.ps1` (the user may retain Java 27 for other projects)
- [ ] Android SDK Platform 35 + Build-Tools installed, ANDROID_HOME or local.properties configured
- [ ] `scripts/build_windows.ps1` completes all **701 engine checks** and `assembleDebug`
- [ ] `app/build/outputs/apk/debug/app-debug.apk` exists and installs on Android 10
- [ ] Test Android 10, Android 12, Android 14 and a newer Android version if hardware/emulators available

## CW CATALOG interaction

- [ ] HOME > Calculate > EXE; CATALOG shows nine common categories in manual order
- [ ] Arrow keys navigate scrolling pages; EXE selects; BACK returns one level; HOME opens app grid
- [ ] Probability > % on `150×20` yields 30
- [ ] Func Analysis > Logarithm(logab) with `(2,16)` yields 4
- [ ] Hyperbolic/Trig > sin⁻¹(0.5) yields 30 in Degree mode
- [ ] Other > π then EXE yields π
- [ ] Engineering Symbol > Kilo after `500` gives 500000 (currently numeric multiplier)
- [ ] Base-N does not offer the general CATALOG
- [ ] Statistics CATALOG contains Summation and Mean/Var/Dev...; Σx and x̄ read active rows
- [ ] Matrix and Vector groups open appropriate register editors

## CW FUNCTION and FORMAT

- [ ] FUNCTION shows four primary entries: Define f, Define g, f, g
- [ ] Define `f(x)=x²+1`; evaluate `f(5)=26`
- [ ] Define `g(x)=2f(x)-x`; evaluate `g(5)=47`
- [ ] Circular definition produces an error without crashing or freezing
- [ ] FORMAT key opens nine result conversion options; `3/2` → improper `3/2`, mixed `1 1/2`, Decimal `1.5`
- [ ] CW TOOLS changes based on active app; HOME selects other apps

## ES regression

- [ ] ES startup and MODE 1–8 work
- [ ] SHIFT π, SHIFT tan⁻¹, ALPHA letters, STO and RCL work
- [ ] ES S⇔D does not open the CW FORMAT menu
- [ ] ES and CW STAT use editable LCD tables, not CSV dialogs

## UI fitting / behavior

- [ ] No bottom tab/footer/navigation controls from NovaCalc outside the calculator
- [ ] Portrait, landscape, small screen, tablet/foldable: no clipped key, truncated critical legend or overlapping hit target
- [ ] SHIFT and ALPHA colors legible; small keys remain practically tappable
- [ ] App remains usable without network access

## Known parity failures (not release blockers for this source preview)

- Full natural 2D MathIO and original cursor semantics
- Native Casio QR display and online graph service
- Identical per-app TOOLS/CATALOG option hiding in all editing states
- Original hexadecimal/base-n key sequences and advanced result templates
- Verified TalkBack focus for every individually painted key
