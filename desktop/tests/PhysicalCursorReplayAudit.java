package com.novacalc.desktop;
import com.novacalc.app.math.*;
import javax.swing.SwingUtilities;
import java.nio.file.*;
import static com.novacalc.desktop.DisplayAndArtworkAudit.*;
import static com.novacalc.desktop.StudioHardwareUseTest.cap;
public class PhysicalCursorReplayAudit {
 static String exe(CalculatorProfile p){return p==CalculatorProfile.CW?"EXE":"=";}
 static void run(Path shots){
  for(var p:new CalculatorProfile[]{CalculatorProfile.CW,CalculatorProfile.ES}){
   test(p+" official replay 4×3+2=14 then LEFT DEL DEL −7",()->{
    var a=fresh(p);cap(a,"4","×","3","+","2",exe(p));
    demand(a.model().answer().re==14,"initial result");
    cap(a,"LEFT","DEL","DEL","−","7",exe(p));
    demand(a.model().answer().re==5&&!a.model().fullResult().endsWith("ERROR"),"replay corrected answer "+a.model().exactAnswer());
   });
   test(p+" history UP from latest result returns previous result, AC UP recalls latest",()->{
    var a=fresh(p);cap(a,"2","+","2",exe(p),"3","+","3",exe(p),"UP");
    equalsText("4",a.model().fullResult());cap(a,"DOWN");equalsText("6",a.model().fullResult());
    cap(a,"AC","UP");equalsText("6",a.model().fullResult());
   });
   test(p+" LineIO overwrite replaces current character and DEL removes under-cursor",()->{
    var a=fresh(p);a.model().selectInputOutput(2);
    cap(a,"1","2","3","LEFT","LEFT","SHIFT","DEL","9");
    equalsText("193",a.model().input());cap(a,"DEL");equalsText("19",a.model().input());
    cap(a,"SHIFT","DEL","4",exe(p));demand(a.model().answer().re==194,"insert after toggling back");
    cap(a,"AC","sin","3","0",")");cap(a,p==CalculatorProfile.CW?"PAGE_UP":"UP","SHIFT","DEL","cos",exe(p));
    demand(Math.abs(a.model().answer().re-Math.sqrt(3)/2)<1e-12,"function token overwrite");
   });
   test(p+" original MathI INS takes the fraction on the right of the caret",()->{
    var a=fresh(p);cap(a,"1","+","7","a b/c","6","LEFT","LEFT","SHIFT","DEL","√",exe(p));
    demand(a.model().errorState()==null&&Math.abs(a.model().answer().re-(1+Math.sqrt(7.0/6)))<1e-12,"INS result "+a.model().input()+" -> "+a.model().fullResult());
    paintNamed(a,shots,p+"-INS-manual");
   });
  }
  test("ES Natural Display wraps cursor at ends; Linear UP/DOWN jump to edges",()->{
   var a=fresh(CalculatorProfile.ES);cap(a,"1","2","3","RIGHT");demand(a.model().cursor()==0,"right wrap");
   cap(a,"LEFT");demand(a.model().cursor()==3,"left wrap");
   cap(a,"AC");a.model().selectInputOutput(2);cap(a,"1","2","3","UP");demand(a.model().cursor()==0,"LineIO up");
   cap(a,"DOWN");demand(a.model().cursor()==3,"LineIO down");
  });
  test("CW physical page keys jump to first/last position inside an expression",()->{
   var a=fresh(CalculatorProfile.CW);cap(a,"1","2","3","+","4","PAGE_UP");
   demand(a.model().cursor()==0,"PAGE UP");cap(a,"PAGE_DOWN");demand(a.model().cursor()==a.model().input().length(),"PAGE DOWN");
  });
  test("CW page jumps in Spreadsheet, Table, STAT and registered function draft",()->{
   var a=ModeInputOutputAudit.cw("Spreadsheet");cap(a,"1","2","3","PAGE_UP","4","PAGE_DOWN","EXE");
   demand(a.hardwareSession().androidFlow().sheet().displayed("A1")==4123,"sheet jump");
   a=TableSheetEnterAudit.cwTable();cap(a,"1","2","3","PAGE_UP","4","PAGE_DOWN","EXE");
   equalsText("4123",a.hardwareSession().androidFlow().numberTable().value(0,0));
   a=ModeInputOutputAudit.cw("Statistics");cap(a,"EXE","1","2","3","PAGE_UP","4","PAGE_DOWN","EXE");
   demand(a.hardwareSession().statisticsTable().value(0,0)==4123,"stat jump");
   a=ModeInputOutputAudit.cw("Table");cap(a,"FUNCTION");ModeInputOutputAudit.row(a,0);
   // Defining equation accepts either the original form or catalog workflow.
   cap(a,"1","2","3","PAGE_UP","4","PAGE_DOWN","EXE");
   demand(a.model().tableF.contains("4123"),"function jump "+a.model().tableF);
  });
  test("CW long MathI display scrolls with caret without shrinking every term",()->{
   var a=fresh(CalculatorProfile.CW);for(int i=0;i<35;i++)cap(a,"1","+");cap(a,"1");
   paintNamed(a,shots,"CW-long-MathI-right");cap(a,"PAGE_UP");demand(a.model().cursor()==0,"start viewport");
   paintNamed(a,shots,"CW-long-MathI-left");cap(a,"PAGE_DOWN","EXE");demand(a.model().answer().re==36,"long natural expression");
  });
  test("ES 99-byte plain expression caps input without losing exact prior draft",()->{
   var a=fresh(CalculatorProfile.ES);a.model().selectInputOutput(2);
   for(int i=0;i<49;i++)cap(a,"1","+");cap(a,"1");demand(a.model().input().length()==99,"99 entered");
   cap(a,"2");demand(a.model().input().length()==99&&a.model().status().contains("99 bytes"),"failed key did not preserve limit notice");
   paintNamed(a,shots,"ES-input-limit-cursor");cap(a,"=");demand(a.model().answer().re==50,"99-byte expression executable");
  });
 }
 public static void main(String[] args)throws Exception{Path s=args.length==0?null:Files.createDirectories(Path.of(args[0]));SwingUtilities.invokeAndWait(()->run(s));System.out.println("CURSOR REPLAY "+passed+"/"+(passed+failures.size()));System.exit(failures.isEmpty()?0:1);}
}
