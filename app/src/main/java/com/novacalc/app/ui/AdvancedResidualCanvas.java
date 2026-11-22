package com.novacalc.app.ui;
import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.view.MotionEvent;
import android.view.View;
import com.novacalc.app.math.AdvancedRegressionDiagnostics;
import java.util.Locale;

/** Advanced-only residual-versus-predicted diagnostic visualization. */
public final class AdvancedResidualCanvas extends View {
  private final AdvancedRegressionDiagnostics.Result result;private final Paint pen=new Paint(3);
  private int selected=-1;
  public AdvancedResidualCanvas(Context context,AdvancedRegressionDiagnostics.Result diagnostics){
    super(context);if(diagnostics==null)throw new IllegalArgumentException("Regression diagnostics required");
    result=diagnostics;setContentDescription("Polynomial residual plot. Tap to inspect a data point.");
  }
  private double minFit,maxFit,maxResidual;
  private void bounds(){minFit=Double.POSITIVE_INFINITY;maxFit=Double.NEGATIVE_INFINITY;maxResidual=0;
    for(int i=0;i<result.predicted.length;i++){
      minFit=Math.min(minFit,result.predicted[i]);maxFit=Math.max(maxFit,result.predicted[i]);
      maxResidual=Math.max(maxResidual,Math.abs(result.residual[i]));
    }
    if(maxFit-minFit<1e-8){minFit-=1;maxFit+=1;}
    maxResidual=Math.max(maxResidual,1e-8);
  }
  private float px(double value,int w){return 45f+(float)((value-minFit)/(maxFit-minFit))*(w-70f);}
  private float py(double value,int h){return 27f+(float)((maxResidual*1.15-value)/(maxResidual*2.3))*(h-95f);}
  @Override protected void onDraw(Canvas c){super.onDraw(c);int w=getWidth(),h=getHeight();if(w<80||h<90)return;
    bounds();c.drawColor(0xff101b2b);
    pen.setStrokeWidth(1.6f);pen.setColor(0xff73839d);
    float zero=py(0,h);c.drawLine(45,zero,w-25,zero,pen);
    c.drawLine(45,25,45,h-65,pen);
    for(int i=0;i<result.predicted.length;i++){
      int color=Double.isFinite(result.cooks[i])&&result.cooks[i]>4.0/result.x.length?0xffffac69:0xff75deed;
      pen.setColor(i==selected?0xffffff67:color);
      c.drawCircle(px(result.predicted[i],w),py(result.residual[i],h),i==selected?7:4,pen);
    }
    pen.setColor(0xffe8eef8);pen.setTextSize(17);
    c.drawText("RESIDUALS vs FITTED • orange = Cook's D > 4/n",45,20,pen);
    if(selected>=0)c.drawText(String.format(Locale.ROOT,"Row %d   fitted %.5g   residual %.5g",
        selected+1,result.predicted[selected],result.residual[selected]),45,h-19,pen);
    else c.drawText("Tap a point to inspect its residual",45,h-19,pen);
  }
  @Override public boolean onTouchEvent(MotionEvent event){int action=event.getAction()&255;
    if(action==MotionEvent.ACTION_DOWN||action==MotionEvent.ACTION_MOVE){
      if(getWidth()<80||getHeight()<90)return true;bounds();double best=Double.POSITIVE_INFINITY;int near=-1;
      for(int i=0;i<result.predicted.length;i++){
        double distance=Math.hypot(px(result.predicted[i],getWidth())-event.getX(),
          py(result.residual[i],getHeight())-event.getY());
        if(distance<best){best=distance;near=i;}
      }
      selected=best<26?near:-1;invalidate();return true;
    }
    if(action==MotionEvent.ACTION_UP){performClick();return true;}return true;
  }
  @Override public boolean performClick(){super.performClick();return true;}
}
