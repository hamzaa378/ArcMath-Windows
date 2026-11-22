package com.novacalc.app.math;

import java.util.Arrays;
import java.util.Comparator;

/** Polynomial roots up to degree eight, with complex answers and residual checks. */
public final class PolynomialMath {
    private PolynomialMath() {}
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
