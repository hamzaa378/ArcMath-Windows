package com.novacalc.desktop;
import com.novacalc.app.math.*;
import javax.swing.SwingUtilities;
import java.nio.file.*;
import static com.novacalc.desktop.DisplayAndArtworkAudit.*;
import static com.novacalc.desktop.ModeInputOutputAudit.*;
import static com.novacalc.desktop.StudioHardwareUseTest.cap;
public class PhysicalCalculusKeyWorkflowAudit {
 static void run(Path shots){
  test("CW LineIO CATALOG derivative enters inline expression, not a separate modal",()->{
   var a=fresh(CalculatorProfile.CW);a.model().selectInputOutput(2);cap(a,"CATALOG");row(a,0);row(a,0);
   equalsText("diff(",a.model().input());cap(a,"x","x²","SHIFT",")","3",")","EXE");near(6,a.model().answer().re);
  });
  test("CW LineIO CATALOG integral enters inline with explicit numeric bounds",()->{
   var a=fresh(CalculatorProfile.CW);a.model().selectInputOutput(2);cap(a,"CATALOG");row(a,0);row(a,1);
   equalsText("intg(",a.model().input());cap(a,"x","SHIFT",")","0","SHIFT",")","2",")","EXE");near(2,a.model().answer().re);
  });
  test("CW MathI original summation uses DOWN lower bound and UP upper bound",()->{
   var a=fresh(CalculatorProfile.CW);cap(a,"CATALOG");row(a,0);row(a,2);cap(a,"x","+","1","DOWN","1","UP","5");
   equalsText("sigma(x+1,1,5)",a.model().input());paintNamed(a,shots,"CW-summation-native-slots");cap(a,"EXE");near(20,a.model().answer().re);
  });
  test("CW MathI integration from catalog uses DOWN lower and UP upper slots",()->{
   var a=fresh(CalculatorProfile.CW);cap(a,"CATALOG");row(a,0);row(a,1);cap(a,"x","DOWN","0","UP","2");
   equalsText("intg(x,0,2)",a.model().input());paintNamed(a,shots,"CW-integral-native-slots");cap(a,"EXE");near(2,a.model().answer().re);
  });
  test("CW Solver catalog offers derivative and integral, not summation",()->{
   var a=cw("Equation");row(a,2);cap(a,"CATALOG");row(a,1);
   var entries=java.util.Arrays.asList(hw(a).view().lines);
   demand(entries.contains("Derivative(d/dx)")&&entries.contains("Integration(∫)")&&!entries.contains("Summation(Σ)"),"incorrect menu: "+entries);
  });
 }
 public static void main(String[] args)throws Exception{Path p=args.length==0?null:Files.createDirectories(Path.of(args[0]));SwingUtilities.invokeAndWait(()->run(p));System.out.println("CALCULUS KEYS "+passed+"/"+(passed+failures.size()));System.exit(failures.isEmpty()?0:1);}
}
