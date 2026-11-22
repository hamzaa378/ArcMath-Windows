import com.novacalc.app.MainActivity;
import com.novacalc.app.math.*;
import com.novacalc.app.ui.*;
import java.lang.reflect.*;
import java.util.*;

/** Real Activity graph dispatch, numeric Lab menu and physical-mode isolation via stubs. */
public final class V42110AdvancedLabUiTest {
    private static int n;
    private static void ok(boolean p,String msg){n++;if(!p)throw new AssertionError(msg);}
    private static Object field(Object o,String name)throws Exception{
        Field f=o.getClass().getDeclaredField(name);f.setAccessible(true);return f.get(o);
    }
    private static Object call(Object o,String method,Class<?>[]args,Object...values)throws Exception{
        Method m=o.getClass().getDeclaredMethod(method,args);m.setAccessible(true);
        try{return m.invoke(o,values);}catch(InvocationTargetException e){
            throw new AssertionError("Failed "+method,e.getCause());
        }
    }
    private static void key(MainActivity app,String key)throws Exception{
        call(app,"onKey",new Class<?>[]{String.class},key);
    }
    private static String[] items(CalculatorSkin skin)throws Exception{
        return (String[])field(skin,"menuItems");
    }
    public static void main(String[] args)throws Exception{
        MainActivity app=new MainActivity();
        call(app,"onCreate",new Class<?>[]{android.os.Bundle.class},(Object)null);
        CalculatorSkin skin=(CalculatorSkin)field(app,"skin");
        key(app,"PROFILE:ENHANCED");
        ok(skin.isAdvancedStudioHomeOpen(),"Advanced independent Studio home");
        key(app,"ADV_GRAPH");
        EnhancedGraphWorkspace graph=(EnhancedGraphWorkspace)field(app,"enhancedGraph");
        ok(graph!=null,"Advanced graph open");
        String snapshot=graph.saveState();
        key(app,"GRAPH_ANALYZE");
        ok(items(skin).length==14,"inherited Analyze menu remains 14 positions");
        ok(items(skin)[13].contains("Analysis Lab"),"Analysis Lab discoverable");
        key(app,"MENU_PICK:13");
        ok(items(skin).length==2,"Graph table and Analysis Lab choices");
        key(app,"MENU_PICK:1");
        ok(items(skin).length==graph.formulas().size(),"choose actual plotted function");
        key(app,"MENU_PICK:0");
        ok(snapshot.equals(graph.saveState()),"opening Lab does not alter graph");
        key(app,"GRAPH_VIEW");
        ok(items(skin).length==7,"inherited seven View positions");
        key(app,"MENU_PICK:6");
        ok(items(skin).length==2,"view shortcuts menu");
        key(app,"MENU_PICK:0");
        ok(items(skin).length==6,"six bounded presets");
        key(app,"MENU_PICK:2");
        ok(graph.minX()==-1&&graph.maxX()==1,"small view preset -1..1");
        key(app,"GRAPH_FILES");
        ok(items(skin).length==6,"inventory in Files menu");
        key(app,"MENU_PICK:5");
        ok(!skin.isMenuOpen(),"plot inventory is an information page");
        key(app,"PROFILE:CW");
        ok(field(app,"calculatorProfile")==CalculatorProfile.CW,"CW active");
        ok(field(app,"enhancedGraph")==null,"physical graph session unavailable");
        call(app,"advancedAnalysisLab",new Class<?>[0]);
        call(app,"advancedViewPresets",new Class<?>[0]);
        call(app,"advancedPlotInventory",new Class<?>[0]);
        ok(field(app,"enhancedGraph")==null,"Advanced analysis never leaks to CW");
        key(app,"PROFILE:ES");
        ok(field(app,"enhancedGraph")==null,"ES has no Advanced analysis");
        for(String profile:new String[]{"DJ-120D","MJ-12D"}){
            key(app,"PROFILE:"+profile);
            ok(field(app,"enhancedGraph")==null,profile+" has no graph lab");
        }
        System.out.println("PASS: "+n+" v4.21.10 production Advanced Analysis Lab / menus / isolation assertions");
    }
}
