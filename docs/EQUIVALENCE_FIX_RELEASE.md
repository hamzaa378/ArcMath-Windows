# Desktop Equivalence Update

This update follows the three equivalence audits of the consolidated v4.26.19
desktop release. The application version in the JAR name remains v4.26.19 for
launcher compatibility. The new source release is separate; the earlier GitHub
ZIP and any external repository were not changed.

## What changed

| Area | Changes |
| --- | --- |
| Numerical correctness | Normal CD uses the numerically stable tail for far intervals. Inverse Normal uses the same stable tail instead of a rounded CDF. Centered and scaled regression avoids false singular fits on shifted observations. Binomial CD uses a probability recurrence rather than repeating the log-binomial product for every term. |
| VARIABLE / Store | Restored Store/Edit in CW Calculate; restored scalar Store in Distribution scalar/list results, Ratio, Equation coefficients/answers, Matrix/Vector highlighted cells, and Math Box's relative-frequency column. The CW Solver equation screen can edit a variable without losing the draft. Whole-register Matrix/Vector copying remains separate under TOOLS. |
| Table and functions | Kept the ES TABLE function heading consistent as f(X)=. Too many rows now produce the model-specific error (CW Range ERROR; ES Insufficient MEM Error). Composite Table results wait for Recalculate. Definitions with singularities away from the evaluation point are accepted and circularity is reported at evaluation. |
| Equation, Complex and FORMAT | Equation provides rectangular/polar conversion on non-real roots and natural fractions for quadratic vertex coordinates. Solver keeps the equation, root and residual on one LCD. CW ENG Notation enters exponent shifting; it no longer substitutes an SI prefix. The documented 2∠45 example uses exact radicals; CW Complex decimal output separates components into two rows. |
| Spreadsheet and Vector | Spreadsheet cells show evaluated formula values; formula text remains separately available in the edit box. The Unit Vector reference displays decimal components. |
| Math Box | Fresh Dice Roll parameters use the documented opening reference. BACK returns from the results grid to Result Type. Relative-frequency values can be stored. |
| ES and business calculator | The ES scalar editor enforces the 99-byte limit for the audited physical input sequence. The DJ-120D floating display matches the guide's final-digit truncation for 5÷3, and a 13-digit overflow keeps the E indicator separate from the scaled numeric field. |
| Power | The desktop CW and ES launchers now schedule automatic power-off using their documented defaults and the CW selector. DJ-120D powers down its display after inactivity; AC wakes it. Stored variables and Ans are not cleared by power-off. |

## Run and verify

Use a full JDK 17+ and Python 3. From the repository root:

```bash
bash scripts/build_desktop.sh
python3 scripts/test_mode_audit.py
python3 scripts/test_hf10.py
```

On Windows, use `powershell.exe -NoProfile -ExecutionPolicy Bypass -File .\scripts\build_desktop.ps1`
instead of the Bash build. From the portable Windows ZIP, extract everything
and run `Start_ArcMath.bat`. The launcher uses an isolated portable state folder.

The targeted audit includes 22 new regressions, covers all five profiles via
the existing suites, and tests both LCD state and underlying stored results.
The independent replay filled all eight Statistics layouts (559 rows). The
normal CDF and inverse-normal numerical replay matched the independent oracle
at the comparison tolerances across all 474 Normal CD/Inverse Normal sample
cases. In the same Linux Swing benchmark, a 45-row Binomial CD List with
N=10,000 took 4–14 ms after the change, down from 6.7–7.9 seconds in the audit.
These times describe that benchmark, not a native Windows or hardware speed claim.

Verification was on actual Swing components in headless Linux, including
offscreen keypad events, rendered LCDs, and automated power-off callbacks.
A native Windows run, a physical calculator, all firmware-specific token
counts, and exact LCD/firmware parity were not independently verified. Historic
diagnostic suites may still encode Android-era menu expectations; the current
release targets documented behavior rather than rewriting historical evidence.

## Reference guides

- [CW Equation and Solver](https://support.casio.com/global/en/calc/manual/fx-570CW_991CW_en/using_calculator_apps/equation_calculations.html)
- [CW Variables and Ans](https://support.casio.com/global/en/calc/manual/fx-570CW_991CW_en/basic_calculations/using_memory_functions.html)
- [CW Distribution](https://support.casio.com/global/en/calc/manual/fx-570CW_991CW_en/using_calculator_apps/distribution_calculations.html)
- [CW Table](https://support.casio.com/global/en/calc/manual/fx-570CW_991CW_en/using_calculator_apps/creating_a_number_table.html)
- [CW Math Box](https://support.casio.com/global/en/calc/manual/fx-570CW_991CW_en/using_calculator_apps/using_math_box.html)
- [ES PLUS input rules](https://support.casio.com/global/en/calc/manual/fx-570ESPLUS_991ESPLUS_en/inputting_expressions_values/basic_input_rules.html)
- [DJ-120D user guide](https://www.casio.com/content/dam/casio/global/support/manuals/calculators/pdf/004-en/d/DJ-120D_JJ-120D_MJ-100D_MJ-120D_WB_EN.pdf)

ArcMath Studio is not an official Casio product. No new repository license was added.
