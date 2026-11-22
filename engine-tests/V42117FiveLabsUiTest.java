import com.novacalc.app.MainActivity;
import com.novacalc.app.math.*;
import com.novacalc.app.ui.*;
import android.graphics.Canvas;
import java.lang.reflect.*;
import java.util.*;
import java.nio.file.*;
public final class V42117FiveLabsUiTest {
  static int checks;
  static void check(boolean value,String message){checks++;if(!value)throw new AssertionError(message);}
  static Object field(Object instance,String name)throws Exception{
    Field f=instance.getClass().getDeclaredField(name);f.setAccessible(true);return f.get(instance);
  }
  static void set(Object instance,String name,Object value)throws Exception{
    Field f=instance.getClass().getDeclaredField(name);f.setAccessible(true);f.set(instance,value);
  }
  static Object call(Object instance,String name,Class<?>[] params,Object... args)throws Exception{
    Method method=instance.getClass().getDeclaredMethod(name,params);method.setAccessible(true);
    return method.invoke(instance,args);
  }
  static class CountingCanvas extends Canvas {int faces,lines;
    @Override public void drawPath(android.graphics.Path path,android.graphics.Paint paint){faces++;}
    @Override public void drawLine(float a,float b,float c,float d,android.graphics.Paint paint){lines++;}
  }
  public static void main(String[] args)throws Exception{
    MainActivity app=new MainActivity();call(app,"onCreate",new Class[]{android.os.Bundle.class},(Object)null);
    call(app,"onKey",new Class[]{String.class},"PROFILE:ENHANCED");
    CalculatorSkin skin=(CalculatorSkin)field(app,"skin");
    check(skin.isAdvancedStudioHomeOpen(),"Advanced own home");
    EnhancedGraphWorkspace graph=new EnhancedGraphWorkspace(Expression.Angle.RAD,Collections.emptyMap());
    graph.add("x^2+1");set(app,"enhancedGraph",graph);
    String before=graph.saveState();
    for(int option=16;option<=22;option++){
      call(app,"advancedWorkspaceAction",new Class[]{int.class},option);
      check(before.equals(graph.saveState()),"opening new lab leaves graph unchanged "+option);
    }
    for(String method:new String[]{"advancedCasExtended","advancedGeometryConstraintSolver","advancedInferenceMenu",
      "advancedDistributionMenu","advancedRegressionMenu","advancedImplicitSurfaceSetup"}){
      call(app,method,new Class[]{});check(before.equals(graph.saveState()),"lab open does not mutate graph "+method);
    }
    AdvancedSurface3D explicit=AdvancedSurface3D.sample("x*y",-3,3,-3,3,19,Expression.Angle.RAD,Collections.emptyMap());
    AdvancedSurfaceCanvas explicitView=new AdvancedSurfaceCanvas(new android.content.Context(),explicit);
    explicitView.setSizeForTest(650,480);
    Method draw=AdvancedSurfaceCanvas.class.getDeclaredMethod("onDraw",Canvas.class);draw.setAccessible(true);
    CountingCanvas display=new CountingCanvas();draw.invoke(explicitView,display);
    check(display.faces>100,"shaded triangles drawn");check(display.lines>100,"wireframe overlay drawn");
    explicitView.cycleSurfaceStyle();check(explicitView.surfaceStyle()==2,"shaded-only mode");
    CountingCanvas shaded=new CountingCanvas();draw.invoke(explicitView,shaded);
    check(shaded.faces>100,"shaded-only triangles");
    explicitView.cycleSurfaceStyle();check(explicitView.surfaceStyle()==0,"wireframe mode");
    CountingCanvas wire=new CountingCanvas();draw.invoke(explicitView,wire);
    check(wire.faces==0&&wire.lines>100,"wireframe-only draw");
    AdvancedImplicit3D mesh=AdvancedImplicit3D.sample("x^2+y^2+z^2",4,-3,3,-3,3,-3,3,13,Expression.Angle.RAD,Collections.emptyMap());
    AdvancedImplicitCanvas implicit=new AdvancedImplicitCanvas(new android.content.Context(),mesh);
    implicit.setSizeForTest(650,480);
    Method implDraw=AdvancedImplicitCanvas.class.getDeclaredMethod("onDraw",Canvas.class);implDraw.setAccessible(true);
    CountingCanvas iso=new CountingCanvas();implDraw.invoke(implicit,iso);check(iso.faces>100,"implicit triangles rendered");
    implicit.rotate(25);implicit.tilt(12);implicit.magnify(1.1);
    double zoom=implicit.zoom();implicit.restoreView(15,20,zoom);
    check(Math.abs(implicit.pitchDegrees()-20)<1e-12,"implicit saved camera restored");
    implicit.resetCamera();check(Math.abs(implicit.zoom()-1)<1e-12,"implicit reset camera");
    CountingCanvas moved=new CountingCanvas();implDraw.invoke(implicit,moved);check(moved.faces==iso.faces,"camera controls preserve mesh");
    AdvancedDistributionCanvas density=new AdvancedDistributionCanvas(new android.content.Context(),
        AdvancedInferenceLab.Family.NORMAL,0,1,-4,4);
    density.setSizeForTest(650,480);
    Method dDraw=AdvancedDistributionCanvas.class.getDeclaredMethod("onDraw",Canvas.class);dDraw.setAccessible(true);
    CountingCanvas graphCanvas=new CountingCanvas();dDraw.invoke(density,graphCanvas);
    check(graphCanvas.lines>200,"density and CDF curves drawn");
    String source=Files.readString(Path.of("app/src/main/java/com/novacalc/app/MainActivity.java"));
    for(String s:new String[]{"case 16:advancedImplicitSurfaceSetup()","case 17:advancedGeometryConstraintSolver()",
       "case 18:advancedCasExtended()","case 19:advancedInferenceMenu()", "case 20:advancedDistributionMenu()",
       "case 21:advancedRegressionMenu()", "case 22:advancedOpenSavedImplicit()",
       "calculatorProfile!=CalculatorProfile.ENHANCED"})
       check(source.contains(s),"source Advanced only: "+s);
    for(String profile:new String[]{"ES","CW","DJ-120D","MJ-12D"}){
      call(app,"onKey",new Class[]{String.class},"PROFILE:"+profile);
      check(!skin.isAdvancedStudioHomeOpen(),"physical home remains separate "+profile);
      for(int option=16;option<=22;option++)call(app,"advancedWorkspaceAction",new Class[]{int.class},option);
      check(before.equals(graph.saveState()),"no physical profile can use Advanced lab "+profile);
    }
    System.out.println("PASS: "+checks+" v4.21.17 native lab routes, shaded/implicit Canvas, probability plot and four-mode isolation UI assertions");
  }
}
