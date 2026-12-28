package com.novacalc.desktop;
import com.novacalc.app.math.*;
import javax.swing.SwingUtilities;
import java.nio.file.*;
import static com.novacalc.desktop.DisplayAndArtworkAudit.*;
import static com.novacalc.desktop.StudioHardwareUseTest.cap;
public final class StructuredNaturalFractionAudit {
 static void near(double want,double actual){StructuredFractionAudit.near(want,actual);}
 static Path shots;
 static void mixed(SwingLauncher a,String exe)throws Exception{cap(a,"SHIFT","a b/c","1","RIGHT","1","DOWN","2");paintNamed(a,shots,a.model().mode().replaceAll("[^a-zA-Z0-9]+","-")+"-"+a.model().profile()+"-fraction-draft");cap(a,exe);}
 static void run(){
  test("CW MathI Spreadsheet mixed fraction template commits exact constant",()->{
   var a=ModeInputOutputAudit.cw("Spreadsheet");mixed(a,"EXE");
   near(1.5,a.hardwareSession().androidFlow().sheet().displayed("A1"));TableSheetEnterAudit.at(a,1,0);
  });
  test("CW MathI Table x mixed fraction template commits and advances",()->{
   var a=ModeInputOutputAudit.cw("Table");a.model().defineFunction(true,"x^2");a.hardwareSession().synchronizeDefinedFunctions(true);
   mixed(a,"EXE");near(1.5,Double.parseDouble(a.hardwareSession().androidFlow().numberTable().value(0,0)));
   near(2.25,Double.parseDouble(a.hardwareSession().androidFlow().numberTable().value(0,1)));TableSheetEnterAudit.at(a,1,0);
  });
  test("CW MathI Equation coefficients support mixed fraction entry without leaving data cell",()->{
   var a=ModeInputOutputAudit.cw("Equation");ModeInputOutputAudit.row(a,1);ModeInputOutputAudit.row(a,0);mixed(a,"EXE");
   near(1.5,Expression.eval(a.hardwareSession().androidFlow().grid().text(0,0),a.model().angle()).re);
  });
  test("CW MathI Statistics editor mixed fraction stored in one sample",()->{
   var a=ModeInputOutputAudit.cw("Statistics");cap(a,"EXE");mixed(a,"EXE");
   near(1.5,a.hardwareSession().statisticsTable().value(0,0));
  });
  test("CW MathI Statistics Calc mixed fraction remains one expression",()->{
   var a=ModeInputOutputAudit.cw("Statistics");cap(a,"EXE","EXE");ModeInputOutputAudit.row(a,1);mixed(a,"EXE");
   near(1.5,a.model().answer().re);
  });
  test("ES MathI Table f(x) mixed fraction stores exact function",()->{
   var a=ModeInputOutputAudit.es(6);mixed(a,"=");cap(a,"=","=","=");
   var grid=a.hardwareSession().view().grid;demand(grid!=null,"table result not generated");
   near(1.5,Double.parseDouble(a.hardwareSession().androidFlow().numberTable().value(0,1)));
  });
 }
 public static void main(String[] args)throws Exception{if(args.length>0)shots=Files.createDirectories(Path.of(args[0]));SwingUtilities.invokeAndWait(StructuredNaturalFractionAudit::run);System.out.println("STRUCTURED NATURAL "+passed+"/"+(passed+failures.size()));System.exit(failures.isEmpty()?0:1);}
}
