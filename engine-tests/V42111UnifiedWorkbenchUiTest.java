import com.novacalc.app.MainActivity;
import com.novacalc.app.math.*;
import com.novacalc.app.ui.CalculatorSkin;
import java.lang.reflect.*;

/** Android-stub dispatch and physical profile separation for the unified workbench. */
public class V42111UnifiedWorkbenchUiTest {
    private static int checks=0;
    private static void ok(boolean good,String description){checks++;if(!good)throw new AssertionError(description);}
    private static Object field(Object value,String name)throws Exception{
        Field f=value.getClass().getDeclaredField(name);f.setAccessible(true);return f.get(value);
    }
    private static Object invoke(Object value,String name,Class<?>[] types,Object...args)throws Exception{
        Method m=value.getClass().getDeclaredMethod(name,types);m.setAccessible(true);
        try{return m.invoke(value,args);}catch(InvocationTargetException bad){
            throw new AssertionError("Failure in "+name,bad.getCause());
        }
    }
    private static void key(MainActivity app,String value)throws Exception{
        invoke(app,"onKey",new Class[]{String.class},value);
    }
    private static String[] menu(CalculatorSkin skin)throws Exception{
        return (String[])field(skin,"menuItems");
    }
    public static void main(String[] args)throws Exception{
        MainActivity app=new MainActivity();
        invoke(app,"onCreate",new Class[]{android.os.Bundle.class},(Object)null);
        CalculatorSkin skin=(CalculatorSkin)field(app,"skin");
        key(app,"PROFILE:ENHANCED");
        ok(skin.isAdvancedStudioHomeOpen(),"Advanced Studio home exists");
        key(app,"ADV_TOOLS");
        ok(field(app,"calculatorProfile")==CalculatorProfile.ENHANCED,"native Tools picker stays Advanced");
        invoke(app,"advancedToolsHub",new Class[0]);
        ok(skin.isMenuOpen(),"keyboard-compatible workbench opens");
        ok(menu(skin).length==11,"all six tool categories + extras visible");
        ok(menu(skin)[0].contains("Matrices"),"matrix operations first");
        key(app,"MENU_PICK:0");
        ok(menu(skin).length==6,"six matrix workbench operations");
        key(app,"MENU_PICK:0");
        ok(field(app,"calculatorProfile")==CalculatorProfile.ENHANCED,"matrix editor does not switch mode");
        invoke(app,"advancedToolsHub",new Class[0]);
        key(app,"MENU_PICK:1");
        ok(menu(skin).length==6,"vector operation list");
        key(app,"MENU_PICK:2");
        ok(field(app,"calculatorProfile")==CalculatorProfile.ENHANCED,"vector editor remains Advanced");
        invoke(app,"advancedToolsHub",new Class[0]);
        key(app,"MENU_PICK:3");
        ok(menu(skin).length==2,"equation group");
        invoke(app,"advancedToolsHub",new Class[0]);
        key(app,"MENU_PICK:4");
        ok(menu(skin).length==3,"statistics group");
        invoke(app,"advancedToolsHub",new Class[0]);
        key(app,"MENU_PICK:5");
        ok(menu(skin).length==2,"number-systems group");
        invoke(app,"advancedToolsHub",new Class[0]);
        key(app,"MENU_PICK:6");
        ok(menu(skin).length==5,"probability operations visible");
        invoke(app,"advancedToolsHub",new Class[0]);
        key(app,"MENU_PICK:7");
        ok(field(app,"calculatorProfile")==CalculatorProfile.ENHANCED,"practical math remains Advanced-only");
        // Existing top-header tools retain their earlier index contracts.
        key(app,"ENHANCED_TOOLS");
        ok(menu(skin).length==12,"existing enhanced options preserved, new workbench appended");
        key(app,"MENU_PICK:0");
        ok(menu(skin).length==13,"legacy scientific compatibility preserved");
        key(app,"PROFILE:CW");
        ok(field(app,"calculatorProfile")==CalculatorProfile.CW,"CW selected");
        for(String id:new String[]{"CW","ES","DJ-120D","MJ-12D"}){
            key(app,"PROFILE:"+id);
            ok(!skin.isAdvancedStudioHomeOpen(),"physical Studio not visible "+id);
            invoke(app,"advancedNativeToolsHub",new Class[0]);
            invoke(app,"advancedToolsHub",new Class[0]);
            invoke(app,"advancedMathGroup",new Class[]{AdvancedMathWorkbench.Group.class},
                    AdvancedMathWorkbench.Group.MATRICES);
            invoke(app,"advancedMathEditor",new Class[]{AdvancedMathWorkbench.Operation.class},
                    AdvancedMathWorkbench.Operation.MAT_DET);
            ok(field(app,"calculatorProfile")!=CalculatorProfile.ENHANCED,
                    "Advanced-only operation remains guarded "+id);
        }
        System.out.println("PASS: "+checks+" v4.21.11 Advanced workbench UI, legacy compatibility and physical-mode isolation assertions");
    }
}
