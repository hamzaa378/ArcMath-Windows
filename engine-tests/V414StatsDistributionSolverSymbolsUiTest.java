import com.novacalc.app.MainActivity;
import com.novacalc.app.ui.CalculatorSkin;
import com.novacalc.app.math.*;
import java.lang.reflect.*;
import java.util.*;

/** v4.14 production-key checks with calculator-specific menu and symbol contracts. */
public final class V414StatsDistributionSolverSymbolsUiTest {
    static int checks;
    static void ok(boolean value,String why){checks++;if(!value)throw new AssertionError(why);}
    static void eq(Object got,Object expected,String why){ok(Objects.equals(got,expected),why+" expected="+expected+" actual="+got);}
    static Object field(Object target,String name)throws Exception{
        Field f=target.getClass().getDeclaredField(name);f.setAccessible(true);return f.get(target);
    }
    static Object invoke(Object target,String name,Class<?>[] types,Object...args)throws Exception{
        Method m=target.getClass().getDeclaredMethod(name,types);m.setAccessible(true);
        return m.invoke(target,args);
    }
    static final class Device {
        final MainActivity calc=new MainActivity();final CalculatorSkin lcd;
        Device(String profile,String app)throws Exception{
            invoke(calc,"onCreate",new Class<?>[]{android.os.Bundle.class},new Object[]{null});
            lcd=(CalculatorSkin)field(calc,"skin");
            key("PROFILE:"+profile);
            if(app!=null)key("APP:"+app);
        }
        void key(String...keys)throws Exception{
            for(String key:keys){
                try{invoke(calc,"onKey",new Class<?>[]{String.class},key);}
                catch(InvocationTargetException ex){throw new AssertionError("key="+key,ex.getCause());}
            }
        }
        String[] menu()throws Exception{return (String[])field(lcd,"menuItems");}
        StatisticsTable statistics()throws Exception{return (StatisticsTable)field(calc,"statTable");}
        Object form()throws Exception{return field(calc,"activeForm");}
    }
    static String texts(NaturalMathLayout.Plan p){StringBuilder b=new StringBuilder();
        for(NaturalMathLayout.Glyph g:p.glyphs)b.append(g.text);return b.toString();}
    public static void main(String[] ignore)throws Exception{
        Device s=new Device("CW","1");
        s.key("MENU_PICK:0","1","EXE","2","EXE","3","EXE");
        eq(s.statistics().value(0,0),1d,"first observation entered");
        s.key("UP","UP","UP","DEL");
        eq(s.statistics().value(0,0),2d,"CW DEL deletes entire observation row");
        eq(s.statistics().value(1,0),3d,"CW DEL shifts subsequent rows");
        s.key("TOOLS");
        eq(Arrays.asList(s.menu()),Arrays.asList("Edit","Frequency","Sort"),"CW Statistics top TOOLS matches manual categories");
        s.key("MENU_PICK:0");
        eq(Arrays.asList(s.menu()),Arrays.asList("Insert Row","Delete All"),"Edit submenu contains only documented options");
        s.key("BACK","MENU_PICK:1");
        eq(Arrays.asList(s.menu()),Arrays.asList("On","Off"),"Frequency submenu explicit options");
        s.key("MENU_PICK:0");
        ok(s.statistics().frequency,"frequency switched on");
        eq(s.statistics().value(0,0),null,"changing Frequency clears STAT data");
        s.key("7","EXE","TOOLS","MENU_PICK:1","MENU_PICK:0");
        ok(s.statistics().frequency,"selecting current frequency stays on");
        eq(s.statistics().value(0,0),7d,"selecting current frequency does not erase values");
        Device dist=new Device("CW","2");
        dist.key("MENU_PICK:4");
        ok(dist.form()!=null,"Inverse Normal opens parameter LCD directly");
        dist.key("EXE","EXE","EXE","EXE");
        ok(dist.lcd.isResultPagesOpen(),"Inverse Normal has result page");
        Object pages=field(dist.lcd,"resultPages");
        ok(Arrays.toString((String[])pages).contains("xInv"),"Inverse Normal result labelled xInv, not P");
        Device bp=new Device("CW","2");
        bp.key("MENU_PICK:0","MENU_PICK:1");
        ok(bp.form()!=null,"Binomial PD Variable editor opens");
        Object parsed=invoke(bp.calc,"distributionInteger",new Class<?>[]{String.class,String.class},"2+3","N");
        eq(parsed,5,"Distribution integer accepts an exact AST expression");
        eq(invoke(bp.calc,"distributionInteger",new Class<?>[]{String.class,String.class},"5.0","N"),5,"N accepts 5.0 as whole number");
        try{invoke(bp.calc,"distributionInteger",new Class<?>[]{String.class,String.class},"2.5","x");
            throw new AssertionError("fractional x incorrectly accepted");
        }catch(InvocationTargetException exception){
            ok(exception.getCause() instanceof IllegalArgumentException,"fractional x rejected without truncation");
        }
        DistributionList dl=new DistributionList(DistributionList.Kind.POISSON_PD);
        dl.set(0,"2.0");eq(dl.values(),Arrays.asList(2),"List x accepts equivalent decimal notation");
        dl.calculatePoisson(3,new DisplayFormat());ok(dl.calculated(),"List calculated after valid x");
        Device solver=new Device("CW","5");
        solver.key("MENU_PICK:2","x","x²","+","1","EXE","MENU_PICK:0","1","EXE","EXE");
        eq(field(solver.calc,"cwSolverGuess"),1d,"failed-iteration attempt retains input guess");
        ok(solver.lcd.isMenuOpen(),"nonconvergent solver prompts Continue / Exit");
        eq(field(solver.lcd,"menuTitle"),"Can't Solve","unsolvable real equation shows Continue / Exit");
        solver.key("MENU_PICK:1");
        ok(solver.form()!=null,"Exit returns to initial-value screen");
        eq(field(solver.calc,"cwSolverGuess"),1d,"Exit still retains the entered guess");
        eq(texts(NaturalMathLayout.layoutResult("exp(1)",22)),"e","Euler constant is shown as a single e symbol");
        ok(texts(NaturalMathLayout.layoutResult("exp(2)",22)).contains("2"),"e^x keeps the exponent");
        ok(texts(NaturalMathLayout.layout("exp(1)",4,22)).contains("1"),"editing e^1 retains accessible exponent");
        ok(NaturalMathLayout.layoutResult("10^(3)",22).glyphs.stream().anyMatch(g->g.text.equals("10")),"10 power shows its numerical base");
        eq(PhysicalKeyMap.shiftLegend(true,"log"),"10ˣ","gold 10-power legend matches its mapped key");
        eq(PhysicalKeyMap.shiftLegend(true,"ln"),"eˣ","gold e-power legend remains separate");
        eq(PhysicalKeyMap.shiftLegend(true,"DEL"),"INS","CW INS legend retained");
        System.out.println("PASS: "+checks+" v4.14 Stats, Distribution, Solver and LCD symbols UI assertions");
    }
}
