package com.novacalc.app.math;

/** Reduced rational display with a bounded denominator. Never labels a
 * merely approximate irrational value as an exact fraction. */
public final class FractionMath {
    private FractionMath(){}
    public static final class Rational {
        public final long numerator,denominator;
        public Rational(long n,long d){
            if(d<=0)throw new IllegalArgumentException("Positive denominator required");
            long gcd=gcd(Math.abs(n),d);numerator=n/gcd;denominator=d/gcd;
        }
        public String improper(){return denominator==1?Long.toString(numerator):numerator+"/"+denominator;}
        public String mixed(){
            if(denominator==1)return Long.toString(numerator);
            long whole=Math.abs(numerator)/denominator,part=Math.abs(numerator)%denominator;
            if(whole==0)return (numerator<0?"−":"")+part+"/"+denominator;
            return (numerator<0?"−":"")+whole+" "+part+"/"+denominator;
        }
    }
    private static long gcd(long a,long b){while(b!=0){long v=a%b;a=b;b=v;}return a==0?1:a;}
    /** Returns null if a fraction would misrepresent a non-rational result. */
    public static Rational approximate(double value){
        if(!Double.isFinite(value)||Math.abs(value)>1e10)return null;
        long bestN=0,bestD=1;
        double bestError=Double.POSITIVE_INFINITY;
        for(long d=1;d<=10000;d++){
            double product=value*d;
            if(Math.abs(product)>Long.MAX_VALUE/2)break;
            long n=Math.round(product);
            double error=Math.abs(value-(double)n/d);
            if(error<bestError){bestN=n;bestD=d;bestError=error;}
            if(error<1e-14)break;
        }
        // Never turn a small non-zero answer into an exact 0/1 fraction.
        // This mattered for 1/10^12, where the old approximation chose 0.
        if(bestN==0 && value!=0.0)return null;
        if(bestError>1e-11*Math.max(1,Math.abs(value)))return null;
        return new Rational(bestN,bestD);
    }
    public static String format(double value,boolean mixed,String fallback){
        Rational rational=approximate(value);
        if(rational==null)return fallback;
        String result=mixed?rational.mixed():rational.improper();
        // Match the Casio fraction-display limit: number of digits plus
        // separators must fit within ten character positions.
        String digits=result.replace("−", "-").replace(" ", "");
        if(digits.length()>10)return fallback;
        return result;
    }
    public static boolean fractionExpression(String expression){
        if(expression==null||expression.indexOf('.')>=0)return false;
        String plain=expression.replaceAll("mixed\\((-?[0-9]+),([0-9]+),([0-9]+)\\)","1/2");
        return (expression.indexOf('/')>=0||expression.contains("mixed("))&&
                plain.matches("[0-9()+\\-*/×÷− ]+");
    }
}
