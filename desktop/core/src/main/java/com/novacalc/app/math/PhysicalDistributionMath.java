package com.novacalc.app.math;

import java.math.BigDecimal;
import java.math.MathContext;

/** CW physical parameter arithmetic. Keep decimal input provenance until
 * centering, binomial reflection, or a domain test has been completed.
 * Probability kernels are double-precision numerical approximations, not
 * a reconstruction of Casio's firmware (published accuracy: six digits). */
public final class PhysicalDistributionMath {
    private PhysicalDistributionMath(){}
    private static final MathContext MC=MathContext.DECIMAL128;
    private static final BigDecimal HALF=new BigDecimal("0.5");
    private static final double SQRT_2PI=Math.sqrt(2*Math.PI);
    private static void requireSigma(BigDecimal sigma){
        if(sigma.signum()<=0)throw new IllegalArgumentException("Standard deviation must be positive");
    }
    private static BigDecimal standard(BigDecimal x,BigDecimal mean,BigDecimal sigma){
        return x.subtract(mean).divide(sigma,MC);
    }
    private static void probability(BigDecimal p){
        if(p.signum()<0||p.compareTo(BigDecimal.ONE)>0)
            throw new IllegalArgumentException("Probability must be from 0 to 1");
    }
    public static double normalPdf(BigDecimal x,BigDecimal mean,BigDecimal sd){
        requireSigma(sd);
        double z=standard(x,mean,sd).doubleValue();
        return Math.exp(-.5*z*z)/(sd.doubleValue()*SQRT_2PI);
    }
    public static double normalCdf(BigDecimal lo,BigDecimal hi,BigDecimal mean,BigDecimal sd){
        requireSigma(sd);
        if(hi.compareTo(lo)<0)throw new IllegalArgumentException("Upper limit must be >= lower limit");
        if(hi.compareTo(lo)==0)return 0;
        BigDecimal width=hi.subtract(lo).divide(sd,MC);
        double a=standard(lo,mean,sd).doubleValue(),b=standard(hi,mean,sd).doubleValue();
        double w=width.doubleValue(),mid=standard(lo.add(hi).multiply(HALF),mean,sd).doubleValue();
        // If the standardized interval is tiny, tail subtraction may round
        // both CDF endpoints to the same binary64 value. Simpson's rule on
        // the smooth Gaussian density is well-conditioned in this regime.
        if(w*Math.max(1,Math.abs(mid))<=1e-5){
            double left=Math.exp(-.5*a*a),center=Math.exp(-.5*mid*mid),right=Math.exp(-.5*b*b);
            return w*(left+4*center+right)/(6*SQRT_2PI);
        }
        return CWMath.normalCdf(a,b,0,1);
    }
    public static Complex inverseNormal(BigDecimal area,BigDecimal mean,BigDecimal sd){
        requireSigma(sd);probability(area);
        if(area.signum()==0||area.compareTo(BigDecimal.ONE)==0)
            throw new ArithmeticException("Inverse normal endpoint has no finite result");
        BigDecimal centered=area.subtract(HALF);
        double z;
        if(centered.abs().compareTo(new BigDecimal("1e-8"))<0)z=centered.doubleValue()*SQRT_2PI;
        else{
            BigDecimal tail=area.compareTo(HALF)>0?BigDecimal.ONE.subtract(area):area;
            double negative=CWMath.inverseNormal(tail.doubleValue(),0,1);
            z=area.compareTo(HALF)>0?-negative:negative;
        }
        BigDecimal result=mean.add(sd.multiply(BigDecimal.valueOf(z),MC),MC);
        return PhysicalRangePolicy.checked(Complex.physicalDecimal(result,false),0);
    }
    public static double binomial(int n,int k,BigDecimal p,boolean cumulative){
        probability(p);
        if(n<0||k<0||k>n||n>ProbabilityMath.MAX_DISCRETE_COUNT)
            throw new IllegalArgumentException("Use 0 ≤ x ≤ N");
        if(p.compareTo(HALF)>0){
            double q=BigDecimal.ONE.subtract(p).doubleValue();
            // Reflect the number of successes, retaining the small exact
            // failure probability rather than rounding p to 1.
            return cumulative?ProbabilityMath.binomialUpperTail(n,n-k,q):ProbabilityMath.binomial(n,n-k,q);
        }
        return cumulative?ProbabilityMath.binomialCdf(n,k,p.doubleValue()):ProbabilityMath.binomial(n,k,p.doubleValue());
    }
    public static int count(BigDecimal value){
        try{int v=value.intValueExact();if(v>=0&&v<=ProbabilityMath.MAX_DISCRETE_COUNT)return v;}
        catch(ArithmeticException ignored){}
        throw new IllegalArgumentException("Whole number 0–"+ProbabilityMath.MAX_DISCRETE_COUNT+" required");
    }
    public static String editable(Complex c){
        BigDecimal d=c.decimalValue()==null?BigDecimal.valueOf(c.re):c.decimalValue();
        d=d.stripTrailingZeros();
        return d.signum()==0||d.abs().compareTo(new BigDecimal("1e-9"))>=0&&d.abs().compareTo(new BigDecimal("1e10"))<0?d.toPlainString():d.toString();
    }
}
