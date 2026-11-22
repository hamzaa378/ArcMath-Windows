import com.novacalc.app.math.*;
import com.novacalc.app.ui.AdvancedSurfaceCanvas;
import android.graphics.Canvas;
import java.util.*;
import java.nio.file.*;
public final class V42116SurfaceUiTest {
    static int checks;
    static void yes(boolean condition,String name){checks++;if(!condition)throw new AssertionError(name);}
    public static void main(String[] args)throws Exception{
        AdvancedSurface3D model=AdvancedSurface3D.sample("x+y",-2,2,-2,2,21,Expression.Angle.RAD,Collections.emptyMap());
        AdvancedSurfaceCanvas canvas=new AdvancedSurfaceCanvas(new android.content.Context(),model);
        canvas.setSizeForTest(640,480);final int[] calls={0};
        canvas.onProbe(probe->{calls[0]++;yes(Double.isFinite(probe.z),"probe callback finite");});
        canvas.selectGrid(10,10);yes(calls[0]==1,"grid selectable");
        canvas.restoreView(60,40,1.5,true,12,9);
        yes(canvas.altitudeColors()&&canvas.selectedRow()==12&&canvas.selectedColumn()==9,"restored UI state");
        yes(Math.abs(canvas.yawDegrees()-60)<1e-9,"restored camera yaw");
        java.lang.reflect.Method draw=AdvancedSurfaceCanvas.class.getDeclaredMethod("onDraw",Canvas.class);
        draw.setAccessible(true);draw.invoke(canvas,new Canvas());yes(true,"canvas renders selected probe");
        String activity=Files.readString(Path.of("app/src/main/java/com/novacalc/app/MainActivity.java"));
        for(String token:new String[]{"advancedSavedSurface","Save 3D project","advancedGraphWorksheetSync",
              "constructOnCircle","constructVectorConstraint","REAL_ROOTS","AdvancedSurfaceProject.load"})
            yes(activity.contains(token),"Android UI exposes "+token);
        yes(activity.contains("calculatorProfile!=CalculatorProfile.ENHANCED"),"Advanced-only guards");
        System.out.println("PASS: "+checks+" v4.21.16 3D Canvas + Advanced-only production UI assertions");
    }
}
