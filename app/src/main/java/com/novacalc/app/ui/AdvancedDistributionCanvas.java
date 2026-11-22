package com.novacalc.app.ui;
import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.view.MotionEvent;
import android.view.View;
import com.novacalc.app.math.AdvancedInferenceLab;

/** PDF/CDF plot (discrete families use sampled stems), Advanced-only. */
public final class AdvancedDistributionCanvas extends View {
  private final AdvancedInferenceLab.Family family;private final double a,b,from,to;
  private final Paint pen=new Paint(3);private double selected=Double.NaN;
  public AdvancedDistributionCanvas(Context context,AdvancedInferenceLab.Family family,double a,double b,double from,double to){
    super(context);if(!(to>from))throw new IllegalArgumentException("Increasing plot interval required");
    this.family=family;this.a=a;this.b=b;this.from=from;this.to=to;
    setContentDescription("Advanced probability distribution plot: density in cyan, CDF in amber. Tap to inspect x and probability.");
  }
  @Override protected void onDraw(Canvas c){super.onDraw(c);int w=getWidth(),h=getHeight();if(w<20||h<20)return;
    c.drawColor(0xff111d30);float left=52,top=22,right=w-15,bottom=h-54;
    pen.setStrokeWidth(2);pen.setColor(0xff72829a);
    c.drawLine(left,bottom,right,bottom,pen);c.drawLine(left,top,left,bottom,pen);
    double maximum=1;for(int i=0;i<201;i++){double x=from+(to-from)*i/200.;
      try{double density=AdvancedInferenceLab.pdf(family,x,a,b);if(Double.isFinite(density))maximum=Math.max(maximum,density);}
      catch(RuntimeException ignored){}}
    boolean discrete=family==AdvancedInferenceLab.Family.BINOMIAL||family==AdvancedInferenceLab.Family.POISSON;
    for(int part=0;part<2;part++){
      pen.setColor(part==0?0xff63e2eb:0xffffc369);
      float previousX=0,previousY=0;boolean valid=false;
      for(int i=0;i<301;i++){double x=from+(to-from)*i/300.;
        if(discrete&&part==0){x=Math.floor(x+.5);if(i>0&&Math.floor(from+(to-from)*(i-1)/300.+.5)==x)continue;}
        double y;
        try{y=part==0?AdvancedInferenceLab.pdf(family,x,a,b)/maximum:AdvancedInferenceLab.cdf(family,x,a,b);}
        catch(RuntimeException bad){valid=false;continue;}
        if(!Double.isFinite(y)||y<0){valid=false;continue;}
        float sx=left+(float)((x-from)/(to-from))*(right-left);
        float sy=bottom-(float)Math.min(1,Math.max(0,y))*(bottom-top);
        if(discrete&&part==0)c.drawLine(sx,bottom,sx,sy,pen);
        else if(valid)c.drawLine(previousX,previousY,sx,sy,pen);
        previousX=sx;previousY=sy;valid=true;
      }
    }
    pen.setTextSize(22);pen.setColor(0xffffffff);c.drawText(family.name().replace('_',' ')+" • density / CDF",left,20,pen);
    c.drawText(String.format(java.util.Locale.ROOT,"%.4g",from),left,bottom+25,pen);
    c.drawText(String.format(java.util.Locale.ROOT,"%.4g",to),right-55,bottom+25,pen);
    if(Double.isFinite(selected)){
      float x=left+(float)((selected-from)/(to-from))*(right-left);
      pen.setColor(0xfffafafa);c.drawLine(x,top,x,bottom,pen);
      pen.setTextSize(16);String value;
      try{value=String.format(java.util.Locale.ROOT,"x=%.5g  CDF=%.5g",selected,
        AdvancedInferenceLab.cdf(family,selected,a,b));}catch(RuntimeException bad){value="Outside domain";}
      c.drawText(value,left,bottom+49,pen);
    }
  }
  @Override public boolean onTouchEvent(MotionEvent event){int action=event.getAction()&255;
    if(action==MotionEvent.ACTION_DOWN||action==MotionEvent.ACTION_MOVE){
      double t=(event.getX()-52)/Math.max(1,getWidth()-67);selected=from+(to-from)*Math.max(0,Math.min(1,t));invalidate();return true;}
    if(action==MotionEvent.ACTION_UP){performClick();return true;}return true;
  }
  @Override public boolean performClick(){super.performClick();return true;}
}
