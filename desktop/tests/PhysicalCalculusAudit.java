package com.novacalc.desktop;
import com.novacalc.app.math.*;
import javax.swing.SwingUtilities;
import static com.novacalc.desktop.DisplayAndArtworkAudit.*;
import static com.novacalc.desktop.StudioHardwareUseTest.*;
/** Official CW and ES PLUS manual examples and rare range/tolerance cases. */
public class PhysicalCalculusAudit {
 static void value(SwingLauncher a,String expr,double expected,double tol){
  a.model().setInput(expr);a.model().evaluate();
  demand(a.model().errorState()==null&&Math.abs(a.model().answer().re-expected)<=tol*Math.max(1,Math.abs(expected)),
    expr+" expected "+expected+" got "+a.model().fullResult()+" "+a.model().status());
 }
 static void error(SwingLauncher a,String expr,String expected){
  a.model().setInput(expr);a.model().evaluate();equalsText(expected,a.model().fullResult());
 }
 static void run(){
  test("ES LINE manual ∫(1/x²,1,5,1E−7) = .8",()->{
   var a=fresh(CalculatorProfile.ES);a.model().selectInputOutput(2);
   value(a,"intg(1/x^2,1,5,1E-7)",.8,1e-9);
  });
  test("ES LINE manual d/dx(3x²−5x+2,2,1E−12)=7",()->{
   var a=fresh(CalculatorProfile.ES);a.model().selectInputOutput(2);
   value(a,"diff(3*x^2-5*x+2,2,1E-12)",7,1e-9);
  });
  test("ES physical LINE integral key + function/limits/tolerance",()->{
   var a=fresh(CalculatorProfile.ES);a.model().selectInputOutput(2);
   cap(a,"∫","1","÷","ALPHA",")","x²","SHIFT",")","1","SHIFT",")","5","SHIFT",")","1","×10ˣ","(-)","7",")","=");
   demand(a.model().errorState()==null&&Math.abs(a.model().answer().re-.8)<1e-9,"integral key "+a.model().input()+" "+a.model().fullResult());
  });
  test("CW integral manual ∫ln(x), 1,e=1 and reverse interval",()->{
   var a=fresh(CalculatorProfile.CW);value(a,"intg(ln(x),1,exp(1))",1,1e-10);value(a,"intg(ln(x),exp(1),1)",-1,1e-10);
  });
  test("CW and ES RAD derivative sin at pi/2 ≈ 0",()->{
   for(CalculatorProfile p:new CalculatorProfile[]{CalculatorProfile.CW,CalculatorProfile.ES}){
    var a=fresh(p);a.model().setAngle(Expression.Angle.RAD);value(a,"diff(sin(x),π/2)",0,1e-9);
   }
  });
  test("CW allows documented tolerance 1E−22; ES minimum 1E−14",()->{
   var a=fresh(CalculatorProfile.CW);value(a,"intg(x^2,0,1,1E-22)",1.0/3,1e-12);error(a,"intg(x,0,1,1E-23)","Argument ERROR");
   var b=fresh(CalculatorProfile.ES);value(b,"intg(x^2,0,1,1E-14)",1.0/3,1e-12);error(b,"intg(x,0,1,1E-15)","Argument ERROR");
  });
  test("Physical sigma manual range supports long indices above 32-bit",()->{
   var a=fresh(CalculatorProfile.CW);value(a,"sigma(x,2147483648,2147483650)",6442450947d,1e-12);
   value(a,"sigma(x,-9999999999,-9999999997)",-29999999994d,1e-12);
   error(a,"sigma(x,10000000000,10000000000)","Argument ERROR");
  });
  test("Physical sigma bounded cost; history Ans preserved on timeout",()->{
   var a=fresh(CalculatorProfile.ES);value(a,"7",7,0);error(a,"sigma(x,1,100002)","Time Out Error");demand(a.model().answer().re==7,"Ans corrupted");
  });
  test("ES nested calculus arguments rejected per published precautions",()->{
   var a=fresh(CalculatorProfile.ES);error(a,"intg(diff(x^2,x),0,1)","Argument ERROR");
  });
  test("CW smooth integrals and derivatives vs closed-form independent check",()->{
   var a=fresh(CalculatorProfile.CW);a.model().setAngle(Expression.Angle.RAD);
   value(a,"intg(exp(-x^2),-3,3)",1.7724146965190425,2e-11);
   value(a,"intg(1/(1+x^2),0,1)",Math.PI/4,2e-11);
   value(a,"diff(exp(x),1,1E-12)",Math.E,2e-10);
   value(a,"diff(sin(x),0.7,1E-10)",Math.cos(.7),2e-10);
  });
 }
 public static void main(String[] args)throws Exception{SwingUtilities.invokeAndWait(PhysicalCalculusAudit::run);System.out.println("CALCULUS "+passed+"/"+(passed+failures.size()));System.exit(failures.isEmpty()?0:1);}
}
