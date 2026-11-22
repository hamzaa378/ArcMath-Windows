import com.novacalc.app.MainActivity;
import com.novacalc.app.math.EnhancedGraphWorkspace;
import com.novacalc.app.ui.CalculatorSkin;
import java.lang.reflect.*;

/** Production-input verification of three on-device Enhanced slots and mode isolation. */
public final class V4212GraphWorkspaceUiTest {
    static int checks;
    static void ok(boolean condition,String message){checks++;if(!condition)throw new AssertionError(message);}
    static Object get(Object o,String name)throws Exception{
        Field f=o.getClass().getDeclaredField(name);f.setAccessible(true);return f.get(o);
    }
    static Object call(Object o,String name,Class<?>[] types,Object...params)throws Exception{
        Method m=o.getClass().getDeclaredMethod(name,types);m.setAccessible(true);
        try{return m.invoke(o,params);}catch(InvocationTargetException e){throw new AssertionError(name,e.getCause());}
    }
    static void key(MainActivity a,String value)throws Exception{call(a,"onKey",new Class[]{String.class},value);}
    static void options(MainActivity a)throws Exception{key(a,"GRAPH_OPTIONS");}
    public static void main(String[] args)throws Exception{
        MainActivity app=new MainActivity();call(app,"onCreate",new Class[]{android.os.Bundle.class},(Object)null);
        CalculatorSkin skin=(CalculatorSkin)get(app,"skin");
        key(app,"PROFILE:ENHANCED");key(app,"APP:0");
        key(app,"ENHANCED_TOOLS");key(app,"MENU_PICK:8");
        ok(skin.isEnhancedGraphOpen(),"graph launched");
        EnhancedGraphWorkspace original=(EnhancedGraphWorkspace)get(app,"enhancedGraph");
        original.window(-5,5);original.trace(2);original.setEqualAxes(true);
        call(app,"refreshEnhancedGraph",new Class[]{});
        options(app);String[] entries=(String[])get(skin,"menuItems");
        ok(entries.length>=23,"original 23 graph actions retained");
        ok(entries[18].contains("Graph value table"),"existing table action stable");
        ok(entries[19].contains("Equal-axis"),"equal-axis option discoverable");
        ok(entries[20].contains("Save graph"),"save discoverable");
        ok(entries[21].contains("Load graph"),"load discoverable");
        key(app,"MENU_PICK:20");
        ok(skin.isMenuOpen(),"save slot selector opened");
        ok(((String[])get(skin,"menuItems")).length==3,"three explicit slots");
        key(app,"MENU_PICK:0");
        String saved=app.getPreferences(0).getString("enhancedGraphSlot_0","");
        ok(!saved.isEmpty(),"workspace persisted in Android preferences");
        original.window(-2,2);original.trace(0);original.setEqualAxes(false);
        key(app,"BACK"); // leave the successful-save information screen
        options(app);key(app,"MENU_PICK:21");key(app,"MENU_PICK:0");
        EnhancedGraphWorkspace loaded=(EnhancedGraphWorkspace)get(app,"enhancedGraph");
        ok(loaded!=original,"restored workspace has independent identity");
        ok(loaded.equalAxes(),"loaded equal-axis state");
        ok(Math.abs(loaded.minX()+5)<1e-8,"original x window restored");
        ok(Math.abs(loaded.traceX()-2)<1e-8,"trace restored");
        options(app);key(app,"MENU_PICK:19");
        ok(!loaded.equalAxes(),"equal-axis toggle follows new menu action");
        key(app,"PROFILE:CW");
        ok(get(app,"enhancedGraph")==null,"CW has no live graph session");
        key(app,"APP:4");ok(!skin.isEnhancedGraphOpen(),"CW Table separate");
        ok(!app.getPreferences(0).getString("enhancedGraphSlot_0","").isEmpty(),"Enhanced slot persisted when leaving profile");
        for(String physical:new String[]{"ES","DJ-120D","MJ-12D"}){
            key(app,"PROFILE:"+physical);key(app,"ENHANCED_TOOLS");
            ok(!skin.isEnhancedGraphOpen(),physical+" cannot invoke graph workspace");
        }
        key(app,"PROFILE:ENHANCED");key(app,"APP:0");
        key(app,"ENHANCED_TOOLS");key(app,"MENU_PICK:8");options(app);
        key(app,"MENU_PICK:21");key(app,"MENU_PICK:0");
        EnhancedGraphWorkspace restored=(EnhancedGraphWorkspace)get(app,"enhancedGraph");
        ok(restored.equalAxes(),"slot survives profile round-trip");
        // Invalid persisted bytes must NOT replace live graph.
        app.getPreferences(0).edit().putString("enhancedGraphSlot_1","garbage").apply();
        options(app);key(app,"MENU_PICK:21");key(app,"MENU_PICK:1");
        ok(get(app,"enhancedGraph")==restored,"invalid save rejected transactionally");
        System.out.println("PASS: "+checks+" Enhanced graph slot UI/profile-isolation assertions");
    }
}
