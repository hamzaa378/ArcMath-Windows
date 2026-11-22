import com.novacalc.app.MainActivity;
import com.novacalc.app.ui.CalculatorSkin;
import com.novacalc.app.math.EnhancedGraphWorkspace;
import java.lang.reflect.*;
import java.util.*;

/** Graph menu/end-to-end form and physical profile isolation, Android stubs only. */
public final class V4205EnhancedGraphUiAndProfileTest {
    private static int assertions;
    static void ok(boolean value,String reason){assertions++;if(!value)throw new AssertionError(reason);}
    static Object get(Object object,String name)throws Exception{
        Field f=object.getClass().getDeclaredField(name);f.setAccessible(true);return f.get(object);
    }
    static Object invoke(Object object,String name,Class<?>[] args,Object... params)throws Exception{
        Method method=object.getClass().getDeclaredMethod(name,args);method.setAccessible(true);
        try{return method.invoke(object,params);}catch(InvocationTargetException ex){throw new AssertionError(name,ex.getCause());}
    }
    static final class Phone {
        final MainActivity activity=new MainActivity();
        final CalculatorSkin skin;
        Phone(String mode)throws Exception{
            invoke(activity,"onCreate",new Class<?>[]{android.os.Bundle.class},(Object)null);
            skin=(CalculatorSkin)get(activity,"skin");
            press("PROFILE:"+mode);
            if(!mode.equals("ES"))press("APP:0");
        }
        void press(String key)throws Exception{invoke(activity,"onKey",new Class<?>[]{String.class},key);}
        EnhancedGraphWorkspace graph()throws Exception{return (EnhancedGraphWorkspace)get(activity,"enhancedGraph");}
        void options()throws Exception{press("GRAPH_OPTIONS");}
        void completeForm(String first,String second)throws Exception{
            Object form=get(activity,"activeForm");
            Field field=form.getClass().getDeclaredField("values");field.setAccessible(true);
            String[] values=(String[])field.get(form);values[0]=first;values[1]=second;
            invoke(activity,"endForm",new Class<?>[0]);
        }
    }
    public static void main(String[] args)throws Exception{
        Phone es=new Phone("ES");es.press("ENHANCED_TOOLS");
        ok(!es.skin.isMenuOpen(),"ES cannot open Enhanced launcher");
        ok(!es.skin.isEnhancedGraphOpen(),"ES graph hidden");
        Phone cw=new Phone("CW");cw.press("ENHANCED_TOOLS");
        ok(!cw.skin.isMenuOpen(),"CW cannot open Enhanced launcher");
        ok(!cw.skin.isEnhancedGraphOpen(),"CW graph hidden");
        Phone enhanced=new Phone("ENHANCED");
        enhanced.press("ENHANCED_TOOLS");enhanced.press("MENU_PICK:8");
        ok(enhanced.skin.isEnhancedGraphOpen(),"Enhanced graph opens");
        enhanced.options();
        String[] menu=(String[])get(enhanced.skin,"menuItems");
        ok(menu.length>=19,"graph menu extends without shifting legacy entries");
        ok(menu[10].equals("Return to plot"),"existing return action stable");
        ok(menu[11].equals("Definite integral"),"integral is Enhanced only");
        ok(menu[12].equals("Nearest local minimum"),"min available");
        ok(menu[13].equals("Nearest local maximum"),"max available");
        enhanced.press("MENU_PICK:11");
        ok(enhanced.skin.isEntryOpen(),"integral opens bounded entry form");
        enhanced.completeForm("0","3");
        ok(enhanced.skin.isInfoOpen(),"integral shows numeric result info");
        enhanced.press("BACK");
        ok(enhanced.skin.isEnhancedGraphOpen(),"graph restored after integral");
        enhanced.options();enhanced.press("MENU_PICK:12");
        ok(enhanced.skin.isInfoOpen(),"min displays result info");
        ok(Math.abs(enhanced.graph().traceX())<1e-4,"minimum moves graph cursor");
        enhanced.press("BACK");enhanced.options();enhanced.press("MENU_PICK:13");
        ok(enhanced.skin.isInfoOpen(),"nonexistent max reports error without app crash");
        enhanced.press("BACK");
        enhanced.press("GRAPH_BACK");
        ok(!enhanced.skin.isEnhancedGraphOpen(),"graph exits normally");
        enhanced.press("PROFILE:CW");
        ok(enhanced.graph()==null,"graph memory purged when switching to physical CW");
        enhanced.press("ENHANCED_TOOLS");
        ok(!enhanced.skin.isMenuOpen(),"Enhanced options unavailable in CW");
        System.out.println("PASS: "+assertions+" v4.20.5 graph UI and profile isolation assertions");
    }
}
