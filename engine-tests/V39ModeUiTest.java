import com.novacalc.app.MainActivity;
import com.novacalc.app.ui.CalculatorSkin;
import com.novacalc.app.math.CalculatorGrid;
import com.novacalc.app.math.EquationSolver;
import java.lang.reflect.*;
import java.util.Map;
import java.util.Objects;

/** Documented CW menu/state traces through production MainActivity.onKey, with Android stubs. */
public final class V39ModeUiTest {
    static int assertions;
    static Field field(Class<?> klass,String name)throws Exception{
        Field f=klass.getDeclaredField(name);f.setAccessible(true);return f;
    }
    static Method method(Class<?> klass,String name,Class<?>... types)throws Exception{
        Method m=klass.getDeclaredMethod(name,types);m.setAccessible(true);return m;
    }
    static void check(boolean yes,String message){assertions++;if(!yes)throw new AssertionError(message);}
    static void eq(Object expected,Object value,String label){check(Objects.equals(expected,value),label+" expected "+expected+" got "+value);}
    static class Session {
        final MainActivity app=new MainActivity();
        final CalculatorSkin skin;
        Session(String... initial)throws Exception {
            method(MainActivity.class,"onCreate",android.os.Bundle.class).invoke(app,new Object[]{null});
            skin=(CalculatorSkin)field(MainActivity.class,"skin").get(app);
            for(String k:initial)key(k);
        }
        void key(String key)throws Exception{
            try{method(MainActivity.class,"onKey",String.class).invoke(app,key);}
            catch(InvocationTargetException ex){throw new AssertionError("onKey("+key+")",ex.getCause());}
        }
        Object activeGrid()throws Exception{return field(MainActivity.class,"activeGrid").get(app);}
        CalculatorGrid grid()throws Exception{
            Object session=activeGrid();
            check(session!=null,"expected active coefficient grid");
            return (CalculatorGrid)field(session.getClass(),"editor").get(session);
        }
        void finish()throws Exception{method(MainActivity.class,"finishGrid").invoke(app);}
        String title()throws Exception{return (String)field(CalculatorSkin.class,"menuTitle").get(skin);}
        String[] menuItems()throws Exception{return (String[])field(CalculatorSkin.class,"menuItems").get(skin);}
        void title(String expected)throws Exception{eq(expected,title(),"menu title");}
        void pages(int expected){eq(expected,skin.resultPageCount(),"result page count");check(skin.isResultPagesOpen(),"result pages open");}
        String currentForm()throws Exception{
            Object form=field(MainActivity.class,"activeForm").get(app);
            check(form!=null,"expected LCD form");return (String)field(form.getClass(),"title").get(form);
        }
    }
    public static void main(String[] args)throws Exception {
        // Ratio is a 3-cell editor initialized to 1; AC resets, BACK selects type.
        Session ratio=new Session("PROFILE:CW","APP:11");
        ratio.title("RATIO");ratio.key("MENU_PICK:0");
        eq("1",ratio.grid().text(0,0),"Ratio initial A");
        eq("1",ratio.grid().text(0,1),"Ratio initial B");
        ratio.grid().load(new double[][]{{3,8,12}});ratio.finish();ratio.pages(1);
        ratio.key("BACK");ratio.key("AC");eq("1",ratio.grid().text(0,0),"Ratio AC resets A");
        ratio.grid().load(new double[][]{{3,8,12}});ratio.finish();ratio.key("AC");
        eq("3.0",ratio.grid().text(0,0),"Original CW Ratio result AC preserves coefficients");
        ratio.key("BACK");ratio.title("RATIO");
        // Inequality menu lists complete expressions; return is sign menu then degree.
        Session ineq=new Session("PROFILE:CW","APP:6");
        ineq.title("INEQUALITY • DEGREE");ineq.key("MENU_PICK:0");
        ineq.title("INEQUALITY • TYPE");eq("ax²+bx+c≥0",ineq.menuItems()[2],"full sign choice");
        ineq.key("MENU_PICK:2");ineq.grid().load(new double[][]{{1,2,-3}});
        ineq.finish();ineq.pages(1);ineq.key("BACK");
        ineq.key("BACK");ineq.title("INEQUALITY • TYPE");
        ineq.key("BACK");ineq.title("INEQUALITY • DEGREE");
        // Simul Equation: editor and paginated results are native UI state.
        Session simul=new Session("PROFILE:CW","APP:5","MENU_PICK:0","MENU_PICK:0");
        simul.grid().load(new double[][]{{1,1,5},{1,-1,1}});
        simul.finish();simul.pages(2);simul.key("EXE");simul.pages(2);
        simul.key("EXE");check(!simul.skin.isResultPagesOpen(),"last solution EXE returns grid");
        simul.key("BACK");simul.title("SIMUL EQUATION");
        // Solver screens are distinct: equation -> target -> initial -> execute -> residual result.
        Session solver=new Session("PROFILE:CW","APP:5","MENU_PICK:2");
        eq("SOLVER • Equation",solver.currentForm(),"Solver formula screen");
        // The actual CW starts with an empty equation input, never sample x^2-2.
        solver.key("x");solver.key("x²");solver.key("−");solver.key("2");
        solver.key("EXE");solver.title("Solve Target");
        solver.key("MENU_PICK:0");eq("SOLVER • Initial Value",solver.currentForm(),"initial-guess form");
        solver.key("1");solver.key("EXE");solver.key("EXE");solver.pages(1);
        EquationSolver.Result r=(EquationSolver.Result)field(MainActivity.class,"cwSolverLast").get(solver.app);
        check(r!=null&&r.converged&&Math.abs(r.residual)<1e-8,"Solver converged with residual");
        solver.key("BACK");eq("SOLVER • Initial Value",solver.currentForm(),"BACK returns to initial value screen (manual step 6)");
        // CW Vector begins on calculation display, VARIABLE opens register list.
        Session vec=new Session("PROFILE:CW","APP:10");
        check(!vec.skin.isMenuOpen(),"CW Vector starts at calculation screen");
        vec.key("VARIABLE");vec.title("VECTOR • VARIABLES");
        vec.key("MENU_PICK:0");vec.title("VctA • Dimension?");
        vec.key("MENU_PICK:1");eq(2,vec.grid().rows,"VctA defaults to 2D");
        vec.grid().load(new double[][]{{1},{2}});vec.finish();
        vec.key("TOOLS");vec.title("VECTOR • TOOLS");
        // CW Distribution Variable lists x, μ, σ, Execute on one LCD screen and retains μ.
        Session dist=new Session("PROFILE:CW","APP:2","MENU_PICK:2");
        eq("Normal PD",dist.currentForm(),"Normal PD parameter form");
        dist.key("EXE");dist.key("3");dist.key("EXE");dist.key("EXE");dist.key("EXE");
        @SuppressWarnings("unchecked") Map<String,String> memory=(Map<String,String>)
            field(MainActivity.class,"distributionParametersMemory").get(dist.app);
        eq("3",memory.get("μ"),"common normal mean remembered");
        check(dist.skin.isResultPagesOpen(),"Variable distribution result appears on separate LCD page");
        dist.key("BACK");eq("Normal PD",dist.currentForm(),"result BACK returns parameters");
        dist.key("HOME");dist.key("APP:2");dist.key("MENU_PICK:3");
        Object form=field(MainActivity.class,"activeForm").get(dist.app);
        String[] vals=(String[])field(form.getClass(),"values").get(form);
        eq("3",vals[2],"Normal CD reuses mean from PD");
        // Base-N FORMAT cycles only the four original radices.
        Session base=new Session("PROFILE:CW","APP:8");
        Object calculator=field(MainActivity.class,"physicalBase").get(base.app);
        eq("Dec",method(calculator.getClass(),"indicator").invoke(calculator),"Base-N initial decimal");
        base.key("FORMAT");eq("Hex",method(calculator.getClass(),"indicator").invoke(calculator),"Base-N FORMAT hexadecimal");
        base.key("FORMAT");eq("Bin",method(calculator.getClass(),"indicator").invoke(calculator),"Base-N FORMAT binary");
        System.out.println("PASS: "+assertions+" v3.9 physical-path source UI assertions");
    }
}
