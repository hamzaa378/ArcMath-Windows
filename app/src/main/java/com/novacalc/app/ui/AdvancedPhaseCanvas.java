package com.novacalc.app.ui;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.view.MotionEvent;
import android.view.View;
import com.novacalc.app.math.AdvancedPhasePortrait;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/** Native Advanced-only direction-field and phase portrait viewer.
 * Drawing and hit-testing use the same mathematical window. Never changes the calculator's registers. */
public final class AdvancedPhaseCanvas extends View {
    private AdvancedPhasePortrait.Model model;
    private List<AdvancedPhasePortrait.Vector> arrows;
    private final List<List<AdvancedPhasePortrait.Point>> paths=new ArrayList<>();
    private final Paint pen=new Paint(3);
    private double seedX,seedY;
    private boolean selected;
    private Listener listener;
    public interface Listener {void onSelected(double x,double y,String feedback);}
    public AdvancedPhaseCanvas(Context context,AdvancedPhasePortrait.Model initial){
        super(context);setContentDescription("Phase portrait. Tap a point to integrate trajectory.");
        setModel(initial);
    }
    public void setModel(AdvancedPhasePortrait.Model next){
        if(next==null)throw new IllegalArgumentException("Phase portrait model required");
        List<AdvancedPhasePortrait.Vector> sampled=next.field(17,17);
        model=next;arrows=sampled;paths.clear();selected=false;invalidate();
    }
    public void onSelection(Listener next){listener=next;}
    public int trajectoryCount(){return paths.size();}
    public void clearTrajectories(){paths.clear();selected=false;invalidate();}
    public List<AdvancedPhasePortrait.Point> lastTrajectory(){
        return paths.isEmpty()?java.util.Collections.emptyList():paths.get(paths.size()-1);
    }
    private float px(double x){return (float)((x-model.xMin)/(model.xMax-model.xMin)*getWidth());}
    private float py(double y){return (float)((model.yMax-y)/(model.yMax-model.yMin)*getHeight());}
    private double mx(float x){return model.xMin+x/getWidth()*(model.xMax-model.xMin);}
    private double my(float y){return model.yMax-y/getHeight()*(model.yMax-model.yMin);}
    public void select(double x,double y){
        // Compute before mutating the displayed phase portrait.
        List<AdvancedPhasePortrait.Point> candidate=model.trajectory(x,y,8,200,true);
        if(paths.size()==6)paths.remove(0);
        paths.add(candidate);selected=true;seedX=x;seedY=y;invalidate();
        if(listener!=null)listener.onSelected(x,y,String.format(Locale.ROOT,
            "Seed (%.6g, %.6g), %d trajectory samples. Tap another point to compare.",x,y,candidate.size()));
    }
    public double selectedX(){if(!selected)throw new IllegalStateException("Select a seed first");return seedX;}
    public double selectedY(){if(!selected)throw new IllegalStateException("Select a seed first");return seedY;}
    @Override protected void onDraw(Canvas canvas){
        super.onDraw(canvas);int w=getWidth(),h=getHeight();if(w<=0||h<=0)return;
        canvas.drawColor(0xff111d30);
        pen.setStrokeWidth(1);pen.setColor(0xff293e55);
        for(int i=1;i<10;i++){
            float x=i*w/10f,y=i*h/10f;
            canvas.drawLine(x,0,x,h,pen);canvas.drawLine(0,y,w,y,pen);
        }
        pen.setColor(0xff7d8da8);pen.setStrokeWidth(2);
        if(model.xMin<=0&&model.xMax>=0)canvas.drawLine(px(0),0,px(0),h,pen);
        if(model.yMin<=0&&model.yMax>=0)canvas.drawLine(0,py(0),w,py(0),pen);
        pen.setColor(0xff6ec6db);pen.setStrokeWidth(2);
        for(AdvancedPhasePortrait.Vector arrow:arrows){
            double norm=Math.hypot(arrow.dx,arrow.dy);
            if(norm<1e-12)continue;
            // Normalize in screen coordinates so arrows show direction for unequal windows.
            double vx=arrow.dx/(model.xMax-model.xMin)*w;
            double vy=-arrow.dy/(model.yMax-model.yMin)*h;
            double size=Math.hypot(vx,vy);if(size<1e-14)continue;
            float dx=(float)(vx/size*Math.min(w,h)/55),dy=(float)(vy/size*Math.min(w,h)/55);
            float cx=px(arrow.x),cy=py(arrow.y);
            canvas.drawLine(cx-dx,cy-dy,cx+dx,cy+dy,pen);
            canvas.drawLine(cx+dx,cy+dy,cx-dx*.10f-dy*.45f,cy-dy*.10f+dx*.45f,pen);
            canvas.drawLine(cx+dx,cy+dy,cx-dx*.10f+dy*.45f,cy-dy*.10f-dx*.45f,pen);
        }
        int[] colors={0xffffbd69,0xff95f9bc,0xffed96ee,0xfff68b94,0xffd5cb87,0xff8fc0ff};
        int k=0;
        for(List<AdvancedPhasePortrait.Point> trajectory:paths){
            pen.setColor(colors[k++%colors.length]);pen.setStrokeWidth(3);
            AdvancedPhasePortrait.Point previous=null;
            for(AdvancedPhasePortrait.Point p:trajectory){
                if(previous!=null)canvas.drawLine(px(previous.x),py(previous.y),px(p.x),py(p.y),pen);
                previous=p;
            }
        }
        if(selected){pen.setColor(0xffffffff);canvas.drawCircle(px(seedX),py(seedY),5,pen);}
        pen.setColor(0xfff4f5fb);pen.setTextSize(24);
        canvas.drawText("x' = "+shortLabel(model.first),12,30,pen);
        canvas.drawText("y' = "+shortLabel(model.second),12,59,pen);
    }
    private static String shortLabel(String expression){
        return expression.length()>20?expression.substring(0,17)+"…":expression;
    }
    @Override public boolean onTouchEvent(MotionEvent event){
        if(getWidth()<=0||getHeight()<=0)return false;
        int action=event.getAction()&255;
        if(action==MotionEvent.ACTION_DOWN)return true;
        if(action==MotionEvent.ACTION_UP){
            double x=mx(Math.max(0,Math.min(getWidth(),event.getX())));
            double y=my(Math.max(0,Math.min(getHeight(),event.getY())));
            try{select(x,y);}catch(RuntimeException failure){
                if(listener!=null)listener.onSelected(x,y,"Cannot integrate at this point: "+failure.getMessage());
            }
            performClick();return true;
        }
        return action==MotionEvent.ACTION_MOVE||action==MotionEvent.ACTION_CANCEL;
    }
    @Override public boolean performClick(){super.performClick();return true;}
}
