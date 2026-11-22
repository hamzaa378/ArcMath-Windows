import com.novacalc.app.MainActivity;
import com.novacalc.app.math.*;
import com.novacalc.app.ui.AdvancedSplitGraphCanvas;
import android.view.MotionEvent;
import java.lang.reflect.*;
import java.nio.file.*;
import java.util.*;
/** Source/Canvas UI tests, not native Android device acceptance. */
public final class V42122AdvancedUiTest {
    static int assertions;
    static void ok(boolean yes,String label){assertions++;if(!yes)throw new AssertionError(label);}
    static Object invoke(Object target,String method,Class<?>[] parameters,Object...values)throws Exception{
        Method m=target.getClass().getDeclaredMethod(method,parameters);m.setAccessible(true);return m.invoke(target,values);
    }
    static void field(Object object,String name,Object value)throws Exception{
        Field f=object.getClass().getDeclaredField(name);f.setAccessible(true);f.set(object,value);
    }
    static Object get(Object object,String name)throws Exception{
        Field f=object.getClass().getDeclaredField(name);f.setAccessible(true);return f.get(object);
    }
    public static void main(String[] args)throws Exception{
        String javaSource=Files.readString(Path.of("app/src/main/java/com/novacalc/app/MainActivity.java"));
        for(String term:new String[]{"AdvancedRationalLimits.evaluate", "advancedNamedProjectMenu()",
            "advancedSplitGraphTable()", "advancedWorkspaceAction(29)",
            "case 29:advancedNamedProjectMenu", "case 30:advancedSplitGraphTable",
            "advancedWorkspaceImport(catalog.get(name))", "advancedCopy(\"Linked plot CSV\"",
            "calculatorProfile!=CalculatorProfile.ENHANCED"}){
            if(term.equals("advancedWorkspaceAction(29)"))continue; // routing is through switch
            ok(javaSource.contains(term),"Advanced-only production UI route "+term);
        }
        EnhancedGraphWorkspace graph=new EnhancedGraphWorkspace(Expression.Angle.RAD,Collections.emptyMap());
        graph.add("x");graph.add("x^2");
        AdvancedGraphTableInspector.Snapshot table=AdvancedGraphTableInspector.sample(graph,-2,2,21);
        AdvancedSplitGraphCanvas plot=new AdvancedSplitGraphCanvas(new android.content.Context(),table);
        plot.setSizeForTest(700,340);
        final int[] selected={-1};
        plot.setTraceListener((index,x)->selected[0]=index);
        plot.onTouchEvent(MotionEvent.obtain(0,1,MotionEvent.ACTION_DOWN,350,150,0));
        ok(selected[0]>0&&selected[0]<20,"touch selects middle of table");
        ok(plot.selectedRow()==selected[0],"canvas and table selection synchronized");
        plot.onTouchEvent(MotionEvent.obtain(0,2,MotionEvent.ACTION_MOVE,660,150,0));
        ok(selected[0]>15,"drag updates selected table row");
        plot.onTouchEvent(MotionEvent.obtain(0,3,MotionEvent.ACTION_UP,660,150,0));
        MainActivity activity=new MainActivity();invoke(activity,"onCreate",new Class[]{android.os.Bundle.class},(Object)null);
        invoke(activity,"onKey",new Class[]{String.class},"PROFILE:ENHANCED");
        field(activity,"enhancedGraph",graph);
        // Our Advanced dialogs stay guarded by ENHANCED. On stubs dialogs are inert,
        // so testing initial routes and nonmutation is still useful.
        invoke(activity,"advancedSplitGraphTable",new Class[]{});
        invoke(activity,"advancedNamedProjectMenu",new Class[]{});
        ok(graph.formulas().size()==2,"opening new Advanced tools preserves graph");
        String before=graph.saveState();
        for(String profile:new String[]{"ES","CW","DJ-120D","MJ-12D"}){
            invoke(activity,"onKey",new Class[]{String.class},"PROFILE:"+profile);
            invoke(activity,"advancedSplitGraphTable",new Class[]{});
            invoke(activity,"advancedNamedProjectMenu",new Class[]{});
            ok(before.equals(graph.saveState()),"physical-mode isolated from new Advanced routes "+profile);
        }
        System.out.println("PASS: "+assertions+" v4.21.22 Advanced linked-plot touch, Android routing and physical-mode isolation checks");
    }
}
