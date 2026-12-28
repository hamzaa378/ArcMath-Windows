#!/usr/bin/env python3
"""Independent high precision polar/rectangular fixtures for physical profiles."""
import csv,decimal as d,random,pathlib
import mpmath as m
m.mp.dps=220
rng=random.Random(426231556)
out=pathlib.Path(__file__).resolve().parents[1]/'desktop/tests/fixtures/coordinate_reference.csv'
def model(v,p):
 with d.localcontext() as c:
  c.prec=p;c.rounding=d.ROUND_HALF_UP
  x=+d.Decimal(str(v))
  return d.Decimal(0) if abs(x)<d.Decimal('1e-99') else x
rows=[]
for p in (15,23):
 for angle in ('DEG','GRAD','RAD'):
  turn=360 if angle=='DEG' else 400 if angle=='GRAD' else None
  def decimal_value():
   return model(d.Decimal(rng.randrange(1000000,9999999)).scaleb(rng.randrange(-90,91)-6)*(1 if rng.randrange(2) else -1),p)
  def add(polar,a,b):
   a,b=model(a,p),model(b,p);x,y=m.mpf(str(a)),m.mpf(str(b))
   if polar:
    if x==0 and y==0:return
    r=m.sqrt(x*x+y*y);theta=m.atan2(y,x)
    # Exact model angles on axes/equal magnitudes use the published
    # internally stored pi, separately from general mathematical atan2.
    if turn:theta=theta*turn/(2*m.pi)
    elif x==0 or y==0 or abs(x)==abs(y):
     stored_pi=m.mpf('3.14159265358980' if p==15 else '3.1415926535897932384626')
     theta=theta/m.pi*stored_pi
    values=(r,theta)
   else:
    if turn:
     q=b/(d.Decimal(turn)/4)
     if q==q.to_integral():
      k=int(q)%4;values=(x*[1,0,-1,0][k],x*[0,1,0,-1][k])
     else:values=(x*m.cos(y*2*m.pi/turn),x*m.sin(y*2*m.pi/turn))
    else:values=(x*m.cos(y),x*m.sin(y))
   expected=[model(m.nstr(v,200),p) for v in values]
   if any(abs(v)>d.Decimal('9.999999999e99') for v in expected):return
   rows.append((p,angle,'Pol' if polar else 'Rec',str(a),str(b),*map(str,expected)))
  for _ in range(80):
   add(True,decimal_value(),decimal_value())
   rr=abs(decimal_value())
   aa=d.Decimal(rng.randrange(-899999999900000,899999999900000)).scaleb(-5) if turn else d.Decimal(rng.randrange(-700000,700000)).scaleb(-6)
   add(False,rr,aa)
  for u,v in [('1','1'),('1','-1'),('-1','1'),('-1','-1'),('0','1'),('0','-1'),('1','0'),('-1','0'),('1e99','1e-99'),('1e-99','1e99'),('-1e99','-1e-99')]:
   add(True,d.Decimal(u),d.Decimal(v))
  for rad,theta in [('1e99','1e-99'),('1e99','-1e-99'),('1e-99','0'),('5','0')]:
   add(False,d.Decimal(rad),d.Decimal(theta))
  if turn:
   for k in (1,-1,2,-2,3):
    add(False,d.Decimal('7'),d.Decimal(turn)*k/4)
with out.open('w',newline='') as f:
 w=csv.writer(f);w.writerow(('digits','angle','mode','a','b','first','second'));w.writerows(rows)
print(f'{len(rows)} coordinate pairs / {2*len(rows)} components')
