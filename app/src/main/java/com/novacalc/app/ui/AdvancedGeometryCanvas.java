package com.novacalc.app.ui;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.view.MotionEvent;
import android.view.View;
import com.novacalc.app.math.AdvancedGeometryScene;

/** Independent Advanced-only geometry viewport. Touch and drag a labeled
 * point to update connected segments and circles in real time. */
public final class AdvancedGeometryCanvas extends View {
    private AdvancedGeometryScene scene;
    private final Paint pen=new Paint(3);
    private Runnable changed;
    public interface PointMover { AdvancedGeometryScene move(String name,double x,double y); }
    private PointMover pointMover;
    public void onMove(PointMover next){pointMover=next;}
    private String moving;
    private float lastX,lastY;
    private double xmin=-10,xmax=10,ymin=-10,ymax=10;
    private double snapStep=0;
    /** Viewport changes are independent of geometry and graph snapshots. */
    public void zoom(double scale){
        if(!Double.isFinite(scale)||scale<=0)throw new IllegalArgumentException("Positive zoom factor required");
        double width=(xmax-xmin)*scale,height=(ymax-ymin)*scale;
        if(width<1e-4||height<1e-4||width>2e8||height>2e8)throw new IllegalArgumentException("Zoom limit reached");
        double cx=(xmin+xmax)/2,cy=(ymin+ymax)/2;
        xmin=cx-width/2;xmax=cx+width/2;ymin=cy-height/2;ymax=cy+height/2;invalidate();
    }
    public void pan(double fractionX,double fractionY){
        if(!Double.isFinite(fractionX)||!Double.isFinite(fractionY)||Math.abs(fractionX)>1||Math.abs(fractionY)>1)
            throw new IllegalArgumentException("Pan fraction must be within ±1");
        double dx=fractionX*(xmax-xmin),dy=fractionY*(ymax-ymin);
        xmin+=dx;xmax+=dx;ymin+=dy;ymax+=dy;invalidate();
    }
    public void fitScene(){
        if(scene.points().isEmpty()){xmin=-10;xmax=10;ymin=-10;ymax=10;invalidate();return;}
        double loX=Double.POSITIVE_INFINITY,hiX=Double.NEGATIVE_INFINITY;
        double loY=Double.POSITIVE_INFINITY,hiY=Double.NEGATIVE_INFINITY;
        for(AdvancedGeometryScene.Point p:scene.points()){
            loX=Math.min(loX,p.x);hiX=Math.max(hiX,p.x);
            loY=Math.min(loY,p.y);hiY=Math.max(hiY,p.y);
        }
        double xPad=Math.max(1,(hiX-loX)*.15),yPad=Math.max(1,(hiY-loY)*.15);
        xmin=loX-xPad;xmax=hiX+xPad;ymin=loY-yPad;ymax=hiY+yPad;invalidate();
    }
    public void setSnapStep(double step){
        if(!Double.isFinite(step)||step<0||step>1000)throw new IllegalArgumentException("Invalid grid snap");
        snapStep=step;
    }
    public double snapStep(){return snapStep;}
    private static double gridStep(double range){
        double raw=range/12.0,base=Math.pow(10,Math.floor(Math.log10(raw)));
        if(raw/base>5)return 10*base;if(raw/base>2)return 5*base;
        if(raw/base>1)return 2*base;return base;
    }
    public AdvancedGeometryCanvas(Context context,AdvancedGeometryScene scene){super(context);this.scene=scene;
        setContentDescription("Interactive Cartesian geometry: drag points to move their constructions");}
    public void setScene(AdvancedGeometryScene model){if(model==null)throw new IllegalArgumentException("Geometry required");scene=model;invalidate();}
    public void onChanged(Runnable callback){changed=callback;}
    private float sx(double x){return (float)((x-xmin)/(xmax-xmin)*getWidth());}
    private float sy(double y){return (float)((ymax-y)/(ymax-ymin)*getHeight());}
    private double mx(float x){return xmin+(x/getWidth())*(xmax-xmin);}
    private double my(float y){return ymax-(y/getHeight())*(ymax-ymin);}
    @Override protected void onDraw(Canvas c){super.onDraw(c);
        int w=getWidth(),h=getHeight();if(w<=0||h<=0)return;
        c.drawColor(0xff101c2f);
        pen.setStrokeWidth(1);
        double sxStep=gridStep(xmax-xmin),syStep=gridStep(ymax-ymin);
        for(int i=0;i<=64;i++){
            double x=(Math.ceil(xmin/sxStep)+i)*sxStep;if(x>xmax)break;
            pen.setColor(Math.abs(x)<sxStep*.00001?0xff899bb6:0xff29374c);
            c.drawLine(sx(x),0,sx(x),h,pen);
        }
        for(int i=0;i<=64;i++){
            double y=(Math.ceil(ymin/syStep)+i)*syStep;if(y>ymax)break;
            pen.setColor(Math.abs(y)<syStep*.00001?0xff899bb6:0xff29374c);
            c.drawLine(0,sy(y),w,sy(y),pen);
        }
        pen.setColor(0xffe3c685);pen.setStrokeWidth(3);
        for(AdvancedGeometryScene.Segment s:scene.segments()){
            AdvancedGeometryScene.Point a=scene.point(s.start),b=scene.point(s.end);
            c.drawLine(sx(a.x),sy(a.y),sx(b.x),sy(b.y),pen);
        }
        pen.setColor(0xff6fd7c5);pen.setStrokeWidth(2);
        pen.setStyle(Paint.Style.STROKE);
        for(AdvancedGeometryScene.Circle circle:scene.circles()){
            AdvancedGeometryScene.Point center=scene.point(circle.center);
            float pixelRadius=(float)(circle.radius/(xmax-xmin)*w);
            if(pixelRadius<1e6f)c.drawCircle(sx(center.x),sy(center.y),pixelRadius,pen);
        }
        pen.setStyle(Paint.Style.FILL);
        for(AdvancedGeometryScene.Point p:scene.points()){
            pen.setColor(p.id.equals(moving)?0xffffcd65:
                    scene.isEditablePoint(p.id)?0xff8dd9f2:0xffad9af8);
            c.drawCircle(sx(p.x),sy(p.y),8,pen);
            pen.setColor(0xfff5f7fe);pen.setTextSize(30);
            c.drawText(p.id,sx(p.x)+10,sy(p.y)-10,pen);
        }
    }
    /** Pan and pinch are deliberately not simulated: this surface supports
     * real point dragging, with editing and transformations from the tools. */
    @Override public boolean onTouchEvent(MotionEvent event){
        if(scene==null||getWidth()<=0||getHeight()<=0)return false;
        int action=event.getAction()&255;
        if(action==MotionEvent.ACTION_DOWN){
            lastX=event.getX();lastY=event.getY();moving=null;
            double closest=28*28;
            for(AdvancedGeometryScene.Point p:scene.points()){
                double dx=sx(p.x)-lastX,dy=sy(p.y)-lastY,d=dx*dx+dy*dy;
                if(d<=closest&&scene.isEditablePoint(p.id)){closest=d;moving=p.id;}
            }
            invalidate();return true;
        }
        if(action==MotionEvent.ACTION_MOVE&&moving!=null){
            float px=event.getX(),py=event.getY();
            try{
                double x=mx(Math.max(0,Math.min(getWidth(),px)));
                double y=my(Math.max(0,Math.min(getHeight(),py)));
                if(snapStep>0){x=Math.rint(x/snapStep)*snapStep;y=Math.rint(y/snapStep)*snapStep;}
                if(pointMover!=null)scene=pointMover.move(moving,x,y);
                else scene.putPoint(moving,x,y);
                lastX=px;lastY=py;
                if(changed!=null)changed.run();invalidate();
            }catch(RuntimeException ignored){}return true;
        }
        if(action==MotionEvent.ACTION_UP||action==MotionEvent.ACTION_CANCEL){
            boolean used=moving!=null;moving=null;invalidate();
            if(used)performClick();return used;
        }
        return true;
    }
    @Override public boolean performClick(){super.performClick();return true;}
}
