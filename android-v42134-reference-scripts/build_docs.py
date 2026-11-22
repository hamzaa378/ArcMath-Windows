#!/usr/bin/env python3
"""Generate offline in-app function reference and coverage audit from one CSV."""
import csv
import html
from collections import Counter, defaultdict
from pathlib import Path

ROOT=Path(__file__).resolve().parent.parent
DOCS=ROOT/'docs'
ASSETS=ROOT/'app/src/main/assets'
DOCS.mkdir(exist_ok=True)
ASSETS.mkdir(exist_ok=True)
rows=[]
def add(group,name,how,example,result,status='Implemented',notes=''):
    rows.append(dict(group=group,function=name,how_to_use=how,example=example,expected=result,status=status,notes=notes))

for entry in [
 ('Addition +','Tap the + key.','2+3','5'),('Subtraction −','Tap −.','9−4','5'),('Multiplication ×','Tap ×.','6×7','42'),
 ('Division ÷','Tap ÷.','10÷4','2.5'),('Parentheses ( )','Use parentheses to group operations.','(2+3)×4','20'),
 ('Unary negative (−)','Tap (−) before the negative number.','(-2)^2','4'),('Percentage %','Press SHIFT then ÷ to append %.','200*10%','20'),
 ('Square x²','Enter a value then tap x².','5^2','25'),('Cube x³','SHIFT then x².','3^3','27'),('Reciprocal x⁻¹','Enter a value then x⁻¹.','4^(-1)','0.25'),
 ('Arbitrary power xʸ','Enter a base, tap xʸ, then exponent.','2^10','1024'),('Square root √','Tap √, number, then ).','sqrt(49)','7'),
 ('Cube root ∛','SHIFT then √, enter x, then ).','cbrt(-8)','-2'),('Nth root','SHIFT then xʸ, enter root(value,index).','root(81,4)','3'),
 ('Factorial !','Enter integer then x! key.','5!','120'),('Scientific notation ×10ˣ','Tap ×10ˣ between mantissa and exponent.','2E3','2000'),
 ('Pi π','ES: SHIFT + ×10ˣ. CW: SHIFT + 7.','2π','6.283185307'),('Euler number e','FUNCTIONS → e enters exp(1).','exp(1)','2.718281828'),
 ('Absolute value abs','FUNCTIONS → abs(x).','abs(-7)','7'),('Fractional part frac','FUNCTIONS → frac(x).','frac(2.75)','0.75'),
 ('Round (nearest integer)','FUNCTIONS → round(x).','round(2.7)','3'),('Floor','FUNCTIONS → floor(x).','floor(-1.2)','-2'),
 ('Ceiling','FUNCTIONS → ceil(x).','ceil(-1.2)','-1'),('Sign','FUNCTIONS → sign(x).','sign(-7)','-1'),
 ('Truncation','FUNCTIONS → trunc(x).','trunc(2.9)','2'),
 ('nCr','Tap nCr; enter n and r in the form.','ncr(5,2)','10'),('nPr','Tap nPr; enter n and r in the form.','npr(5,2)','20'),
 ('GCD','FUNCTIONS → gcd(a,b).','gcd(12,18)','6'),('LCM','FUNCTIONS → lcm(a,b).','lcm(12,18)','36'),
 ('Remainder mod','FUNCTIONS → mod(a,b).','mod(17,5)','2'),('Min / Max','FUNCTIONS → min(a,b) or max(a,b).','max(3,7)','7'),
 ('Random real [0,1)','FUNCTIONS → rand.','rand','varies'),
 ('Repeated calculations','Tap = on different expressions; answers stored as Ans.','2+3','5'),
 ('Ans memory','Tap Ans to insert last computed value.','ans×2','previous answer × 2'),
 ('Variable memories A–F, X, Y','STO: SHIFT + RCL, select letter; RCL to recall.','A×2','twice A'),
 ('Independent memory M','M+ adds last answer; SHIFT + M+ subtracts; RCL recalls.','M+','M updated'),
 ('Memory preservation','Variables, Ans and angle unit persist in app preferences.','close and reopen','saved'),
 ('Memory clear','SHIFT MODE → Clear all memory.','reset','zero'),
 ('Replay history','Use ↑ and ↓ after calculating to browse recent expressions.','↑','previous expression','Partial','History is session-only; lacks original multi-replay editing semantics.'),
 ('Insert/delete at cursor','Use ◀/▶ and DEL; SHIFT+DEL toggles overwrite/insert.','12→left→DEL','editing'),
 ('SHIFT alternate keys','Tap SHIFT then an in-key gold alternate legend.','SHIFT + sin','asin('),
 ('ALPHA symbols','Tap ALPHA, then keys with pink letter.','ALPHA+sin','A memory variable'),
 ('AC clear','Tap AC to clear expression.','AC','0'),('ON / OFF','Tap ON; SHIFT+AC to power off.','SHIFT+AC','screen off'),
 ('SETUP angle','SHIFT+MODE opens DEG/RAD/GRAD setting.','DEG','degree trig'),
 ('Degree angle','SETUP → DEG.','sin(30)','0.5'),('Radian angle','SETUP → RAD.','sin(π/2)','1'),
 ('Grad angle','SETUP → GRAD.','sin(100)','1'),
 ('FIX display','SHIFT+S⇔D, select 0–10 decimals.','π, Fix4','3.1416','Partial','One-time formatting only; does not persist as a live calculation setting.'),
 ('SCI display','Scientific notation on results.','1e20','1e20','Missing','Automatic formatting exists; explicit SCI setting with significant-digit selection not supplied.'),
 ('NORM display','Default variable-precision results.','1/3','0.3333333333','Partial','Uses Java floating-point precision and a 10-digit formatter.'),
 ('ENG format','Tap ENG after real result.','123456 ENG','123.456×10^3'),
 ('S⇔D rational output','Tap S⇔D after real result.','0.5 S⇔D','1/2','Partial','Shows best rational approximation with denominator ≤10000; not exact surd/fraction algebra.'),
 ('Natural textbook fraction entry','Stacked fractions with template navigation.','1/2','vertical fraction','Missing','Plain text expression LCD is implemented, not two-dimensional MathIO editing.'),
 ('Multi-statement command :','Input two statements in one operation.','2+3:4+5','two outputs','Missing'),
 ('Expression error messages','Invalid input and division by zero produce an error.','1÷0','Math ERROR'),
 ('Sexagesimal ° ′ ″','Tap °′″ to convert decimal degrees to DMS and back.','12.5','12°30′0″'),
 ('Decimal ↔ degrees radians','FUNCTIONS → Polar / rectangular handles angle setup.','RAD ↔ DEG','uses SETUP','Partial','No separate postfix degree/radian conversion symbols.'),
 ('Polar coordinates Pol','FUNCTIONS → Polar / rectangular → pol.','(3,4)','r=5, θ=53.13°'),
 ('Rectangular coordinates Rec','FUNCTIONS → Polar / rectangular → rec.','(5,53.13°)','x≈3,y≈4'),
 ]:add('COMP / controls',*entry)
# replace programmatic accidental shared loop status if a tuple length differs handled below

for entry in [
 ('sin, cos, tan','Tap respective key; close ).','sin(30)','0.5'),('asin, acos, atan','SHIFT then sin/cos/tan; inverse trig label visible inside each key.','asin(0.5)','30°'),
 ('sinh, cosh, tanh','Tap hyp, then sin/cos/tan.','sinh(1)','1.17520119'),
 ('asinh, acosh, atanh','Tap hyp, SHIFT, then sin/cos/tan.','asinh(1)','0.88137359'),
 ('log10','Tap log, enter value, then ).','log(100)','2'),('natural log','Tap ln.','ln(exp(1))','1'),
 ('exponential eˣ','SHIFT then ln, enter x, close ).','exp(2)','7.389056099'),
 ('10ˣ','SHIFT then log, enter x, close ).','10^(3)','1000'),
 ('Log to arbitrary base','FUNCTIONS → logb(value,base); enter comma using SHIFT+).','logb(32,2)','5'),
 ('Base-two logarithm','FUNCTIONS → logtwo(x).','logtwo(8)','3'),
 ('Power of negative number','Wrap negative base in parentheses when required.','(-2)^3','-8'),
 ('Numeric differentiation','Tap d/dx, enter f(x) and evaluation point.','d/dx x^3 at 2','≈12','Implemented','Fourth-order finite difference; not symbolic differentiation.'),
 ('Numerical integration','Tap ∫, enter f(x) and bounds.','∫ x² from 0 to 3','≈9','Implemented','Composite Simpson method with 2048 slices; discontinuities are not guaranteed safe.'),
 ('Discrete sum Σ','SHIFT then ∫; enter f(x), start and end integers.','Σ x² from 1 to 5','55'),
 ('CALC substitution','Tap CALC and enter expression and X.','x²+1, x=2','5'),
 ('SOLVE numerical root','SHIFT+CALC and enter f(x)=0 with initial guess.','x²−2, x0=1','≈1.41421356','Implemented','Newton method may not converge for all guesses.'),
 ('Equation exact symbolic result','Get an algebraic expression for solution.','x²−2=0','±√2','Missing','Numeric approximations only.'),
 ]:add('Scientific / calculus',*entry)
for entry in [
 ('Complex arithmetic','MODE→CMPLX; enter i with ENG; use +,−,×,÷.','(3+2i)×(1−i)','5−i'),
 ('Complex powers','Use xʸ in CMPLX.','(1+i)^2','2i'),('Complex roots','Use sqrt and power.','sqrt(-1)','i'),
 ('Imaginary unit i','MODE→CMPLX then ENG, or FUNCTIONS→i.','3+4i','3+4i'),
 ('Complex conjugate','FUNCTIONS→conj(z).','conj(2+3i)','2−3i'),
 ('Complex magnitude','FUNCTIONS→abs(z).','abs(3+4i)','5'),
 ('Complex argument','FUNCTIONS→arg(z); depends on DEG/RAD/GRAD.','arg(1+i)','45 (DEG)'),
 ('Real part','FUNCTIONS→re(z).','re(2+3i)','2'),('Imaginary part','FUNCTIONS→im(z).','im(2+3i)','3'),
 ('Rectangular→polar','FUNCTIONS→Polar/rectangular→pol.','3,4','5, 53.13°'),
 ('Polar→rectangular','FUNCTIONS→Polar/rectangular→rec.','r=5, θ=53.13°','x≈3,y≈4'),
 ('Polar notation ∠ in expression','Type magnitude∠angle directly.','2∠30','1.732+i','Missing','Use conversion dialog instead.'),
 ]:add('CMPLX',*entry)
for entry in [
 ('2-variable linear system','MODE→EQN→2 variables; each line a,b,c for ax+by=c.','2,1,5 / 1,-1,1','x=2,y=1'),
 ('3-variable linear system','MODE→EQN→3 variables; input a,b,c,d each line.','identity rows','known RHS values'),
 ('4-variable linear system','MODE→EQN→4 variables.','identity 4×4','unique solution','Extra','Original fx-991ES lists 2/3 variables; 4 added here.'),
 ('No solution detection','EQN classifies inconsistent systems.','x+y=2,2x+2y=5','no solution'),
 ('Infinite solution detection','EQN classifies dependent systems.','x+y=2,2x+2y=4','infinite solutions'),
 ('Quadratic polynomial','MODE→EQN→quadratic; coefficients a,b,c.','1,-3,2','1,2'),
 ('Cubic polynomial','MODE→EQN→cubic; coefficients a,b,c,d.','1,-6,11,-6','1,2,3'),
 ('Quartic polynomial','MODE→EQN→quartic; five coefficients.','1,0,-5,0,4','-2,-1,1,2','Extra','Quartics extend the original fx-991ES modes.'),
 ('Complex polynomial roots','EQN polynomial returns complex roots.','1,0,1','−i,+i'),
 ('Repeated roots','Repeated polynomial factors found where numeric GCD detects them.','(x−1)^4','1,1,1,1','Partial','Numerical conditioning can still affect near-repeated roots.'),
 ('Polynomial degree five and above','Solve quintic or higher.','x^5−1','five roots','Missing'),
 ]:add('EQN',*entry)
for entry in [
 ('Matrix addition','MODE→MATRIX→A+B; rows separated by semicolon.','A=1,2;3,4, B=2,0;1,2','3,2;4,6'),
 ('Matrix subtraction','MODE→MATRIX→A−B.','A−B','−1,2;2,2'),
 ('Matrix multiplication','MODE→MATRIX→A×B.','A×B','4,4;10,8'),
 ('Matrix determinant','MODE→MATRIX→det(A); square only.','det(1,2;3,4)','−2'),
 ('Matrix inverse','MODE→MATRIX→A⁻¹; square nonsingular.','inverse(1,2;3,4)','−2,1;1.5,−0.5'),
 ('Matrix transpose','MODE→MATRIX→transpose(A).','Trn(1,2;3,4)','1,3;2,4'),
 ('Matrix trace','MODE→MATRIX→trace(A).','trace(1,2;3,4)','5','Extra'),
 ('Matrix rank','MODE→MATRIX→rank(A).','rank(1,2;2,4)','1','Extra'),
 ('Scalar × matrix','MODE→MATRIX→k×A.','2×[1,2;3,4]','2,4;6,8'),
 ('Matrix power','MODE→MATRIX→A^n for integer 0–100.','A^2','A×A','Extra'),
 ('Matrix 1×1 to 5×5','Matrix forms support up to 5 rows and columns.','5×5','accepted','Extra','Physical original generally has stricter dimension limits.'),
 ('Named matrices MatA / MatB / MatC','Store and edit persistent matrix variables.','MatA+MatB','result','Missing','Current dialog inputs temporary matrices.'),
 ]:add('MATRIX',*entry)
for entry in [
 ('Vector addition','MODE→VECTOR→A+B; comma separated.','(1,2,3)+(4,5,6)','[5,7,9]'),
 ('Vector subtraction','MODE→VECTOR→A−B.','(4,5,6)−(1,2,3)','[3,3,3]'),
 ('Vector scalar multiplication','MODE→VECTOR→k×A.','3×(1,2)','[3,6]'),
 ('Vector dot product','MODE→VECTOR→A·B.','(1,2,3)·(4,5,6)','32'),
 ('Vector cross product','MODE→VECTOR→A×B, requires 3D.','(1,0,0)×(0,1,0)','[0,0,1]'),
 ('Vector magnitude','MODE→VECTOR→Norm |A|.','|(3,4)|','5'),
 ('Unit vector','MODE→VECTOR→unit A.','(3,4)','[0.6,0.8]','Extra'),
 ('Angle between vectors','MODE→VECTOR→Angle between A and B.','(1,0) and (0,1)','90°'),
 ('Persistent VctA,VctB,VctC','Store three named vectors for later expressions.','VctA×VctB','result','Missing','Current dialogs are temporary inputs.'),
 ]:add('VECTOR',*entry)
for entry in [
 ('1-variable count n','MODE→STAT→Descriptive; enter data.','1,2,3','3'),
 ('Sum Σx','MODE→STAT→Descriptive.','1,2,3','6'),
 ('Sum squares Σx²','MODE→STAT→Descriptive.','1,2,3','14'),
 ('Mean x̄','MODE→STAT→Descriptive.','1,2,3','2'),
 ('Median','MODE→STAT→Descriptive.','1,2,3','2','Extra'),
 ('Population std deviation σx','MODE→STAT→Descriptive.','1,2,3','≈0.8165'),
 ('Sample std deviation sx','MODE→STAT→Descriptive.','1,2,3','1'),
 ('Min / max','MODE→STAT→Descriptive.','1,2,3','1 / 3'),
 ('Linear regression','MODE→STAT→Linear regression; give x,y paired lists.','x=1,2,3; y=3,5,7','y=1+2x'),
 ('Correlation r','MODE→STAT→Linear regression.','x=1,2,3; y=3,5,7','r=1'),
 ('Frequency STAT data','MODE→STAT→Descriptive; enter values and matching frequencies.','values 1,2,3 / freq 1,2,1','mean=2'),
 ('Quadratic regression','MODE→STAT→Quadratic regression; enter paired x,y arrays.','y=1+2x+3x²','a=1,b=2,c=3'),
 ('Log regression','MODE→STAT→Log regression; x>0.','y=1+2ln(x)','a=1,b=2'),
 ('Exponential regression eˣ','MODE→STAT→Exponential regression; y>0.','y=3 exp(0.5x)','a=3,b=0.5'),
 ('Exponential regression a·bˣ','MODE→STAT→Exponential a·b^x; y>0.','y=2*3^x','a=2,b=3'),
 ('Power regression','MODE→STAT→Power regression; x,y>0.','y=2x^3','a=2,b=3'),
 ('Inverse regression','MODE→STAT→Inverse regression; x nonzero.','y=3+2/x','a=3,b=2'),
 ('Normal distribution P(t)','MODE→STAT→Normal P/Q/R; left-tail Φ(t).','P(-1.96)','≈0.025'),
 ('Normal distribution Q(t)','MODE→STAT→Normal P/Q/R; signed area 0 to t.','Q(1)','≈0.341345'),
 ('Normal distribution R(t)','MODE→STAT→Normal P/Q/R; upper-tail 1−Φ(t).','R(1.96)','≈0.025'),
 ('STAT standardize x▶t','Compute z=(x−mean)/population std before the P/Q/R dialog.','(3−5)/2','−1','Partial','There is no dedicated data-linked standardization key; manual calculation works.'),
 ('Probability distributions BINOM/POISSON','Dedicated distribution modes on some PLUS C variants.','Binomial(5,0.5)','probability','Missing','Not standard eight-mode original fx-991ES feature; variant-specific.'),
 ]:add('STAT',*entry)
for entry in [
 ('DEC→BIN','MODE→BASE-N→convert, supply signed 32-bit decimal.','42','101010'),
 ('DEC→OCT','MODE→BASE-N→convert.','42','52'),('DEC→HEX','MODE→BASE-N→convert.','255','FF'),
 ('BIN→DEC','MODE→BASE-N→convert from base 2.','101010','42'),
 ('OCT→DEC','MODE→BASE-N→convert from base 8.','52','42'),
 ('HEX→DEC','MODE→BASE-N→convert from base 16.','FF','255'),
 ('Bitwise AND','MODE→BASE-N→bitwise, enter decimal A,B.','12 AND 10','8'),
 ('Bitwise OR','MODE→BASE-N→bitwise.','12 OR 10','14'),
 ('Bitwise XOR','MODE→BASE-N→bitwise.','12 XOR 10','6'),
 ('Bitwise XNOR','MODE→BASE-N→bitwise.','12 XNOR 10','−7 for signed 32-bit'),
 ('Bitwise NOT','MODE→BASE-N→NOT/Neg.','NOT 1','−2'),
 ('Twos-complement negation','MODE→BASE-N→NOT/Neg.','Neg 1','−1'),
 ('Direct base-n arithmetic','Enter hex/binary math directly without conversion form.','FF+1','100 hex','Missing'),
 ('Base-n word size','Use signed 32-bit values.','−1','FFFFFFFF hex','Partial','Physical fx-991ES original base-n behavior/digit limits may differ.'),
 ]:add('BASE-N',*entry)
for entry in [
 ('Single function table','MODE→TABLE, enter f(x), start,end,step.','x²+1, 0..3 step1','1,2,5,10'),
 ('Automatic table rows','Up to 100 rows, positive step required.','0..99 step1','100 rows'),
 ('Two-function f(x),g(x)','Generate two tables side by side.','f=x²,g=x³','both','Missing','Additional model variants support dual functions.'),
 ]:add('TABLE',*entry)
for entry in [
 ('Same calculator layout','NOVA physical-style keypad, SHIFT/ALPHA labels, D-pad, LCD, bezel.','launch','touch calculator','Partial','Distinct original branding/design; not a pixel-perfect fx-991ES replica.'),
 ('Physical key sequence parity','Many ES SHIFT keys are present; CW uses HOME, FUNCTION and CATALOG.','SHIFT+7 → CONST','constants menu','Partial','Not identical to proprietary key scan sequences or 2-D MathIO editor navigation.'),
 ('Natural two-dimensional input','Stacked fractions, editable radical templates, integrals on LCD.','fraction key','textbook display','Missing'),
 ('Error handling','Reject invalid expression or singular matrix.','1/0','error'),
 ('In-app help','Tap GUIDE for operation guide; FUNCTIONS→Function reference for indexed manual.','GUIDE','offline HTML'),
 ('Function-by-function audit','Tap AUDIT; see categorized statuses and limitations.','AUDIT','offline checklist'),
 ('Offline / no account','No INTERNET permission or sign-in.','airplane mode','calculation works'),
 ('Accessibility with screen reader','SETUP → Accessible native-keypad mode provides native buttons for TalkBack.','TalkBack','individual accessible keys','Partial','A native-button fallback exists; the drawn Canvas keys themselves still lack individual accessibility focus.'),
 ('Haptics/key sounds','Optional tactile feedback on key presses.','tap','vibrate','Missing'),
 ('Landscape layout','Rotate the phone: the 2-panel LCD and keypad reflow into a horizontal design.','rotate','landscape keypad','Implemented','Responsive source-level viewport layout; not yet device-tested on every resolution.'),
 ]:add('App / fidelity',*entry)

# 40 constants are sourced from physical_constants in Python-generated code; all are accessible through a menu.
from re import findall
src=(ROOT/'app/src/main/java/com/novacalc/app/math/ScientificConstants.java').read_text()
parts=src.split('public static final String[] NAMES = {')[1].split('};')[0]
constant_names=findall(r'"([^"]+)"',parts)
for i,name in enumerate(constant_names,1):
    add('Scientific constants',f'{i:02d} {name}',f'FUNCTIONS → Scientific constants → {i:02d} {name}; inserts its numeric value.',f'CONST {i:02d}', 'CODATA numeric value','Implemented','Current SciPy/CODATA values; not identical to vintage Casio CODATA set.')
# Conversion names match the native Java directional conversion list.
conversion_pairs=[('in','cm'),('ft','m'),('yd','m'),('mi','km'),('nmi','km'),('acre','m²'),('US gal','L'),('UK gal','L'),('oz','g'),('lb','kg'),('atm','Pa'),('mmHg','Pa'),('hp','kW'),('kgf/cm²','Pa'),('dyn','N'),('cal(th)','J'),('°F','°C'),('kWh','J'),('km/h','m/s'),('knot','km/h')]
for idx,(a,b) in enumerate(conversion_pairs,1):
    for left,right in ((a,b),(b,a)):
        name=f'{left} → {right}'
        add('Unit conversions',name,f'FUNCTIONS → Unit conversions → {name}; enter source value.',f'1 {left}',f'equivalent in {right}','Implemented','Affine for °F/°C. These 40 choices are practical conversions, not a guaranteed original fx-991ES code-order mapping.')

# Revised implementation audit for v1.1. Keep the original fx-991ES and variants
# distinct, and label numerical approximations and partially supported ranges.
updates={
 'FIX display':('Implemented','SHIFT+MODE → FIX / SCI / NORM; select FIX and 0–10 decimal places; setting persists.','Rounds visible results; internal calculation retains floating-point precision.'),
 'SCI display':('Implemented','SHIFT+MODE → FIX / SCI / NORM; select SCI and 1–10 significant digits.','Persistent scientific notation display.'),
 'NORM display':('Implemented','SHIFT+MODE → display → NORM1 or NORM2.','Double precision is used internally; near-zero notation thresholds follow NORM1/NORM2 conventions.'),
 'Multi-statement command :':('Implemented','SHIFT+Ans inserts : or use FUNCTIONS. Enter 2+3:ans*2 and tap =.','Up to 20 top-level statements; Ans chains within the evaluation.'),
 'Decimal ↔ degrees radians':('Implemented','FUNCTIONS → angledeg(x), anglerad(x) or anglegrad(x); or postfix ° to force a degree value.','Converts source angle to the active DEG/RAD/GRAD setting.'),
 'Equation exact symbolic result':('Partial','EQN → Exact quadratic roots; enter integer coefficients a,b,c.','Quadratic equations with bounded integer coefficients only. No general symbolic CAS.'),
 'Polar notation ∠ in expression':('Implemented','SHIFT+ENG inserts ∠; enter 2∠30 in DEG. Or FUNCTIONS → pol(r,theta).','Negative polar magnitudes are rejected; result is stored in rectangular complex form.'),
 'Polynomial degree five and above':('Partial','EQN → Polynomial degree 5, 6, 7 or 8; enter highest-power-first coefficients.','Numerical roots only through degree 8. Higher degrees and ill-conditioned roots remain unsupported.'),
 'Named matrices MatA / MatB / MatC':('Implemented','MATRIX → Store / edit MatA, MatB, or MatC. In an operation form type MatA or MatB instead of numeric entries.','Three local persistent registers; expressions use MATRIX operation dialogs, not the normal COMP parser.'),
 'Persistent VctA,VctB,VctC':('Implemented','VECTOR → Store / edit VctA/VctB/VctC. Use these names as vector fields in operations.','Three local persistent registers; VECTOR mode forms resolve names.'),
 'STAT standardize x▶t':('Implemented','STAT → Standardize x ▶ t or choose z-score from last dataset after 1-variable statistics.','Data-derived score is session-local; population standard deviation is used.'),
 'Probability distributions BINOM/POISSON':('Extra','STAT → Binomial PMF/CDF or Poisson PMF/CDF.','Additional function not on the original fx-991ES eight-mode model. Parameters are bounded; Poisson lambda ≤700.'),
 'Direct base-n arithmetic':('Implemented','BASE-N → Direct arithmetic; select BIN/OCT/DEC/HEX and enter e.g. FF+1.','Uses signed 32-bit results with wraparound; the expression is entered in an Android form.'),
 'Two-function f(x),g(x)':('Extra','TABLE → Enter f(x) and optional g(x), then start, end and step.','Both columns are evaluated; 100 rows maximum. This extends the original model.'),
 'Physical key sequence parity':('Partial','Use physical-style keys, SHIFT and ALPHA; SHIFT+7 opens constants and SHIFT+8 unit conversions.','Many original SHIFT legends and multi-step EQN/MATRIX/VECTOR workflows still differ.'),
 'Haptics/key sounds':('Implemented','SHIFT+MODE → toggle key vibration or key sound.','User-selectable local preference; hardware haptic support varies.'),
 'Landscape layout':('Implemented','Rotate the phone to landscape; the LCD and keypad reflow into separate panels.','Responsive viewport-aware layout has passed geometry checks; physical device testing is pending.'),
}
for row in rows:
    update=updates.get(row['function'])
    if update:row['status'],row['how_to_use'],row['notes']=update

for entry in [
 ('COMP / controls','Angle degree postfix °','Use a degree value inside a RAD calculation.','sin(30°), RAD','0.5','Implemented','Angles are converted to the selected calculation unit.'),
 ('COMP / controls','Persistent decimal/scientific display preferences','Choose FIX / SCI / NORM1 / NORM2 in SETUP.','π FIX4','3.1416','Implemented','Display-only rounding; not exact decimal arithmetic.'),
 ('COMP / controls','Ans chain across statements','SHIFT+Ans creates : and Ans refers to previous statement output.','2+3:ans*2','5 then 10','Implemented','Up to 20 statements.'),
 ('CMPLX','pol(r,theta) direct entry','FUNCTIONS → pol(r,theta), e.g. pol(2,30) in DEG.','pol(2,30)','√3 + i (approximately)','Implemented','Angle uses current unit.'),
 ('CMPLX','rect(x,y) complex constructor','FUNCTIONS → rect(x,y).','rect(3,4)','3+4i','Implemented','Rectangular real and imaginary inputs.'),
 ('EQN','Exact integer-coefficient quadratic','EQN → Exact quadratic roots; coefficients a,b,c.','1,0,-2','x₁=√2, x₂=−√2','Partial','Exact for bounded integer-coefficient quadratics; not a general symbolic solver.'),
 ('EQN','Numerical polynomial degrees 5–8','EQN → polynomial degree 5–8; coefficients highest degree first.','x^5−1','five complex roots','Extra','Root-finding is numerical and may fail for ill-conditioned/repeated roots.'),
 ('STAT','Binomial PMF and CDF','STAT → Binomial, enter n,k,p.','n=5,k=2,p=.5','PMF=.3125, CDF=.5','Extra','n≤10000; approximate floating point.'),
 ('STAT','Poisson PMF and CDF','STAT → Poisson, enter k and λ.','k=2,λ=3','PMF≈.22404, CDF≈.42319','Extra','λ≤700; approximate floating point.'),
 ('BASE-N','Base expression operators','BASE-N → Direct arithmetic; supports +,−,×,÷,%,AND,OR,XOR,NOT,<<,>>.','HEX: FF+1','100','Implemented','Expressions operate on signed 32-bit words.'),
 ('MATRIX','Persistent Mat register encoding','MATRIX → Store / edit MatA/B/C and View saved matrices.','MatA=1,2;3,4','preserved after restart','Implemented','Local device preferences, not cloud sync.'),
 ('VECTOR','Persistent Vct register encoding','VECTOR → Store / edit VctA/B/C and View saved vectors.','VctA=3,4','preserved after restart','Implemented','Local device preferences, not cloud sync.'),
 ('App / fidelity','Android 10 minimum SDK configuration','Gradle minSdk=29 and compileSdk=35.','Android 10','installable subject to device validation','Partial','Source-level configuration checked; actual Android 10 emulator/device installation not yet verified.'),
 ('App / fidelity','Automatic JDK selection for Windows builds','build_windows.ps1 selects installed JDK 17–22 and ignores Java 27.','Java 27 on PATH','compatible JDK used when available','Implemented','A supported JDK must be installed locally. Full Windows build still requires verification.'),
]:add(*entry)

# FX-991CW-inspired native app interfaces. Statuses describe source behavior, not device qualification.
for record in [
 ('App / fidelity','Two switchable calculator profiles','STYLE → ES or CW; switch without losing the current expression.','CW to ES','keypad changes','Implemented','Original-inspired designs, not an exact commercial trade dress reproduction.'),
 ('App / fidelity','Remember UI preference','Select STYLE → CW, quit and reopen.','CW','CW remains selected','Implemented','Profile stored in private Android preferences.'),
 ('App / fidelity','Viewport-contained portrait fit','Display and keys scale to the measured app viewport with no scrolling.','360 × 640 dp','entire body visible','Implemented','Actual key sizes on small devices need device usability validation.'),
 ('App / fidelity','Landscape two-panel keypad','Rotate to landscape; LCD on left, keys on right.','960 × 540','two panels','Implemented','Dynamic mathematical aspect fitting tested; touchscreen device validation pending.'),
 ('App / fidelity','Tap LCD for full answer','Tap the calculator LCD region to open a selectable full-size result dialog.','long expression','unclipped output','Implemented','Selectable native TextView.'),
 ('App / fidelity','Native accessible keypad fallback','SETUP → Accessible native-keypad mode.','TalkBack','individual native buttons','Implemented','Full-key Canvas accessibility remains partial.'),
 ('CW controls','CW HOME icon app launcher','Switch STYLE to CW, then tap HOME or APPS.','HOME','13 app choices','Implemented','Native accessible buttons in 3-column rows.'),
 ('CW controls','CW SETTINGS key','Tap SETTINGS on CW keypad.','SETTINGS','degree/format/feedback settings','Implemented','Custom settings, not identical firmware menus.'),
 ('CW controls','CW CATALOG key','Tap CATALOG and select a mathematical function.','CATALOG','function entry','Implemented','Catalog is a flat list, not every physical hierarchical menu.'),
 ('CW controls','CW TOOLS key','Tap TOOLS for current-mode features.','TOOLS','distribution/sheet/ratio/etc.','Implemented','Menu-based interface.'),
 ('CW controls','CW FORMAT key','Tap FORMAT to switch fraction/decimal or numeric format.','FORMAT','format options','Implemented','Exact surd/MathIO output remains incomplete.'),
 ('CW controls','CW FUNCTION memory f(x), g(x)','FUNCTION → Define f(x)/g(x), evaluate, insert or use in TABLE.','f(x)=x²','f(3)=9','Implemented','Expressions stored between app launches; no symbolic algebra.'),
 ('CW controls','CW VARIABLE Z memory','VARIABLE menu shows A–F, X, Y, Z and M.','Z=3','stored memory','Implemented','M is an extra ES-style independent memory.'),
 ('CW / Distribution','Normal probability density','HOME → Distribution → Normal PD; enter x, μ, σ.','x=0, μ=0, σ=1','0.39894228','Implemented','σ > 0; IEEE double precision.'),
 ('CW / Distribution','Normal interval probability','HOME → Distribution → Normal CD; enter lower, upper, μ, σ.','−1.96≤X≤1.96','≈0.950004','Implemented','Numerical integration/approximation; tails may lose precision.'),
 ('CW / Distribution','Inverse normal CDF','HOME → Distribution → Inverse Normal; enter left-tail area, μ, σ.','area=0.975, μ=0, σ=1','≈1.959964','Implemented','Bisection using numerical normal CDF; extreme tails approximate.'),
 ('CW / Distribution','Binomial probability density','HOME → Distribution → Binomial PD; enter k,n,p.','k=2 n=5 p=.5','0.3125','Implemented','Integer 0 ≤ k ≤ n ≤10000.'),
 ('CW / Distribution','Binomial cumulative','HOME → Distribution → Binomial CD; enter k,n,p.','k=2 n=5 p=.5','0.5','Implemented','Double precision.'),
 ('CW / Distribution','Poisson probability density','HOME → Distribution → Poisson PD; enter k,λ.','k=2 λ=3','≈0.22404','Implemented','λ limited to 700.'),
 ('CW / Distribution','Poisson cumulative','HOME → Distribution → Poisson CD; enter k,λ.','k=2 λ=3','≈0.42319','Implemented','λ limited to 700.'),
 ('CW / Inequality','Polynomial inequalities degrees 1–4','HOME → Inequality; enter coefficients and >,>=,<,<= against zero.','x²−1 ≥0','x≤−1 or x≥1','Implemented','Sign-chart solution for real roots; near-multiple ill-conditioned roots are approximate.'),
 ('CW / Ratio','Proportion A:B = X:D','HOME → Ratio; choose unknown numerator.','2:3=X:9','X=6','Implemented','B cannot be zero.'),
 ('CW / Ratio','Proportion A:B = C:X','HOME → Ratio; choose unknown denominator.','2:3=9:X','X=13.5','Implemented','A and B cannot be zero.'),
 ('CW / Spreadsheet','Cell addresses A1 through E45','HOME → Spreadsheet → Edit cell; choose address and value/formula.','A1=2','2','Implemented','5×45 cell storage with 170 populated cell cap.'),
 ('CW / Spreadsheet','Cell formula references','Use e.g. A1=2; A2 = =A1*3.','=A1*3','6','Implemented','Cell formulas support relative references during Copy/Fill; the full gesture-driven grid and clipboard are not yet available.'),
 ('CW / Spreadsheet','SUM / MEAN / MIN / MAX ranges','Use =SUM(A1:A4), =MEAN(A1:A4), etc.','SUM(A1:A2), 2,3','5','Implemented','Simple rectangular ranges, finite real results.'),
 ('CW / Spreadsheet','Circular reference handling','A1 = =B1 and B1 = =A1 yields an error.','A1↔B1','Circular reference','Implemented','Cycle detection, no iterative convergence.'),
 ('CW / Spreadsheet','Spreadsheet visible cell grid','HOME → Spreadsheet → View a page of rows.','row 1..6','row readout','Partial','Native form and text page rather than 45×5 touch grid with cell cursor.'),
 ('CW / Spreadsheet','Spreadsheet cell copy and fill','HOME → Spreadsheet → Copy / Fill; relative references adjust to the destination.','B1:=A1*3 to B2','=A2*3','Implemented','Relative copy and rectangular fill supported. Full interactive grid selection and cut/paste clipboard remain absent.'),
 ('CW / Math Box','Coin toss simulation','HOME → Math Box → Coin toss; enter 1–3 coins and 1–250 tosses.','2 coins × 20','heads distribution','Implemented','Pseudorandom simulation; not cryptographic randomness.'),
 ('CW / Math Box','Dice roll simulation','HOME → Math Box → Dice roll; enter 1–3 dice and 1–250 rolls.','2 dice × 20','sum frequencies','Implemented','Pseudorandom simulation with 6-sided dice.'),
 ('CW / Math Box','Number line','HOME → Math Box → Number line opens inequality input.','x²−1≥0','interval text','Partial','Text interval output, not an interactive plotted number line.'),
 ('CW / Math Box','Unit circle','HOME → Math Box → Unit circle; enter angle.','30°','sin=0.5, cos≈0.866','Partial','Numeric trigonometric values, not an editable unit-circle graphic.'),
 ('CW / Extras','Prime factorization','CW FORMAT → Prime factors or CW TOOLS → Prime factorization.','360','2³×3²×5','Implemented','Works on integers 2 through 10^12.'),
 ('CW / Extras','QR graph handoff','Physical CW uses QR to visualize on an external website.','graph QR','online visualization','Missing','Not available as an offline QR handoff in this build.'),
 ('CW / Extras','Full MathIO editor','Stacked fraction, root and integral input with two-dimensional cursor navigation.','stacked fraction','editable textbook layout','Missing','Plain expression editor retained; full 2D input remains future work.'),
]: add(*record)

# v1.3 changes: a true full-window calculator and live LCD interaction.
release_updates={
 'Percentage %':('Implemented','Use ES SHIFT+log□ (function catalog) → % percent, or CW CATALOG → % percent.','Do not use SHIFT+÷ in the ES profile: that now inserts ncr( like the physical shortcut.'),
 'nCr':('Implemented','ES SHIFT+÷ inserts ncr(; enter n, comma, r, and close ). Or choose nCr in the function catalog.','Combination of n objects taken r at a time.'),
 'nPr':('Implemented','ES SHIFT+× inserts npr(; enter n, comma, r, and close ). Or choose nPr in the function catalog.','Permutation count.'),
 'Two switchable calculator profiles':('Implemented','ES: SHIFT then MODE, choose Change calculator style. CW: SETTINGS → Change calculator style.','The choice is made using the drawn calculator keys; no bottom STYLE bar.'),
 'Remember UI preference':('Implemented','Select the preferred ES or CW profile using the physical-style SETTINGS keys; reopen NovaCalc.','Profile is saved in Android private preferences.'),
 'Viewport-contained portrait fit':('Implemented','The whole CalculatorSkin fills the Android viewport in immersive mode, without a footer.','Two-axis scaling fills the viewport without letterboxing. Physical key size on very small phones is still device-dependent.'),
 'Landscape two-panel keypad':('Implemented','Rotate the device: the LCD and navigation pad appear at left and all keys at right.','Separate ES and CW landscape coordinate maps; static collision checks pass. Device testing is required.'),
 'CW HOME icon app launcher':('Implemented','CW: HOME draws the app menu in the LCD. Use arrow keys and OK/EXE, number keys 1–6 on the visible page, or tap an app tile.','There are three pages with 13 entries. No external HOME dialog.'),
 'CW / Spreadsheet visible cell grid':('Partial','CW HOME → Spreadsheet. Navigate the LCD grid using arrows; EXE or tap the selected cell to edit. TOOLS opens Copy/Fill.','Real 5-column, four-visible-row LCD cursor with vertical scrolling to row 45. Cell editing still uses native Android forms; full firmware parity is not claimed.'),
 'Spreadsheet visible cell grid':('Partial','CW HOME → Spreadsheet; arrows navigate A1:E45 and EXE edits the focused cell.','Grid and cursor are drawn in the calculator LCD; formulas use native forms, so this is not full physical keypad parity.'),
 'Number line':('Partial','CW HOME → Math Box → Number line; enter polynomial coefficients and inequality; solution regions and roots plot on LCD.','A numeric polynomial sign chart plot is implemented. Original CW gestures/visualization may differ.'),
 'Unit circle':('Partial','CW HOME → Math Box → Unit circle; enter angle and calculate to view the circle, point, sin and cos on LCD.','Full-circle graphic is drawn inside the LCD. It is not yet a continuous finger-draggable widget.'),
 'QR graph handoff':('Missing','CW TOOLS → Plot f(x) offline provides a local numerical graph instead.','The physical calculator’s QR code/online ClassPad handoff remains unimplemented. Offline plotting is a separate extension.'),
 'Full MathIO editor':('Missing','Use a b/c and xʸ keys; simple numeric fractions and powers receive a display preview.','No fully navigable two-dimensional fraction, integral or root editor is implemented.'),
}
# v1.5 physical workflow corrections; these replace older generic/CSV instructions.
release_updates.update({
 'Variable memories A–F, X, Y':('Implemented',
      'ES: compute a value, SHIFT → RCL (STO), then its red-letter key. RCL then the red-letter key displays its value. CW uses VARIABLE or SHIFT-number shortcuts.',
      'Direct red-key STO/RCL and CW nine-variable memory list are enabled; A–F/x/y share persistent app registers.'),
 'ALPHA symbols':('Implemented',
      'ES ONLY: ALPHA then a red-letter key; for A use ALPHA + (-), for D use ALPHA + sin. CW has VARIABLE rather than an ALPHA key.',
      'ES alpha-letter legends and inserted tokens are tested.'),
 'SETUP angle':('Implemented',
      'ES: SHIFT MODE 3=Deg, 4=Rad, 5=Grad. CW: SETTINGS > Calc Settings > Angle Unit.',
      'Distinct ES and CW settings menus.'),
 'FIX display':('Implemented',
      'ES: SHIFT MODE 6 then a decimal digit. CW: SETTINGS > Calc Settings > Number Format > Fix then digit.',
      'Persistent result formatting; no claim of full natural output parity.'),
 'SCI display':('Implemented',
      'ES: SHIFT MODE 7 then digit (0 gives ten digits). CW: SETTINGS > Calc Settings > Number Format > Sci then digit.',
      'Display-only scientific formatting.'),
 'NORM display':('Implemented',
      'ES: SHIFT MODE 8 then 1/2. CW: SETTINGS > Calc Settings > Number Format > Norm then 1/2.',
      'Persistent output display setting.'),
 'Two switchable calculator profiles':('Implemented',
      'First-launch ES/CW chooser; ES SHIFT MODE 9 > Change NovaCalc style; CW SETTINGS > System Settings > Change NovaCalc style.',
      'NovaCalc-specific paths are labelled as extensions, not original Casio operations.'),
 'Remember UI preference':('Implemented',
      'Settings save the last selected skin; NovaCalc asks ES/CW again at cold launch.',
      'Style preference persisted locally.'),
 'CW / Spreadsheet visible cell grid':('Partial',
      'CW HOME > Spreadsheet; arrows select the cell, EXE edits, TOOLS copies/fills; grid remains LCD-only.',
      'Five columns and 45 rows; not all original edit/clipboard gestures are reproduced.'),
 'QR graph handoff':('Missing',
      'CW SHIFT + x (QR label) offers offline numerical function plotting as a substitute.',
      'Actual QR code handoff to Casio graph service is absent.'),
})
for record in rows:
    if record['group']=='STAT' and record['function'] not in ('Normal distribution P(t)','Normal distribution Q(t)','Normal distribution R(t)'):
        record['how_to_use']='ES MODE > 3 STAT or CW HOME > Statistics; select 1/2-variable type. Enter one value per LCD cell with arrows and =/EXE, then open ES SHIFT 1 or CW TOOLS results.'
        if record['function']=='Frequency STAT data':
            record['how_to_use']='Enable Freq in SETUP/SETTINGS or STAT TOOLS; edit x/Freq or x/y/Freq table cells and open results.'
for entry in [
 ('App / fidelity','Colored SHIFT and ALPHA physical buttons','ES SHIFT is gold and ES ALPHA pink; CW SHIFT is gold with gold secondary labels.','ES SHIFT+sin','asin(','Implemented','Physical-key color rendering is source-checked; physical-device color review pending.'),
 ('ES / memory','ES direct STO/RCL letter prompt','Compute Ans; SHIFT+RCL (STO), then red-letter key; plain RCL then red-letter key recalls.','5 STO A','A=5','Implemented','A–F, X, Y and M red legends use physical positions.'),
 ('CW controls','CW SHIFT variable shortcuts','SHIFT+4/5/6=A/B/C; SHIFT+1/2/3=D/E/F; SHIFT+0/./×10ˣ=x/y/z.','SHIFT+4','A','Implemented','All nine SHIFT mappings tested independently.'),
 ('CW controls','CW nested SETTINGS and BACK','SETTINGS > Calc Settings / System Settings / Reset; BACK returns one level.','SETTINGS > Calc Settings > Angle Unit','Degree/Radian/Gradian','Implemented','Some original system/format settings remain unavailable.'),
 ('STAT','LCD statistics table input','ES MODE 3 or CW HOME Statistics; select type, enter per-cell x/y/frequency, use arrows/EXE and results.','x=1,2,3','mean=2','Implemented','Replaces comma-separated STAT input; weighted and regression calculations tested.'),
]:add(*entry)

for item in rows:
    if item['function'] in release_updates:
        item['status'],item['how_to_use'],item['notes']=release_updates[item['function']]
    if item['function']=='ALPHA symbols':
        item['example']='ES: ALPHA + (-)'
        item['expected']='A memory variable entered'
for entry in [
 ('App / fidelity','True immersive fullscreen without bottom bar','Open NovaCalc; all screen space belongs to the calculator body.','Android 10–15','no bottom toolbar','Implemented','Navigation/status bars are hidden in immersive sticky mode and may temporarily reappear on system gestures.'),
 ('App / fidelity','Four independent key geometries','Choose ES/CW and portrait/landscape; key grid reflows and inverse hit mapping follows both axes.','360 × 640 and 960 × 540','no overlap','Implemented','Static layout checks across 6 viewports, not on-device touch validation.'),
 ('CW controls','CW HOME LCD cursor and paging','HOME, arrows, OK/EXE; tap a tile to launch.','HOME → Distribution','opens app','Implemented','All 13 apps fit in three 2-column LCD pages; navigation is calculator-operated.'),
 ('CW / Spreadsheet','CW LCD navigable grid','HOME → Spreadsheet, arrows to navigate, EXE to edit.','A1=2, A2==A1*3','A2=6','Partial','Five columns × 45 rows, with four rows visible at a time; full firmware clipboard/editor remains different.'),
 ('CW / Math Box','Unit circle drawn on LCD','HOME → Math Box → Unit circle; enter the current-unit angle.','30°','cos≈0.866, sin=0.5','Partial','Plots axes, circle, radial line, point and sin/cos values; not finger-draggable.'),
 ('CW / Math Box','Number line with solution bands','HOME → Math Box → Number line; enter coefficients and inequality.','x²−1≥0','marked solution regions','Partial','Graphical numerical sign chart for degree 1–4; not fully identical to commercial screen controls.'),
 ('CW / Extras','Offline graph of f(x)','Long-press NovaCalc header → CALC/Graph extras → Offline graph; enter function and x limits.','x², -3 to 3','LCD plot','Extra','201-sample function plot with domain gaps, no network/QR. 44 standalone graph checks.'),
]:add(*entry)

csv_path=DOCS/'function_inventory.csv'
with csv_path.open('w',newline='',encoding='utf-8') as f:
    w=csv.DictWriter(f,fieldnames=['group','function','how_to_use','example','expected','status','notes']);w.writeheader();w.writerows(rows)

css='''<style>body{font-family:system-ui,-apple-system,Arial,sans-serif;color:#253044;background:#f7f8fb;margin:0;line-height:1.55}header{background:#293349;color:white;padding:28px 18px}main{max-width:880px;margin:0 auto;padding:14px 20px 50px}h1{font-size:27px;line-height:1.2;margin:0 0 8px}h2{font-size:21px;margin-top:28px;border-bottom:2px solid #dce2eb;padding-bottom:9px}h3{font-size:16px;margin:0 0 6px}p,li{font-size:15px}nav a{display:inline-block;background:#e4ebf1;color:#1f4367;padding:6px 12px;margin:4px;border-radius:12px;text-decoration:none;font-size:14px}article{background:#fff;border:1px solid #dfe4ed;border-radius:12px;margin:10px 0;padding:15px;box-shadow:0 1px 2px #0001}small{font-size:13px;color:#566273}.tag{display:inline-block;font-size:12px;background:#eaf1f3;padding:2px 8px;border-radius:8px;color:#244e52;margin-left:6px}.partial{background:#fff1d2;color:#805a00}.missing{background:#ffe0df;color:#902b28}.extra{background:#ede8ff;color:#6240a6}.code{font-family:monospace;background:#edf0f4;padding:3px 7px;border-radius:4px;display:inline-block;max-width:100%;overflow-wrap:anywhere}.notice{background:#fff3d8;border-left:4px solid #dfab3e;padding:12px;border-radius:6px}table{border-collapse:collapse;width:100%}td,th{border-bottom:1px solid #dee3ea;padding:10px;text-align:left}th{background:#e6edf4}</style>'''
def head(title,desc):return '<!doctype html><html lang="en"><head><meta charset="utf-8"><meta name="viewport" content="width=device-width,initial-scale=1">'+css+'</head><body><header><h1>'+html.escape(title)+'</h1><p>'+html.escape(desc)+'</p></header><main>'
def finish():return '</main></body></html>'
def esc(s):return html.escape(str(s))

by=defaultdict(list)
for row in rows:by[row['group']].append(row)
count=Counter(r['status'] for r in rows)
nav='<nav>'+''.join(f'<a href="#{g.replace(" ","_").replace("/", "")}">{esc(g)}</a>' for g in by)+'</nav>'
out=head('Function-by-function reference','NovaCalc Android 1.5 • Offline function explanations, examples, operation and implementation status')
out+='<div class="notice">These instructions describe the app as implemented, not the proprietary Casio keypad. Use the AUDIT tab to check areas that differ from the physical calculator.</div>'+nav
for g,items in by.items():
    out+=f'<section id="{g.replace(" ","_").replace("/", "")}"><h2>{esc(g)} ({len(items)})</h2>'
    for r in items:
        cl=r['status'].lower();out+=f'<article><h3>{esc(r["function"])} <span class="tag {cl}">{esc(r["status"])}</span></h3><p>{esc(r["how_to_use"])}</p><p>Example: <span class="code">{esc(r["example"])}</span><br>Result: <strong>{esc(r["expected"])}</strong></p>'
        if r['notes']:out+=f'<small>Note: {esc(r["notes"])}</small>'
        out+='</article>'
    out+='</section>'
out+=finish();(ASSETS/'functions.html').write_text(out,encoding='utf-8')

out=head('Feature coverage audit','Original fx-991ES and fx-991CW vs NovaCalc v1.5 • Verified capability vs work in progress')
out+='<p class="notice"><strong>Not full Casio fx-991ES parity.</strong> All eight ES modes and thirteen CW HOME app entry points exist, but the app does not duplicate every historical function, display editor, or key sequence. “Implemented” means source exists; numerical tests cover representative cases, not every row individually.</p>'
out+=f'<h2>Audited inventory: {len(rows)} entries</h2><p>Implemented: {count["Implemented"]} • Partial: {count["Partial"]} • Missing: {count["Missing"]} • Additional features: {count["Extra"]}</p>'
out+='<p>Each constant and each conversion direction counts as an entry. The original commercial “function count” is not the number of independent screens; this inventory cannot be treated as a 1:1 count of its marketed functions.</p>'
out+='<table><tr><th>Mode</th><th>Coverage</th><th>Key limitations</th></tr>'
coverage=[
('COMP','Extensive','Persistent FIX/SCI/NORM1/2 and multi-statements; no full natural two-dimensional MathIO editing.'),
('CMPLX','Core','Inline polar ∠ and pol()/rect() provided; complex arithmetic is floating-point.'),
('STAT','Core + extras','Frequency-weighted stats, regression, z-score, normal P/Q/R and binomial/Poisson extensions.'),
('BASE-N','Core','Direct signed 32-bit arithmetic in LCD input fields; key sequences differ from original.'),
('EQN','Core + extras','2/3/4 linear, polynomial degree 2–8 numerical, bounded exact quadratic mode.'),
('MATRIX','Core + extras','Persistent MatA/B/C registers supported in keypad-driven LCD input fields.'),
('TABLE','Core + extra','Optional second g(x), 100 row maximum.'),
('VECTOR','Core + extras','Persistent VctA/B/C registers supported in keypad-driven LCD input fields.'),
]
for mode,status,note in coverage:out+=f'<tr><td>{esc(mode)}</td><td>{esc(status)}</td><td>{esc(note)}</td></tr>'
out+='</table><h2>Incomplete or missing items</h2>'
for r in rows:
    if r['status'] in ['Partial','Missing']:
        out+=f'<article><h3>{esc(r["group"])} → {esc(r["function"])} <span class="tag {r["status"].lower()}">{r["status"]}</span></h3><p>{esc(r["notes"] or r["how_to_use"])}</p></article>'
out+='<h2>Verification</h2><p>Pure Java mathematical engine checks and Android Java source-signature checks are included in the project scripts. This environment does not contain an Android SDK/Gradle installation; an actual Android Studio build, emulator run, screenshots, accessibility testing and device taps remain unverified.</p>'
out+='<h2>Authoritative original references</h2><p><a href="https://www.casio.com/content/dam/casio/global/support/manuals/calculators/pdf/004-en/f/fx-115ES_991ES_EN.pdf">Original fx-991ES user guide</a>, <a href="https://www.casio.com/content/dam/casio/global/support/manuals/calculators/pdf/004-en/f/fx-570_991ES_PLUS_EN.pdf">fx-991ES PLUS guide</a>, and <a href="https://support.casio.com/global/en/calc/manual/fx-570CW_991CW_en/">fx-991CW online manual</a>. Manuals are owned by Casio and are not bundled.</p>'
out+=finish();(ASSETS/'audit.html').write_text(out,encoding='utf-8')

# Markdown summary and full per-function Markdown reference for offline desktop review.
with (DOCS/'FUNCTION_REFERENCE.md').open('w',encoding='utf-8') as f:
    f.write('# Function-by-function reference\n\n')
    for g,items in by.items():
        f.write(f'\n## {g}\n\n')
        for r in items:
            f.write(f'### {r["function"]} — {r["status"]}\n\n{r["how_to_use"]}\n\nExample: `{r["example"]}` → {r["expected"]}.\n\n')
            if r['notes']:f.write(f'Note: {r["notes"]}\n\n')
with (DOCS/'FEATURE_AUDIT.md').open('w',encoding='utf-8') as f:
    f.write('# Feature coverage: fx-991ES reference vs NovaCalc 1.5\n\n')
    f.write('**Not full parity**. This is a non-affiliated original app that covers the eight main modes with important gaps noted below.\n\n')
    f.write(f'Inventory: {len(rows)} entries, {count["Implemented"]} implemented, {count["Partial"]} partial, {count["Missing"]} missing, {count["Extra"]} extensions. Each of 40 physical constants and 40 unit conversion directions has an individual entry.\n\n')
    f.write('| Mode | Coverage | Limitations |\n|---|---|---|\n')
    for a,b,c in coverage:f.write(f'|{a}|{b}|{c}|\n')
    f.write('\n## CW app coverage (updated in 1.4)\n\nAll 13 HOME apps have an entry point. Distribution, Ratio and basic Inequality solving have dedicated numerical engines. Spreadsheet uses a navigable LCD grid, and Math Box draws unit-circle/number-line plots. Operation pickers and forms now use keypad-driven LCD screens; full firmware parity is not yet achieved. An Android 10 device test is still required.\n\n## Missing or partial functionality\n\n')
    for r in rows:
        if r['status'] in ('Missing','Partial'):f.write(f'- **{r["function"]} ({r["status"]})**: {r["notes"] or r["how_to_use"]}\n')
    f.write('\n## Sources\n\n- https://www.casio.com/content/dam/casio/global/support/manuals/calculators/pdf/004-en/f/fx-115ES_991ES_EN.pdf\n- https://www.casio.com/content/dam/casio/global/support/manuals/calculators/pdf/004-en/f/fx-570_991ES_PLUS_EN.pdf\n- https://support.casio.com/global/en/calc/manual/fx-570CW_991CW_en/\n')

print('Generated',len(rows),'function entries',dict(count))
