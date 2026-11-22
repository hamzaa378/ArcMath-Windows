import com.novacalc.app.MainActivity;
import com.novacalc.app.math.*;
import java.lang.reflect.*;
import java.nio.file.*;
import java.util.*;

/** Source-level Android UI and Advanced-only routing checks, not phone testing. */
public final class V42121AdvancedUiTest {
  static int checks;
  static void ok(boolean v,String text){checks++;if(!v)throw new AssertionError(text);}
  static Object call(Object o,String name,Class<?>[] types,Object...args)throws Exception{
    Method m=o.getClass().getDeclaredMethod(name,types);m.setAccessible(true);
    try{return m.invoke(o,args);}catch(InvocationTargetException ex){throw new AssertionError(name,ex.getCause());}
  }
  static void set(Object o,String field,Object value)throws Exception{
    Field f=o.getClass().getDeclaredField(field);f.setAccessible(true);f.set(o,value);
  }
  static Object get(Object o,String field)throws Exception{
    Field f=o.getClass().getDeclaredField(field);f.setAccessible(true);return f.get(o);
  }
  public static void main(String[] args)throws Exception{
    MainActivity activity=new MainActivity();call(activity,"onCreate",new Class[]{android.os.Bundle.class},(Object)null);
    call(activity,"onKey",new Class[]{String.class},"PROFILE:ENHANCED");
    EnhancedGraphWorkspace original=new EnhancedGraphWorkspace(Expression.Angle.RAD,Collections.emptyMap());
    original.add("x^2");set(activity,"enhancedGraph",original);
    call(activity,"advancedHistoryCheckpoint",new Class[]{});
    AdvancedWorkspaceHistory timeline=(AdvancedWorkspaceHistory)get(activity,"advancedCheckpointHistory");
    ok(timeline.count()==1,"Advanced checkpoint saved from active session");
    original.add("x+1");call(activity,"advancedHistoryCheckpoint",new Class[]{});
    ok(timeline.count()==2,"second checkpoint saved");
    call(activity,"advancedHistoryRestore",new Class[]{boolean.class},false);
    EnhancedGraphWorkspace undone=(EnhancedGraphWorkspace)get(activity,"enhancedGraph");
    ok(undone.plotCount()==1&&undone.formulas().get(0).equals("x^2"),"undo restores original graph");
    call(activity,"advancedHistoryRestore",new Class[]{boolean.class},true);
    EnhancedGraphWorkspace redone=(EnhancedGraphWorkspace)get(activity,"enhancedGraph");
    ok(redone.plotCount()==2&&redone.formulas().contains("x+1"),"redo restores second graph");
    String source=Files.readString(Path.of("app/src/main/java/com/novacalc/app/MainActivity.java"));
    for(String marker:new String[]{"AdvancedMultipleRegression.fitCsv", "advancedNativeFunctionManager",
        "advancedParameterSlider", "AdvancedParameterSweep.frame", "advancedHistoryCheckpoint",
        "advancedHistoryRestore", "MAX_CURVES", "advancedWorkspaceImport(target)",
        "calculatorProfile!=CalculatorProfile.ENHANCED"})ok(source.contains(marker),"Advanced source route "+marker);
    call(activity,"advancedMultipleRegressionForm",new Class[]{});
    call(activity,"advancedNativeFunctionManager",new Class[]{});
    call(activity,"advancedParameterSlider",new Class[]{});
    EnhancedGraphWorkspace current=(EnhancedGraphWorkspace)get(activity,"enhancedGraph");
    String unchanged=current.saveState();
    for(String profile:new String[]{"ES","CW","DJ-120D","MJ-12D"}){
      call(activity,"onKey",new Class[]{String.class},"PROFILE:"+profile);
      call(activity,"advancedMultipleRegressionForm",new Class[]{});
      call(activity,"advancedNativeFunctionManager",new Class[]{});
      call(activity,"advancedParameterSlider",new Class[]{});
      call(activity,"advancedHistoryCheckpoint",new Class[]{});
      ok(unchanged.equals(current.saveState()),"physical mode unchanged after Advanced action "+profile);
    }
    System.out.println("PASS: "+checks+" v4.21.21 Advanced history, workspace, function-editor, slider routes and physical-profile isolation assertions");
  }
}
