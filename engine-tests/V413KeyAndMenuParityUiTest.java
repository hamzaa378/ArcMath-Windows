import com.novacalc.app.MainActivity;
import com.novacalc.app.ui.CalculatorSkin;
import com.novacalc.app.math.*;
import java.lang.reflect.*;
import java.util.*;

/** Source-level regressions for actual physical SHIFT keys and nested menus. */
public final class V413KeyAndMenuParityUiTest {
    static int checks;
    static void require(boolean ok,String message){checks++;if(!ok)throw new AssertionError(message);}
    static void equal(Object want,Object got,String message){require(Objects.equals(want,got),message+" expected="+want+" found="+got);}
    static Field field(Class<?> c,String name)throws Exception{Field f=c.getDeclaredField(name);f.setAccessible(true);return f;}
    static Object read(Object o,String name)throws Exception{return field(o.getClass(),name).get(o);}
    static void set(Object o,String name,Object value)throws Exception{field(o.getClass(),name).set(o,value);}
    static Method method(String name,Class<?>... a)throws Exception{Method m=MainActivity.class.getDeclaredMethod(name,a);m.setAccessible(true);return m;}
    static class Calc {
        MainActivity a=new MainActivity();CalculatorSkin lcd;
        Calc(String profile)throws Exception{
            method("onCreate",android.os.Bundle.class).invoke(a,new Object[]{null});
            lcd=(CalculatorSkin)read(a,"skin");key("PROFILE:"+profile);
            if(profile.equals("CW"))key("APP:0");
        }
        void key(String... sequence)throws Exception{
            for(String k:sequence)try{method("onKey",String.class).invoke(a,k);}
            catch(InvocationTargetException ex){throw new AssertionError("key="+k,ex.getCause());}
        }
        String expr()throws Exception{return read(a,"expr").toString();}
        String title()throws Exception{Object f=read(a,"activeForm");return f==null?"":(String)read(f,"title");}
        String value()throws Exception{Object f=read(a,"activeForm");return ((String[])read(f,"values"))[0];}
        String menu()throws Exception{return (String)read(lcd,"menuTitle");}
        double valueNum()throws Exception{return ((Complex)read(a,"last")).re;}
    }
    public static void main(String[] unused)throws Exception{
        equal("INS",PhysicalKeyMap.shiftLegend(true,"DEL"),"CW printed INS above DEL");
        equal("",PhysicalKeyMap.shiftLegend(true,"×"),"CW multiplication has no INS legend");
        equal("=",PhysicalKeyMap.shiftLegend(true,"("),"CW equals gold legend");
        equal("nPr",PhysicalKeyMap.shiftToken(false,"×"),"ES shift-multiply permutation");
        equal(null,PhysicalKeyMap.shiftToken(true,"×"),"CW shift-multiply not an alternate operator");
        Calc cw=new Calc("CW");
        cw.key("1","2","SHIFT","×");
        equal("12",cw.expr(),"unprinted CW SHIFT+multiply does not change input");
        cw.key("×","3","EXE");
        require(Math.abs(cw.valueNum()-36)<1e-12,"CW primary multiplication unaffected");
        Calc cwMathIns=new Calc("CW");
        cwMathIns.key("1","6","SHIFT","DEL");
        require((Boolean)read(cwMathIns.a,"pendingNaturalIns"),"CW SHIFT+DEL enters INS in MathI");
        cwMathIns.key("√");
        require(!(Boolean)read(cwMathIns.a,"pendingNaturalIns"),"INS is one-shot");
        require(cwMathIns.expr().contains("sqrt("),"INS wraps operand as root");
        cwMathIns.key("EXE");
        require(Math.abs(cwMathIns.valueNum()-4)<1e-12,"CW inserted sqrt evaluates");
        Calc esMathIns=new Calc("ES");
        esMathIns.key("1","6","SHIFT","DEL","√","=");
        require(Math.abs(esMathIns.valueNum()-4)<1e-12,"ES SHIFT+DEL still works");
        Calc cwLineIns=new Calc("CW");
        set(cwLineIns.a,"naturalDisplay",false);
        cwLineIns.key("SHIFT","DEL");
        require((Boolean)read(cwLineIns.a,"overwrite"),"CW LineI SHIFT+DEL toggles overwrite");
        cwLineIns.key("SHIFT","DEL");
        require(!(Boolean)read(cwLineIns.a,"overwrite"),"CW LineI toggles back");
        Calc solver=new Calc("CW");
        solver.key("HOME","APP:5","MENU_PICK:2");
        equal("SOLVER • Equation",solver.title(),"Equation Solver form opened");
        solver.key("x","SHIFT","(","2");
        equal("x=2",solver.value(),"CW SHIFT+left-parenthesis inserts = in Solver");
        solver.key("SHIFT","×");
        equal("x=2",solver.value(),"unsupported shifted multiplication does not insert * in form");
        solver.key("EXE");
        equal("Solve Target",solver.menu(),"Solver accepted equation equals key");
        Calc exponent=new Calc("CW");
        exponent.key("CATALOG","MENU_PICK:0");
        String[] items=(String[])read(exponent.lcd,"menuItems");
        require(!Arrays.asList(items).contains("ArcMath: 10ˣ"),"physical CATALOG excludes app-only ten power");
        require(!Arrays.asList(items).contains("ArcMath: eˣ"),"physical CATALOG excludes app-only exponential");
        exponent.key("AC","NOVACALC_SETTINGS","MENU_PICK:14","MENU_PICK:0");
        require(exponent.expr().startsWith("10^"),"NovaCalc extras provide base-ten power without changing CATALOG");
        exponent.key("3","EXE");
        require(Math.abs(exponent.valueNum()-1000)<1e-8,"catalog ten power works through AST");
        // The ×10^ key stores an E-form numeric literal, but the LCD must
        // render a base-ten superscript rather than printing a bare E.
        NaturalMathLayout.Plan sci=NaturalMathLayout.layout("1.25E-3",7,21f);
        require(sci.glyphs.stream().anyMatch(g->g.text.equals("×")),"scientific notation shows ×");
        require(sci.glyphs.stream().anyMatch(g->g.text.equals("10")),"scientific notation shows 10 base");
        require(sci.glyphs.stream().noneMatch(g->g.text.contains("E")),"EXP token is not drawn as E");
        require(sci.glyphs.stream().anyMatch(g->g.text.contains("-3")),"signed exponent visible");
        require(sci.stops.stream().anyMatch(st->st.sourceOffset==5),"source E boundary is hittable");
        Calc shiftedE=new Calc("CW");
        shiftedE.key("SHIFT","8","EXE");
        require(Math.abs(shiftedE.valueNum()-Math.E)<1e-10,"SHIFT+8 is Euler e, separate from ten-power");
        Calc menuOff=new Calc("CW");
        menuOff.key("CATALOG","SHIFT","AC");
        require(!(Boolean)read(menuOff.a,"powered"),"OFF works while CATALOG submenu is displayed");
        menuOff.key("7");require(!(Boolean)read(menuOff.a,"powered"),"OFF blocks digits");
        menuOff.key("ON");require((Boolean)read(menuOff.a,"powered"),"ON restores calculator");
        Calc formOff=new Calc("CW");
        formOff.key("HOME","APP:5","MENU_PICK:2","SHIFT","AC");
        require(!(Boolean)read(formOff.a,"powered"),"OFF works inside Solver form");
        Calc statsOff=new Calc("CW");
        statsOff.key("HOME","APP:1","MENU_PICK:0","SHIFT","AC");
        require(!(Boolean)read(statsOff.a,"powered"),"OFF works in Statistics table");
        System.out.println("PASS: "+checks+" v4.13 physical key, solver, CATALOG, and power UI assertions");
    }
}
