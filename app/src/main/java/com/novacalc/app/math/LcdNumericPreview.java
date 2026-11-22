package com.novacalc.app.math;

import java.math.BigDecimal;
import java.math.MathContext;
import java.math.RoundingMode;

/**
 * Readable, *display-only* previews for numeric values in narrow LCD cells.
 * Calculations, stored values, and unabridged horizontal-page contents are
 * never replaced by these rounded, scientific-notation previews.
 */
public final class LcdNumericPreview {
    private LcdNumericPreview() {}

    /** Preserve the significant digits (not just the trailing zeroes) of a
     * probability that cannot fit the cell. Non-numeric cells keep an ellipsis.
     */
    public static String compactCell(String original, int maxCharacters) {
        if(original==null)return "";
        if(maxCharacters<3)throw new IllegalArgumentException("Cell too narrow");
        if(original.codePointCount(0,original.length())<=maxCharacters)return original;
        String numeric=scientific(original,maxCharacters);
        return numeric!=null?numeric:LcdTextViewport.compactCell(original,maxCharacters);
    }

    /** Optional first-page summary. A following page starts at the FIRST
     * character of the original value; not a single digit is discarded.
     */
    public static String selectedSummary(String original,int maxCharacters){
        if(original==null||original.codePointCount(0,original.length())<=maxCharacters)return null;
        String prefix="",body=original;
        int eq=original.indexOf('=');
        if(eq>0&&eq<=5){prefix=original.substring(0,eq+1);body=original.substring(eq+1).trim();}
        // The approximation marker distinguishes the short preview from the
        // exact/full formatted value available on the next pages.
        String numeric=scientific(body,maxCharacters-prefix.length()-1);
        if(numeric==null)return null;
        return prefix.isEmpty()?"≈"+numeric:prefix.substring(0,prefix.length()-1)+"≈"+numeric;
    }

    /** Return null when scientific notation cannot fit or is not meaningful. */
    public static String scientific(String original,int maxCharacters){
        if(original==null||maxCharacters<4)return null;
        String value=original.trim().replace('−','-');
        if(!value.matches("[+-]?(?:\\d+(?:\\.\\d*)?|\\.\\d+)(?:[eE][+-]?\\d+)?"))return null;
        try{
            BigDecimal exact=new BigDecimal(value).stripTrailingZeros();
            if(exact.signum()==0)return "0";
            int exponent=exact.precision()-exact.scale()-1;
            for(int precision=12;precision>=1;precision--){
                BigDecimal rounded=exact.round(new MathContext(precision,RoundingMode.HALF_UP));
                int e=rounded.precision()-rounded.scale()-1;
                String mantissa=rounded.movePointLeft(e).stripTrailingZeros().toPlainString();
                String candidate=mantissa+"E"+(e<0?"-":"+")+Math.abs(e);
                if(candidate.length()<=maxCharacters)return candidate;
            }
        }catch(NumberFormatException | ArithmeticException ignored){
            return null;
        }
        return null;
    }
}
