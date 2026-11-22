import com.novacalc.app.MainActivity;
import com.novacalc.app.ui.CalculatorSkin;
import com.novacalc.app.math.*;
import java.lang.reflect.*;
import java.util.*;

/** v4.15 original fx-991CW workflow tests, production MainActivity dispatch. */
public final class V415ContextMenusMathBoxUiTest {
    static int checks;
    static void ok(boolean condition,String why){checks++;if(!condition)throw new AssertionError(why);}
    static void eq(Object expected,Object actual,String why){ok(Objects.equals(expected,actual),why+" expected="+expected+" actual="+actual);}
    static Object get(Object object,String member)throws Exception{
        Field f=object.getClass().getDeclaredField(member);f.setAccessible(true);return f.get(object);
    }
    static Object call(Object object,String method,Class<?>[] parameters,Object... values)throws Exception{
        Method m=object.getClass().getDeclaredMethod(method,parameters);m.setAccessible(true);return m.invoke(object,values);
    }
    static final class Device {
        final MainActivity app=new MainActivity();final CalculatorSkin lcd;
        Device(int appNumber)throws Exception{
            call(app,"onCreate",new Class<?>[]{android.os.Bundle.class},new Object[]{null});
            lcd=(CalculatorSkin)get(app,"skin");key("PROFILE:CW","APP:"+appNumber);
        }
        void key(String...keys)throws Exception{
            for(String key:keys)try{call(app,"onKey",new Class<?>[]{String.class},key);}
                catch(InvocationTargetException error){throw new AssertionError("key "+key,error.getCause());}
        }
        String[] menu()throws Exception{return (String[])get(lcd,"menuItems");}
        String title()throws Exception{return (String)get(lcd,"menuTitle");}
        StatisticsTable stats()throws Exception{return (StatisticsTable)get(app,"statTable");}
        DistributionList distribution()throws Exception{return (DistributionList)get(app,"activeDistribution");}
        @SuppressWarnings("unchecked") double variable(String name)throws Exception{
            return ((Map<String,Complex>)get(app,"vars")).get(name).re;
        }
        boolean isMenu(){return lcd.isMenuOpen();}
    }
    public static void main(String[] args)throws Exception{
        Device dist=new Device(2);
        eq(7,dist.menu().length,"all seven original CW Distribution types available");
        dist.key("MENU_PICK:0","MENU_PICK:0");
        ok(dist.lcd.isDistributionOpen(),"Binomial PD List opens table");
        dist.key("2","EXE","3","EXE","TOOLS");
        eq(Arrays.asList("Edit"),Arrays.asList(dist.menu()),"Distribution TOOLS has Edit only");
        dist.key("MENU_PICK:0");
        eq(Arrays.asList("Insert Row","Delete All"),Arrays.asList(dist.menu()),"nested Distribution Edit menu");
        dist.key("BACK");
        eq("DISTRIBUTION • TOOLS",dist.title(),"BACK returns to parent TOOLS");
        dist.key("BACK","DIST_PICK:0","CATALOG");
        eq("A=",dist.menu()[0],"Distribution Catalog starts with variable A=");
        eq("z=",dist.menu()[8],"last CW variable present");
        dist.key("MENU_PICK:1");
        eq(Arrays.asList("Store"),Arrays.asList(dist.menu()),"variable B= submenu exposes Store");
        dist.key("MENU_PICK:0");
        eq(2d,dist.variable("b"),"Store uses selected distribution x not Ans");
        dist.key("TOOLS","MENU_PICK:0","MENU_PICK:0");
        eq("0",dist.distribution().inputAt(0),"Insert Row creates physical zero x value");
        eq("2",dist.distribution().inputAt(1),"Insert Row shifts observation");
        dist.key("TOOLS","MENU_PICK:0","MENU_PICK:1");
        eq(0,dist.distribution().dataRows(),"Delete All clears distribution x inputs");
        eq(1,dist.distribution().rows(),"Delete All preserves editable blank first row");

        // Calculated Distribution P cells are selectable independently of x.
        Device probability=new Device(2);
        probability.key("MENU_PICK:0","MENU_PICK:0","2","EXE");
        probability.distribution().calculateBinomial(5,0.5,new DisplayFormat());
        probability.key("DIST_PICK:0:1");
        eq(1,probability.distribution().column(),"right probability column selected");
        probability.key("CATALOG","MENU_PICK:0","MENU_PICK:0");
        eq(0.3125,probability.variable("a"),"selected P stored instead of selected x");
        probability.key("LEFT");
        eq(0,probability.distribution().column(),"LEFT returns to x column");
        probability.key("CATALOG","MENU_PICK:1","MENU_PICK:0");
        eq(2d,probability.variable("b"),"selected x stores separately from P");
        probability.key("RIGHT");
        probability.distribution().insertRow();
        eq(0,probability.distribution().column(),"edited Distribution list resets P selection");

        Device stat=new Device(1);
        stat.key("MENU_PICK:0","7","EXE","9","EXE","STAT_PICK:0:0","CATALOG");
        eq("A=",stat.menu()[0],"STAT Catalog has context-specific A= path");
        eq("z=",stat.menu()[8],"STAT Catalog covers all nine CW variables");
        stat.key("MENU_PICK:0","MENU_PICK:0");
        eq(7d,stat.variable("a"),"STAT selected observation stored in A");
        stat.key("STAT_PICK:1:0","CATALOG","MENU_PICK:8","MENU_PICK:0");
        eq(9d,stat.variable("z"),"STAT selection respected after moving cursor");
        stat.key("STAT_PICK:2:0","CATALOG","MENU_PICK:0","MENU_PICK:0");
        eq(7d,stat.variable("a"),"blank STAT cell is not stored over previous memory");

        Device box=new Device(12);
        eq(Arrays.asList("Dice Roll","Coin Toss"),Arrays.asList(box.menu()),
            "physical fx-991CW Math Box has two simulation choices, no other-model menus");
        box.key("MENU_PICK:0");
        eq(4,box.menu().length,"Dice parameter screen contains four rows");
        eq("Dice  2",box.menu()[0],"Dice number shown as selected setting");
        eq("Attempts  20",box.menu()[1],"Attempts shown on LCD");
        eq("Same Result  Off",box.menu()[2],"Same Result defaults off");
        eq("Execute",box.menu()[3],"execute is a selectable row");
        box.key("MENU_PICK:0");
        eq(3,box.menu().length,"Dice selection offers 1,2,3");
        box.key("MENU_PICK:2");
        eq("Dice  3",box.menu()[0],"Dice count is remembered on return");
        box.key("MENU_PICK:2");
        eq(Arrays.asList("Off","#1","#2","#3"),Arrays.asList(box.menu()),"Same Result matches physical four choices");
        box.key("MENU_PICK:1");
        eq("Same Result  #1",box.menu()[2],"Same Result choice retained");
        box.key("MENU_PICK:3");
        eq(Arrays.asList("List","Relative Freq"),Arrays.asList(box.menu()),
            "result type shows exactly List and Relative Freq");
        box.key("MENU_PICK:0");
        ok(box.lcd.isMathBoxOpen(),"Math Box List result opens");
        box.key("BACK");
        eq("RESULT TYPE",box.title(),"BACK from result restores Result Type");
        box.key("BACK");
        eq("Dice Roll",box.title(),"BACK from Result Type restores parameters");
        eq("Same Result  #1",box.menu()[2],"same-result setting retained after BACK");
        CWMath.Simulation s1=CWMath.simulate(true,2,60,new Random(0x991C001L));
        CWMath.Simulation s2=CWMath.simulate(true,2,60,new Random(0x991C001L));
        ok(Arrays.deepEquals(s1.outcomes,s2.outcomes),"Same Result seed repeats exactly");
        int[] counts=s1.frequency(false);int sum=0;for(int n:counts)sum+=n;
        eq(60,sum,"simulated result frequency sums to trial count");
        // The two-dice Relative Freq menu has a second Sum/Difference level;
        // selected Rel Fr values can be stored without changing trial data.
        Device freqBox=new Device(12);
        freqBox.key("MENU_PICK:0","MENU_PICK:3","MENU_PICK:1");
        eq(Arrays.asList("Sum","Difference"),Arrays.asList(freqBox.menu()),
            "two-dice Relative Freq opens original Sum/Difference submenu");
        freqBox.key("MENU_PICK:1");
        ok(freqBox.lcd.isMathBoxOpen(),"difference frequency table shown");
        freqBox.key("MATHBOX_PICK:2:2");
        double fraction=freqBox.lcd.selectedMathBoxRelativeFrequency();
        ok(fraction>=0&&fraction<=1,"selected Rel Fr is a valid frequency fraction");
        freqBox.key("CATALOG","MENU_PICK:0","MENU_PICK:0");
        eq(fraction,freqBox.variable("a"),"Math Box stores selected Rel Fr cell to A");
        freqBox.key("BACK");
        eq("RESULT TYPE",freqBox.title(),"Math Box BACK restores Result Type from frequency table");
        freqBox.key("MENU_PICK:1");
        eq(Arrays.asList("Sum","Difference"),Arrays.asList(freqBox.menu()),
            "can revisit frequency submenus without rerolling");
        freqBox.key("BACK");
        eq("RESULT TYPE",freqBox.title(),"BACK from frequency choice restores Result Type");

        Device coin=new Device(12);
        coin.key("MENU_PICK:1","MENU_PICK:0","MENU_PICK:2");
        eq("Coins  3",coin.menu()[0],"three coin choice is retained");
        coin.key("MENU_PICK:2","MENU_PICK:3");
        eq("Same Result  #3",coin.menu()[2],"all three deterministic presets accessible");
        coin.key("MENU_PICK:3");
        eq(Arrays.asList("List","Relative Freq"),Arrays.asList(coin.menu()),
            "coin results expose List and Relative Freq");

        box.key("HOME","APP:0","NOVACALC_SETTINGS");
        ok(Arrays.asList(box.menu()).contains("ArcMath: Math Box extras"),
            "previous Circle/Number Line extras remain reachable from NovaCalc settings");
        System.out.println("PASS: "+checks+" v4.15 Distribution, Statistics and Math Box key assertions");
    }
}
