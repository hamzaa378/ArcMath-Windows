package android.graphics;
/** JVM simulation of the Android RectF methods needed by UI hit testing. */
public class RectF {
    public float left,top,right,bottom;
    public RectF(float a,float b,float c,float d){left=a;top=b;right=c;bottom=d;}
    public float width(){return right-left;}
    public float height(){return bottom-top;}
    public float centerX(){return (left+right)/2;}
    public float centerY(){return (top+bottom)/2;}
    public void set(float a,float b,float c,float d){left=a;top=b;right=c;bottom=d;}
    public boolean contains(float x,float y){return left<=x&&x<right&&top<=y&&y<bottom;}
}
