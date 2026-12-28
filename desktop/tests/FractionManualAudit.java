package com.novacalc.desktop;
import com.novacalc.app.math.*;
import javax.swing.SwingUtilities;
import java.nio.file.*;
import static com.novacalc.desktop.DisplayAndArtworkAudit.*;
import static com.novacalc.desktop.StudioHardwareUseTest.cap;
public class FractionManualAudit {
 static String exe(CalculatorProfile p){return p==CalculatorProfile.CW?"EXE":"=";}
 static void near(double target,SwingLauncher a){demand(Math.abs(a.model().answer().re-target)<1e-10*Math.max(1,Math.abs(target)),"expected "+target+" got "+a.model().answer().re+", expr="+a.model().input()+", result="+a.model().fullResult());}
 static void result(SwingLauncher a,String target){equalsText(target,a.model().fullResult());}
 static void run(Path shots)throws Exception{
  for(CalculatorProfile p:new CalculatorProfile[]{CalculatorProfile.CW,CalculatorProfile.ES}){
   test(p+" original fraction example: 2/3+1/2 through after-numerator key",()->{
    var a=fresh(p);cap(a,"2","a b/c","3","RIGHT","+","1","a b/c","2",exe(p));near(7.0/6,a);result(a,"7/6");
    paintNamed(a,shots,p+"-natural-fraction-sum");
   });
   test(p+" blank numerator/denominator template with DOWN and RIGHT",()->{
    var a=fresh(p);cap(a,"a b/c","2","DOWN","3","RIGHT","+","a b/c","1","DOWN","2",exe(p));near(7.0/6,a);result(a,"7/6");
   });
   test(p+" physical SHIFT fraction enters mixed template and 4-3½ equals 1/2",()->{
    var a=fresh(p);cap(a,"4","−","SHIFT","a b/c","3","RIGHT","1","DOWN","2",exe(p));near(.5,a);result(a,"1/2");
    paintNamed(a,shots,p+"-mixed-fraction-subtraction");
   });
   test(p+" linear 2/3 plus 1½ via repeated physical fraction separator",()->{
    var a=fresh(p);a.model().selectInputOutput(2);cap(a,"2","a b/c","3","+","1","a b/c","1","a b/c","2",exe(p));near(13.0/6,a);result(a,"13/6");
   });
   test(p+" linear decimal/fraction mixing stays decimal automatically",()->{
    var a=fresh(p);a.model().selectInputOutput(2);cap(a,"1","a b/c","2","+",".","2","5",exe(p));near(.75,a);result(a,"0.75");
   });
  }
  test("CW official mixed-input example accepts numerator greater than denominator",()->{
   var a=fresh(CalculatorProfile.CW);cap(a,"SHIFT","a b/c","3","RIGHT","1","DOWN","2","RIGHT","+","SHIFT","a b/c","5","RIGHT","3","DOWN","2","EXE");near(10,a);result(a,"10");
  });
  test("CW exact mixed-number character boundary 10 positions vs 11",()->{
   var a=fresh(CalculatorProfile.CW);a.model().selectInputOutput(2);
   cap(a,"1","a b/c","1","a b/c","1","2","3","4","5","6","EXE");near(1+1.0/123456,a);result(a,"123457/123456");
   cap(a,"AC","1","a b/c","1","a b/c","1","2","3","4","5","6","7","EXE");near(1+1.0/1234567,a);result(a,"1.00000081");
  });
 }
 public static void main(String[] args)throws Exception{
  Path shots=args.length==0?null:Files.createDirectories(Path.of(args[0]));
  SwingUtilities.invokeAndWait(()->{try{run(shots);}catch(Exception e){throw new RuntimeException(e);}});
  System.out.println("FRACTIONS "+passed+"/"+(passed+failures.size()));System.exit(failures.isEmpty()?0:1);
 }
}
