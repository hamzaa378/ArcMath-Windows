import com.novacalc.app.MainActivity;
import com.novacalc.app.math.*;
import com.novacalc.app.ui.*;
import android.graphics.*;
import java.lang.reflect.*;
import java.nio.file.*;
import java.util.*;
/** Android stub and source-contract checks; not an actual device visual test. */
public final class V42120AdvancedUiTest {
  private static int checks;
  private static void ok(boolean value,String label){checks++;if(!value)throw new AssertionError(label);}
  private static Object call(Object subject,String method,Class<?>[] params,Object...args)throws Exception{
    Method m=subject.getClass().getDeclaredMethod(method,params);m.setAccessible(true);return m.invoke(subject,args);
  }
  private static void set(Object subject,String name,Object value)throws Exception{
    Field f=subject.getClass().getDeclaredField(name);f.setAccessible(true);f.set(subject,value);
  }
  static final class PaintingCanvas extends Canvas{int paths,lines;
    @Override public void drawPath(android.graphics.Path path,Paint pen){paths++;}
    @Override public void drawLine(float a,float b,float c,float d,Paint pen){lines++;}
  }
  public static void main(String[] args)throws Exception{
    AdvancedSurface3D model=AdvancedSurface3D.sample("sin(x)*cos(y)",-3,3,-3,3,21,Expression.Angle.RAD,Collections.emptyMap());
    AdvancedSurfaceCanvas view=new AdvancedSurfaceCanvas(new android.content.Context(),model);
    view.setSizeForTest(650,460);
    Method draw=AdvancedSurfaceCanvas.class.getDeclaredMethod("onDraw",Canvas.class);draw.setAccessible(true);
    ok(view.adaptiveQuality()==0&&!view.adaptiveEnabled(),"initial mesh mode is uniform");
    PaintingCanvas uniform=new PaintingCanvas();draw.invoke(view,uniform);ok(uniform.paths>50,"uniform rendering visible");
    String fast=view.cycleAdaptiveQuality();ok(view.adaptiveQuality()==1&&fast.contains("Fast preview"),"fast quality selected");
    PaintingCanvas fastFrame=new PaintingCanvas();draw.invoke(view,fastFrame);ok(fastFrame.paths>50,"fast triangles rendered");
    view.rotate(12);PaintingCanvas rotated=new PaintingCanvas();draw.invoke(view,rotated);
    ok(rotated.paths==fastFrame.paths,"camera reuse avoids mesh rebuild");
    String balance=view.cycleAdaptiveQuality();ok(view.adaptiveQuality()==2&&balance.contains("Balanced detail"),"balanced quality selected");
    String fine=view.cycleAdaptiveQuality();ok(view.adaptiveQuality()==3&&fine.contains("Detailed mesh"),"fine quality selected");
    String off=view.cycleAdaptiveQuality();ok(view.adaptiveQuality()==0&&!view.adaptiveEnabled()&&off.contains("Uniform"),"uniform mode restored");
    view.toggleAdaptive();ok(view.adaptiveEnabled()&&view.adaptiveQuality()==3,"inherited adaptive toggle remains available");
    view.toggleAdaptive();ok(!view.adaptiveEnabled(),"inherited toggle still returns to uniform mode");
    MainActivity app=new MainActivity();call(app,"onCreate",new Class[]{android.os.Bundle.class},(Object)null);
    call(app,"onKey",new Class[]{String.class},"PROFILE:ENHANCED");
    EnhancedGraphWorkspace graph=new EnhancedGraphWorkspace(Expression.Angle.RAD,Collections.emptyMap());
    graph.add("x^2");set(app,"enhancedGraph",graph);
    String previous=graph.saveState();
    for(String method:new String[]{"advancedCasExtended","advancedGeometryConstraintSolver","advancedLinkedInteractive","advancedLinkedMenu"}){
      call(app,method,new Class[]{});ok(previous.equals(graph.saveState()),"opening Advanced lab does not change graph: "+method);
    }
    String source=Files.readString(java.nio.file.Path.of("app/src/main/java/com/novacalc/app/MainActivity.java"));
    String[] required={"AdvancedCasExpansion.integrateTwoLinears","MID M A B; EQUAL A B C D; ONCIRCLE",
      "canvas.cycleAdaptiveQuality()","regpredict(","rsquared(","Live regression → predicted value / R²",
      "Live regression formula builder","calculatorProfile!=CalculatorProfile.ENHANCED"};
    for(String phrase:required)ok(source.contains(phrase),"Advanced UI dispatch contains: "+phrase);
    for(String profile:new String[]{"ES","CW","DJ-120D","MJ-12D"}){
      call(app,"onKey",new Class[]{String.class},"PROFILE:"+profile);
      call(app,"advancedCasExtended",new Class[]{});
      call(app,"advancedGeometryConstraintSolver",new Class[]{});
      call(app,"advancedLinkedInteractive",new Class[]{});
      call(app,"advancedLinkedMenu",new Class[]{});
      ok(previous.equals(graph.saveState()),"physical-mode isolation: "+profile);
    }
    System.out.println("PASS: "+checks+" v4.21.20 Advanced UI, adjustable 3D canvas and physical-profile isolation assertions");
  }
}
