import com.novacalc.app.math.*;
import com.novacalc.app.ui.AdvancedSurfaceCanvas;
import java.util.*;
public final class V42115SurfaceIntegrityTest {
    private static int checks;
    static void yes(boolean b,String label){checks++;if(!b)throw new AssertionError(label);}
    static void bad(Runnable r,String label){boolean failed=false;try{r.run();}catch(RuntimeException e){failed=true;}yes(failed,label);}
    public static void main(String[] args){
        AdvancedSurface3D plane=AdvancedSurface3D.sample("x+y",-2,2,-2,2,21,Expression.Angle.RAD,Collections.emptyMap());
        yes(plane.connectedEdges==2*21*20,"continuous plane has every edge");
        yes(plane.connected(10,10,10,11)&&plane.connected(10,10,11,10),"neighbor edges present");
        bad(()->plane.connected(10,10,11,11),"diagonal does not count as sampled edge");
        yes(plane.normalizedHeight(0,0)<plane.normalizedHeight(20,20),"altitude normalization");
        AdvancedSurface3D pole=AdvancedSurface3D.sample("1/x",-1,1,-1,1,20,Expression.Angle.RAD,Collections.emptyMap());
        yes(pole.validCount==400,"unsampled center pole would otherwise join finite endpoints");
        for(int row=0;row<pole.size;row++)yes(!pole.connected(row,9,row,10),"bridge across x=0 pole forbidden");
        yes(pole.connectedEdges<2*20*19,"pole creates omitted edges");
        AdvancedSurface3D domain=AdvancedSurface3D.sample("sqrt(x)",-1,1,-1,1,21,Expression.Angle.RAD,Collections.emptyMap());
        yes(Double.isNaN(domain.normalizedHeight(10,0)),"domain gaps remain undefined");
        yes(!domain.connected(10,0,10,1),"missing values never connect");
        AdvancedSurface3D.Section xcut=plane.sectionAtY(1,31);
        yes(xcut.size()==31,"continuous x section 31 points");
        yes(xcut.csv().startsWith("x,z\n"),"section axis CSV header");
        yes(xcut.xyCsv().startsWith("x,y\n"),"linked notebook XY header");
        yes(Math.abs(xcut.at(15,1)-1)<1e-10,"section cross cut at x=0 y=1");
        AdvancedSurface3D.Section ycut=plane.sectionAtX(-1,21);
        yes(ycut.size()==21,"Y section 21 points");
        yes(Math.abs(ycut.at(10,1)+1)<1e-10,"Y section exact evaluation");
        AdvancedLinkedWorkbook workbook=new AdvancedLinkedWorkbook(null);
        yes(workbook.importXYcsv(xcut.xyCsv())==31,"3D section imports to Advanced linked worksheet");
        yes(Math.abs(workbook.evaluate("A17"))<1e-10&&Math.abs(workbook.evaluate("B17")-1)<1e-10,
            "worksheet holds sampled section coordinates");
        yes(workbook.canUndo(),"section import has transactional undo");
        workbook.undo();yes(workbook.raw("A17").isEmpty(),"section undo preserves prior worksheet state");
        bad(()->plane.sectionAtY(3,21),"slice coordinate outside window rejected");
        bad(()->plane.sectionAtX(0,100),"slice count bounded");
        AdvancedSurfaceCanvas canvas=new AdvancedSurfaceCanvas(new android.content.Context(),plane);
        yes(!canvas.altitudeColors(),"wireframe default");
        canvas.toggleAltitudeColors();yes(canvas.altitudeColors(),"height style enabled");
        canvas.setSizeForTest(640,480);
        try{java.lang.reflect.Method draw=AdvancedSurfaceCanvas.class.getDeclaredMethod("onDraw",android.graphics.Canvas.class);
            draw.setAccessible(true);draw.invoke(canvas,new android.graphics.Canvas());yes(true,"colored Android-stub Canvas draw");
        }catch(Exception e){throw new AssertionError("Canvas rendering test",e);}
        canvas.rotate(40);canvas.tilt(20);canvas.magnify(1.25);canvas.resetCamera();
        yes(Math.abs(canvas.yawDegrees()-35)<1e-9&&Math.abs(canvas.zoom()-1)<1e-9,"reset camera");
        System.out.println("PASS: "+checks+" v4.21.15 discontinuity-aware 3D edges, height rendering and camera assertions");
    }
}
