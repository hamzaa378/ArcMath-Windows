import com.novacalc.app.MainActivity;
import com.novacalc.app.math.*;
import com.novacalc.app.ui.*;
import java.lang.reflect.*;
import java.nio.file.*;
import java.nio.charset.StandardCharsets;

/** Ensure every added practical workflow is *exclusively* an Enhanced-mode capability. */
public final class V4218FourModeUsabilityTest {
    static int checks=0;
    static void ok(boolean value,String message){checks++;if(!value)throw new AssertionError(message);}
    static Object field(Object obj,String name)throws Exception{
        Field f=obj.getClass().getDeclaredField(name);f.setAccessible(true);return f.get(obj);
    }
    static void key(MainActivity app,String name)throws Exception{
        Method m=MainActivity.class.getDeclaredMethod("onKey",String.class);m.setAccessible(true);
        try{m.invoke(app,name);}catch(InvocationTargetException ex){throw new AssertionError(name,ex.getCause());}
    }
    static MainActivity start()throws Exception{
        MainActivity app=new MainActivity();
        Method m=MainActivity.class.getDeclaredMethod("onCreate",android.os.Bundle.class);
        m.setAccessible(true);m.invoke(app,(Object)null);return app;
    }
    /** Properties.store embeds a fresh wall-clock comment, so compare the
     * actual snapshot fields rather than the base64 text containing that stamp. */
    static boolean sameState(String left,String right)throws Exception{
        java.util.Properties a=new java.util.Properties(),b=new java.util.Properties();
        a.load(new java.io.ByteArrayInputStream(java.util.Base64.getDecoder().decode(left)));
        b.load(new java.io.ByteArrayInputStream(java.util.Base64.getDecoder().decode(right)));
        return a.equals(b);
    }
    static String text(String relative)throws Exception{
        return Files.readString(Paths.get(System.getProperty("arcmath.root", "."),relative),StandardCharsets.UTF_8);
    }
    public static void main(String[] args)throws Exception {
        String source=text("app/src/main/java/com/novacalc/app/MainActivity.java");
        String skin=text("app/src/main/java/com/novacalc/app/ui/CalculatorSkin.java");
        String commercial=text("app/src/main/java/com/novacalc/app/ui/CommercialCalculatorScreen.java");
        ok(source.contains("if(\"NOVACALC_QUICK_TOOLS\".equals(key))return;"),"retired physical shortcut is inert");
        ok(!skin.contains("NOVACALC_QUICK_TOOLS"),"scientific header has no extra launcher");
        ok(!skin.contains("TAP TOP FOR PRACTICAL TOOLS"),"scientific hardware title unchanged");
        ok(!commercial.contains("Everyday practical tools"),"commercial options have no extra tools");
        ok(!commercial.contains("PracticalToolsPanel"),"commercial mode never enters toolbox");
        ok(!commercial.contains("Copy calculation tape (CSV)"),"no unsupported commercial CSV action");
        ok(!commercial.contains("Copy display value"),"no unsupported commercial copy action");
        ok(!commercial.contains("button(\"Everyday\""),"no extra commercial keypad button");
        ok(source.contains("if(!enhancedProfile || calculatorProfile!=CalculatorProfile.ENHANCED)return;"),
            "runtime Enhanced-only guard remains");
        ok(source.contains("case 10:openPracticalTools();break;"),"Advanced menu exposes practical tools");
        ok(!source.contains("case 17:openPracticalTools();break;"),"shared settings do not expose tools");
        ok(source.contains("if(!enhancedProfile){\n            showKeyMenu(\"ARCMATH • DISPLAY & ACCESSIBILITY\""),
            "physical settings limited to display and accessibility");
        MainActivity app=start();
        Method open=MainActivity.class.getDeclaredMethod("openPracticalTools");open.setAccessible(true);
        for(String id:new String[]{"ES","CW"}){
            key(app,"PROFILE:"+id);
            ok(field(app,"calculatorProfile")==CalculatorProfile.fromId(id),"profile "+id);
            key(app,"7");
            String before=((StringBuilder)field(app,"expr")).toString();
            key(app,"NOVACALC_QUICK_TOOLS"); // malformed old v4.21.8 key must be harmless
            open.invoke(app); // direct reflective invocation must be guarded too
            ok(before.equals(((StringBuilder)field(app,"expr")).toString()),id+" untouched");
            ok(!((CalculatorSkin)field(app,"skin")).isAdvancedStudioHomeOpen(),id+" studio hidden");
        }
        for(String id:new String[]{"DJ-120D","MJ-12D"}){
            key(app,"PROFILE:"+id);
            CommercialCalculator engine=id.equals("DJ-120D")?
                (CommercialCalculator)field(app,"commercialDJ"):(CommercialCalculator)field(app,"commercialMJ");
            String before=engine.saveState();
            CommercialCalculatorScreen screen=(CommercialCalculatorScreen)field(app,"commercialScreen");
            ok(screen!=null,id+" independent screen");
            ok(screen.activeEngine()==engine,id+" correct engine");
            Method options=CommercialCalculatorScreen.class.getDeclaredMethod("showOptions");
            options.setAccessible(true);options.invoke(screen);
            open.invoke(app);
            ok(sameState(before,engine.saveState()),id+" unchanged by options and blocked toolbox");
            screen.shutdown();
        }
        key(app,"PROFILE:ENHANCED");
        ok(field(app,"calculatorProfile")==CalculatorProfile.ENHANCED,"Enhanced profile retained");
        open.invoke(app); // allowed on Advanced
        ok(field(app,"calculatorProfile")==CalculatorProfile.ENHANCED,"practical panel stays Advanced");
        System.out.println("PASS: "+checks+" Advanced-only practical tools + four-mode fidelity boundary assertions");
    }
}
