package com.novacalc.desktop;
import com.novacalc.app.math.*;
import java.nio.file.*;
import java.math.BigDecimal;
import javax.swing.SwingUtilities;
import static com.novacalc.desktop.DisplayAndArtworkAudit.*;
import static com.novacalc.desktop.StudioHardwareUseTest.*;
/** Documented internal-digit approximation for deterministic real arithmetic.
 * These are decimal-model checks, not measurements of Casio firmware. */
public class PhysicalDecimalPrecisionAudit {
 static void calc(SwingLauncher a,String expression,double expected){
  a.model().setInput(expression);a.model().evaluate();
  demand(a.model().errorState()==null&&a.model().answer().re==expected,expression+" expected "+expected+" got "+a.model().fullResult());
 }
 static void run(){
  test("CW 23-digit cancellation vs ES 15-digit cancellation",()->{
   var a=fresh(CalculatorProfile.CW);calc(a,"1E22+1-1E22",1);calc(a,"1E20+123-1E20",123);
   calc(a,"1E23+1-1E23",0);
   var b=fresh(CalculatorProfile.ES);calc(b,"1E14+1-1E14",1);calc(b,"1E15+1-1E15",0);
  });
  test("CW Ans retains low digits not shown on LCD, then variable Store and recall",()->{
   var a=fresh(CalculatorProfile.CW);calc(a,"1E22+1",1e22);
   demand(a.model().fullResult().contains("E+22"),"LCD should still have only ten digits");
   ReleaseEquivalenceFixTest.storeA(a);
   calc(a,"Ans-1E22",1);calc(a,"A-1E22",1);
  });
  test("CW and ES decimal division preserves model-specific significant digits",()->{
   var a=fresh(CalculatorProfile.CW);a.model().setInput("10/3");a.model().evaluate();
   demand(a.model().exactAnswer().startsWith("3.3333333333333333333333"),"CW digits "+a.model().exactAnswer());
   var b=fresh(CalculatorProfile.ES);b.model().setInput("10/3");b.model().evaluate();
   demand(b.model().exactAnswer().equals("3.33333333333333"),"ES digits "+b.model().exactAnswer());
  });
  test("Physical memory save/load retains CW hidden digits with backwards-compatible real field",()->{
   var a=fresh(CalculatorProfile.CW);calc(a,"1E22+1",1e22);
   a.model().storeVariable("A",a.model().answer());Path tmp=Files.createTempDirectory("arcmath-prec-");
   try{
    var store=new DesktopStateStore(tmp.resolve("state.properties"));store.save(a.model());
    DesktopModel m=new DesktopModel();demand(store.load(m),"state not loaded");
    m.setInput("Ans-1E22");m.evaluate();demand(m.answer().re==1,"Ans lost after reload "+m.fullResult());
    m.setInput("A-1E22");m.evaluate();demand(m.answer().re==1,"A lost after reload "+m.fullResult());
   }finally{try(var paths=Files.walk(tmp)){for(Path f:paths.sorted(java.util.Comparator.reverseOrder()).toList())Files.deleteIfExists(f);}}
  });
  test("Physical exact-decimal intermediate beyond exponent maximum raises Math ERROR and preserves Ans",()->{
   var a=fresh(CalculatorProfile.CW);calc(a,"7",7);
   a.model().setInput("9.999999999E99+1E80");a.model().evaluate();equalsText("Math ERROR",a.model().fullResult());
   demand(a.model().answer().re==7,"Ans overwritten");
  });
  test("ES memory arithmetic and rounding limit, Advanced retains binary64 path",()->{
   var a=fresh(CalculatorProfile.ES);calc(a,"1E14+1",100000000000001d);a.model().storeVariable("M",a.model().answer());
   calc(a,"M-1E14",1);
   var b=fresh(CalculatorProfile.ENHANCED);calc(b,"1E22+1-1E22",0);
  });
 }
 public static void main(String[] args)throws Exception{SwingUtilities.invokeAndWait(PhysicalDecimalPrecisionAudit::run);System.out.println("DECIMAL "+passed+"/"+(passed+failures.size()));System.exit(failures.isEmpty()?0:1);}
}
