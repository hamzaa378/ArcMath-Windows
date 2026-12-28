package com.novacalc.app.math;

/** Optional NovaCalc SI-prefix result display approximation, not exact firmware. */
public final class EngineeringSymbols {
    private EngineeringSymbols() {}
    private static final int FIRST=0xE190;
    private static final int[] EXPONENTS={-3,-6,-9,-12,-15,3,6,9,12,15,18};
    private static final String[] PREFIXES={"m","μ","n","p","f","k","M","G","T","P","E"};
    public static boolean isToken(char ch){return ch>=FIRST&&ch<FIRST+EXPONENTS.length;}
    public static int exponent(char ch){return EXPONENTS[ch-FIRST];}
    public static String label(char ch){return PREFIXES[ch-FIRST];}
    public static String token(int exponent){
        for(int i=0;i<EXPONENTS.length;i++)if(EXPONENTS[i]==exponent)return String.valueOf((char)(FIRST+i));
        throw new IllegalArgumentException("Engineering exponent");
    }
    public static String suffix(int exponent){
        if(exponent==0)return "";
        for(int i=0;i<EXPONENTS.length;i++)if(EXPONENTS[i]==exponent)return PREFIXES[i];
        return null;
    }
    public static int standardExponent(java.math.BigDecimal value){
        if(value.signum()==0)return 0;
        java.math.BigDecimal rounded=value.round(new java.math.MathContext(10,java.math.RoundingMode.HALF_UP));
        return Math.floorDiv(rounded.precision()-rounded.scale()-1,3)*3;
    }
    public static java.math.BigDecimal roundedMantissa(java.math.BigDecimal value,int exponent){
        return value.scaleByPowerOfTen(-exponent).round(new java.math.MathContext(10,java.math.RoundingMode.HALF_UP)).stripTrailingZeros();
    }
    public static String format(double value, DisplayFormat fmt){
        if(!Double.isFinite(value)||value==0)return fmt.format(value);
        int exponent=(int)Math.floor(Math.log10(Math.abs(value))/3d)*3;
        if(exponent< -12||exponent>12)return fmt.format(value);
        final String[] prefixes={"p","n","µ","m","","k","M","G","T"};
        if(exponent==0)return fmt.format(value);
        // Keep mantissa within the engineering range despite floating error.
        double scaled=value/Math.pow(10,exponent);
        if(Math.abs(scaled)>=1000){scaled/=1000;exponent+=3;}
        int index=(exponent+12)/3;
        if(index<0||index>=prefixes.length)return fmt.format(value);
        return fmt.format(scaled)+prefixes[index];
    }
}
