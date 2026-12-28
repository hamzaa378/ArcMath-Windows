"""Regenerate deterministic independent SciPy reference probabilities.
Used SciPy 1.17.0 for the checked-in fixture. No network required."""
import csv, math, random
from pathlib import Path
import scipy
from scipy.stats import binom, poisson
rng=random.Random(42623113)
rows=[]
def binomial(n,k,p):
    k=max(0,min(n,k))
    rows.append(("B",n,k,p,float(binom.pmf(k,n,p)),float(binom.cdf(k,n,p))))
def pois(k,lam):
    k=max(0,min(1000000,k))
    rows.append(("P",0,k,lam,float(poisson.pmf(k,lam)),float(poisson.cdf(k,lam))))
for n in [0,1,2,5,10,100,10000,10001,100000,1000000]:
    for p in [0,1e-99,1e-12,1e-6,.01,.1,.5,.9,.99,1-1e-12,1]:
        for k in {0,n,int(n*p),int(n*p)+1,int(n*p)-1}: binomial(n,k,p)
for lam in [0,1e-99,1e-12,.1,1,3,699,700,701,1000,10000,100000,1000000,1e8,1e99]:
    center=min(1000000,int(lam))
    for k in {0,1,2,center,max(0,center-1),center+1,center+int(3*math.sqrt(center))}: pois(k,lam)
for _ in range(1800):
    n=rng.randint(1,10**rng.randint(1,6))
    p=rng.choice([rng.random(),10**rng.uniform(-12,-.01),1-10**rng.uniform(-12,-.01)])
    k=round(n*p+rng.uniform(-15,15)*math.sqrt(n*p*(1-p)+1))
    binomial(n,k,p)
for _ in range(1800):
    lam=10**rng.uniform(-10,7)
    k=round(lam+rng.uniform(-20,20)*math.sqrt(lam+1))
    pois(k,lam)
path=Path(__file__).resolve().parents[1]/"desktop/tests/fixtures/distribution_reference.csv"
with path.open("w",newline="") as f:
    w=csv.writer(f,lineterminator="\n")
    w.writerow(["family","n","k","parameter","pmf","cdf"])
    w.writerows(rows)
print(f"SciPy {scipy.__version__}; seed 42623113; {len(rows)} rows; {path.name}")
