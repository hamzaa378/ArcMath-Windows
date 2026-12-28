package com.novacalc.desktop;
import com.novacalc.app.math.*;
import javax.swing.SwingUtilities;
import static com.novacalc.desktop.DisplayAndArtworkAudit.*;
public final class PhysicalRangeAudit {
 static void invalid(SwingLauncher a,String expr){
  a.model().setInput("7");a.model().evaluate();a.model().setInput(expr);a.model().evaluate();
  demand(a.model().errorState()!=null&&a.model().fullResult().contains("Math"),expr+" accepted: "+a.model().fullResult());
  demand(a.model().answer().re==7,expr+" changed Ans");
 }
 static void valid(SwingLauncher a,String expr){a.model().setInput(expr);a.model().evaluate();demand(a.model().errorState()==null,expr+" rejected "+a.model().fullResult());}
 static void run(){
  for(var p:new CalculatorProfile[]{CalculatorProfile.CW,CalculatorProfile.ES}){
   test(p+" intermediate overflow detected even when final answer in range",()->{
    var a=fresh(p);invalid(a,"1E99*10/10");invalid(a,"(9E99+9E99)*0");invalid(a,"sqrt(1E100)");valid(a,"1E99/10*10");
   });
   test(p+" trigonometric physical argument boundaries and undefined tangent",()->{
    var a=fresh(p);a.model().setAngle(Expression.Angle.DEG);invalid(a,"sin(9000000000)");valid(a,"sin(8999999999)");invalid(a,"tan(90)");
    a.model().setAngle(Expression.Angle.RAD);invalid(a,"cos(157079632.7)");valid(a,"cos(157079632.6)");
    a.model().setAngle(Expression.Angle.GRAD);invalid(a,"sin(10000000000)");invalid(a,"tan(100)");
   });
   test(p+" hyperbolic and inverse hyperbolic documented argument boundaries",()->{
    var a=fresh(p);invalid(a,"sinh(230.5)");invalid(a,"cosh(230.5)");invalid(a,"asinh(6E99)");invalid(a,"acosh(6E99)");invalid(a,"atanh(0.99999999995)");
    valid(a,"sinh(230)");valid(a,"asinh(4E99)");valid(a,"atanh(.9)");
   });
   test(p+" documented factorial, permutation, combination and zero-power limits",()->{
    var a=fresh(p);invalid(a,"70!");valid(a,"69!");invalid(a,"nPr(10000000000,0)");invalid(a,"nCr(10000000000,1)");invalid(a,"0^0");valid(a,"0^2");
   });
   test(p+" large valid nPr/nCr and RanInt endpoints follow manual ranges",()->{
    var a=fresh(p);valid(a,"nPr(1000,2)");demand(a.model().answer().re==999000,"nPr "+a.model().fullResult());
    valid(a,"nCr(1000,2)");demand(a.model().answer().re==499500,"nCr "+a.model().fullResult());
    valid(a,"ranint(-9999999999,-9999999998)");double n=a.model().answer().re;
    demand(n==-9999999999d||n==-9999999998d,"RanInt "+n);
    invalid(a,"ranint(5,5)");invalid(a,"ranint(0,10000000000)");
   });
   test(p+" negative real powers with odd rational denominator and even-domain rejection",()->{
    var a=fresh(p);valid(a,"(-8)^(1/3)");demand(Math.abs(a.model().answer().re+2)<1e-12,"cube root power");
    valid(a,"(-8)^(2/3)");demand(Math.abs(a.model().answer().re-4)<1e-12,"two thirds power");invalid(a,"(-8)^(1/2)");
   });
   test(p+" pi-form range stops at magnitude 10^6",()->{
    var a=fresh(p);valid(a,"100*pi");demand(a.model().fullResult().contains("π"),"small pi exact result");
    valid(a,"1000000*pi");demand(!a.model().fullResult().contains("π"),"out-of-range pi display "+a.model().fullResult());
   });
  }
  test("Advanced retains ordinary IEEE range beyond physical profiles",()->{
   var a=fresh(CalculatorProfile.ENHANCED);valid(a,"1E99*10/10");demand(a.model().answer().finite(),"advanced compute");valid(a,"sin(9000000000)");
  });
 }
 public static void main(String[] args)throws Exception{SwingUtilities.invokeAndWait(PhysicalRangeAudit::run);System.out.println("PHYSICAL RANGE "+passed+"/"+(passed+failures.size()));System.exit(failures.isEmpty()?0:1);}
}
