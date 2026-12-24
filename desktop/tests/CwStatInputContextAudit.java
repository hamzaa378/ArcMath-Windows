package com.novacalc.desktop;
import com.novacalc.app.math.*;
import javax.swing.SwingUtilities;
import static com.novacalc.desktop.DisplayAndArtworkAudit.*;
import static com.novacalc.desktop.StudioHardwareUseTest.cap;
public class CwStatInputContextAudit {
 static void run(){
  test("CW STAT type screen blocks unrelated FUNCTION, preserves draft on recall",()->{
   var a=ModeInputOutputAudit.cw("Statistics");cap(a,"FUNCTION");
   demand(a.hardwareSession().screen()==HardwareModeSession.Screen.TYPE&&a.physicalFace().overlayTitle()==null,"type selection stays open");
   a.model().storeVariable("A",Complex.real(5));
   cap(a,"EXE","2","+","VARIABLE","RIGHT","EXE","EXE");
   demand(a.hardwareSession().statisticsTable().value(0,0)==7,"2 + recalled A = 7");
   demand(a.model().variable("a").re==5,"input recall did not store");
  });
  test("CW STAT typing catalog cancel/insert and FUNCTION cancel keep in-cell draft",()->{
   var a=ModeInputOutputAudit.cw("Statistics");cap(a,"EXE","2","+","CATALOG","RIGHT","BACK","BACK");
   demand(a.hardwareSession().currentDraft().equals("2+"),"catalog cancel preserved draft");
   cap(a,"FUNCTION","BACK");
   demand(a.hardwareSession().currentDraft().equals("2+"),"function cancel preserved draft");
   cap(a,"CATALOG");ModeInputOutputAudit.row(a,2);ModeInputOutputAudit.row(a,0);
   cap(a,"SHIFT","−","3",")","EXE");
   demand(a.hardwareSession().statisticsTable().value(0,0)==5,"numeric catalog absolute value in observation");
  });
  test("CW STAT Calc recalls into expression and stores latest result",()->{
   var a=ModeInputOutputAudit.cw("Statistics");a.model().storeVariable("A",Complex.real(4));
   cap(a,"EXE","EXE");ModeInputOutputAudit.row(a,1);
   cap(a,"2","+","VARIABLE","RIGHT","EXE","EXE");
   demand(a.model().answer().re==6,"2+A=6");
   cap(a,"VARIABLE","DOWN","RIGHT","EXE");
   demand(a.model().variable("b").re==6,"STAT scalar answer stored into B");
  });
 }
 public static void main(String[] args)throws Exception{
   SwingUtilities.invokeAndWait(CwStatInputContextAudit::run);
   System.out.println("STAT CONTEXT "+passed+"/"+(passed+failures.size()));System.exit(failures.isEmpty()?0:1);
 }
}
