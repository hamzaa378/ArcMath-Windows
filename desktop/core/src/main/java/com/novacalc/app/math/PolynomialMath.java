package com.novacalc.app.math;

import java.util.Arrays;
import java.util.Comparator;
import java.math.BigDecimal;
import java.math.MathContext;

/** Polynomial roots up to degree eight, with complex answers and residual checks. */
public final class PolynomialMath {
    private PolynomialMath() {}
    public record QuadraticSolution(Complex[] roots,boolean repeated){}
    /** Stable quadratic solver with the exact decimal discriminant of the
     * entered coefficients. Independent of the iterative high-degree solver. */
    public static QuadraticSolution quadraticDecimal(BigDecimal a,BigDecimal b,BigDecimal c,boolean es){
        return quadraticDecimal(a,b,c,es,false);
    }
    public static QuadraticSolution quadraticDecimal(BigDecimal a,BigDecimal b,BigDecimal c,boolean es,boolean provenRepeated){
        if(a==null||b==null||c==null||a.signum()==0)throw new IllegalArgumentException("Leading coefficient cannot be zero");
        MathContext mc=MathContext.DECIMAL128;
        BigDecimal two=BigDecimal.valueOf(2),four=BigDecimal.valueOf(4);
        BigDecimal denominator=a.multiply(two);
        BigDecimal discriminant=b.multiply(b).subtract(a.multiply(c).multiply(four));
        if(discriminant.signum()==0||provenRepeated){
            Complex z=Complex.physicalDecimal(b.negate().divide(denominator,mc),es);
            return new QuadraticSolution(new Complex[]{z,z},true);
        }
        if(discriminant.signum()<0){
            double real=b.negate().divide(denominator,mc).doubleValue();
            double imag=discriminant.negate().sqrt(mc).divide(denominator.abs(),mc).doubleValue();
            return new QuadraticSolution(new Complex[]{new Complex(real,imag),new Complex(real,-imag)},false);
        }
        BigDecimal root=discriminant.sqrt(mc);
        BigDecimal q=b.add(b.signum()<0?root.negate():root).negate().divide(two);
        Complex z1=Complex.physicalDecimal(q.divide(a,mc),es),z2=Complex.physicalDecimal(c.divide(q,mc),es);
        // Preserve the actual +/- formula order even if binary64 rounds
        // distinct decimal roots to the same visible floating value.
        BigDecimal d1=z1.decimalValue(),d2=z2.decimalValue();
        boolean firstIsPlus=a.signum()>0?d1.compareTo(d2)>=0:d1.compareTo(d2)<=0;
        return new QuadraticSolution(firstIsPlus?new Complex[]{z1,z2}:new Complex[]{z2,z1},false);
    }
    public static BigDecimal cubicDiscriminant(BigDecimal a,BigDecimal b,BigDecimal c,BigDecimal d){
        return a.multiply(b).multiply(c).multiply(d).multiply(BigDecimal.valueOf(18))
            .subtract(b.pow(3).multiply(d).multiply(BigDecimal.valueOf(4)))
            .add(b.pow(2).multiply(c.pow(2)))
            .subtract(a.multiply(c.pow(3)).multiply(BigDecimal.valueOf(4)))
            .subtract(a.pow(2).multiply(d.pow(2)).multiply(BigDecimal.valueOf(27)));
    }
    public static Complex[] cubicRepeatedDecimal(BigDecimal a,BigDecimal b,BigDecimal c,BigDecimal d,boolean es){
        if(a.signum()==0)throw new IllegalArgumentException("Leading coefficient cannot be zero");
        if(cubicDiscriminant(a,b,c,d).signum()!=0)return null;
        BigDecimal delta=b.pow(2).subtract(a.multiply(c).multiply(BigDecimal.valueOf(3)));
        MathContext mc=MathContext.DECIMAL128;
        if(delta.signum()==0)return new Complex[]{Complex.physicalDecimal(b.negate().divide(a.multiply(BigDecimal.valueOf(3)),mc),es)};
        // Double root R and remaining simple root S. Keep S in a single exact
        // rational operation to avoid subtracting two rounded large terms.
        BigDecimal numerator=a.multiply(d).multiply(BigDecimal.valueOf(9)).subtract(b.multiply(c));
        BigDecimal denominator=delta.multiply(BigDecimal.valueOf(2));
        BigDecimal repeated=numerator.divide(denominator,mc);
        BigDecimal simple=b.negate().multiply(denominator).subtract(a.multiply(numerator).multiply(BigDecimal.valueOf(2)))
            .divide(a.multiply(denominator),mc);
        return new Complex[]{Complex.physicalDecimal(repeated.min(simple),es),Complex.physicalDecimal(repeated.max(simple),es)};
    }
    // Coefficients highest degree first.
    public static Complex[] roots(double... coefficients) {
        if(coefficients==null||coefficients.length<2||coefficients.length>9)throw new IllegalArgumentException("Degree must be 1–8");
        for(double x:coefficients)if(!Double.isFinite(x))throw new IllegalArgumentException("Invalid coefficient");
        if(coefficients[0]==0)throw new IllegalArgumentException("Leading coefficient cannot be zero");
        int n=coefficients.length-1;
        // Exact/mildly rounded repeated factors are identified before iterative solving.
        if(n>=3) {
            Complex[] repeated=multipleFactorRoots(coefficients);
            if(repeated!=null)return sort(repeated);
        }
        if(n==1)return new Complex[]{Complex.real(-coefficients[1]/coefficients[0])};
        if(n==2){
            double a=coefficients[0],b=coefficients[1],c=coefficients[2];
            // Complex-safe quadratic formula; stable branch for real roots.
            double disc=b*b-4*a*c;
            if(disc>=0){double q=-0.5*(b+Math.copySign(Math.sqrt(disc),b==0?1:b));
                if(q==0)return new Complex[]{Complex.ZERO,Complex.ZERO};
                return sort(new Complex[]{Complex.real(q/a),Complex.real(c/q)});
            }
            double imag=Math.sqrt(-disc)/(2*Math.abs(a));
            return sort(new Complex[]{new Complex(-b/(2*a),imag),new Complex(-b/(2*a),-imag)});
        }
        // Normalize leading coefficient. Scale x by a Cauchy bound to improve conditioning.
        double[] a=new double[n+1];for(int j=0;j<=n;j++)a[j]=coefficients[j]/coefficients[0];
        double radius=1;for(int j=1;j<=n;j++)radius=Math.max(radius,Math.pow(Math.abs(a[j]),1.0/j));
        if(!Double.isFinite(radius)||radius>1e50)throw new IllegalArgumentException("Polynomial coefficients have extreme scale");
        double[] scaled=new double[n+1];for(int j=0;j<=n;j++)scaled[j]=a[j]/Math.pow(radius,j);
        Complex[] z=new Complex[n];
        for(int i=0;i<n;i++){
            double theta=2*Math.PI*(i+0.17)/n;
            z[i]=new Complex(1.15*Math.cos(theta),1.15*Math.sin(theta));
        }
        boolean converged=false;
        for(int iter=0;iter<3000;iter++){
            double delta=0;
            for(int i=0;i<n;i++){
                Complex f=eval(scaled,z[i]);
                Complex denominator=Complex.ONE;
                for(int j=0;j<n;j++)if(j!=i)denominator=denominator.mul(z[i].sub(z[j]));
                if(denominator.abs()<1e-28){z[i]=z[i].add(new Complex(1e-5*(i+1),1e-5));continue;}
                Complex correction=f.div(denominator);
                if(!correction.finite())throw new ArithmeticException("Polynomial solver overflow");
                z[i]=z[i].sub(correction);
                delta=Math.max(delta,correction.abs());
            }
            if(delta<1e-13){converged=true;break;}
        }
        // For multiple roots Durand–Kerner can converge slowly. Accept only with a verified residual.
        Complex[] out=new Complex[n];
        double maxResidual=0;
        for(int i=0;i<n;i++){
            out[i]=z[i].scale(radius);
            maxResidual=Math.max(maxResidual,eval(scaled,z[i]).abs());
        }
        if(!converged && maxResidual>1e-7)throw new ArithmeticException("Roots did not converge; try coefficients with smaller scales");
        if(maxResidual>1e-6)throw new ArithmeticException("Root residual too large");
        return sort(out);
    }
    private static Complex[] multipleFactorRoots(double[] coefficients) {
        try {
            int n=coefficients.length-1;
            double[] monic=new double[n+1];for(int i=0;i<=n;i++)monic[i]=coefficients[i]/coefficients[0];
            double[] derivative=new double[n];for(int i=0;i<n;i++)derivative[i]=monic[i]*(n-i);
            double[] gcd=polyGcd(monic,derivative);
            if(gcd.length<=1)return null;
            double[] distinctFactor=polyQuotient(monic,gcd);
            Complex[] distinct=roots(distinctFactor);
            if(distinct.length>=n)return null;
            Complex[] result=new Complex[n];int index=0;
            Complex[] current=new Complex[monic.length];for(int i=0;i<monic.length;i++)current[i]=Complex.real(monic[i]);
            // Synthetic division against each unique root to recover multiplicity.
            for(Complex z:distinct){
                while(current.length>1){
                    Complex[] reduced=new Complex[current.length-1];reduced[0]=current[0];
                    for(int j=1;j<reduced.length;j++)reduced[j]=current[j].add(reduced[j-1].mul(z));
                    Complex remainder=current[current.length-1].add(reduced[reduced.length-1].mul(z));
                    double norm=0;for(Complex c:current)norm=Math.max(norm,c.abs());
                    if(remainder.abs()>1e-6*Math.max(1,norm)*Math.pow(Math.max(1,z.abs()),current.length-1))break;
                    if(index>=n)return null;
                    result[index++]=z;current=reduced;
                }
            }
            return index==n?result:null;
        } catch(RuntimeException ex){return null;}
    }
    private static double[] polyGcd(double[] p,double[] q){
        int safety=0;
        while(q.length>1 && safety++<8){
            double[] r=polyRemainder(p,q);
            if(r==null)return monic(q);
            p=q;q=r;
        }
        return monic(q);
    }
    private static double[] monic(double[] x){
        double[] a=x.clone();if(a[0]==0)throw new IllegalArgumentException("Zero leading term");
        for(int i=1;i<a.length;i++)a[i]/=a[0];a[0]=1;return a;
    }
    private static double[] polyQuotient(double[] p,double[] q){
        if(q.length>p.length)throw new IllegalArgumentException("Invalid factor");
        double[] a=p.clone(),result=new double[p.length-q.length+1];
        for(int i=0;i<result.length;i++){
            double factor=a[i]/q[0];result[i]=factor;
            for(int j=0;j<q.length;j++)a[i+j]-=factor*q[j];
        }
        for(int i=result.length;i<a.length;i++)if(Math.abs(a[i])>1e-7*Math.max(1,maxAbs(p)))throw new ArithmeticException("Not divisible");
        return result;
    }
    private static double maxAbs(double[] x){double max=0;for(double v:x)max=Math.max(max,Math.abs(v));return max;}
    private static double[] polyRemainder(double[] p,double[] q){
        if(q.length>p.length)return p.clone();
        double[] a=p.clone();
        for(int i=0;i<=p.length-q.length;i++){
            double scale=a[i]/q[0];for(int j=0;j<q.length;j++)a[i+j]-=scale*q[j];
        }
        double[] r=Arrays.copyOfRange(a,p.length-q.length+1,p.length);
        double max=maxAbs(r);double eps=1e-11*Math.max(1,maxAbs(p));
        if(max<=eps)return null;
        int first=0;while(first<r.length-1 && Math.abs(r[first])<=eps)first++;
        return Arrays.copyOfRange(r,first,r.length);
    }
    private static Complex eval(double[] coefficients,Complex x){
        Complex r=Complex.real(coefficients[0]);for(int i=1;i<coefficients.length;i++)r=r.mul(x).add(Complex.real(coefficients[i]));return r;
    }
    private static Complex[] sort(Complex[] roots){
        Arrays.sort(roots, Comparator.comparingDouble((Complex c)->c.re).thenComparingDouble(c->c.im));return roots;
    }
}
