import com.novacalc.desktop.*;
import com.novacalc.app.math.CalculatorProfile;
import com.novacalc.app.math.Expression;
import com.novacalc.app.math.DisplayFormat;
import com.novacalc.app.math.LcdTextViewport;

/** v4.21 cross-profile, AST, history, and desktop hardware-limit assertions. */
public final class V421DesktopParityTest {
    private static int checks=0;
    private static void ok(boolean value,String name){checks++;if(!value)throw new AssertionError(name);}
    private static void shouldFail(Runnable body,String name){
        checks++;try{body.run();throw new AssertionError("Expected error: "+name);}
        catch(IllegalArgumentException expected){}
    }
    public static void main(String[] args){
        DesktopModel m=new DesktopModel();
        DesktopModeService modes=new DesktopModeService(m);
        String value=null;
        for(CalculatorProfile p:CalculatorProfile.values()){
            m.switchCalculatorProfile(p);
            ok(m.calculatorProfile()==p,"shared profile enum "+p);
            ok(m.modes().length==(p==CalculatorProfile.ES?8:13),"profile mode count");
            m.setInput("sin(30)+sqrt(16)+5nCr2");m.evaluate();
            ok(m.answer().im==0,"real AST result");
            if(value==null)value=m.result();
            else ok(value.equals(m.result()),"mathematical result unchanged between profiles");
            if(p==CalculatorProfile.ENHANCED){
                ok(m.history().size()==1,"Enhanced stores history");
                m.home();ok(m.history().size()==1,"history stays across HOME");
                m.quickSwitch("Table");ok(m.history().size()==1,"history stays across app switch");
                ok(m.mode().equals("Table"),"enhanced app switch navigates");
                m.setEnhancedTableLimit(100);
                String result=modes.run("Table","Generate f(x) table","x","1","100","1");
                ok(result.split("\n").length==101,"enhanced extended Table 100 rows from existing AST");
            }
        }
        m.switchCalculatorProfile(CalculatorProfile.CW);
        ok(m.history().isEmpty(),"profile swap clears history");
        shouldFail(()->modes.run("Table","Generate f(x) table","x","1","100","1"),"CW 45 row limit");
        m.switchCalculatorProfile(CalculatorProfile.ES);
        shouldFail(()->modes.run("TABLE","Generate f(x) table","x","1","100","1"),"ES 45 row limit");
        m.switchCalculatorProfile(CalculatorProfile.ENHANCED);
        ok(modes.supported("Distribution"),"mode service uses same Android math");
        m.selectMode("Calculate");m.setInput("1+2");m.evaluate();
        ok("3".equals(m.fullResult()),"full result inspector text");
        shouldFail(()->m.setFormat(DisplayFormat.Mode.FIX,10),"v4.18.3 FIX cap");
        m.setFormat(DisplayFormat.Mode.SCI,10);
        ok(m.result().equals("3.000000000E+00"),"current result immediately reformatted");
        m.setFormat(DisplayFormat.Mode.NORM1,4);
        m.setInput("1234567890/7");m.evaluate();
        ok(m.isPowered()&&m.showingResult(),"active result state");
        String complex="-1.234567890123456789000000000000000000000000000000000000000000000001i";
        StringBuilder recovered=new StringBuilder();
        int pages=LcdTextViewport.page(complex,20,2,0).pages;
        for(int i=0;i<pages;i++)for(String l:LcdTextViewport.page(complex,20,2,i).lines)recovered.append(l);
        ok(recovered.toString().equals(complex),"Unicode-safe LCD paging never loses digits");
        m.setInput("2+2");m.evaluate();m.press("SHIFT");m.press("AC");
        ok(!m.isPowered(),"physical power off remains");
        m.press("ON");ok(m.isPowered(),"physical power on remains");
        ok(CalculatorProfile.restore(null,true)==CalculatorProfile.CW,"old persisted CW profile");
        ok(CalculatorProfile.restore("ENHANCED",false)==CalculatorProfile.ENHANCED,"new persisted Enhanced profile");
        System.out.println("PASS: "+checks+" v4.21 multi-profile, source parity, history, table cap and long-display checks");
    }
}
