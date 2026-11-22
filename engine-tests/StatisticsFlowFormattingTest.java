import com.novacalc.app.math.*;
import java.util.*;

/** Manual-constrained CW results ordering, EXE route and display digits. */
public final class StatisticsFlowFormattingTest {
    private static int n;
    static void check(boolean condition,String title){n++;if(!condition)throw new AssertionError(title);}
    static void near(double x,double expected,String title){check(Math.abs(x-expected)<1e-10,title);}
    static void sequence(List<StatisticsResultLayout.Row> rows,String[] expected){
        check(rows.size()>=expected.length,"enough result lines");
        for(int i=0;i<expected.length;i++)check(rows.get(i).label.equals(expected[i]),"result "+i+": "+rows.get(i).label);
    }
    public static void main(String[] args){
        StatisticsTable s=new StatisticsTable(true,false,false);
        for(int i=1;i<=5;i++)s.set(i-1,0,i);
        List<StatisticsResultLayout.Row> r=StatisticsResultLayout.cw(s.summary(),false);
        sequence(r,new String[]{"x̄","Σx","Σx²","σ²x","σx","s²x","sx","n","min(x)","Q1","Med","Q3","max(x)"});
        near(r.get(0).value,3,"mean first");
        near(r.get(9).value,1.5,"Q1 after min");
        near(r.get(10).value,3,"Med after Q1");
        near(r.get(11).value,4.5,"Q3 after Med");
        check(StatisticsResultLayout.openOptionsOnExe(true,false),"CW EXE from editor opens calculation options");
        check(!StatisticsResultLayout.openOptionsOnExe(true,true),"CW EXE while typing commits cell");
        check(!StatisticsResultLayout.openOptionsOnExe(false,false),"ES uses a separate statistics menu workflow");
        DisplayFormat display=new DisplayFormat();
        check(display.format(-.5).equals("-0.5"),"Norm -0.5 no trailing zeros");
        check(display.format(.5).equals("0.5"),"Norm 0.5 no trailing zeros");
        check(display.format(3).equals("3"),"Norm integer");
        check(display.format(0).equals("0"),"Norm no negative zero");
        display.set(DisplayFormat.Mode.NORM2,4);
        check(display.format(-.5).equals("-0.5"),"Norm2 short result");
        display.set(DisplayFormat.Mode.FIX,4);
        check(display.format(-.5).equals("-0.5000"),"FIX explicitly shows four places");
        display.set(DisplayFormat.Mode.FIX,2);
        check(display.format(-.5).equals("-0.50"),"FIX explicitly shows two places");
        System.out.println("PASS: "+n+" statistics EXE, result-order and display-format checks");
    }
}
