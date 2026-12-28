# Validation and remaining limitations — v4.26.23

## Verified local release evidence (24 December 2026)

| Check | Result |
|---|---|
| Independent mathematical/domain comparisons staged across distinct reference corpora | 177,452 |
| Synthetic keypad-hit assertions | 27,312/27,312 across 120 view scenarios |
| Resolution/scale render checks | 80/80 |
| Large-key workflows and revealed targets | 30/30; 2,376 targets |
| Rotation-pointer / stateful scientific-mode simulations | 30/30; 42/42 |
| Current extended, mode, HF10 and responsive regression gates | Passed on the Linux audit environment |
| Clean extracted source rebuild (original frozen code) | 466/466 non-directory JAR member hashes matched |
| Windows setup and portable payload checks | 325/325 file hashes matched each; not a native installation |
| Linux | Native launcher self-test, package extraction, non-root install/upgrade/uninstall and data preservation passed |

The comparison totals are staged reference comparisons, not a percentage of all possible inputs or of physical-calculator parity. Original historical test programs were also paired: 58/93 passed on v4.26.22 versus 42/93 on v4.26.23 using unchanged historical assertions. Sixteen changed expectations were investigated, and all 16 recompiled current-source equivalents passed; 35 older programs failed on both versions. Native-only and obsolete historical cases are not counted as current passes. See the [original detailed audit](AUDIT_4.26.23.md) and [historical compatibility analysis](HISTORICAL_COMPATIBILITY_4.26.23.md); the raw evidence remains in the publication bundle.

The frozen application JAR SHA-256 is `691d3d00ae12a6b85ee351a7c6c185d044105b947268276a9bc216468ed43327`. The documentation-only publication refresh does not modify this JAR, the original software source or any installer bytes. See [release asset checksums](RELEASE_ASSETS_SHA256SUMS.txt).

## Hosted GitHub CI status (28 December 2026)

The [v4.26.23 build run](https://github.com/hamzaa378/ArcMath-Windows/actions/runs/52299513095) for commit `2461f15` completed: Ubuntu build/regressions succeeded; the Windows job exited with code 1 in **HF10 headless verification**. The exact failing assertion/log is not accessible in the signed-out job view. The previous release run also failed this Windows step. This is an unresolved hosted Windows verification gap, not evidence of a specific calculation failure or proof that the installer cannot run. CI has also reported action-version deprecation warnings; those are separate from the failure. The installer workflow is configured but its native results have not been established.

Do not present a passing Windows CI badge or claim native Windows compatibility until the owner retrieves the failing log, the cause is addressed, and hosted/native checks actually pass. The checked-in documentation now reflects that distinction. The original package remains an independently verified release candidate, suitable for informed testing.

## Known scope limits

- Physical-style calculator behavior follows published references where tested; exact firmware memory encoding, proprietary RNG, QR payloads, rare last-digit display choices and physical key timing remain unverified.
- Advanced mode contains 17 ready features, 7 limited features and 16 not-ported task labels in the audited task browser.
- Touch, high-DPI and resize were tested on synthetic Swing events/renders. Real Windows touch drivers and auto-rotation sensors require physical hardware.
- Windows 10/11 x64 are primary targets; Windows 7 SP1/8.1 are best-effort only. Linux package-manager installation on every supported distribution has not been tested.
- The optional JavaFX adapter is not the tested default application.

For installation and compatibility details, see [INSTALLERS.md](INSTALLERS.md). For a user-reported discrepancy, record the exact workflow, expected output/reference and reproducible actual result before opening another development cycle.
