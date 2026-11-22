import com.novacalc.app.MainActivity;
import com.novacalc.app.ui.CalculatorSkin;
import com.novacalc.app.math.*;
import java.lang.reflect.*;
import java.util.*;

/** Production key-path checks for ES statistics and the CW solver. */
public final class V46EsStatisticsCwSolverUiTest {
    static int assertions;
    static void check(boolean b,String why){assertions++;if(!b)throw new AssertionError(why);}
    static void eq(Object actual,Object expected,String why){check(Objects.equals(actual,expected),why+" expected="+expected+" actual="+actual);}
    static Field f(Class<?> owner,String name)throws Exception{Field f=owner.getDeclaredField(name);f.setAccessible(true);return f;}
    static Method m(Class<?> owner,String name,Class<?>...a)throws Exception{Method m=owner.getDeclaredMethod(name,a);m.setAccessible(true);return m;}
    static class Session {
        final MainActivity app=new MainActivity();
        final CalculatorSkin skin;
        Session(String profile)throws Exception{
            m(MainActivity.class,"onCreate",android.os.Bundle.class).invoke(app,new Object[]{null});
            skin=(CalculatorSkin)f(MainActivity.class,"skin").get(app);
            key("PROFILE:"+profile);
        }
        void key(String key)throws Exception{try{m(MainActivity.class,"onKey",String.class).invoke(app,key);}
            catch(InvocationTargetException e){throw new AssertionError("key="+key,e.getCause());}}
        Object state(String name)throws Exception{return f(MainActivity.class,name).get(app);}
        String menu()throws Exception{return (String)f(CalculatorSkin.class,"menuTitle").get(skin);}
        String[] choices()throws Exception{return (String[])f(CalculatorSkin.class,"menuItems").get(skin);}
        String formTitle()throws Exception{Object form=state("activeForm");check(form!=null,"form active");return (String)f(form.getClass(),"title").get(form);}
        String formValue()throws Exception{Object form=state("activeForm");String[] v=(String[])f(form.getClass(),"values").get(form);return v[0];}
    }
    public static void main(String[] args)throws Exception{
        // ES physical mode picker is a distinct LCD state, not a floating phone menu.
        Session es=new Session("ES");
        es.key("MODE");check((Boolean)es.state("modeMenu"),"ES MODE opens LCD mode state");
        check(!es.skin.isMenuOpen(),"ES MODE is drawn on LCD rather than off-screen Android menu");
        es.key("3");eq(es.menu(),"STAT • Select type","ES MODE 3");
        check(es.choices().length==8,"All eight ES regression types");
        es.key("MENU_PICK:0");check(es.skin.isStatisticsOpen(),"ES STAT editor opens");
        es.key("1");es.key("EXE");es.key("2");es.key("EXE");
        es.key("SHIFT");es.key("1");eq(es.menu(),"SHIFT 1 • STAT","Editor SHIFT 1 menu");
        check(es.choices().length==7,"Editor menu includes edit");
        eq(es.choices()[2],"Edit","Editor SHIFT 1 + 3 is Edit");
        es.key("AC");
        es.key("AC");check(!es.skin.isStatisticsOpen(),"ES AC leaves editor to STAT calculation screen");
        check((Boolean)es.state("statCalcActive"),"ES statistics calculation state active");
        check(es.state("statTable")!=null,"ES AC preserves statistics data");
        es.key("SHIFT");es.key("1");eq(es.menu(),"SHIFT 1 • STAT","Calc SHIFT 1 menu");
        String[] esCalc=es.choices();
        eq(Arrays.asList(esCalc),Arrays.asList("Type","Data","Sum","Var","Distr","MinMax"),
            "Physical ES 1-variable calculation menu order");
        es.key("MENU_PICK:1");check(es.skin.isStatisticsOpen(),"SHIFT 1 -> Data returns to editor");
        es.key("SHIFT");es.key("1");es.key("3");
        eq(es.menu(),"STAT • Edit","ES editor SHIFT 1 3 goes to Edit");
        es.key("1");check(es.skin.isStatisticsOpen(),"ES insertion returns to editor");
        es.key("AC");check((Boolean)es.state("statCalcActive"),"ES can calculate after row insertion");
        es.key("SHIFT");es.key("1");es.key("4");
        eq(es.menu(),"STAT • Var","ES SHIFT 1 4 shows statistical variables");
        es.key("AC");
        es.key("MODE");check((Boolean)es.state("modeMenu"),"MODE from ES STAT editor");
        es.key("1");eq(es.state("mode"),"COMP","ES MODE1 returns to COMP");
        check(es.state("statTable")==null,"Leaving ES STAT clears observations");
        // CW solver begins blank and keeps the Execute selector on its initial-value LCD.
        Session cw=new Session("CW");cw.key("APP:5");cw.key("MENU_PICK:2");
        eq(cw.formTitle(),"SOLVER • Equation","CW solver equation screen");
        eq(cw.formValue(),"","CW solver blank equation input");
        cw.key("x");cw.key("x²");cw.key("−");cw.key("2");cw.key("EXE");
        eq(cw.menu(),"Solve Target","Solve target selection");
        cw.key("MENU_PICK:0");eq(cw.formTitle(),"SOLVER • Initial Value","Initial value form");
        eq(cw.formValue(),"0","Initial target defaults to stored X=0");
        cw.key("1");eq(cw.formValue(),"1","First number replaces prefilled initial guess");
        cw.key("EXE");
        check((Boolean)f(CalculatorSkin.class,"entryExecuteSelected").get(cw.skin),"EXE selects in-place Execute row");
        check(!cw.skin.isMenuOpen(),"Execute shares the same LCD form");
        cw.key("EXE");check(cw.skin.isResultPagesOpen(),"CW solver result LCD");
        EquationSolver.Result r=(EquationSolver.Result)cw.state("cwSolverLast");
        check(r!=null&&r.converged,"Solver converged");
        check(Math.abs(r.root-Math.sqrt(2))<1e-8,"Correct CW result");
        cw.key("BACK");eq(cw.formTitle(),"SOLVER • Initial Value","BACK from result returns to initial-value LCD");
        eq(cw.formValue(),"1", "Solver retains last INPUT initial value, not computed root");
        cw.key("BACK");eq(cw.menu(),"Solve Target","BACK from initial value returns to target selection");
        cw.key("BACK");eq(cw.formTitle(),"SOLVER • Equation","BACK from target restores editable equation");
        eq(cw.formValue(),"x^2-2","Equation retained when navigating back");
        // A second attempt can be executed by DOWN, then EXE with no throwaway menu.
        cw.key("EXE");eq(cw.menu(),"Solve Target","Equation can be registered again");
        cw.key("MENU_PICK:0");eq(cw.formTitle(),"SOLVER • Initial Value","Target reselected");
        cw.key("2");eq(cw.formValue(),"2","Editing guess replaces previous input");
        cw.key("DOWN");check((Boolean)f(CalculatorSkin.class,"entryExecuteSelected").get(cw.skin),"DOWN selects Execute");
        cw.key("UP");check(!(Boolean)f(CalculatorSkin.class,"entryExecuteSelected").get(cw.skin),"UP selects variable");
        cw.key("EXE");cw.key("EXE");check(cw.skin.isResultPagesOpen(),"Second numerical solve");
        cw.key("BACK");eq(cw.formValue(),"2","Most recent initial guess retained");
        System.out.println("PASS: "+assertions+" v4.6 ES Statistics and CW Solver production UI assertions");
    }
}
