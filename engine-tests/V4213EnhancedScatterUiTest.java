import com.novacalc.app.MainActivity;
import com.novacalc.app.math.*;
import com.novacalc.app.ui.CalculatorSkin;
import java.lang.reflect.*;
public final class V4213EnhancedScatterUiTest{
  static int checks;
  static void ok(boolean value,String what){checks++;if(!value)throw new AssertionError(what);}
  static Object get(Object o,String field)throws Exception{Field f=o.getClass().getDeclaredField(field);f.setAccessible(true);return f.get(o);}
  static Object call(Object o,String name,Class<?>[] types,Object...params)throws Exception{
      Method m=o.getClass().getDeclaredMethod(name,types);m.setAccessible(true);
      try{return m.invoke(o,params);}catch(InvocationTargetException ex){throw new AssertionError(name,ex.getCause());}
  }
  static void key(MainActivity a,String s)throws Exception{call(a,"onKey",new Class[]{String.class},s);}
  static EnhancedGraphWorkspace graph(MainActivity a)throws Exception{return (EnhancedGraphWorkspace)get(a,"enhancedGraph");}
  public static void main(String[]args)throws Exception{
      MainActivity app=new MainActivity();call(app,"onCreate",new Class[]{android.os.Bundle.class},(Object)null);
      CalculatorSkin skin=(CalculatorSkin)get(app,"skin");
      key(app,"PROFILE:ENHANCED");key(app,"APP:0");key(app,"ENHANCED_TOOLS");key(app,"MENU_PICK:8");
      ok(skin.isEnhancedGraphOpen(),"Enhanced graph launched");
      key(app,"GRAPH_OPTIONS");String[] options=(String[])get(skin,"menuItems");
      ok(options.length>=27,"original 27 Enhanced options preserved");
      ok(options[18].startsWith("Graph value table"),"original graph-to-table option unchanged");
      ok(options[20].startsWith("Save graph"),"save option index unchanged");
      ok(options[23].startsWith("Add scatter"),"scatter entry visible");
      key(app,"MENU_PICK:23");ok(skin.isEntryOpen(),"scatter has accessible native-key data-entry form");
      for(int i=0;i<4;i++)key(app,"EXE");
      ok(graph(app).scatter()!=null&&graph(app).scatter().size()==2,"XY data entered via production EXE path");
      ok(skin.isEnhancedGraphOpen(),"scatter return to plot");
      key(app,"GRAPH_OPTIONS");key(app,"MENU_PICK:25");
      ok(skin.isInfoOpen(),"scatter statistics view opens");key(app,"BACK");
      key(app,"GRAPH_OPTIONS");key(app,"MENU_PICK:24");
      ok(!graph(app).scatter().regression,"toggle linear fit off");
      key(app,"GRAPH_OPTIONS");key(app,"MENU_PICK:20");key(app,"MENU_PICK:0");
      ok(!app.getPreferences(0).getString("enhancedGraphSlot_0","").isEmpty(),"scatter saved with graph slot");
      key(app,"BACK");key(app,"GRAPH_OPTIONS");key(app,"MENU_PICK:26");
      ok(graph(app).scatter()==null,"scatter cleared");
      key(app,"GRAPH_OPTIONS");key(app,"MENU_PICK:21");key(app,"MENU_PICK:0");
      ok(graph(app).scatter()!=null&&!graph(app).scatter().regression,"saved scatter loaded");
      key(app,"PROFILE:CW");ok(graph(app)==null,"CW profile excludes Enhanced graph");
      key(app,"APP:4");ok(!skin.isEnhancedGraphOpen(),"physical CW table stays distinct");
      for(String p:new String[]{"ES","DJ-120D","MJ-12D"}){
        key(app,"PROFILE:"+p);key(app,"GRAPH_OPTIONS");
        ok(!skin.isEnhancedGraphOpen(),p+" cannot enter scatter graph");
      }
      System.out.println("PASS: "+checks+" production Enhanced scatter UI and mode isolation assertions");
  }
}
