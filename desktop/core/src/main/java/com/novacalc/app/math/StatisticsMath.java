package com.novacalc.app.math;

import java.util.Arrays;

/** Basic descriptive statistics and least-squares linear regression. */
public final class StatisticsMath {
    private StatisticsMath() {}
    public static double[] parse(String text) {
        if(text==null||text.trim().isEmpty())throw new IllegalArgumentException("Enter comma- or newline-separated values");
        String[] bits=text.trim().split("[,;\\s]+");
        if(bits.length>10000)throw new IllegalArgumentException("Maximum 10,000 values");
        double[] r=new double[bits.length];for(int i=0;i<bits.length;i++){
            r[i]=Double.parseDouble(bits[i]);if(!Double.isFinite(r[i]))throw new IllegalArgumentException("Invalid value");
        }return r;
    }
    public static double[] weighted(String values,String frequencies){
        double[] x=parse(values);if(frequencies==null||frequencies.trim().isEmpty())return x;
        double[] counts=parse(frequencies);if(counts.length!=x.length)throw new IllegalArgumentException("Frequency count must match input value count");
        long total=0;for(double f:counts){if(f<0||Math.rint(f)!=f)throw new IllegalArgumentException("Frequencies must be nonnegative integers");total+=(long)f;}
        if(total<1||total>10000)throw new IllegalArgumentException("Expanded frequencies must total 1–10000");
        double[] result=new double[(int)total];int pos=0;
        for(int i=0;i<x.length;i++)for(int j=0;j<(int)counts[i];j++)result[pos++]=x[i];
        return result;
    }
    public static double[] fit(String type,double[] x,double[] y){
        if(type.equals("QUADRATIC")){
            if(x.length!=y.length||x.length<3)throw new IllegalArgumentException("Quadratic regression requires ≥3 pairs");
            double sx=0,sx2=0,sx3=0,sx4=0,sy=0,sxy=0,sx2y=0;
            for(int i=0;i<x.length;i++){
                double z=x[i];double zz=z*z;
                sx+=z;sx2+=zz;sx3+=zz*z;sx4+=zz*zz;sy+=y[i];sxy+=z*y[i];sx2y+=zz*y[i];
            }
            EquationMath.Solution sol=EquationMath.solve(new double[][]{{x.length,sx,sx2},{sx,sx2,sx3},{sx2,sx3,sx4}},new double[]{sy,sxy,sx2y});
            if(sol.type!=EquationMath.Solution.Type.UNIQUE)throw new IllegalArgumentException("Quadratic fit has no unique coefficients");
            return sol.values;
        }
        double[] tx=x.clone(),ty=y.clone();
        for(int i=0;i<x.length;i++){
            if(type.equals("LOG")||type.equals("POWER")){
                if(x[i]<=0)throw new IllegalArgumentException("x must be positive for log/power regression");tx[i]=Math.log(x[i]);
            }
            if(type.equals("INVERSE")){
                if(x[i]==0)throw new IllegalArgumentException("x cannot be zero for inverse regression");tx[i]=1/x[i];
            }
            if(type.equals("EXP")||type.equals("ABX")||type.equals("POWER")){
                if(y[i]<=0)throw new IllegalArgumentException("y must be positive for exponential/power regression");ty[i]=Math.log(y[i]);
            }
        }
        double[] coeff=regression(tx,ty);
        if(type.equals("POWER")||type.equals("EXP")||type.equals("ABX"))coeff[0]=Math.exp(coeff[0]);
        if(type.equals("ABX"))coeff[1]=Math.exp(coeff[1]);
        return coeff;
    }
    public static double sum(double[] x){double s=0;for(double v:x)s+=v;return s;}
    public static double sumSquares(double[] x){double s=0;for(double v:x)s+=v*v;return s;}
    public static double mean(double[] x){check(x);return sum(x)/x.length;}
    public static double median(double[] x){check(x);double[] c=x.clone();Arrays.sort(c);return c.length%2==1?c[c.length/2]:(c[c.length/2-1]+c[c.length/2])/2;}
    public static double variance(double[] x,boolean sample){
        check(x);if(sample&&x.length<2)throw new IllegalArgumentException("Sample variance needs ≥2 values");
        double m=mean(x),s=0;for(double v:x)s+=(v-m)*(v-m);return s/(x.length-(sample?1:0));
    }
    public static double[] regression(double[] x,double[] y){
        check(x);check(y);if(x.length!=y.length||x.length<2)throw new IllegalArgumentException("Need paired x,y values");
        double mx=mean(x),my=mean(y),ssx=0,ssy=0,ssxy=0;
        for(int i=0;i<x.length;i++){double dx=x[i]-mx,dy=y[i]-my;ssx+=dx*dx;ssy+=dy*dy;ssxy+=dx*dy;}
        if(ssx==0||ssy==0)throw new IllegalArgumentException("Regression requires varying x and y");
        double slope=ssxy/ssx;return new double[]{my-slope*mx,slope,ssxy/Math.sqrt(ssx*ssy)};
    }
    private static void check(double[] x){if(x==null||x.length==0)throw new IllegalArgumentException("Enter values");for(double v:x)if(!Double.isFinite(v))throw new IllegalArgumentException("Invalid value");}
}
