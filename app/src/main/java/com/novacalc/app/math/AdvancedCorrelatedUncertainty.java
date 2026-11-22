package com.novacalc.app.math;

import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;
import java.util.Random;

/** Advanced-only Monte Carlo propagation of two correlated normal inputs through z=f(x,y).
 * Input correlation describes the input model, not a fitted or inferred correlation.
 * Every evaluation uses local scoped memory. The engine does not mutate calculator registers.
 */
public final class AdvancedCorrelatedUncertainty {
    private AdvancedCorrelatedUncertainty() {}
    public static final int MIN_SAMPLES=200, MAX_SAMPLES=4000;
    public static final class Report {
        public final String expression;
        public final double x,y,sigmaX,sigmaY,rho,central,dx,dy,linearSigma;
        public final double mean,standardDeviation,median,lower95,upper95,sampledCorrelation;
        public final int sampleCount;
        private final double[] xs,ys,zs;
        private Report(String expr,double x,double y,double sx,double sy,double r,double center,
                double dx,double dy,double linear,double mean,double sd,double median,double lo,double hi,
                double observed,double[] inputsX,double[] inputsY,double[] outputs){
            expression=expr;this.x=x;this.y=y;sigmaX=sx;sigmaY=sy;rho=r;central=center;
            this.dx=dx;this.dy=dy;linearSigma=linear;this.mean=mean;standardDeviation=sd;
            this.median=median;lower95=lo;upper95=hi;sampledCorrelation=observed;
            xs=inputsX.clone();ys=inputsY.clone();zs=outputs.clone();sampleCount=outputs.length;
        }
        public double[] outputSamples(){return zs.clone();}
        public String csv(){
            StringBuilder out=new StringBuilder("sample,input_x,input_y,output_z\n");
            for(int i=0;i<sampleCount;i++)out.append(i+1).append(',').append(xs[i]).append(',')
                    .append(ys[i]).append(',').append(zs[i]).append('\n');
            return out.toString();
        }
        public String readable(){return String.format(Locale.ROOT,
            "ADVANCED • CORRELATED INPUT UNCERTAINTY\nz = %s\n"+
            "Nominal x = %.9g, y = %.9g, z = %.9g\n"+
            "Input σx = %.9g, σy = %.9g; specified ρ = %.9g\n"+
            "Numerical partial derivatives: dz/dx = %.9g, dz/dy = %.9g\n"+
            "First-order output σ (with covariance) = %.9g\n"+
            "Fixed-seed antithetic normal draws = %d; sampled input correlation = %.9g\n"+
            "Sampled output mean = %.9g; sample standard deviation = %.9g\n"+
            "Sample median = %.9g; 2.5%%–97.5%% quantiles: [%.9g, %.9g]\n\n"+
            "These quantiles describe the simulated output distribution; they are NOT a " +
            "confidence interval for estimated parameters. Input distributions are assumed " +
            "bivariate normal with the specified correlation. Domain gaps reject the run.",
            expression,x,y,central,sigmaX,sigmaY,rho,dx,dy,linearSigma,sampleCount,
            sampledCorrelation,mean,standardDeviation,median,lower95,upper95);
        }
    }
    private static double finite(String expression,MathIODocument ast,Expression.Angle angle,
                                 Map<String,Complex> scoped,double x,double y){
        if(!Double.isFinite(x)||!Double.isFinite(y)||Math.abs(x)>1e9||Math.abs(y)>1e9)
            throw new IllegalArgumentException("Sampled input exceeds finite workspace limits");
        scoped.put("x",Complex.real(x));scoped.put("y",Complex.real(y));
        try{
            Complex output=MathIOEvaluator.eval(ast,angle,scoped,Collections.emptyMap());
            if(output==null||!output.finite()||!Double.isFinite(output.re)||
                Math.abs(output.im)>1e-10*Math.max(1,Math.abs(output.re))||Math.abs(output.re)>1e12)
                throw new IllegalArgumentException("Non-real or unbounded output in sampled region");
            return output.re;
        }catch(RuntimeException ex){
            throw new IllegalArgumentException("Expression undefined in sampled X/Y region",ex);
        }
    }
    private static double quantile(double[] sorted,double p){
        double at=p*(sorted.length-1);int a=(int)at;
        return sorted[a]+(sorted[Math.min(a+1,sorted.length-1)]-sorted[a])*(at-a);
    }
    public static Report analyze(String expression,Expression.Angle angle,Map<String,Complex> variables,
                                 double x,double y,double sigmaX,double sigmaY,double rho,int samples){
        if(expression==null||expression.trim().isEmpty()||expression.length()>160||
           expression.contains("=")||expression.toLowerCase(Locale.ROOT).contains("random")||
           expression.toLowerCase(Locale.ROOT).contains("ran#")||
           expression.toLowerCase(Locale.ROOT).contains("ranint"))
            throw new IllegalArgumentException("Use a deterministic expression z=f(x,y), up to 160 characters");
        if(!Double.isFinite(x)||!Double.isFinite(y)||Math.abs(x)>1e8||Math.abs(y)>1e8||
           !Double.isFinite(sigmaX)||!Double.isFinite(sigmaY)||
           !(sigmaX>0)||!(sigmaY>0)||sigmaX>1e6||sigmaY>1e6||
           !Double.isFinite(rho)||Math.abs(rho)>.99)
            throw new IllegalArgumentException("Finite inputs, positive σ (up to 1e6), and correlation -0.99 to +0.99 required");
        if(samples<MIN_SAMPLES||samples>MAX_SAMPLES||(samples&1)!=0)
            throw new IllegalArgumentException("Use an even sample count between 200 and 4000");
        MathIODocument compiled=MathIODocument.parse(expression.trim());
        Expression.Angle unit=angle==null?Expression.Angle.RAD:angle;
        Map<String,Complex> scoped=new HashMap<>(variables==null?Collections.emptyMap():variables);
        double central=finite(expression,compiled,unit,scoped,x,y);
        // Conservative bounded domain probes along both axes and diagonals.
        // This is a guard against common poles and domain holes, not a mathematical proof.
        for(int i=-32;i<=32;i++){
            double z=i/8.0;
            finite(expression,compiled,unit,scoped,x+z*sigmaX,y);
            finite(expression,compiled,unit,scoped,x,y+z*sigmaY);
            finite(expression,compiled,unit,scoped,x+z*sigmaX,y+z*sigmaY);
            finite(expression,compiled,unit,scoped,x+z*sigmaX,y-z*sigmaY);
        }
        double hx=Math.max(Math.abs(x)*1e-7,Math.max(1e-7,sigmaX*1e-4));
        double hy=Math.max(Math.abs(y)*1e-7,Math.max(1e-7,sigmaY*1e-4));
        hx=Math.min(hx,sigmaX/4);hy=Math.min(hy,sigmaY/4);
        if(x+hx==x||x-hx==x||y+hy==y||y-hy==y)
            throw new IllegalArgumentException("Input resolution too small for numerical partial derivatives");
        double xl=(central-finite(expression,compiled,unit,scoped,x-hx,y))/hx;
        double xr=(finite(expression,compiled,unit,scoped,x+hx,y)-central)/hx;
        double yl=(central-finite(expression,compiled,unit,scoped,x,y-hy))/hy;
        double yr=(finite(expression,compiled,unit,scoped,x,y+hy)-central)/hy;
        if(Math.abs(xl-xr)>Math.max(1e-6,1e-3*Math.max(Math.abs(xl),Math.abs(xr)))||
           Math.abs(yl-yr)>Math.max(1e-6,1e-3*Math.max(Math.abs(yl),Math.abs(yr))))
            throw new IllegalArgumentException("Non-smooth nominal point; linear sensitivity unreliable");
        double dx=(xl+xr)/2,dy=(yl+yr)/2;
        // Stable covariance propagation: (a+rho*b)^2+(1-rho^2)*b^2.
        double a=dx*sigmaX,b=dy*sigmaY;
        double linear=Math.hypot(a+rho*b,Math.sqrt(1-rho*rho)*b);
        if(!Double.isFinite(linear))throw new IllegalArgumentException("Linear uncertainty overflow");
        double[] xs=new double[samples],ys=new double[samples],zs=new double[samples];
        Random rng=new Random(42130L);double mean=0,m2=0,cov=0,varX=0,varY=0;
        double sy=Math.sqrt(1-rho*rho);
        // Antithetic sampling reduces Monte Carlo bias for linear functions.
        for(int i=0;i<samples;i+=2){
            double n1=rng.nextGaussian(),n2=rng.nextGaussian();
            for(int j=0;j<2;j++){
                double direction=j==0?1:-1;
                double inX=x+direction*sigmaX*n1;
                double inY=y+direction*sigmaY*(rho*n1+sy*n2);
                double out=finite(expression,compiled,unit,scoped,inX,inY);
                int n=i+j+1;xs[i+j]=inX;ys[i+j]=inY;zs[i+j]=out;
                double delta=out-mean;mean+=delta/n;m2+=delta*(out-mean);
                double ux=(inX-x)/sigmaX,uy=(inY-y)/sigmaY;
                varX+=ux*ux;varY+=uy*uy;cov+=ux*uy;
            }
        }
        double sd=Math.sqrt(Math.max(0,m2/(samples-1)));
        double observed=cov/Math.sqrt(varX*varY);
        if(!Double.isFinite(mean)||!Double.isFinite(sd)||!Double.isFinite(observed))
            throw new IllegalArgumentException("Nonfinite uncertainty output");
        double[] ordered=zs.clone();Arrays.sort(ordered);
        return new Report(expression.trim(),x,y,sigmaX,sigmaY,rho,central,dx,dy,linear,
            mean,sd,quantile(ordered,.5),quantile(ordered,.025),quantile(ordered,.975),
            observed,xs,ys,zs);
    }
}
