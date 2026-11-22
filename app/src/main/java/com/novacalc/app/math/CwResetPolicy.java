package com.novacalc.app.math;
/** Original fx-991CW Reset menu: data and user memories are separate. */
public final class CwResetPolicy {
    private CwResetPolicy(){}
    public enum Kind { SETTINGS_DATA, VARIABLE_MEMORY, INITIALIZE_ALL }
    public static String label(Kind k){switch(k){
        case SETTINGS_DATA:return "Settings & Data";
        case VARIABLE_MEMORY:return "Variable Memory";
        case INITIALIZE_ALL:return "Initialize All";
        default:throw new IllegalArgumentException("Reset kind required");
    }}
    public static boolean clearsAppData(Kind k){return k==Kind.SETTINGS_DATA||k==Kind.INITIALIZE_ALL;}
    public static boolean clearsUserMemory(Kind k){return k==Kind.VARIABLE_MEMORY||k==Kind.INITIALIZE_ALL;}
    public static boolean preservesContrastAndPowerOff(Kind k){return true;}
}
