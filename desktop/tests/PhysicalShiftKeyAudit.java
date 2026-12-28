package com.novacalc.desktop;
import com.novacalc.app.math.*;
import javax.swing.SwingUtilities;
import static com.novacalc.desktop.DisplayAndArtworkAudit.*;
import static com.novacalc.desktop.StudioHardwareUseTest.*;
/** Manufacturer examples, with live physical cap input rather than setInput. */
public class PhysicalShiftKeyAudit {
 static void near(double n,SwingLauncher a){demand(a.model().errorState()==null&&Math.abs(a.model().answer().re-n)<Math.max(1e-9,Math.abs(n)*1e-10),"expected "+n+" got "+a.model().fullResult()+" input "+a.model().input());}
 static void run(){
  test("CW SHIFT EXE decimal once, exact format and replay retained",()->{
   var a=fresh(CalculatorProfile.CW);cap(a,"1","÷","8","SHIFT","EXE");near(.125,a);equalsText("0.125",a.model().fullResult());
   demand(a.model().naturalOutput(),"SHIFT EXE changed I/O setting");cap(a,"FORMAT");selectMenuRow(a,0);equalsText("1/8",a.model().fullResult());
   cap(a,"AC","1","÷","8","EXE");equalsText("1/8",a.model().fullResult());cap(a,"UP","UP");equalsText("0.125",a.model().fullResult());
  });
  test("CW SHIFT minus is prefix rather than subtract from Ans",()->{
   var a=fresh(CalculatorProfile.CW);cap(a,"7","EXE","SHIFT","−","2","x²","EXE");near(-4,a);
  });
  test("ES SHIFT left parenthesis percentage manual 150×20% = 30",()->{
   var a=fresh(CalculatorProfile.ES);cap(a,"1","5","0","×","2","0","SHIFT","(","=");near(30,a);
   cap(a,"AC","6","6","0","÷","8","8","0","SHIFT","(","=");near(75,a);
  });
  test("ES SHIFT hyp Abs manual |2−7|×2 = 10",()->{
   var a=fresh(CalculatorProfile.ES);cap(a,"SHIFT","hyp","2","−","7","RIGHT","×","2","=");near(10,a);
  });
  test("ES SHIFT log-base linear sigma manual (x+1,1,5)",()->{
   var a=fresh(CalculatorProfile.ES);a.model().selectInputOutput(2);
   cap(a,"SHIFT","log□","ALPHA",")","+","1","SHIFT",")","1","SHIFT",")","5",")","=");near(20,a);
  });
  test("ES SHIFT log-base natural sigma manual (x+1) from 1 to 5",()->{
   var a=fresh(CalculatorProfile.ES);cap(a,"SHIFT","log□","ALPHA",")","+","1","RIGHT","1","RIGHT","5","=");near(20,a);
  });
  test("ES ALPHA decimal RanInt inclusive 1 to 6",()->{
   var a=fresh(CalculatorProfile.ES);cap(a,"ALPHA",".","1","SHIFT",")","6",")","=");
   double d=a.model().answer().re;demand(a.model().errorState()==null&&d>=1&&d<=6&&d==Math.rint(d),"random integer "+a.model().fullResult()+" input "+a.model().input());
  });
  test("ES ALPHA exponent key Euler constant, independent of stored E",()->{
   var a=fresh(CalculatorProfile.ES);a.model().storeVariable("E",Complex.real(7));cap(a,"ALPHA","×10ˣ","=");near(Math.E,a);
  });
  test("CW physical SHIFT x² log(base,value) manual log₂16=4",()->{
   var a=fresh(CalculatorProfile.CW);cap(a,"SHIFT","x²","2","SHIFT",")","1","6",")","EXE");near(4,a);
  });
  test("ES physical log(base,value) in LineIO",()->{
   var a=fresh(CalculatorProfile.ES);a.model().selectInputOutput(2);
   cap(a,"log","2","SHIFT",")","1","6",")","=");near(4,a);
  });
  test("ES SHIFT minus key (negative-sign) polar entry",()->{
   var a=ModeInputOutputAudit.es(1);cap(a,"2","SHIFT","(-)","4","5","=");
   double root=Math.sqrt(2);demand(Math.abs(a.model().answer().re-root)<1e-9&&Math.abs(a.model().answer().im-root)<1e-9,"polar result "+a.model().fullResult());
  });
 }
 public static void main(String[] args)throws Exception{SwingUtilities.invokeAndWait(PhysicalShiftKeyAudit::run);
 System.out.println("SHIFT KEY "+passed+"/"+(passed+failures.size()));System.exit(failures.isEmpty()?0:1);}
}
