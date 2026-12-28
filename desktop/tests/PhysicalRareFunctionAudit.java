package com.novacalc.desktop;
import com.novacalc.app.math.*;
import javax.swing.SwingUtilities;
import static com.novacalc.desktop.DisplayAndArtworkAudit.*;
public class PhysicalRareFunctionAudit {
 static void calc(SwingLauncher a,String expression){a.model().setInput(expression);a.model().evaluate();demand(a.model().errorState()==null,expression+" "+a.model().fullResult());}
 static void near(SwingLauncher a,String expression,double expected){
   calc(a,expression);double value=a.model().answer().re;demand(Math.abs(value-expected)<=Math.max(1e-98,Math.abs(expected)*2e-10),expression+" expected "+expected+" got "+a.model().exactAnswer());
 }
 static void error(SwingLauncher a,String expression){a.model().setInput("7");a.model().evaluate();a.model().setInput(expression);a.model().evaluate();
  equalsText("Math ERROR",a.model().fullResult());demand(a.model().answer().re==7,"Ans overwritten");}
 static void run(){
  test("CW exact degree and gradian high-precision angular reduction",()->{
    var a=fresh(CalculatorProfile.CW);a.model().setAngle(Expression.Angle.DEG);
    near(a,"tan(90.00000000000000000001)",-180/Math.PI*1e20);
    near(a,"cos(90.00000000000000000001)",-Math.PI/180*1e-20);
    calc(a,"sin(8999999999.9999999999999)");
    a.model().setAngle(Expression.Angle.GRAD);
    near(a,"tan(100.0000000000000000001)",-200/Math.PI*1e19);error(a,"tan(100)");
  });
  test("CW inverse trig checks exact decimal domain and resolves close boundary",()->{
    var a=fresh(CalculatorProfile.CW);a.model().setAngle(Expression.Angle.RAD);
    error(a,"asin(1.000000000000000000001)");
    near(a,"acos(.99999999999999999999)",Math.sqrt(2e-20));near(a,"asin(1)-π/2",0);
    near(a,"atan(1e99)",Math.PI/2);
  });
  test("CW close-to-one and base-neighbor logarithms",()->{
    var a=fresh(CalculatorProfile.CW);
    near(a,"ln(1.000000000000000000001)",1e-21);
    near(a,"log(1.000000000000000000001,1.000000000000000000002)",2);
    error(a,"log(1,2)");
  });
  test("CW small exponential increment retains physical hidden digits",()->{
    var a=fresh(CalculatorProfile.CW);
    near(a,"exp(1e-20)-1",1e-20);near(a,"exp(-1e-20)-1",-1e-20);
    near(a,"1.000000000000000000001^1e21",Math.E);
  });
  test("Odd integer exponent uses decimal parity; fractional negative bases checked",()->{
    var a=fresh(CalculatorProfile.CW);
    near(a,"(-1)^100000000000000000001",-1);near(a,"(-1)^100000000000000000002",1);
    error(a,"(-2)^2.00000000000000000001");
  });
  test("Both physical models accept documented negative odd indexed roots, including reciprocal index",()->{
    for(var p:new CalculatorProfile[]{CalculatorProfile.CW,CalculatorProfile.ES}){
       var a=fresh(p);near(a,"root(-8,-3)",-.5);near(a,"root(-8,3/2)",4);error(a,"root(-8,2)");
    }
  });
  test("Exact decimal cubic root retains hidden digits on CW",()->{
    var a=fresh(CalculatorProfile.CW);
    near(a,"cbrt(1.000000000000000000003)-1",1e-21);
    near(a,"cbrt(-27)",-3);
  });
 }
 public static void main(String[] args)throws Exception{SwingUtilities.invokeAndWait(PhysicalRareFunctionAudit::run);System.out.println("RARE FUNCTION "+passed+"/"+(passed+failures.size()));System.exit(failures.isEmpty()?0:1);}
}
