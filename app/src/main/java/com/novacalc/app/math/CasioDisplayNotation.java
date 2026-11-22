package com.novacalc.app.math;

import java.math.BigDecimal;
import java.math.MathContext;
import java.math.RoundingMode;
import java.util.regex.Pattern;

/** Presentation-only notation for the ten-digit physical LCD. Never changes Ans or calculations. */
public final class CasioDisplayNotation {
    private CasioDisplayNotation() {}
    private static final Pattern NUMBER=Pattern.compile("[+-]?(?:[0-9]+(?:\\.[0-9]*)?|\\.[0-9]+)(?:[Ee][+-]?[0-9]+)?");
    public static final class Scientific {
        public final String mantissa;
        public final int exponent;
        public Scientific(String mantissa,int exponent){this.mantissa=mantissa;this.exponent=exponent;}
        public String text(){return mantissa+"×10^"+exponent;}
    }
    /**
     * A result already in E notation always gets a raised exponent. A plain decimal
     * is converted only when the renderer finds that it cannot fit at the normal
     * physical LCD font size. Non-numeric labels and complex output return null.
     */
    public static Scientific forDisplay(String raw,boolean widthOverflow,int significantDigits){
        if(raw==null||significantDigits<1||significantDigits>10)return null;
        String value=raw.trim().replace('−','-');
        if(!NUMBER.matcher(value).matches())return null;
        boolean hasExponent=value.indexOf('E')>=0||value.indexOf('e')>=0;
        if(!hasExponent&&!widthOverflow)return null;
        try{
            BigDecimal decimal=new BigDecimal(value);
            if(decimal.signum()==0)return null;
            BigDecimal rounded=decimal.round(new MathContext(significantDigits,RoundingMode.HALF_UP));
            int exponent=rounded.precision()-1-rounded.scale();
            BigDecimal mantissa=rounded.movePointLeft(exponent).stripTrailingZeros();
            return new Scientific(mantissa.toPlainString(),exponent);
        }catch(NumberFormatException|ArithmeticException ex){return null;}
    }
}
