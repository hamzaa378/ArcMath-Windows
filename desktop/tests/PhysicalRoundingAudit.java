package com.novacalc.desktop;
import com.novacalc.app.math.*;
import javax.swing.SwingUtilities;
import static com.novacalc.desktop.DisplayAndArtworkAudit.*;
import static com.novacalc.desktop.StudioHardwareUseTest.*;
import static com.novacalc.desktop.ModeInputOutputAudit.*;
public class PhysicalRoundingAudit {
 static void close(double expected,double actual){demand(Math.abs(expected-actual)<1e-11*Math.max(1,Math.abs(expected)),"expected "+expected+" got "+actual);}
 static void val(SwingLauncher a,String expression,double expected){
   a.model().setInput(expression);a.model().evaluate();demand(a.model().errorState()==null,"calculation error "+expression+" "+a.model().fullResult());close(expected,a.model().answer().re);
 }
 static void run(){
  for(CalculatorProfile profile:new CalculatorProfile[]{CalculatorProfile.CW,CalculatorProfile.ES}){
   test(profile+" manual FIX3: ordinary 10÷3×3=10 vs Rnd(10÷3)×3=9.999",()->{
    var a=fresh(profile);a.model().setFormat(DisplayFormat.Mode.FIX,3);
    val(a,"10/3*3",10);equalsText("10.000",a.model().fullResult());
    val(a,"rnd(10/3)*3",9.999);equalsText("9.999",a.model().fullResult());
   });
   test(profile+" SCI and Norm rounded value, locale doesn't affect arithmetic",()->{
    var a=fresh(profile);a.model().setFormat(DisplayFormat.Mode.SCI,3);val(a,"rnd(12345)",12300);
    a.model().setFormat(DisplayFormat.Mode.NORM2,4);val(a,"rnd(1.23456789056)",1.234567891);
    a.model().format().setDecimalComma(true);a.model().setFormat(DisplayFormat.Mode.FIX,2);val(a,"rnd(-1.235)",-1.24);
   });
  }
  test("ES physical SHIFT 0 Rnd uses current FIX setting",()->{
   var a=fresh(CalculatorProfile.ES);a.model().setFormat(DisplayFormat.Mode.FIX,3);
   cap(a,"SHIFT","0","1","0","÷","3",")","×","3","=");
   demand(a.model().errorState()==null,"key result "+a.model().input());close(9.999,a.model().answer().re);
  });
  test("CW registered function Rnd inherits display context",()->{
   var b=fresh(CalculatorProfile.CW);b.model().setFormat(DisplayFormat.Mode.FIX,3);
   b.model().defineFunction(true,"rnd(x/3)*3");val(b,"f(10)",9.999);
  });
  test("CW and ES small imaginary values are not silently discarded from visible results",()->{
   for(CalculatorProfile profile:new CalculatorProfile[]{CalculatorProfile.CW,CalculatorProfile.ES}){
     var a=fresh(profile);a.model().selectMode(profile==CalculatorProfile.CW?"Complex":"CMPLX");
     a.model().setInput("1+1E-15*i");a.model().evaluate();
     demand(a.model().answer().im!=0&&a.model().fullResult().contains("i"),profile+" result "+a.model().fullResult());
   }
  });
 }
 public static void main(String[] args)throws Exception{SwingUtilities.invokeAndWait(PhysicalRoundingAudit::run);System.out.println("ROUNDING "+passed+"/"+(passed+failures.size()));System.exit(failures.isEmpty()?0:1);}
}
