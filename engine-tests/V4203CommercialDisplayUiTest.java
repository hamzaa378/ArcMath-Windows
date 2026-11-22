import android.app.Activity;
import android.widget.Button;
import com.novacalc.app.ui.CommercialCalculatorScreen;
import com.novacalc.app.math.CommercialCalculator;
import java.lang.reflect.Method;

/** Exercises the actual custom-key Button long-press listener with Android API stubs. */
public final class V4203CommercialDisplayUiTest {
  static int count=0;
  static void ok(boolean v,String message){count++;if(!v)throw new AssertionError(message);}
  static void press(CommercialCalculatorScreen screen,String key)throws Exception{
    Method m=CommercialCalculatorScreen.class.getDeclaredMethod("press",String.class);
    m.setAccessible(true);m.invoke(screen,key);
  }
  static Button makeKey(CommercialCalculatorScreen s,String key)throws Exception{
    Method m=CommercialCalculatorScreen.class.getDeclaredMethod("keyButton",String.class);
    m.setAccessible(true);return (Button)m.invoke(s,key);
  }
  static void run(CommercialCalculator.Model model)throws Exception {
    CommercialCalculatorScreen s=new CommercialCalculatorScreen(new Activity(),model,()->{});
    CommercialCalculator c=s.activeEngine();
    Button disp=makeKey(s,"DISP");
    ok(disp.performLongClick(),"DISP has an actual long-click listener");
    ok(!c.isDisplaySetup(),"long press without AC cannot enter SET");
    press(s,"AC");
    ok(disp.performLongClick(),"DISP long press consumed after AC");
    ok(c.isDisplaySetup(),"UI long press enters SET");
    press(s,"▼");press(s,"DISP");press(s,"DISP");
    ok(!c.isDisplaySetup(),"two DISP commits close SET");
    ok(c.grouping()==CommercialCalculator.Grouping.B,"UI writes first grouping");
    press(s,"1");press(s,"2");press(s,"3");press(s,"4");
    ok(c.display().equals("1.234"),"UI format is visible");
    press(s,"AC");ok(disp.performLongClick(),"SET works again");
    press(s,"C");ok(!c.isDisplaySetup(),"C exits SET");
    press(s,"7");ok(c.value().intValue()==7,"normal UI key path resumes");
    press(s,"AC");for(String key:new String[]{"2","+","3","="})press(s,key);
    press(s,"▲");ok(c.reviewIndex()==c.reviewableSteps().size()-1,"manual review at last step");
    press(s,"AUTO REVIEW");
    java.lang.reflect.Field runnerField=CommercialCalculatorScreen.class.getDeclaredField("autoReviewRunner");
    runnerField.setAccessible(true);
    ((Runnable)runnerField.get(s)).run();
    ok(c.reviewIndex()==0,"AUTO REVIEW replays from first even when manual review was on last");
    press(s,"C");ok(c.reviewIndex()==-1,"C stops and exits review");
    s.shutdown();
  }
  public static void main(String[] args)throws Exception{
    run(CommercialCalculator.Model.DJ_120D);run(CommercialCalculator.Model.MJ_12D);
    System.out.println("PASS: "+count+" v4.20.3 commercial Android long-press/display UI assertions");
  }
}
