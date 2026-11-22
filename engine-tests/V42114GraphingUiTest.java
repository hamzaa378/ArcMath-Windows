import com.novacalc.app.MainActivity;
import com.novacalc.app.math.*;
import com.novacalc.app.ui.CalculatorSkin;
import java.lang.reflect.*;
import java.util.*;

/** Runs the real production MainActivity menus against Android API stubs. */
public final class V42114GraphingUiTest {
    private static int assertions;
    static void check(boolean ok,String message){assertions++;if(!ok)throw new AssertionError(message);}
    static Object field(Object instance,String name)throws Exception{Field f=instance.getClass().getDeclaredField(name);f.setAccessible(true);return f.get(instance);}
    static void assign(Object instance,String name,Object value)throws Exception{Field f=instance.getClass().getDeclaredField(name);f.setAccessible(true);f.set(instance,value);}
    static Object call(Object instance,String name,Class<?>[] parameters,Object...values)throws Exception{
        Method method=instance.getClass().getDeclaredMethod(name,parameters);method.setAccessible(true);
        try{return method.invoke(instance,values);}catch(InvocationTargetException e){if(e.getCause() instanceof Exception)throw (Exception)e.getCause();throw e;}
    }
    static void key(MainActivity activity,String event)throws Exception{call(activity,"onKey",new Class[]{String.class},event);}
    public static void main(String[]args)throws Exception{
        MainActivity app=new MainActivity();call(app,"onCreate",new Class[]{android.os.Bundle.class},(Object)null);
        CalculatorSkin skin=(CalculatorSkin)field(app,"skin");
        key(app,"PROFILE:ENHANCED");check(skin.isAdvancedStudioHomeOpen(),"Advanced starts with its own home");
        EnhancedGraphWorkspace graph=new EnhancedGraphWorkspace(Expression.Angle.RAD,Collections.emptyMap());
        graph.add("x^2-4");graph.add("sin(x)");graph.addParametric("t","t^2",-1,1);
        assign(app,"enhancedGraph",graph);String saved=graph.saveState();
        call(app,"advancedGraphingCalculatorLab",new Class[]{});
        call(app,"advancedGraphExplorerSurvey",new Class[]{});
        call(app,"advancedGraphMultiTable",new Class[]{});
        call(app,"advancedCurvedTable",new Class[]{});
        call(app,"advancedNumericalMenu",new Class[]{});
        call(app,"advancedSystemSolve",new Class[]{});
        call(app,"advancedOdeSolve",new Class[]{});
        call(app,"advancedSurfaceSetup",new Class[]{});
        AdvancedSurface3D sample=AdvancedSurface3D.sample("x*y",-2,2,-2,2,17,Expression.Angle.RAD,Collections.emptyMap());
        call(app,"advancedSurfaceViewer",new Class[]{AdvancedSurface3D.class},sample);
        check(graph.saveState().equals(saved),"opening all Graph Explorer dialogs does not mutate graph");
        call(app,"advancedWorkspaceAction",new Class[]{int.class},12);
        check(graph.saveState().equals(saved),"dashboard Graph Explorer tile does not mutate graph");
        for(String profile:new String[]{"ES","CW","DJ-120D","MJ-12D"}){
            key(app,"PROFILE:"+profile);
            check(!skin.isAdvancedStudioHomeOpen(),"physical mode has no Advanced home "+profile);
            call(app,"advancedGraphingCalculatorLab",new Class[]{});
            call(app,"advancedGraphExplorerSurvey",new Class[]{});
            call(app,"advancedGraphMultiTable",new Class[]{});
            call(app,"advancedSystemSolve",new Class[]{});
            call(app,"advancedOdeSolve",new Class[]{});
            call(app,"advancedSurfaceSetup",new Class[]{});
            call(app,"advancedSurfaceViewer",new Class[]{AdvancedSurface3D.class},sample);
            call(app,"advancedWorkspaceAction",new Class[]{int.class},12);
            check(graph.saveState().equals(saved),"physical profile did not change advanced graph "+profile);
        }
        System.out.println("PASS: "+assertions+" v4.21.14 Android Advanced graph navigation and physical-profile guards");
    }
}
