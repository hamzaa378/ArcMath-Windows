import com.novacalc.app.MainActivity;
import com.novacalc.app.math.*;
import com.novacalc.app.ui.*;
import java.lang.reflect.*;

/** New Studio dashboard, categorized graph UI, compatibility, and isolation. */
public final class V4217AdvancedStudioUiTest {
 static int checks=0;
 static void ok(boolean condition,String label){checks++;if(!condition)throw new AssertionError(label);}
 static Object get(Object owner,String name)throws Exception{
   Field f=owner.getClass().getDeclaredField(name);f.setAccessible(true);return f.get(owner);
 }
 static Object call(Object owner,String name,Class<?>[] types,Object...args)throws Exception{
   Method m=owner.getClass().getDeclaredMethod(name,types);m.setAccessible(true);
   try{return m.invoke(owner,args);}catch(InvocationTargetException e){throw new AssertionError(name,e.getCause());}
 }
 static void key(MainActivity app,String text)throws Exception{call(app,"onKey",new Class<?>[]{String.class},text);}
 public static void main(String[]args)throws Exception{
   MainActivity app=new MainActivity();call(app,"onCreate",new Class<?>[]{android.os.Bundle.class},(Object)null);
   CalculatorSkin skin=(CalculatorSkin)get(app,"skin");
   key(app,"PROFILE:ENHANCED");
   ok(skin.isAdvancedStudioHomeOpen(),"Advanced starts in independent dashboard");
   ok(!skin.isHomeOpen(),"physical CW HOME not reused");
   key(app,"ADV_GRAPH");
   ok(skin.isEnhancedGraphOpen(),"Graph tile opens graph");
   key(app,"GRAPH_PLOTS");
   ok(skin.isMenuOpen(),"contextual plot menu open");
   String[] names=(String[])get(skin,"menuItems");
   ok(names.length==18,"plot menu groups relevant actions");
   ok(names[0].startsWith("Functions"),"first action is function editor");
   key(app,"MENU_PICK:9");
   ok(skin.isEntryOpen(),"Stub compatibility fallback opens region input");
   key(app,"EXE");key(app,"EXE");
   ok(((EnhancedGraphWorkspace)get(app,"enhancedGraph")).regionLabels().size()==1,
      "One-sheet 2D region adds to workspace");
   key(app,"GRAPH_PLOTS");key(app,"MENU_PICK:8");
   key(app,"EXE");key(app,"EXE");
   ok(((EnhancedGraphWorkspace)get(app,"enhancedGraph")).inequalityLabels().size()==1,
      "One-sheet y-inequality adds to workspace");
   key(app,"GRAPH_ANALYZE");
   ok(skin.isMenuOpen(),"analyze menu open");
   ok(((String[])get(skin,"menuItems")).length==14,"analysis menu focused");
   key(app,"BACK");
   key(app,"GRAPH_DATA");
   ok(((String[])get(skin,"menuItems")).length==8,"data menu focused");
   key(app,"BACK");
   key(app,"GRAPH_VIEW");
   ok(((String[])get(skin,"menuItems")).length==7,"view menu focused");
   key(app,"BACK");
   key(app,"ADVANCED_STUDIO");
   ok(skin.isAdvancedStudioHomeOpen(),"Graph returns to Studio without CW HOME");
   key(app,"ADV_DATA");
   ok(skin.isMenuOpen(),"dashboard Data tile opens data tools");
   key(app,"BACK");
   key(app,"ADVANCED_STUDIO");
   key(app,"ADV_CALC");
   ok(!skin.isAdvancedStudioHomeOpen(),"scientific workspace available separately");
   key(app,"HOME");
   ok(skin.isAdvancedStudioHomeOpen(),"scientific HOME routes to Advanced, not CW");
   key(app,"PROFILE:CW");
   ok(!skin.isAdvancedStudioHomeOpen(),"physical CW never shows Advanced dashboard");
   key(app,"PROFILE:ES");
   ok(!skin.isAdvancedStudioHomeOpen(),"physical ES isolated");
   key(app,"PROFILE:DJ-120D");
   ok(!skin.isAdvancedStudioHomeOpen(),"business review isolated");
   key(app,"PROFILE:MJ-12D");
   ok(!skin.isAdvancedStudioHomeOpen(),"business compact isolated");
   System.out.println("PASS: "+checks+" v4.21.7 Advanced Studio UI assertions");
 }
}
