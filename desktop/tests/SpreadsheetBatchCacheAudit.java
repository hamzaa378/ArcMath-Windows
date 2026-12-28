package com.novacalc.desktop;
import com.novacalc.app.math.*;
import static com.novacalc.desktop.DisplayAndArtworkAudit.*;
public class SpreadsheetBatchCacheAudit {
 static void value(SheetMath s,String cell,double expected){
  demand(Math.abs(s.displayed(cell)-expected)<1e-12,cell+" expected "+expected+" got "+s.displayed(cell));
 }
 static void run(){
  test("Auto Calc Off batch re-entry recalculates explicitly written formula cells even with same source",()->{
   var s=new SheetMath();s.put("A1","1");s.put("A2","2");
   s.fillFormula("2A1","B1","B2");s.put("C1","=B1+B2");
   s.setAutoCalc(false);s.put("A1","3");s.put("A2","4");
   value(s,"B1",2);value(s,"B2",4);value(s,"C1",6);
   s.fillFormula("2A1","B1","B2");value(s,"B1",6);value(s,"B2",8);value(s,"C1",6);
   s.recalculate();value(s,"C1",14);
  });
  test("Auto Calc Off batch cache has the same ordered semantics as direct cell writes",()->{
   var s=new SheetMath();s.put("B2","100");s.put("B3","7");s.setAutoCalc(false);
   s.fillFormula("B2+1","B1","B2");value(s,"B1",101);value(s,"B2",8);
   s.recalculate();value(s,"B1",9);value(s,"B2",8);
  });
  test("Auto Calc Off failed cyclic batch preserves all prior values and dependent cache",()->{
   var s=new SheetMath();s.put("A1","3");s.put("A2","4");s.put("B1","=A1+1");
   s.setAutoCalc(false);s.put("A1","5");
   try{s.fillFormula("B1","B1","B2");throw new AssertionError("accepted cyclic batch");}catch(IllegalArgumentException expected){}
   equalsText("=A1+1",s.get("B1"));equalsText("",s.get("B2"));value(s,"B1",4);value(s,"A1",5);
   s.recalculate();value(s,"B1",6);
  });
  test("CW exponent command obeys one-byte accounting",()->{
   demand(SheetMath.inputBytes("=pow10(1)")==4,"power function token counted by characters");
  });
 }
 public static void main(String[] args){run();System.out.println("SHEET BATCH CACHE "+passed+"/"+(passed+failures.size()));System.exit(failures.isEmpty()?0:1);}
}
