package com.novacalc.desktop;

/**
 * Enhanced-only UI menu contract from Android v4.18.3 MainActivity.
 * ES and CW physical CATALOG/TOOLS/SETTINGS must never be extended with these.
 * This class describes UI actions; all mathematical work uses the original AST.
 */
public final class EnhancedTools {
    private EnhancedTools(){}
    public static final String[] ROOT={
        "Quick switch • 13 apps", "History • reopen expression", "Inspect complete result",
        "Readable display controls", "Power & CALC extras", "Spreadsheet extensions",
        "Complex output extensions", "Math Box visual extras",
        "Graphing workbench • Advanced", "Change calculator profile",
        "Advanced math workbench • 29 Android operations"
    };
    public static final String[] DISPLAY={
        "LCD text size", "TABLE visible rows", "Extended TABLE capacity",
        "SHIFT legend size", "All app settings"
    };
    public static final String[] LCD_SIZE={"Normal • 100%","Larger • 108% (default)","Largest • 116%"};
    public static final String[] TABLE_ROWS={
        "Auto • readable", "4 • spacious", "6 • balanced", "8 • compact", "10 • dense"
    };
    public static final String[] TABLE_CAPACITY={
        "Physical ES/CW limits (default)","Extended 100 rows","Extended 250 rows","Extended 500 rows"
    };
    public static final String[] SHIFT_LABELS={"Compact","Readable","Large (default)"};
    public static final String[] CALCULATE={
        "CALC (substitute)","SOLVE (numerical)","Prime factorization","Offline graph (extra)"
    };
    public static final String[] SPREADSHEET={
        "Copy/Fill from cell", "Delete selected cell", "Spreadsheet help"
    };
    public static final String[] COMPLEX={
        "Set rectangular form", "Set polar form", "Clear input"
    };
    public static final String[] MATHBOX={"Number line (inequality)","Unit circle"};
    public static final String[] POWER={"10ˣ","eˣ"};
}
