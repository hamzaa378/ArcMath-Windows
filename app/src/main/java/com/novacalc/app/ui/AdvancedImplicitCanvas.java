package com.novacalc.app.ui;
import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Path;
import android.view.MotionEvent;
import android.view.View;
import com.novacalc.app.math.AdvancedImplicit3D;
import java.util.*;

/** Touch-controlled triangle mesh for Advanced-only implicit iso-surfaces. */
public final class AdvancedImplicitCanvas extends View {
  private final AdvancedImplicit3D surface;private final Paint brush=new Paint(3);
  private final Path path=new Path();private double yaw=Math.toRadians(32),pitch=Math.toRadians(30),zoom=1;
  private float previousX,previousY;
  private static final class Face {float[] a,b,c;double depth,light;}
  public AdvancedImplicitCanvas(Context context,AdvancedImplicit3D surface){super(context);this.surface=surface;
    setContentDescription("Implicit 3D surface. Drag to rotate, use Zoom buttons to magnify.");}
  public double yawDegrees(){return Math.toDegrees(yaw);}
  public double pitchDegrees(){return Math.toDegrees(pitch);}
  public double zoom(){return zoom;}
  public void restoreView(double yawDegrees,double pitchDegrees,double factor){
    if(!Double.isFinite(yawDegrees)||Math.abs(yawDegrees)>36000||!Double.isFinite(pitchDegrees)||
       Math.abs(pitchDegrees)>80||!Double.isFinite(factor)||factor<.3||factor>4)
      throw new IllegalArgumentException("Invalid saved implicit 3D camera");
    yaw=Math.toRadians(yawDegrees);pitch=Math.toRadians(pitchDegrees);zoom=factor;invalidate();
  }
  public void resetCamera(){yaw=Math.toRadians(32);pitch=Math.toRadians(30);zoom=1;invalidate();}
  public void rotate(double delta){if(!Double.isFinite(delta))throw new IllegalArgumentException("Rotation");yaw+=Math.toRadians(delta);invalidate();}
  public void tilt(double delta){if(!Double.isFinite(delta))throw new IllegalArgumentException("Tilt");
    pitch=Math.max(Math.toRadians(-80),Math.min(Math.toRadians(80),pitch+Math.toRadians(delta)));invalidate();}
  public void magnify(double factor){if(!Double.isFinite(factor)||zoom*factor<.3||zoom*factor>4)throw new IllegalArgumentException("Zoom 0.3..4");zoom*=factor;invalidate();}
  private double[] project(double[] p){
    double x=(p[0]-(surface.x0+surface.x1)/2)/((surface.x1-surface.x0)/2);
    double y=(p[1]-(surface.y0+surface.y1)/2)/((surface.y1-surface.y0)/2);
    double z=(p[2]-(surface.z0+surface.z1)/2)/((surface.z1-surface.z0)/2);
    double h=x*Math.cos(yaw)-y*Math.sin(yaw),d=x*Math.sin(yaw)+y*Math.cos(yaw);
    double vertical=d*Math.sin(pitch)-z*Math.cos(pitch),depth=d*Math.cos(pitch)+z*Math.sin(pitch);
    double size=Math.min(getWidth(),getHeight())*.29*zoom;
    return new double[]{getWidth()/2.+h*size,getHeight()/2.+vertical*size,depth};
  }
  @Override protected void onDraw(Canvas canvas){super.onDraw(canvas);if(getWidth()==0||getHeight()==0)return;
    canvas.drawColor(0xff101b2b);ArrayList<Face> faces=new ArrayList<>();
    for(AdvancedImplicit3D.Triangle triangle:surface.triangles()){
      double[] pa=project(triangle.a),pb=project(triangle.b),pc=project(triangle.c);Face face=new Face();
      face.a=new float[]{(float)pa[0],(float)pa[1]};face.b=new float[]{(float)pb[0],(float)pb[1]};
      face.c=new float[]{(float)pc[0],(float)pc[1]};face.depth=(pa[2]+pb[2]+pc[2])/3;
      double[] normal=triangle.normal();face.light=.35+.65*Math.abs(normal[0]*.4+normal[1]*.3+normal[2]*.866);
      faces.add(face);
    }
    faces.sort((a,b)->Double.compare(a.depth,b.depth));brush.setStyle(Paint.Style.FILL);
    for(Face face:faces){
      int r=(int)(40+140*face.light),g=(int)(70+145*face.light),b=(int)(95+145*face.light);
      brush.setColor(0xff000000|(r<<16)|(g<<8)|b);
      path.reset();path.moveTo(face.a[0],face.a[1]);path.lineTo(face.b[0],face.b[1]);path.lineTo(face.c[0],face.c[1]);path.close();
      canvas.drawPath(path,brush);
    }
    brush.setColor(0xffffffff);brush.setTextSize(24);canvas.drawText("Implicit F(x,y,z)=level",15,30,brush);
  }
  @Override public boolean onTouchEvent(MotionEvent e){int action=e.getAction()&255;
    if(action==MotionEvent.ACTION_DOWN){previousX=e.getX();previousY=e.getY();return true;}
    if(action==MotionEvent.ACTION_MOVE){float x=e.getX(),y=e.getY();rotate((x-previousX)*.6);tilt((previousY-y)*.4);
      previousX=x;previousY=y;return true;}
    if(action==MotionEvent.ACTION_UP){performClick();return true;}return true;}
  @Override public boolean performClick(){super.performClick();return true;}
}
