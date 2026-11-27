package com.novacalc.app.math;

/** Standard normal distribution probability integrals P, Q and R. */
public final class ProbabilityMath {
    private ProbabilityMath() {}
    public static double p(double t){
        if(!Double.isFinite(t))throw new IllegalArgumentException("Finite normal score required");
        if(t<=-10)return 0;
        if(t>=10)return 1;
        double v=Math.abs(t);int steps=2048;double h=v/steps;
        double sum=pdf(0)+pdf(v);
        for(int i=1;i<steps;i++)sum+=(i%2==0?2:4)*pdf(i*h);
        double q=0.5+Math.copySign(sum*h/3,t);
        return Math.max(0,Math.min(1,q));
    }
    public static double q(double t){return p(t)-0.5;}
    public static double r(double t){return 1-p(t);}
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
        if(k==n)return 1;
        // Sum whichever tail is shorter, avoiding catastrophic underflow at one end.
        if(k>n*p){double tail=0;for(int j=k+1;j<=n;j++)tail+=binomial(n,j,p);return Math.max(0,1-tail);}
        double total=0;for(int j=0;j<=k;j++)total+=binomial(n,j,p);return Math.min(1,total);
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
