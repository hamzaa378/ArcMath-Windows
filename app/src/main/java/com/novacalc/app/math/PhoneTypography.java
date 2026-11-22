package com.novacalc.app.math;

/**
 * A pixel-density-independent layout policy for the drawn calculator faces.
 * The viewport is mapped onto the 420x875 portrait or 900x480 landscape
 * coordinate system. Text should keep its intended proportions on common
 * 6.1–6.7 inch phones without assuming a device DPI or changing hit targets.
 * Physical diagonal size alone is not observable from a Canvas View.
 */
public final class PhoneTypography {
    private PhoneTypography(){}
    public static float legendScale(int width,int height){
        if(width<=0||height<=0)throw new IllegalArgumentException("Positive viewport required");
        if(width>height*1.23f)return 1f; // landscape needs room above keycaps
        // Wider portrait ratios have more room for the printing.
        float ratio=(float)width/height;
        return Math.max(.96f,Math.min(1.08f,1f+(ratio-.47f)*.6f));
    }
    public static float legendSize(boolean wide,int preference,float screenScale){
        if(preference<0||preference>2||!Float.isFinite(screenScale))
            throw new IllegalArgumentException("Bad label preference");
        return (wide?12.2f:15.0f)*screenScale+(preference-1)*1.3f;
    }
    /** Text must not run through adjoining keycaps when a label is long. */
    public static float fitScale(float glyphWidth,float space){
        if(!(glyphWidth>0)||!(space>0))throw new IllegalArgumentException("Positive widths required");
        return Math.max(.67f,Math.min(1f,space/glyphWidth));
    }
}
