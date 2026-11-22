package com.novacalc.app.math;

import java.util.Arrays;
/** Enhanced-only XY observations and least-squares linear trend. No scientific mode state is mutated. */
public final class EnhancedScatterSeries {
    public static final int MAX_POINTS=64;
    private final double[] x,y;
    public final double intercept,slope,rSquared;
    public final boolean regression;
    private EnhancedScatterSeries(double[] x,double[] y,boolean regression){
        this.x=x;this.y=y;this.regression=regression;
        double mx=0,my=0;
        for(int i=0;i<x.length;i++){mx+=x[i]/x.length;my+=y[i]/y.length;}
        double xx=0,xy=0,yy=0;
        for(int i=0;i<x.length;i++){
            double dx=x[i]-mx,dy=y[i]-my;
            xx+=dx*dx;xy+=dx*dy;yy+=dy*dy;
        }
        if(!Double.isFinite(xx)||!Double.isFinite(xy)||!Double.isFinite(yy))
            throw new IllegalArgumentException("Scatter numerical range exceeded");
        if(regression && !(xx>1e-20))
            throw new IllegalArgumentException("Linear regression needs at least two distinct x values");
        this.slope=xx>1e-20?xy/xx:Double.NaN;
        this.intercept=xx>1e-20?my-slope*mx:Double.NaN;
        double residual=0;
        if(xx>1e-20){
            for(int i=0;i<x.length;i++){
                double error=y[i]-(intercept+slope*x[i]);residual+=error*error;
            }
        }
        this.rSquared=yy>1e-20?Math.max(0,Math.min(1,1-residual/yy)):(residual<1e-18?1:0);
        if(regression&&(!Double.isFinite(slope)||!Double.isFinite(intercept)||!Double.isFinite(rSquared)))
            throw new IllegalArgumentException("Regression is numerically unstable");
    }
    public static EnhancedScatterSeries create(double[] xx,double[] yy,boolean fit){
        if(xx==null||yy==null||xx.length!=yy.length||xx.length<2||xx.length>MAX_POINTS)
            throw new IllegalArgumentException("Scatter requires 2 to 64 XY observations");
        double[] x=xx.clone(),y=yy.clone();
        for(int i=0;i<x.length;i++){
            if(!Double.isFinite(x[i])||!Double.isFinite(y[i])||Math.abs(x[i])>1e9||Math.abs(y[i])>1e9)
                throw new IllegalArgumentException("Scatter coordinates must be finite, magnitude <= 10^9");
        }
        return new EnhancedScatterSeries(x,y,fit);
    }
    public int size(){return x.length;}
    public double x(int index){return x[index];}
    public double y(int index){return y[index];}
    public double[] xs(){return x.clone();}
    public double[] ys(){return y.clone();}
    public EnhancedScatterSeries withFit(boolean fit){return create(x,y,fit);}
    public EnhancedScatterSeries append(double[] extraX,double[] extraY){
        if(extraX==null||extraY==null||extraX.length!=extraY.length||extraX.length==0||x.length+extraX.length>MAX_POINTS)
            throw new IllegalArgumentException("Scatter observation limit exceeded");
        double[] nx=Arrays.copyOf(x,x.length+extraX.length),ny=Arrays.copyOf(y,y.length+extraY.length);
        System.arraycopy(extraX,0,nx,x.length,extraX.length);
        System.arraycopy(extraY,0,ny,y.length,extraY.length);
        return create(nx,ny,regression);
    }
}
