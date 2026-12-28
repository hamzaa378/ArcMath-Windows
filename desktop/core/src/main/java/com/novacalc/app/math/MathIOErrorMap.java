package com.novacalc.app.math;

import java.util.Locale;

/** Model-specific documented LCD error labels. Unknown conditions retain the
 * conservative Math ERROR label, rather than claiming undocumented precision.
 * The source exception still carries the detailed debugging information.
 */
public final class MathIOErrorMap {
    private MathIOErrorMap(){}
    public static String classify(Throwable ex,boolean cw,String app){
        if(ex==null)return "Math ERROR";
        String text=String.valueOf(ex.getMessage()).toLowerCase(Locale.ROOT);
        String area=app==null?"":app.toUpperCase(Locale.ROOT);
        if(text.contains("time out"))return cw?"Time Out":"Time Out Error";
        if(text.contains("circular"))return "Circular ERROR";
        if(text.contains("not defined")||text.startsWith("define f(")||text.startsWith("define g("))
            return cw?"Not Defined":"Math ERROR";
        if(text.contains("dimension")&&(area.equals("MATRIX")||area.equals("VECTOR")))
            return cw?"Dimension ERROR":"Dim ERROR";
        if(text.contains("variable")&&area.equals("EQUATION"))return "Variable ERROR";
        if(text.contains("cannot solve"))return "Cannot Solve";
        if((text.contains("memory")||text.contains("49 calculator input bytes"))&&area.equals("SPREADSHEET"))return "Memory ERROR";
        if(text.contains("range")&&(area.equals("TABLE")||area.equals("SPREADSHEET")))return "Range ERROR";
        if(text.contains("argument")||text.contains("requires integer")||
                text.contains("requires ordered")||text.contains("proper numerator"))return "Argument ERROR";
        if(text.contains("syntax")||text.contains("unbalanced")||
                text.contains("missing closing")||text.contains("unexpected character")||
                text.contains("expression incomplete")||text.contains("empty statement")||
                text.contains("invalid number")||text.contains("unknown symbol")||
                text.contains("unsupported expression syntax"))return "Syntax ERROR";
        return "Math ERROR";
    }
}
