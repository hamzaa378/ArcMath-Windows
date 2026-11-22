package android.view;
/** JVM test-only pointer event with source-compatible Android accessors. */
public class MotionEvent {
    public static final int ACTION_DOWN=0,ACTION_UP=1,ACTION_MOVE=2,ACTION_CANCEL=3;
    private final int action;
    private final float x,y;
    private final long eventTime;
    public MotionEvent(){this(ACTION_DOWN,0,0,0);}
    private MotionEvent(int action,float x,float y,long eventTime){
        this.action=action;this.x=x;this.y=y;this.eventTime=eventTime;
    }
    public static MotionEvent obtain(long downTime,long eventTime,int action,float x,float y,int metaState){
        return new MotionEvent(action,x,y,eventTime);
    }
    public void recycle(){}
    public int getAction(){return action;}
    public float getX(){return x;}
    public float getY(){return y;}
    public long getEventTime(){return eventTime;}
}
