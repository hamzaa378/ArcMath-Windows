import com.novacalc.app.MainActivity;
import com.novacalc.app.ui.CalculatorSkin;
import com.novacalc.app.math.EnhancedGraphWorkspace;
import java.lang.reflect.*;

/** End-to-end Enhanced-only table selection without CW TABLE mutations. */
public final class V4211EnhancedGraphTableUiTest {
  static int checks;
  static void ok(boolean v,String m){checks++;if(!v)throw new AssertionError(m);}
  static Object get(Object o,String field)throws Exception{Field f=o.getClass().getDeclaredField(field);f.setAccessible(true);return f.get(o);}
  static Object invoke(Object o,String name,Class<?>[] types,Object...args)throws Exception{
    Method m=o.getClass().getDeclaredMethod(name,types);m.setAccessible(true);
    try{return m.invoke(o,args);}catch(InvocationTargetException ex){throw new AssertionError(name,ex.getCause());}
  }
  static void key(MainActivity a,String key)throws Exception{invoke(a,"onKey",new Class[]{String.class},key);}
  public static void main(String[] args)throws Exception{
    MainActivity a=new MainActivity();invoke(a,"onCreate",new Class[]{android.os.Bundle.class},(Object)null);
    CalculatorSkin skin=(CalculatorSkin)get(a,"skin");
    key(a,"PROFILE:ENHANCED");key(a,"APP:0");key(a,"ENHANCED_TOOLS");key(a,"MENU_PICK:8");
    ok(skin.isEnhancedGraphOpen(),"graph screen open");
    EnhancedGraphWorkspace graph=(EnhancedGraphWorkspace)get(a,"enhancedGraph");
    key(a,"GRAPH_OPTIONS");
    String[] names=(String[])get(skin,"menuItems");
    ok(names.length>=19,"new graph table option appended");
    ok(names[18].contains("Graph value table"),"table entry discoverable");
    key(a,"MENU_PICK:18");
    Object form=get(a,"activeForm");ok(form!=null,"graph table form available");
    Field values=form.getClass().getDeclaredField("values");values.setAccessible(true);
    String[] data=(String[])values.get(form);
    data[0]="-1";data[1]="1";data[2]="3";
    invoke(a,"endForm",new Class[]{});
    ok(skin.isMenuOpen(),"value table appears as selectable rows");
    ok(((String[])get(skin,"menuItems")).length==3,"exact three numerical rows");
    key(a,"MENU_PICK:2");
    ok(skin.isInfoOpen(),"selected graph row shows full numerical detail");
    ok(Math.abs(graph.traceX()-1)<1e-9,"selecting table x positions graph trace");
    key(a,"BACK");
    key(a,"PROFILE:CW");ok(get(a,"enhancedGraph")==null,"physical CW never inherits graph workspace");
    key(a,"APP:4");ok(!skin.isEnhancedGraphOpen(),"physical CW TABLE separate from Enhanced");
    System.out.println("PASS: "+checks+" v4.21.1 Enhanced value-table UI assertions");
  }
}
