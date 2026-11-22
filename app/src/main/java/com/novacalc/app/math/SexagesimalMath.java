package com.novacalc.app.math;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.regex.Pattern;

/** LCD rendering for entered DMS values; the AST evaluator retains numeric Ans. */
public final class SexagesimalMath {
    private SexagesimalMath() {}
    private static final Pattern DMS_INPUT=Pattern.compile("°\\s*\\d+(?:\\.\\d+)?°");

    public static boolean hasDmsInput(String expression){
        return expression!=null&&DMS_INPUT.matcher(expression).find();
    }

    public static String format(double result, Expression.Angle unit){
        if(!Double.isFinite(result)||unit==null)
            throw new IllegalArgumentException("DMS display requires finite input and angle unit");
        double inDegrees=unit==Expression.Angle.DEG?result:
            unit==Expression.Angle.RAD?Math.toDegrees(result):result*.9;
        boolean minus=inDegrees<0;
        double abs=Math.abs(inDegrees);
        long degree=(long)Math.floor(abs);
        double fractionalMinutes=(abs-degree)*60;
        long minute=(long)Math.floor(fractionalMinutes);
        // Limit round-off-induced seconds like 59.999999999997 to 60.000000.
        BigDecimal seconds=BigDecimal.valueOf((fractionalMinutes-minute)*60)
            .setScale(6,RoundingMode.HALF_UP);
        if(seconds.compareTo(BigDecimal.valueOf(60))>=0){
            seconds=BigDecimal.ZERO;minute++;
        }
        if(minute>=60){degree++;minute=0;}
        return (minus?"−":"")+degree+"°"+minute+"′"+
            seconds.stripTrailingZeros().toPlainString()+"″";
    }
}
