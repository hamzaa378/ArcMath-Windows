package com.novacalc.app.math;
/** The original Ran# is one scalar calculator command, not an identifier. */
public final class PhysicalRandomToken {
    public static final char RANDOM='\uE1A3';
    private PhysicalRandomToken(){}
    public static String token(){return String.valueOf(RANDOM);}
    public static boolean isToken(char c){return c==RANDOM;}
    public static boolean direct(String value){return value!=null&&(value.trim().equalsIgnoreCase("rand")||value.trim().equals(token()));}
}
