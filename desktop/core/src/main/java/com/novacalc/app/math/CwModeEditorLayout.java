package com.novacalc.app.math;

/** Geometry contract shared by the CW matrix/vector LCD renderer and touch
 * hit-testing. Coordinates are fractions of the LCD, independent of DPI. */
public final class CwModeEditorLayout {
    private CwModeEditorLayout(){}
    public static float centerX(int col,int columns){
        if(columns<1||columns>4||col<0||col>=columns)throw new IllegalArgumentException("Invalid column");
        return .10f+.80f*(col+.5f)/columns;
    }
    public static float centerY(int row,int rows){
        if(rows<1||rows>4||row<0||row>=rows)throw new IllegalArgumentException("Invalid row");
        return .38f+.42f*(row+.5f)/rows;
    }
    public static int hitColumn(float x,int columns){
        if(columns<1||columns>4)throw new IllegalArgumentException("Invalid width");
        return Math.max(0,Math.min(columns-1,(int)Math.floor((x-.10f)/.80f*columns)));
    }
    public static int hitRow(float y,int rows){
        if(rows<1||rows>4)throw new IllegalArgumentException("Invalid height");
        return Math.max(0,Math.min(rows-1,(int)Math.floor((y-.38f)/.42f*rows)));
    }
}
