#!/usr/bin/env python3
"""Independent Python Decimal rectangular complex arithmetic fixture.
Physical results are rounded at the 15/23 digit operation boundary.
No proprietary firmware algorithm or last-digit behavior is implied.
"""
import csv, decimal as d, pathlib, random
rng=random.Random(426231605)
out=pathlib.Path(__file__).resolve().parents[1]/'desktop/tests/fixtures/complex_decimal_reference.csv'
rows=[]
LIMIT=d.Decimal('9.999999999e99')
MIN=d.Decimal('1e-99')
def physical(x,p):
 with d.localcontext() as c:
  c.prec=p;c.rounding=d.ROUND_HALF_UP
  x=+x
  return d.Decimal(0) if abs(x)<MIN else x
for p in (15,23):
 def sample():
  # Both cancellation-scale values and large/small magnitude combinations.
  a=d.Decimal(rng.randrange(10**(p-1),10**p)).scaleb(rng.randrange(-92,93)-p+1)
  return physical(a if rng.randrange(2) else -a,p)
 def add(op,a,b,c,e):
  a,b,c,e=[physical(x,p) for x in (a,b,c,e)]
  if op=='/' and c==0 and e==0:return
  with d.localcontext() as ctx:
   ctx.prec=500;ctx.rounding=d.ROUND_HALF_UP
   if op=='+':v=(a+c,b+e)
   elif op=='-':v=(a-c,b-e)
   elif op=='*':v=(a*c-b*e,a*e+b*c)
   else:
    den=c*c+e*e;v=((a*c+b*e)/den,(b*c-a*e)/den)
  x,y=[physical(value,p) for value in v]
  expression=f'({a}+({b})i){op}({c}+({e})i)'
  if abs(x)>LIMIT or abs(y)>LIMIT:rows.append((p,op,expression,'ERROR','ERROR'))
  else:rows.append((p,op,expression,str(x),str(y)))
 for op in ('+','-','*','/'):
  for _ in range(300):
   a,b,c,e=[sample() for j in range(4)];add(op,a,b,c,e)
  # Independent deliberately nearby components, same magnitude, both signs.
  with d.localcontext() as ctx:
   ctx.prec=500
   for exponent in (0,5,10,p-2,30,70,-30,-70):
    a=d.Decimal(10)**exponent;delta=d.Decimal(10)**(exponent-p+2)
    add(op,a+delta,a+delta,a,a)
    add(op,-a-delta,a+delta,-a,a)
with out.open('w',newline='') as f:
 w=csv.writer(f,delimiter=';');w.writerow(('digits','operation','expression','re','im'));w.writerows(rows)
print(len(rows),'complex paired reference cases')
