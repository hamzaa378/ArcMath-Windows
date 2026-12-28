package com.novacalc.app.math;

/** Standard normal distribution probability integrals P, Q and R. */
public final class ProbabilityMath {
    private ProbabilityMath() {}
    /** Upper tail at a nonnegative z, via the regularized gamma Q(1/2,z²/2). */
    public static double upperTail(double z){
        if(z<0 || Double.isNaN(z))throw new IllegalArgumentException("Nonnegative normal score required");
        if(z==0)return .5;
        if(z>38)return 0;
        double x=z*z/2;
        double factor=Math.exp(-x+.5*Math.log(x)-.5*Math.log(Math.PI));
        if(x<1.5){
            double term=2,sum=term;
            for(int n=1;n<256;n++){
                term*=x/(n+.5);sum+=term;
                if(Math.abs(term)<Math.abs(sum)*2e-16)break;
            }
            return .5*(1-sum*factor);
        }
        double b=x+.5,c=1e300,d=1/b,h=d;
        for(int n=1;n<=256;n++){
            double an=-n*(n-.5);
            b+=2;d=an*d+b;if(Math.abs(d)<1e-300)d=1e-300;
            c=b+an/c;if(Math.abs(c)<1e-300)c=1e-300;
            d=1/d;double delta=d*c;h*=delta;
            if(Math.abs(delta-1)<4e-16)break;
        }
        return .5*factor*h;
    }
    public static double p(double t){
        if(Double.isNaN(t))throw new IllegalArgumentException("Normal score required");
        return t<0?upperTail(-t):1-upperTail(t);
    }
    public static double q(double t){
        if(Math.abs(t)<.5){
            // Integrate the local series without subtracting two nearly equal values.
            double term=t,sum=term;
            for(int n=1;n<20;n++){term*=-t*t/(2*n);sum+=term/(2*n+1);}
            return sum/Math.sqrt(2*Math.PI);
        }
        return Math.copySign(.5-upperTail(Math.abs(t)),t);
    }
    public static double r(double t){return p(-t);}
    public static double standardize(double x,double mean,double sigma){
        if(!Double.isFinite(sigma)||sigma<=0)throw new IllegalArgumentException("Standard deviation must be positive");
        return (x-mean)/sigma;
    }
    /**
     * Deliberately bounded software horizon for discrete distribution inputs.
     * The original CW manual does not publish exact k/N limits; this is
     * tested application capacity, not a claim about the physical firmware.
     */
    public static final int MAX_DISCRETE_COUNT=1_000_000;
    private static final double LOG_2PI=Math.log(2*Math.PI);
    // Stirling correction for log(n!), mathematical expansion from
    // https://dlmf.nist.gov/5.11. Small integers use the finite exact sum.
    private static double stirlingError(int n){
        if(n<16){
            double log=0;for(int j=2;j<=n;j++)log+=Math.log(j);
            return log-((n+.5)*Math.log(n)-n+.5*LOG_2PI);
        }
        double inv=1.0/n,sq=inv*inv;
        return inv*(1.0/12+sq*(-1.0/360+sq*(1.0/1260+sq*(-1.0/1680+sq/1188))));
    }
    /** x log(x/mean) + mean - x without cancellation near the mode. */
    private static double deviance(double x,double mean){
        if(x==0)return mean;
        if(mean==0)return Double.POSITIVE_INFINITY;
        if(Math.abs(x-mean)>=.1*(x+mean))
            return x*(Math.log(x)-Math.log(mean))+mean-x;
        double v=(x-mean)/(x+mean),v2=v*v;
        double sum=(x-mean)*v,term=2*x*v;
        for(int j=1;j<1000;j++){
            term*=v2;double next=sum+term/(2*j+1);
            if(next==sum)return next;sum=next;
        }
        return sum;
    }
    private static void binomialArgs(int n,int k,double p){
        if(n<0||n>MAX_DISCRETE_COUNT||k<0||k>n||!Double.isFinite(p)||p<0||p>1)
            throw new IllegalArgumentException("Use 0 ≤ x ≤ N ≤ "+MAX_DISCRETE_COUNT+" and 0 ≤ p ≤ 1");
    }
    /** Stable log-density: Stirling corrections and deviance avoid
     * subtracting huge log-factorials and retain precision near the mode. */
    public static double binomial(int n,int k,double p){
        binomialArgs(n,k,p);
        if(p==0)return k==0?1:0;
        if(p==1)return k==n?1:0;
        if(k==0)return Math.exp(n*Math.log1p(-p));
        if(k==n)return Math.exp(n*Math.log(p));
        int rest=n-k;
        double log=stirlingError(n)-stirlingError(k)-stirlingError(rest)
            -deviance(k,n*p)-deviance(rest,n*(1-p))
            -.5*(LOG_2PI+Math.log(k)+Math.log1p(-((double)k/n)));
        return Math.min(1,Math.exp(log));
    }
    public static double binomialCdf(int n,int k,double p){
        binomialArgs(n,k,p);
        return binomialTail(n,k,p,false);
    }
    /** Inclusive upper tail P(X >= k), no subtract-from-one cancellation
     * when the reflected upper tail is the smaller probability. */
    public static double binomialUpperTail(int n,int k,double p){
        binomialArgs(n,k,p);
        if(k==0)return 1;
        return binomialTail(n,k-1,p,true);
    }
    private static double binomialTail(int n,int k,double p,boolean upper){
        if(k==n||p==0)return upper?0:1;
        if(p==1)return upper?1:0;
        if(k==0){double log=n*Math.log1p(-p);return upper?-Math.expm1(log):Math.exp(log);}
        if(k==n-1){double log=n*Math.log(p);return upper?Math.exp(log):-Math.expm1(log);}
        boolean lower=k+.5<=n*p;
        int j=lower?k:k+1;
        double term=binomial(n,j,p),sum=term,carry=0;
        while(term>0&&(lower?j>0:j<n)){
            if(lower){term*=((double)j/(n-j+1))*((1-p)/p);j--;}
            else{term*=((double)(n-j)/(j+1))*(p/(1-p));j++;}
            double y=term-carry,next=sum+y;carry=(next-sum)-y;sum=next;
            if(term<=sum*2e-16)break;
        }
        boolean direct=upper?!lower:lower;
        return direct?Math.min(1,sum):Math.max(0,1-sum);
    }
    private static void poissonArgs(int k,double lambda){
        if(k<0||k>MAX_DISCRETE_COUNT||!Double.isFinite(lambda)||lambda<0)
            throw new IllegalArgumentException("Use 0 ≤ x ≤ "+MAX_DISCRETE_COUNT+" and finite λ ≥ 0");
    }
    private static double poissonMass(long k,double lambda){
        if(lambda==0)return k==0?1:0;
        if(k==0)return Math.exp(-lambda);
        // k+1 is at most MAX_DISCRETE_COUNT+1 from CDF boundary.
        return Math.min(1,Math.exp(-stirlingError((int)k)-deviance(k,lambda)-.5*(LOG_2PI+Math.log(k))));
    }
    public static double poisson(int k,double lambda){
        poissonArgs(k,lambda);return poissonMass(k,lambda);
    }
    public static double poissonCdf(int k,double lambda){
        poissonArgs(k,lambda);
        if(lambda==0)return 1;
        // Starting at k (lower tail) or k+1 (upper tail) instead of
        // recomputing each factorial: bounded and useful even for λ>700.
        boolean lower=k<lambda;
        long j=lower?k:(long)k+1;
        double term=poissonMass(j,lambda),sum=term,carry=0;
        for(int i=0;i<=MAX_DISCRETE_COUNT&&term>0&&(lower?j>0:true);i++){
            if(lower){term*=j/lambda;j--;}
            else{j++;term*=lambda/j;}
            double y=term-carry,next=sum+y;carry=(next-sum)-y;sum=next;
            if(term<=sum*2e-16)break;
        }
        return lower?Math.min(1,sum):Math.max(0,1-sum);
    }
    private static double pdf(double x){return Math.exp(-x*x/2)/Math.sqrt(2*Math.PI);}
}
