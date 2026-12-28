package com.novacalc.app.math;

import java.math.BigDecimal;

/**
 * Scale-safe operations for the physical-size matrix/vector engine.
 * Registers are still stored as binary64; their decimal representations are
 * accumulated exactly, and rounded only at the expression-result boundary.
 * This avoids avoidable cancellation and scale-dependent false singularity.
 */
public final class PhysicalLinearAlgebra {
    private PhysicalLinearAlgebra(){}
    private static BigDecimal d(double x){if(!Double.isFinite(x))throw new ArithmeticException("Math ERROR: nonfinite register");return BigDecimal.valueOf(x);}
    private static BigDecimal[][] decimal(double[][] value){
        double[][] valid=MatrixMath.copy(value);
        BigDecimal[][] result=new BigDecimal[valid.length][valid[0].length];
        for(int i=0;i<valid.length;i++)for(int j=0;j<valid[i].length;j++)result[i][j]=d(valid[i][j]);
        return result;
    }
    private static void square(BigDecimal[][] a){if(a.length!=a[0].length)throw new IllegalArgumentException("Dimension ERROR: square matrix required");}
    public static double determinant(double[][] value){
        BigDecimal[][] a=decimal(value);square(a);return EquationMath.determinant(a).doubleValue();
    }
    public static double[][] inverse(double[][] value){
        BigDecimal[][] a=decimal(value);square(a);
        int n=a.length;double[][] inverse=new double[n][n];
        for(int col=0;col<n;col++){
            BigDecimal[] basis=new BigDecimal[n];for(int r=0;r<n;r++)basis[r]=r==col?BigDecimal.ONE:BigDecimal.ZERO;
            var solution=EquationMath.solveDecimal(a,basis);
            if(solution.type()!=EquationMath.Solution.Type.UNIQUE)throw new ArithmeticException("Math ERROR: matrix is singular");
            for(int r=0;r<n;r++)inverse[r][col]=solution.values()[r].doubleValue();
        }
        return inverse;
    }
    public static double[][] multiply(double[][] left,double[][] right){
        BigDecimal[][] a=decimal(left),b=decimal(right);
        if(a[0].length!=b.length)throw new IllegalArgumentException("Dimension ERROR: matrix inner dimensions must match");
        double[][] result=new double[a.length][b[0].length];
        for(int i=0;i<a.length;i++)for(int j=0;j<b[0].length;j++){
            BigDecimal sum=BigDecimal.ZERO;
            for(int k=0;k<a[0].length;k++)sum=sum.add(a[i][k].multiply(b[k][j]));
            result[i][j]=sum.doubleValue();
        }
        return result;
    }
    private static void same(double[] a,double[] b){
        if(a==null||b==null||a.length<2||a.length>3||a.length!=b.length)throw new IllegalArgumentException("Dimension ERROR");
        for(double v:a)d(v);for(double v:b)d(v);
    }
    public static double dot(double[] a,double[] b){
        same(a,b);BigDecimal sum=BigDecimal.ZERO;
        for(int i=0;i<a.length;i++)sum=sum.add(d(a[i]).multiply(d(b[i])));
        return sum.doubleValue();
    }
    private static double differenceOfProducts(double a,double b,double c,double e){
        return d(a).multiply(d(b)).subtract(d(c).multiply(d(e))).doubleValue();
    }
    public static double[] cross(double[] a,double[] b){
        same(a,b);
        if(a.length==2)return new double[]{0,0,differenceOfProducts(a[0],b[1],a[1],b[0])};
        return new double[]{differenceOfProducts(a[1],b[2],a[2],b[1]),
            differenceOfProducts(a[2],b[0],a[0],b[2]),differenceOfProducts(a[0],b[1],a[1],b[0])};
    }
    public static double magnitude(double[] a){
        same(a,a);double result=0;
        for(double v:a)result=Math.hypot(result,v);
        return result;
    }
    public static double[] unit(double[] a){
        same(a,a);double scale=0;for(double v:a)scale=Math.max(scale,Math.abs(v));
        if(scale==0)throw new ArithmeticException("Math ERROR: zero vector has no direction");
        double[] result=a.clone();for(int i=0;i<result.length;i++)result[i]/=scale;
        double norm=magnitude(result);for(int i=0;i<result.length;i++)result[i]/=norm;
        return result;
    }
    public static double angle(double[] a,double[] b){
        same(a,b);
        // Exact finite-decimal dot and cross before atan2. Stable for almost
        // parallel/antiparallel directions where acos loses all small angles.
        double sx=0,sy=0;for(double x:a)sx=Math.max(sx,Math.abs(x));for(double y:b)sy=Math.max(sy,Math.abs(y));
        if(sx==0||sy==0)throw new ArithmeticException("Math ERROR: zero vector angle");
        double[] u=a.clone(),v=b.clone();for(int i=0;i<u.length;i++){u[i]/=sx;v[i]/=sy;}
        return Math.atan2(magnitude(cross(u,v)),dot(u,v));
    }
}
