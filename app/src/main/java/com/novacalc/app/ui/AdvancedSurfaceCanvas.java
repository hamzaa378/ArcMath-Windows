package com.novacalc.app.ui;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Path;
import java.util.ArrayList;
import android.view.MotionEvent;
import android.view.View;
import com.novacalc.app.math.AdvancedSurface3D;
import com.novacalc.app.math.AdvancedAdaptiveSurface;

/** Original Advanced 3D wireframe viewport. Drag to rotate/tilt; dedicated zoom
 * buttons are provided for touch accessibility and low-end Android devices. */
public final class AdvancedSurfaceCanvas extends View {
    private final AdvancedSurface3D surface;
    private final Paint pen=new Paint(3);
    private double yaw=Math.toRadians(35),pitch=Math.toRadians(35),zoom=1;
    private float touchX,touchY;
    private boolean altitudeColors;
    private int surfaceStyle=1; // 0 wireframe, 1 shaded+wire, 2 shaded only
    private final Path trianglePath=new Path();
    private AdvancedAdaptiveSurface adaptiveMesh;
    private int adaptiveQuality; // 0 uniform, 1 fast, 2 balanced, 3 detailed
    public int adaptiveQuality(){return adaptiveQuality;}
    /** Cycle through bounded detail levels; previous mesh remains on failure. */
    public String cycleAdaptiveQuality(){
        int next=(adaptiveQuality+1)%4;
        AdvancedAdaptiveSurface candidate=next==0?null:AdvancedAdaptiveSurface.build(surface,
            next==1?.060:next==2?.030:.012,next==1?0:next==2?1:3);
        adaptiveMesh=candidate;adaptiveQuality=next;invalidate();
        return next==0?"Uniform 3D grid":new String[]{"","Fast preview","Balanced detail","Detailed mesh"}[next]+": "+candidate.report();
    }
    public boolean adaptiveEnabled(){return adaptiveMesh!=null;}
    public String toggleAdaptive(){
        if(adaptiveMesh!=null){adaptiveMesh=null;adaptiveQuality=0;invalidate();return "Uniform grid rendering";}
        // Generate on demand only, and reuse mesh during rotation/zoom.
        AdvancedAdaptiveSurface next=AdvancedAdaptiveSurface.build(surface,.015);
        adaptiveMesh=next;adaptiveQuality=3;invalidate();return next.report();
    }

    private static final class Face {float[] a,b,c;double depth,light,height;}
    public int surfaceStyle(){return surfaceStyle;}
    public void cycleSurfaceStyle(){surfaceStyle=(surfaceStyle+1)%3;invalidate();}
    private int selectedRow=-1,selectedCol=-1;
    private float downX,downY;
    private boolean dragging;
    public interface OnProbe { void selected(AdvancedSurface3D.Probe probe); }
    private OnProbe onProbe;
    public void onProbe(OnProbe listener){onProbe=listener;}
    public int selectedRow(){return selectedRow;}
    public int selectedColumn(){return selectedCol;}
    public void restoreView(double yawDegrees,double pitchDegrees,double factor,boolean colors,int row,int col){
        if(!Double.isFinite(yawDegrees)||Math.abs(yawDegrees)>36000||!Double.isFinite(pitchDegrees)||pitchDegrees<8||pitchDegrees>82||
            !Double.isFinite(factor)||factor<.3||factor>4)throw new IllegalArgumentException("Invalid saved 3D camera");
        if((row==-1)!=(col==-1)||row>=surface.size||col>=surface.size||row< -1||col< -1)
            throw new IllegalArgumentException("Invalid saved 3D selection");
        yaw=Math.toRadians(yawDegrees);pitch=Math.toRadians(pitchDegrees);zoom=factor;altitudeColors=colors;
        selectedRow=row;selectedCol=col;invalidate();
    }
    public AdvancedSurface3D.Probe selectGrid(int row,int col){
        if(row<0||col<0||row>=surface.size||col>=surface.size)
            throw new IllegalArgumentException("Invalid 3D sample index");
        AdvancedSurface3D.Probe probe=surface.probe(surface.x(col),surface.y(row));
        selectedRow=row;selectedCol=col;invalidate();if(onProbe!=null)onProbe.selected(probe);return probe;
    }
    public AdvancedSurface3D.Probe selectNearest(float screenX,float screenY){
        double nearest=Double.POSITIVE_INFINITY;int bestRow=-1,bestCol=-1;
        for(int r=0;r<surface.size;r++)for(int c=0;c<surface.size;c++){
            double z=surface.z(r,c);if(!Double.isFinite(z))continue;
            float[] pt=project(surface.x(c),surface.y(r),z);
            double distance=Math.hypot(pt[0]-screenX,pt[1]-screenY);
            if(distance<nearest){nearest=distance;bestRow=r;bestCol=c;}
        }
        // Avoid selecting a distant invisible point when tapping the canvas background.
        if(bestRow<0||nearest>Math.max(22,Math.min(getWidth(),getHeight())*.10))
            throw new IllegalArgumentException("Tap nearer a visible surface sample");
        return selectGrid(bestRow,bestCol);
    }

    public AdvancedSurfaceCanvas(Context context,AdvancedSurface3D model){
        super(context);if(model==null)throw new IllegalArgumentException("Surface model required");
        surface=model;
        setContentDescription("Advanced 3D graph: drag horizontally to rotate and vertically to tilt");
    }
    public void rotate(double deltaDegrees){if(!Double.isFinite(deltaDegrees)||Math.abs(deltaDegrees)>360)
        throw new IllegalArgumentException("Invalid rotation");yaw+=Math.toRadians(deltaDegrees);invalidate();}
    public void tilt(double deltaDegrees){if(!Double.isFinite(deltaDegrees)||Math.abs(deltaDegrees)>85)
        throw new IllegalArgumentException("Invalid tilt");
        pitch=Math.max(Math.toRadians(8),Math.min(Math.toRadians(82),pitch+Math.toRadians(deltaDegrees)));invalidate();}
    public void magnify(double factor){if(!Double.isFinite(factor)||factor<=0||zoom*factor<.3||zoom*factor>4)
        throw new IllegalArgumentException("3D zoom range is 0.3 to 4x");zoom*=factor;invalidate();}
    public double yawDegrees(){return Math.toDegrees(yaw);}
    public double pitchDegrees(){return Math.toDegrees(pitch);}
    public double zoom(){return zoom;}
    public boolean altitudeColors(){return altitudeColors;}
    public void toggleAltitudeColors(){altitudeColors=!altitudeColors;invalidate();}
    public void resetCamera(){yaw=Math.toRadians(35);pitch=Math.toRadians(35);zoom=1;invalidate();}
    private int altitudeColor(double value){
        double h=Math.max(0,Math.min(1,value));
        int red=(int)Math.round(62+170*h);
        int green=(int)Math.round(115+95*(1-Math.abs(h-.5)*2));
        int blue=(int)Math.round(220-140*h);
        return 0xff000000|(red<<16)|(green<<8)|blue;
    }
    private float[] project(double x,double y,double z){
        double nx=2*(x-(surface.minX+surface.maxX)*.5)/(surface.maxX-surface.minX);
        double ny=2*(y-(surface.minY+surface.maxY)*.5)/(surface.maxY-surface.minY);
        double nz=2*(z-(surface.minZ+surface.maxZ)*.5)/(surface.maxZ-surface.minZ);
        double h=nx*Math.cos(yaw)-ny*Math.sin(yaw);
        double distance=nx*Math.sin(yaw)+ny*Math.cos(yaw);
        double vertical=distance*Math.sin(pitch)-nz*Math.cos(pitch);
        float pixels=(float)(Math.min(getWidth(),getHeight())*.29*zoom);
        return new float[]{getWidth()/2f+(float)h*pixels,getHeight()/2f+(float)vertical*pixels};
    }
    private double depth(double x,double y,double z){
        double nx=2*(x-(surface.minX+surface.maxX)*.5)/(surface.maxX-surface.minX);
        double ny=2*(y-(surface.minY+surface.maxY)*.5)/(surface.maxY-surface.minY);
        double nz=2*(z-(surface.minZ+surface.maxZ)*.5)/(surface.maxZ-surface.minZ);
        return (nx*Math.sin(yaw)+ny*Math.cos(yaw))*Math.cos(pitch)+nz*Math.sin(pitch);
    }
    private void face(ArrayList<Face> faces,int r1,int c1,int r2,int c2,int r3,int c3){
        double ax=surface.x(c1),ay=surface.y(r1),az=surface.z(r1,c1);
        double bx=surface.x(c2),by=surface.y(r2),bz=surface.z(r2,c2);
        double cx=surface.x(c3),cy=surface.y(r3),cz=surface.z(r3,c3);
        if(!Double.isFinite(az)||!Double.isFinite(bz)||!Double.isFinite(cz))return;
        float[] a=project(ax,ay,az),b=project(bx,by,bz),c=project(cx,cy,cz);
        double ux=bx-ax,uy=by-ay,uz=bz-az,vx=cx-ax,vy=cy-ay,vz=cz-az;
        double nx=uy*vz-uz*vy,ny=uz*vx-ux*vz,nz=ux*vy-uy*vx;
        double length=Math.hypot(Math.hypot(nx,ny),nz);
        if(length<1e-14)return;
        Face f=new Face();f.a=a;f.b=b;f.c=c;
        f.depth=(depth(ax,ay,az)+depth(bx,by,bz)+depth(cx,cy,cz))/3;
        f.light=.23+.77*Math.abs((nx*.45+ny*.32+nz*.83)/length);
        f.height=(surface.normalizedHeight(r1,c1)+surface.normalizedHeight(r2,c2)+
                  surface.normalizedHeight(r3,c3))/3;
        faces.add(f);
    }
    private void drawAdaptive(Canvas canvas){
        ArrayList<Face> faces=new ArrayList<>();
        for(AdvancedAdaptiveSurface.Triangle tri:adaptiveMesh.triangles()){
            double ux=tri.bx-tri.ax,uy=tri.by-tri.ay,uz=tri.bz-tri.az;
            double vx=tri.cx-tri.ax,vy=tri.cy-tri.ay,vz=tri.cz-tri.az;
            double nx=uy*vz-uz*vy,ny=uz*vx-ux*vz,nz=ux*vy-uy*vx;
            double magnitude=Math.hypot(Math.hypot(nx,ny),nz);if(magnitude<1e-14)continue;
            Face face=new Face();face.a=project(tri.ax,tri.ay,tri.az);
            face.b=project(tri.bx,tri.by,tri.bz);face.c=project(tri.cx,tri.cy,tri.cz);
            face.depth=(depth(tri.ax,tri.ay,tri.az)+depth(tri.bx,tri.by,tri.bz)+
                depth(tri.cx,tri.cy,tri.cz))/3;
            face.light=.23+.77*Math.abs((nx*.45+ny*.32+nz*.83)/magnitude);
            face.height=Math.max(0,Math.min(1,(
                (tri.az+tri.bz+tri.cz)/3-surface.minZ)/(surface.maxZ-surface.minZ)));
            faces.add(face);
        }
        faces.sort((a,b)->Double.compare(a.depth,b.depth));
        for(Face face:faces){
            trianglePath.reset();trianglePath.moveTo(face.a[0],face.a[1]);
            trianglePath.lineTo(face.b[0],face.b[1]);trianglePath.lineTo(face.c[0],face.c[1]);trianglePath.close();
            if(surfaceStyle!=0){
                int base=altitudeColor(face.height);
                int red=(int)(((base>>16)&255)*face.light),green=(int)(((base>>8)&255)*face.light);
                int blue=(int)((base&255)*face.light);
                pen.setColor(0xff000000|(red<<16)|(green<<8)|blue);
                pen.setStyle(Paint.Style.FILL);canvas.drawPath(trianglePath,pen);
            }
            if(surfaceStyle!=2){pen.setColor(0xff9cc9dd);pen.setStrokeWidth(.7f);
                pen.setStyle(Paint.Style.STROKE);canvas.drawPath(trianglePath,pen);}
        }
        pen.setStyle(Paint.Style.STROKE);
    }
    private void drawShaded(Canvas c){
        ArrayList<Face> faces=new ArrayList<>();
        for(int row=0;row<surface.size-1;row++)for(int col=0;col<surface.size-1;col++){
            if(!surface.connected(row,col,row,col+1)||!surface.connected(row+1,col,row+1,col+1)||
               !surface.connected(row,col,row+1,col)||!surface.connected(row,col+1,row+1,col+1))continue;
            face(faces,row,col,row,col+1,row+1,col+1);
            face(faces,row,col,row+1,col+1,row+1,col);
        }
        faces.sort((a,b)->Double.compare(a.depth,b.depth));
        pen.setStyle(Paint.Style.FILL);
        for(Face f:faces){
            int base=altitudeColor(f.height);int red=(int)(((base>>16)&255)*f.light);
            int green=(int)(((base>>8)&255)*f.light);int blue=(int)((base&255)*f.light);
            pen.setColor(0xff000000|(red<<16)|(green<<8)|blue);
            trianglePath.reset();trianglePath.moveTo(f.a[0],f.a[1]);trianglePath.lineTo(f.b[0],f.b[1]);
            trianglePath.lineTo(f.c[0],f.c[1]);trianglePath.close();c.drawPath(trianglePath,pen);
        }
        pen.setStyle(Paint.Style.STROKE);
    }
    @Override protected void onDraw(Canvas c){super.onDraw(c);
        if(getWidth()<=0||getHeight()<=0)return;
        c.drawColor(0xff101b2b);
        if(adaptiveMesh!=null)drawAdaptive(c);
        else if(surfaceStyle!=0)drawShaded(c);
        pen.setStrokeWidth(1.5f);
        if(surfaceStyle!=2&&adaptiveMesh==null){
        // Draw both lattice directions, skipping undefined points so polar
        // singularities and sqrt/log domain boundaries remain visible as gaps.
        for(int row=0;row<surface.size;row++){
            for(int col=1;col<surface.size;col++){
                double a=surface.z(row,col-1),b=surface.z(row,col);
                if(!surface.connected(row,col-1,row,col))continue;
                float[] start=project(surface.x(col-1),surface.y(row),a);
                float[] end=project(surface.x(col),surface.y(row),b);
                pen.setColor(altitudeColors?altitudeColor(.5*(surface.normalizedHeight(row,col-1)+
                    surface.normalizedHeight(row,col))):0xff72cfee);
                c.drawLine(start[0],start[1],end[0],end[1],pen);
            }
        }
        for(int col=0;col<surface.size;col++){
            for(int row=1;row<surface.size;row++){
                double a=surface.z(row-1,col),b=surface.z(row,col);
                if(!surface.connected(row-1,col,row,col))continue;
                float[] start=project(surface.x(col),surface.y(row-1),a);
                float[] end=project(surface.x(col),surface.y(row),b);
                pen.setColor(altitudeColors?altitudeColor(.5*(surface.normalizedHeight(row-1,col)+
                    surface.normalizedHeight(row,col))):0xffe0bc83);
                c.drawLine(start[0],start[1],end[0],end[1],pen);
            }
        }
        }
        if(selectedRow>=0){
            double chosen=surface.z(selectedRow,selectedCol);
            if(Double.isFinite(chosen)){
                float[] xy=project(surface.x(selectedCol),surface.y(selectedRow),chosen);
                pen.setColor(0xffffff44);pen.setStrokeWidth(3f);
                c.drawCircle(xy[0],xy[1],7f,pen);
                c.drawLine(xy[0]-12,xy[1],xy[0]+12,xy[1],pen);
                c.drawLine(xy[0],xy[1]-12,xy[0],xy[1]+12,pen);
            }
        }
        pen.setStyle(Paint.Style.FILL);
        pen.setColor(0xfff3f5fb);pen.setTextSize(27);
        c.drawText("x",getWidth()-35,getHeight()-20,pen);
        c.drawText("y",24,getHeight()-20,pen);
        c.drawText("z",24,32,pen);
    }
    @Override public boolean onTouchEvent(MotionEvent event){
        int action=event.getAction()&255;
        if(action==MotionEvent.ACTION_DOWN){touchX=event.getX();touchY=event.getY();downX=touchX;downY=touchY;dragging=false;return true;}
        if(action==MotionEvent.ACTION_MOVE){
            float x=event.getX(),y=event.getY();
            if(Math.hypot(x-downX,y-downY)>10)dragging=true;
            if(dragging){rotate(Math.max(-90,Math.min(90,(x-touchX)*.6)));
            tilt(Math.max(-40,Math.min(40,(touchY-y)*.35)));}
            touchX=x;touchY=y;return true;
        }
        if(action==MotionEvent.ACTION_UP){
            if(!dragging){try{selectNearest(event.getX(),event.getY());}
                catch(IllegalArgumentException ignored){/* no surface sample under tap */}}
            performClick();return true;
        }
        return true;
    }
    @Override public boolean performClick(){super.performClick();return true;}
}
