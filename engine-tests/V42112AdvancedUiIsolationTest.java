import com.novacalc.app.MainActivity;
import com.novacalc.app.math.*;
import com.novacalc.app.ui.AdvancedGeometryCanvas;
import com.novacalc.app.ui.AdvancedSpreadsheetCanvas;
import com.novacalc.app.ui.CalculatorSkin;
import java.lang.reflect.*;
import android.view.MotionEvent;

/** Tests production Android key dispatcher, private Advanced tool entry guards,
 * and geometry Canvas pointer mapping against minimal signature stubs. */
public final class V42112AdvancedUiIsolationTest {
    private static int checks;
    static void ok(boolean pass,String reason){checks++;if(!pass)throw new AssertionError(reason);}
    static Object field(Object o,String name)throws Exception{Field f=o.getClass().getDeclaredField(name);f.setAccessible(true);return f.get(o);}
    static Object invoke(Object o,String name,Class<?>[] types,Object...args)throws Exception{
        Method m=o.getClass().getDeclaredMethod(name,types);m.setAccessible(true);try{return m.invoke(o,args);}
        catch(InvocationTargetException failure){throw new AssertionError("Production method "+name,failure.getCause());}
    }
    static void key(MainActivity a,String k)throws Exception{invoke(a,"onKey",new Class[]{String.class},k);}
    public static void main(String[] args)throws Exception{
        MainActivity app=new MainActivity();invoke(app,"onCreate",new Class[]{android.os.Bundle.class},(Object)null);
        CalculatorSkin skin=(CalculatorSkin)field(app,"skin");
        key(app,"PROFILE:ENHANCED");ok(skin.isAdvancedStudioHomeOpen(),"Studio home enters");
        for(String name:new String[]{"advancedCasMenu","advancedGeometryOpen","advancedGeometryMenu",
                "advancedGeometryAnalyze","advancedProgramOpen","advancedLinkedMenu",
                "advancedLinkedInteractive","advancedNativeToolsHub"}){
            invoke(app,name,new Class[0]);
            ok(field(app,"calculatorProfile")==CalculatorProfile.ENHANCED,name+" stays Advanced");
        }
        AdvancedGeometryScene model=(AdvancedGeometryScene)invoke(app,"advancedGeometry",new Class[0]);
        ok(model!=null,"Advanced geometry model lazy initialized");
        AdvancedLinkedWorkbook sheet=(AdvancedLinkedWorkbook)invoke(app,"advancedLinkedWorkbook",new Class[0]);
        ok(sheet!=null,"Advanced notebook model lazy initialized");
        AdvancedGeometryScene scene=new AdvancedGeometryScene();scene.putPoint("A",0,0);scene.putPoint("B",4,0);scene.addSegment("A","B");
        AdvancedGeometryCanvas canvas=new AdvancedGeometryCanvas(app,scene);canvas.setSizeForTest(200,200);
        int[] notify={0};canvas.onChanged(()->notify[0]++);
        ok(canvas.onTouchEvent(MotionEvent.obtain(0,0,MotionEvent.ACTION_DOWN,100,100,0)),"touch down");
        ok(canvas.onTouchEvent(MotionEvent.obtain(0,0,MotionEvent.ACTION_MOVE,120,110,0)),"drag move");
        near(scene.point("A").x,2,1e-5,"point dragged x");near(scene.point("A").y,-1,1e-5,"point dragged y");
        ok(notify[0]>=1,"drag notifies persist listener");
        canvas.onTouchEvent(MotionEvent.obtain(0,0,MotionEvent.ACTION_UP,120,110,0));
        ok(scene.segments().get(0).start.equals("A"),"dependent segment references moved A");
        AdvancedLinkedWorkbook linked=new AdvancedLinkedWorkbook(null);
        linked.put("B3","123");
        AdvancedSpreadsheetCanvas surface=new AdvancedSpreadsheetCanvas(app,linked);
        surface.setSizeForTest(500,650);
        String[] selected={null};surface.onCellSelected(addr->selected[0]=addr);
        surface.onTouchEvent(MotionEvent.obtain(0,0,MotionEvent.ACTION_DOWN,250,150,0));
        surface.onTouchEvent(MotionEvent.obtain(0,0,MotionEvent.ACTION_UP,250,150,0));
        ok("B3".equals(selected[0]),"touch selects correct worksheet cell");
        surface.nextRows();surface.nextColumns();
        surface.onTouchEvent(MotionEvent.obtain(0,0,MotionEvent.ACTION_UP,150,100,0));
        ok("E14".equals(selected[0]),"row and column paging select corresponding address");
        for(String profile:new String[]{"ES","CW","DJ-120D","MJ-12D"}){
            key(app,"PROFILE:"+profile);
            ok(!skin.isAdvancedStudioHomeOpen(),"no Advanced home in "+profile);
            Object before=field(app,"calculatorProfile");
            for(String name:new String[]{"advancedCasMenu","advancedGeometryOpen","advancedGeometryMenu",
                    "advancedGeometryAnalyze","advancedProgramOpen","advancedLinkedMenu",
                "advancedLinkedInteractive","advancedNativeToolsHub"}){
                invoke(app,name,new Class[0]);
                ok(field(app,"calculatorProfile")==before,name+" guarded for "+profile);
            }
        }
        System.out.println("PASS: "+checks+" v4.21.12 Advanced-only UI, geometry pointer and physical profile isolation assertions");
    }
    static void near(double a,double b,double e,String m){ok(Math.abs(a-b)<=e,m+" "+a);}
}
