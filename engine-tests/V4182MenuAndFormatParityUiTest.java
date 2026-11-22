import com.novacalc.app.MainActivity;
import com.novacalc.app.ui.CalculatorSkin;
import com.novacalc.app.math.*;
import java.lang.reflect.*;
import java.util.*;
import android.view.MotionEvent;

/** v4.18.2 production dispatcher + pure Java physical menu policies. */
public final class V4182MenuAndFormatParityUiTest {
    private static int checks;
    private static void check(boolean ok,String message){checks++;if(!ok)throw new AssertionError(message);}
    private static void eq(Object expected,Object got,String message){check(Objects.equals(expected,got),message+": expected="+expected+" got="+got);}
    private static Object value(Object o,String name)throws Exception{
        Field f=o.getClass().getDeclaredField(name);f.setAccessible(true);return f.get(o);
    }
    private static void press(MainActivity a,String key)throws Exception{
        Method m=MainActivity.class.getDeclaredMethod("onKey",String.class);m.setAccessible(true);
        try{m.invoke(a,key);}catch(InvocationTargetException e){throw new AssertionError("key="+key,e.getCause());}
    }
    static class Device{
        MainActivity app=new MainActivity();CalculatorSkin lcd;
        Device(String model)throws Exception{
            Method m=MainActivity.class.getDeclaredMethod("onCreate",android.os.Bundle.class);
            m.setAccessible(true);m.invoke(app,new Object[]{null});
            lcd=(CalculatorSkin)value(app,"skin");
            keys("PROFILE:"+model);
            if(model.equals("CW"))keys("APP:0");
        }
        void keys(String... items)throws Exception{for(String s:items)press(app,s);}
        String[] items()throws Exception{return (String[])value(lcd,"menuItems");}
        String title()throws Exception{return (String)value(lcd,"menuTitle");}
        boolean ready()throws Exception{return (Boolean)value(app,"formatResultReady");}
    }
    static boolean has(String[] items,String label){return Arrays.asList(items).contains(label);}
    public static void main(String[] args)throws Exception{
        int[] fractions=CwFormatMenu.actions(Complex.real(1.5),false);
        String[] f=CwFormatMenu.labels(fractions);
        check(has(f,"Decimal")&&has(f,"Improper Fraction")&&has(f,"Mixed Fraction"),"fraction result conversion menu");
        check(!has(f,"Prime Factor")&&!has(f,"Polar Coord"),"invalid conversion choices filtered");
        String[] prime=CwFormatMenu.labels(CwFormatMenu.actions(Complex.real(60),false));
        check(has(prime,"Prime Factor")&&!has(prime,"Mixed Fraction"),"integer conversion menu");
        String[] complex=CwFormatMenu.labels(CwFormatMenu.actions(new Complex(3,4),true));
        check(has(complex,"Polar Coord")&&has(complex,"Rectangular Coord"),"complex conversion choices");
        check(!has(complex,"Prime Factor"),"complex number cannot prime factor");
        eq(0,CwFormatMenu.actions(new Complex(Double.NaN,0),true).length,"nonfinite result has no format choices");
        eq(3,PhysicalMenus.CW_SYSTEM.length,"physical system settings has exactly documented three entries");
        Device cw=new Device("CW");
        cw.keys("FORMAT");check(!cw.lcd.isMenuOpen(),"FORMAT does not appear on initial Calculate screen");
        cw.keys("1","÷","2","EXE");check(cw.ready(),"successful AST calculation enables FORMAT");
        cw.keys("FORMAT");
        check(cw.lcd.isMenuOpen(),"FORMAT menu opens after a result");
        check(has(cw.items(),"Mixed Fraction"),"half result offers mixed-fraction conversion");
        check(!has(cw.items(),"Prime Factor"),"half result does not offer prime factors");
        cw.keys("AC","9");check(!cw.ready(),"editing a new calculation clears FORMAT eligibility");
        Device catalog=new Device("CW");
        catalog.keys("CATALOG","MENU_PICK:0");
        check(!has(catalog.items(),"ArcMath: 10ˣ")&&!has(catalog.items(),"ArcMath: eˣ"),
            "physical CATALOG excludes NovaCalc-only power shortcuts");
        Device tools=new Device("CW");tools.keys("TOOLS");
        check(!has(tools.items(),"ArcMath extensions"),"physical Calculate TOOLS has no NovaCalc-only submenu");
        tools.keys("AC","NOVACALC_SETTINGS");
        check(has(tools.items(),"ArcMath: CALC/Graph extras"),"extensions accessible outside physical TOOLS");
        check(has(tools.items(),"ArcMath: Power shortcuts"),"nonphysical powers retained");
        // Long press is outside physical keycaps: keeps extras accessible
        // without changing the original CATALOG/TOOLS/SETTINGS rows.
        Device touch=new Device("CW");
        touch.lcd.onTouchEvent(MotionEvent.obtain(10,10,MotionEvent.ACTION_DOWN,205,37,0));
        touch.lcd.onTouchEvent(MotionEvent.obtain(10,900,MotionEvent.ACTION_UP,205,37,0));
        check(has(touch.items(),"ArcMath: Power shortcuts"),"long-press header opens independent app settings");
        Device cwSettings=new Device("CW");
        cwSettings.keys("SETTINGS","MENU_PICK:1");
        eq("System Settings",cwSettings.title(),"system settings hierarchy");
        eq(3,cwSettings.items().length,"no extra fourth hardware system item");
        Device sheet=new Device("CW");sheet.keys("HOME","APP:3","TOOLS");
        eq(10,sheet.items().length,"physical Spreadsheet TOOLS includes ten built-in operations");
        check(!has(sheet.items(),"ArcMath: Spreadsheet help"),"Spreadsheet help not in physical TOOLS");
        Device es=new Device("ES");es.keys("SHIFT","MODE");
        eq(8,es.items().length,"physical ES SETUP excludes NovaCalc option");
        es.keys("AC","NOVACALC_SETTINGS");
        check(has(es.items(),"ES extra preferences"),"ES extras still available in app-only options");
        System.out.println("PASS: "+checks+" v4.18.2 FORMAT, contextual menus and extension-isolation assertions");
    }
}
