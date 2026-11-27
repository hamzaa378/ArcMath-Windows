package com.novacalc.desktop;

import com.novacalc.app.math.CalculatorProfile;
import com.novacalc.app.math.Complex;
import com.novacalc.app.math.Expression;
import com.novacalc.app.math.ProbabilityMath;
import com.novacalc.app.math.StatisticsTable;
import java.util.ArrayList;
import java.util.List;

/** Android MainActivity catalog form code/behavior checks (under Android's math classes).
 * The UI contract is key-by-key, not screenshot/pixel parity. */
public final class V4268CatalogFormsAndContextParityTest {
    private static int checks;
    private static void ok(boolean b,String message){checks++;if(!b)throw new AssertionError(message);}
    private static void eq(double actual,double expected,String desc){ok(Double.isFinite(actual)&&Math.abs(actual-expected)<1e-7*Math.max(1,Math.abs(expected)),desc+" "+actual+" != "+expected);}
    private static void keys(CatalogFormWorkflow w,String text){for(char c:text.toCharArray())w.press(String.valueOf(c));}
    private static DesktopModel cw(){DesktopModel m=new DesktopModel();m.switchCalculatorProfile(CalculatorProfile.CW);m.selectMode("Calculate");return m;}
    private static void functionDefinitions(){
        DesktopModel m=cw();
        CatalogFormWorkflow f=new CatalogFormWorkflow(m,"DEFINE_F",null,null);
        f.setField(0,"x^2+1");f.press("EXE");
        ok(f.stage()==CatalogFormWorkflow.Stage.RESULT,"DEFINE f result");
        ok("x^2+1".equals(m.tableF),"CW function f stored");
        eq(Expression.eval("f(3)",m.angle(),m.variables(),java.util.Map.of("f",m.tableF)).re,10,"f(3)");
        f.press("BACK");f.setField(0,"1/0");f.press("EXE");
        ok(f.notice().startsWith("ERROR:"),"Function validation error is on LCD");
        ok(m.tableF.equals("x^2+1"),"Failed function validation leaves original saved expression");
        f.setField(0,"x+2");f.press("EXE");
        CatalogFormWorkflow g=new CatalogFormWorkflow(m,"DEFINE_G",null,null);
        g.setField(0,"f(x)+1");g.press("EXE");
        ok("f(x)+1".equals(m.tableG),"CW composite g saved");
        eq(Expression.eval("g(3)",m.angle(),m.variables(),java.util.Map.of("f",m.tableF,"g",m.tableG)).re,6,"Composite g(3)");
        CatalogFormWorkflow edit=new CatalogFormWorkflow(m,"DEFINE_F",null,null);
        List<String> emitted=new ArrayList<>();DeviceMenuController menus=new DeviceMenuController(m,emitted::add);
        menus.functionsInsideDefinition(true);
        ok(menus.view().entries.length==1&&menus.view().entries[0].equals("g(x)"),"Editing f offers only g(x)");
        menus.choose(0);ok(emitted.size()==1&&emitted.get(0).equals("INSERT:g("),"Android opposite-function token");
        edit.setField(0,"");edit.insert("g(");ok(edit.values()[0].equals("g("),"Function selected token inserted into active form, not Calculator input");
        m.switchCalculatorProfile(CalculatorProfile.ES);
        ok(!m.tableF.equals("x+2"),"ES function state separate");
        m.switchCalculatorProfile(CalculatorProfile.CW);
        ok(m.tableF.equals("x+2")&&m.tableG.equals("f(x)+1"),"CW f/g restored after switching profiles");
        ok(!m.showingResult(),"Defining functions does not fabricate numeric result");
        m.setInput("f(3)");m.evaluate();eq(m.answer().re,5,"Defined f works from physical CW Calculate and natural MathIO");
        m.setInput("g(3)");m.evaluate();eq(m.answer().re,6,"Nested registered g works in CW Calculate");
        m.setInput("f(3):g(3)");m.evaluate();eq(m.answer().re,6,"Statement evaluator shares active f/g definitions");
        m.switchCalculatorProfile(CalculatorProfile.ES);
        m.setInput("f(3)");m.evaluate();eq(m.answer().re,3,"ES stays on its independent original f(x)=x");
    }
    private static void coordinatesAndDms(){
        DesktopModel m=cw();m.setAngle(Expression.Angle.DEG);
        CatalogFormWorkflow polar=new CatalogFormWorkflow(m,"RECT_TO_POLAR",null,null);
        polar.press("EXE");polar.press("EXE");
        ok(polar.result().startsWith("r=5"),"Pol( 3,4 magnitude");
        eq(m.variable("x").re,5,"Android r stored in x");
        eq(m.variable("y").re,Math.toDegrees(Math.atan2(4,3)),"Android theta stored in y");
        polar.press("BACK");ok(polar.stage()==CatalogFormWorkflow.Stage.FIELDS,"Pol result BACK reopens form");
        CatalogFormWorkflow rect=new CatalogFormWorkflow(m,"POLAR_TO_RECT",null,null);
        rect.setField(0,"2");rect.setField(1,"90");rect.press("EXE");
        eq(m.variable("x").re,0,"Rec 2,90 x");eq(m.variable("y").re,2,"Rec 2,90 y");
        m.setAngle(Expression.Angle.GRAD);
        CatalogFormWorkflow grad=new CatalogFormWorkflow(m,"POLAR_TO_RECT",null,null);
        grad.setField(0,"2");grad.setField(1,"100");grad.press("EXE");
        eq(m.variable("y").re,2,"Gradian angle conversion");
        CatalogFormWorkflow bad=new CatalogFormWorkflow(m,"POLAR_TO_RECT",null,null);
        bad.setField(0,"sqrt(-1)");bad.setField(1,"4");bad.press("EXE");
        ok(bad.notice().startsWith("ERROR:"),"Domain error preserved");
        eq(m.variable("x").re,0,"Invalid conversion must not mutate previous x");
        CatalogFormWorkflow dms=new CatalogFormWorkflow(m,"SEXAGESIMAL",null,null);
        dms.setField(0,"-12.5");dms.press("EXE");dms.press("EXE");
        ok(dms.result().startsWith("−12° 30′"),"DMS decimal to degrees minutes seconds");
        dms.press("BACK");dms.setField(0,"-12,30,0");dms.setField(1,"dms");dms.press("EXE");
        ok(dms.result().contains("-12.5"),"DMS negative signed degrees conversion");
        dms.press("BACK");dms.setField(0,"12,60,0");dms.setField(1,"dms");dms.press("EXE");
        ok(dms.notice().contains("ERROR:"),"DMS minute range rejected without losing form");
        ok(dms.stage()==CatalogFormWorkflow.Stage.FIELDS,"DMS error remains editable");
    }
    private static StatisticsTable oneVar(){
        StatisticsTable s=new StatisticsTable(true,false,false);
        s.set(0,0,2);s.set(1,0,4);return s;
    }
    private static StatisticsTable paired(){
        StatisticsTable s=new StatisticsTable(true,true,false);
        for(int r=0;r<3;r++){s.set(r,0,r+1);s.set(r,1,2*(r+1)+1);}
        return s;
    }
    private static void statistics(){
        DesktopModel m=cw();
        CatalogFormWorkflow n=new CatalogFormWorkflow(m,"STAT_NORM",oneVar(),null);
        n.setField(0,"0");n.press("EXE");
        ok(n.result().contains("P(t) = "+m.format().format(ProbabilityMath.p(0))),"Android P(t)"
        );ok(n.result().contains("Q(t) = "+m.format().format(ProbabilityMath.q(0))),"Android Q(t)");
        ok(n.result().contains("R(t) = "+m.format().format(ProbabilityMath.r(0))),"Android R(t)");
        CatalogFormWorkflow z=new CatalogFormWorkflow(m,"STAT_STANDARDIZE",oneVar(),null);
        z.setField(0,"5");z.press("EXE");
        ok(z.result().equals("z = 2"),"z standardize via original StatisticsTable summary");
        boolean rejected=false;
        try{new CatalogFormWorkflow(m,"STAT_STANDARDIZE",new StatisticsTable(true,true,false),null);}catch(IllegalArgumentException e){rejected=true;}
        ok(rejected,"Z score only for one variable");
        StatisticsTable data=paired();
        CatalogFormWorkflow estimate=new CatalogFormWorkflow(m,"STAT_ESTIMATE",data,"LINEAR");
        ok(estimate.stage()==CatalogFormWorkflow.Stage.MENU,"Estimate opens original 4 choices");
        estimate.press("DOWN");estimate.press("EXE");
        ok(estimate.stage()==CatalogFormWorkflow.Stage.FIELDS,"Estimate y opens input form");
        estimate.setField(0,"4");estimate.press("EXE");
        ok(estimate.result().contains("9"),"ŷ for y=2x+1 at 4");
        estimate.press("BACK");estimate.press("BACK");
        ok(estimate.stage()==CatalogFormWorkflow.Stage.MENU,"Estimate result BACK restores subform and menu");
        estimate.press("DOWN");estimate.press("EXE");
        estimate.setField(0,"9");estimate.press("EXE");
        ok(estimate.result().contains("4"),"x̂ from y=9");
        estimate.press("BACK");estimate.press("BACK");
        estimate.press("UP");estimate.press("UP");estimate.press("EXE");
        ok(estimate.stage()==CatalogFormWorkflow.Stage.REGRESSION_TYPES,"Regression coefficients opens seven type list");
        ok(estimate.view().lines.length==7,"Android regression type count");
        estimate.press("EXE");ok(estimate.result().contains("a = "),"Regression result rows");
        estimate.press("BACK");ok(estimate.stage()==CatalogFormWorkflow.Stage.REGRESSION_TYPES,"Back returns to regression type choices");
        estimate.press("BACK");ok(estimate.stage()==CatalogFormWorkflow.Stage.MENU,"Back returns to estimate menu");
        estimate.selectMenuRow(1);
        ok(estimate.stage()==CatalogFormWorkflow.Stage.FIELDS,"Direct LCD row touch enters Estimate y form");
        estimate.press("BACK");estimate.selectMenuRow(3);
        ok(estimate.stage()==CatalogFormWorkflow.Stage.REGRESSION_TYPES,"Direct touch opens regression types");
        estimate.selectMenuRow(0);ok(estimate.result().contains("a = "),"Direct touch selects regression and shows coefficients");
    }
    private static void liveStatisticsIntegration(){
        DesktopModel m=cw();m.selectMode("Statistics");
        HardwareModeSession stat=new HardwareModeSession(m,new DesktopModeService(m));
        stat.press("MENU_PICK:0");
        for(String n:new String[]{"2","4"}){for(char c:n.toCharArray())stat.press(String.valueOf(c));stat.press("EXE");}
        stat.press("EXE");stat.press("MENU_PICK:1");
        ok(stat.screen()==HardwareModeSession.Screen.STAT_CALC,"CW STAT Calc active");
        stat.press("CATALOG");
        stat.press("RIGHT"); // enter Statistics top-level group
        int last=stat.view().lines.length-1;
        for(int j=0;j<last;j++)stat.press("DOWN");
        stat.press("RIGHT"); // enter Norm Dist group
        ok(stat.view().title.contains("Norm Dist"),"Statistics Norm Dist category matches Android");
        // P/Q/R/t/normal form/standardize form.
        for(int j=0;j<4;j++)stat.press("DOWN");
        stat.press("EXE");
        ok(stat.screen()==HardwareModeSession.Screen.STAT_FORM,"STAT_NORM now operates as a form in LCD");
        ok(stat.view().title.contains("Normal P/Q/R"),"Android form title");
        stat.press("AC");stat.press("0");stat.press("EXE");
        ok(stat.view().lines[0].contains("P(t)"),"STAT_NORM form performs computation");
        stat.press("BACK");stat.press("BACK");
        ok(stat.screen()==HardwareModeSession.Screen.STAT_CALC,"Form BACK restores STAT calculation");
    }
    public static void main(String[] args){
        functionDefinitions();coordinatesAndDms();statistics();liveStatisticsIntegration();
        System.out.println("PASS: "+checks+" Android-derived Catalog form/context regression assertions");
    }
}
