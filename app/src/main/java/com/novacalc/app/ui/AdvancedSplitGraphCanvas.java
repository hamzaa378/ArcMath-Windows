package com.novacalc.app.ui;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.view.MotionEvent;
import android.view.View;
import com.novacalc.app.math.AdvancedGraphTableInspector;

/** Advanced-only compact linked plot. Tap an X position to select the nearest
 * exact numerical table row. Never performs graph expressions on the UI draw path. */
public final class AdvancedSplitGraphCanvas extends View {
    public interface TraceListener {void selected(int row,double x);}
    private final AdvancedGraphTableInspector.Snapshot snapshot;
    private final Paint pen=new Paint(3);
    private final int[] colors={0xff69daf9,0xffedc56b,0xffba96f8,0xff77e1ad,
        0xfff49098,0xffd2d7f8,0xfff8bc78,0xff8cdee2,0xffe59ee2,0xff9dd987};
    private TraceListener callback;
    private int selected=0;
    private double minimumY,maximumY;
    public AdvancedSplitGraphCanvas(Context context,AdvancedGraphTableInspector.Snapshot data){
        super(context);if(data==null||data.rows.isEmpty())throw new IllegalArgumentException("Table required");
        snapshot=data;
        setContentDescription("Advanced plot and table. Touch the graph to select a linked table row.");
        computeBounds();
    }
    public void setTraceListener(TraceListener listener){callback=listener;}
    public int selectedRow(){return selected;}
    private void computeBounds(){
        minimumY=Double.POSITIVE_INFINITY;maximumY=Double.NEGATIVE_INFINITY;
        for(AdvancedGraphTableInspector.Row row:snapshot.rows)for(double y:row.y)if(Double.isFinite(y)){
            minimumY=Math.min(minimumY,y);maximumY=Math.max(maximumY,y);
        }
        if(!Double.isFinite(minimumY)||!Double.isFinite(maximumY)){minimumY=-1;maximumY=1;}
        if(maximumY-minimumY<1e-10){minimumY-=1;maximumY+=1;}
        double pad=(maximumY-minimumY)*.08;minimumY-=pad;maximumY+=pad;
    }
    private float screenX(double x,int width){
        return 24f+(float)((x-snapshot.minX)/(snapshot.maxX-snapshot.minX))*(width-40f);
    }
    private float screenY(double y,int height){
        return 22f+(float)((maximumY-y)/(maximumY-minimumY))*(height-48f);
    }
    @Override protected void onDraw(Canvas canvas){
        super.onDraw(canvas);int w=getWidth(),h=getHeight();if(w<80||h<70)return;
        canvas.drawColor(0xff121c2c);
        pen.setColor(0xff71849d);pen.setStrokeWidth(1.2f);
        canvas.drawLine(24,22,24,h-26,pen);
        if(minimumY<=0&&maximumY>=0)canvas.drawLine(24,screenY(0,h),w-16,screenY(0,h),pen);
        for(int series=0;series<snapshot.formulas.size();series++){
            pen.setColor(colors[series%colors.length]);pen.setStrokeWidth(2.3f);
            for(int i=1;i<snapshot.rows.size();i++){
                AdvancedGraphTableInspector.Row a=snapshot.rows.get(i-1),b=snapshot.rows.get(i);
                double ya=a.y[series],yb=b.y[series];
                if(!Double.isFinite(ya)||!Double.isFinite(yb)||
                    Math.abs(ya-yb)>(maximumY-minimumY)*.65)continue;
                canvas.drawLine(screenX(a.x,w),screenY(ya,h),screenX(b.x,w),screenY(yb,h),pen);
            }
        }
        float mark=screenX(snapshot.rows.get(selected).x,w);
        pen.setColor(0xfff8f4da);pen.setStrokeWidth(1.2f);
        canvas.drawLine(mark,20,mark,h-26,pen);
        pen.setTextSize(14);canvas.drawText("Linked graph  •  touch to trace",24,16,pen);
    }
    @Override public boolean onTouchEvent(MotionEvent event){
        int action=event.getAction()&255;
        if(action==MotionEvent.ACTION_DOWN||action==MotionEvent.ACTION_MOVE){
            int w=getWidth();if(w<=80)return true;
            double x=snapshot.minX+(event.getX()-24)/(w-40f)*(snapshot.maxX-snapshot.minX);
            selected=snapshot.nearestRow(x);invalidate();
            if(callback!=null)callback.selected(selected,snapshot.rows.get(selected).x);
            return true;
        }
        if(action==MotionEvent.ACTION_UP){performClick();return true;}
        return true;
    }
    @Override public boolean performClick(){super.performClick();return true;}
}
