package com.novacalc.desktop;

import com.novacalc.app.math.AdvancedMathWorkbench;
import com.novacalc.app.math.CalculatorProfile;
import com.novacalc.app.math.OriginalModelIdentity;
import java.util.Arrays;

/** Windows-JDK-only regression for the Android 4.21.27 port. */
public final class V425Android42127PortTest {
  private static int checks;
  private static void ok(boolean yes,String why){checks++;if(!yes)throw new AssertionError(why);}
  private static void same(String got,String want,String why){ok(want.equals(got),why+" expected "+want+" got "+got);}
  public static void main(String[] args){
    same(OriginalModelIdentity.APP_NAME,"ArcMath Studio","Public identity");
    same(OriginalModelIdentity.displayName(CalculatorProfile.ES),"fx-991ES","original non-PLUS identity");
    same(OriginalModelIdentity.displayName(CalculatorProfile.CW),"fx-991CW","CW identity");
    same(OriginalModelIdentity.displayName(CalculatorProfile.ENHANCED),"ArcMath Advanced","Advanced identity");
    same(OriginalModelIdentity.displayName(CalculatorProfile.DJ_120D),"DJ-120D","DJ identity");
    same(OriginalModelIdentity.displayName(CalculatorProfile.MJ_12D),"MJ-12D","MJ identity");
    DesktopModel es=new DesktopModel();
    DeviceMenuController menu=new DeviceMenuController(es,command->{});
    menu.settings();same(menu.view().title,"ES • SHIFT MODE SETUP","first setup page");
    for(int i=0;i<7;i++)menu.press("DOWN");
    ok(menu.view().selected==7,"last first-page row");
    menu.press("DOWN");same(menu.view().title,"ES • SETUP PAGE 2","down reaches second setup page");
    ok(menu.view().entries.length==6,"six original ES second-page items");
    menu.press("UP");same(menu.view().title,"ES • SHIFT MODE SETUP","UP returns to first page");
    menu.press("DOWN");same(menu.view().title,"ES • SETUP PAGE 2","return second page");
    menu.press("1");ok(es.mixedFractions(),"mixed fractions selected");
    menu.settings();for(int i=0;i<8;i++)menu.press("DOWN");
    menu.press("2");ok(!es.mixedFractions(),"improper fractions selected");
    menu.settings();for(int i=0;i<8;i++)menu.press("DOWN");
    menu.press("3");same(menu.view().title,"ES • CMPLX FORMAT","CMPLX submenu");
    menu.press("2");ok(es.complexPolar(),"polar result enabled");
    es.selectMode("CMPLX");es.setInput("3+4i");es.evaluate();
    ok(es.result().contains("5∠")&&es.result().contains("53.130"),"ES CMPLX polar display");
    es.setAngle(com.novacalc.app.math.Expression.Angle.RAD);
    es.reformatResult();ok(es.result().contains("0.927"),"polar radians from Android rule");
    menu.settings();for(int i=0;i<8;i++)menu.press("DOWN");
    menu.press("3");menu.press("1");ok(!es.complexPolar(),"rectangular result restored");
    es.reformatResult();ok(es.result().contains("4i"),"rectangular display restored");
    menu.settings();for(int i=0;i<8;i++)menu.press("DOWN");
    menu.press("4");menu.press("1");ok(es.statFrequencyDefault(),"STAT frequency defaults on");
    menu.settings();for(int i=0;i<8;i++)menu.press("DOWN");
    menu.press("5");menu.press("2");ok(es.format().decimalComma(),"ES decimal comma setting");
    menu.settings();for(int i=0;i<8;i++)menu.press("DOWN");
    menu.press("6");same(menu.view().title,"ES • CONTRAST","contrast menu entry accessible");
    es.switchCalculatorProfile(CalculatorProfile.CW);
    ok(!es.enhanced(),"CW separate from Advanced");
    try{new AdvancedWorkbenchWorkflow(es);throw new AssertionError("CW exposed Advanced workbench");}
    catch(IllegalStateException expected){checks++;}
    es.switchCalculatorProfile(CalculatorProfile.ENHANCED);
    AdvancedWorkbenchWorkflow w=new AdvancedWorkbenchWorkflow(es);
    ok(w.groups().length==AdvancedMathWorkbench.Group.values().length,"shared Android Advanced groups");
    int total=0;
    for(AdvancedMathWorkbench.Group g: AdvancedMathWorkbench.Group.values())total+=AdvancedMathWorkbench.operations(g).length;
    ok(total==AdvancedMathWorkbench.Operation.values().length&&total>=29,"all Android Advanced operations registered");
    w.press("EXE");ok(w.stage()==AdvancedWorkbenchWorkflow.Stage.OPERATIONS,"open Matrices");
    w.press("EXE");ok(w.stage()==AdvancedWorkbenchWorkflow.Stage.FIELDS,"open matrix determinant");
    same(w.value(0),"1,2;3,4","Android operation default used");
    w.press("EXE");ok(w.stage()==AdvancedWorkbenchWorkflow.Stage.RESULT,"execute Android matrix workbench");
    ok(w.result().contains("-2"),"determinant evaluated via Android source");
    w.press("BACK");ok(w.stage()==AdvancedWorkbenchWorkflow.Stage.FIELDS,"back returns input");
    w.press("BACK");ok(w.stage()==AdvancedWorkbenchWorkflow.Stage.OPERATIONS,"back returns operations");
    w.press("BACK");ok(w.stage()==AdvancedWorkbenchWorkflow.Stage.GROUPS,"back returns groups");
    w.selectGroup(5); // probability
    AdvancedMathWorkbench.Operation[] probability=AdvancedMathWorkbench.operations(AdvancedMathWorkbench.Group.PROBABILITY);
    int comb=Arrays.asList(probability).indexOf(AdvancedMathWorkbench.Operation.PROB_COMB);
    ok(comb>=0,"combination op exists");w.selectOperation(comb);
    w.press("EXE");w.press("EXE");
    ok(w.result().contains("120"),"Android nCr workbench evaluation");
    w.press("BACK");w.press("BACK");w.press("BACK");w.press("BACK");
    ok(w.closed(),"BACK from root closes workbench");
    System.out.println("PASS: "+checks+" ArcMath Studio v4.25 Android 4.21.27 desktop port assertions");
  }
}
