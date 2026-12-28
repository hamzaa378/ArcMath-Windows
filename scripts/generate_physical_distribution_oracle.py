"""High-offset and near-boundary decimal distribution references.
Independent mpmath 1.3.0 (110 decimal places), fixed seed. No network.
The tests compare mathematical results, not Casio firmware error bounds.
"""
import csv, random
from decimal import Decimal, localcontext
from pathlib import Path
import mpmath as mp
from scipy.stats import binom
r=random.Random(42623155)
mp.mp.dps=110
D=Decimal
rows=[]
def unpack(d):return mp.mpf(str(d))
def fmt(x):return mp.nstr(x,75)
def normal_pdf(z):return mp.exp(-z*z/2)/mp.sqrt(2*mp.pi)
def cdf_interval(a,b):
    if a>=0:return (mp.erfc(a/mp.sqrt(2))-mp.erfc(b/mp.sqrt(2)))/2
    if b<=0:return (mp.erfc(-b/mp.sqrt(2))-mp.erfc(-a/mp.sqrt(2)))/2
    return (mp.erf(b/mp.sqrt(2))-mp.erf(a/mp.sqrt(2)))/2
with localcontext() as c:
    c.prec=80
    for i in range(600):
        mu=D(r.choice([-1,1]))*D(10)**r.randint(12,20)
        sd=D(r.randint(1,30))
        x=mu+D(r.randint(-150,150))
        z=(unpack(x)-unpack(mu))/unpack(sd)
        rows.append(("PD",x,mu,sd,0,fmt(normal_pdf(z)/unpack(sd)),0))
    for i in range(600):
        mu=D(r.choice([-1,1]))*D(10)**r.randint(12,20);sd=D(r.randint(1,20))
        lo=mu+D(r.randint(-80,80));hi=lo+D(r.randint(1,25))
        z1,z2=(unpack(lo)-unpack(mu))/unpack(sd),(unpack(hi)-unpack(mu))/unpack(sd)
        rows.append(("CD",lo,mu,sd,hi,fmt(cdf_interval(z1,z2)),0))
    for i in range(600):
        mu=D(0);sd=D(1);lo=D(r.randint(-160,160))/D(10)
        width=D(r.randint(1,9))*D(10)**(-r.randint(6,20));hi=lo+width
        rows.append(("CD",lo,mu,sd,hi,fmt(cdf_interval(unpack(lo),unpack(hi))),0))
    for i in range(600):
        delta=D(10)**(-r.randint(5,22));mode=i%4
        area=delta if mode==0 else D(1)-delta if mode==1 else D(".5")+delta if mode==2 else D(".5")-delta
        mu=D(10)**r.randint(0,20) if i%2 else D(0);sd=D(10)**r.randint(0,12)
        z=mp.sqrt(2)*mp.erfinv(2*unpack(area)-1)
        rows.append(("INV",area,mu,sd,0,fmt(unpack(mu)+unpack(sd)*z),0))
    for i in range(600):
        n=r.randint(6,2000);k=n-r.randint(1,5)
        q=D(r.randint(1,9))*D(10)**(-r.randint(7,22));p=D(1)-q
        j=n-k;mq=unpack(q)
        pmf=mp.binomial(n,j)*mq**j*(1-mq)**(n-j)
        term=pmf;total=term
        for ix in range(j,n):
            term*=mp.mpf(n-ix)/(ix+1)*mq/(1-mq);total+=term
            if term<abs(total)*mp.mpf("1e-85"):break
        rows.append(("BIN",n,k,p,0,fmt(pmf),fmt(total)))
    for i in range(600):
        n=r.randint(1,3000);k=r.randint(0,n);p=r.uniform(.000001,.999999)
        rows.append(("UPPER",n,k,p,0,repr(float(binom.sf(k-1,n,p))),0))
out=Path(__file__).resolve().parents[1]/"desktop/tests/fixtures/physical_distribution_decimal_reference.csv"
with out.open("w",newline="") as f:
    w=csv.writer(f);w.writerow(["family","x_or_n","mean_or_k","sd_or_p","upper","expected","extra_expected"]);w.writerows(rows)
print(f"{len(rows)} rows written to {out.name}")
