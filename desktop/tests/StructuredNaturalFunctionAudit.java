package com.novacalc.desktop;
import com.novacalc.app.math.*;
import java.nio.file.*;
import java.util.*;
import javax.swing.SwingUtilities;
import static com.novacalc.desktop.DisplayAndArtworkAudit.*;
import static com.novacalc.desktop.ModeInputOutputAudit.*;
import static com.novacalc.desktop.StudioHardwareUseTest.cap;
/** Test published MathI root/logarithm/calculus template key routes in active physical editors. */
public final class StructuredNaturalFunctionAudit {
 static Path shots;
 static void select(SwingLauncher a,String label){
  var menu=a.hardwareSession().view().lines;
  int i=Arrays.asList(menu).indexOf(label);demand(i>=0,"missing "+label+" in "+Arrays.toString(menu));row(a,i);
 }
 static void root(SwingLauncher a,String exe)throws Exception{cap(a,"√","9","RIGHT","+","1");paintNamed(a,shots,a.model().mode()+"-root-draft");cap(a,exe);}
 static void log(SwingLauncher a,String exe)throws Exception{cap(a,"log□","2","RIGHT","1","6");paintNamed(a,shots,a.model().mode()+"-log-draft");cap(a,exe);}
 static void run(){
  test("CW Spreadsheet root template automatically closes and can continue after RIGHT",()->{var a=cw("Spreadsheet");root(a,"EXE");near(4,hw(a).androidFlow().sheet().displayed("A1"));});
  test("CW Spreadsheet implicit coefficient before root keeps template boundary",()->{
    var a=cw("Spreadsheet");cap(a,"2","√","9",")","+","1","EXE");near(7,hw(a).androidFlow().sheet().displayed("A1"));
  });
  test("CW Table x log base template keeps one numeric cell",()->{var a=cw("Table");a.model().defineFunction(true,"x^2");hw(a).synchronizeDefinedFunctions(true);log(a,"EXE");near(4,Double.parseDouble(hw(a).androidFlow().numberTable().value(0,0)));near(16,Double.parseDouble(hw(a).androidFlow().numberTable().value(0,1)));});
  test("CW Equation coefficient log template remains one selected data cell",()->{var a=cw("Equation");row(a,1);row(a,0);log(a,"EXE");near(4,Expression.eval(hw(a).androidFlow().grid().text(0,0),a.model().angle()).re);});
  test("CW Inequality root template continues correctly",()->{var a=cw("Inequality");row(a,0);row(a,0);root(a,"EXE");near(4,Expression.eval(hw(a).androidFlow().grid().text(0,0),a.model().angle()).re);});
  test("CW Statistics editor log template stores one sample",()->{var a=cw("Statistics");cap(a,"EXE");log(a,"EXE");near(4,hw(a).statisticsTable().value(0,0));});
  test("CW Statistics Calc root template continues outside root",()->{var a=cw("Statistics");cap(a,"EXE","EXE");row(a,1);root(a,"EXE");near(4,a.model().answer().re);});
  test("CW Distribution normal density x root before next parameter",()->{var a=cw("Distribution");row(a,2);root(a,"EXE");cap(a,"EXE","EXE","EXE");near(0.00013383022576488537,a.model().answer().re);});
  test("CW Matrix grid root template stores a single value",()->{var a=cw("Matrix");cap(a,"VARIABLE");row(a,0);row(a,2);root(a,"EXE");near(4,a.model().storedMatrices.get("MatA")[0][0]);});
  test("CW Vector calculation log template returns scalar",()->{var a=cw("Vector");cap(a,"AC");log(a,"EXE");near(4,a.model().answer().re);});
  test("ES Table f(x) root template closes on RIGHT",()->{var a=es(6);root(a,"=");cap(a,"=","=","=");near(4,Double.parseDouble(hw(a).androidFlow().numberTable().value(0,1)));});
  test("CW Spreadsheet catalog summation enters natural slots and stores 6",()->{
    var a=cw("Spreadsheet");cap(a,"1","DEL","CATALOG");select(a,"Func Analysis");select(a,"Summation(Σ)");
    cap(a,"SHIFT","0","DOWN","1","UP","3");paintNamed(a,shots,"CW-sheet-summation");cap(a,"EXE");near(6,hw(a).androidFlow().sheet().displayed("A1"));
  });
 }
 public static void main(String[] args)throws Exception{if(args.length>0)shots=Files.createDirectories(Path.of(args[0]));SwingUtilities.invokeAndWait(StructuredNaturalFunctionAudit::run);System.out.println("STRUCTURED FUNCTION "+passed+"/"+(passed+failures.size()));System.exit(failures.isEmpty()?0:1);}
}
