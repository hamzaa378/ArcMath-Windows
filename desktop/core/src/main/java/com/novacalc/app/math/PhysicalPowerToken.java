package com.novacalc.app.math;
/** Fixed square/cube/reciprocal commands in physical LineIO are one
 * calculator key, not a freely editable exponent. */
public final class PhysicalPowerToken {
    private static final char SQUARE='\uE1A0',CUBE='\uE1A1',INVERSE='\uE1A2';
    private PhysicalPowerToken(){}
    public static boolean isToken(char c){return c==SQUARE||c==CUBE||c==INVERSE;}
    public static String token(int exponent){return String.valueOf(switch(exponent){case 2->SQUARE;case 3->CUBE;case -1->INVERSE;default->throw new IllegalArgumentException("Fixed power");});}
    public static int exponent(char c){return switch(c){case SQUARE->2;case CUBE->3;case INVERSE->-1;default->throw new IllegalArgumentException("Fixed power");};}
    public static String label(char c){return switch(exponent(c)){case 2->"²";case 3->"³";default->"⁻¹";};}
}
