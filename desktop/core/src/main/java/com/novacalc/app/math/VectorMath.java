package com.novacalc.app.math;

public final class VectorMath {
    private VectorMath() {}
    private static void check(double[] a,double[] b){
        if(a==null||b==null||a.length<2||a.length>3||a.length!=b.length)throw new IllegalArgumentException("Use matching 2D or 3D vectors");
        for(double x:a)if(!Double.isFinite(x))throw new IllegalArgumentException("Invalid vector");
        for(double x:b)if(!Double.isFinite(x))throw new IllegalArgumentException("Invalid vector");
    }
    public static double dot(double[] a,double[] b){check(a,b);double r=0;for(int i=0;i<a.length;i++)r+=a[i]*b[i];return r;}
    public static double magnitude(double[] a){return Math.sqrt(dot(a,a));}
    public static double[] scale(double[] a,double scalar){
        if(a==null||a.length<2||a.length>3||!Double.isFinite(scalar))throw new IllegalArgumentException("Invalid vector or scalar");
        double[] c=a.clone();for(int i=0;i<c.length;i++)c[i]*=scalar;return c;
    }
    public static double[] cross(double[] a,double[] b){check(a,b);if(a.length!=3)throw new IllegalArgumentException("Cross product requires 3D vectors");
        return new double[]{a[1]*b[2]-a[2]*b[1],a[2]*b[0]-a[0]*b[2],a[0]*b[1]-a[1]*b[0]};}
    public static double[] add(double[] a,double[] b){check(a,b);double[] c=new double[a.length];for(int i=0;i<a.length;i++)c[i]=a[i]+b[i];return c;}
    public static double[] subtract(double[] a,double[] b){check(a,b);double[] c=new double[a.length];for(int i=0;i<a.length;i++)c[i]=a[i]-b[i];return c;}
    public static double[] unit(double[] a){double m=magnitude(a);if(m==0)throw new ArithmeticException("Zero vector has no direction");double[] v=new double[a.length];for(int i=0;i<a.length;i++)v[i]=a[i]/m;return v;}
    public static double angle(double[] a,double[] b){double m=magnitude(a)*magnitude(b);if(m==0)throw new ArithmeticException("Undefined angle for zero vector");return Math.acos(Math.max(-1,Math.min(1,dot(a,b)/m)));}
}
