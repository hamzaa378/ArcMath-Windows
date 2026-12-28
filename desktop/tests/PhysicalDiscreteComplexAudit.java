package com.novacalc.desktop;
import com.novacalc.app.math.*;
import javax.swing.SwingUtilities;
import static com.novacalc.desktop.DisplayAndArtworkAudit.*;
import static com.novacalc.desktop.ModeInputOutputAudit.*;
import static com.novacalc.desktop.StudioHardwareUseTest.*;
public class PhysicalDiscreteComplexAudit {
 static void val(SwingLauncher a,String expr,double re,double im){
   a.model().setInput(expr);a.model().evaluate();demand(a.model().errorState()==null,"error "+expr+" "+a.model().fullResult());
   Complex c=a.model().answer();demand(Math.abs(c.re-re)<1e-10*Math.max(1,Math.abs(re))&&Math.abs(c.im-im)<1e-10*Math.max(1,Math.abs(im)),"expected "+re+"+"+im+"i got "+c.re+"+"+c.im+"i");
 }
 static SwingLauncher complex(CalculatorProfile p){var a=fresh(p);a.model().selectMode(p==CalculatorProfile.CW?"Complex":"CMPLX");return a;}
 static void run(){
  test("CW manual complex integer power and exact imaginary quadrature",()->{
   var a=complex(CalculatorProfile.CW);val(a,"(1+i)^4+(1-i)^2",-4,-2);val(a,"i^2",-1,0);
   demand(a.model().answer().im==0&&!a.model().fullResult().contains("i"),"imaginary residual");
   val(a,"i^9999999999",0,-1);a.model().setInput("i^10000000000");a.model().evaluate();equalsText("Math ERROR",a.model().fullResult());
  });
  test("ES documented complex square, cube and inverse; higher power not supported",()->{
   var a=complex(CalculatorProfile.ES);val(a,"(1+i)^2",0,2);val(a,"i^3",0,-1);val(a,"(1-i)^(-1)",.5,.5);
   a.model().setInput("(1+i)^4");a.model().evaluate();equalsText("Math ERROR",a.model().fullResult());
  });
  test("CW and ES polar axes and tiny nonzero imaginary component",()->{
   for(CalculatorProfile p:new CalculatorProfile[]{CalculatorProfile.CW,CalculatorProfile.ES}){
    var a=complex(p);a.model().setAngle(Expression.Angle.DEG);val(a,"2∠180",-2,0);demand(a.model().answer().im==0,"quadrature artifact");
    val(a,"2∠90",0,2);demand(a.model().answer().re==0,"quadrature artifact");
    val(a,"2∠1E-15",2,Math.toRadians(2e-15));demand(a.model().answer().im!=0,"real tiny component erased");
   }
  });
  test("CW LineI/LineO and ES LineIO complex results separate components",()->{
   var a=complex(CalculatorProfile.CW);a.model().selectInputOutput(2);val(a,"2+3i",2,3);demand(a.model().fullResult().contains("\n"),"CW component rows");
   var b=complex(CalculatorProfile.ES);b.model().selectInputOutput(2);val(b,"2+3i",2,3);demand(b.model().fullResult().contains("\n"),"ES component rows");
  });
  test("Poisson physically usable beyond prior lambda 700 implementation limit",()->{
   var a=cw("Distribution");row(a,5);row(a,1); // Poisson PD variable
   sequence(a,"EXE","1000","1000");cap(a,"OK");
   demand(a.model().answer().re>0&&Math.abs(a.model().answer().re-.012614611348719664)<1e-10,"Poisson result "+a.model().fullResult());
  });
  test("Binomial physical large trial count, zero-probability boundary",()->{
   var a=cw("Distribution");row(a,0);row(a,1);
   sequence(a,"EXE","0","1000000","0");cap(a,"OK");demand(a.model().answer().re==1,"Binomial boundary "+a.model().fullResult());
  });
  test("Physical CW tiny discrete probability respects exponent floor",()->{
   var a=cw("Distribution");row(a,5);row(a,1);sequence(a,"EXE","0","1000");cap(a,"OK");
   demand(a.model().answer().re==0&&a.hardwareSession().view().lines[0].endsWith("0"),"tiny result "+a.hardwareSession().view().lines[0]);
  });
 }
 public static void main(String[] args)throws Exception{SwingUtilities.invokeAndWait(PhysicalDiscreteComplexAudit::run);System.out.println("DISCRETE COMPLEX "+passed+"/"+(passed+failures.size()));System.exit(failures.isEmpty()?0:1);}
}
