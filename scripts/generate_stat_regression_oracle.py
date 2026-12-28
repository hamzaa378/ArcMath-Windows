"""Independent, reproducible weighted least-squares reference (80-digit Decimal).
No project classes used. Values are within ordinary calculator display range."""
from decimal import Decimal as D, localcontext
from pathlib import Path
import csv, random

def determinant(m):
    if len(m)==1: return m[0][0]
    return sum(((-1)**i)*m[0][i]*determinant([r[:i]+r[i+1:] for r in m[1:]]) for i in range(len(m)))

def solve(m,b):
    det=determinant(m)
    out=[]
    for col in range(len(m)):
        q=[r.copy() for r in m]
        for i,y in enumerate(b): q[i][col]=y
        out.append(determinant(q)/det)
    return out

def calc(label,x,y,w,q):
    u=[i.ln() if label in ('LOG','POWER') else 1/i if label=='INVERSE' else i for i in x]
    v=[i.ln() if label in ('EXP','ABX','POWER') else i for i in y]
    size=3 if label=='QUADRATIC' else 2
    m=[[sum(k*(D(1) if i+j==0 else t**(i+j)) for t,k in zip(u,w)) for j in range(size)] for i in range(size)]
    rhs=[sum(k*(D(1) if i==0 else t**i)*z for t,z,k in zip(u,v,w)) for i in range(size)]
    c=solve(m,rhs);a,b=c[0:2]
    if size==3:
        c2=c[2];pred=a+b*q+c2*q*q
        disc=b*b-4*c2*(a-pred)
        if disc<=0: return None
        sq=disc.sqrt()
        est=[(-b+sq)/(2*c2),(-b-sq)/(2*c2)]
        return (a,b,c2),pred,est
    n=sum(w);sx=sum(t*k for t,k in zip(u,w));sy=sum(t*k for t,k in zip(v,w))
    xx=sum(k*t*t for t,k in zip(u,w))-sx*sx/n
    yy=sum(k*t*t for t,k in zip(v,w))-sy*sy/n
    xy=sum(k*x0*y0 for x0,y0,k in zip(u,v,w))-sx*sy/n
    if yy<=0 or b==0: return None
    r=xy/(xx*yy).sqrt()
    t=q.ln() if label in ('LOG','POWER') else 1/q if label=='INVERSE' else q
    pred=a+b*t
    if label in ('EXP','ABX','POWER'):
        pred=pred.exp()
        a=a.exp()
        if label=='ABX':b=b.exp()
    return (a,b,r),pred,[q]

def generate(path):
    rng=random.Random(426231216)
    with path.open('w',newline='') as stream, localcontext() as ctx:
        ctx.prec=80
        writer=csv.writer(stream);writer.writerow('type x y weight query a b c_or_r predicted estimated_x1 estimated_x2'.split())
        for label in ('LINEAR','QUADRATIC','LOG','EXP','ABX','POWER','INVERSE'):
            count=0
            while count<180:
                length=rng.randint(4,10); xs=sorted(rng.sample(range(4,120),length))
                x=[D(t)/10 for t in xs];w=[rng.randint(1,50) for _ in x]
                # Independently generated noise; positive y for transform families.
                a0=D(rng.randint(5,20))/3;b0=D(rng.randint(2,10))/10
                c0=D(rng.choice([-1,1])*rng.randint(1,8))/10
                noise=[D(rng.randint(-10,10))/100 for _ in x]
                y=[]
                for p,e in zip(x,noise):
                    if label=='QUADRATIC': val=a0+b0*p+c0*p*p+e
                    elif label=='LOG':val=a0+b0*p.ln()+e
                    elif label in ('EXP','ABX'):val=(a0+b0*p+e).exp()
                    elif label=='POWER':val=(a0+b0*p.ln()+e).exp()
                    elif label=='INVERSE':val=a0+b0/p+e
                    else:val=a0+b0*p+e
                    y.append(val.quantize(D('1e-16')))
                q=D(rng.randint(10,100))/10
                result=calc(label,x,y,w,q)
                if result is None: continue
                coef,pred,est=result
                if min(abs(v) for v in (*coef,pred,*est))<D('1e-7') or (len(est)==2 and abs(est[0]-est[1])<D('1e-4')): continue
                writer.writerow([label,';'.join(map(str,x)),';'.join(map(str,y)),';'.join(map(str,w)),str(q),*[str(c) for c in coef],str(pred),str(est[0]),str(est[1]) if len(est)==2 else ''])
                count+=1
if __name__=='__main__':generate(Path(__file__).resolve().parents[1]/'desktop/tests/fixtures/stat_regression_reference.csv')
