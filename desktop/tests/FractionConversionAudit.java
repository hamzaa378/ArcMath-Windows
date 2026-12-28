package com.novacalc.desktop;
import com.novacalc.app.math.*;
import javax.swing.SwingUtilities;
import java.nio.file.*;
import static com.novacalc.desktop.DisplayAndArtworkAudit.*;
import static com.novacalc.desktop.StudioHardwareUseTest.cap;
public class FractionConversionAudit {
 static void run(Path shots)throws Exception{
  test("CW FORMAT exact large denominator, decimal, mixed and improper without changing Ans",()->{
   var a=fresh(CalculatorProfile.CW);a.model().setInput("1+1/123456");a.model().evaluate();
   equalsText("123457/123456",a.model().fullResult());double ans=a.model().answer().re;
   cwFormat(a,3);equalsText("1 1/123456",a.model().fullResult());paintNamed(a,shots,"CW-large-mixed");
   cwFormat(a,2);equalsText("123457/123456",a.model().fullResult());
   cwFormat(a,1);demand(!a.model().fullResult().contains("/"),"decimal");
   cwFormat(a,0);equalsText("123457/123456",a.model().fullResult());demand(a.model().answer().re==ans,"Ans unchanged");
  });
  test("ES SHIFT S↔D exact large denominator toggles mixed/improper",()->{
   var a=fresh(CalculatorProfile.ES);a.model().setInput("1+1/123456");a.model().evaluate();
   equalsText("123457/123456",a.model().fullResult());double ans=a.model().answer().re;
   cap(a,"SHIFT","S⇔D");equalsText("1 1/123456",a.model().fullResult());paintNamed(a,shots,"ES-large-mixed");
   cap(a,"SHIFT","S⇔D");equalsText("123457/123456",a.model().fullResult());
   demand(a.model().answer().re==ans,"Ans unchanged");
  });
  test("CW MathI/DecimalO FORMAT Standard displays exact fraction while retaining Ans",()->{
   var a=fresh(CalculatorProfile.CW);a.model().selectInputOutput(1);cap(a,"1","÷","3","EXE");
   demand(!a.model().fullResult().contains("/"),"initial decimal");
   cwFormat(a,0);equalsText("1/3",a.model().fullResult());paintNamed(a,shots,"CW-math-decimal-to-stacked-standard");
  });
  test("CW mixed template SHIFT RIGHT jumps outside before following operator",()->{
   var a=fresh(CalculatorProfile.CW);cap(a,"SHIFT","a b/c","2","RIGHT","1","DOWN","3","SHIFT","RIGHT","+","1","EXE");
   FractionManualAudit.near(10.0/3,a);equalsText("10/3",a.model().fullResult());
  });
  test("CW negative mixed fraction and nested fraction exact symbolic value",()->{
   var a=fresh(CalculatorProfile.CW);cap(a,"−","SHIFT","a b/c","2","RIGHT","1","DOWN","3","EXE");
   FractionManualAudit.near(-7.0/3,a);demand(a.model().fullResult().replace('−','-').equals("-7/3"),a.model().fullResult());
   a.model().setInput("((2+sqrt(2)))/((1+sqrt(2)))");a.model().evaluate();
   FractionManualAudit.near(Math.sqrt(2),a);equalsText("√2",a.model().fullResult());
  });
 }
 public static void main(String[] args)throws Exception{
  Path shots=args.length==0?null:Files.createDirectories(Path.of(args[0]));
  SwingUtilities.invokeAndWait(()->{try{run(shots);}catch(Exception e){throw new RuntimeException(e);}});
  System.out.println("FRACTION CONVERSION "+passed+"/"+(passed+failures.size()));System.exit(failures.isEmpty()?0:1);
 }
}
