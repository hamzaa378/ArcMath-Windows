package com.novacalc.app.math;

/** Optional NovaCalc SI-prefix result display approximation, not exact firmware. */
public final class EngineeringSymbols {
    private EngineeringSymbols() {}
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
