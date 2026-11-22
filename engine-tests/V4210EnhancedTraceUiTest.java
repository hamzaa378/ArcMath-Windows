import com.novacalc.app.MainActivity;
import com.novacalc.app.math.EnhancedGraphWorkspace;
import com.novacalc.app.ui.CalculatorSkin;
import java.lang.reflect.*;
import java.util.*;

/** Production key route under Android test stubs, preserving physical-mode isolation. */
public final class V4210EnhancedTraceUiTest {
    private static int checks;
    static void ok(boolean yes,String reason){checks++;if(!yes)throw new AssertionError(reason);}
    static Object get(Object target,String field)throws Exception{
        Field f=target.getClass().getDeclaredField(field);f.setAccessible(true);return f.get(target);
    }
    static Object call(Object target,String name,Class<?>[] types,Object... args)throws Exception{
        Method method=target.getClass().getDeclaredMethod(name,types);method.setAccessible(true);
        try{return method.invoke(target,args);}
        catch(InvocationTargetException e){throw new AssertionError(name,e.getCause());}
    }
    static void press(MainActivity activity,String key)throws Exception{
        call(activity,"onKey",new Class<?>[]{String.class},key);
    }
    static void enter(MainActivity activity,String... inputs)throws Exception{
        Object form=get(activity,"activeForm");ok(form!=null,"entry form exists");
        Field values=form.getClass().getDeclaredField("values");values.setAccessible(true);
        String[] stored=(String[])values.get(form);
        ok(stored.length==inputs.length,"correct field count");
        System.arraycopy(inputs,0,stored,0,inputs.length);
        call(activity,"endForm",new Class<?>[0]);
    }
    public static void main(String[] args)throws Exception{
        MainActivity a=new MainActivity();
        call(a,"onCreate",new Class<?>[]{android.os.Bundle.class},(Object)null);
        CalculatorSkin skin=(CalculatorSkin)get(a,"skin");
        for(String profile:new String[]{"ES","CW"}){
            press(a,"PROFILE:"+profile);press(a,"ENHANCED_TOOLS");
            ok(!skin.isMenuOpen(),profile+" has no Enhanced tools");
        }
        press(a,"PROFILE:ENHANCED");press(a,"APP:0");
        press(a,"ENHANCED_TOOLS");press(a,"MENU_PICK:8");
        ok(skin.isEnhancedGraphOpen(),"graph workspace opened");
        EnhancedGraphWorkspace graph=(EnhancedGraphWorkspace)get(a,"enhancedGraph");
        press(a,"GRAPH_OPTIONS");
        String[] options=(String[])get(skin,"menuItems");
        ok(options.length>=19,"one new graph option appended, existing choices stable");
        ok(options[17].equals("Trace parametric/polar curve"),"dedicated parameter trace option");
        press(a,"MENU_PICK:14");
        enter(a,"2*cos(t)","2*sin(t)","0","6.283185307179586");
        press(a,"GRAPH_OPTIONS");press(a,"MENU_PICK:17");
        ok(skin.isMenuOpen(),"curve selection menu opened");
        press(a,"MENU_PICK:0");
        ok(graph.selectedExtraTrace()!=null,"curve trace selected");
        double original=graph.selectedExtraTrace().parameter;
        press(a,"BACK"); // close informational overlay
        press(a,"RIGHT");
        ok(graph.selectedExtraTrace().parameter>original,"hardware RIGHT advances parameter");
        press(a,"LEFT");
        ok(Math.abs(graph.selectedExtraTrace().parameter-original)<1e-9,"LEFT returns parameter");
        press(a,"GRAPH_TRACE");
        ok(skin.isInfoOpen(),"Trace gives readable coordinates");
        press(a,"BACK");press(a,"GRAPH_TRACE_AT:1.1");
        ok(graph.selectedExtraTrace()==null,"touch x tracing switches to regular trace");
        press(a,"GRAPH_BACK");
        ok(!skin.isEnhancedGraphOpen(),"graph exits");
        press(a,"PROFILE:CW");
        ok(get(a,"enhancedGraph")==null,"leaving Enhanced resets graph session");
        System.out.println("PASS: "+checks+" v4.21 Enhanced curve trace UI assertions");
    }
}
