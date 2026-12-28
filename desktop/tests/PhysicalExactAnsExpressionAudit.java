package com.novacalc.desktop;
import com.novacalc.app.math.*;
import javax.swing.SwingUtilities;
import static com.novacalc.desktop.DisplayAndArtworkAudit.*;
import static com.novacalc.desktop.ModeInputOutputAudit.*;
import static com.novacalc.desktop.StudioHardwareUseTest.cap;
/** Source-proven exact Ans and variable arithmetic must retain symbolic
 * output without misrepresenting a merely close decimal. */
public class PhysicalExactAnsExpressionAudit {
 static void run(){
  test("CW direct Ans recall preserves last exact root",()->{
   var a=fresh(CalculatorProfile.CW);cap(a,"√","2","EXE","AC","Ans","EXE");equalsText("√2",a.model().fullResult());
  });
  test("CW exact fraction variable arithmetic retains rational form",()->{
   var a=fresh(CalculatorProfile.CW);cap(a,"1","÷","3","EXE","VARIABLE");row(a,0);row(a,0);
   cap(a,"AC","SHIFT","4","+","1","÷","3","EXE");equalsText("2/3",a.model().fullResult());
  });
  test("CW stored radical arithmetic preserves exact symbolic form",()->{
   var a=fresh(CalculatorProfile.CW);cap(a,"√","2","EXE","VARIABLE");row(a,0);row(a,0);
   cap(a,"AC","2","×","SHIFT","4","EXE");equalsText("2√2",a.model().fullResult());
  });
  test("CW symbolic memory combines with exact integer memory while preserving numeric answer",()->{
   var a=fresh(CalculatorProfile.CW);cap(a,"√","2","EXE","VARIABLE");row(a,0);row(a,0);
   a.model().storeVariable("B",Complex.physicalDecimal(new java.math.BigDecimal("2"),false));
   a.model().setInput("A+B");a.model().evaluate();equalsText("2+√2",a.model().fullResult());
   demand(Math.abs(a.model().answer().re-(2+Math.sqrt(2)))<1e-14,"numeric answer changed");
  });
  test("CW Ans exact form survives an error, switch, and saved state",()->{
   var a=fresh(CalculatorProfile.CW);cap(a,"1","÷","3","EXE");a.model().setInput("1/0");a.model().evaluate();
   a.model().clearEntry();a.model().setInput("Ans");a.model().evaluate();equalsText("1/3",a.model().fullResult());
   a.model().switchCalculatorProfile(CalculatorProfile.ES);a.model().switchCalculatorProfile(CalculatorProfile.CW);
   java.nio.file.Path d=java.nio.file.Files.createTempDirectory("exact-ans");
   try{
    var store=new DesktopStateStore(d.resolve("state.properties"));store.save(a.model());DesktopModel loaded=new DesktopModel();demand(store.load(loaded),"load state");
    loaded.setInput("Ans+1/3");loaded.evaluate();equalsText("2/3",loaded.fullResult());
    loaded.reset(1);loaded.setInput("Ans");loaded.evaluate();equalsText("0",loaded.fullResult());
   }finally{try(var stream=java.nio.file.Files.list(d)){for(var path:stream.toList())java.nio.file.Files.delete(path);}java.nio.file.Files.delete(d);}
  });
  test("CW mode result and overwritten Ans clear stale symbolic provenance",()->{
   var a=fresh(CalculatorProfile.CW);cap(a,"√","2","EXE");a.model().acceptModeScalar(1.4142135623730951);
   a.model().setInput("Ans");a.model().evaluate();demand(!a.model().fullResult().contains("√"),"stale radical after mode answer");
   a.model().setInput("1/3");a.model().evaluate();a.model().restoreAnswer(Complex.real(.3333333333333333));
   a.model().setInput("Ans");a.model().evaluate();demand(!a.model().fullResult().contains("/"),"stale fraction after restored answer");
  });
  test("CW locally bound calculus variable is never replaced by stored x",()->{
   var a=fresh(CalculatorProfile.CW);a.model().setInput("sqrt(2)");a.model().evaluate();a.model().storeVariableExact("x",a.model().answer(),"√2");
   a.model().setInput("sigma(x,1,3)");a.model().evaluate();demand(a.model().answer().re==6,"bound x replaced");
   a.model().setInput("1E-3+x");a.model().evaluate();demand(Math.abs(a.model().answer().re-(Math.sqrt(2)+.001))<1e-14,"scientific E replaced");
  });
  test("Ordinary decimal near 1/3 is not reconstructed as exact rational from variable",()->{
   var a=fresh(CalculatorProfile.CW);a.model().setInput("0.3333333333333333333");a.model().evaluate();cap(a,"VARIABLE");row(a,0);row(a,0);
   cap(a,"AC","SHIFT","4","EXE");demand(!a.model().fullResult().contains("/"),"invented fraction");
  });
 }
 public static void main(String[] args)throws Exception{SwingUtilities.invokeAndWait(PhysicalExactAnsExpressionAudit::run);System.out.println("EXACT ANS/EXPR "+passed+"/"+(passed+failures.size()));System.exit(failures.isEmpty()?0:1);}
}
