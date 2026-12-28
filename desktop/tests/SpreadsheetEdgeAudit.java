package com.novacalc.desktop;
import com.novacalc.app.math.*;
import javax.swing.SwingUtilities;
import java.util.Map;
import static com.novacalc.desktop.DisplayAndArtworkAudit.*;
import static com.novacalc.desktop.StudioHardwareUseTest.cap;
public final class SpreadsheetEdgeAudit {
 static void near(double want,double actual){StructuredFractionAudit.near(want,actual);}
 static SheetMath sheet(SwingLauncher a){return a.hardwareSession().androidFlow().sheet();}
 static double sheetValue(SwingLauncher a,String cell){return sheet(a).displayed(cell);}
 static void run(){
  test("CW physical sheet distinguishes coefficient times E1 from exponent key",()->{
   var a=ModeInputOutputAudit.cw("Spreadsheet");var s=a.hardwareSession().androidFlow().sheet();s.put("E1","7");
   cap(a,"2","SHIFT","2","1","EXE");near(14,s.displayed("A1"));
   cap(a,"2","×10ˣ","1","EXE");near(20,s.displayed("A2"));
  });
  test("Original sheet function command counts one byte in Available Memory",()->{
   var s=new SheetMath();s.setContext(Map::of,()->Map.of("f","x+1"),()->Expression.Angle.DEG);
   s.put("A1","=f(1)");near(2,s.displayed("A1"));demand(s.memoryUsed()==19,"expected 4+15 bytes got "+s.memoryUsed());
  });
  test("Sheet rejects direct and indirect circular references without replacing prior values",()->{
   var s=new SheetMath();s.put("A1","5");s.put("A2","=A1+1");
   try{s.put("A1","=A1");throw new AssertionError("accepted direct circular reference");}catch(IllegalArgumentException e){demand(e.getMessage().contains("Circular"),e.getMessage());}
   near(5,s.displayed("A1"));
   try{s.put("A1","=A2+1");throw new AssertionError("accepted indirect circular reference");}catch(IllegalArgumentException e){demand(e.getMessage().contains("Circular"),e.getMessage());}
   near(5,s.displayed("A1"));near(6,s.displayed("A2"));
   try{s.put("A3","=Sum(A1:A3)");throw new AssertionError("accepted circular range");}catch(IllegalArgumentException e){demand(e.getMessage().contains("Circular"),e.getMessage());}
   demand(s.get("A3").isEmpty(),"circular entry written");
  });
  test("Original sheet constant range and formula overflow use scientific hardware limits",()->{
   var s=new SheetMath();s.put("A1","5");
   try{s.put("A1","1E100");throw new AssertionError("accepted overflow");}catch(RuntimeException e){demand(e.getMessage().toLowerCase(java.util.Locale.ROOT).contains("overflow"),e.getMessage());}
   near(5,s.displayed("A1"));s.put("A2","1E-100");demand(s.displayed("A2")==0,"underflow not zero");
   s.put("A3","=1E99*100");
   try{s.displayed("A3");throw new AssertionError("overflow formula output shown as valid");}catch(IllegalArgumentException e){}
  });
  test("CW sheet live editor refuses the fiftieth input byte; manual constant rounding",()->{
   var a=ModeInputOutputAudit.cw("Spreadsheet");
   for(int i=0;i<50;i++)cap(a,"1");
   String draft=a.hardwareSession().view().grid.selectedValue.replace("│","").replace("▏","");
   demand(draft.length()==49,"draft exceeded 49 bytes: "+draft.length());
   cap(a,"EXE");demand(sheetValue(a,"A1")>1e48,"49-byte constant not committed");
   var s=sheet(a);s.put("B1","12345678915");near(12345678920d,s.displayed("B1"));
  });
  test("Batch Fill Value memory exhaustion is atomic",()->{
   var s=new SheetMath();s.put("E1","42");int before=s.availableMemory();
   try{s.fillValue("1","A1","C41");throw new AssertionError("fill exceeds original memory");}catch(IllegalArgumentException e){}
   demand(s.used()==1&&s.availableMemory()==before&&s.get("A1").isEmpty(),"partial batch after error");near(42,s.displayed("E1"));
  });
  test("Copied out-of-range relative reference remains ERROR as original manual specifies",()->{
   var s=new SheetMath();s.put("B1","=A1");s.copy("B1","A1");
   demand(s.get("A1").equals("=?1"),"invalid reference placeholder "+s.get("A1"));
   try{s.displayed("A1");throw new AssertionError("invalid reference evaluated");}catch(IllegalArgumentException e){}
  });
 }
 public static void main(String[] args)throws Exception{SwingUtilities.invokeAndWait(SpreadsheetEdgeAudit::run);System.out.println("SHEET EDGES "+passed+"/"+(passed+failures.size()));System.exit(failures.isEmpty()?0:1);}
}
