import com.novacalc.app.MainActivity;
import com.novacalc.app.ui.CalculatorSkin;
import android.view.MotionEvent;
import android.view.View;
import android.graphics.Canvas;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;

/** Real Android View provides a public dispatchTouchEvent. The JVM stub
 * intentionally models that signature so an accidental private duplicate
 * fails at compilation before a user encounters it in Gradle. */
public final class V4192AndroidTouchDispatchContractUiTest {
    private static int checks;
    private static void ok(boolean v, String message) {
        checks++;
        if (!v) throw new AssertionError(message);
    }
    private static Object field(Object o, String n) throws Exception {
        Field f = o.getClass().getDeclaredField(n);
        f.setAccessible(true);
        return f.get(o);
    }
    private static void key(MainActivity a, String k) throws Exception {
        Method m = MainActivity.class.getDeclaredMethod("onKey", String.class);
        m.setAccessible(true);
        m.invoke(a, k);
    }
    public static void main(String[] args) throws Exception {
        Method frameworkDispatch = View.class.getMethod("dispatchTouchEvent",MotionEvent.class);
        ok(Modifier.isPublic(frameworkDispatch.getModifiers()),"View.dispatchTouchEvent is public");
        ok(CalculatorSkin.class.getMethod("dispatchTouchEvent",MotionEvent.class).getDeclaringClass()==View.class,
                "CalculatorSkin does not replace framework dispatch with a private overload");
        ok(CalculatorSkin.class.getMethod("onTouchEvent",MotionEvent.class).getDeclaringClass()==CalculatorSkin.class,
                "CalculatorSkin keeps the guarded onTouchEvent override");
        MainActivity a=new MainActivity();
        Method onCreate=MainActivity.class.getDeclaredMethod("onCreate",android.os.Bundle.class);
        onCreate.setAccessible(true);
        onCreate.invoke(a,(Object)null);
        CalculatorSkin view=(CalculatorSkin)field(a,"skin");
        key(a,"PROFILE:CW");
        key(a,"HOME");
        for(int i=0;i<8;i++)key(a,"RIGHT");
        view.setSizeForTest(360,800);
        float ux=27+11+2*((366-34)/3f+6)+((366-34)/3f)*.5f;
        float uy=68+39+34;
        float px=ux*(360f/420f),py=uy*(800f/875f);
        ok(view.dispatchTouchEvent(MotionEvent.obtain(0,100,MotionEvent.ACTION_DOWN,px,py,0)),
                "Framework dispatch accepts CW icon ACTION_DOWN");
        ok(view.dispatchTouchEvent(MotionEvent.obtain(0,130,MotionEvent.ACTION_UP,px,py,0)),
                "Framework dispatch accepts CW icon ACTION_UP");
        ok("BASE-N".equals(field(a,"mode")),"CW touch opens Base-N via framework dispatch");
        Method draw=CalculatorSkin.class.getDeclaredMethod("onDraw",Canvas.class);
        draw.setAccessible(true);
        draw.invoke(view,new Canvas());
        ok(true,"Base-N renders after framework dispatch");
        key(a,"HOME");
        key(a,"APP:8");
        ok("BASE-N".equals(field(a,"mode")),"CW key dispatch still opens Base-N");
        System.out.println("PASS: "+checks+" Android public touch dispatch and Base-N entry assertions");
    }
}
