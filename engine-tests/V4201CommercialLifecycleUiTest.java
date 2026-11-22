import android.os.Bundle;
import com.novacalc.app.MainActivity;
import com.novacalc.app.math.CommercialCalculator;
import com.novacalc.app.ui.CommercialCalculatorScreen;
import java.lang.reflect.*;

/** Commercial-only UI lifecycle, GO TO, model isolation and resume fixtures. */
public final class V4201CommercialLifecycleUiTest {
    static int checks;
    static void ok(boolean good,String message){checks++;if(!good)throw new AssertionError(message);}
    static Object field(Object object,String name)throws Exception{
        Field f=object.getClass().getDeclaredField(name);f.setAccessible(true);return f.get(object);
    }
    static void invoke(Object object,String name,Class<?> type,Object value)throws Exception{
        Method m=object.getClass().getDeclaredMethod(name,type);m.setAccessible(true);m.invoke(object,value);
    }
    static void press(CommercialCalculatorScreen screen,String key)throws Exception{
        invoke(screen,"press",String.class,key);
    }
    static void key(MainActivity app,String name)throws Exception{
        invoke(app,"onKey",String.class,name);
    }
    public static void main(String[] ignored)throws Exception{
        MainActivity app=new MainActivity();invoke(app,"onCreate",Bundle.class,null);
        key(app,"PROFILE:DJ-120D");
        CommercialCalculatorScreen dj=(CommercialCalculatorScreen)field(app,"commercialScreen");
        ok(dj!=null&&dj.activeEngine().model()==CommercialCalculator.Model.DJ_120D,"DJ top-level screen");
        for(String input:new String[]{"1","2","0","MU","2","5","%","="})press(dj,input);
        ok(dj.activeEngine().value().intValue()==40,"DJ UI MU profit via equals");
        press(dj,"GO TO");ok(dj.activeEngine().awaitingGoTo(),"DJ GO TO starts input");
        press(dj,"2");press(dj,"GO TO");
        ok(dj.activeEngine().reviewIndex()==1,"DJ GO TO second press reviews step");
        press(dj,"C");press(dj,"MRC");
        // Android onPause persists both model sessions, not scientific Ans.
        Method onPause=MainActivity.class.getDeclaredMethod("onPause");
        onPause.setAccessible(true);onPause.invoke(app);
        String djState=app.getPreferences(0).getString("commercialDJstate",null);
        String mjState=app.getPreferences(0).getString("commercialMJstate",null);
        ok(djState!=null&&!djState.isEmpty(),"DJ persisted on pause");
        ok(mjState!=null&&!mjState.isEmpty(),"MJ persisted independently");
        CommercialCalculator restored=new CommercialCalculator(CommercialCalculator.Model.DJ_120D);
        ok(restored.restoreState(djState),"DJ snapshot parse");
        ok(restored.value().intValue()==0,"memory recall displays zero by default");
        app.onBackPressed();
        ok(field(app,"commercialScreen")==null,"back exits commercial mode");
        key(app,"PROFILE:MJ-12D");
        CommercialCalculatorScreen mj=(CommercialCalculatorScreen)field(app,"commercialScreen");
        ok(mj!=null&&mj.activeEngine().model()==CommercialCalculator.Model.MJ_12D,"MJ top-level screen");
        for(String input:new String[]{"1","0","0","+","2","0","="})press(mj,input);
        ok(mj.activeEngine().value().intValue()==120,"MJ independent amount");
        press(mj,"GO TO");ok(!mj.activeEngine().awaitingGoTo(),"MJ rejects DJ-only key");
        ok(dj.activeEngine().grandTotal().intValue()==160,"DJ GT unchanged by MJ");
        mj.shutdown();dj.shutdown();
        System.out.println("PASS: "+checks+" commercial Android lifecycle/GO TO/isolation assertions");
    }
}
