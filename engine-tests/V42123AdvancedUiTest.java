import com.novacalc.app.MainActivity;
import com.novacalc.app.math.*;
import com.novacalc.app.ui.CalculatorSkin;
import java.lang.reflect.*;
import java.nio.file.*;
import java.util.*;

/** Input/output routes and responsive home/chart layout, tested with Android API stubs. */
public final class V42123AdvancedUiTest {
  static int checks;
  static void ok(boolean b,String label){checks++;if(!b)throw new AssertionError(label);}
  static Object invoke(Object o,String method,Class<?>[] types,Object...args)throws Exception{
    Method m=o.getClass().getDeclaredMethod(method,types);m.setAccessible(true);
    try{return m.invoke(o,args);}catch(InvocationTargetException ex){throw new AssertionError(method,ex.getCause());}
  }
  static void set(Object o,String field,Object val)throws Exception{
    Field f=o.getClass().getDeclaredField(field);f.setAccessible(true);f.set(o,val);
  }
  static Object get(Object o,String field)throws Exception{
    Field f=o.getClass().getDeclaredField(field);f.setAccessible(true);return f.get(o);
  }
  public static void main(String[] args)throws Exception{
    String source=Files.readString(Path.of("app/src/main/java/com/novacalc/app/MainActivity.java"));
    String skinSource=Files.readString(Path.of("app/src/main/java/com/novacalc/app/ui/CalculatorSkin.java"));
    for(String s:new String[]{"ADV_GALLERY","ADV_SYMBOLIC","ADV_SURFACE","ADV_NOTEBOOK",
      "AdvancedGraphGallery.apply","AdvancedSymbolicPlot.plot","advancedLabForm",
      "setSingleLine(!multiline)","setSingleLine(!defaults[i].contains",
      "Nothing changed:","calculatorProfile!=CalculatorProfile.ENHANCED"})
      ok(source.contains(s),"production Advanced input/output route: "+s);
    ok(skinSource.contains("int visibleLegend=Math.min(lines"),"bounded legend content");
    ok(skinSource.contains("float top=advancedGraphPlotTop(legendLines)"),"touch and render share graph bounds");
    CalculatorSkin skin=new CalculatorSkin(new android.content.Context(),action->{});
    for(boolean wide:new boolean[]{false,true}){
      set(skin,"wide",wide);
      float width=wide?900:420, height=wide?480:875;
      int columns=wide?4:2,rows=wide?3:6;
      float margin=20,gap=11,top=wide?94:123,bottom=height-(wide?22:59);
      float cw=(width-2*margin-gap*(columns-1))/columns;
      float ch=(bottom-top-gap*(rows-1))/rows;
      String[] keys={"ADV_GRAPH","ADV_GALLERY","ADV_FUNCTIONS","ADV_SYMBOLIC",
        "ADV_ANALYZE","ADV_SURFACE","ADV_DATA","ADV_NOTEBOOK",
        "ADV_TOOLS","ADV_EXAMPLES","ADV_FILES","ADV_SCIENTIFIC"};
      for(int i=0;i<12;i++){
        float x=margin+(i%columns)*(cw+gap)+cw*.5f;
        float y=top+(i/columns)*(ch+gap)+ch*.5f;
        Object action=invoke(skin,"advancedHomeTouch",
          new Class[]{float.class,float.class,float.class,float.class},x,y,width,height);
        ok(keys[i].equals(action),"home touch mapping "+i+" landscape="+wide);
      }
      float limited=(float)invoke(skin,"advancedGraphPlotTop",new Class[]{int.class},40);
      ok(limited<(wide?369:715),"40 graphs cannot destroy view, wide="+wide);
      ok(limited>0,"valid plot top");
    }
    MainActivity activity=new MainActivity();invoke(activity,"onCreate",new Class[]{android.os.Bundle.class},(Object)null);
    invoke(activity,"onKey",new Class[]{String.class},"PROFILE:ENHANCED");
    EnhancedGraphWorkspace graph=new EnhancedGraphWorkspace(Expression.Angle.RAD,Collections.emptyMap());
    graph.add("x");set(activity,"enhancedGraph",graph);
    String snapshot=graph.saveState();
    invoke(activity,"advancedGraphGallery",new Class[]{});
    invoke(activity,"advancedSymbolicPlot",new Class[]{});
    ok(graph.saveState().equals(snapshot),"opening Advanced editors does not change a graph");
    for(String profile:new String[]{"ES","CW","DJ-120D","MJ-12D"}){
      invoke(activity,"onKey",new Class[]{String.class},"PROFILE:"+profile);
      invoke(activity,"advancedGraphGallery",new Class[]{});
      invoke(activity,"advancedSymbolicPlot",new Class[]{});
      ok(graph.saveState().equals(snapshot),"physical-mode isolation "+profile);
    }
    System.out.println("PASS: "+checks+" v4.21.23 Advanced screens, responsive touch, input/output and profile isolation");
  }
}
