import android.app.Activity;
import android.view.MotionEvent;
import android.widget.Button;
import com.novacalc.app.ui.CommercialCalculatorScreen;
import com.novacalc.app.math.CommercialCalculator;
import java.lang.reflect.*;

/** Deterministic Android-stub hold/release checks; not device timing validation. */
public final class V4206CommercialHeldReviewUiTest {
    static int checks;
    static void ok(boolean a,String msg){checks++;if(!a)throw new AssertionError(msg);}
    static Object field(Object object,String name)throws Exception{
        Field f=object.getClass().getDeclaredField(name);f.setAccessible(true);return f.get(object);
    }
    static Button key(CommercialCalculatorScreen screen,String value)throws Exception{
        Method m=CommercialCalculatorScreen.class.getDeclaredMethod("keyButton",String.class);
        m.setAccessible(true);return (Button)m.invoke(screen,value);
    }
    static void press(CommercialCalculatorScreen screen,String value)throws Exception{
        Method m=CommercialCalculatorScreen.class.getDeclaredMethod("press",String.class);
        m.setAccessible(true);m.invoke(screen,value);
    }
    static void run(CommercialCalculator.Model model)throws Exception{
        CommercialCalculatorScreen screen=new CommercialCalculatorScreen(new Activity(),model,()->{});
        CommercialCalculator calc=screen.activeEngine();
        Button down=key(screen,"▼"),up=key(screen,"▲");
        ok(down.performLongClick(),"arrow has hold action");
        ok(!(Boolean)field(screen,"heldReviewRunning"),"cannot review unfinished calculation");
        for(String input:new String[]{"2","0","+","1","0","="})press(screen,input);
        ok(calc.canReview(),"finalized calculation reviewable");
        ok(down.performLongClick(),"hold begins at first step");
        ok(calc.reviewIndex()==0,"down starts at first step");
        ok((Boolean)field(screen,"heldReviewRunning"),"repeat is scheduled");
        Runnable repeater=(Runnable)field(screen,"heldReviewRunner");
        repeater.run();
        ok(calc.reviewIndex()==1,"held scroll advances to next step");
        MotionEvent release=MotionEvent.obtain(0,1,MotionEvent.ACTION_UP,0,0,0);
        down.performTestTouch(release);
        ok(!(Boolean)field(screen,"heldReviewRunning"),"release stops repeating");
        int saved=calc.reviewIndex();repeater.run();
        ok(calc.reviewIndex()==saved,"stopped callback cannot advance");
        press(screen,"C");
        ok(up.performLongClick(),"upward hold accepted");
        ok(calc.reviewIndex()==calc.reviewableSteps().size()-1,"upward hold starts from final result");
        up.performTestTouch(MotionEvent.obtain(0,3,MotionEvent.ACTION_CANCEL,0,0,0));
        ok(!(Boolean)field(screen,"heldReviewRunning"),"gesture cancel stops repeat");
        screen.shutdown();
        ok(!(Boolean)field(screen,"heldReviewRunning"),"leaving mode cancels repeat");
    }
    public static void main(String[] args)throws Exception{
        run(CommercialCalculator.Model.DJ_120D);
        run(CommercialCalculator.Model.MJ_12D);
        System.out.println("PASS: "+checks+" v4.20.6 DJ/MJ held-review Android UI assertions");
    }
}
