package com.novacalc.desktop;
import com.novacalc.app.math.*;
import javax.swing.SwingUtilities;
import java.nio.file.*;
import static com.novacalc.desktop.DisplayAndArtworkAudit.*;
import static com.novacalc.desktop.ModeInputOutputAudit.*;
import static com.novacalc.desktop.StudioHardwareUseTest.cap;
/** Distinguish an operator entered inside an exponent template from the same
 * operator entered after leaving it. Original CW priority level 3. */
public final class PhysicalPowerPostfixAudit{
 static void run(Path shots){
  test("CW x² followed by engineering kilo applies to result (4k), not exponent",()->{
   var a=fresh(CalculatorProfile.CW);cap(a,"2","x²");EngineeringSymbolAudit.symbol(a,5);cap(a,"EXE");near(4000,a.model().answer().re);paintNamed(a,shots,"CW-power-postfix-kilo");
  });
  test("CW power template followed by factorial applies outside exponent",()->{
   var a=fresh(CalculatorProfile.CW);cap(a,"2","xʸ","3","RIGHT","CATALOG");row(a,1);row(a,1);cap(a,"EXE");near(40320,a.model().answer().re);
  });
  test("ES power template followed by factorial applies outside exponent",()->{
   var a=fresh(CalculatorProfile.ES);cap(a,"2","xʸ","3","RIGHT","SHIFT","x⁻¹","=");near(40320,a.model().answer().re);
  });
  test("CW nested inside exponent versus successive powers remain distinct",()->{
   var a=fresh(CalculatorProfile.CW);cap(a,"2","xʸ","3","x²","EXE");near(512,a.model().answer().re);
   cap(a,"AC","2","xʸ","3","RIGHT","x²","EXE");near(64,a.model().answer().re);
  });
  test("CW negative before exponent still follows documented -2²=-4",()->{
   var a=fresh(CalculatorProfile.CW);cap(a,"SHIFT","−","2","x²","EXE");near(-4,a.model().answer().re);
  });
 }
 public static void main(String[] args)throws Exception{Path p=args.length==0?null:Files.createDirectories(Path.of(args[0]));SwingUtilities.invokeAndWait(()->run(p));System.out.println("POWER POSTFIX "+passed+"/"+(passed+failures.size()));System.exit(failures.isEmpty()?0:1);}
}
