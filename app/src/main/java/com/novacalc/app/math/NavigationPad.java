package com.novacalc.app.math;
/** Directional control-pad geometry shared by Android drawing and touch handling.
 * The center belongs to OK only on the CW; ES has four REPLAY directions.
 * Diagonal points are resolved to the nearest arrow center rather than an
 * unstable horizontal-vs-vertical tie. All coordinates are unit-normalized. */
public final class NavigationPad {
    private NavigationPad(){}
    public static final String[] DIRECTIONS={"UP","RIGHT","DOWN","LEFT"};
    private static final float[][] CENTERS={{.5f,.14f},{.83f,.5f},{.5f,.86f},{.17f,.5f}};
    public static String select(float x,float y,boolean cw){
        if(!Float.isFinite(x)||!Float.isFinite(y)||x<0||x>1||y<0||y>1)return "";
        if(Math.abs(x-.5f)<=.16f&&Math.abs(y-.5f)<=.17f)return cw?"OK":"";
        float best=Float.POSITIVE_INFINITY;int bestId=0;
        for(int k=0;k<4;k++){
            float dx=(x-CENTERS[k][0])*1.12f,dy=y-CENTERS[k][1];
            float distance=dx*dx+dy*dy;
            if(distance<best){best=distance;bestId=k;}
        }
        return DIRECTIONS[bestId];
    }
    public static String swipe(float dx,float dy,float width,float height){
        if(!(width>0&&height>0)||!Float.isFinite(dx)||!Float.isFinite(dy))return "";
        float x=dx/width,y=dy/height;
        if(Math.max(Math.abs(x),Math.abs(y))<.14f)return "";
        return Math.abs(x)>=Math.abs(y)?(x<0?"LEFT":"RIGHT"):(y<0?"UP":"DOWN");
    }
    public static float physicalWidth(float logicalWidth,float actualWidth,float virtualWidth){
        return logicalWidth*actualWidth/virtualWidth;
    }
    public static float physicalHeight(float logicalHeight,float actualHeight,float virtualHeight){
        return logicalHeight*actualHeight/virtualHeight;
    }
}
