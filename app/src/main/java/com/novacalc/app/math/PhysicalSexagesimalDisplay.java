package com.novacalc.app.math;

import java.math.BigDecimal;
import java.math.RoundingMode;

/** Physical scientific FORMAT sexagesimal output, independent of Android.
 * Normalize rounded seconds, never emit 60 seconds or 60 minutes. */
public final class PhysicalSexagesimalDisplay {
    private PhysicalSexagesimalDisplay(){}
    public static String format(double value){
        if(!Double.isFinite(value)||Math.abs(value)>=2_147_483_647d)
            throw new IllegalArgumentException("Math ERROR: sexagesimal value out of range");
        BigDecimal magnitude=BigDecimal.valueOf(Math.abs(value));
        // The numeric answer is held at full precision; only the LCD
        // representation is rounded to its readable fractional seconds.
        BigDecimal totalSeconds=magnitude.multiply(BigDecimal.valueOf(3600))
            .setScale(6,RoundingMode.HALF_UP);
        BigDecimal[] deg=totalSeconds.divideAndRemainder(BigDecimal.valueOf(3600));
        BigDecimal[] min=deg[1].divideAndRemainder(BigDecimal.valueOf(60));
        long d=deg[0].longValueExact();int m=min[0].intValueExact();
        BigDecimal sec=min[1].stripTrailingZeros();
        String sign=value<0&&totalSeconds.signum()!=0?"−":"";
        return sign+d+"°"+m+"′"+sec.toPlainString()+"″";
    }
}
