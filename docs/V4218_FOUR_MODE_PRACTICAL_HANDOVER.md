**SUPERSEDED BY v4.21.8.1 — DO NOT IMPLEMENT PHYSICAL-MODE PRACTICAL SHORTCUTS OR CSV EXPORT.** See `V4218_1_ENHANCED_ONLY_CORRECTION.md` for the corrected scope. This earlier document is retained only for implementation history.

---

# ArcMath Studio Android v4.21.8 — Four-mode practical tools / continuation guide

## Version, baseline and scope

- **Source-only release candidate**, created incrementally from the complete v4.21.7 Advanced Studio redesign source. Keep the original v4.21.7 and user-built v4.21.6 APK as rollback references; this package does not modify either.
- Android: `applicationId app.arcmath.studio`, internal Java namespace remains `com.novacalc.app`, `versionName 4.21.8`, `versionCode 42108`, `minSdk 26`, `compileSdk 36`, `targetSdk 36`, Java 17 compatible.
- The two scientific modes (Scientific Classic, Scientific Menu) and the two independent business modes (Business Review, Business Compact) retain their original keypad dispatch, calculator mathematics, memory and session boundaries. Advanced Studio is retained; the new optional practical toolbox is also reachable from its tools launcher.
- These optional computations are **ArcMath utilities, not native functions of the referenced manufacturer models**. Do not present their existence as verified manufacturer feature parity. There are no new logos or copied manufacturer assets.

## Practical improvements

The independent practical math engine implements **16 named workflows** and **14 directional unit conversions**:

1. Shopping/bills: discounted retail checkout plus tax, tax extraction from tax-inclusive total, tip and equal bill split, unit-price comparison, gross profit/margin/markup, percentage change, percent-of-amount.
2. Finance: fixed-rate loan monthly payment/total interest/remaining balance after selected whole payments, and end-of-month savings future value with effective annual growth.
3. Travel/home: fuel litres and cost, moving/stops travel time, electricity kWh and usage cost, ingredient scaling, coverage with waste and whole-pack rounding.
4. Engineering: ideal DC Ohm's law/current/energy; km/mi, m/ft, kg/lb, C/F, L/US gal, m²/ft², km/h/mph in both directions.

The engine is fully offline. Currency-neutral inputs require a **single consistent currency**; no live exchange rates, location, automatic tax jurisdiction, loan fees, tariff blocks or network access. Results display to a fixed precision (2 decimals for money, 6 for most physical quantities) without rounding intermediate calculations. Finance/engineering results are estimates, not professional advice.

## UI and model-specific entry points

- **Scientific Classic + Scientific Menu:** tap the top unmarked logo bar for Practical Tools; long-press it for the existing display/settings menu. The top-bar hint now advertises this. Tools also appear under the existing ArcMath display/settings menu. No physical key legends or key dispatch were repurposed.
- **Business Review + Business Compact:** an **Everyday** button sits in the separate status/control row above the physical-style keypad. Both models' Options lists include everyday tools, copying the currently displayed number, and copying the existing bounded review tape to CSV. Each commercial engine retains its own state. The tape is exported without modifying the review cursor, independent memory, grand total or calculation steps.
- **Advanced:** an appended entry in Advanced Tools and in ArcMath Settings also opens the practical toolbox. The six-tile Advanced Studio dashboard and graph engine are unchanged.
- **All** new practical input forms are native Android single-sheet forms with all values visible, inline labels, signed decimal number keyboard, cancel, validation errors that preserve inputs, results with Edit Inputs / Copy Result / All Tools. Existing physical-style solver/equation editing remains unchanged.

## Changed / added source files

- `app/src/main/java/com/novacalc/app/math/PracticalMath.java` — independent audited formulas, tool labels, units, validation and number formatting.
- `app/src/main/java/com/novacalc/app/math/CommercialAuditExport.java` — bounded CSV tape export, no mutation.
- `app/src/main/java/com/novacalc/app/ui/PracticalToolsPanel.java` — category chooser, all-fields entry, result and clipboard Android dialogs.
- `app/src/main/java/com/novacalc/app/MainActivity.java` — practical tool routes from scientific header, settings and Advanced tools.
- `app/src/main/java/com/novacalc/app/ui/CalculatorSkin.java` — short-tap header launcher and visible hint, preserving long-press settings.
- `app/src/main/java/com/novacalc/app/ui/CommercialCalculatorScreen.java` — Everyday row, Options entries, clipboard and CSV actions.
- `app/build.gradle` — metadata to v4.21.8.
- `engine-tests/V4218PracticalMathTest.java` — numeric golden and 1,000 seeded randomized financial identity checks.
- `engine-tests/V4218FourModeUsabilityTest.java` — source-dispatcher profile isolation, header tap, commercial options and CSV state invariants.
- `engine-tests/android-stubs/*` (4 small files) — test-only signature support for actual Android APIs used by the new UI; not shipped into an APK.
- `scripts/test_v4218_focus.sh`, `scripts/test_v4218_focus.ps1`, `scripts/build_windows.ps1` — new and inherited regression entry points.
- This handover document and README intro.

## Test results from the authoring environment

| Check | Result | Limitation |
|---|---|---|
| New standalone math regression | **4,079 assertions passed** | JDK JVM tests, not Android hardware |
| New four-profile dispatcher / commercial CSV regression | **27 assertions passed** | Android API stubs, not an actual Android UI |
| All Android app Java sources compile against minimal API stubs | **PASS** | Not Gradle or Android SDK compilation |
| Inherited v4.21.7 focus suite (v4.21.4–v4.21.7 paths) | **PASS** | Its own earlier suite limitations remain |
| Broader `scripts/test_engine.sh` | **PARTIAL, not passed as a whole** | Reached past v4.21.4 checks without a failure, then execution limit; see `v4218_full_engine.log` if present locally |
| Native v4.21.8 `assembleDebug` APK | **NOT RUN HERE** | Requires Windows Android SDK 36; user's success was for earlier v4.21.6 |
| Real-device touch, clipboard, keyboard, layout | **NOT RUN** | Essential before release |
| Reference-hardware photographic/functional acceptance | **NOT RUN** | Key-art pixel accuracy not certified |

> Never infer full native/physical verification from the minimal signature-stub compilation. One successful v4.21.6 Windows native build does not validate changed v4.21.8 UI.

## Fresh Windows PowerShell commands

The user has JDK 17 (Adoptium) and Android SDK API 36 on Windows. Start in a *new PowerShell session*, from an extracted ZIP in Downloads:

```powershell
$root = Join-Path $env:USERPROFILE 'Downloads\ArcMath_Studio_Android_v4_21_8_Physical_Practical_Tools_Source_PREDEVICE'
Set-Location $root
$env:ANDROID_HOME = Join-Path $env:LOCALAPPDATA 'Android\Sdk'
$env:ANDROID_SDK_ROOT = $env:ANDROID_HOME
Test-Path (Join-Path $env:ANDROID_HOME 'platforms\android-36\android.jar')
# True must be printed before proceeding
powershell -NoProfile -ExecutionPolicy Bypass -File .\scripts\test_v4218_focus.ps1
powershell -NoProfile -ExecutionPolicy Bypass -File .\scripts\run_gradle.ps1 assembleDebug
# For the lengthy full historical regression + build gate:
powershell -NoProfile -ExecutionPolicy Bypass -File .\scripts\build_windows.ps1
```

On Linux/macOS with JDK 17, `bash scripts/test_v4218_focus.sh`. The `build_windows.ps1 -SkipTests` switch skips historical checks: do not use it to claim regression verification.

APK after a successful native Gradle build: `app\build\outputs\apk\debug\app-debug.apk`.

## Device acceptance checklist — test both sizes, at least two Android API versions

1. Select each physical-style mode and run existing arithmetic, SHIFT/ALPHA, memory, statistics, menus and keypad-touch workflows before and after opening the toolbox. No side effects from opening, cancelling or copying a practical result.
2. ES/CW: tap top bar (opens category list) and long-press top bar (still opens settings); check portrait and landscape, TalkBack focus, and no interference with the LCD or ON key.
3. Both commercial modes: Everyday button readable/tappable at small DPIs without clipping the status; Options still route DISP, rounding (Review only), review tape, rear reset and guide correctly. Copy CSV and numeric display into another app; compare step index and displayed result with the on-screen tape.
4. Enter negative temperatures, decimal prices, scientific small engineering values, zero-interest loans, invalid split count, discount >100, zero resistance, 100% tax, 0% tax, and very long inputs. A validation failure must preserve input for correction.
5. Check keyboard behavior on API 26 and 36, rotation mid-form, dialog cancellation, focus/scroll for four-field entry, screen reader labels, and accessibility font scaling.
6. Confirm copy result and clipboard do not overwrite calculator `Ans`, independent memory or GT. Confirm commercial snapshots restore across app restart.
7. Run historical regressions without skipping and `assembleDebug` on JDK 17/SDK 36, then install on actual Android 8 and newer phone. Do not publish before IP/UI review.

## Known limitations and recommended next development

- No new pixel-perfect artwork corrections were made to individual physical keycaps in v4.21.8; model photos and manual-based physical parity remain an open acceptance task.
- No financial locale/rounding mode, receipts database, income tax bands, loans with fees, amortization schedule table, real currency exchange, or manufacturer-branded UI is added. The new calculations intentionally have clearly stated assumptions.
- The native Android dialogs are new, so input keyboard behavior and clipboard permissions must be tested on device.
- Full historical regression remains incomplete in this environment; the next engineer should run it natively with a long execution window, save the log and resolve any failures before claiming a release.
- Next possible release: model-by-model keyboard/LCD art calibration with verified source photos, user-friendly editable calculation tape exports, a non-invasive optional unit conversion history, accessibility audit, and real-device visual regression screenshot baselines.
