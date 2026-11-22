import com.novacalc.app.MainActivity;
import com.novacalc.app.ui.CalculatorSkin;
import java.lang.reflect.*;
import java.util.*;

/** Production MainActivity key-handler regression under Android API stubs. */
public final class V35PhysicalUiTest {
    private static final Method START,KEY;
    private static final Field SKIN,EXPR,CURSOR,CONTRAST,OVERWRITE;
    private static int checks;
    static{
        try{
            START=MainActivity.class.getDeclaredMethod("onCreate",android.os.Bundle.class);
            START.setAccessible(true);
            KEY=MainActivity.class.getDeclaredMethod("onKey",String.class);KEY.setAccessible(true);
            SKIN=field("skin");EXPR=field("expr");CURSOR=field("cursor");
            CONTRAST=field("displayContrast");OVERWRITE=field("overwrite");
        }catch(Exception ex){throw new ExceptionInInitializerError(ex);}
    }
    private static Field field(String name)throws Exception{Field f=MainActivity.class.getDeclaredField(name);f.setAccessible(true);return f;}
    private static void yes(boolean b,String label){checks++;if(!b)throw new AssertionError(label);}
    private static void eq(Object expected,Object got,String label){checks++;if(!Objects.equals(expected,got))throw new AssertionError(label+" expected "+expected+" got "+got);}
    static class Session{
        final MainActivity a=new MainActivity();
        Session(String... keys)throws Exception{START.invoke(a,new Object[]{null});for(String k:keys)key(k);}
        void key(String k)throws Exception{
            try{KEY.invoke(a,k);}catch(InvocationTargetException x){throw new AssertionError("key "+k,x.getCause());}
        }
        String input()throws Exception{return EXPR.get(a).toString();}
        int caret()throws Exception{return CURSOR.getInt(a);}
        int contrast()throws Exception{return CONTRAST.getInt(a);}
        boolean overwrite()throws Exception{return OVERWRITE.getBoolean(a);}
        CalculatorSkin skin()throws Exception{return (CalculatorSkin)SKIN.get(a);}
        void menu(String name)throws Exception{
            Field f=CalculatorSkin.class.getDeclaredField("menuTitle");f.setAccessible(true);
            eq(name,f.get(skin()),"menu heading");
        }
    }
    public static void main(String[] args)throws Exception{
        Session s=new Session("PROFILE:CW","APP:0");
        s.key("1");s.key("2");eq("12",s.input(),"Calculate entry");
        s.key("TOOLS");s.menu("CALCULATE • TOOLS");
        s.key("MENU_PICK:0");eq("1",s.input(),"TOOLS Undo restores previous character");
        s.key("TOOLS");s.key("MENU_PICK:0");eq("12",s.input(),"same TOOLS Undo entry redoes undone key");
        s.key("SHIFT");s.key("×");eq("12",s.input(),"unprinted SHIFT action cannot insert times");
        s.key("AC");s.key("3");s.key("SHIFT");s.key("DEL");
        yes(!s.overwrite(),"MathI INS does not select overwrite mode");
        s.key("√");eq("sqrt(3)",s.input(),"physical MathI INS captures prior argument");
        Session t=new Session("PROFILE:CW","APP:0","SHIFT","a b/c");
        eq("mixed(,,)",t.input(),"SHIFT fraction opens mixed template");
        t.key("SHIFT");t.key("RIGHT");eq(t.input().length(),t.caret(),"SHIFT RIGHT exits entire mixed template");
        t.key("LEFT"); // return to boundary, then use direct MathIO slot logic in engine test
        Session linear=new Session("PROFILE:CW","APP:0","SETTINGS",
            "MENU_PICK:0","MENU_PICK:0","MENU_PICK:2","BACK","BACK");
        linear.key("1");linear.key("2");linear.key("LEFT");
        linear.key("SHIFT");linear.key("DEL");
        yes(linear.overwrite(),"LineI SHIFT DEL switches into overwrite mode");
        linear.key("9");eq("19",linear.input(),"LineI overwrite replaces current digit");
        Session c=new Session("PROFILE:CW","APP:0","SETTINGS","MENU_PICK:1","MENU_PICK:0");
        int before=c.contrast();
        c.key("RIGHT");eq(Math.min(10,before+1),c.contrast(),"RIGHT adjusts LCD contrast");
        c.key("LEFT");eq(before,c.contrast(),"LEFT adjusts LCD contrast");
        c.key("RIGHT");c.key("BACK");eq(before,c.contrast(),"BACK cancels contrast change");
        c.menu("System Settings");
        c.key("MENU_PICK:0");c.key("RIGHT");c.key("EXE");
        eq(Math.min(10,before+1),c.contrast(),"EXE accepts contrast change");
        c.menu("System Settings");
        System.out.println("PASS: "+checks+" v3.5 production key-dispatcher and contrast checks");
    }
}
