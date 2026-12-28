package com.novacalc.desktop;
import com.novacalc.app.math.*;
import javax.swing.SwingUtilities;
import static com.novacalc.desktop.DisplayAndArtworkAudit.*;
import static com.novacalc.desktop.StudioHardwareUseTest.cap;
public final class StructuredFractionAudit {
 static void near(double want,double actual){demand(Math.abs(want-actual)<1e-10*Math.max(1,Math.abs(want)),"expected "+want+" actual "+actual);}
 static void mixedLine(SwingLauncher a,String exe){cap(a,"1","a b/c","1","a b/c","2",exe);}
 static void run(){
  test("ES STAT editor mixed LineIO fraction stores 1.5",()->{
   var a=ModeInputOutputAudit.es(2);cap(a,"1");mixedLine(a,"=");
   near(1.5,a.hardwareSession().statisticsTable().value(0,0));
  });
  test("ES MATRIX register mixed LineIO fraction stores 1.5",()->{
   var a=ModeInputOutputAudit.es(5);cap(a,"1","5");mixedLine(a,"=");
   var flow=a.hardwareSession().androidFlow();near(1.5,Expression.eval(flow.grid().text(0,0),a.model().angle()).re);
  });
  test("ES VECTOR register mixed LineIO fraction stores 1.5",()->{
   var a=ModeInputOutputAudit.es(7);cap(a,"1","2");mixedLine(a,"=");
   var flow=a.hardwareSession().androidFlow();near(1.5,Expression.eval(flow.grid().text(0,0),a.model().angle()).re);
  });
  test("CW LineIO Spreadsheet physical separator stores mixed fraction",()->{
   var a=ModeInputOutputAudit.cw("Spreadsheet");a.model().selectInputOutput(2);mixedLine(a,"EXE");
   near(1.5,a.hardwareSession().androidFlow().sheet().displayed("A1"));TableSheetEnterAudit.at(a,1,0);
  });
  test("CW LineIO Table x mixed fraction commits and advances",()->{
   var a=ModeInputOutputAudit.cw("Table");a.model().selectInputOutput(2);a.model().defineFunction(true,"x^2");a.hardwareSession().synchronizeDefinedFunctions(true);
   mixedLine(a,"EXE");near(1.5,Double.parseDouble(a.hardwareSession().androidFlow().numberTable().value(0,0)));
   near(2.25,Double.parseDouble(a.hardwareSession().androidFlow().numberTable().value(0,1)));TableSheetEnterAudit.at(a,1,0);
  });
  test("CW LineIO Statistics editor mixed fraction commits and advances",()->{
   var a=ModeInputOutputAudit.cw("Statistics");a.model().selectInputOutput(2);cap(a,"EXE");mixedLine(a,"EXE");
   near(1.5,a.hardwareSession().statisticsTable().value(0,0));
  });
  test("CW LineIO Equation coefficients preserve mixed fraction",()->{
   var a=ModeInputOutputAudit.cw("Equation");a.model().selectInputOutput(2);ModeInputOutputAudit.row(a,1);ModeInputOutputAudit.row(a,0);
   mixedLine(a,"EXE");near(1.5,Expression.eval(a.hardwareSession().androidFlow().grid().text(0,0),a.model().angle()).re);
  });
 }
 public static void main(String[] args)throws Exception{SwingUtilities.invokeAndWait(StructuredFractionAudit::run);System.out.println("STRUCTURED FRACTIONS "+passed+"/"+(passed+failures.size()));System.exit(failures.isEmpty()?0:1);}
}
