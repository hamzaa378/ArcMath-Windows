import com.novacalc.app.MainActivity;
import com.novacalc.app.math.*;
import com.novacalc.app.ui.CalculatorSkin;
import java.lang.reflect.*;
/** Production mode switch, menu, LCD form and clipboard entry paths. */
public final class V4214EnhancedAdvancedGraphUiTest {
  static int checks;
  static final class RenderProbe extends android.graphics.Canvas {
    int fills,circles,lines;
    @Override public void drawRoundRect(android.graphics.RectF rect,float rx,float ry,android.graphics.Paint pen){
      if(rect.width()>0&&rect.height()>0)fills++;
    }
    @Override public void drawCircle(float x,float y,float radius,android.graphics.Paint pen){circles++;}
    @Override public void drawLine(float x,float y,float xx,float yy,android.graphics.Paint pen){lines++;}
  }
  static void ok(boolean yes,String what){checks++;if(!yes)throw new AssertionError(what);}
  static Object get(Object o,String name)throws Exception{
    Field f=o.getClass().getDeclaredField(name);f.setAccessible(true);return f.get(o);
  }
  static Object call(Object o,String name,Class<?>[] types,Object...args)throws Exception{
    Method m=o.getClass().getDeclaredMethod(name,types);m.setAccessible(true);
    try{return m.invoke(o,args);}catch(InvocationTargetException ex){throw new AssertionError(name,ex.getCause());}
  }
  static void key(MainActivity app,String s)throws Exception{call(app,"onKey",new Class[]{String.class},s);}
  static EnhancedGraphWorkspace graph(MainActivity app)throws Exception{return (EnhancedGraphWorkspace)get(app,"enhancedGraph");}
  public static void main(String[]args)throws Exception{
    MainActivity app=new MainActivity();call(app,"onCreate",new Class[]{android.os.Bundle.class},(Object)null);
    CalculatorSkin skin=(CalculatorSkin)get(app,"skin");
    key(app,"PROFILE:ENHANCED");key(app,"APP:0");key(app,"ENHANCED_TOOLS");key(app,"MENU_PICK:8");
    ok(skin.isEnhancedGraphOpen(),"graph workspace launched");
    key(app,"GRAPH_OPTIONS");String[] menu=(String[])get(skin,"menuItems");
    ok(menu.length>=43,"Original 43 options retained before new advanced actions");
    ok(menu[27].contains("shaded inequality")&&menu[29].contains("two-branch"),"shading and piecewise controls visible");
    ok(menu[32].contains("dataset"),"dataset manager visible");
    key(app,"MENU_PICK:27");ok(skin.isMenuOpen(),"shade comparator menu opens");
    key(app,"MENU_PICK:0");ok(skin.isEntryOpen(),"shade formula native form opens");
    key(app,"EXE");ok(graph(app).inequalityLabels().size()==1,"shade entered via real form");
    key(app,"GRAPH_OPTIONS");key(app,"MENU_PICK:29");ok(skin.isEntryOpen(),"piecewise native form opens");
    key(app,"EXE");key(app,"EXE");key(app,"EXE");
    ok(graph(app).piecewiseLabels().size()==1,"two-branch piecewise entered");
    key(app,"GRAPH_OPTIONS");key(app,"MENU_PICK:30");
    for(int i=0;i<5;i++)key(app,"EXE");
    ok(graph(app).piecewiseLabels().size()==2,"three-branch piecewise entered");
    RenderProbe probe=new RenderProbe();
    call(skin,"drawEnhancedWorkspace",new Class[]{android.graphics.Canvas.class,float.class,float.class},probe,420f,780f);
    ok(probe.fills>150,"real graph renderer emits shaded region strips");
    ok(probe.circles>=6,"real graph renderer draws piecewise endpoint markers");
    ok(probe.lines>50,"real graph renderer draws curve/axis boundaries");
    key(app,"GRAPH_OPTIONS");key(app,"MENU_PICK:32");
    ok(skin.isMenuOpen(),"dataset manager opens");
    key(app,"MENU_PICK:4");ok(skin.isEntryOpen(),"CSV replacement form opens");
    key(app,"EXE");ok(graph(app).scatter()!=null&&graph(app).scatter().size()==3,"CSV input via native form");
    key(app,"GRAPH_OPTIONS");key(app,"MENU_PICK:32");key(app,"MENU_PICK:6");
    ok(skin.isInfoOpen(),"CSV copied confirmation shown");key(app,"BACK");
    key(app,"GRAPH_OPTIONS");key(app,"MENU_PICK:32");key(app,"MENU_PICK:7");
    ok(graph(app).scatter()!=null&&graph(app).scatter().size()==3,"CSV pasted from real clipboard service");
    key(app,"GRAPH_OPTIONS");key(app,"MENU_PICK:20");key(app,"MENU_PICK:0");
    ok(!app.getPreferences(0).getString("enhancedGraphSlot_0","").isEmpty(),"advanced graph saved");
    key(app,"BACK");key(app,"GRAPH_OPTIONS");key(app,"MENU_PICK:28");key(app,"MENU_PICK:0");
    ok(graph(app).inequalityLabels().isEmpty(),"shade removed via menu");
    key(app,"GRAPH_OPTIONS");key(app,"MENU_PICK:21");key(app,"MENU_PICK:0");
    ok(graph(app).inequalityLabels().size()==1&&graph(app).piecewiseLabels().size()==2,"NCG3 loaded through UI");
    key(app,"PROFILE:CW");ok(graph(app)==null,"CW cannot retain Enhanced graph");
    for(String mode:new String[]{"ES","DJ-120D","MJ-12D"}){
      key(app,"PROFILE:"+mode);key(app,"GRAPH_OPTIONS");
      ok(!skin.isEnhancedGraphOpen(),"physical "+mode+" has no Enhanced graph");
    }
    System.out.println("PASS: "+checks+" v4.21.4 Enhanced production UI, CSV clipboard and mode isolation assertions");
  }
}
