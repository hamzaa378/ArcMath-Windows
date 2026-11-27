package com.novacalc.app.math;

import java.util.HashMap;
import java.util.Map;

/** Offline adaptive-safe sampler for NovaCalc's supplementary 2-D function plot. */
public final class GraphMath {
    private GraphMath(){}
    public static final class Series {
        public final double[] x,y;
        public final double minX,maxX,minY,maxY;
        Series(double[] x,double[] y,double minY,double maxY){
            this.x=x;this.y=y;this.minX=x[0];this.maxX=x[x.length-1];this.minY=minY;this.maxY=maxY;
        }
    }
    public static Series sample(String formula,double lo,double hi,Expression.Angle angle,
                                Map<String,Complex> original,int points){
        if(formula==null||formula.trim().isEmpty()||angle==null)throw new IllegalArgumentException("Function and angle unit are required");
        if(!Double.isFinite(lo)||!Double.isFinite(hi)||!(lo<hi)||hi-lo>1e9)
            throw new IllegalArgumentException("Finite plot range with lower < upper and width <= 10^9 required");
        if(points<21||points>501)throw new IllegalArgumentException("21–501 samples required");
        Map<String,Complex> memory=original==null?new HashMap<>():new HashMap<>(original);
        double[] xs=new double[points],ys=new double[points];
        double yMin=Double.POSITIVE_INFINITY,yMax=Double.NEGATIVE_INFINITY;
        int valid=0;
        for(int i=0;i<points;i++){
            double x=lo+(hi-lo)*i/(points-1.0);
            xs[i]=x;memory.put("x",Complex.real(x));
            try{
                Complex value=Expression.eval(formula,angle,memory);
                double y=value.re;
                if(value.finite()&&Math.abs(value.im)<=1e-10*Math.max(1,Math.abs(y))&&Double.isFinite(y)){
                    ys[i]=y;yMin=Math.min(yMin,y);yMax=Math.max(yMax,y);valid++;continue;
                }
            }catch(ArithmeticException|IllegalArgumentException ignored){/* gap at a pole or domain error */}
            ys[i]=Double.NaN;
        }
        if(valid<2)throw new IllegalArgumentException("Function has fewer than two real values in the selected range");
        if(yMin==yMax){double pad=Math.max(1,Math.abs(yMin)*0.1);yMin-=pad;yMax+=pad;}
        return new Series(xs,ys,yMin,yMax);
    }
}
