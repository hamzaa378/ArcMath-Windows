package com.novacalc.app.math;

/** Input-ownership contract for virtual physical keys and LCD touch actions.
 * A gesture can activate only the surface on which it began. A finger
 * sliding onto a neighboring key must not activate either key accidentally.
 */
public final class PhysicalTouchPolicy {
    private PhysicalTouchPolicy() {}
    public static boolean stable(float x0,float y0,float x1,float y1,float tolerance){
        return Float.isFinite(x0)&&Float.isFinite(y0)&&Float.isFinite(x1)&&Float.isFinite(y1)
                &&Float.isFinite(tolerance)&&tolerance>=0
                &&Math.abs(x1-x0)<=tolerance&&Math.abs(y1-y0)<=tolerance;
    }
    public static boolean acceptKey(String initial,String release,float x0,float y0,float x1,float y1){
        return initial!=null&&!initial.isEmpty()&&stable(x0,y0,x1,y1,18f)
                &&(release==null||release.isEmpty()||initial.equals(release));
    }
    public static boolean acceptLcd(boolean downOnLcd,boolean upOnLcd){
        return downOnLcd&&upOnLcd;
    }
    public static boolean pointerInterruption(int maskedAction){
        return maskedAction==5||maskedAction==6; // Android ACTION_POINTER_DOWN / UP
    }
}
