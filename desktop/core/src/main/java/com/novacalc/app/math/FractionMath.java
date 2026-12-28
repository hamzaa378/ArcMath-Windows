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
        String digits=rational.mixed().replace("−", "-");
        if(digits.length()>10)return fallback;
        return result;
    }
    /** Physical conversion never invents an allowed fraction from a merely
     * close value. A decimal representation is accepted when its reduced
     * rational fits the LCD, or a reconstructed candidate rounds to the
     * same stored 15/23-digit decimal. */
    public static String formatPhysical(Complex value,boolean mixed,String fallback){
        if(value==null||!value.finite()||value.im!=0)return fallback;
        java.math.BigDecimal d=value.decimalValue();
        if(d!=null){
            d=d.stripTrailingZeros();
            if(d.scale()<=0)return d.toPlainString();
            if(d.scale()<=120){
                java.math.BigInteger n=d.unscaledValue(),den=java.math.BigInteger.TEN.pow(d.scale()),g=n.abs().gcd(den);
                n=n.divide(g);den=den.divide(g);
                try{
                    Rational r=new Rational(n.longValueExact(),den.longValueExact());
                    if(r.mixed().length()<=10)return mixed?r.mixed():r.improper();
                }catch(ArithmeticException ignored){}
            }
        }
        Rational r=approximate(value.re);
        if(r==null||r.mixed().length()>10)return fallback;
        if(d!=null){
            java.math.BigDecimal reconstructed=java.math.BigDecimal.valueOf(r.numerator)
                .divide(java.math.BigDecimal.valueOf(r.denominator),new java.math.MathContext(value.decimalPrecision(),java.math.RoundingMode.HALF_UP));
            if(reconstructed.compareTo(d)!=0)return fallback;
        }else if((double)r.numerator/r.denominator!=value.re)return fallback;
        return mixed?r.mixed():r.improper();
    }
    /** Convert a previously proven exact rational display without rounding
     * its numerator or reconstructing a denominator from a double. */
    public static String convertExact(String exact,boolean mixed,String fallback){
        if(exact==null)return fallback;
        String text=exact.replace('−','-');
        java.util.regex.Matcher m=java.util.regex.Pattern.compile("(-?)([0-9]+)(?: ([0-9]+))?/([0-9]+)").matcher(text);
        if(!m.matches())return fallback;
        try{
            long a=Long.parseLong(m.group(2)),d=Long.parseLong(m.group(4));
            long n=m.group(3)==null?a:Math.addExact(Math.multiplyExact(a,d),Long.parseLong(m.group(3)));
            if(!m.group(1).isEmpty())n=-n;
            Rational r=new Rational(n,d);
            if(r.mixed().length()>10)return fallback;
            return mixed?r.mixed():r.improper();
        }catch(RuntimeException error){return fallback;}
    }
    public static boolean fractionExpression(String expression){
        if(expression==null||expression.indexOf('.')>=0)return false;
        String plain=expression.replaceAll("mixed\\((-?[0-9]+),([0-9]+),([0-9]+)\\)","1/2");
        return (expression.indexOf('/')>=0||expression.contains("mixed("))&&
                plain.matches("[0-9()+\\-*/×÷− ]+");
    }
}
