import com.novacalc.app.MainActivity;
import com.novacalc.app.ui.CalculatorSkin;
import com.novacalc.app.math.CalculatorProfile;
import com.novacalc.app.math.CWMath;
import java.lang.reflect.*;
import java.util.*;
import android.view.MotionEvent;

/** Production state/key/touch regression for the optional third profile. */
public final class V4183EnhancedProfileUiTest {
    private static int checks;
    private static void check(boolean b,String message){checks++;if(!b)throw new AssertionError(message);}
    private static void equal(Object a,Object b,String message){check(Objects.equals(a,b),message+": expected "+a+", got "+b);}
    private static Object field(Object o,String name)throws Exception{
        Field f=o.getClass().getDeclaredField(name);f.setAccessible(true);return f.get(o);
    }
    private static void setField(Object o,String name,Object v)throws Exception{
        Field f=o.getClass().getDeclaredField(name);f.setAccessible(true);f.set(o,v);
    }
    private static void key(MainActivity a,String k)throws Exception{
        Method m=MainActivity.class.getDeclaredMethod("onKey",String.class);m.setAccessible(true);
        try{m.invoke(a,k);}catch(InvocationTargetException e){throw new AssertionError("key="+k,e.getCause());}
    }
    private static final class Device{
        final MainActivity app=new MainActivity();
        final CalculatorSkin lcd;
        Device(String profile)throws Exception{
            Method m=MainActivity.class.getDeclaredMethod("onCreate",android.os.Bundle.class);
            m.setAccessible(true);m.invoke(app,new Object[]{null});
            lcd=(CalculatorSkin)field(app,"skin");
            keys("PROFILE:"+profile);
            if(!profile.equals("ES"))keys("APP:0");
        }
        void keys(String... k)throws Exception{for(String v:k)key(app,v);}
        String title()throws Exception{return (String)field(lcd,"menuTitle");}
        String[] menu()throws Exception{return (String[])field(lcd,"menuItems");}
        String output()throws Exception{return (String)field(app,"output");}
        String expr()throws Exception{return field(app,"expr").toString();}
        String mode()throws Exception{return (String)field(app,"mode");}
        boolean menuOpen(){return lcd.isMenuOpen();}
    }
    private static void tap(CalculatorSkin lcd,float x,float y,long elapsed){
        lcd.onTouchEvent(MotionEvent.obtain(10,10,MotionEvent.ACTION_DOWN,x,y,0));
        lcd.onTouchEvent(MotionEvent.obtain(10,10+elapsed,MotionEvent.ACTION_UP,x,y,0));
    }
    public static void main(String[] args)throws Exception{
        equal(CalculatorProfile.ES,CalculatorProfile.restore(null,false),"legacy ES preference");
        equal(CalculatorProfile.CW,CalculatorProfile.restore(null,true),"legacy CW preference");
        equal(CalculatorProfile.ENHANCED,CalculatorProfile.restore("ENHANCED",false),"third profile saved");
        check(CalculatorProfile.ENHANCED.cwLayout&&CalculatorProfile.ENHANCED.extendedFeatures,
                "enhanced inherits CW keypad and explicitly enables extras");
        check(!CalculatorProfile.CW.extendedFeatures&&!CalculatorProfile.ES.extendedFeatures,
                "physical profiles exclude enhancements");
        Device original=new Device("CW");
        original.keys("ENHANCED_TOOLS");
        check(!original.menuOpen(),"physical CW ignores enhanced-only action");
        check(!original.lcd.isEnhancedProfile(),"physical CW keeps hardware branding");
        original.keys("CATALOG","MENU_PICK:0");
        check(!Arrays.asList(original.menu()).contains("ArcMath: 10ˣ"),
                "physical CW CATALOG stays clean");
        Device enhanced=new Device("ENHANCED");
        check(enhanced.lcd.isCW()&&enhanced.lcd.isEnhancedProfile(),"third profile uses CW skin");
        check((Boolean)field(enhanced.app,"enhancedProfile"),"dispatcher tracks optional profile");
        enhanced.keys("ENHANCED_TOOLS");
        check(enhanced.menuOpen(),"enhanced launcher opens from action");
        equal("ARCMATH ADVANCED • TOOLS",enhanced.title(),"enhanced-only tools menu title");
        check(Arrays.asList(enhanced.menu()).contains("History • reopen expression"),
                "enhanced history is advertised");
        enhanced.keys("MENU_PICK:0");
        equal(13,enhanced.menu().length,"quick switch lists all original CW apps");
        enhanced.keys("MENU_PICK:7");
        equal("COMPLEX",enhanced.mode(),"quick app switch opens Complex");
        enhanced.keys("ENHANCED_TOOLS","MENU_PICK:0","MENU_PICK:0");
        equal("CALCULATE",enhanced.mode(),"quick switch returns to Calculate");
        enhanced.keys("2","+","3","EXE");
        check(enhanced.output().contains("5"),"original AST arithmetic works in enhanced profile");
        check(((List<?>)field(enhanced.app,"history")).size()==1,"enhanced history stores a calculation");
        enhanced.keys("HOME");
        equal(1,((List<?>)field(enhanced.app,"history")).size(),"HOME retains enhanced history");
        enhanced.keys("ENHANCED_TOOLS","MENU_PICK:1");
        check(enhanced.menu()[0].contains("2+3"),"enhanced history previews exact expression");
        enhanced.keys("MENU_PICK:0","MENU_PICK:1");
        check(enhanced.lcd.isInfoOpen(),"full stored answer is accessible");
        enhanced.keys("ENHANCED_TOOLS","MENU_PICK:1","MENU_PICK:0","MENU_PICK:0");
        equal("2+3",enhanced.expr(),"previous expression is restored for editing");
        enhanced.keys("ENHANCED_TOOLS","MENU_PICK:2");
        check(enhanced.lcd.isInfoOpen(),"inspector shows complete last answer");
        enhanced.keys("ENHANCED_TOOLS","MENU_PICK:3");
        check(Arrays.asList(enhanced.menu()).contains("Extended TABLE capacity"),
                "optional row capacity is discoverable in enhanced profile");
        enhanced.keys("MENU_PICK:2","MENU_PICK:3");
        equal(500,field(enhanced.app,"tableExtendedLimit"),"enhanced extended table capacity can be chosen");
        enhanced.keys("PROFILE:CW");
        check(!enhanced.lcd.isEnhancedProfile(),"switching back disables enhanced branding");
        check(!(Boolean)field(enhanced.app,"enhancedProfile"),"switching back disables enhancements");
        check(((List<?>)field(enhanced.app,"history")).isEmpty(),"cross-profile history is isolated");
        check(field(enhanced.app,"activeForm")==null&&field(enhanced.app,"activeGrid")==null,
                "profile switch discards transient editors");
        enhanced.keys("ENHANCED_TOOLS");
        check(!enhanced.menuOpen(),"enhanced launcher cannot open in physical CW");
        Device legacyEs=new Device("ES");
        legacyEs.keys("ENHANCED_TOOLS");
        check(!legacyEs.menuOpen(),"original ES stays unaffected");
        Device touch=new Device("CW");
        touch.keys("NOVACALC_SETTINGS","MENU_PICK:6");
        check(touch.lcd.isProfileChooserOpen(),"profile selector accessible after first launch");
        // Third portrait card remains the Enhanced profile in the new five-mode chooser.
        tap(touch.lcd,210,460,100);
        check(touch.lcd.isEnhancedProfile(),"touching third portrait choice selects enhanced CW");
        touch.keys("APP:0");
        tap(touch.lcd,205,37,90);
        equal("ARCMATH ADVANCED • TOOLS",touch.title(),"quick tools open from short header tap");
        Device physicalTouch=new Device("CW");
        tap(physicalTouch.lcd,205,37,90);
        check(!physicalTouch.menuOpen(),"CW short header tap does not launch extra menu");
        tap(physicalTouch.lcd,205,37,890);
        check(Arrays.asList(physicalTouch.menu()).contains("ArcMath: Power shortcuts"),
                "existing long-press app options remain available");
        Device landscape=new Device("CW");
        landscape.keys("NOVACALC_SETTINGS","MENU_PICK:6");
        setField(landscape.lcd,"wide",true); // landscape virtual layout: 900×480
        tap(landscape.lcd,450,220,90);
        check(landscape.lcd.isEnhancedProfile(),"third landscape card selects enhanced CW");
        System.out.println("PASS: "+checks+" v4.18.3 profile, enhancements, history, touch and hardware isolation assertions");
    }
}
