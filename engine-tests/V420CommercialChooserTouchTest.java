import com.novacalc.app.MainActivity;
import com.novacalc.app.ui.CalculatorSkin;
import com.novacalc.app.ui.CommercialCalculatorScreen;
import com.novacalc.app.math.CalculatorProfile;
import android.view.MotionEvent;
import java.lang.reflect.*;

/** Portrait and landscape five-profile chooser touch regression. */
public final class V420CommercialChooserTouchTest {
 static int checks;
 static void ok(boolean b,String msg){checks++;if(!b)throw new AssertionError(msg);}
 static Object get(Object obj,String n)throws Exception {Field f=obj.getClass().getDeclaredField(n);f.setAccessible(true);return f.get(obj);}
 static void set(Object obj,String n,Object v)throws Exception {Field f=obj.getClass().getDeclaredField(n);f.setAccessible(true);f.set(obj,v);}
 static void key(MainActivity a,String key)throws Exception{Method m=MainActivity.class.getDeclaredMethod("onKey",String.class);m.setAccessible(true);m.invoke(a,key);}
 static MainActivity start()throws Exception{MainActivity a=new MainActivity();Method m=MainActivity.class.getDeclaredMethod("onCreate",android.os.Bundle.class);m.setAccessible(true);m.invoke(a,new Object[]{null});return a;}
 static void tap(CalculatorSkin s,float x,float y){s.onTouchEvent(MotionEvent.obtain(10,10,MotionEvent.ACTION_DOWN,x,y,0));s.onTouchEvent(MotionEvent.obtain(10,80,MotionEvent.ACTION_UP,x,y,0));}
 static void checkProfile(MainActivity a,CalculatorProfile profile,String message)throws Exception{
   ok(get(a,"calculatorProfile")==profile,message+" profile");
   CommercialCalculatorScreen screen=(CommercialCalculatorScreen)get(a,"commercialScreen");
   ok(profile.isCommercial()==(screen!=null),message+" UI isolation");
 }
 public static void main(String[] args)throws Exception{
   ok(CalculatorProfile.values().length==5,"exactly five independent top-level modes");
   ok(CalculatorProfile.fromId("DJ-120D")==CalculatorProfile.DJ_120D,"DJ preference restore");
   ok(CalculatorProfile.fromId("MJ-12D")==CalculatorProfile.MJ_12D,"MJ preference restore");
   MainActivity portrait=start();CalculatorSkin s=(CalculatorSkin)get(portrait,"skin");
   float top=875*.265f,h=875*.105f,g=875*.016f;
   CalculatorProfile[] expected={CalculatorProfile.ES,CalculatorProfile.CW,CalculatorProfile.ENHANCED,CalculatorProfile.DJ_120D,CalculatorProfile.MJ_12D};
   for(int i=0;i<5;i++){
      if(!s.isProfileChooserOpen())key(portrait,"NOVACALC_SETTINGS");
      if(!s.isProfileChooserOpen()){Method m=MainActivity.class.getDeclaredMethod("selectStyle");m.setAccessible(true);m.invoke(portrait);}
      tap(s,210,top+i*(h+g)+h/2);
      checkProfile(portrait,expected[i],"portrait choice "+i);
      if(expected[i].isCommercial()){
        portrait.onBackPressed();ok(s.isProfileChooserOpen(),"commercial exit returns to chooser");
      }
   }
   MainActivity landscape=start();CalculatorSkin wide=(CalculatorSkin)get(landscape,"skin");
   set(wide,"wide",true);
   float margin=14f,gap=10f,cell=(900-2*margin-4*gap)/5f;
   for(int i=0;i<5;i++){
      key(landscape,"PROFILE:ES");
      Method m=MainActivity.class.getDeclaredMethod("selectStyle");m.setAccessible(true);m.invoke(landscape);
      tap(wide,margin+i*(cell+gap)+cell/2,480*.55f);
      checkProfile(landscape,expected[i],"landscape choice "+i);
      if(expected[i].isCommercial())landscape.onBackPressed();
   }
   System.out.println("PASS: "+checks+" five-profile portrait/landscape touch checks");
 }
}
