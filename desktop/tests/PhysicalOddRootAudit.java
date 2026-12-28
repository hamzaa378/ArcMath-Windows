package com.novacalc.desktop;
import com.novacalc.app.math.*;
import javax.swing.SwingUtilities;
import static com.novacalc.desktop.DisplayAndArtworkAudit.*;
/** Manual permits negative real base with an odd denominator in a rational
 * exponent, and negative radicand for a rational index with odd numerator. */
public class PhysicalOddRootAudit{
 static void valid(SwingLauncher a,String expr,double expected){
  a.model().setInput(expr);a.model().evaluate();demand(a.model().errorState()==null,expr+" rejected: "+a.model().fullResult());
  double actual=a.model().answer().re;demand(Math.abs(expected-actual)<=Math.abs(expected)*1e-10,expr+" expected "+expected+" got "+actual);
 }
 static void invalid(SwingLauncher a,String expr){
  a.model().setInput("7");a.model().evaluate();a.model().setInput(expr);a.model().evaluate();
  demand(a.model().errorState()!=null&&a.model().fullResult().contains("Math"),expr+" accepted: "+a.model().fullResult());
  demand(a.model().answer().re==7,"error changed Ans");
 }
 static void run(){
  for(var p:new CalculatorProfile[]{CalculatorProfile.CW,CalculatorProfile.ES}){
   test(p+" negative radicand with large signed odd root index",()->{
    var a=fresh(p);valid(a,"root(-8,10001)",-Math.pow(8,1.0/10001));valid(a,"root(-8,-10001)",-Math.pow(8,-1.0/10001));
    valid(a,"root(-8,10000000001)",-Math.pow(8,1.0/10000000001d));invalid(a,"root(-8,10000)");
   });
   test(p+" explicit negative-base powers preserve reduced numerator and denominator parity",()->{
    var a=fresh(p);valid(a,"(-8)^(1/10001)",-Math.pow(8,1.0/10001));
    valid(a,"(-8)^(2/10001)",Math.pow(8,2.0/10001));valid(a,"(-8)^(-3/10001)",-Math.pow(8,-3.0/10001));
    valid(a,"(-8)^(2/20002)",-Math.pow(8,1.0/10001));invalid(a,"(-8)^(1/10000)");
   });
   test(p+" rational root indexes beyond former display search cap",()->{
    var a=fresh(p);valid(a,"root(-8,10001/2)",Math.pow(8,2.0/10001));valid(a,"root(-8,10001/3)",-Math.pow(8,3.0/10001));
    invalid(a,"root(-8,10000/3)");
   });
   test(p+" terminating decimal odd-denominator powers remain mathematical",()->{
    var a=fresh(p);valid(a,"(-8)^.00032",-Math.pow(8,.00032));valid(a,"(-8)^.000064",-Math.pow(8,.000064));
    invalid(a,"(-8)^.00001");
   });
  }
 }
 public static void main(String[] args)throws Exception{SwingUtilities.invokeAndWait(PhysicalOddRootAudit::run);System.out.println("ODD ROOT "+passed+"/"+(passed+failures.size()));System.exit(failures.isEmpty()?0:1);}
}
