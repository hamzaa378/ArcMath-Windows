import com.novacalc.app.MainActivity;
import com.novacalc.app.ui.CommercialCalculatorScreen;
import com.novacalc.app.ui.CalculatorSkin;
import com.novacalc.app.math.CalculatorProfile;
import com.novacalc.app.math.CommercialCalculator;
import android.app.Activity;
import java.lang.reflect.*;
import java.util.Arrays;

/** Source-level production view and top-level launcher checks using Android stubs. */
public final class V420CommercialAndroidUiTest {
 static int checks;
 static void ok(boolean b,String message){checks++;if(!b)throw new AssertionError(message);}
 static void press(CommercialCalculatorScreen s,String key)throws Exception{
   Method m=CommercialCalculatorScreen.class.getDeclaredMethod("press",String.class);m.setAccessible(true);m.invoke(s,key);
 }
 static Object field(Object o,String name)throws Exception{
   Field f=o.getClass().getDeclaredField(name);f.setAccessible(true);return f.get(o);
 }
 static void key(MainActivity app,String key)throws Exception{
   Method m=MainActivity.class.getDeclaredMethod("onKey",String.class);m.setAccessible(true);m.invoke(app,key);
 }
 public static void main(String[] args)throws Exception{
   CommercialCalculatorScreen djScreen=new CommercialCalculatorScreen(new Activity(),CommercialCalculator.Model.DJ_120D,()->{});
   ok(djScreen.activeEngine().model()==CommercialCalculator.Model.DJ_120D,"model DJ");
   for(String key:new String[]{"4","8","0","MU","2","5","%"})press(djScreen,key);
   ok(djScreen.activeEngine().value().intValue()==640,"DJ UI MU selling price");
   press(djScreen,"MU");ok(djScreen.activeEngine().value().intValue()==160,"DJ UI MU profit");
   press(djScreen,"AC");for(String key:new String[]{"1","+","5","="})press(djScreen,key);
   press(djScreen,"AUTO REVIEW");djScreen.shutdown();
   ok(!djScreen.activeEngine().error(),"auto-review no error");
   ok(!Arrays.stream(CommercialCalculatorScreen.class.getDeclaredMethods())
        .anyMatch(m->m.getName().equals("switchModel")),"no model switching inside independent mode");
   CommercialCalculatorScreen mjScreen=new CommercialCalculatorScreen(new Activity(),CommercialCalculator.Model.MJ_12D,()->{});
   for(String key:new String[]{"9","÷","3","="})press(mjScreen,key);
   ok(mjScreen.activeEngine().value().intValue()==3,"MJ independent division");
   ok(djScreen.activeEngine().value().intValue()==6,"DJ value remains isolated from MJ");
   mjScreen.shutdown();

   MainActivity activity=new MainActivity();
   Method onCreate=MainActivity.class.getDeclaredMethod("onCreate",android.os.Bundle.class);
   onCreate.setAccessible(true);onCreate.invoke(activity,new Object[]{null});
   CalculatorSkin skin=(CalculatorSkin)field(activity,"skin");
   Method launch=MainActivity.class.getDeclaredMethod("openCommercialCalculator",CommercialCalculator.Model.class);
   launch.setAccessible(true);
   launch.invoke(activity,CommercialCalculator.Model.DJ_120D);
   ok(field(activity,"commercialScreen")==null,"scientific profile cannot open DJ directly");
   key(activity,"PROFILE:ENHANCED");
   launch.invoke(activity,CommercialCalculator.Model.MJ_12D);
   ok(field(activity,"commercialScreen")==null,"Enhanced profile cannot open commercial modes");
   key(activity,"ENHANCED_TOOLS");
   String[] tools=(String[])field(skin,"menuItems");
   ok(Arrays.stream(tools).noneMatch(s->s.contains("DJ-120D")||s.contains("MJ-12D")),
      "Enhanced tools list excludes standalone commercial modes");
   key(activity,"PROFILE:DJ-120D");
   CommercialCalculatorScreen shown=(CommercialCalculatorScreen)field(activity,"commercialScreen");
   ok(shown!=null&&shown.activeEngine().model()==CommercialCalculator.Model.DJ_120D,"DJ launches from profile chooser");
   ok(field(activity,"calculatorProfile")==CalculatorProfile.DJ_120D,"DJ profile identity maintained");
   ok(!((Boolean)field(activity,"enhancedProfile")),"DJ does not inherit Enhanced setting");
   activity.onBackPressed();
   ok(field(activity,"commercialScreen")==null&&skin.isProfileChooserOpen(),"back to five-mode chooser");
   key(activity,"PROFILE:MJ-12D");
   shown=(CommercialCalculatorScreen)field(activity,"commercialScreen");
   ok(shown!=null&&shown.activeEngine().model()==CommercialCalculator.Model.MJ_12D,"MJ launches independently");
   activity.onBackPressed();
   key(activity,"PROFILE:ES");
   ok(field(activity,"commercialScreen")==null,"ES does not acquire commercial screen");
   key(activity,"PROFILE:CW");
   ok(field(activity,"commercialScreen")==null,"CW does not acquire commercial screen");
   System.out.println("PASS: "+checks+" standalone commercial UI/profile isolation assertions");
 }
}
