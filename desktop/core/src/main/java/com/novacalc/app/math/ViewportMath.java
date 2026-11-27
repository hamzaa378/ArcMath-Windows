package com.novacalc.app.math;
/** Pure geometry for aspect-correct fitting of calculator bezels on Android viewports. */
public final class ViewportMath {
    private ViewportMath(){}
    public static final int PORTRAIT_W=420,PORTRAIT_H=875,LANDSCAPE_W=900,LANDSCAPE_H=480;
    public static final class Fit {
        public final float scale,left,top,width,height;
        public final boolean landscape;
        Fit(float scale,float left,float top,float width,float height,boolean landscape){
            this.scale=scale;this.left=left;this.top=top;this.width=width;this.height=height;this.landscape=landscape;
        }
    }
    public static Fit fit(float availableW,float availableH){
        if(!(availableW>0&&availableH>0)||!Float.isFinite(availableW)||!Float.isFinite(availableH))
            throw new IllegalArgumentException("Viewport dimensions must be positive finite values");
        boolean wide=availableW>1.25*availableH;
        float virtualW=wide?LANDSCAPE_W:PORTRAIT_W,virtualH=wide?LANDSCAPE_H:PORTRAIT_H;
        float scale=Math.min(availableW/virtualW,availableH/virtualH);
        float width=scale*virtualW,height=scale*virtualH;
        return new Fit(scale,(availableW-width)/2,(availableH-height)/2,width,height,wide);
    }
}
