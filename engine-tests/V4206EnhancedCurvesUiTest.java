import com.novacalc.app.MainActivity;
import com.novacalc.app.ui.CalculatorSkin;
import com.novacalc.app.math.EnhancedGraphWorkspace;
import java.lang.reflect.*;

/** Android-stub end-to-end Enhanced curve workflows and ES/CW isolation. */
public final class V4206EnhancedCurvesUiTest {
    static int checks=0;
    static void ok(boolean yes,String reason){checks++;if(!yes)throw new AssertionError(reason);}
    static Object get(Object object,String field)throws Exception{
        Field f=object.getClass().getDeclaredField(field);f.setAccessible(true);return f.get(object);
    }
    static Object call(Object object,String name,Class<?>[] types,Object... values)throws Exception{
        Method m=object.getClass().getDeclaredMethod(name,types);m.setAccessible(true);
        try{return m.invoke(object,values);}catch(InvocationTargetException e){throw new AssertionError(name,e.getCause());}
    }
    static void press(MainActivity a,String key)throws Exception{call(a,"onKey",new Class<?>[]{String.class},key);}
    static void enter(MainActivity a,String... inputs)throws Exception{
        Object form=get(a,"activeForm");ok(form!=null,"form active");
        Field f=form.getClass().getDeclaredField("values");f.setAccessible(true);
        String[] current=(String[])f.get(form);ok(current.length==inputs.length,"expected form field count");
        System.arraycopy(inputs,0,current,0,inputs.length);
        call(a,"endForm",new Class<?>[0]);
    }
    public static void main(String[] args)throws Exception{
        MainActivity a=new MainActivity();
        call(a,"onCreate",new Class<?>[]{android.os.Bundle.class},(Object)null);
        CalculatorSkin skin=(CalculatorSkin)get(a,"skin");
        press(a,"PROFILE:ES");press(a,"ENHANCED_TOOLS");
        ok(!skin.isMenuOpen(),"ES cannot access graph extras");
        press(a,"PROFILE:CW");press(a,"ENHANCED_TOOLS");
        ok(!skin.isMenuOpen(),"CW cannot access graph extras");
        press(a,"PROFILE:ENHANCED");press(a,"APP:0");
        press(a,"ENHANCED_TOOLS");press(a,"MENU_PICK:8");
        ok(skin.isEnhancedGraphOpen(),"Enhanced opened");
        EnhancedGraphWorkspace graph=(EnhancedGraphWorkspace)get(a,"enhancedGraph");
        press(a,"GRAPH_OPTIONS");
        String[] menu=(String[])get(skin,"menuItems");
        ok(menu.length>=19,"graph options include the added trace action");
        ok(menu[14].equals("Add parametric curve"),"parametric option");
        ok(menu[15].equals("Add polar curve"),"polar option");
        ok(menu[16].equals("Manage parametric/polar curves"),"manage extra option");
        press(a,"MENU_PICK:14");ok(skin.isEntryOpen(),"parametric form opens");
        enter(a,"2*cos(t)","2*sin(t)","0","6.283185307179586");
        ok(graph.plotCount()==2,"new parametric curve saved");
        ok(skin.isEnhancedGraphOpen(),"parametric scene displayed");
        press(a,"GRAPH_OPTIONS");press(a,"MENU_PICK:15");
        ok(skin.isEntryOpen(),"polar form opens");
        enter(a,"3","0","6.283185307179586");
        ok(graph.plotCount()==3,"new polar curve saved");
        ok(graph.scene().curves.size()==3,"new curves render together");
        press(a,"GRAPH_OPTIONS");press(a,"MENU_PICK:16");
        ok(skin.isMenuOpen(),"manage extra curves opens");
        press(a,"MENU_PICK:0");
        ok(graph.plotCount()==2,"remove parametric curve through UI");
        ok(graph.extraPlotLabels().size()==1,"polar retained");
        press(a,"GRAPH_BACK");ok(!skin.isEnhancedGraphOpen(),"graph closes");
        press(a,"PROFILE:ES");
        ok(get(a,"enhancedGraph")==null,"enhanced-only curve state cleared when leaving profile");
        System.out.println("PASS: "+checks+" v4.20.6 Enhanced curved plot Android UI assertions");
    }
}
