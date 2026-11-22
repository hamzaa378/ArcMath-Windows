# v1.7 coverage note

The inventory below was written for earlier releases. The v1.7 physical-editor/register additions are described in `USER_GUIDE_v1_7.md`; complete differences and current verification limits are in `REAL_CALCULATOR_DIFFERENCES_v1_7.md`. This inventory is not certification of a 100% fx-991ES/CW clone.

---

# Function-by-function reference


## COMP / controls

### Addition + — Implemented

Tap the + key.

Example: `2+3` → 5.

### Subtraction − — Implemented

Tap −.

Example: `9−4` → 5.

### Multiplication × — Implemented

Tap ×.

Example: `6×7` → 42.

### Division ÷ — Implemented

Tap ÷.

Example: `10÷4` → 2.5.

### Parentheses ( ) — Implemented

Use parentheses to group operations.

Example: `(2+3)×4` → 20.

### Unary negative (−) — Implemented

Tap (−) before the negative number.

Example: `(-2)^2` → 4.

### Percentage % — Implemented

Use ES SHIFT+log□ (function catalog) → % percent, or CW CATALOG → % percent.

Example: `200*10%` → 20.

Note: Do not use SHIFT+÷ in the ES profile: that now inserts ncr( like the physical shortcut.

### Square x² — Implemented

Enter a value then tap x².

Example: `5^2` → 25.

### Cube x³ — Implemented

SHIFT then x².

Example: `3^3` → 27.

### Reciprocal x⁻¹ — Implemented

Enter a value then x⁻¹.

Example: `4^(-1)` → 0.25.

### Arbitrary power xʸ — Implemented

Enter a base, tap xʸ, then exponent.

Example: `2^10` → 1024.

### Square root √ — Implemented

Tap √, number, then ).

Example: `sqrt(49)` → 7.

### Cube root ∛ — Implemented

SHIFT then √, enter x, then ).

Example: `cbrt(-8)` → -2.

### Nth root — Implemented

SHIFT then xʸ, enter root(value,index).

Example: `root(81,4)` → 3.

### Factorial ! — Implemented

Enter integer then x! key.

Example: `5!` → 120.

### Scientific notation ×10ˣ — Implemented

Tap ×10ˣ between mantissa and exponent.

Example: `2E3` → 2000.

### Pi π — Implemented

ES: SHIFT + ×10ˣ. CW: SHIFT + 7.

Example: `2π` → 6.283185307.

### Euler number e — Implemented

FUNCTIONS → e enters exp(1).

Example: `exp(1)` → 2.718281828.

### Absolute value abs — Implemented

FUNCTIONS → abs(x).

Example: `abs(-7)` → 7.

### Fractional part frac — Implemented

FUNCTIONS → frac(x).

Example: `frac(2.75)` → 0.75.

### Round (nearest integer) — Implemented

FUNCTIONS → round(x).

Example: `round(2.7)` → 3.

### Floor — Implemented

FUNCTIONS → floor(x).

Example: `floor(-1.2)` → -2.

### Ceiling — Implemented

FUNCTIONS → ceil(x).

Example: `ceil(-1.2)` → -1.

### Sign — Implemented

FUNCTIONS → sign(x).

Example: `sign(-7)` → -1.

### Truncation — Implemented

FUNCTIONS → trunc(x).

Example: `trunc(2.9)` → 2.

### nCr — Implemented

ES SHIFT+÷ inserts ncr(; enter n, comma, r, and close ). Or choose nCr in the function catalog.

Example: `ncr(5,2)` → 10.

Note: Combination of n objects taken r at a time.

### nPr — Implemented

ES SHIFT+× inserts npr(; enter n, comma, r, and close ). Or choose nPr in the function catalog.

Example: `npr(5,2)` → 20.

Note: Permutation count.

### GCD — Implemented

FUNCTIONS → gcd(a,b).

Example: `gcd(12,18)` → 6.

### LCM — Implemented

FUNCTIONS → lcm(a,b).

Example: `lcm(12,18)` → 36.

### Remainder mod — Implemented

FUNCTIONS → mod(a,b).

Example: `mod(17,5)` → 2.

### Min / Max — Implemented

FUNCTIONS → min(a,b) or max(a,b).

Example: `max(3,7)` → 7.

### Random real [0,1) — Implemented

FUNCTIONS → rand.

Example: `rand` → varies.

### Repeated calculations — Implemented

Tap = on different expressions; answers stored as Ans.

Example: `2+3` → 5.

### Ans memory — Implemented

Tap Ans to insert last computed value.

Example: `ans×2` → previous answer × 2.

### Variable memories A–F, X, Y — Implemented

ES: compute a value, SHIFT → RCL (STO), then its red-letter key. RCL then the red-letter key displays its value. CW uses VARIABLE or SHIFT-number shortcuts.

Example: `A×2` → twice A.

Note: Direct red-key STO/RCL and CW nine-variable memory list are enabled; A–F/x/y share persistent app registers.

### Independent memory M — Implemented

M+ adds last answer; SHIFT + M+ subtracts; RCL recalls.

Example: `M+` → M updated.

### Memory preservation — Implemented

Variables, Ans and angle unit persist in app preferences.

Example: `close and reopen` → saved.

### Memory clear — Implemented

SHIFT MODE → Clear all memory.

Example: `reset` → zero.

### Replay history — Partial

Use ↑ and ↓ after calculating to browse recent expressions.

Example: `↑` → previous expression.

Note: History is session-only; lacks original multi-replay editing semantics.

### Insert/delete at cursor — Implemented

Use ◀/▶ and DEL; SHIFT+DEL toggles overwrite/insert.

Example: `12→left→DEL` → editing.

### SHIFT alternate keys — Implemented

Tap SHIFT then an in-key gold alternate legend.

Example: `SHIFT + sin` → asin(.

### ALPHA symbols — Implemented

ES ONLY: ALPHA then a red-letter key; for A use ALPHA + (-), for D use ALPHA + sin. CW has VARIABLE rather than an ALPHA key.

Example: `ES: ALPHA + (-)` → A memory variable entered.

Note: ES alpha-letter legends and inserted tokens are tested.

### AC clear — Implemented

Tap AC to clear expression.

Example: `AC` → 0.

### ON / OFF — Implemented

Tap ON; SHIFT+AC to power off.

Example: `SHIFT+AC` → screen off.

### SETUP angle — Implemented

ES: SHIFT MODE 3=Deg, 4=Rad, 5=Grad. CW: SETTINGS > Calc Settings > Angle Unit.

Example: `DEG` → degree trig.

Note: Distinct ES and CW settings menus.

### Degree angle — Implemented

SETUP → DEG.

Example: `sin(30)` → 0.5.

### Radian angle — Implemented

SETUP → RAD.

Example: `sin(π/2)` → 1.

### Grad angle — Implemented

SETUP → GRAD.

Example: `sin(100)` → 1.

### FIX display — Implemented

ES: SHIFT MODE 6 then a decimal digit. CW: SETTINGS > Calc Settings > Number Format > Fix then digit.

Example: `π, Fix4` → 3.1416.

Note: Persistent result formatting; no claim of full natural output parity.

### SCI display — Implemented

ES: SHIFT MODE 7 then digit (0 gives ten digits). CW: SETTINGS > Calc Settings > Number Format > Sci then digit.

Example: `1e20` → 1e20.

Note: Display-only scientific formatting.

### NORM display — Implemented

ES: SHIFT MODE 8 then 1/2. CW: SETTINGS > Calc Settings > Number Format > Norm then 1/2.

Example: `1/3` → 0.3333333333.

Note: Persistent output display setting.

### ENG format — Implemented

Tap ENG after real result.

Example: `123456 ENG` → 123.456×10^3.

### S⇔D rational output — Partial

Tap S⇔D after real result.

Example: `0.5 S⇔D` → 1/2.

Note: Shows best rational approximation with denominator ≤10000; not exact surd/fraction algebra.

### Natural textbook fraction entry — Missing

Stacked fractions with template navigation.

Example: `1/2` → vertical fraction.

Note: Plain text expression LCD is implemented, not two-dimensional MathIO editing.

### Multi-statement command : — Implemented

SHIFT+Ans inserts : or use FUNCTIONS. Enter 2+3:ans*2 and tap =.

Example: `2+3:4+5` → two outputs.

Note: Up to 20 top-level statements; Ans chains within the evaluation.

### Expression error messages — Implemented

Invalid input and division by zero produce an error.

Example: `1÷0` → Math ERROR.

### Sexagesimal ° ′ ″ — Implemented

Tap °′″ to convert decimal degrees to DMS and back.

Example: `12.5` → 12°30′0″.

### Decimal ↔ degrees radians — Implemented

FUNCTIONS → angledeg(x), anglerad(x) or anglegrad(x); or postfix ° to force a degree value.

Example: `RAD ↔ DEG` → uses SETUP.

Note: Converts source angle to the active DEG/RAD/GRAD setting.

### Polar coordinates Pol — Implemented

FUNCTIONS → Polar / rectangular → pol.

Example: `(3,4)` → r=5, θ=53.13°.

### Rectangular coordinates Rec — Implemented

FUNCTIONS → Polar / rectangular → rec.

Example: `(5,53.13°)` → x≈3,y≈4.

### Angle degree postfix ° — Implemented

Use a degree value inside a RAD calculation.

Example: `sin(30°), RAD` → 0.5.

Note: Angles are converted to the selected calculation unit.

### Persistent decimal/scientific display preferences — Implemented

Choose FIX / SCI / NORM1 / NORM2 in SETUP.

Example: `π FIX4` → 3.1416.

Note: Display-only rounding; not exact decimal arithmetic.

### Ans chain across statements — Implemented

SHIFT+Ans creates : and Ans refers to previous statement output.

Example: `2+3:ans*2` → 5 then 10.

Note: Up to 20 statements.


## Scientific / calculus

### sin, cos, tan — Implemented

Tap respective key; close ).

Example: `sin(30)` → 0.5.

### asin, acos, atan — Implemented

SHIFT then sin/cos/tan; inverse trig label visible inside each key.

Example: `asin(0.5)` → 30°.

### sinh, cosh, tanh — Implemented

Tap hyp, then sin/cos/tan.

Example: `sinh(1)` → 1.17520119.

### asinh, acosh, atanh — Implemented

Tap hyp, SHIFT, then sin/cos/tan.

Example: `asinh(1)` → 0.88137359.

### log10 — Implemented

Tap log, enter value, then ).

Example: `log(100)` → 2.

### natural log — Implemented

Tap ln.

Example: `ln(exp(1))` → 1.

### exponential eˣ — Implemented

SHIFT then ln, enter x, close ).

Example: `exp(2)` → 7.389056099.

### 10ˣ — Implemented

SHIFT then log, enter x, close ).

Example: `10^(3)` → 1000.

### Log to arbitrary base — Implemented

FUNCTIONS → logb(value,base); enter comma using SHIFT+).

Example: `logb(32,2)` → 5.

### Base-two logarithm — Implemented

FUNCTIONS → logtwo(x).

Example: `logtwo(8)` → 3.

### Power of negative number — Implemented

Wrap negative base in parentheses when required.

Example: `(-2)^3` → -8.

### Numeric differentiation — Implemented

Tap d/dx, enter f(x) and evaluation point.

Example: `d/dx x^3 at 2` → ≈12.

Note: Fourth-order finite difference; not symbolic differentiation.

### Numerical integration — Implemented

Tap ∫, enter f(x) and bounds.

Example: `∫ x² from 0 to 3` → ≈9.

Note: Composite Simpson method with 2048 slices; discontinuities are not guaranteed safe.

### Discrete sum Σ — Implemented

SHIFT then ∫; enter f(x), start and end integers.

Example: `Σ x² from 1 to 5` → 55.

### CALC substitution — Implemented

Tap CALC and enter expression and X.

Example: `x²+1, x=2` → 5.

### SOLVE numerical root — Implemented

SHIFT+CALC and enter f(x)=0 with initial guess.

Example: `x²−2, x0=1` → ≈1.41421356.

Note: Newton method may not converge for all guesses.

### Equation exact symbolic result — Partial

EQN → Exact quadratic roots; enter integer coefficients a,b,c.

Example: `x²−2=0` → ±√2.

Note: Quadratic equations with bounded integer coefficients only. No general symbolic CAS.


## CMPLX

### Complex arithmetic — Implemented

MODE→CMPLX; enter i with ENG; use +,−,×,÷.

Example: `(3+2i)×(1−i)` → 5−i.

### Complex powers — Implemented

Use xʸ in CMPLX.

Example: `(1+i)^2` → 2i.

### Complex roots — Implemented

Use sqrt and power.

Example: `sqrt(-1)` → i.

### Imaginary unit i — Implemented

MODE→CMPLX then ENG, or FUNCTIONS→i.

Example: `3+4i` → 3+4i.

### Complex conjugate — Implemented

FUNCTIONS→conj(z).

Example: `conj(2+3i)` → 2−3i.

### Complex magnitude — Implemented

FUNCTIONS→abs(z).

Example: `abs(3+4i)` → 5.

### Complex argument — Implemented

FUNCTIONS→arg(z); depends on DEG/RAD/GRAD.

Example: `arg(1+i)` → 45 (DEG).

### Real part — Implemented

FUNCTIONS→re(z).

Example: `re(2+3i)` → 2.

### Imaginary part — Implemented

FUNCTIONS→im(z).

Example: `im(2+3i)` → 3.

### Rectangular→polar — Implemented

FUNCTIONS→Polar/rectangular→pol.

Example: `3,4` → 5, 53.13°.

### Polar→rectangular — Implemented

FUNCTIONS→Polar/rectangular→rec.

Example: `r=5, θ=53.13°` → x≈3,y≈4.

### Polar notation ∠ in expression — Implemented

SHIFT+ENG inserts ∠; enter 2∠30 in DEG. Or FUNCTIONS → pol(r,theta).

Example: `2∠30` → 1.732+i.

Note: Negative polar magnitudes are rejected; result is stored in rectangular complex form.

### pol(r,theta) direct entry — Implemented

FUNCTIONS → pol(r,theta), e.g. pol(2,30) in DEG.

Example: `pol(2,30)` → √3 + i (approximately).

Note: Angle uses current unit.

### rect(x,y) complex constructor — Implemented

FUNCTIONS → rect(x,y).

Example: `rect(3,4)` → 3+4i.

Note: Rectangular real and imaginary inputs.


## EQN

### 2-variable linear system — Implemented

MODE→EQN→2 variables; each line a,b,c for ax+by=c.

Example: `2,1,5 / 1,-1,1` → x=2,y=1.

### 3-variable linear system — Implemented

MODE→EQN→3 variables; input a,b,c,d each line.

Example: `identity rows` → known RHS values.

### 4-variable linear system — Extra

MODE→EQN→4 variables.

Example: `identity 4×4` → unique solution.

Note: Original fx-991ES lists 2/3 variables; 4 added here.

### No solution detection — Implemented

EQN classifies inconsistent systems.

Example: `x+y=2,2x+2y=5` → no solution.

### Infinite solution detection — Implemented

EQN classifies dependent systems.

Example: `x+y=2,2x+2y=4` → infinite solutions.

### Quadratic polynomial — Implemented

MODE→EQN→quadratic; coefficients a,b,c.

Example: `1,-3,2` → 1,2.

### Cubic polynomial — Implemented

MODE→EQN→cubic; coefficients a,b,c,d.

Example: `1,-6,11,-6` → 1,2,3.

### Quartic polynomial — Extra

MODE→EQN→quartic; five coefficients.

Example: `1,0,-5,0,4` → -2,-1,1,2.

Note: Quartics extend the original fx-991ES modes.

### Complex polynomial roots — Implemented

EQN polynomial returns complex roots.

Example: `1,0,1` → −i,+i.

### Repeated roots — Partial

Repeated polynomial factors found where numeric GCD detects them.

Example: `(x−1)^4` → 1,1,1,1.

Note: Numerical conditioning can still affect near-repeated roots.

### Polynomial degree five and above — Partial

EQN → Polynomial degree 5, 6, 7 or 8; enter highest-power-first coefficients.

Example: `x^5−1` → five roots.

Note: Numerical roots only through degree 8. Higher degrees and ill-conditioned roots remain unsupported.

### Exact integer-coefficient quadratic — Partial

EQN → Exact quadratic roots; coefficients a,b,c.

Example: `1,0,-2` → x₁=√2, x₂=−√2.

Note: Exact for bounded integer-coefficient quadratics; not a general symbolic solver.

### Numerical polynomial degrees 5–8 — Extra

EQN → polynomial degree 5–8; coefficients highest degree first.

Example: `x^5−1` → five complex roots.

Note: Root-finding is numerical and may fail for ill-conditioned/repeated roots.


## MATRIX

### Matrix addition — Implemented

MODE→MATRIX→A+B; rows separated by semicolon.

Example: `A=1,2;3,4, B=2,0;1,2` → 3,2;4,6.

### Matrix subtraction — Implemented

MODE→MATRIX→A−B.

Example: `A−B` → −1,2;2,2.

### Matrix multiplication — Implemented

MODE→MATRIX→A×B.

Example: `A×B` → 4,4;10,8.

### Matrix determinant — Implemented

MODE→MATRIX→det(A); square only.

Example: `det(1,2;3,4)` → −2.

### Matrix inverse — Implemented

MODE→MATRIX→A⁻¹; square nonsingular.

Example: `inverse(1,2;3,4)` → −2,1;1.5,−0.5.

### Matrix transpose — Implemented

MODE→MATRIX→transpose(A).

Example: `Trn(1,2;3,4)` → 1,3;2,4.

### Matrix trace — Extra

MODE→MATRIX→trace(A).

Example: `trace(1,2;3,4)` → 5.

### Matrix rank — Extra

MODE→MATRIX→rank(A).

Example: `rank(1,2;2,4)` → 1.

### Scalar × matrix — Implemented

MODE→MATRIX→k×A.

Example: `2×[1,2;3,4]` → 2,4;6,8.

### Matrix power — Extra

MODE→MATRIX→A^n for integer 0–100.

Example: `A^2` → A×A.

### Matrix 1×1 to 5×5 — Extra

Matrix forms support up to 5 rows and columns.

Example: `5×5` → accepted.

Note: Physical original generally has stricter dimension limits.

### Named matrices MatA / MatB / MatC — Implemented

MATRIX → Store / edit MatA, MatB, or MatC. In an operation form type MatA or MatB instead of numeric entries.

Example: `MatA+MatB` → result.

Note: Three local persistent registers; expressions use MATRIX operation dialogs, not the normal COMP parser.

### Persistent Mat register encoding — Implemented

MATRIX → Store / edit MatA/B/C and View saved matrices.

Example: `MatA=1,2;3,4` → preserved after restart.

Note: Local device preferences, not cloud sync.


## VECTOR

### Vector addition — Implemented

MODE→VECTOR→A+B; comma separated.

Example: `(1,2,3)+(4,5,6)` → [5,7,9].

### Vector subtraction — Implemented

MODE→VECTOR→A−B.

Example: `(4,5,6)−(1,2,3)` → [3,3,3].

### Vector scalar multiplication — Implemented

MODE→VECTOR→k×A.

Example: `3×(1,2)` → [3,6].

### Vector dot product — Implemented

MODE→VECTOR→A·B.

Example: `(1,2,3)·(4,5,6)` → 32.

### Vector cross product — Implemented

MODE→VECTOR→A×B, requires 3D.

Example: `(1,0,0)×(0,1,0)` → [0,0,1].

### Vector magnitude — Implemented

MODE→VECTOR→Norm |A|.

Example: `|(3,4)|` → 5.

### Unit vector — Extra

MODE→VECTOR→unit A.

Example: `(3,4)` → [0.6,0.8].

### Angle between vectors — Implemented

MODE→VECTOR→Angle between A and B.

Example: `(1,0) and (0,1)` → 90°.

### Persistent VctA,VctB,VctC — Implemented

VECTOR → Store / edit VctA/VctB/VctC. Use these names as vector fields in operations.

Example: `VctA×VctB` → result.

Note: Three local persistent registers; VECTOR mode forms resolve names.

### Persistent Vct register encoding — Implemented

VECTOR → Store / edit VctA/B/C and View saved vectors.

Example: `VctA=3,4` → preserved after restart.

Note: Local device preferences, not cloud sync.


## STAT

### 1-variable count n — Implemented

ES MODE > 3 STAT or CW HOME > Statistics; select 1/2-variable type. Enter one value per LCD cell with arrows and =/EXE, then open ES SHIFT 1 or CW TOOLS results.

Example: `1,2,3` → 3.

### Sum Σx — Implemented

ES MODE > 3 STAT or CW HOME > Statistics; select 1/2-variable type. Enter one value per LCD cell with arrows and =/EXE, then open ES SHIFT 1 or CW TOOLS results.

Example: `1,2,3` → 6.

### Sum squares Σx² — Implemented

ES MODE > 3 STAT or CW HOME > Statistics; select 1/2-variable type. Enter one value per LCD cell with arrows and =/EXE, then open ES SHIFT 1 or CW TOOLS results.

Example: `1,2,3` → 14.

### Mean x̄ — Implemented

ES MODE > 3 STAT or CW HOME > Statistics; select 1/2-variable type. Enter one value per LCD cell with arrows and =/EXE, then open ES SHIFT 1 or CW TOOLS results.

Example: `1,2,3` → 2.

### Median — Extra

ES MODE > 3 STAT or CW HOME > Statistics; select 1/2-variable type. Enter one value per LCD cell with arrows and =/EXE, then open ES SHIFT 1 or CW TOOLS results.

Example: `1,2,3` → 2.

### Population std deviation σx — Implemented

ES MODE > 3 STAT or CW HOME > Statistics; select 1/2-variable type. Enter one value per LCD cell with arrows and =/EXE, then open ES SHIFT 1 or CW TOOLS results.

Example: `1,2,3` → ≈0.8165.

### Sample std deviation sx — Implemented

ES MODE > 3 STAT or CW HOME > Statistics; select 1/2-variable type. Enter one value per LCD cell with arrows and =/EXE, then open ES SHIFT 1 or CW TOOLS results.

Example: `1,2,3` → 1.

### Min / max — Implemented

ES MODE > 3 STAT or CW HOME > Statistics; select 1/2-variable type. Enter one value per LCD cell with arrows and =/EXE, then open ES SHIFT 1 or CW TOOLS results.

Example: `1,2,3` → 1 / 3.

### Linear regression — Implemented

ES MODE > 3 STAT or CW HOME > Statistics; select 1/2-variable type. Enter one value per LCD cell with arrows and =/EXE, then open ES SHIFT 1 or CW TOOLS results.

Example: `x=1,2,3; y=3,5,7` → y=1+2x.

### Correlation r — Implemented

ES MODE > 3 STAT or CW HOME > Statistics; select 1/2-variable type. Enter one value per LCD cell with arrows and =/EXE, then open ES SHIFT 1 or CW TOOLS results.

Example: `x=1,2,3; y=3,5,7` → r=1.

### Frequency STAT data — Implemented

Enable Freq in SETUP/SETTINGS or STAT TOOLS; edit x/Freq or x/y/Freq table cells and open results.

Example: `values 1,2,3 / freq 1,2,1` → mean=2.

### Quadratic regression — Implemented

ES MODE > 3 STAT or CW HOME > Statistics; select 1/2-variable type. Enter one value per LCD cell with arrows and =/EXE, then open ES SHIFT 1 or CW TOOLS results.

Example: `y=1+2x+3x²` → a=1,b=2,c=3.

### Log regression — Implemented

ES MODE > 3 STAT or CW HOME > Statistics; select 1/2-variable type. Enter one value per LCD cell with arrows and =/EXE, then open ES SHIFT 1 or CW TOOLS results.

Example: `y=1+2ln(x)` → a=1,b=2.

### Exponential regression eˣ — Implemented

ES MODE > 3 STAT or CW HOME > Statistics; select 1/2-variable type. Enter one value per LCD cell with arrows and =/EXE, then open ES SHIFT 1 or CW TOOLS results.

Example: `y=3 exp(0.5x)` → a=3,b=0.5.

### Exponential regression a·bˣ — Implemented

ES MODE > 3 STAT or CW HOME > Statistics; select 1/2-variable type. Enter one value per LCD cell with arrows and =/EXE, then open ES SHIFT 1 or CW TOOLS results.

Example: `y=2*3^x` → a=2,b=3.

### Power regression — Implemented

ES MODE > 3 STAT or CW HOME > Statistics; select 1/2-variable type. Enter one value per LCD cell with arrows and =/EXE, then open ES SHIFT 1 or CW TOOLS results.

Example: `y=2x^3` → a=2,b=3.

### Inverse regression — Implemented

ES MODE > 3 STAT or CW HOME > Statistics; select 1/2-variable type. Enter one value per LCD cell with arrows and =/EXE, then open ES SHIFT 1 or CW TOOLS results.

Example: `y=3+2/x` → a=3,b=2.

### Normal distribution P(t) — Implemented

MODE→STAT→Normal P/Q/R; left-tail Φ(t).

Example: `P(-1.96)` → ≈0.025.

### Normal distribution Q(t) — Implemented

MODE→STAT→Normal P/Q/R; signed area 0 to t.

Example: `Q(1)` → ≈0.341345.

### Normal distribution R(t) — Implemented

MODE→STAT→Normal P/Q/R; upper-tail 1−Φ(t).

Example: `R(1.96)` → ≈0.025.

### STAT standardize x▶t — Implemented

ES MODE > 3 STAT or CW HOME > Statistics; select 1/2-variable type. Enter one value per LCD cell with arrows and =/EXE, then open ES SHIFT 1 or CW TOOLS results.

Example: `(3−5)/2` → −1.

Note: Data-derived score is session-local; population standard deviation is used.

### Probability distributions BINOM/POISSON — Extra

ES MODE > 3 STAT or CW HOME > Statistics; select 1/2-variable type. Enter one value per LCD cell with arrows and =/EXE, then open ES SHIFT 1 or CW TOOLS results.

Example: `Binomial(5,0.5)` → probability.

Note: Additional function not on the original fx-991ES eight-mode model. Parameters are bounded; Poisson lambda ≤700.

### Binomial PMF and CDF — Extra

ES MODE > 3 STAT or CW HOME > Statistics; select 1/2-variable type. Enter one value per LCD cell with arrows and =/EXE, then open ES SHIFT 1 or CW TOOLS results.

Example: `n=5,k=2,p=.5` → PMF=.3125, CDF=.5.

Note: n≤10000; approximate floating point.

### Poisson PMF and CDF — Extra

ES MODE > 3 STAT or CW HOME > Statistics; select 1/2-variable type. Enter one value per LCD cell with arrows and =/EXE, then open ES SHIFT 1 or CW TOOLS results.

Example: `k=2,λ=3` → PMF≈.22404, CDF≈.42319.

Note: λ≤700; approximate floating point.

### LCD statistics table input — Implemented

ES MODE 3 or CW HOME Statistics; select type, enter per-cell x/y/frequency, use arrows/EXE and results.

Example: `x=1,2,3` → mean=2.

Note: Replaces comma-separated STAT input; weighted and regression calculations tested.


## BASE-N

### DEC→BIN — Implemented

MODE→BASE-N→convert, supply signed 32-bit decimal.

Example: `42` → 101010.

### DEC→OCT — Implemented

MODE→BASE-N→convert.

Example: `42` → 52.

### DEC→HEX — Implemented

MODE→BASE-N→convert.

Example: `255` → FF.

### BIN→DEC — Implemented

MODE→BASE-N→convert from base 2.

Example: `101010` → 42.

### OCT→DEC — Implemented

MODE→BASE-N→convert from base 8.

Example: `52` → 42.

### HEX→DEC — Implemented

MODE→BASE-N→convert from base 16.

Example: `FF` → 255.

### Bitwise AND — Implemented

MODE→BASE-N→bitwise, enter decimal A,B.

Example: `12 AND 10` → 8.

### Bitwise OR — Implemented

MODE→BASE-N→bitwise.

Example: `12 OR 10` → 14.

### Bitwise XOR — Implemented

MODE→BASE-N→bitwise.

Example: `12 XOR 10` → 6.

### Bitwise XNOR — Implemented

MODE→BASE-N→bitwise.

Example: `12 XNOR 10` → −7 for signed 32-bit.

### Bitwise NOT — Implemented

MODE→BASE-N→NOT/Neg.

Example: `NOT 1` → −2.

### Twos-complement negation — Implemented

MODE→BASE-N→NOT/Neg.

Example: `Neg 1` → −1.

### Direct base-n arithmetic — Implemented

BASE-N → Direct arithmetic; select BIN/OCT/DEC/HEX and enter e.g. FF+1.

Example: `FF+1` → 100 hex.

Note: Uses signed 32-bit results with wraparound; the expression is entered in an Android form.

### Base-n word size — Partial

Use signed 32-bit values.

Example: `−1` → FFFFFFFF hex.

Note: Physical fx-991ES original base-n behavior/digit limits may differ.

### Base expression operators — Implemented

BASE-N → Direct arithmetic; supports +,−,×,÷,%,AND,OR,XOR,NOT,<<,>>.

Example: `HEX: FF+1` → 100.

Note: Expressions operate on signed 32-bit words.


## TABLE

### Single function table — Implemented

MODE→TABLE, enter f(x), start,end,step.

Example: `x²+1, 0..3 step1` → 1,2,5,10.

### Automatic table rows — Implemented

Up to 100 rows, positive step required.

Example: `0..99 step1` → 100 rows.

### Two-function f(x),g(x) — Extra

TABLE → Enter f(x) and optional g(x), then start, end and step.

Example: `f=x²,g=x³` → both.

Note: Both columns are evaluated; 100 rows maximum. This extends the original model.


## App / fidelity

### Same calculator layout — Partial

NOVA physical-style keypad, SHIFT/ALPHA labels, D-pad, LCD, bezel.

Example: `launch` → touch calculator.

Note: Distinct original branding/design; not a pixel-perfect fx-991ES replica.

### Physical key sequence parity — Partial

Use physical-style keys, SHIFT and ALPHA; SHIFT+7 opens constants and SHIFT+8 unit conversions.

Example: `SHIFT+7 → CONST` → constants menu.

Note: Many original SHIFT legends and multi-step EQN/MATRIX/VECTOR workflows still differ.

### Natural two-dimensional input — Missing

Stacked fractions, editable radical templates, integrals on LCD.

Example: `fraction key` → textbook display.

### Error handling — Implemented

Reject invalid expression or singular matrix.

Example: `1/0` → error.

### In-app help — Implemented

Tap GUIDE for operation guide; FUNCTIONS→Function reference for indexed manual.

Example: `GUIDE` → offline HTML.

### Function-by-function audit — Implemented

Tap AUDIT; see categorized statuses and limitations.

Example: `AUDIT` → offline checklist.

### Offline / no account — Implemented

No INTERNET permission or sign-in.

Example: `airplane mode` → calculation works.

### Accessibility with screen reader — Partial

SETUP → Accessible native-keypad mode provides native buttons for TalkBack.

Example: `TalkBack` → individual accessible keys.

Note: A native-button fallback exists; the drawn Canvas keys themselves still lack individual accessibility focus.

### Haptics/key sounds — Implemented

SHIFT+MODE → toggle key vibration or key sound.

Example: `tap` → vibrate.

Note: User-selectable local preference; hardware haptic support varies.

### Landscape layout — Implemented

Rotate the phone to landscape; the LCD and keypad reflow into separate panels.

Example: `rotate` → landscape keypad.

Note: Responsive viewport-aware layout has passed geometry checks; physical device testing is pending.

### Android 10 minimum SDK configuration — Partial

Gradle minSdk=29 and compileSdk=35.

Example: `Android 10` → installable subject to device validation.

Note: Source-level configuration checked; actual Android 10 emulator/device installation not yet verified.

### Automatic JDK selection for Windows builds — Implemented

build_windows.ps1 selects installed JDK 17–22 and ignores Java 27.

Example: `Java 27 on PATH` → compatible JDK used when available.

Note: A supported JDK must be installed locally. Full Windows build still requires verification.

### Two switchable calculator profiles — Implemented

First-launch ES/CW chooser; ES SHIFT MODE 9 > Change NovaCalc style; CW SETTINGS > System Settings > Change NovaCalc style.

Example: `CW to ES` → keypad changes.

Note: NovaCalc-specific paths are labelled as extensions, not original Casio operations.

### Remember UI preference — Implemented

Settings save the last selected skin; NovaCalc asks ES/CW again at cold launch.

Example: `CW` → CW remains selected.

Note: Style preference persisted locally.

### Viewport-contained portrait fit — Implemented

The whole CalculatorSkin fills the Android viewport in immersive mode, without a footer.

Example: `360 × 640 dp` → entire body visible.

Note: Two-axis scaling fills the viewport without letterboxing. Physical key size on very small phones is still device-dependent.

### Landscape two-panel keypad — Implemented

Rotate the device: the LCD and navigation pad appear at left and all keys at right.

Example: `960 × 540` → two panels.

Note: Separate ES and CW landscape coordinate maps; static collision checks pass. Device testing is required.

### Tap LCD for full answer — Implemented

Tap the calculator LCD region to open a selectable full-size result dialog.

Example: `long expression` → unclipped output.

Note: Selectable native TextView.

### Native accessible keypad fallback — Implemented

SETUP → Accessible native-keypad mode.

Example: `TalkBack` → individual native buttons.

Note: Full-key Canvas accessibility remains partial.

### Colored SHIFT and ALPHA physical buttons — Implemented

ES SHIFT is gold and ES ALPHA pink; CW SHIFT is gold with gold secondary labels.

Example: `ES SHIFT+sin` → asin(.

Note: Physical-key color rendering is source-checked; physical-device color review pending.

### True immersive fullscreen without bottom bar — Implemented

Open NovaCalc; all screen space belongs to the calculator body.

Example: `Android 10–15` → no bottom toolbar.

Note: Navigation/status bars are hidden in immersive sticky mode and may temporarily reappear on system gestures.

### Four independent key geometries — Implemented

Choose ES/CW and portrait/landscape; key grid reflows and inverse hit mapping follows both axes.

Example: `360 × 640 and 960 × 540` → no overlap.

Note: Static layout checks across 6 viewports, not on-device touch validation.


## Scientific constants

### 01 Proton mass — Implemented

FUNCTIONS → Scientific constants → 01 Proton mass; inserts its numeric value.

Example: `CONST 01` → CODATA numeric value.

Note: Current SciPy/CODATA values; not identical to vintage Casio CODATA set.

### 02 Neutron mass — Implemented

FUNCTIONS → Scientific constants → 02 Neutron mass; inserts its numeric value.

Example: `CONST 02` → CODATA numeric value.

Note: Current SciPy/CODATA values; not identical to vintage Casio CODATA set.

### 03 Electron mass — Implemented

FUNCTIONS → Scientific constants → 03 Electron mass; inserts its numeric value.

Example: `CONST 03` → CODATA numeric value.

Note: Current SciPy/CODATA values; not identical to vintage Casio CODATA set.

### 04 Muon mass — Implemented

FUNCTIONS → Scientific constants → 04 Muon mass; inserts its numeric value.

Example: `CONST 04` → CODATA numeric value.

Note: Current SciPy/CODATA values; not identical to vintage Casio CODATA set.

### 05 Bohr radius — Implemented

FUNCTIONS → Scientific constants → 05 Bohr radius; inserts its numeric value.

Example: `CONST 05` → CODATA numeric value.

Note: Current SciPy/CODATA values; not identical to vintage Casio CODATA set.

### 06 Planck constant — Implemented

FUNCTIONS → Scientific constants → 06 Planck constant; inserts its numeric value.

Example: `CONST 06` → CODATA numeric value.

Note: Current SciPy/CODATA values; not identical to vintage Casio CODATA set.

### 07 Nuclear magneton — Implemented

FUNCTIONS → Scientific constants → 07 Nuclear magneton; inserts its numeric value.

Example: `CONST 07` → CODATA numeric value.

Note: Current SciPy/CODATA values; not identical to vintage Casio CODATA set.

### 08 Bohr magneton — Implemented

FUNCTIONS → Scientific constants → 08 Bohr magneton; inserts its numeric value.

Example: `CONST 08` → CODATA numeric value.

Note: Current SciPy/CODATA values; not identical to vintage Casio CODATA set.

### 09 Reduced Planck constant — Implemented

FUNCTIONS → Scientific constants → 09 Reduced Planck constant; inserts its numeric value.

Example: `CONST 09` → CODATA numeric value.

Note: Current SciPy/CODATA values; not identical to vintage Casio CODATA set.

### 10 Fine-structure constant — Implemented

FUNCTIONS → Scientific constants → 10 Fine-structure constant; inserts its numeric value.

Example: `CONST 10` → CODATA numeric value.

Note: Current SciPy/CODATA values; not identical to vintage Casio CODATA set.

### 11 Classical electron radius — Implemented

FUNCTIONS → Scientific constants → 11 Classical electron radius; inserts its numeric value.

Example: `CONST 11` → CODATA numeric value.

Note: Current SciPy/CODATA values; not identical to vintage Casio CODATA set.

### 12 Electron Compton wavelength — Implemented

FUNCTIONS → Scientific constants → 12 Electron Compton wavelength; inserts its numeric value.

Example: `CONST 12` → CODATA numeric value.

Note: Current SciPy/CODATA values; not identical to vintage Casio CODATA set.

### 13 Proton gyromagnetic ratio — Implemented

FUNCTIONS → Scientific constants → 13 Proton gyromagnetic ratio; inserts its numeric value.

Example: `CONST 13` → CODATA numeric value.

Note: Current SciPy/CODATA values; not identical to vintage Casio CODATA set.

### 14 Proton Compton wavelength — Implemented

FUNCTIONS → Scientific constants → 14 Proton Compton wavelength; inserts its numeric value.

Example: `CONST 14` → CODATA numeric value.

Note: Current SciPy/CODATA values; not identical to vintage Casio CODATA set.

### 15 Neutron Compton wavelength — Implemented

FUNCTIONS → Scientific constants → 15 Neutron Compton wavelength; inserts its numeric value.

Example: `CONST 15` → CODATA numeric value.

Note: Current SciPy/CODATA values; not identical to vintage Casio CODATA set.

### 16 Rydberg constant — Implemented

FUNCTIONS → Scientific constants → 16 Rydberg constant; inserts its numeric value.

Example: `CONST 16` → CODATA numeric value.

Note: Current SciPy/CODATA values; not identical to vintage Casio CODATA set.

### 17 Atomic mass constant — Implemented

FUNCTIONS → Scientific constants → 17 Atomic mass constant; inserts its numeric value.

Example: `CONST 17` → CODATA numeric value.

Note: Current SciPy/CODATA values; not identical to vintage Casio CODATA set.

### 18 Proton magnetic moment — Implemented

FUNCTIONS → Scientific constants → 18 Proton magnetic moment; inserts its numeric value.

Example: `CONST 18` → CODATA numeric value.

Note: Current SciPy/CODATA values; not identical to vintage Casio CODATA set.

### 19 Electron magnetic moment — Implemented

FUNCTIONS → Scientific constants → 19 Electron magnetic moment; inserts its numeric value.

Example: `CONST 19` → CODATA numeric value.

Note: Current SciPy/CODATA values; not identical to vintage Casio CODATA set.

### 20 Neutron magnetic moment — Implemented

FUNCTIONS → Scientific constants → 20 Neutron magnetic moment; inserts its numeric value.

Example: `CONST 20` → CODATA numeric value.

Note: Current SciPy/CODATA values; not identical to vintage Casio CODATA set.

### 21 Muon magnetic moment — Implemented

FUNCTIONS → Scientific constants → 21 Muon magnetic moment; inserts its numeric value.

Example: `CONST 21` → CODATA numeric value.

Note: Current SciPy/CODATA values; not identical to vintage Casio CODATA set.

### 22 Faraday constant — Implemented

FUNCTIONS → Scientific constants → 22 Faraday constant; inserts its numeric value.

Example: `CONST 22` → CODATA numeric value.

Note: Current SciPy/CODATA values; not identical to vintage Casio CODATA set.

### 23 Elementary charge — Implemented

FUNCTIONS → Scientific constants → 23 Elementary charge; inserts its numeric value.

Example: `CONST 23` → CODATA numeric value.

Note: Current SciPy/CODATA values; not identical to vintage Casio CODATA set.

### 24 Avogadro constant — Implemented

FUNCTIONS → Scientific constants → 24 Avogadro constant; inserts its numeric value.

Example: `CONST 24` → CODATA numeric value.

Note: Current SciPy/CODATA values; not identical to vintage Casio CODATA set.

### 25 Boltzmann constant — Implemented

FUNCTIONS → Scientific constants → 25 Boltzmann constant; inserts its numeric value.

Example: `CONST 25` → CODATA numeric value.

Note: Current SciPy/CODATA values; not identical to vintage Casio CODATA set.

### 26 Molar volume of ideal gas (0 C, 1 atm) — Implemented

FUNCTIONS → Scientific constants → 26 Molar volume of ideal gas (0 C, 1 atm); inserts its numeric value.

Example: `CONST 26` → CODATA numeric value.

Note: Current SciPy/CODATA values; not identical to vintage Casio CODATA set.

### 27 Molar gas constant — Implemented

FUNCTIONS → Scientific constants → 27 Molar gas constant; inserts its numeric value.

Example: `CONST 27` → CODATA numeric value.

Note: Current SciPy/CODATA values; not identical to vintage Casio CODATA set.

### 28 Speed of light in vacuum — Implemented

FUNCTIONS → Scientific constants → 28 Speed of light in vacuum; inserts its numeric value.

Example: `CONST 28` → CODATA numeric value.

Note: Current SciPy/CODATA values; not identical to vintage Casio CODATA set.

### 29 First radiation constant — Implemented

FUNCTIONS → Scientific constants → 29 First radiation constant; inserts its numeric value.

Example: `CONST 29` → CODATA numeric value.

Note: Current SciPy/CODATA values; not identical to vintage Casio CODATA set.

### 30 Second radiation constant — Implemented

FUNCTIONS → Scientific constants → 30 Second radiation constant; inserts its numeric value.

Example: `CONST 30` → CODATA numeric value.

Note: Current SciPy/CODATA values; not identical to vintage Casio CODATA set.

### 31 Stefan-Boltzmann constant — Implemented

FUNCTIONS → Scientific constants → 31 Stefan-Boltzmann constant; inserts its numeric value.

Example: `CONST 31` → CODATA numeric value.

Note: Current SciPy/CODATA values; not identical to vintage Casio CODATA set.

### 32 Vacuum permittivity — Implemented

FUNCTIONS → Scientific constants → 32 Vacuum permittivity; inserts its numeric value.

Example: `CONST 32` → CODATA numeric value.

Note: Current SciPy/CODATA values; not identical to vintage Casio CODATA set.

### 33 Vacuum permeability — Implemented

FUNCTIONS → Scientific constants → 33 Vacuum permeability; inserts its numeric value.

Example: `CONST 33` → CODATA numeric value.

Note: Current SciPy/CODATA values; not identical to vintage Casio CODATA set.

### 34 Magnetic flux quantum — Implemented

FUNCTIONS → Scientific constants → 34 Magnetic flux quantum; inserts its numeric value.

Example: `CONST 34` → CODATA numeric value.

Note: Current SciPy/CODATA values; not identical to vintage Casio CODATA set.

### 35 Standard gravity — Implemented

FUNCTIONS → Scientific constants → 35 Standard gravity; inserts its numeric value.

Example: `CONST 35` → CODATA numeric value.

Note: Current SciPy/CODATA values; not identical to vintage Casio CODATA set.

### 36 Conductance quantum — Implemented

FUNCTIONS → Scientific constants → 36 Conductance quantum; inserts its numeric value.

Example: `CONST 36` → CODATA numeric value.

Note: Current SciPy/CODATA values; not identical to vintage Casio CODATA set.

### 37 Vacuum impedance — Implemented

FUNCTIONS → Scientific constants → 37 Vacuum impedance; inserts its numeric value.

Example: `CONST 37` → CODATA numeric value.

Note: Current SciPy/CODATA values; not identical to vintage Casio CODATA set.

### 38 Celsius zero in Kelvin — Implemented

FUNCTIONS → Scientific constants → 38 Celsius zero in Kelvin; inserts its numeric value.

Example: `CONST 38` → CODATA numeric value.

Note: Current SciPy/CODATA values; not identical to vintage Casio CODATA set.

### 39 Gravitational constant — Implemented

FUNCTIONS → Scientific constants → 39 Gravitational constant; inserts its numeric value.

Example: `CONST 39` → CODATA numeric value.

Note: Current SciPy/CODATA values; not identical to vintage Casio CODATA set.

### 40 Standard atmosphere — Implemented

FUNCTIONS → Scientific constants → 40 Standard atmosphere; inserts its numeric value.

Example: `CONST 40` → CODATA numeric value.

Note: Current SciPy/CODATA values; not identical to vintage Casio CODATA set.


## Unit conversions

### in → cm — Implemented

FUNCTIONS → Unit conversions → in → cm; enter source value.

Example: `1 in` → equivalent in cm.

Note: Affine for °F/°C. These 40 choices are practical conversions, not a guaranteed original fx-991ES code-order mapping.

### cm → in — Implemented

FUNCTIONS → Unit conversions → cm → in; enter source value.

Example: `1 cm` → equivalent in in.

Note: Affine for °F/°C. These 40 choices are practical conversions, not a guaranteed original fx-991ES code-order mapping.

### ft → m — Implemented

FUNCTIONS → Unit conversions → ft → m; enter source value.

Example: `1 ft` → equivalent in m.

Note: Affine for °F/°C. These 40 choices are practical conversions, not a guaranteed original fx-991ES code-order mapping.

### m → ft — Implemented

FUNCTIONS → Unit conversions → m → ft; enter source value.

Example: `1 m` → equivalent in ft.

Note: Affine for °F/°C. These 40 choices are practical conversions, not a guaranteed original fx-991ES code-order mapping.

### yd → m — Implemented

FUNCTIONS → Unit conversions → yd → m; enter source value.

Example: `1 yd` → equivalent in m.

Note: Affine for °F/°C. These 40 choices are practical conversions, not a guaranteed original fx-991ES code-order mapping.

### m → yd — Implemented

FUNCTIONS → Unit conversions → m → yd; enter source value.

Example: `1 m` → equivalent in yd.

Note: Affine for °F/°C. These 40 choices are practical conversions, not a guaranteed original fx-991ES code-order mapping.

### mi → km — Implemented

FUNCTIONS → Unit conversions → mi → km; enter source value.

Example: `1 mi` → equivalent in km.

Note: Affine for °F/°C. These 40 choices are practical conversions, not a guaranteed original fx-991ES code-order mapping.

### km → mi — Implemented

FUNCTIONS → Unit conversions → km → mi; enter source value.

Example: `1 km` → equivalent in mi.

Note: Affine for °F/°C. These 40 choices are practical conversions, not a guaranteed original fx-991ES code-order mapping.

### nmi → km — Implemented

FUNCTIONS → Unit conversions → nmi → km; enter source value.

Example: `1 nmi` → equivalent in km.

Note: Affine for °F/°C. These 40 choices are practical conversions, not a guaranteed original fx-991ES code-order mapping.

### km → nmi — Implemented

FUNCTIONS → Unit conversions → km → nmi; enter source value.

Example: `1 km` → equivalent in nmi.

Note: Affine for °F/°C. These 40 choices are practical conversions, not a guaranteed original fx-991ES code-order mapping.

### acre → m² — Implemented

FUNCTIONS → Unit conversions → acre → m²; enter source value.

Example: `1 acre` → equivalent in m².

Note: Affine for °F/°C. These 40 choices are practical conversions, not a guaranteed original fx-991ES code-order mapping.

### m² → acre — Implemented

FUNCTIONS → Unit conversions → m² → acre; enter source value.

Example: `1 m²` → equivalent in acre.

Note: Affine for °F/°C. These 40 choices are practical conversions, not a guaranteed original fx-991ES code-order mapping.

### US gal → L — Implemented

FUNCTIONS → Unit conversions → US gal → L; enter source value.

Example: `1 US gal` → equivalent in L.

Note: Affine for °F/°C. These 40 choices are practical conversions, not a guaranteed original fx-991ES code-order mapping.

### L → US gal — Implemented

FUNCTIONS → Unit conversions → L → US gal; enter source value.

Example: `1 L` → equivalent in US gal.

Note: Affine for °F/°C. These 40 choices are practical conversions, not a guaranteed original fx-991ES code-order mapping.

### UK gal → L — Implemented

FUNCTIONS → Unit conversions → UK gal → L; enter source value.

Example: `1 UK gal` → equivalent in L.

Note: Affine for °F/°C. These 40 choices are practical conversions, not a guaranteed original fx-991ES code-order mapping.

### L → UK gal — Implemented

FUNCTIONS → Unit conversions → L → UK gal; enter source value.

Example: `1 L` → equivalent in UK gal.

Note: Affine for °F/°C. These 40 choices are practical conversions, not a guaranteed original fx-991ES code-order mapping.

### oz → g — Implemented

FUNCTIONS → Unit conversions → oz → g; enter source value.

Example: `1 oz` → equivalent in g.

Note: Affine for °F/°C. These 40 choices are practical conversions, not a guaranteed original fx-991ES code-order mapping.

### g → oz — Implemented

FUNCTIONS → Unit conversions → g → oz; enter source value.

Example: `1 g` → equivalent in oz.

Note: Affine for °F/°C. These 40 choices are practical conversions, not a guaranteed original fx-991ES code-order mapping.

### lb → kg — Implemented

FUNCTIONS → Unit conversions → lb → kg; enter source value.

Example: `1 lb` → equivalent in kg.

Note: Affine for °F/°C. These 40 choices are practical conversions, not a guaranteed original fx-991ES code-order mapping.

### kg → lb — Implemented

FUNCTIONS → Unit conversions → kg → lb; enter source value.

Example: `1 kg` → equivalent in lb.

Note: Affine for °F/°C. These 40 choices are practical conversions, not a guaranteed original fx-991ES code-order mapping.

### atm → Pa — Implemented

FUNCTIONS → Unit conversions → atm → Pa; enter source value.

Example: `1 atm` → equivalent in Pa.

Note: Affine for °F/°C. These 40 choices are practical conversions, not a guaranteed original fx-991ES code-order mapping.

### Pa → atm — Implemented

FUNCTIONS → Unit conversions → Pa → atm; enter source value.

Example: `1 Pa` → equivalent in atm.

Note: Affine for °F/°C. These 40 choices are practical conversions, not a guaranteed original fx-991ES code-order mapping.

### mmHg → Pa — Implemented

FUNCTIONS → Unit conversions → mmHg → Pa; enter source value.

Example: `1 mmHg` → equivalent in Pa.

Note: Affine for °F/°C. These 40 choices are practical conversions, not a guaranteed original fx-991ES code-order mapping.

### Pa → mmHg — Implemented

FUNCTIONS → Unit conversions → Pa → mmHg; enter source value.

Example: `1 Pa` → equivalent in mmHg.

Note: Affine for °F/°C. These 40 choices are practical conversions, not a guaranteed original fx-991ES code-order mapping.

### hp → kW — Implemented

FUNCTIONS → Unit conversions → hp → kW; enter source value.

Example: `1 hp` → equivalent in kW.

Note: Affine for °F/°C. These 40 choices are practical conversions, not a guaranteed original fx-991ES code-order mapping.

### kW → hp — Implemented

FUNCTIONS → Unit conversions → kW → hp; enter source value.

Example: `1 kW` → equivalent in hp.

Note: Affine for °F/°C. These 40 choices are practical conversions, not a guaranteed original fx-991ES code-order mapping.

### kgf/cm² → Pa — Implemented

FUNCTIONS → Unit conversions → kgf/cm² → Pa; enter source value.

Example: `1 kgf/cm²` → equivalent in Pa.

Note: Affine for °F/°C. These 40 choices are practical conversions, not a guaranteed original fx-991ES code-order mapping.

### Pa → kgf/cm² — Implemented

FUNCTIONS → Unit conversions → Pa → kgf/cm²; enter source value.

Example: `1 Pa` → equivalent in kgf/cm².

Note: Affine for °F/°C. These 40 choices are practical conversions, not a guaranteed original fx-991ES code-order mapping.

### dyn → N — Implemented

FUNCTIONS → Unit conversions → dyn → N; enter source value.

Example: `1 dyn` → equivalent in N.

Note: Affine for °F/°C. These 40 choices are practical conversions, not a guaranteed original fx-991ES code-order mapping.

### N → dyn — Implemented

FUNCTIONS → Unit conversions → N → dyn; enter source value.

Example: `1 N` → equivalent in dyn.

Note: Affine for °F/°C. These 40 choices are practical conversions, not a guaranteed original fx-991ES code-order mapping.

### cal(th) → J — Implemented

FUNCTIONS → Unit conversions → cal(th) → J; enter source value.

Example: `1 cal(th)` → equivalent in J.

Note: Affine for °F/°C. These 40 choices are practical conversions, not a guaranteed original fx-991ES code-order mapping.

### J → cal(th) — Implemented

FUNCTIONS → Unit conversions → J → cal(th); enter source value.

Example: `1 J` → equivalent in cal(th).

Note: Affine for °F/°C. These 40 choices are practical conversions, not a guaranteed original fx-991ES code-order mapping.

### °F → °C — Implemented

FUNCTIONS → Unit conversions → °F → °C; enter source value.

Example: `1 °F` → equivalent in °C.

Note: Affine for °F/°C. These 40 choices are practical conversions, not a guaranteed original fx-991ES code-order mapping.

### °C → °F — Implemented

FUNCTIONS → Unit conversions → °C → °F; enter source value.

Example: `1 °C` → equivalent in °F.

Note: Affine for °F/°C. These 40 choices are practical conversions, not a guaranteed original fx-991ES code-order mapping.

### kWh → J — Implemented

FUNCTIONS → Unit conversions → kWh → J; enter source value.

Example: `1 kWh` → equivalent in J.

Note: Affine for °F/°C. These 40 choices are practical conversions, not a guaranteed original fx-991ES code-order mapping.

### J → kWh — Implemented

FUNCTIONS → Unit conversions → J → kWh; enter source value.

Example: `1 J` → equivalent in kWh.

Note: Affine for °F/°C. These 40 choices are practical conversions, not a guaranteed original fx-991ES code-order mapping.

### km/h → m/s — Implemented

FUNCTIONS → Unit conversions → km/h → m/s; enter source value.

Example: `1 km/h` → equivalent in m/s.

Note: Affine for °F/°C. These 40 choices are practical conversions, not a guaranteed original fx-991ES code-order mapping.

### m/s → km/h — Implemented

FUNCTIONS → Unit conversions → m/s → km/h; enter source value.

Example: `1 m/s` → equivalent in km/h.

Note: Affine for °F/°C. These 40 choices are practical conversions, not a guaranteed original fx-991ES code-order mapping.

### knot → km/h — Implemented

FUNCTIONS → Unit conversions → knot → km/h; enter source value.

Example: `1 knot` → equivalent in km/h.

Note: Affine for °F/°C. These 40 choices are practical conversions, not a guaranteed original fx-991ES code-order mapping.

### km/h → knot — Implemented

FUNCTIONS → Unit conversions → km/h → knot; enter source value.

Example: `1 km/h` → equivalent in knot.

Note: Affine for °F/°C. These 40 choices are practical conversions, not a guaranteed original fx-991ES code-order mapping.


## CW controls

### CW HOME icon app launcher — Implemented

CW: HOME draws the app menu in the LCD. Use arrow keys and OK/EXE, number keys 1–6 on the visible page, or tap an app tile.

Example: `HOME` → 13 app choices.

Note: There are three pages with 13 entries. No external HOME dialog.

### CW SETTINGS key — Implemented

Tap SETTINGS on CW keypad.

Example: `SETTINGS` → degree/format/feedback settings.

Note: Custom settings, not identical firmware menus.

### CW CATALOG key — Implemented

Tap CATALOG and select a mathematical function.

Example: `CATALOG` → function entry.

Note: Catalog is a flat list, not every physical hierarchical menu.

### CW TOOLS key — Implemented

Tap TOOLS for current-mode features.

Example: `TOOLS` → distribution/sheet/ratio/etc..

Note: Menu-based interface.

### CW FORMAT key — Implemented

Tap FORMAT to switch fraction/decimal or numeric format.

Example: `FORMAT` → format options.

Note: Exact surd/MathIO output remains incomplete.

### CW FUNCTION memory f(x), g(x) — Implemented

FUNCTION → Define f(x)/g(x), evaluate, insert or use in TABLE.

Example: `f(x)=x²` → f(3)=9.

Note: Expressions stored between app launches; no symbolic algebra.

### CW VARIABLE Z memory — Implemented

VARIABLE menu shows A–F, X, Y, Z and M.

Example: `Z=3` → stored memory.

Note: M is an extra ES-style independent memory.

### CW SHIFT variable shortcuts — Implemented

SHIFT+4/5/6=A/B/C; SHIFT+1/2/3=D/E/F; SHIFT+0/./×10ˣ=x/y/z.

Example: `SHIFT+4` → A.

Note: All nine SHIFT mappings tested independently.

### CW nested SETTINGS and BACK — Implemented

SETTINGS > Calc Settings / System Settings / Reset; BACK returns one level.

Example: `SETTINGS > Calc Settings > Angle Unit` → Degree/Radian/Gradian.

Note: Some original system/format settings remain unavailable.

### CW HOME LCD cursor and paging — Implemented

HOME, arrows, OK/EXE; tap a tile to launch.

Example: `HOME → Distribution` → opens app.

Note: All 13 apps fit in three 2-column LCD pages; navigation is calculator-operated.


## CW / Distribution

### Normal probability density — Implemented

HOME → Distribution → Normal PD; enter x, μ, σ.

Example: `x=0, μ=0, σ=1` → 0.39894228.

Note: σ > 0; IEEE double precision.

### Normal interval probability — Implemented

HOME → Distribution → Normal CD; enter lower, upper, μ, σ.

Example: `−1.96≤X≤1.96` → ≈0.950004.

Note: Numerical integration/approximation; tails may lose precision.

### Inverse normal CDF — Implemented

HOME → Distribution → Inverse Normal; enter left-tail area, μ, σ.

Example: `area=0.975, μ=0, σ=1` → ≈1.959964.

Note: Bisection using numerical normal CDF; extreme tails approximate.

### Binomial probability density — Implemented

HOME → Distribution → Binomial PD; enter k,n,p.

Example: `k=2 n=5 p=.5` → 0.3125.

Note: Integer 0 ≤ k ≤ n ≤10000.

### Binomial cumulative — Implemented

HOME → Distribution → Binomial CD; enter k,n,p.

Example: `k=2 n=5 p=.5` → 0.5.

Note: Double precision.

### Poisson probability density — Implemented

HOME → Distribution → Poisson PD; enter k,λ.

Example: `k=2 λ=3` → ≈0.22404.

Note: λ limited to 700.

### Poisson cumulative — Implemented

HOME → Distribution → Poisson CD; enter k,λ.

Example: `k=2 λ=3` → ≈0.42319.

Note: λ limited to 700.


## CW / Inequality

### Polynomial inequalities degrees 1–4 — Implemented

HOME → Inequality; enter coefficients and >,>=,<,<= against zero.

Example: `x²−1 ≥0` → x≤−1 or x≥1.

Note: Sign-chart solution for real roots; near-multiple ill-conditioned roots are approximate.


## CW / Ratio

### Proportion A:B = X:D — Implemented

HOME → Ratio; choose unknown numerator.

Example: `2:3=X:9` → X=6.

Note: B cannot be zero.

### Proportion A:B = C:X — Implemented

HOME → Ratio; choose unknown denominator.

Example: `2:3=9:X` → X=13.5.

Note: A and B cannot be zero.


## CW / Spreadsheet

### Cell addresses A1 through E45 — Implemented

HOME → Spreadsheet → Edit cell; choose address and value/formula.

Example: `A1=2` → 2.

Note: 5×45 cell storage with 170 populated cell cap.

### Cell formula references — Implemented

Use e.g. A1=2; A2 = =A1*3.

Example: `=A1*3` → 6.

Note: Cell formulas support relative references during Copy/Fill; the full gesture-driven grid and clipboard are not yet available.

### SUM / MEAN / MIN / MAX ranges — Implemented

Use =SUM(A1:A4), =MEAN(A1:A4), etc.

Example: `SUM(A1:A2), 2,3` → 5.

Note: Simple rectangular ranges, finite real results.

### Circular reference handling — Implemented

A1 = =B1 and B1 = =A1 yields an error.

Example: `A1↔B1` → Circular reference.

Note: Cycle detection, no iterative convergence.

### Spreadsheet visible cell grid — Partial

CW HOME → Spreadsheet; arrows navigate A1:E45 and EXE edits the focused cell.

Example: `row 1..6` → row readout.

Note: Grid and cursor are drawn in the calculator LCD; formulas use native forms, so this is not full physical keypad parity.

### Spreadsheet cell copy and fill — Implemented

HOME → Spreadsheet → Copy / Fill; relative references adjust to the destination.

Example: `B1:=A1*3 to B2` → =A2*3.

Note: Relative copy and rectangular fill supported. Full interactive grid selection and cut/paste clipboard remain absent.

### CW LCD navigable grid — Partial

HOME → Spreadsheet, arrows to navigate, EXE to edit.

Example: `A1=2, A2==A1*3` → A2=6.

Note: Five columns × 45 rows, with four rows visible at a time; full firmware clipboard/editor remains different.


## CW / Math Box

### Coin toss simulation — Implemented

HOME → Math Box → Coin toss; enter 1–3 coins and 1–250 tosses.

Example: `2 coins × 20` → heads distribution.

Note: Pseudorandom simulation; not cryptographic randomness.

### Dice roll simulation — Implemented

HOME → Math Box → Dice roll; enter 1–3 dice and 1–250 rolls.

Example: `2 dice × 20` → sum frequencies.

Note: Pseudorandom simulation with 6-sided dice.

### Number line — Partial

CW HOME → Math Box → Number line; enter polynomial coefficients and inequality; solution regions and roots plot on LCD.

Example: `x²−1≥0` → interval text.

Note: A numeric polynomial sign chart plot is implemented. Original CW gestures/visualization may differ.

### Unit circle — Partial

CW HOME → Math Box → Unit circle; enter angle and calculate to view the circle, point, sin and cos on LCD.

Example: `30°` → sin=0.5, cos≈0.866.

Note: Full-circle graphic is drawn inside the LCD. It is not yet a continuous finger-draggable widget.

### Unit circle drawn on LCD — Partial

HOME → Math Box → Unit circle; enter the current-unit angle.

Example: `30°` → cos≈0.866, sin=0.5.

Note: Plots axes, circle, radial line, point and sin/cos values; not finger-draggable.

### Number line with solution bands — Partial

HOME → Math Box → Number line; enter coefficients and inequality.

Example: `x²−1≥0` → marked solution regions.

Note: Graphical numerical sign chart for degree 1–4; not fully identical to commercial screen controls.


## CW / Extras

### Prime factorization — Implemented

CW FORMAT → Prime factors or CW TOOLS → Prime factorization.

Example: `360` → 2³×3²×5.

Note: Works on integers 2 through 10^12.

### QR graph handoff — Missing

CW SHIFT + x (QR label) offers offline numerical function plotting as a substitute.

Example: `graph QR` → online visualization.

Note: Actual QR code handoff to Casio graph service is absent.

### Full MathIO editor — Missing

Use a b/c and xʸ keys; simple numeric fractions and powers receive a display preview.

Example: `stacked fraction` → editable textbook layout.

Note: No fully navigable two-dimensional fraction, integral or root editor is implemented.

### Offline graph of f(x) — Extra

CW TOOLS → Plot f(x) offline; enter function and x limits.

Example: `x², -3 to 3` → LCD plot.

Note: 201-sample function plot with domain gaps, no network/QR. 44 standalone graph checks.


## ES / memory

### ES direct STO/RCL letter prompt — Implemented

Compute Ans; SHIFT+RCL (STO), then red-letter key; plain RCL then red-letter key recalls.

Example: `5 STO A` → A=5.

Note: A–F, X, Y and M red legends use physical positions.

