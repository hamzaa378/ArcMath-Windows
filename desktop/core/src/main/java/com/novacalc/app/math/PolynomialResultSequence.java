package com.novacalc.app.math;

import java.util.ArrayList;
import java.util.List;
import java.util.function.DoubleFunction;

/** User-visible result pages in physical ES/CW order, without Android dependencies. */
public final class PolynomialResultSequence {
    private PolynomialResultSequence() {}

    public static String[] compose(double[] coefficients,Complex[] roots,boolean cw,
            DoubleFunction<String> numberFormat){
        if(coefficients==null||roots==null||numberFormat==null||coefficients.length<3)
            throw new IllegalArgumentException("Polynomial coefficients, roots and formatter required");
        int degree=coefficients.length-1;
        if(roots.length!=degree)throw new IllegalArgumentException("Incorrect number of roots");
        List<String> pages=new ArrayList<>();
        for(int i=0;i<roots.length;i++)pages.add("x"+(i+1)+" = "+roots[i]);
        // Both models show quadratic vertex coordinates after the roots.
        // The CW additionally shows cubic local minima/maxima when present.
        if(degree==2||(cw&&degree==3)){
            List<PolynomialExtrema.Point> points=PolynomialExtrema.forCoefficients(coefficients);
            if(points.isEmpty()&&cw&&degree==3)pages.add("No Local Max/Min");
            for(PolynomialExtrema.Point p:points){
                boolean min=p.kind==PolynomialExtrema.Kind.MINIMUM;
                if(!cw){
                    pages.add("X-Value "+(min?"Minimum":"Maximum")+" = "+numberFormat.apply(p.x));
                    pages.add("Y-Value "+(min?"Minimum":"Maximum")+" = "+numberFormat.apply(p.y));
                }else{
                    String title=degree==2?(min?"Min":"Max")+" of y=ax²+bx+c":
                        (min?"Local Min":"Local Max")+" of y";
                    pages.add(title+"\nx = "+numberFormat.apply(p.x));
                    pages.add(title+"\ny = "+numberFormat.apply(p.y));
                }
            }
        }
        return pages.toArray(new String[0]);
    }
}
