package com.novacalc.desktop;
import com.novacalc.app.math.*;
import javax.swing.SwingUtilities;
import java.util.*;
import java.util.concurrent.atomic.AtomicReference;
import static com.novacalc.desktop.DisplayAndArtworkAudit.*;
import static com.novacalc.desktop.StudioHardwareUseTest.cap;
public class SpreadsheetManualAudit {
 static void near(double e,double a){demand(Math.abs(e-a)<1e-8*Math.max(1,Math.abs(e)),"expected "+e+" actual "+a);}
 static SheetMath sheet(SwingLauncher a){return a.hardwareSession().androidFlow().sheet();}
 static void run(){
  test("CW Spreadsheet original example 1: arithmetic constants and reference from first SHIFT key",()->{
   var a=ModeInputOutputAudit.cw("Spreadsheet");cap(a,"7","×","5","EXE","7","×","6","EXE","SHIFT","4","2","+","7","EXE");
   var s=sheet(a);near(35,s.displayed("A1"));near(42,s.displayed("A2"));near(49,s.displayed("A3"));
   TableSheetEnterAudit.at(a,3,0);
   cap(a,"UP","UP","UP","RIGHT","SHIFT","(","SHIFT","4","1","+","7","EXE");
   near(42,s.displayed("B1"));TableSheetEnterAudit.at(a,1,1);
  });
  test("CW Spreadsheet start a cell directly with scientific function key",()->{
   var a=ModeInputOutputAudit.cw("Spreadsheet");cap(a,"sin","3","0",")","EXE");near(.5,sheet(a).displayed("A1"));TableSheetEnterAudit.at(a,1,0);
  });
  test("Spreadsheet exact examples 3/4/5: SUM and batch relative reference/value",()->{
   var s=new SheetMath();s.put("A1","7*5");s.put("A2","7*6");s.put("A3","A2+7");
   s.put("A4","=Sum(A1:A3)");near(126,s.displayed("A4"));
   s.fillFormula("2A1-3","B1","B3");
   near(67,s.displayed("B1"));near(81,s.displayed("B2"));near(95,s.displayed("B3"));
   s.fillValue("B1*3","C1","C3");
   near(201,s.displayed("C1"));near(243,s.displayed("C2"));near(285,s.displayed("C3"));
   s.put("A1","40");near(77,s.displayed("B1"));near(201,s.displayed("C1"));
  });
  test("Spreadsheet Auto Calc On updates dependent cells but external context needs Recalculate",()->{
   var s=new SheetMath();var vars=new HashMap<String,Complex>();vars.put("A",Complex.real(2));var defs=new HashMap<String,String>();defs.put("f","x^2");
   var angle=new AtomicReference<Expression.Angle>(Expression.Angle.DEG);s.setContext(()->vars,()->defs,angle::get);
   s.put("A1","=f(3)+A");s.put("A2","=sin(30)");near(11,s.displayed("A1"));near(.5,s.displayed("A2"));
   vars.put("A",Complex.real(5));defs.put("f","x+1");angle.set(Expression.Angle.RAD);
   near(11,s.displayed("A1"));near(.5,s.displayed("A2"));
   s.recalculate();near(9,s.displayed("A1"));near(Math.sin(30),s.displayed("A2"));
  });
  test("Spreadsheet batch Fill Value uses current functions, variables, and angle",()->{
   var s=new SheetMath();var vars=Map.of("A",Complex.real(2));var defs=Map.of("f","x+1");
   s.setContext(()->vars,()->defs,()->Expression.Angle.RAD);
   s.fillValue("f(3)+A+sin(1)","B1","B3");
   for(int i=1;i<=3;i++)near(6+Math.sin(1),s.displayed("B"+i));
  });
  test("Spreadsheet Auto Calc Off caches dependent formulas and Recalculate refreshes",()->{
   var s=new SheetMath();s.put("A1","1");s.put("B1","=A1*2");near(2,s.displayed("B1"));
   s.setAutoCalc(false);s.put("A1","3");near(3,s.displayed("A1"));near(2,s.displayed("B1"));s.recalculate();near(6,s.displayed("B1"));
  });
  test("Spreadsheet mixed absolute/relative copy and cut retain correct references",()->{
   var s=new SheetMath();s.put("B2","=$A1+A$1+$A$1+A1");s.copy("B2","C3");
   demand(s.get("C3").equals("=$A2+B$1+$A$1+B2"),s.get("C3"));
   s.cut("C3","E45");demand(s.get("C3").isEmpty()&&s.get("E45").equals("=$A2+B$1+$A$1+B2"),"cut retains references");
  });
 }
 public static void main(String[] args)throws Exception{
  SwingUtilities.invokeAndWait(SpreadsheetManualAudit::run);System.out.println("SHEET MANUAL "+passed+"/"+(passed+failures.size()));System.exit(failures.isEmpty()?0:1);
 }
}
