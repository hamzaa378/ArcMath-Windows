import com.novacalc.app.MainActivity;
import com.novacalc.app.ui.CalculatorSkin;
import com.novacalc.app.math.StatisticsTable;
import java.lang.reflect.*;
import java.util.*;

/** Real key-dispatch regression for bounded statistics vs circular menu navigation. */
public final class V47MenuWrapUiTest {
    private static int checks=0;
    private static void ok(boolean value,String message){checks++;if(!value)throw new AssertionError(message);}
    private static void eq(Object value,Object expected,String message){ok(Objects.equals(value,expected),message+" expected "+expected+" got "+value);}
    private static Object field(Object o,String name)throws Exception {
        Field f=o.getClass().getDeclaredField(name);f.setAccessible(true);return f.get(o);
    }
    private static Object call(Object object,String name,Class<?>[] types,Object...args)throws Exception {
        Method m=object.getClass().getDeclaredMethod(name,types);m.setAccessible(true);
        try{return m.invoke(object,args);}catch(InvocationTargetException ex){throw new AssertionError(name+" failed",ex.getCause());}
    }
    private static final class Session {
        final MainActivity app=new MainActivity();
        final CalculatorSkin skin;
        Session(String profile)throws Exception {
            call(app,"onCreate",new Class[]{android.os.Bundle.class},new Object[]{null});
            skin=(CalculatorSkin)field(app,"skin");key("PROFILE:"+profile);
        }
        void key(String key)throws Exception {call(app,"onKey",new Class[]{String.class},key);}
        void down(int count)throws Exception {for(int i=0;i<count;i++)key("DOWN");}
        String title()throws Exception{return (String)field(skin,"menuTitle");}
    }
    public static void main(String[] args)throws Exception {
        // CW Equation menu: the physical arrow cycles from last choice to first.
        Session cw=new Session("CW");cw.key("APP:5");
        eq(cw.title(),"EQUATION","CW equation list");
        ok(cw.skin.isMenuWrapping(),"Equation menu is circular");
        cw.key("UP");eq(cw.skin.selectedMenuItem(),2,"CW UP at first wraps to last");
        cw.key("DOWN");eq(cw.skin.selectedMenuItem(),0,"CW DOWN at last wraps to first");
        cw.down(2);eq(cw.skin.selectedMenuItem(),2,"CW last option reached");
        cw.key("DOWN");eq(cw.skin.selectedMenuItem(),0,"CW down wraps repeatedly");
        cw.key("EXE");eq(cw.title(),"SIMUL EQUATION","CW nested child opened");
        cw.key("DOWN");cw.key("DOWN");eq(cw.skin.selectedMenuItem(),2,"CW child at last");
        cw.key("DOWN");eq(cw.skin.selectedMenuItem(),0,"CW nested child wraps");
        cw.key("BACK");eq(cw.title(),"EQUATION","CW BACK restores parent list");
        eq(cw.skin.selectedMenuItem(),0,"CW BACK restores parent's selected item");
        ok(cw.skin.isMenuWrapping(),"CW BACK restores parent's circular behavior");
        cw.key("UP");eq(cw.skin.selectedMenuItem(),2,"CW parent still wraps after BACK");

        // CW HOME, across its three LCD pages and 13 icons.
        cw.key("HOME");ok(cw.skin.isHomeOpen(),"CW home opens");
        eq(cw.skin.selectedHome(),0,"HOME starts at Calculate");
        cw.key("UP");eq(cw.skin.selectedHome(),12,"HOME up from top reaches last icon");
        cw.key("DOWN");eq(cw.skin.selectedHome(),0,"HOME down from last icon returns first");
        cw.down(5);eq(cw.skin.selectedHome(),0,"HOME full vertical cycle returns first");
        cw.key("LEFT");eq(cw.skin.selectedHome(),12,"HOME left from first reaches last");
        cw.key("RIGHT");eq(cw.skin.selectedHome(),0,"HOME right from last reaches first");
        cw.key("RIGHT");cw.down(4);eq(cw.skin.selectedHome(),1,"HOME second column vertical cycle");
        cw.key("HOME");eq(cw.skin.selectedHome(),0,"HOME button resets HOME highlight");

        // CW variable list: selection only, not coefficient/statistical data.
        cw.key("APP:0");cw.key("VARIABLE");
        ok(cw.skin.isVariableListOpen(),"Variable picker opens");
        String[] names=(String[])field(cw.skin,"variableNames");
        ok(names.length>1,"Variable picker has multiple entries");
        String first=cw.skin.selectedVariable();
        cw.key("UP");eq(cw.skin.selectedVariable(),names[names.length-1],"Variable UP wraps");
        cw.key("DOWN");eq(cw.skin.selectedVariable(),first,"Variable DOWN wraps");
        cw.down(names.length);eq(cw.skin.selectedVariable(),first,"Variable full cycle stable");

        // ES non-statistics menus also wrap, without losing numeric direct-choice.
        Session es=new Session("ES");es.key("MODE");es.key("5");
        eq(es.title(),"EQN • TYPE","ES Equation menu opens");
        ok(es.skin.isMenuWrapping(),"ES equation list circular");
        es.key("UP");eq(es.skin.selectedMenuItem(),3,"ES UP at first -> last");
        es.key("DOWN");eq(es.skin.selectedMenuItem(),0,"ES DOWN at last -> first");
        es.key("4");ok(es.skin.isGridOpen(),"ES numbered menu choice still works");

        // Statistics selection menus are the deliberate exception.
        Session esStats=new Session("ES");esStats.key("MODE");esStats.key("3");
        eq(esStats.title(),"STAT • Select type","ES statistics chooser");
        ok(!esStats.skin.isMenuWrapping(),"Statistics type menu bounded");
        esStats.key("UP");eq(esStats.skin.selectedMenuItem(),0,"STAT UP at first stays first");
        esStats.down(30);eq(esStats.skin.selectedMenuItem(),7,"STAT DOWN at last stays last");
        esStats.key("1");ok(esStats.skin.isStatisticsOpen(),"Statistics entry editor entered");
        StatisticsTable data=(StatisticsTable)field(esStats.app,"statTable");
        data.select(0,0);data.move("UP");eq(data.row(),0,"Statistics data row must not wrap upwards");
        esStats.key("SHIFT");esStats.key("1");
        eq(esStats.title(),"SHIFT 1 • STAT","Statistics tools menu");
        ok(!esStats.skin.isMenuWrapping(),"Statistics tools menu bounded");
        esStats.key("UP");eq(esStats.skin.selectedMenuItem(),0,"Statistics tools UP bounded");
        esStats.down(30);eq(esStats.skin.selectedMenuItem(),6,"Statistics tools DOWN bounded");

        Session cwStats=new Session("CW");cwStats.key("APP:1");
        eq(cwStats.title(),"STATISTICS • Select type","CW statistics choice");
        ok(!cwStats.skin.isMenuWrapping(),"CW statistics choice bounded");
        cwStats.key("DOWN");cwStats.key("DOWN");
        eq(cwStats.skin.selectedMenuItem(),1,"CW statistics DOWN stops at last");
        cwStats.key("UP");cwStats.key("UP");eq(cwStats.skin.selectedMenuItem(),0,"CW statistics UP stops at first");
        System.out.println("PASS: "+checks+" v4.7 real-key circular menus, HOME, variables; bounded statistics");
    }
}
