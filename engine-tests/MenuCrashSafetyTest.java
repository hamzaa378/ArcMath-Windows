import com.novacalc.app.MainActivity;
import com.novacalc.app.ui.CalculatorSkin;
import com.novacalc.app.math.*;
import java.io.*;
import java.lang.reflect.*;
import java.util.*;

/** Deterministic source-level crash probes for *production* Android key dispatcher.
 * Distinguishes normal Math ERROR from uncaught navigation exceptions.
 * Does not replace device/emulator testing.
 */
public final class MenuCrashSafetyTest {
    static int checks=0;
    static void yes(boolean value,String reason){checks++;if(!value)throw new AssertionError(reason);}
    static Object invoke(Object target,String method,Class<?>[] types,Object... args)throws Exception{
        Method m=target.getClass().getDeclaredMethod(method,types);m.setAccessible(true);
        try{return m.invoke(target,args);}catch(InvocationTargetException ex){
            throw new AssertionError("Uncaught exception in "+method,ex.getCause());
        }
    }
    static Object field(Object o,String name)throws Exception{
        Field f=o.getClass().getDeclaredField(name);f.setAccessible(true);return f.get(o);
    }
    static final class Device{
        final MainActivity activity=new MainActivity();
        final CalculatorSkin screen;
        Device(String profile)throws Exception{
            invoke(activity,"onCreate",new Class<?>[]{android.os.Bundle.class},(Object)null);
            screen=(CalculatorSkin)field(activity,"skin");
            key("PROFILE:"+profile);
        }
        void key(String key)throws Exception{invoke(activity,"onKey",new Class<?>[]{String.class},key);}
        void app(int index)throws Exception{key("HOME");key("APP:"+index);}
        String mode()throws Exception{return (String)field(activity,"mode");}
        String output()throws Exception{return (String)field(activity,"output");}
    }
    public static void main(String[] args)throws Exception{
        // Keep stderr from valid navigation distinct from intentional malformed events.
        PrintStream original=System.err;
        ByteArrayOutputStream captured=new ByteArrayOutputStream();
        System.setErr(new PrintStream(captured,true,"UTF-8"));
        try{
            for(String profile:new String[]{"ES","CW"}){
                Device d=new Device(profile);
                if(profile.equals("ES")){
                    for(int i=0;i<8;i++){
                        d.key("MODE");d.key(Integer.toString(i+1));
                        yes(!d.mode().isEmpty(),"ES mode "+i);
                        for(String k:new String[]{"CATALOG","BACK","TOOLS","BACK","AC","2","+","2","=","AC"})d.key(k);
                    }
                    continue;
                }
                String[] names={"CALCULATE","STATISTICS","DISTRIBUTION","SPREADSHEET",
                        "TABLE","EQUATION","INEQUALITY","COMPLEX","BASE-N","MATRIX",
                        "VECTOR","RATIO","MATH BOX"};
                for(int i=0;i<13;i++){
                    d.app(i);
                    yes(names[i].equals(d.mode()),profile+" app "+names[i]);
                    // Simulate touch and hardware input across menu backstacks,
                    // not merely direct calculation. Each app is entered afresh.
                    String[] actions={"TOOLS","BACK","CATALOG","BACK", "SETTINGS","BACK",
                            "MENU_PICK:0","BACK","UP","DOWN","LEFT","RIGHT",
                            "EXE","BACK","AC","0","=","BACK"};
                    for(String k:actions)d.key(k);
                    // Revisit with a deterministic sequence of 45 press/release events.
                    d.app(i);
                    Random rng=new Random(4800+i+(profile.equals("CW")?0:12345));
                    String[] keys={"UP","DOWN","LEFT","RIGHT","BACK","AC","EXE","OK",
                            "CATALOG","TOOLS","SETTINGS","MENU_PICK:0","MENU_PICK:1",
                            "0","1","2","3","+","−","DEL","=","FUNCTION","VARIABLE"};
                    for(int j=0;j<45;j++)d.key(keys[rng.nextInt(keys.length)]);
                }
            }
            // Advanced has its own Studio home (not the physical CW APP menu).
            // Probe Studio Labs, Graph and native workspace instead of falsely
            // asserting that all 13 CW physical apps launch from its HOME.
            Device advanced=new Device("ENHANCED");
            for(String action:new String[]{"ADV_TOOLS","ADV_GRAPH","GRAPH_OPTIONS", "BACK",
                    "HOME","ADV_SCIENTIFIC","BACK","ADV_DATA","BACK","ADV_TOOLS"})
                advanced.key(action);
            yes(!advanced.mode().isEmpty(),"Advanced Studio remains recoverable");
            Device base=new Device("CW");base.app(8);
            yes(base.mode().equals("BASE-N"),"CW Base-N launched");
            for(String k:new String[]{"0","÷","0","EXE"})base.key(k);
            yes(Boolean.TRUE.equals(field(base.activity,"error")),
                    "Base-N division by zero displays calculator error rather than throwing");
            base.key("AC");
            for(String k:new String[]{"2","1","4","7","4","8","3","6","4","7","+","1","EXE"})base.key(k);
            yes(Boolean.TRUE.equals(field(base.activity,"error")),
                    "Base-N signed overflow displays calculator error rather than throwing");
            base.key("AC");base.key("FORMAT");base.key("2");base.key("AC");
            base.key("CATALOG");base.key("MENU_PICK:2");base.key("MENU_PICK:0");base.key("BACK");
            Device esBase=new Device("ES");esBase.key("MODE");esBase.key("4");
            yes(esBase.mode().equals("BASE-N"),"ES Base-N launched");
            for(String k:new String[]{"xʸ","F","F","F","F","F","F","F","F","EXE","log","AC","1","EXE"})esBase.key(k);
            yes(!esBase.mode().isEmpty(),"ES binary conversion after hex overflow remains operable");
            System.err.flush();
            String log=captured.toString("UTF-8");
            yes(!log.contains("NovaCalc input recovery"),"Ordinary menu exploration triggered fallback: "+log.substring(0,Math.min(400,log.length())));
            // Malformed synthetic callbacks must never raise an exception, and
            // must display a dismissible error instead of destroying activity.
            Device stale=new Device("CW");stale.app(0);
            stale.key("APP:99999999999999999999999999");
            yes(stale.screen.isInfoOpen(),"Malformed app touch opens recoverable error");
            stale.key("BACK");yes(!stale.screen.isInfoOpen(),"Dismiss error with BACK");
            stale.key("MENU_PICK:not-an-int");
            yes(stale.screen.isInfoOpen(),"Malformed menu touch cannot crash");
            stale.key("BACK");stale.key("AC");
            yes(stale.mode().equals("CALCULATE"),"normal workflow resumes after error");
        }finally{System.setErr(original);}
        System.out.println("PASS: "+checks+" menu crash probes plus 3-profile/13-app deterministic key walks");
    }
}
