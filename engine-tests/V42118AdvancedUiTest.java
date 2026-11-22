import com.novacalc.app.MainActivity;
import com.novacalc.app.math.*;
import com.novacalc.app.ui.*;
import android.graphics.Canvas;
import android.graphics.Paint;
import java.lang.reflect.*;
import java.nio.file.*;
import java.util.*;

/** Source-level Android stub checks, not a native APK or touchscreen acceptance. */
public class V42118AdvancedUiTest {
  static int checks;
  static void ok(boolean success,String message){checks++;if(!success)throw new AssertionError(message);}
  static Object call(Object receiver,String method,Class<?>[] types,Object... args)throws Exception{
    Method ref=receiver.getClass().getDeclaredMethod(method,types);ref.setAccessible(true);return ref.invoke(receiver,args);
  }
  static Object field(Object receiver,String name)throws Exception{
    Field f=receiver.getClass().getDeclaredField(name);f.setAccessible(true);return f.get(receiver);
  }
  static void set(Object receiver,String name,Object value)throws Exception{
    Field f=receiver.getClass().getDeclaredField(name);f.setAccessible(true);f.set(receiver,value);
  }
  static class CountingCanvas extends Canvas {int lines,circles;
    @Override public void drawLine(float a,float b,float c,float d,Paint paint){lines++;}
    @Override public void drawCircle(float a,float b,float radius,Paint paint){circles++;}
  }
  public static void main(String[] args)throws Exception {
    AdvancedSurface3D plane=AdvancedSurface3D.sample("x+y",-2,2,-2,2,37,Expression.Angle.RAD,Collections.emptyMap());
    AdvancedSurfaceContours.Map map=AdvancedSurfaceContours.automatic(plane,5);
    AdvancedContourCanvas contour=new AdvancedContourCanvas(new android.content.Context(),map);
    contour.setSizeForTest(720,520);
    Method drawContour=AdvancedContourCanvas.class.getDeclaredMethod("onDraw",Canvas.class);drawContour.setAccessible(true);
    CountingCanvas seen=new CountingCanvas();drawContour.invoke(contour,seen);
    ok(seen.lines>100,"contour segments drawn through real Canvas method");
    double[] x=new double[25],y=new double[25];for(int i=0;i<x.length;i++){
      x[i]=i;y[i]=2+3*i+.1*Math.cos(i*2);
    }
    AdvancedRegressionDiagnostics.Result diagnosis=AdvancedRegressionDiagnostics.analyze(x,y,1);
    AdvancedResidualCanvas residual=new AdvancedResidualCanvas(new android.content.Context(),diagnosis);
    residual.setSizeForTest(650,480);
    Method drawResidual=AdvancedResidualCanvas.class.getDeclaredMethod("onDraw",Canvas.class);drawResidual.setAccessible(true);
    CountingCanvas r=new CountingCanvas();drawResidual.invoke(residual,r);
    ok(r.circles==x.length,"residual scatter points drawn through real Canvas method");
    MainActivity app=new MainActivity();call(app,"onCreate",new Class[]{android.os.Bundle.class},(Object)null);
    call(app,"onKey",new Class[]{String.class},"PROFILE:ENHANCED");
    EnhancedGraphWorkspace graph=new EnhancedGraphWorkspace(Expression.Angle.RAD,Collections.emptyMap());
    graph.add("x^2");set(app,"enhancedGraph",graph);String saved=graph.saveState();
    call(app,"advancedRegressionMenu",new Class[]{});
    call(app,"advancedInferenceMenu",new Class[]{});
    call(app,"advancedContourViewer",new Class[]{AdvancedSurface3D.class},plane);
    call(app,"advancedContourChart",new Class[]{AdvancedSurfaceContours.Map.class},map);
    call(app,"advancedRegressionDiagnosticChart",new Class[]{AdvancedRegressionDiagnostics.Result.class},diagnosis);
    ok(saved.equals(graph.saveState()),"opening Advanced labs does not overwrite graph");
    String source=Files.readString(Path.of("app/src/main/java/com/novacalc/app/MainActivity.java"));
    for(String phrase:new String[]{"Polynomial diagnostic lab", "Spearman rank correlation",
      "One-proportion z test + Wilson interval", "Bootstrap median interval",
      "3D contour map / level curves", "3D surface integral / area / volume",
      "AdvancedSurfaceContours", "AdvancedSurfaceMeasure"})
      ok(source.contains(phrase),"Advanced UI action present: "+phrase);
    // Directly call the guarded methods under all four hardware profiles.
    for(String profile:new String[]{"ES","CW","DJ-120D","MJ-12D"}){
      call(app,"onKey",new Class[]{String.class},"PROFILE:"+profile);
      call(app,"advancedContourChart",new Class[]{AdvancedSurfaceContours.Map.class},map);
      call(app,"advancedRegressionDiagnosticChart",new Class[]{AdvancedRegressionDiagnostics.Result.class},diagnosis);
      ok(saved.equals(graph.saveState()),"physical profile leaves Advanced graph untouched: "+profile);
    }
    System.out.println("PASS: "+checks+" v4.21.18 new contour/residual Canvas, Advanced UI routes, and physical-mode isolation checks");
  }
}
