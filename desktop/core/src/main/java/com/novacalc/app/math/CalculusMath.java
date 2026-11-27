package com.novacalc.app.math;

import java.util.HashMap;
import java.util.Map;

/** Numeric calculus (not symbolic algebra). */
public final class CalculusMath {
    private CalculusMath() {}
    private static double at(String expr,double x,Expression.Angle angle){
        Map<String,Complex> vars=new HashMap<>();vars.put("x",Complex.real(x));
        Complex c=Expression.eval(expr,angle,vars);
        if(Math.abs(c.im)>1e-9)throw new IllegalArgumentException("Real-valued function required");return c.re;
    }
    public static double derivative(String expr,double x,Expression.Angle angle){
        double h=1e-5*Math.max(1,Math.abs(x));
        return (at(expr,x-2*h,angle)-8*at(expr,x-h,angle)+8*at(expr,x+h,angle)-at(expr,x+2*h,angle))/(12*h);
    }
    public static double integral(String expr,double a,double b,Expression.Angle angle){
        if(!Double.isFinite(a)||!Double.isFinite(b))throw new IllegalArgumentException("Finite bounds required");
        if(a==b)return 0;
        int steps=2048;double h=(b-a)/steps;
        double sum=at(expr,a,angle)+at(expr,b,angle);
        for(int i=1;i<steps;i++)sum+=(i%2==0?2:4)*at(expr,a+i*h,angle);
        return sum*h/3;
    }
    public static double sigma(String expr,int from,int to,Expression.Angle angle){
        if(to<from||to-from>100000)throw new IllegalArgumentException("Summation requires 0–100000 terms in ascending order");
        double sum=0;for(int i=from;i<=to;i++)sum+=at(expr,i,angle);return sum;
    }
}
