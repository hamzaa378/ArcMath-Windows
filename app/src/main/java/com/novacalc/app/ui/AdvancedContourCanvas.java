package com.novacalc.app.ui;
import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.view.MotionEvent;
import android.view.View;
import com.novacalc.app.math.AdvancedSurfaceContours;

/** Top-down contour view of an Advanced explicit z=f(x,y) surface. */
public final class AdvancedContourCanvas extends View {
  private final AdvancedSurfaceContours.Map contours;private final Paint pen=new Paint(3);
  private double selectedX=Double.NaN,selectedY=Double.NaN;
  public AdvancedContourCanvas(Context context,AdvancedSurfaceContours.Map map){
    super(context);if(map==null)throw new IllegalArgumentException("Contour map required");contours=map;
    setContentDescription("Advanced 3D contour map. Tap the map to inspect x and y coordinates.");
  }
  private float sx(double x,float left,float width){return left+(float)((x-contours.minX)/(contours.maxX-contours.minX))*width;}
  private float sy(double y,float top,float height){return top+(float)((contours.maxY-y)/(contours.maxY-contours.minY))*height;}
  @Override protected void onDraw(Canvas canvas){super.onDraw(canvas);int w=getWidth(),h=getHeight();if(w<30||h<30)return;
    canvas.drawColor(0xff101b2b);float left=50,top=28,width=Math.max(1,w-75),height=Math.max(1,h-92);
    pen.setColor(0xff64768f);pen.setStrokeWidth(1);
    for(int k=0;k<=4;k++){
      float gx=left+width*k/4f,gy=top+height*k/4f;
      canvas.drawLine(gx,top,gx,top+height,pen);canvas.drawLine(left,gy,left+width,gy,pen);
    }
    pen.setStrokeWidth(2.25f);
    for(AdvancedSurfaceContours.Segment s:contours.segments){
      int index=0;while(index<contours.levels.length-1&&s.level>contours.levels[index]+1e-12)index++;
      int red=70+Math.round(175f*index/Math.max(1,contours.levels.length-1));
      int blue=230-Math.round(145f*index/Math.max(1,contours.levels.length-1));
      pen.setColor(0xff000000|(red<<16)|(175<<8)|blue);
      canvas.drawLine(sx(s.x1,left,width),sy(s.y1,top,height),sx(s.x2,left,width),sy(s.y2,top,height),pen);
    }
    pen.setColor(0xffeef2fa);pen.setTextSize(18);
    canvas.drawText("3D SURFACE • TOP-DOWN CONTOURS",left,21,pen);
    canvas.drawText(String.format(java.util.Locale.ROOT,"x %.3g .. %.3g  | y %.3g .. %.3g",contours.minX,
      contours.maxX,contours.minY,contours.maxY),left,h-27,pen);
    if(Double.isFinite(selectedX)){
      float x=sx(selectedX,left,width),y=sy(selectedY,top,height);
      pen.setColor(0xffffff68);canvas.drawLine(x-10,y,x+10,y,pen);canvas.drawLine(x,y-10,x,y+10,pen);
      pen.setTextSize(16);canvas.drawText(String.format(java.util.Locale.ROOT,"(%.4g, %.4g)",selectedX,selectedY),left,h-7,pen);
    }
  }
  @Override public boolean onTouchEvent(MotionEvent event){int action=event.getAction()&255;
    if(action==MotionEvent.ACTION_DOWN||action==MotionEvent.ACTION_MOVE){
      float width=Math.max(1,getWidth()-75),height=Math.max(1,getHeight()-92);
      double x=Math.max(0,Math.min(1,(event.getX()-50)/width)),y=Math.max(0,Math.min(1,(event.getY()-28)/height));
      selectedX=contours.minX+(contours.maxX-contours.minX)*x;
      selectedY=contours.maxY-(contours.maxY-contours.minY)*y;invalidate();return true;
    }if(action==MotionEvent.ACTION_UP){performClick();return true;}return true;
  }
  @Override public boolean performClick(){super.performClick();return true;}
}
