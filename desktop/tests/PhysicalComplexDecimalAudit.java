package com.novacalc.desktop;
import com.novacalc.app.math.*;
import javax.swing.SwingUtilities;
import java.math.*;
import java.nio.file.*;
import static com.novacalc.desktop.DisplayAndArtworkAudit.*;
/** User-visible hidden-component cancellation, functions and memory. */
public final class PhysicalComplexDecimalAudit {
 static SwingLauncher complex(CalculatorProfile p){var a=fresh(p);a.model().selectMode(p==CalculatorProfile.CW?"Complex":"CMPLX");return a;}
 static void value(SwingLauncher a,String expr,String re,String im){
  a.model().setInput(expr);a.model().evaluate();demand(a.model().errorState()==null,expr+" error "+a.model().fullResult());
  Complex c=a.model().answer();
  BigDecimal r=c.realDecimalValue()!=null?c.realDecimalValue():BigDecimal.valueOf(c.re);
  BigDecimal i=c.imaginaryDecimalValue()!=null?c.imaginaryDecimalValue():BigDecimal.valueOf(c.im);
  demand(r.compareTo(new BigDecimal(re))==0&&i.compareTo(new BigDecimal(im))==0,expr+" expected "+re+" + "+im+"i got "+a.model().exactAnswer());
 }
 static void run(){
  test("CW complex addition preserves 23-digit real and imaginary cancellation",()->{
    var a=complex(CalculatorProfile.CW);
    value(a,"(100000000000000000001+i)-100000000000000000000","1","1");
    value(a,"(1+100000000000000000001i)-100000000000000000000i","1","1");
  });
  test("ES complex fractional cancellation uses 15-digit model, not binary64 artifacts",()->{
   var a=complex(CalculatorProfile.ES);value(a,"(.999999999999999+i)-1","-1e-15","1");value(a,"(1+.999999999999999i)-i","1","-1e-15");
  });
  test("CW complex ReP, ImP and conjugation retain hidden components",()->{
   var a=complex(CalculatorProfile.CW);value(a,"re(100000000000000000001+i)-100000000000000000000","1","0");
   value(a,"im(1+100000000000000000001i)-100000000000000000000","1","0");
   value(a,"conj(100000000000000000001+i)-100000000000000000000","1","-1");
  });
  test("CW complex hidden components retained by Ans, variable and saved state",()->{
   var a=complex(CalculatorProfile.CW);a.model().setInput("100000000000000000001+100000000000000000002i");a.model().evaluate();
   a.model().storeVariable("a",a.model().answer());
   Path state=Files.createTempDirectory("arcmath-complex-state").resolve("state.properties");new DesktopStateStore(state).save(a.model());
   var restored=new DesktopModel();demand(new DesktopStateStore(state).load(restored),"state load");
   var b=SwingLauncher.offscreen(restored);b.model().selectMode("Complex");
   value(b,"a-100000000000000000000-100000000000000000000i","1","2");
  });
  test("CW polar multiplication can recover small component after intermediate underflow",()->{
   var a=complex(CalculatorProfile.CW);a.model().setInput("1e99∠1e-99");a.model().evaluate();
   demand(a.model().errorState()==null&&Math.abs(a.model().answer().im-.0174532925199433)<1e-14,"tiny polar angle lost: "+a.model().exactAnswer());
  });
 }
 public static void main(String[] args)throws Exception{SwingUtilities.invokeAndWait(PhysicalComplexDecimalAudit::run);System.out.println("COMPLEX DECIMAL "+passed+"/"+(passed+failures.size()));System.exit(failures.isEmpty()?0:1);}
}
