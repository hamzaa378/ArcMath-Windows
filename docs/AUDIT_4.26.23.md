# ArcMath Studio v4.26.23 — extended equivalence, desktop usability and installers

> Historical audit snapshot from 24 December 2026. It describes the original verified build before the documentation-only refresh. For the later GitHub Windows regression failure, see [updated validation status](VALIDATION_4.26.23.md). Raw evidence remains in the consolidated publication bundle.

**Comparison baseline:** v4.26.22, the previously delivered release. The original source and baseline JAR were retained unchanged; the development and verification used a separate copy. This expanded review covers the four physical-style profiles and the separate Advanced profile.

## Executive assessment

This is a substantial behavior, precision and usability release rather than just a cosmetic update. The highest-confidence findings are the manufacturer-manual workflows reproduced through actual application key routes and the independent numerical results exercised against mathematical reference implementations. Exact firmware identity, proprietary random-number sequences, and native-device testing are different verification questions: no claim of full physical equivalence is made.

The staged audit has reached **177,452 independent mathematical/domain comparisons** (counts accumulated across distinct reference corpora and fixed checkpoints, not repeated reruns, not a percentage of all possible inputs). The regression corpus includes independent Python Decimal, Fraction, mpmath and SciPy reference calculations. The broad current regression suite was rerun against the final frozen Java 17 JAR and exited successfully. In addition, **27,312/27,312 synthetic keypad hit tests** covered **120** fit/large-view scenarios, with **30/30** large-key workflows, **2,376** revealed touch targets, **42/42** stateful scientific-mode rotation scenarios, and **80/80** resolution/scale render checks at the audited checkpoints.

## Release highlights

### Scientific Menu (fx-991CW-inspired)

- Spreadsheet: EXE commits and advances; original 45×5 sheet, 49-input-byte and 1,700-byte memory rules, ten-digit constants, relative/absolute reference Copy, Cut, Grab, Fill, selected-cell formula/result display, explicit recalculation after external variable/function changes, transactional invalid/circular/fill-error paths, and decimal caches. The final E-column fix keeps implied multiplication on E references distinct from the scientific exponent key, including Copy, Fill and Grab.
- Table: EXE/keyboard Enter advances to the next row, generates a next x from step where appropriate, and respects 45 single-function / 30 dual-function capacity; draft/editor/value persistence and selected-column behavior are corrected. Values keep hidden decimal digits, not only displayed digits.
- Calculate, Complex and expression editors: MathI/MathO and LineIO fractions, mixed numbers, exact conversion/format, parentheses around grouped powers, cursor navigation, implicit multiplication and documented precedence. Scientific constants, unit conversion, engineering suffixes and Ran# are atomic commands rather than decimal-expanded strings.
- Statistics: weighted and paired data, regression choices, correctly labeled quadratic plus/minus estimate branches, exact-decimal storage and Recall/Store, original editor/result/menu placement and normal distribution commands where available.
- Distribution: normal, binomial and Poisson workflows, stable tiny and extreme intervals, list editor, parameter validation and shared per-name parameter memory; decimal reference comparisons and independent SciPy oracles.
- Equations, inequalities, ratio: exact-decimal coefficients, simultaneous systems including no/infinite solutions, high-order real/complex roots and repeated roots, interval boundaries, result review, nonzero coefficient and range checks; selected coefficient values and result pages aligned.
- Matrix/vector: accurate cancellation, stable determinant/inverse/angle and matrix/vector operations, scalar contexts, per-register editing and result memory, original menu and grid layout.
- Moderately rare scalar roots/exponents, logs, trig, inverse-trig and hyperbolic calculations now use guarded physical-decimal math. Power domain checks use proven rational parity rather than only approximate fraction display search.
- Complex arithmetic preserves hidden real and imaginary decimal components. Original documented examples such as 2∠45 = √2 + √2i, reciprocal stacked fractions, absolute value, and rectangular/polar FORMAT conversion are tested.
- Math Box Dice Roll/Coin Toss, mode-specific HOME/CATALOG/TOOLS and settings artwork were audited with reference examples; a proprietary physical random sequence is not reproduced.

### Scientific Classic (fx-991ES PLUS 2nd edition-inspired)

- Correct numbered mode/submenus, CALC and SOLVE argument prompts, STAT editor/results, EQN coefficient entry and solution pages, MATRIX/VECTOR numbered menus, TABLE function/range/read-only result screens, BASE-N logical and radix-specific behavior.
- 15-digit rounded mathematical model with hidden decimal memory, source-proven real/complex exact answers, correct error handling and profile isolation. ES-specific binary width and key legends are retained; CW-only functions stay separate.
- ES 99-byte calculation-entry rule also applies to BASE-N through estimated canonical command units, warning cursor at the boundary, and non-destructive excess-key handling. Approximately 200-byte physical replay budget uses estimated calculator input/output tokens; the actual internal firmware encoding/allocation is not published.
- Original MathO surd/complex reciprocal and fraction presentation, LineIO component rows, 4-arrow REPLAY pad without an invented center button, actual cursor/history behavior, and grouped power artwork.
- Real hardware may differ at last-digit transcendental rounding and unpublished stack thresholds; the audit intentionally does not fabricate exact limits.

### Business Review (DJ-120D-inspired) and Business Compact (MJ-12D-inspired)

- Original model-specific face dimensions, key placement, LCD/indicator detail, review navigation, correction entry versus operation focus, percent/markup behavior, independent memory and grand total, 150-step recorded review, overflow isolation and correction rollback.
- DJ rounding and decimal switch behavior including ADD2 and 12-digit result width; distinct MJ controls, memory/reset behavior, idle shutoff and DISP controls. Physical-style calculation history is separate from desktop history.
- Original manufacturer manuals and product dimensions form the reference, but actual switch feel, timing nuances and proprietary ledger internals were not measured on physical calculators.

### Desktop interface and touch

The main profiles preserve their body proportions instead of stretching the image independently on each axis. Physical-style LCD layout, menu headers, result positions, selected cells, fraction bars and keypad legends were corrected. The desktop shell remains intentionally separate from a literal physical calculator.

Use **Touch** in the top bar to get larger scrollable controls or **Fit** to restore the standard layout. The choice is persisted across app restart; it does not reset calculator memory or unexpectedly switch views on resize. The largest view reveals every tested target individually and maintains at least 32 logical-pixel targets in the recorded 30 workflows. The smallest Fit cases can have targets around 10 logical pixels, so Touch is recommended on small touch displays. Portrait/landscape resizing preserves the active drafts and results in the synthetic tests. These are real Swing component tests with synthetic pointer events and raster sizes, not tests of a physical touchscreen, Windows pointer/HID drivers or hardware-rotation sensors.

## Advanced mode: actual availability and next priorities

The Advanced task browser labels capabilities by real desktop availability instead of presenting unimplemented features as working. The verified 40 task labels break down into **17 ready, 7 limited, 16 not ported**. The 17 current non-modal dashboard route tests passed on the final frozen JAR.

| Readily available | Limited/less direct | Proposed improvements |
|---|---|---|
| Graph explorer and function editor, up to 10 plots; graph/table and worksheet connections; live worksheet; 3D height-field surface; graph slots; recent results; batch function evaluation and CSV export; regression selector; linked parameter study; saved XY datasets; read-only integrity audit | Polynomial CAS and elementary derivative rather than general computer algebra; normal/binomial/Poisson probabilities but no distribution plotting; preview slider, not autonomous animation; three local graph slots rather than complete named projects; matrix/linear-system functions rather than broad multivariable calculus | First: dedicated statistical inference and confidence-interval entry screens, multiple regression and regression diagnostics, directly exposed common academic formulas. Next: distribution plots and linked graph/table shortcuts, full project save/import/undo. Later: geometry/implicit mesh, general CAS and uncertainty tools. |

This release does not claim that all 40 Advanced tools are implemented. The proposed improvements are not included as new working features.

## Installation

The consolidated package contains one GitHub-ready source archive, a standalone runnable JAR, Windows x64 setup and bundled portable, Linux x86_64 self-contained Debian installer and portable archive, and Linux system-Java Debian/portable alternatives. The Windows installer has actual NSIS setup byte output; the Linux .deb and executable app image have actual package output, not only build instructions. A project-authored icon is included in the native setup/launcher, installed menu and JAR window/taskbar resources.

- Windows 10/11 x64 are primary targets. The bundled patched BellSoft Liberica 17.0.21.1+5-LTS vendor runtime lists Windows 7 SP1+/8/10/11 support. Windows 8.1 is not separately stated; older Windows are best effort only. The setup rejects 32-bit OS and Windows 7 without SP1. No consumer Windows installation was executed in the Linux audit environment. Windows installer file extraction, full payload SHA-256 and the embedded JAR are verifiable separately from native install/uninstall.
- Linux uses a complete desktop Temurin Java 17 runtime in the bundled image. The native launcher self-test, archive/.deb extraction, package metadata, relative symlink, desktop menu and unprivileged installation/upgrade/uninstall/data-preservation guards were exercised. The visible graphical Linux desktop was not available to this cloud audit; actual GUI painting was tested offscreen with Swing.
- An optional GitHub installer workflow performs Linux Xvfb GUI launch and native Windows hosted-runner installation for both scopes. A hosted Windows Server runner still does not establish Windows 10/11 consumer-device or touch/rotation compatibility. The user publishes the source and selected release assets; this work did not push to GitHub.

See INSTALLERS.md and the third-party runtime notices for exact usage, license/source links and known compatibility limitations.

## Evidence standards and remaining gaps

- Verified: published manuals' examples and stated domains; actual program key routes in Swing when exercised; mathematical reference fixtures; generated screenshots; archive payload bytes and hashes.
- Approximately modeled rather than firmware-exported: ES replay memory unit accounting, rounding internals, original hardware's unspecified total CW expression capacity and numeric stack thresholds, complex proprietary display choices outside verified examples, some selected region/model variants.
- Still unverified: spreadsheet chain-depth memory error threshold (manufacturer states such chains can cause Memory ERROR but does not publish an exact threshold for this target); physical device key timing/pressure and exact firmware RNG; Casio proprietary ClassWiz QR payload and online result acceptance; actual physical-calculator parity across every arbitrary expression; native Windows, legacy OS installation and real touch/auto-rotation sensors. No percentages of actual hardware equivalence are claimed.
- The app is an independent educational tool, not a manufacturer firmware image or certified replacement for exam-permitted hardware.

## Principal reference manuals

- CW original manual: https://support.casio.com/global/en/calc/manual/fx-570CW_991CW_en/
- ES PLUS 2nd edition original manual: https://support.casio.com/global/en/calc/manual/fx-570ESPLUS_991ESPLUS_en/
- CW spreadsheet: https://support.casio.com/global/en/calc/manual/fx-570CW_991CW_en/using_calculator_apps/using_spreadsheet.html
- CW number table: https://support.casio.com/global/en/calc/manual/fx-570CW_991CW_en/using_calculator_apps/creating_a_number_table.html
- CW complex: https://support.casio.com/global/en/calc/manual/fx-570CW_991CW_en/using_calculator_apps/complex_number_calculations.html
- ES complex: https://support.casio.com/global/en/calc/manual/fx-570ESPLUS_991ESPLUS_en/using_calculation_modes/cmplx.html
- CW calculation range: https://support.casio.com/global/en/calc/manual/fx-570CW_991CW_en/technical_information/calculation_ranges.html
- ES calculation range: https://support.casio.com/global/en/calc/manual/fx-570ESPLUS_991ESPLUS_en/technical_informatoin/calculation_ranges.html
- DJ guide: https://www.casio.com/content/dam/casio/global/support/manuals/calculators/pdf/004-en/d/DJ-120D_JJ-120D_MJ-100D_MJ-120D_WB_EN.pdf
- DJ product: https://www.casio.com/in/basic-calculators/product.DJ-120D/
- MJ product: https://www.casio.com/in/basic-calculators/product.MJ-12D/
- BellSoft system support: https://bell-sw.com/pages/supported-configurations/

## Final release gate record

- Frozen release: 4.26.23; compiled with the complete JDK 17 runtime. JAR SHA-256: `691d3d00ae12a6b85ee351a7c6c185d044105b947268276a9bc216468ed43327`.
- Clean GitHub source ZIP: 490 hashed source files, 491 including its manifest; 241 added/modified/removed paths compared with the previous release. The independently extracted source builds and self-tests successfully; all 466 JAR non-directory member hashes match the frozen build. ZIP metadata timestamps can differ.
- Current extended parity suite EXIT 0; current mode audit EXIT 0; current HF10 main gate EXIT 0 (six programs); responsive main gate EXIT 0 (948 assertions, plus 80 resolution cases). Final locale smoke and precision checks passed in en-US, de-DE and ar-SA. The locale test covers selected numeric and commercial routes, not exhaustive localization.
- Final synthetic touch checks: 27,312/27,312 key hits, 120 view scenarios; 30/30 rotation-pointer workflows, 42/42 stateful rotation, 30/30 large-touch workflows with 2,376 revealed touch targets. The resolution log covers scales from 1.00 to 2.50, including compact, portrait and high-resolution windows. There are 203 current extended-suite screenshots plus responsive captures.
- Windows setup and Windows portable were built with the same frozen JAR: each of 325/325 extracted files matches the Windows app image, including the runtime and the notices. Linux bundled and system-Java .deb/portable packages were built and extracted; native launcher self-test and non-root install/upgrade/uninstall checks exited 0. The amd64 Debian package advertises libc6 >= 2.17 plus desktop libraries. Native Windows installation and target Linux package-manager installation remain unverified.
- Historical original test pair: 93 programs, previous 58 zero exits, final 42 zero exits with the original unchanged assertions, 16 changed-expectation discrepancies and 35 both-version nonzero exits. All 16 current-source equivalents were rerun against this final frozen JAR and passed, including 29,932 assertions in the exhaustive catalog and MathIO audit. See the separate Historical Compatibility report for explanations and the raw matrix. No all-tests-perfect claim is made.

### Practical quality assessment

High confidence in the tested mathematical results, current calculator entry and replay routes, documented mode examples, and the rendered Swing fit/large-key interactions. Good confidence in desktop portability from the runnable JAR, reproducible source and verified packages. Physical-device comparison and native Windows/legacy-device certification remain lower confidence until measured. The current build is suitable for a release candidate and user testing; do not label it a complete hardware-equivalent emulator. For a next patch, prioritize any differences reproduced on actual CW/ES/DJ/MJ devices, real Windows 10/11 install and high-DPI/touch/rotation tests, then legacy Windows testing if useful. The separate Advanced backlog is not a blocker for physical-profile fidelity.

See the bundled evidence logs, screenshots, historical comparison matrix, change inventory and SHA-256 manifest for exact results.
