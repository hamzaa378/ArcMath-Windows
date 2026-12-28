package com.novacalc.desktop;
import com.novacalc.app.math.*;
import javax.swing.SwingUtilities;
import java.nio.file.*;
import static com.novacalc.desktop.DisplayAndArtworkAudit.*;
import static com.novacalc.desktop.ModeInputOutputAudit.*;
import static com.novacalc.desktop.StudioHardwareUseTest.cap;
public final class CwScientificTokenAudit{
 static void convert(SwingLauncher a,int cat,int entry){cap(a,"CATALOG");row(a,7);row(a,cat);row(a,entry);}
 static void constant(SwingLauncher a,int cat,int entry){cap(a,"CATALOG");row(a,6);row(a,cat);row(a,entry);}
 static void run(Path shots){
  test("CW original c constant uses its own symbol, not a raw number",()->{
   var a=fresh(CalculatorProfile.CW);constant(a,0,2);equalsText("c",a.model().lcdInput());demand(a.model().input().length()==1,"not atomic");cap(a,"EXE");near(299792458,a.model().answer().re);paintNamed(a,shots,"CW-scientific-c");
  });
  test("CW constant deletion removes the complete symbol and implicit multiplication works",()->{
   var a=fresh(CalculatorProfile.CW);cap(a,"2");constant(a,0,2);cap(a,"DEL");equalsText("2",a.model().input());
   constant(a,0,2);cap(a,"EXE");near(599584916,a.model().answer().re);
  });
  test("CW unit conversion has published priority before addition and preserves raw LCD label through edits",()->{
   var a=fresh(CalculatorProfile.CW);cap(a,"1","+","2");convert(a,0,0);equalsText("1+2in→cm",a.model().lcdInput());
   cap(a,"+","1","EXE");near(7.08,a.model().answer().re);equalsText("1+2in→cm+1",a.model().lcdInput());
   paintNamed(a,shots,"CW-conversion-precedence");
  });
  test("CW original 5 cm to inches in LineIO, one DEL removes the whole conversion",()->{
   var a=fresh(CalculatorProfile.CW);a.model().selectInputOutput(2);cap(a,"5");convert(a,0,1);equalsText("5cm→in",a.model().lcdInput());
   demand(a.model().input().length()==2,"not a single unit token");cap(a,"EXE");near(5/2.54,a.model().answer().re);
   paintNamed(a,shots,"CW-5cm-inches");cap(a,"LEFT","DEL");equalsText("5",a.model().input());
  });
  test("CW conversion after prior answer applies to Ans, not unparenthesized original draft",()->{
   var a=fresh(CalculatorProfile.CW);cap(a,"2","+","3","EXE");convert(a,0,0);equalsText("Ansin→cm",a.model().lcdInput());cap(a,"EXE");near(12.7,a.model().answer().re);
  });
  test("CW defining equation conversion stays in f(x) and has correct priority",()->{
   var a=fresh(CalculatorProfile.CW);cap(a,"2","+","3","FUNCTION");row(a,0);cap(a,"1","+","x");convert(a,0,0);cap(a,"EXE");
   demand(!a.model().tableF.isEmpty(),"function not registered");equalsText("2+3",a.model().input());
   a.model().setInput("f(2)");a.model().evaluate();near(6.08,a.model().answer().re);
  });
 }
 public static void main(String[] args)throws Exception{Path p=args.length==0?null:Files.createDirectories(Path.of(args[0]));SwingUtilities.invokeAndWait(()->run(p));System.out.println("CW SCIENTIFIC TOKEN "+passed+"/"+(passed+failures.size()));System.exit(failures.isEmpty()?0:1);}
}
