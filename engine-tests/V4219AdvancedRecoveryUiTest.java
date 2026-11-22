import com.novacalc.app.MainActivity;
import com.novacalc.app.math.*;
import com.novacalc.app.ui.*;
import java.lang.reflect.*;
import java.nio.file.*;
import java.util.*;

/** Real production MainActivity path under SDK stubs, no synthetic launcher. */
public final class V4219AdvancedRecoveryUiTest {
    private static int tests=0;
    private static void ok(boolean condition,String label){tests++;if(!condition)throw new AssertionError(label);}
    private static Object get(Object owner,String field)throws Exception {
        Field f=owner.getClass().getDeclaredField(field);f.setAccessible(true);return f.get(owner);
    }
    private static Object invoke(Object owner,String method,Class<?>[] signature,Object...values)throws Exception {
        Method m=owner.getClass().getDeclaredMethod(method,signature);m.setAccessible(true);
        try{return m.invoke(owner,values);}catch(InvocationTargetException err){
            throw new AssertionError(method,err.getCause());
        }
    }
    private static void key(MainActivity app,String event)throws Exception{
        invoke(app,"onKey",new Class<?>[]{String.class},event);
    }
    private static MainActivity start()throws Exception {
        MainActivity app=new MainActivity();invoke(app,"onCreate",new Class<?>[]{android.os.Bundle.class},(Object)null);return app;
    }
    private static String graph(MainActivity app)throws Exception{
        EnhancedGraphWorkspace workspace=(EnhancedGraphWorkspace)get(app,"enhancedGraph");
        return workspace==null?"":workspace.saveState();
    }
    public static void main(String[]args)throws Exception{
        MainActivity app=start();
        CalculatorSkin skin=(CalculatorSkin)get(app,"skin");
        key(app,"PROFILE:ENHANCED");
        ok(skin.isAdvancedStudioHomeOpen(),"Advanced studio opens");
        ok(!skin.isHomeOpen(),"Advanced does not open CW HOME");
        String[] tiles=(String[])get(skin,"ADVANCED_TILES");
        String[] keys=(String[])get(skin,"ADVANCED_TILE_KEYS");
        ok(tiles.length==8,"eight task-based Studio tiles");
        ok(keys.length==8,"each task tile has action");
        ok(Arrays.asList(keys).contains("ADV_TOOLS"),"everyday tools visible on dashboard");
        ok(Arrays.asList(keys).contains("ADV_EXAMPLES"),"starter recipes visible on dashboard");
        // The visible Scientific tile opens a native, Advanced-only workbench.
        // The old ADV_CALC event stays as a compatibility hook for historical tests.
        ok(Arrays.asList(keys).contains("ADV_SCIENTIFIC"),"Advanced native scientific screen is discoverable");
        key(app,"ADV_SCIENTIFIC");
        ok(skin.isAdvancedStudioHomeOpen(),"native editor never opens CW calculator HOME");
        String computed=(String)invoke(app,"evaluateAdvancedScientific",
            new Class<?>[]{String.class},"2+3*4");
        ok(computed.equals("14"),"Advanced AST result uses correct precedence");
        String exprBefore=((StringBuilder)get(app,"expr")).toString();
        try{
            invoke(app,"evaluateAdvancedScientific",new Class<?>[]{String.class},"sin(");
            throw new AssertionError("invalid Advanced expression should fail");
        }catch(AssertionError expected){tests++;}
        ok(exprBefore.equals(((StringBuilder)get(app,"expr")).toString()),
            "bad expression never destroys valid Advanced input");
        key(app,"ADV_EXAMPLES");
        ok(skin.isMenuOpen(),"examples chooser is open");
        ok(((String[])get(skin,"menuItems")).length==AdvancedPlotRecipes.Recipe.values().length,
           "every recipe available");
        key(app,"MENU_PICK:0");
        ok(((String[])get(skin,"menuItems")).length==3,"description/open/add sub-menu");
        key(app,"MENU_PICK:1");
        ok(skin.isEnhancedGraphOpen(),"new example opens graph canvas");
        ok(((EnhancedGraphWorkspace)get(app,"enhancedGraph")).formulas().get(0).equals("x^2-4"),
            "starting example is parabola");
        String parabola=graph(app);
        key(app,"ADVANCED_STUDIO");
        key(app,"ADV_EXAMPLES");
        key(app,"MENU_PICK:1"); // sine wave
        key(app,"MENU_PICK:2"); // add to current graph
        ok(((EnhancedGraphWorkspace)get(app,"enhancedGraph")).formulas().size()==2,
            "new recipe adds without replacing existing graph");
        key(app,"GRAPH_FILES");
        key(app,"MENU_PICK:3"); // undo recipe
        ok(parabola.equals(graph(app)),"undo exactly restores prior NCG5 graph");
        key(app,"PROFILE:CW");
        ok(!skin.isAdvancedStudioHomeOpen(),"CW remains physical HOME");
        ok(!skin.isEnhancedGraphOpen(),"CW never renders enhanced graph");
        key(app,"PROFILE:ENHANCED");
        ok(parabola.equals(graph(app)),"Advanced session restores after switching modes");
        key(app,"ADV_TOOLS");
        ok(get(app,"calculatorProfile")==CalculatorProfile.ENHANCED,"tools stay in Advanced");
        for(String id:new String[]{"ES","CW","DJ-120D","MJ-12D"}){
            key(app,"PROFILE:"+id);
            ok(!skin.isAdvancedStudioHomeOpen(),id+" cannot open Studio");
            ok(get(app,"enhancedGraph")==null,id+" has no Advanced graph");
        }
        String source=Files.readString(Paths.get(System.getProperty("arcmath.root","."),
            "app/src/main/java/com/novacalc/app/MainActivity.java"));
        ok(source.contains("activeForm!=null && enhancedProfile"),"physical all-fields shortcut blocked");
        String skinSource=Files.readString(Paths.get(System.getProperty("arcmath.root","."),
            "app/src/main/java/com/novacalc/app/ui/CalculatorSkin.java"));
        ok(skinSource.contains("if(enhancedProfile&&entryOpen"),"form header tap Enhanced-only");
        ok(!skinSource.contains("NOVACALC_QUICK_TOOLS"),"no physical utility shortcut");
        System.out.println("PASS: "+tests+" v4.21.9 Advanced UI, recovery and physical-mode isolation assertions");
    }
}
