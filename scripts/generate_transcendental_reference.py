#!/usr/bin/env python3
"""Generate independent mpmath references for valid physical real functions.
The input and output rounding model uses the documented 15/23-digit widths;
this is a mathematical reference, not a dump of calculator firmware values.
Requires mpmath. Seed and generation are intentionally fixed.
"""
import csv, decimal as d, random, pathlib
import mpmath as m
m.mp.dps=180
r=random.Random(426231550)
out=pathlib.Path(__file__).resolve().parents[1]/'desktop/tests/fixtures/transcendental_reference.csv'
def round_model(x,p):
    with d.localcontext() as c:
        c.prec=p;c.rounding=d.ROUND_HALF_UP
        return +d.Decimal(str(x))
def exp_value(a): return m.exp(a)
functions={'ln':m.log,'log':m.log10,'exp':exp_value,'sinh':m.sinh,'cosh':m.cosh,'tanh':m.tanh,'asinh':m.asinh,'acosh':m.acosh,'atanh':m.atanh}
rows=[]
for digits in (15,23):
    def add(function, value):
        a=round_model(value,digits)
        if function=='exp' and a==1: expected=d.Decimal('2.71828182845904' if digits==15 else '2.7182818284590452353602')
        else:
            v=functions[function](m.mpf(str(a)))
            if not m.isfinite(v) or abs(v)>m.mpf('9.999999999e99'):return
            expected=round_model(m.nstr(v,150),digits)
            if abs(expected)<d.Decimal('1e-99'):expected=d.Decimal(0)
        rows.append((digits,function,str(a),str(expected)))
    def positive_decimal():
        return d.Decimal(r.randrange(10**(digits-1),10**digits)).scaleb(r.randint(-99,99)-digits+1)
    # independent sets, including cancellation and published limits.
    for _ in range(80):
        x=min(positive_decimal(),d.Decimal('9.999999999e99'))
        for f in ('ln','log'):add(f,x)
        add('exp',d.Decimal(r.randrange(-230000000,230000001))/d.Decimal(1000000))
        h=d.Decimal(r.randrange(-230000000,230000001))/d.Decimal(1000000)
        for f in ('sinh','cosh'):add(f,h)
        h=x if r.randrange(2) else -x
        add('tanh',h);add('asinh',min(d.Decimal('4.999999999e99'),max(d.Decimal('-4.999999999e99'),h)))
        add('acosh',max(d.Decimal(1),min(x,d.Decimal('4.999999999e99'))))
        add('atanh',d.Decimal(r.randrange(-9999999999,9999999999))/d.Decimal(10**10))
    for k in range(1,digits):
        a=d.Decimal(1).scaleb(-k)
        for f in ('ln','log','acosh'):add(f,d.Decimal(1)+a)
        for f in ('ln','log'):add(f,d.Decimal(1)-a)
        for f in ('exp','sinh','cosh','tanh','asinh','atanh'):
            if f!='atanh' or a<=1:
                add(f,a);add(f,-a)
    for x in ['.9999999999','.9999999998','-.9999999999','-.9999999998']:
        add('atanh',x)
    for x in ['1e-99','-1e-99','1e-80','-1e-80','1e-40','-1e-40','20','-20','25','-25','30','-30','100','-100']:
        for f in ('sinh','cosh','tanh','asinh','exp'):add(f,x)
    for _ in range(120):
        # Positive-base noninteger powers, avoid out-of-range intermediate.
        a=round_model(d.Decimal(r.randrange(1,10000000)).scaleb(-4),digits)
        b=round_model(d.Decimal(r.randrange(-1500000,1500000)).scaleb(-5),digits)
        if b==int(b):continue
        v=m.power(m.mpf(str(a)),m.mpf(str(b)))
        if abs(v)>m.mpf('9.999999999e99'):continue
        expected=round_model(m.nstr(v,150),digits)
        if abs(expected)<d.Decimal('1e-99'):expected=d.Decimal(0)
        rows.append((digits,'power',f'{a}|{b}',str(expected)))
with out.open('w',newline='') as stream:
    writer=csv.writer(stream);writer.writerow(('digits','function','input','expected'));writer.writerows(rows)
print(f'{len(rows)} reference rows at {out.name}')
