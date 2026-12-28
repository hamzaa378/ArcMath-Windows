package com.novacalc.desktop;
import com.novacalc.app.math.*;
import javax.swing.SwingUtilities;
import java.nio.file.*;
import static com.novacalc.desktop.DisplayAndArtworkAudit.*;
import static com.novacalc.desktop.StudioHardwareUseTest.cap;
public final class SpreadsheetWorkflowAudit {
 static Path shots;
 static void near(double a,double b){StructuredFractionAudit.near(a,b);}
 static SheetMath sheet(SwingLauncher a){return a.hardwareSession().androidFlow().sheet();}
 static SwingLauncher example(){var a=ModeInputOutputAudit.cw("Spreadsheet");var s=sheet(a);s.put("A1","35");s.put("A2","42");s.put("A3","49");return a;}
 static void run(){
  test("Original CW Fill Formula range OK edits, then EXE highlights Confirm without filling yet",()->{
   var a=example();cap(a,"RIGHT","TOOLS");ModeInputOutputAudit.row(a,0);
   cap(a,"2","SHIFT","4","1","−","3","EXE");demand(a.hardwareSession().view().selected==1,"Range not selected");
   cap(a,"OK","DEL","3","EXE");
   var v=a.hardwareSession().view();demand(v.selected==2&&v.lines[2].contains("Confirm"),"missing Confirm selection "+java.util.Arrays.toString(v.lines));
   demand(sheet(a).get("B1").isEmpty(),"filled before confirm");
   paintNamed(a,shots,"CW-fill-formula-confirm");cap(a,"OK");
   near(67,sheet(a).displayed("B1"));near(81,sheet(a).displayed("B2"));near(95,sheet(a).displayed("B3"));
   TableSheetEnterAudit.at(a,0,1);paintNamed(a,shots,"CW-fill-formula-result");
  });
  test("Original CW Fill Value commits constants after explicit Confirm",()->{
   var a=example();var s=sheet(a);s.fillFormula("2A1-3","B1","B3");
   cap(a,"RIGHT","RIGHT","TOOLS");ModeInputOutputAudit.row(a,1);
   cap(a,"SHIFT","5","1","×","3","EXE","OK","DEL","3","EXE");
   demand(a.hardwareSession().view().selected==2&&a.hardwareSession().view().lines[2].contains("Confirm"),"missing Confirm");
   demand(s.get("C1").isEmpty(),"filled before confirm");paintNamed(a,shots,"CW-fill-value-confirm");cap(a,"OK");
   near(201,s.displayed("C1"));near(243,s.displayed("C2"));near(285,s.displayed("C3"));
   s.put("B1","80");near(201,s.displayed("C1"));TableSheetEnterAudit.at(a,0,2);
  });
  test("CW spreadsheet copy standby persists, adjusts relative references and advances",()->{
   var a=example();var s=sheet(a);s.put("B1","=A1+7");cap(a,"RIGHT","TOOLS");ModeInputOutputAudit.row(a,5);
   cap(a,"DOWN","OK");near(49,s.displayed("B2"));demand(s.get("B2").equals("=A2+7"),s.get("B2"));
   TableSheetEnterAudit.at(a,2,1);cap(a,"OK");near(56,s.displayed("B3"));TableSheetEnterAudit.at(a,3,1);
   cap(a,"BACK");demand(a.hardwareSession().androidFlow().stage()==AndroidModeFlow.Stage.SHEET,"BACK cancels copy standby");
  });
  test("CW spreadsheet cut clears only source after confirmation and does not shift references",()->{
   var a=example();var s=sheet(a);s.put("B1","=A1+7");cap(a,"RIGHT","TOOLS");ModeInputOutputAudit.row(a,4);
   cap(a,"RIGHT","DOWN");demand(!s.get("B1").isEmpty(),"source deleted before paste");cap(a,"OK");
   demand(s.get("B1").isEmpty()&&s.get("C2").equals("=A1+7"),"cut content");near(42,s.displayed("C2"));
   demand(a.hardwareSession().androidFlow().stage()==AndroidModeFlow.Stage.SHEET,"cut standby not closed");
  });
  test("CW original Grab example inserts A2 while retaining B2 edit destination",()->{
   var a=example();var s=sheet(a);cap(a,"RIGHT","DOWN","SHIFT","(","CATALOG","RIGHT");ModeInputOutputAudit.row(a,5);
   cap(a,"LEFT","OK","+","7","EXE");near(49,s.displayed("B2"));demand(s.get("B2").equals("=A2+7"),s.get("B2"));
   TableSheetEnterAudit.at(a,2,1);
  });
  test("CW pressing ON clears original spreadsheet contents",()->{
   var a=example();cap(a,"ON");
   demand(sheet(a).used()==0,"ON left cells populated");
  });
  test("CW spreadsheet HOME then another app clears original sheet data",()->{
   var a=example();cap(a,"HOME");ModeInputOutputAudit.row(a,0);ModeInputOutputAudit.mode(a,3);
   demand(sheet(a).used()==0,"stale sheet after app relaunch");
  });
 }
 public static void main(String[] args)throws Exception{if(args.length>0)shots=Files.createDirectories(Path.of(args[0]));SwingUtilities.invokeAndWait(SpreadsheetWorkflowAudit::run);System.out.println("SHEET WORKFLOW "+passed+"/"+(passed+failures.size()));System.exit(failures.isEmpty()?0:1);}
}
