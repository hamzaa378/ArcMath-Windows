import com.novacalc.app.math.CommercialCalculator;
import com.novacalc.app.ui.CommercialCalculatorScreen;
import android.app.Activity;
import java.lang.reflect.*;

/** Source-level Android view boundary for manual review vs incomplete input. */
public final class V4202CommercialReviewUiTest {
 static int n;
 static void ok(boolean b,String msg){n++;if(!b)throw new AssertionError(msg);}
 static Object field(Object o,String name)throws Exception{Field f=o.getClass().getDeclaredField(name);f.setAccessible(true);return f.get(o);}
 static void call(Object o,String name,Class<?> type,Object argument)throws Exception{
   Method m=o.getClass().getDeclaredMethod(name,type);m.setAccessible(true);m.invoke(o,argument);
 }
 static void run(CommercialCalculator.Model model)throws Exception{
   CommercialCalculatorScreen s=new CommercialCalculatorScreen(new Activity(),model,()->{});
   CommercialCalculator e=s.activeEngine();
   call(s,"press",String.class,"1");call(s,"press",String.class,"+");call(s,"press",String.class,"2");
   call(s,"press",String.class,"AUTO REVIEW");
   ok(!((Boolean)field(s,"autoReviewRunning")),"no premature AUTO REVIEW for "+model);
   call(s,"press",String.class,"=");
   ok(e.canReview(),"completed result reviewable");
   call(s,"press",String.class,"AUTO REVIEW");
   ok(((Boolean)field(s,"autoReviewRunning")),"AUTO REVIEW starts after result");
   s.shutdown();ok(!((Boolean)field(s,"autoReviewRunning")),"review cancels on shutdown");
   Method confirm=CommercialCalculatorScreen.class.getDeclaredMethod("confirmRearReset");
   confirm.setAccessible(true);confirm.invoke(s);
   ok(e.value().intValue()==3,"confirmation alone must NOT clear data");
   e.resetRearMemoryButton();
   ok(e.value().intValue()==0&&!e.canReview(),"manual rear-clear engine on screen instance");
   ok(confirm!=null,"confirmation interface exists");
 }
 public static void main(String[] args)throws Exception{
   run(CommercialCalculator.Model.DJ_120D);run(CommercialCalculator.Model.MJ_12D);
   System.out.println("PASS: "+n+" v4.20.2 commercial Android review/reset UI assertions");
 }
}
