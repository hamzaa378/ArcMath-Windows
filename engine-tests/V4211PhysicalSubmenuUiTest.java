import com.novacalc.app.MainActivity;
import com.novacalc.app.ui.CalculatorSkin;
import com.novacalc.app.math.PhysicalMenus;
import java.lang.reflect.*;

/** Android-stub production key dispatcher tests: CW RIGHT enters real child pages. */
public final class V4211PhysicalSubmenuUiTest {
  static int checks;
  static void ok(boolean b,String label){checks++;if(!b)throw new AssertionError(label);}
  static Object get(Object o,String name)throws Exception{
    Field field=o.getClass().getDeclaredField(name);field.setAccessible(true);return field.get(o);
  }
  static Object invoke(Object o,String name,Class<?>[] types,Object...args)throws Exception{
    Method m=o.getClass().getDeclaredMethod(name,types);m.setAccessible(true);
    try{return m.invoke(o,args);}catch(InvocationTargetException e){throw new AssertionError(name,e.getCause());}
  }
  static class Session {
    final MainActivity app=new MainActivity();final CalculatorSkin skin;
    Session(String profile)throws Exception{
      invoke(app,"onCreate",new Class[]{android.os.Bundle.class},(Object)null);
      skin=(CalculatorSkin)get(app,"skin");key("PROFILE:"+profile);
    }
    void key(String key)throws Exception{invoke(app,"onKey",new Class[]{String.class},key);}
    void choose(int index)throws Exception{key("MENU_PICK:"+index);}
    void select(int index)throws Exception{skin.setMenuSelection(index);}
    String title()throws Exception{return (String)get(skin,"menuTitle");}
    void title(String title)throws Exception{ok(skin.isMenuOpen()&&title.equals(title()),"Expected menu "+title+", got "+title());}
  }
  public static void main(String[] args)throws Exception{
    ok(PhysicalMenus.cwCanOpenWithRight("STATISTICS • TOOLS",1),"Frequency submenu arrow");
    ok(PhysicalMenus.cwCanOpenWithRight("STATISTICS • TOOLS",2),"Sort submenu arrow");
    ok(PhysicalMenus.cwCanOpenWithRight("CW • SPREADSHEET • 2 / 170 cells",7),"dynamic spreadsheet Auto Calc submenu");
    ok(PhysicalMenus.cwCanOpenWithRight("CW • SPREADSHEET • 42 / 170 cells",8),"dynamic spreadsheet Show Cell submenu");
    ok(!PhysicalMenus.cwCanOpenWithRight("CW • SPREADSHEET • 42 / 170 cells",3),"memory is leaf");
    ok(PhysicalMenus.cwCanOpenWithRight("DISTRIBUTION",0),"Binomial PD List/Variable submenu");
    ok(PhysicalMenus.cwCanOpenWithRight("DISTRIBUTION",6),"Poisson CD List/Variable submenu");
    ok(!PhysicalMenus.cwCanOpenWithRight("DISTRIBUTION",2),"Normal PD direct entry not marked child");
    Session cw=new Session("CW");
    cw.key("APP:3");cw.key("TOOLS");
    ok(cw.title().startsWith("SPREADSHEET •"),"Spreadsheet tools menu opened");
    cw.select(7);cw.key("RIGHT");cw.title("Auto Calc");
    cw.key("BACK");ok(cw.title().startsWith("SPREADSHEET •"),"Spreadsheet BACK returns to TOOLS");
    cw.select(8);cw.key("RIGHT");cw.title("Show Cell");
    cw.key("HOME");cw.key("APP:2");cw.title("DISTRIBUTION");
    cw.select(0);cw.key("RIGHT");cw.title("Binomial PD");
    cw.key("BACK");cw.title("DISTRIBUTION");
    cw.key("HOME");cw.key("APP:1");cw.title("STATISTICS • Select type");
    cw.choose(0);
    cw.key("TOOLS");cw.title("STATISTICS • TOOLS");
    cw.select(1);cw.key("RIGHT");cw.title("STATISTICS • Frequency");
    cw.key("BACK");cw.title("STATISTICS • TOOLS");
    cw.select(2);cw.key("RIGHT");cw.title("STATISTICS • Sort");
    cw.key("HOME");cw.key("APP:4");cw.key("TOOLS");cw.title("TABLE • TOOLS");
    cw.select(1);cw.key("RIGHT");cw.title("Define f(x)/g(x)");
    // Inequality degree and Math Box mode entries also have real child lists.
    cw.key("HOME");cw.key("APP:6");cw.title("INEQUALITY • DEGREE");
    cw.select(1);cw.key("RIGHT");cw.title("INEQUALITY • TYPE");
    cw.key("BACK");cw.title("INEQUALITY • DEGREE");
    cw.key("HOME");cw.key("APP:12");cw.title("MATH BOX");
    cw.select(0);cw.key("RIGHT");cw.title("Dice Roll");
    cw.key("BACK");cw.title("MATH BOX");
    cw.select(1);cw.key("RIGHT");cw.title("Coin Toss");
    cw.key("HOME");cw.key("APP:0");cw.key("SETTINGS");cw.title("SETTINGS");
    cw.select(0);cw.key("RIGHT");cw.title("Calc Settings");
    cw.key("BACK");cw.title("SETTINGS");
    Session es=new Session("ES");es.key("MODE");es.key("7");
    ok(!es.skin.isMenuOpen()||!es.title().startsWith("CW •"),"ES has independent menu routing");
    Session dj=new Session("DJ-120D");
    ok(!dj.skin.isMenuOpen(),"DJ does not expose CW scientific submenus");
    Session mj=new Session("MJ-12D");
    ok(!mj.skin.isMenuOpen(),"MJ does not expose CW scientific submenus");
    System.out.println("PASS: "+checks+" v4.21.1 physical submenu key-dispatch assertions");
  }
}
