package com.novacalc.app.math;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/** Physical polynomial result coordinates after roots.
 * Quadratic vertex: both ES and CW. Cubic local extrema: original CW only.
 * Quartics and NovaCalc's higher-degree extensions do not acquire invented
 * original-calculator extrema pages.
 */
public final class PolynomialExtrema {
    private PolynomialExtrema() {}

    public enum Kind { MINIMUM, MAXIMUM }

    public static final class Point {
        public final Kind kind;
        public final double x, y;
        private Point(Kind kind,double x,double y) {
            this.kind=kind;this.x=x;this.y=y;
        }
    }
    /** Coefficients are highest degree first; returns extrema in x order. */
    public static List<Point> forCoefficients(double... coeffs) {
        if(coeffs==null || (coeffs.length!=3 && coeffs.length!=4))
            throw new IllegalArgumentException("Quadratic or cubic coefficients required");
        for(double c:coeffs)if(!Double.isFinite(c))
            throw new IllegalArgumentException("Finite coefficients required");
        double a=coeffs[0];
        if(a==0)throw new IllegalArgumentException("Leading coefficient cannot be zero");
        List<Point> out=new ArrayList<>();
        if(coeffs.length==3){
            double b=coeffs[1],c=coeffs[2];
            double x=-b/(2*a);
            double y=Math.fma(Math.fma(a,x,b),x,c);
            if(!Double.isFinite(x)||!Double.isFinite(y))
                throw new ArithmeticException("Quadratic vertex overflow");
            out.add(new Point(a>0?Kind.MINIMUM:Kind.MAXIMUM,x,y));
        }else{
            double b=coeffs[1],c=coeffs[2],d=coeffs[3];
            double discriminant=Math.fma(-3*a,c,b*b);
            // Zero discriminant is a stationary inflection, not an extremum.
            if(discriminant>0){
                double t=Math.sqrt(discriminant);
                double x1=(-b-t)/(3*a),x2=(-b+t)/(3*a);
                for(double x:new double[]{Math.min(x1,x2),Math.max(x1,x2)}){
                    if(!Double.isFinite(x))throw new ArithmeticException("Cubic vertex overflow");
                    double second=Math.fma(6*a,x,2*b);
                    double y=Math.fma(Math.fma(Math.fma(a,x,b),x,c),x,d);
                    if(!Double.isFinite(y)||!Double.isFinite(second))
                        throw new ArithmeticException("Cubic vertex overflow");
                    out.add(new Point(second>0?Kind.MINIMUM:Kind.MAXIMUM,x,y));
                }
            }
        }
        return Collections.unmodifiableList(out);
    }
}
