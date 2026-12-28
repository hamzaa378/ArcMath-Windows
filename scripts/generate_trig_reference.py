#!/usr/bin/env python3
"""Independent degree/gradian trig, small-radian trig and inverse trig fixture.
Large-radian reduction around the stored device pi is separately tested;
the true firmware's reduction precision is not assumed here.
"""
import csv, decimal as d, random, pathlib
import mpmath as m
m.mp.dps=200
r=random.Random(426231552)
out=pathlib.Path(__file__).resolve().parents[1]/'desktop/tests/fixtures/trig_reference.csv'
def rounded(x,p):
    with d.localcontext() as c:
        c.prec=p;c.rounding=d.ROUND_HALF_UP
        return +d.Decimal(str(x))
funcs={'sin':m.sin,'cos':m.cos,'tan':m.tan,'asin':m.asin,'acos':m.acos,'atan':m.atan}
rows=[]
for p in (15,23):
 for angle in ('DEG','GRAD','RAD'):
  turn=360 if angle=='DEG' else 400 if angle=='GRAD' else None
  def add(f,value):
   a=rounded(value,p)
   x=m.mpf(str(a))
   if f in ('sin','cos','tan'):
    if turn:
     # True exact quadrant multiples: do not use a nearly zero mpmath
     # residual of sin(pi) as the reference.
     q=a/(d.Decimal(turn)/4)
     if q==q.to_integral():
      k=int(q)%4
      if f=='tan' and k%2:return
      v=m.mpf(([0,1,0,-1] if f=='sin' else [1,0,-1,0] if f=='cos' else [0,0,0,0])[k])
     else:v=funcs[f](x*2*m.pi/turn)
    else:v=funcs[f](x)
   else:
    v=funcs[f](x)
    if turn:v=v*turn/(2*m.pi)
   if abs(v)>m.mpf('9.999999999e99'):return
   exp=rounded(m.nstr(v,170),p)
   # The model rounds its internal result before applying the range gate.
   if abs(exp)<d.Decimal('1e-99'):exp=d.Decimal(0)
   rows.append((p,angle,f,str(a),str(exp)))
  for _ in range(60):
   x=d.Decimal(r.randrange(-89999999999999999,89999999999999999)).scaleb(-7) if turn else d.Decimal(r.randint(-70000000,70000000)).scaleb(-8)
   if turn and abs(x)>=d.Decimal(9e9 if angle=='DEG' else 1e10):continue
   for f in ('sin','cos','tan'):add(f,x)
   y=d.Decimal(r.randrange(-99999999999999,99999999999999)).scaleb(-14)
   for f in ('asin','acos','atan'):add(f,y)
  for k in range(1,p-1):
   z=d.Decimal(1).scaleb(-k)
   for f in ('asin','acos'):add(f,d.Decimal(1)-z);add(f,-d.Decimal(1)+z)
   add('atan',z);add('atan',-z);add('atan',d.Decimal(1).scaleb(k))
   if turn:
    quarter=d.Decimal(turn)/4
    for f in ('sin','cos','tan'):
     add(f,quarter-z);add(f,quarter+z)
  for x in ['1e-99','-1e-99','1e-80','-1e-80','1e-40','-1e-40','0']:
    for f in funcs:add(f,x)
with out.open('w',newline='') as stream:
 w=csv.writer(stream);w.writerow(('digits','angle','function','input','expected'));w.writerows(rows)
print(f'{len(rows)} reference rows in {out.name}')
