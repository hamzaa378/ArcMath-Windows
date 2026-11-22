package com.novacalc.app.ui;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.view.MotionEvent;
import android.view.View;
import com.novacalc.app.math.AdvancedUncertaintyDistribution;
import java.util.Locale;

/** Advanced-only native, touch-selectable histogram / empirical CDF.
 * Data is fixed on construction; draw and touch never evaluate expressions. */
public final class AdvancedUncertaintyCanvas extends View {
    public interface SelectionListener {void selected(int bin,String description);}
    private final AdvancedUncertaintyDistribution distribution;
    private final Paint pen=new Paint(3);
    private SelectionListener listener;
    private boolean cdf=false;
    private int selected=0;
    public AdvancedUncertaintyCanvas(Context context,AdvancedUncertaintyDistribution data){
        super(context);if(data==null)throw new IllegalArgumentException("Uncertainty distribution required");
        distribution=data;
        setContentDescription("Advanced uncertainty plot. Tap any bar or CDF coordinate to inspect a histogram bin.");
    }
    public void setCdf(boolean enabled){cdf=enabled;invalidate();}
    public boolean isCdf(){return cdf;}
    public int selectedBin(){return selected;}
    public void setOnSelection(SelectionListener callback){listener=callback;}
    private float px(double x,int w){return 42f+(float)((x-distribution.min)/(distribution.max-distribution.min))*(w-60f);}
    @Override protected void onDraw(Canvas canvas){
        super.onDraw(canvas);int w=getWidth(),h=getHeight();if(w<120||h<100)return;
        canvas.drawColor(0xff132034);
        float left=42f,right=w-18f,top=34f,bottom=h-36f;
        pen.setColor(0xff52647d);pen.setStrokeWidth(1.2f);
        canvas.drawLine(left,top,left,bottom,pen);canvas.drawLine(left,bottom,right,bottom,pen);
        pen.setTextSize(14f);pen.setColor(0xffeef2fa);
        canvas.drawText(cdf?"Empirical CDF (0–100%)":"Sample counts per bin",left,21f,pen);
        double limit=cdf?1:Math.max(1,distribution.maxCount());
        pen.setColor(0xff28425d);pen.setStrokeWidth(1f);
        for(int k=1;k<=4;k++){
            float y=bottom-(bottom-top)*k/4f;
            canvas.drawLine(left,y,right,y,pen);
        }
        if(!cdf){
            for(int i=0;i<distribution.bins;i++){
                float xl=px(distribution.start(i),w)+1,xr=px(distribution.end(i),w)-1;
                float y=bottom-(float)(distribution.count(i)/limit)*(bottom-top);
                pen.setColor(i==selected?0xffffce78:0xff65c8df);
                canvas.drawRect(xl,y,xr,bottom-1,pen);
            }
        }else{
            pen.setColor(0xff71e9b7);pen.setStrokeWidth(2.2f);
            float prevX=px(distribution.min,w),prevY=bottom;
            // The CDF is the exact empirical fraction at each inspected coordinate.
            for(int i=1;i<=100;i++){
                double x=distribution.min+(distribution.max-distribution.min)*i/100.;
                float x1=px(x,w),y1=bottom-(float)(distribution.cdfAt(x)*(bottom-top));
                canvas.drawLine(prevX,prevY,x1,y1,pen);prevX=x1;prevY=y1;
            }
            pen.setColor(0xffffce78);pen.setStrokeWidth(1.3f);
            canvas.drawLine(px(distribution.start(selected),w),top,
                px(distribution.start(selected),w),bottom,pen);
        }
        pen.setColor(0xfff4f5fb);pen.setTextSize(12f);
        canvas.drawText(String.format(Locale.ROOT,"%.4g",distribution.min),left,bottom+20f,pen);
        canvas.drawText(String.format(Locale.ROOT,"%.4g",distribution.max),right-58f,bottom+20f,pen);
    }
    /** Coordinate selection uses the same histogram interval mapping as the renderer. */
    public int selectAt(float position,int width){
        if(width<120)throw new IllegalArgumentException("Canvas too narrow to select a distribution bin");
        double fraction=(position-42f)/(width-60f);
        int index=(int)Math.floor(fraction*distribution.bins);
        selected=Math.min(distribution.bins-1,Math.max(0,index));invalidate();
        if(listener!=null)listener.selected(selected,distribution.binSummary(selected));
        return selected;
    }
    @Override public boolean onTouchEvent(MotionEvent event){
        int action=event.getAction()&255;
        if(action==MotionEvent.ACTION_DOWN)return true;
        if(action==MotionEvent.ACTION_UP){
            if(getWidth()>=120)selectAt(event.getX(),getWidth());
            performClick();return true;
        }
        return action==MotionEvent.ACTION_MOVE||action==MotionEvent.ACTION_CANCEL;
    }
    @Override public boolean performClick(){super.performClick();return true;}
}
