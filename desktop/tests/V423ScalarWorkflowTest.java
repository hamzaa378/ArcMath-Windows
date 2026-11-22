package com.novacalc.desktop;
import com.novacalc.app.math.*;

/** In-LCD ES CALC and SHIFT+CALC SOLVE; no separate dialog or new parser. */
public final class V423ScalarWorkflowTest {
    static int n;
    static void ok(boolean b,String description){n++;if(!b)throw new AssertionError(description);}
    static void key(ScalarWorkflow s,String... actions){for(String k:actions)s.press(k);}
    public static void main(String[] args){
        DesktopModel m=new DesktopModel();
        m.setInput("x^2+1");
        ScalarWorkflow calc=new ScalarWorkflow(m,false);
        ok(calc.screen()==ScalarWorkflow.Screen.ENTRY,"CALC starts on LCD form");
        ok(calc.view().title.contains("CALC"),"CALC title on LCD");
        key(calc,"EXE","5","EXE");
        ok(calc.screen()==ScalarWorkflow.Screen.RESULT,"CALC result screen");
        ok(Math.abs(m.answer().re-26)<1e-12,"CALC evaluates x=5 through original AST");
        key(calc,"BACK");ok(calc.screen()==ScalarWorkflow.Screen.ENTRY,"CALC BACK returns input");
        key(calc,"BACK");ok(calc.isClosed(),"Second BACK leaves workflow");
        m.setInput("x+i");
        ScalarWorkflow complexCalc=new ScalarWorkflow(m,false);
        key(complexCalc,"EXE","3","EXE");
        ok(complexCalc.screen()==ScalarWorkflow.Screen.RESULT,"Complex CALC keeps Android result type");
        ok(m.answer().re==3&&m.answer().im==1,"Complex CALC retains imaginary part in Ans");
        m.setInput("x^2=2");
        ScalarWorkflow solve=new ScalarWorkflow(m,true);
        key(solve,"1","EXE","EXE");
        ok(solve.screen()==ScalarWorkflow.Screen.RESULT,"SOLVE result shown in LCD");
        ok(Math.abs(m.answer().re-Math.sqrt(2))<1e-8,"Original EquationSolver used");
        ok(Math.abs(m.variable("x").re-Math.sqrt(2))<1e-8,"X register updated");
        ok(solve.fullText().contains("L-R"),"Solver residual displayed");
        key(solve,"BACK");ok(solve.screen()==ScalarWorkflow.Screen.ENTRY,"SOLVE BACK initial value");
        m.setInput("x^2+1");
        ScalarWorkflow impossible=new ScalarWorkflow(m,true);
        key(impossible,"1","EXE","EXE");
        ok(impossible.screen()==ScalarWorkflow.Screen.CANT_SOLVE||impossible.notice().startsWith("ERROR"),
           "Unsolvable real equation does not falsely report a root");
        ok(m.modes().length==8,"Original ES mode list intact");
        System.out.println("PASS: "+n+" v4.23 in-LCD ES CALC and SOLVE assertions");
    }
}
