package com.novacalc.app.ui;

/** Original, independently drawn keycap color tokens. These are approximate
 * visual reference values, NOT manufacturer-certified spectrophotometer values.
 * No key bindings or numerical calculations are modified by this class.
 * ARGB values are deliberately independent of Android for source regression tests.
 */
public final class PhysicalKeyPalette {
    private PhysicalKeyPalette() {}
    public static final int WHITE = 0xfff4f4f2;
    public static final int BLACK = 0xff22252a;
    public static final int CW_SHELL = 0xff252628;
    public static final int ES_SHELL = 0xff34363d;
    public static final int CW_SHIFT = 0xffb9a476;
    public static final int ES_SHIFT = 0xff41434c;
    public static final int ES_ALPHA = 0xff41434c;
    public static final int ES_GREEN = 0xff557e4c;
    public static final int CW_NUMERIC = 0xff67686b;
    public static final int CW_SCIENTIFIC = 0xff515256;
    public static final int CW_CONTROL = 0xff434448;
    public static final int CW_EXECUTE = 0xff77787b;
    public static final int ES_NUMERIC = 0xff686b74;
    public static final int ES_SCIENTIFIC = 0xff464953;
    public static final int DJ_NUMERIC = 0xff878a9a;
    public static final int MJ_NUMERIC = 0xff68686b;
    public static final int DJ_ROSE = 0xffb2647b;
    public static final int MJ_VIOLET = 0xff874b7b;
    public static boolean isDigit(String key){return key != null && key.length()==1 && key.charAt(0)>='0' && key.charAt(0)<='9';}
    public static int scientificFill(boolean cw,String action){
        if(cw){
            if("SHIFT".equals(action))return CW_SHIFT;
            if(isDigit(action)||".".equals(action))return CW_NUMERIC;
            if("EXE".equals(action))return CW_EXECUTE;
            if("ON".equals(action)||"HOME".equals(action)||"SETTINGS".equals(action)||
                    "BACK".equals(action)||"VARIABLE".equals(action)||"FUNCTION".equals(action)||
                    "CATALOG".equals(action)||"TOOLS".equals(action))return CW_CONTROL;
            return CW_SCIENTIFIC;
        }
        if("SHIFT".equals(action))return ES_SHIFT;
        if("ALPHA".equals(action))return ES_ALPHA;
        if("DEL".equals(action)||"AC".equals(action))return ES_GREEN;
        if(isDigit(action)||".".equals(action)||"×10ˣ".equals(action)||"Ans".equals(action)||
                "=".equals(action)||"+".equals(action)||"−".equals(action)||
                "×".equals(action)||"÷".equals(action))return ES_NUMERIC;
        return ES_SCIENTIFIC;
    }
    public static int commercialFill(boolean dj,String action){
        if("AC".equals(action))return dj?0xffd5d6d9:MJ_VIOLET;
        if("C".equals(action))return dj?DJ_ROSE:MJ_VIOLET;
        if("DISP".equals(action))return dj?0xffd6d8db:0xff7c7e85;
        if(isDigit(action)||"00".equals(action)||"000".equals(action)||".".equals(action))
            return dj?DJ_NUMERIC:MJ_NUMERIC;
        if("+".equals(action))return 0xff3c3f49;
        if("=".equals(action))return dj?0xff3b3e49:0xff4f5157;
        return dj?0xff454653:0xff515156;
    }
    public static int commercialInk(boolean dj,String action){
        return dj&&("AC".equals(action)||"DISP".equals(action))?BLACK:WHITE;
    }
}
