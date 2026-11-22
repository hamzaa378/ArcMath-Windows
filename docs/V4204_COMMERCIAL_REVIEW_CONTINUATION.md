# NovaCalc Android v4.20.4 — commercial review and continued calculation fidelity

## Scope

- **DJ-120D and MJ-12D only.** No ES/CW/Enhanced calculation, key, drawing or navigation source changes.
- Fix continuing an already finalized calculation with a new operator: the previously recorded answer is reused, without an artificial duplicate operand added to the 150-step ledger.
- Fix the top LCD step counter: once a calculation has been finalized, show the result's actual step number, not the next pending step number. When entering a continuation, the next step number appears.
- Preserve the original 150-step ceiling: first 150 steps remain reviewable, further steps are counted but cannot be reviewed, and correction is blocked when beyond the documented limit.
- Verify that a review correction made to an early operand propagates to *every* later finalized total, with Grand Total adjusted by the delta of the corrected finals. Invalid division-by-zero correction is rolled back without altering GT or steps.
- Repair replay of consecutive `=` results after a review correction. Previously `2 + 3 = =` correctly displayed `5`, then `8`, but correcting the first operand from `2` to `4` incorrectly yielded `7` twice. The corrected ledger now yields `7`, then `10`, including both revised GT contributions. The same calculation applies to repeated multiplication.
- Source version bumped to `4.20.4` (`versionCode 42004`).

## Reference basis

- [Casio DJ-120D official manual](https://www.casio.com/content/dam/casio/global/support/manuals/calculators/pdf/004-en/d/DJ-120D_JJ-120D_MJ-100D_MJ-120D_WB_EN.pdf): about calculation steps, finalizing, first 150 steps, correcting calculation.
- [Casio MJ-12D user guide, p. 2](https://www.manualslib.com/manual/2237129/Casio-Mj-12d.html?page=2): adding steps to the end, no insertion inside calculation, CORRECT and result/step indicators.

## New test

`engine-tests/V4204CommercialContinuationAndCorrectionTest.java` checks both models: completion (`20+10=30`), continuation (`+5=35`), exactly five review steps, first and last results, GT sum, corrected operand, operator correction, division-by-zero rollback, repeated equals with `+` and `×` and reconciled GT, snapshot round-trip, 150-step ceiling and GO TO model isolation. **94 assertions** pass. Registered in Bash and Windows test runners.

## Verification limits

Java and Android API-stub compilation/tests are not equivalent to a successful Android SDK Gradle APK build. An actual native Android build, installation on phones, and comparison against a real DJ-120D and MJ-12D remain required; do not label physical parity certified. Rapid human key presses, Android orientation/sizing, and regional display formatting are not yet experimentally verified on hardware.

## Verification record (this source revision)

- All 6 commercial engine test classes passed in a fresh targeted run; included 102 manual/edge assertions, 25,000 deterministic key actions, 79 parity assertions, 66 rear reset assertions, 76 display assertions, **94 new continuation assertions**.
- All 5 commercial UI test classes passed following a fresh Android-signature stub compilation: 17, 25, 13, 14, and 26 assertions.
- The inherited mathematical test script passed completely before the repeated-equals fix was added. A subsequent full run after that fix was interrupted at the final commercial test; that final test passed in a separate fresh run.
- The inherited UI test script passed all checks through the v4.20.2 commercial UI test and reached its last test, but the command was interrupted by the execution limit. That last v4.20.3 UI test passed separately in the same source revision. **Do not describe the interrupted full scripts as complete passes.**
- Source Java compiled against Android API signature stubs. This does not verify Android Studio/Gradle APK compilation or runtime behavior.
