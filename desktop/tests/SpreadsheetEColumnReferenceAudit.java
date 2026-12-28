package com.novacalc.desktop;
import com.novacalc.app.math.*;
import javax.swing.SwingUtilities;
import java.nio.file.*;
import static com.novacalc.desktop.DisplayAndArtworkAudit.*;
import static com.novacalc.desktop.StudioHardwareUseTest.cap;
/** The physical exponent key is separate from E-column references.
 * Copy/Fill and Grab must never reinterpret implied multiplication as an exponent. */
public final class SpreadsheetEColumnReferenceAudit{
 static void near(double expected,double got){demand(Math.abs(expected-got)<1e-10,"expected "+expected+" got "+got);}
 static void run(Path shots){
  test("Spreadsheet Copy and Fill shift implicit coefficient into E column correctly",()->{
   var s=new SheetMath();s.put("D1","7");s.put("E1","11");s.put("A1","=2D1");near(14,s.displayed("A1"));
   s.copy("A1","B1");near(22,s.displayed("B1"));
   s.fillFormula("2D1","A2","B2");near(14,s.displayed("A2"));near(22,s.displayed("B2"));
   demand(EsScientificToken.display(s.get("B1")).equals("=2E1"),"copy formula artwork "+EsScientificToken.display(s.get("B1")));
   s.put("D2","5");s.put("E2","13");s.copy("B1","A2");near(10,s.displayed("A2"));
   s.copy("B1","B2");near(26,s.displayed("B2"));
  });
  test("Manual E letter and scientific exponent use different input tokens without extra visible multiply",()->{
   var a=ModeInputOutputAudit.cw("Spreadsheet");var s=a.hardwareSession().androidFlow().sheet();s.put("E1","7");
   cap(a,"SHIFT","(","2","SHIFT","2","1");paintNamed(a,shots,"CW-sheet-E-column-draft");cap(a,"EXE");near(14,s.displayed("A1"));
   demand(EsScientificToken.display(s.get("A1")).equals("=2E1"),"visible formula "+EsScientificToken.display(s.get("A1")));
   var art=PhysicalFacePanel.class.getDeclaredMethod("lcdExpression",String.class);art.setAccessible(true);
   demand(art.invoke(null,s.get("A1")).equals("=2E1"),"LCD must not draw column E as exponent");

   cap(a,"2","×10ˣ","1","EXE");near(20,s.displayed("A2"));
  });
  test("Grab E1 after coefficient inserts cell reference, not exponent",()->{
   var a=ModeInputOutputAudit.cw("Spreadsheet");var s=a.hardwareSession().androidFlow().sheet();s.put("E1","11");
   cap(a,"SHIFT","(","2","CATALOG","RIGHT");ModeInputOutputAudit.row(a,5);
   cap(a,"RIGHT","RIGHT","RIGHT","RIGHT","OK","EXE");near(22,s.displayed("A1"));
   demand(EsScientificToken.display(s.get("A1")).equals("=2E1"),"Grab formula "+EsScientificToken.display(s.get("A1")));
  });
 }
 public static void main(String[] args)throws Exception{Path shots=args.length>0?Files.createDirectories(Path.of(args[0])):null;SwingUtilities.invokeAndWait(()->run(shots));System.out.println("SHEET E REFERENCE "+passed+"/"+(passed+failures.size()));System.exit(failures.isEmpty()?0:1);}
}
