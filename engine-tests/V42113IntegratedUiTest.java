import com.novacalc.app.MainActivity;
import com.novacalc.app.math.*;
import com.novacalc.app.ui.*;
import android.view.MotionEvent;
import java.lang.reflect.*;

/** Source-level tests of native Advanced orchestration through Android stubs. */
public final class V42113IntegratedUiTest {
    private static int tests;
    static void yes(boolean b,String m){tests++;if(!b)throw new AssertionError(m);}
    static Object field(Object o,String name)throws Exception{Field f=o.getClass().getDeclaredField(name);f.setAccessible(true);return f.get(o);}
    static void assign(Object o,String name,Object value)throws Exception{Field f=o.getClass().getDeclaredField(name);f.setAccessible(true);f.set(o,value);}
    static Object call(Object o,String name,Class<?>[] types,Object...args)throws Exception{
        Method m=o.getClass().getDeclaredMethod(name,types);m.setAccessible(true);
        try{return m.invoke(o,args);}catch(InvocationTargetException bad){throw bad.getCause() instanceof RuntimeException?(RuntimeException)bad.getCause():bad;}
    }
    static void key(MainActivity a,String action)throws Exception{call(a,"onKey",new Class[]{String.class},action);}
    public static void main(String[] args)throws Exception{
        MainActivity app=new MainActivity();call(app,"onCreate",new Class[]{android.os.Bundle.class},(Object)null);
        CalculatorSkin skin=(CalculatorSkin)field(app,"skin");
        key(app,"PROFILE:ENHANCED");yes(skin.isAdvancedStudioHomeOpen(),"Advanced Studio home");
        call(app,"advancedIntegratedWorkspace",new Class[0]);
        yes(skin.isAdvancedStudioHomeOpen(),"dashboard does not redirect to physical CW");
        AdvancedGeometryScene geo=(AdvancedGeometryScene)call(app,"advancedGeometry",new Class[0]);
        geo.putPoint("A",0,0);geo.putPoint("B",4,0);geo.constructMidpoint("A","B","M");
        AdvancedLinkedWorkbook book=(AdvancedLinkedWorkbook)call(app,"advancedLinkedWorkbook",new Class[0]);
        book.put("A2","3");book.put("B2","=geox(M)+A2");
        String text=(String)call(app,"advancedWorkspaceExport",new Class[0]);
        yes(text.startsWith("AWS1:"),"Android workspace export uses portable archive");
        geo.putPoint("A",10,0);book.put("A2","9");
        call(app,"advancedWorkspaceImport",new Class[]{String.class},text);
        AdvancedLinkedWorkbook restored=(AdvancedLinkedWorkbook)call(app,"advancedLinkedWorkbook",new Class[0]);
        yes(restored.raw("A2").equals("3"),"restoring workspace restores worksheet edits");
        AdvancedGeometryScene rebuilt=(AdvancedGeometryScene)call(app,"advancedGeometry",new Class[0]);
        yes(rebuilt.point("M").x==2,"restoring workspace recovers dependent geometry");
        yes(Math.abs(restored.evaluate("B2")-5)<1e-10,"restored worksheet sees restored geometry");
        yes(field(app,"advancedBeforeImport") instanceof String,"one-step workspace import undo checkpoint");
        AdvancedGeometryCanvas canvas=new AdvancedGeometryCanvas(app,rebuilt);canvas.setSizeForTest(200,200);
        canvas.fitScene();canvas.zoom(.6);canvas.pan(.1,0);canvas.setSnapStep(1);
        yes(canvas.snapStep()==1,"grid snapping enabled");
        canvas.setSnapStep(0);yes(canvas.snapStep()==0,"grid snapping disabled");
        boolean rejected=false;try{canvas.zoom(0);}catch(IllegalArgumentException expected){rejected=true;}
        yes(rejected,"invalid zoom rejected");
        rejected=false;try{canvas.pan(5,0);}catch(IllegalArgumentException expected){rejected=true;}
        yes(rejected,"unsafe pan rejected");
        for(String profile:new String[]{"ES","CW","DJ-120D","MJ-12D"}){
            key(app,"PROFILE:"+profile);
            yes(!skin.isAdvancedStudioHomeOpen(),"physical mode has no Advanced home: "+profile);
            call(app,"advancedIntegratedWorkspace",new Class[0]);
            yes(!skin.isAdvancedStudioHomeOpen(),"Advanced dashboard guarded: "+profile);
            rejected=false;
            try{call(app,"advancedWorkspaceExport",new Class[0]);}catch(IllegalArgumentException expected){rejected=true;}
            yes(rejected,"physical mode cannot export Advanced archive: "+profile);
        }
        System.out.println("PASS: "+tests+" v4.21.13 integrated Advanced UI, archive restore, geometry viewport and physical isolation assertions");
    }
}
