package com.novacalc.app.math;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.regex.Pattern;

/** LCD rendering for entered DMS values; the AST evaluator retains numeric Ans. */
public final class SexagesimalMath {
    private SexagesimalMath() {}
    /** A physical time/DMS key is not the Degrees angle-unit suffix. */
    public static final char ENTRY='\uE180';
    public static String entry(){return String.valueOf(ENTRY);}
    private static final Pattern DMS_INPUT=Pattern.compile("[°"+ENTRY+"]\\s*\\d+(?:\\.\\d+)?[°"+ENTRY+"]");

    public static boolean hasDmsInput(String expression){
        return expression!=null&&DMS_INPUT.matcher(expression).find();
    }

    /** DMS/time arithmetic uses the numeric value, independent of angle
     * unit. The displayed range is documented as up to 9999999°59′59″. */
    public static boolean canFormatPhysical(Complex value){
        if(value==null||!value.finite()||value.im!=0)return false;
        BigDecimal decimal=value.decimalValue()!=null?value.decimalValue():BigDecimal.valueOf(value.re);
        return decimal.abs().multiply(BigDecimal.valueOf(3600)).compareTo(BigDecimal.valueOf(35999999999L))<=0;
    }
    public static String formatPhysical(Complex value){
        if(!canFormatPhysical(value))throw new IllegalArgumentException("Sexagesimal display range");
        BigDecimal decimal=value.decimalValue()!=null?value.decimalValue():BigDecimal.valueOf(value.re);
        BigDecimal total=decimal.abs().multiply(BigDecimal.valueOf(3600)).setScale(2,RoundingMode.HALF_UP);
        BigDecimal[] hour=total.divideAndRemainder(BigDecimal.valueOf(3600));
        BigDecimal[] minute=hour[1].divideAndRemainder(BigDecimal.valueOf(60));
        return (decimal.signum()<0?"−":"")+hour[0].toBigIntegerExact()+"°"+minute[0].toBigIntegerExact()+"′"+
            minute[1].stripTrailingZeros().toPlainString()+"″";
    }
    public static boolean physicalArithmeticResult(String expression){
        if(!hasDmsInput(expression))return false;
        // Explicitly documented arithmetic only, not trig/function outputs.
        String visible=expression.replace(ENTRY,'°');
        return visible.matches("[0-9.Ee°+−*/×÷()\\- ]+")&&!visible.contains("^");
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
