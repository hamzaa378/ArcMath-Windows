package com.novacalc.app.math;

/** Human-readable exact roots for quadratics with bounded integer coefficients. */
public final class ExactQuadratic {
    private ExactQuadratic(){}
    public static String roots(double a,double b,double c){
        if(!Double.isFinite(a)||!Double.isFinite(b)||!Double.isFinite(c)||a==0)
            throw new IllegalArgumentException("Finite nonzero leading coefficient required");
        if(Math.rint(a)!=a||Math.rint(b)!=b||Math.rint(c)!=c||Math.max(Math.max(Math.abs(a),Math.abs(b)),Math.abs(c))>100000)
            throw new IllegalArgumentException("Exact mode supports integer coefficients of magnitude ≤100000");
        long ai=(long)a,bi=(long)b,ci=(long)c;
        long disc=bi*bi-4*ai*ci;
        if(disc==0)return "x₁ = x₂ = "+fraction(-bi,2*ai);
        long ab=Math.abs(disc);long square=1;
        for(long f=2;f*f<=ab;f++){
            long fs=f*f;
            while(ab%fs==0){ab/=fs;square*=f;}
        }
        long outside=square,inside=ab;
        long den=2*ai;if(den<0){den=-den;bi=-bi;outside=-outside;}
        if(inside==1){
            if(disc>0)return "x₁ = "+fraction(-bi+outside,den)+"\nx₂ = "+fraction(-bi-outside,den);
            // sqrt(-1)=i, so sign belongs to the coefficient of i.
            return "x₁ = "+fraction(-bi,den)+" + "+fraction(Math.abs(outside),den)+"i\n"+
                    "x₂ = "+fraction(-bi,den)+" − "+fraction(Math.abs(outside),den)+"i";
        }
        String base=fraction(-bi,den);
        long k=Math.abs(outside),g=gcd(k,den);
        k/=g;long rden=den/g;
        String radical=(k==1?"":Long.toString(k))+"√"+inside;
        if(rden!=1)radical=radical+"/"+rden;
        if(disc<0)radical+="i";
        return "x₁ = "+base+" + "+radical+"\nx₂ = "+base+" − "+radical;
    }
    private static String fraction(long n,long d){
        if(d<0){n=-n;d=-d;}
        long g=gcd(Math.abs(n),d);n/=g;d/=g;
        return d==1?Long.toString(n):n+"/"+d;
    }
    private static long gcd(long a,long b){while(b!=0){long t=a%b;a=b;b=t;}return a==0?1:a;}
}
