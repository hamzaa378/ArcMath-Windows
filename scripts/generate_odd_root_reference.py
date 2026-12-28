#!/usr/bin/env python3
"""Independent rational-domain and numerical power/root references."""
import csv,decimal as d,random,pathlib, fractions
import mpmath as m
m.mp.dps=120
rng=random.Random(426231555)
out=pathlib.Path(__file__).resolve().parents[1]/'desktop/tests/fixtures/odd_root_reference.csv'
rows=[]
for p in (15,23):
 with d.localcontext() as ctx:
  ctx.prec=p;ctx.rounding=d.ROUND_HALF_UP
  for kind in ('power','root'):
   for _ in range(350):
    base=rng.randrange(2,10**10)
    small=rng.randrange(1,10000)
    large=rng.randrange(10001,10**9)
    if rng.randrange(2):small=-small
    n,den=(small,large) if kind=='power' else ((-large if small<0 else large),abs(small))
    ratio=fractions.Fraction(n,den)
    exponent=d.Decimal(n)/d.Decimal(den)
    if kind=='root':exponent=d.Decimal(1)/exponent
    rational=ratio if kind=='power' else 1/ratio
    expression=f'(-{base})^({n}/{den})' if kind=='power' else f'root(-{base},{n}/{den})'
    if rational.denominator%2==0: rows.append((p,kind,expression,'ERROR'));continue
    value=m.power(base,m.mpf(str(exponent)))
    if rational.numerator%2:value=-value
    expected=+d.Decimal(m.nstr(value,100))
    if abs(expected)<d.Decimal('1e-99'):expected=d.Decimal(0)
    if abs(expected)>d.Decimal('9.999999999e99'):rows.append((p,kind,expression,'ERROR'));continue
    rows.append((p,kind,expression,str(expected)))
with out.open('w',newline='') as f:
 w=csv.writer(f,delimiter=';');w.writerow(('digits','kind','expression','expected'));w.writerows(rows)
print(len(rows),'rational domain and numerical references')
