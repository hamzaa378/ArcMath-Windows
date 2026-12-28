package com.novacalc.app.math;

import java.math.*;
import java.util.*;

/**
 * Decimal coefficient solver for the physical polynomial/inequality apps.
 * Multiplicity and real-root counts are decided by exact integer polynomial
 * arithmetic, not by a floating threshold. Numerical values are isolated or
 * factorized with guard digits and checked before applying device precision.
 * This models the mathematics of the apps, not Casio's unpublished firmware.
 */
public final class PhysicalPolynomialSolver {
    private PhysicalPolynomialSolver(){}
    private static final BigDecimal ZERO=BigDecimal.ZERO, ONE=BigDecimal.ONE,
        TWO=BigDecimal.valueOf(2), THREE=BigDecimal.valueOf(3), FOUR=BigDecimal.valueOf(4);
    private record Root(BigDecimal re,BigDecimal im,int multiplicity) {}
    public record DecimalExtremum(BigDecimal x,BigDecimal y,boolean minimum){}
    private record C(BigDecimal re,BigDecimal im){
        C add(C b,MathContext mc){return new C(re.add(b.re,mc),im.add(b.im,mc));}
        C mul(C b,MathContext mc){return new C(re.multiply(b.re,mc).subtract(im.multiply(b.im,mc),mc),
            re.multiply(b.im,mc).add(im.multiply(b.re,mc),mc));}
        C neg(){return new C(re.negate(),im.negate());}
        BigDecimal mag(){return re.abs().max(im.abs());}
    }
    private static MathContext context(BigDecimal[] a){
        int min=Integer.MAX_VALUE,max=Integer.MIN_VALUE;
        for(BigDecimal v:a){
            if(v==null)throw new IllegalArgumentException("Missing coefficient");
            if(v.signum()!=0){
                int e=v.precision()-v.scale()-1;
                if(Math.abs(e)>120||v.precision()>100)throw new IllegalArgumentException("Coefficient outside physical range");
                min=Math.min(min,e);max=Math.max(max,e);
            }
        }
        if(a.length<2||a.length>5||a[0].signum()==0)throw new IllegalArgumentException("Degree 1–4 with nonzero leading coefficient required");
        return new MathContext(65+3*(max-min),RoundingMode.HALF_EVEN);
    }
    /** Integer coefficients in ascending powers, primitive content. */
    private static BigInteger[] integer(BigDecimal[] a){
        int scale=0;for(BigDecimal x:a)scale=Math.max(scale,x.scale());
        BigInteger[] p=new BigInteger[a.length];
        for(int i=0;i<a.length;i++)p[i]=a[a.length-1-i].scaleByPowerOfTen(scale).toBigIntegerExact();
        return primitive(p);
    }
    private static BigInteger[] primitive(BigInteger[] p){
        int n=p.length;while(n>1&&p[n-1].signum()==0)n--;
        p=Arrays.copyOf(p,n);
        BigInteger g=BigInteger.ZERO;for(BigInteger x:p)g=g.gcd(x.abs());
        if(g.signum()!=0&&!g.equals(BigInteger.ONE))for(int i=0;i<n;i++)p[i]=p[i].divide(g);
        return p;
    }
    private static boolean zero(BigInteger[] p){return p.length==1&&p[0].signum()==0;}
    private static BigInteger[] neg(BigInteger[] p){BigInteger[] r=p.clone();for(int i=0;i<r.length;i++)r[i]=r[i].negate();return r;}
    private static BigInteger[] positive(BigInteger[] p){return p[p.length-1].signum()<0?neg(p):p;}
    private static BigInteger[] derivative(BigInteger[] p){
        if(p.length==1)return new BigInteger[]{BigInteger.ZERO};
        BigInteger[] r=new BigInteger[p.length-1];for(int i=1;i<p.length;i++)r[i-1]=p[i].multiply(BigInteger.valueOf(i));
        return primitive(r);
    }
    /** Pseudo-remainder scaled by POSITIVE factors: signs are retained for Sturm. */
    private static BigInteger[] remainder(BigInteger[] a,BigInteger[] b){
        if(zero(b))throw new ArithmeticException("Zero polynomial divisor");
        BigInteger[] r=a.clone();
        BigInteger lead=b[b.length-1],abs=lead.abs();
        while(!zero(r)&&r.length>=b.length){
            int k=r.length-b.length;
            BigInteger v=r[r.length-1].multiply(BigInteger.valueOf(lead.signum()));
            for(int i=0;i<r.length;i++)r[i]=r[i].multiply(abs);
            for(int i=0;i<b.length;i++)r[i+k]=r[i+k].subtract(v.multiply(b[i]));
            r=primitive(r);
        }
        return r;
    }
    private static BigInteger[] gcd(BigInteger[] a,BigInteger[] b){
        while(!zero(b)){BigInteger[] r=remainder(a,b);a=b;b=r;}
        return positive(primitive(a));
    }
    private static BigInteger[] quotient(BigInteger[] a,BigInteger[] b){
        a=a.clone();BigInteger[] q=new BigInteger[a.length-b.length+1];Arrays.fill(q,BigInteger.ZERO);
        for(int k=q.length-1;k>=0;k--){
            BigInteger[] div=a[k+b.length-1].divideAndRemainder(b[b.length-1]);
            if(div[1].signum()!=0)throw new ArithmeticException("Non-integral polynomial factor");
            q[k]=div[0];for(int j=0;j<b.length;j++)a[k+j]=a[k+j].subtract(q[k].multiply(b[j]));
        }
        for(BigInteger x:a)if(x.signum()!=0)throw new ArithmeticException("Polynomial factor remainder");
        return positive(primitive(q));
    }
    private static BigDecimal[] decimal(BigInteger[] a){
        BigDecimal[] p=new BigDecimal[a.length];for(int i=0;i<a.length;i++)p[i]=new BigDecimal(a[a.length-1-i]);return p;
    }
    private static List<BigInteger[]> sturm(BigInteger[] p){
        List<BigInteger[]> s=new ArrayList<>();s.add(p);s.add(derivative(p));
        while(s.get(s.size()-1).length>1){
            BigInteger[] r=neg(remainder(s.get(s.size()-2),s.get(s.size()-1)));
            if(zero(r))throw new ArithmeticException("Expected square-free polynomial");
            s.add(r);
        }
        return s;
    }
    private static int sign(BigInteger[] p,BigDecimal x){
        BigDecimal y=new BigDecimal(p[p.length-1]);
        for(int i=p.length-2;i>=0;i--)y=y.multiply(x).add(new BigDecimal(p[i]));
        return y.signum();
    }
    private static int variations(List<BigInteger[]> seq,BigDecimal x){
        int last=0,n=0;
        for(BigInteger[] p:seq){int s=sign(p,x);if(s!=0){if(last!=0&&s!=last)n++;last=s;}}
        return n;
    }
    private record Interval(BigDecimal lo,BigDecimal hi,int vl,int vh){}
    /** Isolate every distinct real root; exact sign comparisons even if far
     * below binary64's relative tolerance. Root 0 is deflated separately. */
    private static List<BigDecimal> realRoots(BigInteger[] p,MathContext mc){
        if(p.length==2)return List.of(new BigDecimal(p[0].negate()).divide(new BigDecimal(p[1]),mc));
        if(p.length==3){
            List<BigDecimal> roots=new ArrayList<>();
            for(C root:quadratic(new BigDecimal(p[2]),new BigDecimal(p[1]),new BigDecimal(p[0]),mc))
                if(root.im.signum()==0)roots.add(root.re);
            roots.sort(BigDecimal::compareTo);return roots;
        }
        if(p[0].signum()==0){
            List<BigDecimal> out=new ArrayList<>(realRoots(Arrays.copyOfRange(p,1,p.length),mc));out.add(ZERO);out.sort(BigDecimal::compareTo);return out;
        }
        BigInteger lead=p[p.length-1].abs(),max=BigInteger.ZERO;
        for(int i=0;i<p.length-1;i++)max=max.max(p[i].abs().divide(lead));
        BigDecimal bound=new BigDecimal(max.add(BigInteger.valueOf(2))); // strictly exceeds Cauchy bound
        List<BigInteger[]> seq=sturm(p);
        int vl=variations(seq,bound.negate()),vh=variations(seq,bound);
        Deque<Interval> work=new ArrayDeque<>();work.push(new Interval(bound.negate(),bound,vl,vh));
        List<BigDecimal> roots=new ArrayList<>();int steps=0;
        BigDecimal eps=ONE.scaleByPowerOfTen(-mc.getPrecision()+8);
        while(!work.isEmpty()){
            Interval r=work.pop();int count=r.vl-r.vh;if(count==0)continue;
            if(count<0||++steps>20000)throw new ArithmeticException("Polynomial roots could not be isolated");
            BigDecimal lo=r.lo,hi=r.hi,mid=lo.add(hi).divide(TWO);
            if(count==1){
                // An endpoint can be the root, and Sturm counts (lo,hi].
                if(sign(p,hi)==0){roots.add(hi);continue;}
                if(sign(p,mid)==0){roots.add(mid);continue;}
                if(mid.signum()!=0&&hi.subtract(lo).abs().compareTo(mid.abs().multiply(eps))<=0){
                    roots.add(mid.round(mc));continue;
                }
            }
            int vm=variations(seq,mid);
            if(vm<r.vl)work.push(new Interval(lo,mid,r.vl,vm));
            if(vm>r.vh)work.push(new Interval(mid,hi,vm,r.vh));
        }
        roots.sort(BigDecimal::compareTo);return roots;
    }
    private static BigDecimal div(BigDecimal a,BigDecimal b,MathContext mc){return a.divide(b,mc);}
    private static List<C> quadratic(BigDecimal a,BigDecimal b,BigDecimal c,MathContext mc){
        BigDecimal disc=b.multiply(b).subtract(FOUR.multiply(a).multiply(c));
        BigDecimal denom=TWO.multiply(a);
        if(disc.signum()<0){
            BigDecimal re=div(b.negate(),denom,mc),im=div(disc.negate().sqrt(mc),denom.abs(),mc);
            return List.of(new C(re,im),new C(re,im.negate()));
        }
        if(disc.signum()==0){
            C r=new C(div(b.negate(),denom,mc),ZERO);return List.of(r,r);
        }
        BigDecimal s=disc.sqrt(mc),q=b.add(b.signum()<0?s.negate():s).negate().divide(TWO,mc);
        return List.of(new C(div(q,a,mc),ZERO),new C(div(c,q,mc),ZERO));
    }
    private static C sqrtComplex(C z,MathContext mc){
        if(z.im.signum()==0)return z.re.signum()<0?new C(ZERO,z.re.negate().sqrt(mc)):new C(z.re.sqrt(mc),ZERO);
        BigDecimal norm=z.re.multiply(z.re).add(z.im.multiply(z.im)).sqrt(mc);
        if(z.re.signum()>=0){
            BigDecimal re=div(norm.add(z.re),TWO,mc).sqrt(mc);
            return new C(re,div(z.im,TWO.multiply(re),mc));
        }
        BigDecimal im=div(norm.subtract(z.re),TWO,mc).sqrt(mc);if(z.im.signum()<0)im=im.negate();
        return new C(div(z.im,TWO.multiply(im),mc),im);
    }
    /** No real roots: Ferrari factorization using an isolated positive
     * resolvent root, or the exact biquadratic reduction. */
    private static List<C> quarticComplex(BigDecimal[] a,MathContext mc){
        BigDecimal A=a[0],B=a[1],C=a[2],D=a[3],E=a[4];
        BigDecimal aa=A.multiply(A),aaa=aa.multiply(A),aaaa=aaa.multiply(A);
        BigDecimal p=div(C.multiply(A).multiply(BigDecimal.valueOf(8)).subtract(THREE.multiply(B.pow(2))),BigDecimal.valueOf(8).multiply(aa),mc);
        BigDecimal qnum=B.pow(3).subtract(FOUR.multiply(A).multiply(B).multiply(C)).add(BigDecimal.valueOf(8).multiply(aa).multiply(D));
        BigDecimal q=div(qnum,BigDecimal.valueOf(8).multiply(aaa),mc);
        BigDecimal r=div(BigDecimal.valueOf(256).multiply(aaa).multiply(E)
            .subtract(BigDecimal.valueOf(64).multiply(aa).multiply(B).multiply(D))
            .add(BigDecimal.valueOf(16).multiply(A).multiply(B.pow(2)).multiply(C))
            .subtract(THREE.multiply(B.pow(4))),BigDecimal.valueOf(256).multiply(aaaa),mc);
        BigDecimal shift=div(B,FOUR.multiply(A),mc).negate();
        List<C> out=new ArrayList<>();
        if(qnum.signum()==0){
            for(C z:quadratic(ONE,p,r,mc)){C w=sqrtComplex(z,mc);out.add(w);out.add(w.neg());}
        }else{
            BigDecimal[] resolvent={ONE,TWO.multiply(p),p.multiply(p).subtract(FOUR.multiply(r)),q.multiply(q).negate()};
            BigInteger[] rp=integer(resolvent);BigInteger[] sq=quotient(rp,gcd(rp,derivative(rp)));
            List<BigDecimal> real=realRoots(sq,mc);
            BigDecimal z=real.stream().filter(x->x.signum()>0).max(BigDecimal::compareTo).orElseThrow(()->new ArithmeticException("Quartic factorization failed"));
            BigDecimal s=z.sqrt(mc),t=div(p.add(z).subtract(div(q,s,mc)),TWO,mc),
                v=div(p.add(z).add(div(q,s,mc)),TWO,mc);
            if(t.abs().compareTo(v.abs())>=0&&t.signum()!=0)v=div(r,t,mc);
            else if(v.signum()!=0)t=div(r,v,mc);
            out.addAll(quadratic(ONE,s,t,mc));out.addAll(quadratic(ONE,s.negate(),v,mc));
        }
        List<C> translated=new ArrayList<>();for(C w:out)translated.add(new C(w.re.add(shift,mc),w.im));
        return translated;
    }
    private static List<C> solveSquarefree(BigInteger[] p,MathContext mc){
        BigDecimal[] a=decimal(p);int degree=a.length-1;
        if(degree==1)return List.of(new C(div(a[1].negate(),a[0],mc),ZERO));
        if(degree==2)return quadratic(a[0],a[1],a[2],mc);
        if(p[0].signum()==0){
            List<C> out=new ArrayList<>(solveSquarefree(Arrays.copyOfRange(p,1,p.length),mc));out.add(new C(ZERO,ZERO));return out;
        }
        List<BigDecimal> real=realRoots(p,mc);
        List<C> out=new ArrayList<>();for(BigDecimal x:real)out.add(new C(x,ZERO));
        if(real.size()==degree)return out;
        if(real.size()==degree-2){
            BigDecimal b=div(a[1],a[0],mc),c=div(a[degree],a[0],mc);
            for(BigDecimal x:real){b=b.add(x,mc);c=div(c,x.negate(),mc);}
            out.addAll(quadratic(ONE,b,c,mc));return out;
        }
        if(degree==4&&real.isEmpty())return quarticComplex(a,mc);
        throw new ArithmeticException("Inconsistent polynomial root count");
    }
    /** Verify real/complex multiplicities and reconstructed coefficients. */
    private static void verify(BigInteger[] p,List<C> roots,MathContext mc){
        C[] coeff={new C(ONE,ZERO)};
        for(C root:roots){
            C[] next=new C[coeff.length+1];Arrays.fill(next,new C(ZERO,ZERO));
            for(int i=0;i<coeff.length;i++){next[i]=next[i].add(coeff[i],mc);next[i+1]=next[i+1].add(coeff[i].mul(root.neg(),mc),mc);}
            coeff=next;
        }
        if(coeff.length!=p.length)throw new ArithmeticException("Wrong root count");
        BigDecimal eps=ONE.scaleByPowerOfTen(-28),round=ONE.scaleByPowerOfTen(-mc.getPrecision()+14);
        BigDecimal scale=ONE;for(C x:coeff)scale=scale.max(x.mag());
        for(int i=0;i<p.length;i++){
            BigDecimal expected=div(new BigDecimal(p[p.length-1-i]),new BigDecimal(p[p.length-1]),mc);
            BigDecimal err=coeff[i].re.subtract(expected).abs().max(coeff[i].im.abs());
            BigDecimal tolerance=expected.signum()!=0?expected.abs().multiply(eps):scale.multiply(round);
            if(err.compareTo(tolerance)>0)throw new ArithmeticException("Polynomial verification failed");
        }
    }
    private static List<Root> solve(BigDecimal[] a,boolean complex){
        MathContext mc=context(a);
        BigInteger[] f=positive(integer(a)),g=gcd(f,derivative(f)),w=quotient(f,g);
        List<Root> out=new ArrayList<>();int multiplicity=1;
        // Square-free factorization: each factor contains precisely roots of one multiplicity.
        while(w.length>1){
            BigInteger[] y=gcd(w,g),z=quotient(w,y);
            if(z.length>1){
                if(complex){
                    List<C> roots=solveSquarefree(z,mc);verify(z,roots,mc);
                    for(C r:roots)out.add(new Root(r.re,r.im,multiplicity));
                }else for(BigDecimal x:realRoots(z,mc))out.add(new Root(x,ZERO,multiplicity));
            }
            w=y;g=quotient(g,y);if(++multiplicity>5)throw new ArithmeticException("Polynomial factorization failed");
        }
        out.sort(Comparator.comparing(Root::re).thenComparing(Root::im));
        return out;
    }
    public static Complex[] roots(BigDecimal[] a,boolean es){
        List<Complex> out=new ArrayList<>();
        for(Root r:solve(a,true)){
            Complex c=r.im.signum()==0?Complex.physicalDecimal(r.re,es):new Complex(r.re.doubleValue(),r.im.doubleValue());
            for(int i=0;i<r.multiplicity;i++)out.add(c);
        }
        return out.toArray(Complex[]::new);
    }
    /** Use exact multiplicity to decide the sign between distinct roots,
     * including repeated points. No absolute tolerance or rounded midpoint. */
    public static String inequality(BigDecimal[] a,String op){
        if(!List.of(">",">=","<","<=").contains(op))throw new IllegalArgumentException("Invalid inequality");
        List<Root> roots=solve(a,false);int n=roots.size();
        boolean inclusive=op.endsWith("="),positive=op.startsWith(">");
        boolean[] chosen=new boolean[n+1];int sign=a[0].signum();
        chosen[n]=(sign>0)==positive;
        for(int i=n-1;i>=0;i--){if((roots.get(i).multiplicity&1)!=0)sign=-sign;chosen[i]=(sign>0)==positive;}
        if(n==0)return chosen[0]?"All Real Numbers":"No Solution";
        List<String> intervals=new ArrayList<>();
        for(int i=0;i<=n;i++){
            if(chosen[i]){
                int j=i;while(j<n&&inclusive&&chosen[j+1])j++;
                if(i==0&&j==n)return "All Real Numbers";
                String left=i==0?"(-∞":(inclusive?"[":"(")+bound(roots.get(i-1));
                String right=j==n?"∞)":bound(roots.get(j))+(inclusive?"]":")");
                intervals.add(left+", "+right);i=j;
            }else if(inclusive&&i<n&&!chosen[i+1])intervals.add("{"+bound(roots.get(i))+"}");
        }
        return intervals.isEmpty()?"No Solution":String.join(" ∪ ",intervals);
    }
    private static String bound(Root r){return r.re.stripTrailingZeros().toString();}
    /** Exact derivative sign and guard-digit evaluation of cubic extrema. */
    public static List<DecimalExtremum> cubicExtrema(BigDecimal[] a){
        MathContext mc=context(a);if(a.length!=4)throw new IllegalArgumentException("Cubic required");
        BigDecimal A=a[0], B=a[1], C=a[2];
        if(B.multiply(B).subtract(THREE.multiply(A).multiply(C)).signum()<=0)return List.of();
        List<BigDecimal> x=new ArrayList<>();
        for(C root:quadratic(THREE.multiply(A),TWO.multiply(B),C,mc))x.add(root.re);
        x.sort(BigDecimal::compareTo);
        List<DecimalExtremum> out=new ArrayList<>();
        for(int i=0;i<x.size();i++){
            BigDecimal v=x.get(i),y=a[0];for(int j=1;j<a.length;j++)y=y.multiply(v,mc).add(a[j],mc);
            out.add(new DecimalExtremum(v,y,(i==1)==(A.signum()>0)));
        }
        return out;
    }
}
