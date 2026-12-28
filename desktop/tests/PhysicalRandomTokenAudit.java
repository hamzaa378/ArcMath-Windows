package com.novacalc.desktop;
import com.novacalc.app.math.*;
import java.math.*;
import java.nio.file.*;
import javax.swing.SwingUtilities;
import static com.novacalc.desktop.DisplayAndArtworkAudit.*;
import static com.novacalc.desktop.ModeInputOutputAudit.*;
import static com.novacalc.desktop.StudioHardwareUseTest.cap;
/** Original key and CATALOG Ran# command, including its single-token editing semantics. */
public final class PhysicalRandomTokenAudit{
 static void random(SwingLauncher a){if(a.model().calculatorProfile()==CalculatorProfile.ES)cap(a,"SHIFT",".");else{cap(a,"CATALOG");if(a.hardwareSession()==null){row(a,1);row(a,4);}else{StructuredNaturalFunctionAudit.select(a,"Probability");StructuredNaturalFunctionAudit.select(a,"Random Number");}}}
 static void integer(double v){demand(v>=0&&v<=999&&v==Math.rint(v),"random integer "+v);}
 static void run(Path shots){
  for(var p:new CalculatorProfile[]{CalculatorProfile.CW,CalculatorProfile.ES}){
   for(int io:new int[]{0,2})test(p+" IO "+io+" original Ran# insertion, implicit multiply and DEL",()->{
    var a=fresh(p);a.model().selectInputOutput(io);random(a);
    equalsText("Ran#",a.model().lcdInput());demand(a.model().input().length()==1,"not a one-character atom");
    paintNamed(a,shots,p+"-random-"+io);
    cap(a,"DEL");equalsText("",a.model().input());
    cap(a,"1","0","0","0");random(a);cap(a,p==CalculatorProfile.CW?"EXE":"=");integer(a.model().answer().re);
   });
  }
  test("CW Spreadsheet uses one discrete Ran# command after numeric coefficient",()->{
   var a=cw("Spreadsheet");cap(a,"1","0","0","0");random(a);cap(a,"EXE");integer(hw(a).androidFlow().sheet().displayed("A1"));
  });
  test("CW Matrix scalar expression accepts random atom",()->{
   var a=cw("Matrix");cap(a,"AC","1","0","0","0");random(a);cap(a,"EXE");integer(a.model().answer().re);
  });
  test("CW STAT editor accepts random atom before next row",()->{
   var a=cw("Statistics");cap(a,"EXE","1","0","0","0");random(a);cap(a,"EXE");integer(hw(a).statisticsTable().value(0,0));
  });
 }
 public static void main(String[] args)throws Exception{Path shots=args.length>0?Files.createDirectories(Path.of(args[0])):null;SwingUtilities.invokeAndWait(()->run(shots));System.out.println("RANDOM TOKEN "+passed+"/"+(passed+failures.size()));System.exit(failures.isEmpty()?0:1);}
}
