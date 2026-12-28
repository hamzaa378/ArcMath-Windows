package com.novacalc.desktop;
import com.novacalc.app.math.*;
import javax.swing.SwingUtilities;
import java.nio.file.*;
import static com.novacalc.desktop.DisplayAndArtworkAudit.*;
import static com.novacalc.desktop.ModeInputOutputAudit.*;
import static com.novacalc.desktop.StudioHardwareUseTest.cap;
/** Original priority group 3: fixed square, cube, reciprocal, factorial,
 * engineering suffix. Fixed power keys are atomic in LineIO, distinct from
 * typing an arbitrary exponent. Natural results use Ans for postfix entry. */
public final class PhysicalLinearPowerAudit{
 static SwingLauncher line(CalculatorProfile p){var a=fresh(p);a.model().selectInputOutput(2);return a;}
 static void run(Path shots){
  test("CW LineI x² then kilo applies suffix to powered result",()->{
   var a=line(CalculatorProfile.CW);cap(a,"2","x²");EngineeringSymbolAudit.symbol(a,5);cap(a,"EXE");near(4000,a.model().answer().re);paintNamed(a,shots,"CW-linear-power-kilo");
  });
  test("CW LineI x² then factorial uses left-to-right fixed postfix precedence",()->{
   var a=line(CalculatorProfile.CW);cap(a,"2","x²","CATALOG");row(a,1);row(a,1);cap(a,"EXE");near(24,a.model().answer().re);
  });
  test("ES LineIO x² then factorial uses left-to-right fixed postfix precedence",()->{
   var a=line(CalculatorProfile.ES);cap(a,"2","x²","SHIFT","x⁻¹","=");near(24,a.model().answer().re);
  });
  test("ES LineIO shifted cube then factorial applies factorial to 8",()->{
   var a=line(CalculatorProfile.ES);cap(a,"2","SHIFT","x²","SHIFT","x⁻¹","=");near(40320,a.model().answer().re);
  });
  test("CW and ES LineIO successive fixed square operations are distinct",()->{
   for(var p:new CalculatorProfile[]{CalculatorProfile.CW,CalculatorProfile.ES}){var a=line(p);cap(a,"2","x²","x²",p==CalculatorProfile.CW?"EXE":"=");near(16,a.model().answer().re);}
  });
  test("CW and ES fixed power token deletes in a single DEL and displays its superscript",()->{
   for(var p:new CalculatorProfile[]{CalculatorProfile.CW,CalculatorProfile.ES}){var a=line(p);cap(a,"3","x²");equalsText("3²",a.model().lcdInput());cap(a,"DEL");equalsText("3",a.model().lcdInput());}
  });
  test("CW and ES MathI square following result starts from Ans",()->{
   for(var p:new CalculatorProfile[]{CalculatorProfile.CW,CalculatorProfile.ES}){var a=fresh(p);String exe=p==CalculatorProfile.CW?"EXE":"=";cap(a,"3","+","2",exe,"x²",exe);near(25,a.model().answer().re);}
  });
  test("CW LineI Spreadsheet fixed square then factorial commits 24",()->{
   var a=cw("Spreadsheet");a.model().selectInputOutput(2);cap(a,"2","x²","CATALOG");StructuredNaturalFunctionAudit.select(a,"Probability");StructuredNaturalFunctionAudit.select(a,"Factorial(!)");cap(a,"EXE");
   near(24,hw(a).androidFlow().sheet().displayed("A1"));
  });
  test("ES STAT forced LineIO fixed power and factorial store 24",()->{
   var a=es(2);cap(a,"1","2","x²","SHIFT","x⁻¹","=");near(24,hw(a).statisticsTable().value(0,0));
  });
  test("CW Statistics natural square continues from last scalar result",()->{
   var a=cw("Statistics");cap(a,"EXE","EXE");row(a,1);cap(a,"3","+","2","EXE","x²","EXE");near(25,a.model().answer().re);
  });
  test("CW Matrix LineI scalars with atomic fixed powers and matrix scale",()->{
   var a=cw("Matrix");a.model().selectInputOutput(2);a.model().storeMatrixDecimal("MatA",new java.math.BigDecimal[][]{{java.math.BigDecimal.valueOf(2)}});
   RegisterScalarContextAudit.mat(a,"2"+PhysicalPowerToken.token(2)+"!*MatA","48");
  });
  test("CW and ES fixed reciprocal follows prior result",()->{
   var cw=fresh(CalculatorProfile.CW);cap(cw,"2","+","3","EXE","SHIFT","xʸ","EXE");near(.2,cw.model().answer().re);
   var es=fresh(CalculatorProfile.ES);cap(es,"2","+","3","=","x⁻¹","=");near(.2,es.model().answer().re);
  });
  test("CW and ES LineIO square following result starts from Ans",()->{
   for(var p:new CalculatorProfile[]{CalculatorProfile.CW,CalculatorProfile.ES}){var a=line(p);String exe=p==CalculatorProfile.CW?"EXE":"=";cap(a,"3","+","2",exe,"x²",exe);near(25,a.model().answer().re);}
  });
 }
 public static void main(String[]args)throws Exception{Path p=args.length==0?null:Files.createDirectories(Path.of(args[0]));SwingUtilities.invokeAndWait(()->run(p));System.out.println("LINEAR POWER "+passed+"/"+(passed+failures.size()));System.exit(failures.isEmpty()?0:1);}
}
