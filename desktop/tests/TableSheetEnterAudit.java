package com.novacalc.desktop;
import com.novacalc.app.math.*;
import java.awt.event.KeyEvent;
import javax.swing.SwingUtilities;
import static com.novacalc.desktop.DisplayAndArtworkAudit.*;
import static com.novacalc.desktop.StudioHardwareUseTest.cap;
public class TableSheetEnterAudit {
 static HardwareModeSession.GridData grid(SwingLauncher a){var g=a.hardwareSession().view().grid;demand(g!=null,"grid missing");return g;}
 static void at(SwingLauncher a,int r,int c){var g=grid(a);demand(g.selectedRow==r&&g.selectedColumn==c,"selected row/column "+g.selectedRow+","+g.selectedColumn+" expected "+r+","+c);}
 static void enter(SwingLauncher a){
  String key=SwingLauncher.keyboardToken(new KeyEvent(a.physicalFace(),KeyEvent.KEY_PRESSED,System.currentTimeMillis(),0,KeyEvent.VK_ENTER,'\n'),a.model().cwLayout());
  demand("EXE".equals(key),"CW keyboard Enter mapping");a.pressKey(key);
 }
 static SwingLauncher cwTable(){var a=ModeInputOutputAudit.cw("Table");a.model().defineFunction(true,"x^2");a.hardwareSession().synchronizeDefinedFunctions(true);return a;}
 static void run(){
  test("CW Spreadsheet consecutive physical and keyboard EXE advances A1 to A4",()->{
   var a=ModeInputOutputAudit.cw("Spreadsheet");
   cap(a,"7","×","5","EXE");at(a,1,0);
   cap(a,"7","×","6");enter(a);at(a,2,0);
   cap(a,"2","+","7","OK");at(a,3,0);
   var s=a.hardwareSession().androidFlow().sheet();
   demand(s.displayed("A1")==35&&s.displayed("A2")==42&&s.displayed("A3")==9,"three committed values");
  });
  test("CW Spreadsheet cancelling before confirmation retains original row",()->{
   var a=ModeInputOutputAudit.cw("Spreadsheet");cap(a,"8","EXE","UP","9","BACK");
   at(a,0,0);demand(a.hardwareSession().androidFlow().sheet().displayed("A1")==8,"unsaved edit not committed");
  });
  test("CW Table consecutive numeric x entries commit current row then advance",()->{
   var a=cwTable();cap(a,"2","EXE");at(a,1,0);
   cap(a,"3");enter(a);at(a,2,0);
   cap(a,"4","OK");at(a,3,0);
   var t=a.hardwareSession().androidFlow().numberTable();
   demand(t.value(0,1).equals("4")&&t.value(1,1).equals("9")&&t.value(2,1).equals("16"),"same-row function values");
  });
  test("CW Table blank EXE uses above x + step and advances",()->{
   var a=cwTable();cap(a,"2","EXE");
   // Explicitly select second row so this isolates blank EXE behavior.
   if(grid(a).selectedRow!=1)a.hardwareSession().touchTableCell(1,0);enter(a);at(a,2,0);
   var t=a.hardwareSession().androidFlow().numberTable();
   demand("3".equals(t.value(1,0))&&"9".equals(t.value(1,1)),"step and same row function");
  });
  test("CW Table result column EXE must not edit or move",()->{
   var a=cwTable();cap(a,"2","EXE");a.hardwareSession().touchTableCell(0,1);enter(a);at(a,0,1);
   demand("4".equals(a.hardwareSession().androidFlow().numberTable().value(0,1)),"computed value preserved");
  });
  test("CW Table last occupied row grows by one and selects appended blank",()->{
   var a=cwTable();a.hardwareSession().touchTableCell(3,0);cap(a,"7","EXE");at(a,4,0);
   var t=a.hardwareSession().androidFlow().numberTable();
   demand(t.rows()==5&&t.value(3,1).equals("49")&&t.value(4,0).isEmpty(),"blank row append");
  });
  test("CW Table at 30-row capacity stays on last row without overwriting prior rows",()->{
   var a=cwTable();
   for(int i=1;i<=30;i++){for(char digit:Integer.toString(i).toCharArray())cap(a,Character.toString(digit));cap(a,"EXE");}
   at(a,29,0);var t=a.hardwareSession().androidFlow().numberTable();
   demand(t.rows()==30&&t.value(0,0).equals("1")&&Double.parseDouble(t.value(29,1))==900,"capacity and retained rows: "+t.rows()+" "+t.value(0,0)+" "+t.value(29,1));
  });
  test("CW Table single-function capacity is 45 rows",()->{
   var a=cwTable();cap(a,"TOOLS");ModeInputOutputAudit.row(a,2);ModeInputOutputAudit.row(a,1);
   for(int i=1;i<=45;i++){for(char digit:Integer.toString(i).toCharArray())cap(a,Character.toString(digit));cap(a,"EXE");}
   at(a,44,0);var t=a.hardwareSession().androidFlow().numberTable();
   demand(t.rows()==45&&t.columns()==2&&Double.parseDouble(t.value(44,1))==2025,"single function row limit");
  });
  test("CW Table invalid x entry retains original selection and data",()->{
   var a=cwTable();cap(a,"2","EXE");a.hardwareSession().touchTableCell(0,0);
   cap(a,"1","÷","0","EXE");demand(a.hardwareSession().androidFlow().stage()==AndroidModeFlow.Stage.FORM_ERROR,"error dialog");cap(a,"BACK");at(a,0,0);
   demand(a.hardwareSession().androidFlow().numberTable().value(0,0).equals("2"),"old x survives");
  });
 }
 public static void main(String[] args)throws Exception{
  SwingUtilities.invokeAndWait(TableSheetEnterAudit::run);System.out.println("TABLE/SHEET ENTER "+passed+"/"+(passed+failures.size()));System.exit(failures.isEmpty()?0:1);
 }
}
