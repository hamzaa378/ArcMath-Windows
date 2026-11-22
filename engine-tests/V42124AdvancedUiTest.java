import com.novacalc.app.MainActivity;
import com.novacalc.app.math.*;
import com.novacalc.app.ui.AdvancedPhaseCanvas;
import java.lang.reflect.*;
import java.nio.file.*;
import java.util.*;
import android.view.MotionEvent;

/** Actual source dispatch and Canvas touch checks with Android API test stubs. */
public final class V42124AdvancedUiTest {
    static int n;
    static void ok(boolean b,String what){n++;if(!b)throw new AssertionError(what);}
    static void invoke(Object obj,String name,Class<?>[] types,Object...args)throws Exception {
        Method m=obj.getClass().getDeclaredMethod(name,types);m.setAccessible(true);
        try{m.invoke(obj,args);}catch(InvocationTargetException error){throw new AssertionError(name,error.getCause());}
    }
    static void set(Object obj,String field,Object value)throws Exception{
        Field f=obj.getClass().getDeclaredField(field);f.setAccessible(true);f.set(obj,value);
    }
    public static void main(String[] args)throws Exception {
        String source=Files.readString(Path.of("app/src/main/java/com/novacalc/app/MainActivity.java"));
        for(String check:new String[]{"advancedPhasePortraitStudio", "AdvancedPhaseCanvas",
              "AdvancedPhasePortrait.create", "case 20:advancedPhasePortraitStudio()",
              "case 12:advancedPhasePortraitStudio()", "calculatorProfile!=CalculatorProfile.ENHANCED",
              "calculatedInputs[0]=values.clone()", "Inputs changed. Recalculate before copying CSV.",
              "advancedSameInput(fields,calculatedInputs[0])",
              "Send trajectory XY to Linked Notebook", "advancedLinkedWorkbook().importXYcsv(sampled)"})
            ok(source.contains(check),"Advanced source gate: "+check);
        AdvancedPhasePortrait.Model model=AdvancedPhasePortrait.create("-y","x",-6,6,-6,6,
            Expression.Angle.RAD,Collections.emptyMap());
        AdvancedPhaseCanvas canvas=new AdvancedPhaseCanvas(new android.content.Context(),model);
        canvas.setSizeForTest(600,600);
        int[] called={0};canvas.onSelection((x,y,feedback)->{
            called[0]++;ok(feedback.contains("Seed"),"accessibility summary");
        });
        canvas.dispatchTouchEvent(MotionEvent.obtain(0,0,MotionEvent.ACTION_DOWN,330,300,0));
        canvas.dispatchTouchEvent(MotionEvent.obtain(0,100,MotionEvent.ACTION_UP,330,300,0));
        ok(canvas.trajectoryCount()==1,"touch creates trajectory");
        ok(called[0]==1,"touch dispatch callback");
        ok(!canvas.lastTrajectory().isEmpty(),"touch result has samples");
        canvas.select(1,0);ok(canvas.trajectoryCount()==2,"second trajectory retained");
        canvas.clearTrajectories();ok(canvas.trajectoryCount()==0,"clear trajectories");
        MainActivity activity=new MainActivity();invoke(activity,"onCreate",new Class[]{android.os.Bundle.class},(Object)null);
        invoke(activity,"onKey",new Class[]{String.class},"PROFILE:ENHANCED");
        EnhancedGraphWorkspace graph=new EnhancedGraphWorkspace(Expression.Angle.RAD,Collections.emptyMap());
        graph.add("x^2");set(activity,"enhancedGraph",graph);String snapshot=graph.saveState();
        invoke(activity,"advancedPhasePortraitStudio",new Class[]{});
        ok(graph.saveState().equals(snapshot),"phase lab never edits existing plot");
        for(String profile:new String[]{"ES","CW","DJ-120D","MJ-12D"}){
            invoke(activity,"onKey",new Class[]{String.class},"PROFILE:"+profile);
            invoke(activity,"advancedPhasePortraitStudio",new Class[]{});
            ok(graph.saveState().equals(snapshot),"physical modes unchanged "+profile);
        }
        System.out.println("PASS: "+n+" v4.21.24 Advanced field canvas, native UI routes, editing and isolation checks");
    }
}
