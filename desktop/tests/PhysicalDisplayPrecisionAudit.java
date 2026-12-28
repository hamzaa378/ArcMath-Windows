package com.novacalc.desktop;
import com.novacalc.app.math.*;
import java.math.*;
import java.nio.file.*;
import javax.swing.SwingUtilities;
import static com.novacalc.desktop.DisplayAndArtworkAudit.*;
import static com.novacalc.desktop.StudioHardwareUseTest.*;
import static com.novacalc.desktop.ModeInputOutputAudit.*;
/** Documented internal constants, ten-digit presentation and natural radical bounds. */
public class PhysicalDisplayPrecisionAudit {
 static void calc(SwingLauncher a,String s){a.model().setInput(s);a.model().evaluate();demand(a.model().errorState()==null,s+" "+a.model().fullResult());}
 static void exact(SwingLauncher a,String s,String expected){calc(a,s);demand(a.model().answer().decimalValue()!=null&&new BigDecimal(expected).compareTo(a.model().answer().decimalValue())==0,s+" expected "+expected+" got "+a.model().exactAnswer());}
 static void shown(SwingLauncher a,String s,String expected){calc(a,s);equalsText(expected,a.model().fullResult());}
 static void err(SwingLauncher a,String s){a.model().setInput(s);a.model().evaluate();equalsText("Math ERROR",a.model().fullResult());}
 static void run(Path shots){
  test("CW published Fix4 examples cap display to 10 digits",()->{
   var a=fresh(CalculatorProfile.CW);a.model().setFormat(DisplayFormat.Mode.FIX,4);
   shown(a,"2^30","1073741824.");paintNamed(a,shots,"CW-Fix4-billion");
   shown(a,"5^40","9.094947018E+27");paintNamed(a,shots,"CW-Fix4-exponent");
   shown(a,"100000000.123","100000000.1");
   var b=fresh(CalculatorProfile.ENHANCED);b.model().setFormat(DisplayFormat.Mode.FIX,4);
   shown(b,"2^30","1073741824.0000");
  });
  test("CW and ES documented distinct internal pi and e constants",()->{
   var a=fresh(CalculatorProfile.CW);exact(a,"π","3.1415926535897932384626");
   exact(a,"exp(1)","2.7182818284590452353602");exact(a,"π-3.1415926535897932384625","1e-22");
   var b=fresh(CalculatorProfile.ES);exact(b,"π","3.14159265358980");exact(b,"exp(1)","2.71828182845904");
   exact(b,"π-3.14159265358979","1e-14");
  });
  test("Radian special angles and decimal-neighbor singularities",()->{
   for(var p:new CalculatorProfile[]{CalculatorProfile.CW,CalculatorProfile.ES}){
    var a=fresh(p);a.model().setAngle(Expression.Angle.RAD);
    shown(a,"sin(π)","0");shown(a,"cos(π)","-1");err(a,"tan(π/2)");
   }
   var a=fresh(CalculatorProfile.CW);a.model().setAngle(Expression.Angle.RAD);
   calc(a,"sin(π+1e-20)");demand(Math.abs(a.model().answer().re+1e-20)<1e-33,"small neighbor "+a.model().exactAnswer());
   calc(a,"tan(π/2+1e-20)");demand(Math.abs(a.model().answer().re+1e20)<1e7,"near tangent "+a.model().exactAnswer());
  });
  test("Manual surd results: bounds, order, mixed terms",()->{
   for(var p:new CalculatorProfile[]{CalculatorProfile.CW,CalculatorProfile.ES}){
    var a=fresh(p);
    shown(a,"99*sqrt(999)","3129.089165");
    shown(a,"10*sqrt(2)+15*3*sqrt(3)","45√3+10√2");paintNamed(a,shots,p+"-two-radicals");
    shown(a,"sqrt(6)+2*sqrt(3)","√6+2√3");
    calc(a,"sqrt(2)+sqrt(3)+sqrt(5)");demand(!a.model().fullResult().contains("√"),"three radical display");
    a.model().setNaturalInputOutput(false,false);calc(a,"sqrt(2)");demand(!a.model().fullResult().contains("√"),"linear radical");
   }
  });
  test("Exact physical factorial/combinatorial range and decimal input",()->{
   BigInteger f=BigInteger.ONE;for(int n=1;n<=69;n++)f=f.multiply(BigInteger.valueOf(n));
   for(var p:new CalculatorProfile[]{CalculatorProfile.CW,CalculatorProfile.ES}){
    var a=fresh(p);MathContext mc=new MathContext(p==CalculatorProfile.CW?23:15,RoundingMode.HALF_UP);
    exact(a,"69!",new BigDecimal(f).round(mc).toString());
    exact(a,"50 nCr 25","126410606437752");
    err(a,"70!");
    if(p==CalculatorProfile.CW){err(a,"5.000000000000000000001!");err(a,"5.000000000000000000001 nCr 2");}
   }
  });
  test("ES EQN polar setting applies to nonreal solution pages",()->{
   var a=es(4);a.model().setComplexPolar(true);cap(a,"3");
   sequence(a,"=","1","0","1");cap(a,"=");
   demand(hw(a).view().lines[0].contains("1∠90"),"polar result "+hw(a).view().lines[0]);
   paintNamed(a,shots,"ES-EQN-polar");
  });
 }
 public static void main(String[] args)throws Exception{
  Path shots=args.length==0?null:Files.createDirectories(Path.of(args[0]));SwingUtilities.invokeAndWait(()->run(shots));
  System.out.println("DISPLAY PRECISION "+passed+"/"+(passed+failures.size()));System.exit(failures.isEmpty()?0:1);
 }
}
