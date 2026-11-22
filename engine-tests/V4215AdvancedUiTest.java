import com.novacalc.app.MainActivity;
import com.novacalc.app.math.*;
import com.novacalc.app.ui.CalculatorSkin;
import java.lang.reflect.*;

/** Actual MainActivity key dispatch and graph renderer under the Android test stubs. */
public final class V4215AdvancedUiTest {
    static int checks;
    static void ok(boolean yes,String what){checks++;if(!yes)throw new AssertionError(what);}
    static Object get(Object obj,String field)throws Exception{
        Field f=obj.getClass().getDeclaredField(field);f.setAccessible(true);return f.get(obj);
    }
    static Object call(Object obj,String name,Class<?>[]types,Object...args)throws Exception{
        Method m=obj.getClass().getDeclaredMethod(name,types);m.setAccessible(true);
        try{return m.invoke(obj,args);}catch(InvocationTargetException ex){throw new AssertionError(name,ex.getCause());}
    }
    static void key(MainActivity app,String input)throws Exception{
        call(app,"onKey",new Class[]{String.class},input);
    }
    static EnhancedGraphWorkspace graph(MainActivity app)throws Exception{
        return (EnhancedGraphWorkspace)get(app,"enhancedGraph");
    }
    static void enterDefaults(MainActivity app,int count)throws Exception{
        for(int i=0;i<count;i++)key(app,"EXE");
    }
    static void choose(MainActivity app,int item)throws Exception{
        key(app,"GRAPH_OPTIONS");key(app,"MENU_PICK:"+item);
    }
    public static void main(String[]args)throws Exception{
        MainActivity app=new MainActivity();call(app,"onCreate",new Class[]{android.os.Bundle.class},(Object)null);
        CalculatorSkin screen=(CalculatorSkin)get(app,"skin");
        key(app,"PROFILE:ENHANCED");key(app,"APP:0");key(app,"ENHANCED_TOOLS");key(app,"MENU_PICK:8");
        ok(screen.isEnhancedGraphOpen(),"advanced graph opened");
        choose(app,37);ok(screen.isEntryOpen(),"implicit expression editor");
        enterDefaults(app,1);ok(graph(app).implicitLabels().size()==1,"implicit contour added via form");
        choose(app,39);enterDefaults(app,4);
        ok(graph(app).sequenceLabels().size()==1,"explicit series added");
        choose(app,40);enterDefaults(app,4);
        ok(graph(app).sequenceLabels().size()==2,"recursive series added");
        ok(graph(app).plotCount()==4,"four curves exactly, no cross-profile mutation");
        choose(app,41);ok(screen.isMenuOpen(),"sequence manager");
        key(app,"MENU_PICK:0");key(app,"MENU_PICK:0");
        ok(screen.isMenuOpen(),"sequence table shows actual observations");
        key(app,"MENU_PICK:0");ok(screen.isInfoOpen(),"sequence value detail");key(app,"BACK");
        choose(app,23);enterDefaults(app,4);
        ok(graph(app).scatter()!=null,"scatter data added");
        choose(app,42);key(app,"MENU_PICK:1");
        ok(graph(app).statisticsView()==EnhancedGraphWorkspace.StatisticsView.HISTOGRAM,
            "histogram selected from actual menu");
        ok(graph(app).scene().curves.size()==1,"histogram rendered in production scene");
        choose(app,20);key(app,"MENU_PICK:0");
        ok(!app.getPreferences(0).getString("enhancedGraphSlot_0","").isEmpty(),"NCG4 saved");
        key(app,"BACK");
        choose(app,21);key(app,"MENU_PICK:0");
        ok(graph(app).statisticsView()==EnhancedGraphWorkspace.StatisticsView.HISTOGRAM,
            "NCG4 histogram restored via UI");
        ok(graph(app).sequenceLabels().size()==2&&graph(app).implicitLabels().size()==1,
            "NCG4 advanced plots restored");
        key(app,"PROFILE:CW");ok(graph(app)==null,"physical scientific menu mode isolated");
        System.out.println("PASS: "+checks+" v4.21.5 production UI/graph/save and isolation assertions");
    }
}
