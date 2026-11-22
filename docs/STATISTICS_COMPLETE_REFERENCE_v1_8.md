# NovaCalc v1.8 — Complete Statistics Function Guide and Coverage

NovaCalc offers **two separate physical-inspired statistics profiles**, not one shared STAT menu. The fx-991ES (original model) and fx-991CW have different capabilities. Their official manuals are the primary references:

- Original fx-991ES: https://support.casio.com/pdf/004/fx-115ES_991ES_E.pdf
- fx-991CW: https://support.casio.com/en/manual/004/fx-570CW_991CW_EN.pdf
- fx-991CW online Statistics guide: https://support.casio.com/global/en/calc/manual/fx-991CW%2BUK_en/using_calculator_apps/statistical_calculations.html

## Where the new Q1, Med, Q3 functions are

**CW profile**: Launch app → select `fx-991CW` → `HOME` → `Statistics` → `1-Variable` → use arrows to populate the `x` column, pressing `EXE` to commit each value → `TOOLS` → `1-Var Results` → scroll using `↑/↓`. The results include `min(x)`, `Q1`, `Med`, `Q3`, and `max(x)`. Alternatively, inside Statistics open `CATALOG` → `Statistics` → `Min/Max/Quartile` and choose an individual value.

**ES profile**: `MODE` → `STAT` → `1-VAR`. Enter data in the table. `SHIFT` → `1 (STAT)` → `6 MinMax` provides `minX` and `maxX`. **The original fx-991ES manual does not list Q1, median or Q3 in STAT > MinMax**; adding them to the original ES firmware-style menu would be inaccurate. They remain accessible in the CW profile, rather than being misrepresented as physical ES keys.

**Example (CW 1-Variable):** Enter `1, 2, 3, 4, 5` as separate table rows, not as a comma-separated expression. NovaCalc displays `Q1 = 1.5`, `Med = 3`, `Q3 = 4.5`. This uses the *median-of-halves excluding the median for odd n* convention. Some other statistical packages use interpolated percentiles and may return different Q1/Q3 results.

**Frequency example:** Enable the `Freq` column from `TOOLS` (this clears existing observations as on CW). Enter `x=1, Freq=1; x=2, Freq=2; x=3, Freq=3`. Expanded data would be `[1,2,2,3,3,3]`. NovaCalc returns `Q1=2`, `Med=2.5`, `Q3=3`. The algorithm uses sorted weighted ranks without expanding an enormous observation array.

## Implemented descriptive/statistical values

| Operation | CW 1-variable | CW 2-variable | ES profile | Notes |
|---|---|---|---|---|
| n, Σx, Σx², x̄ | Yes | Yes | Yes | Frequencies are honored |
| Σy, Σy², Σxy | No (not applicable) | Yes | Yes in paired STAT | Paired only |
| Σx³, Σx²y, Σx⁴ | No (not applicable) | Yes | Yes in paired STAT | CW CATALOG uses paired context |
| Population variance σ²x and σ²y | Yes (x) | Yes (x/y) | Computed, menu differs | σ² = weighted squared deviation / n |
| Sample variance s²x and s²y | Yes (x) | Yes (x/y) | Computed, menu differs | Denominator n−1; undefined when n=1 |
| Population/sample SD σx, sx, σy, sy | Yes (x) | Yes (x/y) | Yes | Uses the matching variance definition |
| min(x), max(x) | Yes | Yes | Yes | Zero-frequency rows ignored |
| min(y), max(y) | No (not applicable) | Yes | Yes in paired STAT | |
| Q1, Med, Q3 | Yes | Not applicable | **Not native to original ES** | Weighted order statistic, CW-only menus |
| Normal P(t), Q(t), R(t) | Yes, keypad form | Not offered in CW paired | Yes via STAT Distr | Normal distribution routines shared |
| Standardized t / z-score | Yes | Not offered | Numeric engine available | Requires population σx > 0 |
| Linear, quadratic, log, exponential, ab^x, power, inverse regression | N/A | Yes | Yes | Weighted fitting and result pages |
| Regression a, b, c, r | N/A | Yes where applicable | Yes | r not defined for quadratic regression |
| Predicted ŷ from x and x̂ from y | N/A | Yes (including up to two quadratic x roots) | Yes, via Reg helper | Domain errors for invalid inverse predictions |
| Row insertion/deletion, column sorting, frequency toggle | Yes | Yes | Row edits/frequency | CW Sort sorts entire paired rows |

## Statistical calculations implemented mathematically

With `Freq` on, each row contains a value xᵢ and frequency fᵢ, which must be an integer from 0 to 1,000,000. Total `n = Σfᵢ`; mean `x̄ = Σ(fᵢxᵢ)/n`. Population variance is `Σ fᵢ(xᵢ − x̄)²/n` and sample variance divides by `n−1`. Zero-frequency rows do not influence either the mean, quartiles or min/max. Quartiles follow the lower/upper-half medians; weighted ranks are evaluated directly, without materializing fᵢ copies of xᵢ.

On CW Statistics → `TOOLS`, commands are separated for 1-variable and 2-variable data. `Sort...` offers ascending/descending choices by x, y or Freq as available. To estimate from a fitted regression, open paired Statistics → `TOOLS` → `Predict ŷ / x̂...`, choose your operation, and enter the independent/dependent value using the physical-style keypad. `CATALOG` → `Statistics` also provides individual statistics and regression results.

The CALCULATOR LCD shows a scrollable results list (up/down keys). The numbers and underlying menu hierarchy are implemented, but exact original Casio screen typography, pagination, every edit shortcut and numerical rounding remain a separate firmware/device comparison task.

## Edge cases and domain behavior

- No nonzero-frequency sample: error, not silently 0.
- n=1: sample standard deviation and sample variance are undefined (NaN in the calculation model).
- Same values in every row: Q1=Med=Q3=value; correlation/regression cannot be uniquely determined if no x spread.
- Paired dataset: Q1/Med/Q3 are not shown as paired-statistics commands.
- Sort acts on full observation rows, keeping associated x, y and frequency values together.
- Statistical regressions are floating-point; very ill-conditioned datasets and round-off-sensitive cases may differ from a physical calculator.
- CW quartile convention has explicit regression tests, but an exhaustive direct comparison with original physical-firmware outputs is still outstanding.

## Tested fixtures (source-level)

- 5 observations `1..5`: Q1=1.5, Med=3, Q3=4.5
- 8 observations `1..8`: Q1=2.5, Med=4.5, Q3=6.5
- Weighted 1×1, 2×2, 3×3: Q1=2, Med=2.5, Q3=3
- Two rows with frequency 1,000,000 each: weighted quartiles computed without expanding to 2,000,000 elements
- All seven regression forms: forward ŷ and inverse x̂ tests, including two real quadratic roots

See `docs/REMAINING_GAPS_AND_REASONS_v1_8.md` for gaps and reasons, and `docs/VERIFICATION_v1_8.md` for verification limits.
