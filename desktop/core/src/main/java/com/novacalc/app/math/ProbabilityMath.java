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
    /** Binomial probability of exactly k successes, with n up to 10000. */
    public static double binomial(int n,int k,double p){
        if(n<0||n>10000||k<0||k>n||!Double.isFinite(p)||p<0||p>1)throw new IllegalArgumentException("Use 0 ≤ k ≤ n ≤ 10000 and 0 ≤ p ≤ 1");
        if(p==0)return k==0?1:0;
        if(p==1)return k==n?1:0;
        double log=0;int m=Math.min(k,n-k);
        for(int j=1;j<=m;j++)log+=Math.log((double)(n-j+1)/j);
        return Math.exp(log+k*Math.log(p)+(n-k)*Math.log1p(-p));
    }
    public static double binomialCdf(int n,int k,double p){
        if(n<0||n>10000||k<0||k>n||!Double.isFinite(p)||p<0||p>1)throw new IllegalArgumentException("Use 0 ≤ k ≤ n ≤ 10000 and 0 ≤ p ≤ 1");
        if(k==n||p==0)return 1;
        if(p==1)return 0;
        // Start at the interval boundary nearest the mode and recur away
        // from it. One log-binomial per CDF, not one per summand.
        boolean lower=k<=n*p;
        int j=lower?k:k+1;
        double term=binomial(n,j,p), sum=term, carry=0;
        while(term>0 && (lower?j>0:j<n)){
            if(lower){term*=((double)j/(n-j+1))*((1-p)/p);j--;}
            else{term*=((double)(n-j)/(j+1))*(p/(1-p));j++;}
            double y=term-carry,next=sum+y;carry=(next-sum)-y;sum=next;
            if(term<=sum*2e-16)break;
        }
        return lower?Math.min(1,sum):Math.max(0,1-sum);
    }
    public static double poisson(int k,double lambda){
        if(k<0||k>10000||!Double.isFinite(lambda)||lambda<0||lambda>700)throw new IllegalArgumentException("Use 0 ≤ k ≤ 10000, 0 ≤ lambda ≤ 700");
        if(lambda==0)return k==0?1:0;
        double log=-lambda+k*Math.log(lambda);
        for(int j=2;j<=k;j++)log-=Math.log(j);
        return Math.exp(log);
    }
    public static double poissonCdf(int k,double lambda){
        if(k<0||k>10000||!Double.isFinite(lambda)||lambda<0||lambda>700)throw new IllegalArgumentException("Use 0 ≤ k ≤ 10000, 0 ≤ lambda ≤ 700");
        if(lambda==0)return 1;
        double total=0;
        for(int j=0;j<=k;j++)total+=poisson(j,lambda);
        return Math.min(1,total);
    }
    private static double pdf(double x){return Math.exp(-x*x/2)/Math.sqrt(2*Math.PI);}
}
