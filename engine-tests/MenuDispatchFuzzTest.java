import com.novacalc.app.MainActivity;
import com.novacalc.app.ui.CalculatorSkin;
import java.lang.reflect.*;
import java.util.*;

/** Internal developer test. Calls the raw dispatcher to expose defects that
 * the production crash boundary would otherwise safely turn into an LCD error.
 */
public final class MenuDispatchFuzzTest {
    static Object invoke(MainActivity a,String name,String key) throws Exception {
        Method m=a.getClass().getDeclaredMethod(name,String.class);m.setAccessible(true);
        try{return m.invoke(a,key);}catch(InvocationTargetException e){
            throw new AssertionError(name+" key="+key,e.getCause());
        }
    }
    static MainActivity boot(String profile)throws Exception{
        MainActivity a=new MainActivity();Method m=a.getClass().getDeclaredMethod("onCreate",android.os.Bundle.class);
        m.setAccessible(true);m.invoke(a,(Object)null);invoke(a,"onKey","PROFILE:"+profile);return a;
    }
    static void play(MainActivity a,String key)throws Exception{invoke(a,"dispatchKey",key);}
    static final String[] KEYS={"0","1","2","3","4","5","6","7","8","9","+","−","×","÷","(-)",
        ".","(",")","=","EXE","OK","AC","DEL","ON","UP","DOWN","LEFT","RIGHT","BACK",
        "CATALOG","TOOLS","FUNCTION","VARIABLE","SETTINGS","FORMAT","SHIFT","ALPHA","MODE",
        "sin","cos","tan","log","ln","√","x²","xʸ","x⁻¹","Ans","π","a b/c","S⇔D"};
    public static void main(String[] args)throws Exception{
        int n=0;
        for(String profile:new String[]{"CW","ENHANCED"}){
            for(int app=0;app<13;app++){
                for(int seed=0;seed<3;seed++){
                    MainActivity a=boot(profile);
                    invoke(a,"onKey","APP:"+app);
                    Random r=new Random(70001L+app*123+seed*1029+profile.length());
                    List<String> trace=new ArrayList<>();
                    for(int t=0;t<120;t++){
                        String key=KEYS[r.nextInt(KEYS.length)];
                        // real menu taps are only sent if the menu is on screen
                        if(t%9==0){
                            Field f=a.getClass().getDeclaredField("skin");f.setAccessible(true);
                            CalculatorSkin skin=(CalculatorSkin)f.get(a);
                            if(skin.isMenuOpen())key="MENU_PICK:"+r.nextInt(5);
                        }
                        trace.add(key);
                        try{play(a,key);}catch(AssertionError e){
                            System.err.println("RAW DISPATCH FAILURE: "+profile+" app="+app+" seed="+seed+" key="+key);
                            System.err.println("Recent: "+trace.subList(Math.max(0,trace.size()-20),trace.size()));
                            throw e;
                        }
                        n++;
                    }
                }
            }
        }
        for(int mode=1;mode<=8;mode++){
            MainActivity a=boot("ES");
            invoke(a,"onKey","MODE");invoke(a,"onKey",Integer.toString(mode));
            Random r=new Random(8024L+mode);
            for(int t=0;t<200;t++){
                String key=KEYS[r.nextInt(KEYS.length)];
                try{play(a,key);}catch(AssertionError e){
                    System.err.println("RAW DISPATCH FAILURE: ES mode="+mode+" step="+t+" key="+key);throw e;
                }
                n++;
            }
        }
        System.out.println("PASS: "+n+" raw production-dispatch random actions without uncaught runtime exceptions");
    }
}
