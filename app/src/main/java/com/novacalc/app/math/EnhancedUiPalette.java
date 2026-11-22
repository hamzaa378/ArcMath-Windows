package com.novacalc.app.math;

/** Visual-only Enhanced workbench palette. Never used by authentic physical profiles. */
public final class EnhancedUiPalette {
    private EnhancedUiPalette() {}
    public static final int SHELL=0xff091625;
    public static final int BEZEL=0xff13283e;
    public static final int LCD=0xffe4f0eb;
    public static final int ACCENT=0xff64dfcf;
    public static final int MUTED=0xffa3bfd2;
    public static final int LIGHT=0xfff4fbff;
    public static int fill(String action,String printed) {
        if (action==null) return 0xff26384b;
        if (action.equals("EXE")||action.equals("=")) return 0xff087f83;
        if (action.equals("AC")) return 0xffad4f65;
        if (action.equals("DEL")) return 0xff86556d;
        if (action.equals("SHIFT")) return 0xffdcbb69;
        if (action.equals("HOME")||action.equals("ON")||action.equals("BACK")||action.equals("SETTINGS")) return 0xff345373;
        if (action.equals("CATALOG")||action.equals("FUNCTION")||action.equals("TOOLS")||action.equals("VARIABLE")) return 0xff345373;
        if (action.equals("+")||action.equals("−")||action.equals("×")||action.equals("÷")) return 0xff346380;
        if (printed!=null&&printed.length()==1&&Character.isDigit(printed.charAt(0))) return 0xff294056;
        return 0xff243d53;
    }
    public static int text(String action) { return "SHIFT".equals(action)?0xff18283a:LIGHT; }
}
