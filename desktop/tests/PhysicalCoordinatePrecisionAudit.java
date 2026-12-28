package com.novacalc.desktop;
import com.novacalc.app.math.*;
import java.math.*;
import java.nio.file.*;
import javax.swing.SwingUtilities;
import static com.novacalc.desktop.DisplayAndArtworkAudit.*;
import static com.novacalc.desktop.StudioHardwareUseTest.cap;
public class PhysicalCoordinatePrecisionAudit {
 static void calc(SwingLauncher a,String expression){a.model().setInput(expression);a.model().evaluate();demand(a.model().errorState()==null,expression+" "+a.model().fullResult());}
 static void eq(Complex v,String expected){demand(v.decimalValue()!=null&&v.decimalValue().compareTo(new BigDecimal(expected))==0,"expected "+expected+" got "+v.decimalValue());}
 static void run(Path shots){
  test("CW exact common angle results preserve numeric memory",()->{
   var a=fresh(CalculatorProfile.CW);
   for(String expr:new String[]{"sin(30)-.5","cos(60)-.5","tan(45)-1"}){calc(a,expr);demand(a.model().answer().re==0,expr+" not exact");}
   a.model().setAngle(Expression.Angle.RAD);calc(a,"sin(π/6)-.5");demand(a.model().answer().re==0,"rad fraction");
   calc(a,"tan(π/4)-1");demand(a.model().answer().re==0,"rad tangent");
  });
  test("CW Pol and Rec result memory retains decimal input precision",()->{
   var a=fresh(CalculatorProfile.CW);calc(a,"Pol(100000000000000000001,0)");
   eq(a.model().answer(),"100000000000000000001");eq(a.model().variable("x"),"100000000000000000001");
   calc(a,"Rec(100000000000000000001,90)");
   eq(a.model().variable("y"),"100000000000000000001");
   demand(a.model().variable("x").re==0,"quarter turn not zero");
   calc(a,"Rec(1,90.00000000000000000001)");demand(a.model().variable("x").re<0,"decimal-neighbor angle lost");
  });
  test("ES manual LINEIO coordinate result two components; comma locale separator",()->{
   var a=fresh(CalculatorProfile.ES);a.model().selectInputOutput(2);
   calc(a,"Pol(sqrt(2),sqrt(2))");equalsText("r=2\nθ=45",a.model().fullResult());paintNamed(a,shots,"ES-LineIO-coordinate");
   var p=new PhysicalFacePanel(a.model(),key->{});p.setSize(420,875);var image=HF10RenderedGeometryTest.render(p);
   demand(HF10RenderedGeometryTest.dark(image,290,173,86,21)>16,"first coordinate row missing");
   demand(HF10RenderedGeometryTest.dark(image,290,213,86,23)>16,"second coordinate row missing");
   a.model().selectInputOutput(0);a.model().setDecimalComma(true);calc(a,"Rec(1.25,0)");
   equalsText("X=1,25; Y=0",a.model().fullResult());
   var b=fresh(CalculatorProfile.CW);b.model().setDecimalComma(true);calc(b,"Rec(1.25,0)");
   equalsText("x=1,25; y=0",b.model().fullResult());
  });
  test("Physical embedded Pol/Rec returns first component and atomically stores both variables",()->{
   for(var p:new CalculatorProfile[]{CalculatorProfile.CW,CalculatorProfile.ES}){
    var a=fresh(p);calc(a,"2+Pol(3,4)");demand(a.model().answer().re==7,"embedded Pol");
    eq(a.model().variable("x"),"5");
    calc(a,"Rec(2,90)+y");demand(a.model().answer().re==2,"embedded Rec and updated y");
    eq(a.model().variable("y"),"2");
    a.model().setInput("Pol(5,12)+1/0");a.model().evaluate();
    demand(a.model().errorState()!=null,"error missing");eq(a.model().variable("x"),"0");eq(a.model().variable("y"),"2");
   }
  });
  test("Only physical calculation contexts can run coordinate commands",()->{
   try{Expression.evalPhysical("Pol(3,4)",Expression.Angle.DEG,java.util.Map.of(),java.util.Map.of(),true);throw new AssertionError("unsupported context accepted");}
   catch(ExpressionFailureLocation.Math expected){}
   var a=fresh(CalculatorProfile.ENHANCED);calc(a,"pol(2,90)");
   demand(Math.abs(a.model().answer().im-2)<1e-12,"Advanced generic polar changed");
  });
  test("CW and ES LineIO complex component rows both visible",()->{
   for(var profile:new CalculatorProfile[]{CalculatorProfile.CW,CalculatorProfile.ES}){
    var a=fresh(profile);a.model().selectMode(profile==CalculatorProfile.CW?"Complex":"CMPLX");
    a.model().selectInputOutput(2);calc(a,"3+4*i");
    demand(a.model().fullResult().contains("\n"),"component split");
    var p=new PhysicalFacePanel(a.model(),key->{});p.setSize(420,875);var image=HF10RenderedGeometryTest.render(p);
    int y1=profile==CalculatorProfile.CW?192:173,y2=profile==CalculatorProfile.CW?226:213;
    demand(HF10RenderedGeometryTest.dark(image,290,y1,86,22)>12,"first component omitted");
    demand(HF10RenderedGeometryTest.dark(image,290,y2,86,23)>12,"second component omitted");
    paintNamed(a,shots,profile+"-LineIO-complex-components");
   }
  });
  test("CW manual screenshots and omission of final closing paren",()->{
   var a=fresh(CalculatorProfile.CW);calc(a,"Pol(sqrt(2),sqrt(2))");equalsText("r=2, θ=45",a.model().fullResult());paintNamed(a,shots,"CW-Pol-manual-art");
   calc(a,"Rec(sqrt(2),45)");equalsText("x=1, y=1",a.model().fullResult());paintNamed(a,shots,"CW-Rec-manual-art");
   calc(a,"Pol(3,4");demand(a.model().fullResult().startsWith("r=5"),"virtual closure");
  });
 }
 public static void main(String[] args)throws Exception{
  Path shots=args.length==0?null:Files.createDirectories(Path.of(args[0]));SwingUtilities.invokeAndWait(()->run(shots));
  System.out.println("COORD PRECISION "+passed+"/"+(passed+failures.size()));System.exit(failures.isEmpty()?0:1);
 }
}
